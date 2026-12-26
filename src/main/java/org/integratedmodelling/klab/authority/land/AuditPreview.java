package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.CrosswalkPreview.invalid;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.util.*;
import org.integratedmodelling.klab.api.services.Authority;

/** Read-only LAND audit. Only the server's admitted comparison policies can be exercised here. */
final class AuditPreview {
  private static final int ROWS = 12, COLUMNS = 48;
  private static final ObjectReader READER = JsonMapper.builder()
      .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
      .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
      .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
      .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
      .build().readerFor(Request.class);

  private record Request(String operation, boolean published, boolean bundled, String revision,
      String sourceCatalog, String targetCatalog, Integer sourceOffset, Integer targetOffset,
      String sourceCode, String targetCode) {}

  /** Exactly one optional validated review per live bridge. Revalidation replaces the whole state. */
  static final class State {
    private final String revision = UUID.randomUUID().toString();
    private LandAuthority.Bridge review;

    synchronized LandAuthority.Bridge review(LandAuthority authority, LandAuthority.Bridge binding) {
      if (review == null) {
        try {
          review = authority.bundledReview(binding);
        } catch (IllegalArgumentException | IllegalStateException e) {
          throw invalid("Bundled LAND rules could not be validated against this worldview. " + e.getMessage());
        }
      }
      return review;
    }
  }

  static String execute(LandAuthority authority, LandAuthority.Bridge accepted, String json, Authority.PreviewData latest) {
    var parameters = accepted.request().parameters();
    if (!"LULC".equals(parameters.get("domain")) || !"RULES".equals(parameters.get("mode")))
      throw invalid("LAND audit requires a LULC binding in RULES mode.");
    Request request;
    try { request = READER.readValue(json); }
    catch (JsonProcessingException e) { throw invalid("Invalid LAND audit request. Check the JSON fields and numbers."); }
    if (request == null || request.operation == null || !Set.of("describe", "audit", "detail").contains(request.operation))
      throw invalid("Choose a LAND audit operation.");
    if (request.published && request.bundled) throw invalid("Choose either published or bundled rules.");
    if (request.published && latest == null) throw invalid("No published LAND definitions are available for this binding.");
    var binding = request.bundled ? accepted.audit().review(authority, accepted) : accepted;
    var preview = new CrosswalkPreview(authority, binding, binding.audit().revision, null, request.published ? latest : null);
    if ("describe".equals(request.operation))
      return CrosswalkPreview.render(describe(binding, preview.revision, request, latest != null));
    if (!preview.revision.equals(request.revision)) throw new ConcurrentModificationException("The LAND audit revision changed");
    var source = catalog(binding, request.sourceCatalog);
    var target = catalog(binding, request.targetCatalog);
    preview.prepare(binding.semantics(), binding.mediation());
    if ("detail".equals(request.operation))
      return CrosswalkPreview.render(preview.detail(source, CrosswalkPreview.entry(source, request.sourceCode),
          target, CrosswalkPreview.entry(target, request.targetCode)));
    return CrosswalkPreview.render(page(preview, binding.comparisonFingerprint(), source, target, request));
  }

  private static Object describe(LandAuthority.Bridge binding, String revision, Request request, boolean publishedAvailable) {
    var catalogs = binding.catalogs().stream().map(c -> Map.of(
        "id", c.id(), "title", c.metadata().title(), "edition", c.metadata().sourceVersion(), "version", c.version(),
        "entries", c.entries().stream().map(e -> Map.of("code", e.sourceCode(), "label", e.label(),
            "alias", e.alias(), "parents", e.classParents())).toList())).toList();
    return Map.ofEntries(Map.entry("revision", revision), Map.entry("policyFingerprint", binding.comparisonFingerprint()),
        Map.entry("mode", "RULES"), Map.entry("domain", "LULC"), Map.entry("worldview", binding.request().worldview()),
        Map.entry("coverageComparison", LandAuthority.completeCoverage(binding.request()) ? "COMPLETE" : "OPEN"),
        Map.entry("published", request.published), Map.entry("publishedAvailable", publishedAvailable),
        Map.entry("bundled", request.bundled), Map.entry("catalogs", catalogs),
        Map.entry("pageRows", ROWS), Map.entry("pageColumns", COLUMNS));
  }

  private static PatternCatalog catalog(LandAuthority.Bridge binding, String id) {
    // Provider IDs stay stable even when repository namespaces differ.
    return binding.catalogs().stream().filter(c -> c.id().equals(id)).findFirst()
        .orElseThrow(() -> invalid("Choose a catalog included in this LAND audit."));
  }

  private static List<PatternCatalog.Entry> slice(PatternCatalog catalog, int offset, int limit) {
    var entries = catalog.entries();
    if (offset < 0 || offset >= Math.max(1, entries.size())) throw invalid("Invalid LAND audit offset.");
    return entries.subList(offset, offset + Math.min(limit, entries.size() - offset));
  }

  private static Object page(CrosswalkPreview preview, String fingerprint, PatternCatalog source, PatternCatalog target,
      Request request) {
    int start = Objects.requireNonNullElse(request.sourceOffset, 0);
    int column = Objects.requireNonNullElse(request.targetOffset, 0);
    var rows = slice(source, start, ROWS);
    var targets = slice(target, column, COLUMNS).stream().map(e -> preview.evidence(target, e)).toList();
    var forward = new ArrayList<String>();
    var reverse = new ArrayList<String>();
    for (var entry : rows) {
      var left = preview.evidence(source, entry);
      var f = new StringJoiner(" ");
      var r = new StringJoiner(" ");
      for (var right : targets) {
        var pair = preview.pair(left, right);
        f.add(token(pair.forward(), pair.exact(), pair.exact().leftForRight()));
        r.add(token(pair.reverse(), pair.exact(), pair.exact().rightForLeft()));
      }
      forward.add(f.toString());
      reverse.add(r.toString());
    }
    return Map.of("revision", preview.revision, "policyFingerprint", fingerprint, "sourceOffset", start,
        "targetOffset", column, "forward", forward, "reverse", reverse);
  }

  /** Record the actual policy decision first. Only refusals are qualified by the exact evidence. */
  private static String token(Authority.SemanticDistance verdict, PatternComparison exact, PatternComparison.Direction direction) {
    return switch (verdict.status()) {
      case COMPATIBLE -> Integer.toString(verdict.distance());
      case UNKNOWN, UNSUPPORTED -> "?";
      case INCOMPATIBLE -> exact.status() == PatternComparison.Status.DISJOINT ? "D" : direction.missingCoverage() ? "X" : "I";
    };
  }
}
