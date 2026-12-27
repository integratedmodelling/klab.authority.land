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

/** Read-only catalog audit. Only the server's admitted comparison policies can be exercised here. */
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
      String sourceCode, String targetCode, String draft) {}

  /** One optional validated review per live bridge. Revalidation replaces the whole state. */
  static final class State {
    private final String revision = UUID.randomUUID().toString();
    private LandAuthority.Bridge review;
    private ReasonerPatternSemantics comparisons;

    synchronized PatternSemantics comparisons(LandAuthority.Bridge binding) {
      if (!"ECOSYSTEM".equals(binding.request().parameters().get("domain"))
          || !(binding.semantics() instanceof ReasonerPatternSemantics adapter)) return binding.semantics();
      if (comparisons == null) comparisons = adapter.comparisonView();
      return comparisons;
    }

    synchronized LandAuthority.Bridge review(LandAuthority authority, LandAuthority.Bridge binding) {
      if (review == null) {
        try {
          review = authority.bundledReview(binding);
        } catch (IllegalArgumentException | IllegalStateException e) {
          throw invalid("Bundled rules could not be validated against this worldview. " + e.getMessage());
        }
      }
      return review;
    }
  }

  static String execute(LandAuthority authority, LandAuthority.Bridge accepted, String json, Authority.PreviewData latest) {
    var parameters = accepted.request().parameters();
    if (!"RULES".equals(parameters.get("mode")))
      throw invalid("Catalog audit requires a LAND or ECOSYSTEM binding in RULES mode.");
    Request request;
    try { request = READER.readValue(json); }
    catch (JsonProcessingException e) { throw invalid("Invalid audit request. Check the JSON fields and numbers."); }
    if (request == null || request.operation == null ||
        !Set.of("describe", "audit", "detail", "edit", "test").contains(request.operation))
      throw invalid("Choose a catalog audit operation.");
    if ("test".equals(request.operation) != (request.draft != null))
      throw invalid("Only a draft test accepts and requires a rule definition.");
    if (request.published && request.bundled) throw invalid("Choose either published or bundled rules.");
    if (request.published && latest == null) throw invalid("No published definitions are available for this binding.");
    var binding = request.bundled ? accepted.audit().review(authority, accepted) : accepted;
    var preview = new CrosswalkPreview(authority, binding, binding.audit().revision, null, request.published ? latest : null);
    if ("describe".equals(request.operation))
      return CrosswalkPreview.render(describe(binding, preview, request, latest != null));
    if (!preview.revision.equals(request.revision)) throw new ConcurrentModificationException("The audit revision changed");
    var source = catalog(binding, request.sourceCatalog);
    preview.prepare(binding.audit().comparisons(binding), binding.mediation());
    if ("edit".equals(request.operation) || "test".equals(request.operation)) {
      var selected = CrosswalkPreview.entry(source, request.sourceCode);
      var editor = new RuleDraftPreview(preview, source, selected,
          request.published ? latest.revision() : null, request.bundled);
      return CrosswalkPreview.render(request.draft == null ? editor.edit() : editor.test(request.draft));
    }
    var target = catalog(binding, request.targetCatalog);
    if ("detail".equals(request.operation)) {
      var first = CrosswalkPreview.entry(source, request.sourceCode);
      var second = CrosswalkPreview.entry(target, request.targetCode);
      var detail = preview.detail(source, first, target, second);
      if (projections(source, target)) {
        var exact = (PatternComparison) detail.get("exact");
        detail.put("evidenceForward", evidence(exact, true));
        detail.put("evidenceReverse", evidence(exact, false));
      }
      return CrosswalkPreview.render(detail);
    }
    return CrosswalkPreview.render(page(preview, binding.comparisonFingerprint(), source, target, request));
  }

  static String kind(PatternCatalog catalog) {
    if (EcosystemCatalogs.projection(catalog)) return "native";
    return switch (catalog.id()) {
      case "land_dependencies_v1", EcosystemCatalogs.SHARED -> "shared";
      default -> "rules";
    };
  }

  private static Object describeEntry(CrosswalkPreview preview, PatternCatalog catalog, PatternCatalog.Entry entry) {
    var result = new LinkedHashMap<String,Object>();
    result.put("code", entry.sourceCode());
    result.put("label", entry.label());
    result.put("alias", entry.alias());
    result.put("parents", entry.classParents());
    if (catalog.domain() == PatternCatalog.Domain.ECOSYSTEM) {
      try {
        var meaning = preview.definition(catalog, entry).rule().provenance().note();
        if (meaning.length() <= 512) result.put("meaning", meaning);
      } catch (IllegalArgumentException | IllegalStateException ignored) {
        // A malformed edit is explained by detail. Never attribute the seed's note to it.
      }
    }
    return result;
  }

  private static Object describe(LandAuthority.Bridge binding, CrosswalkPreview preview, Request request, boolean publishedAvailable) {
    var catalogs = binding.catalogs().stream().map(c -> Map.of(
        "id", c.id(), "title", c.metadata().title(), "edition", c.metadata().sourceVersion(), "version", c.version(),
        "kind", kind(c), "entries", c.entries().stream().map(e -> describeEntry(preview, c, e)).toList())).toList();
    return Map.ofEntries(Map.entry("revision", preview.revision), Map.entry("policyFingerprint", binding.comparisonFingerprint()),
        Map.entry("mode", "RULES"), Map.entry("domain", binding.request().parameters().get("domain")),
        Map.entry("worldview", binding.request().worldview()),
        Map.entry("coverageComparison", LandAuthority.completeCoverage(binding.request()) ? "COMPLETE" : "OPEN"),
        Map.entry("published", request.published), Map.entry("publishedAvailable", publishedAvailable),
        Map.entry("bundled", request.bundled), Map.entry("catalogs", catalogs),
        Map.entry("pageRows", ROWS), Map.entry("pageColumns", COLUMNS));
  }

  private static PatternCatalog catalog(LandAuthority.Bridge binding, String id) {
    // Provider IDs stay stable even when repository namespaces differ.
    return binding.catalogs().stream().filter(c -> c.id().equals(id)).findFirst()
        .orElseThrow(() -> invalid("Choose a catalog included in this audit."));
  }

  private static List<PatternCatalog.Entry> slice(PatternCatalog catalog, int offset, int limit) {
    var entries = catalog.entries();
    if (offset < 0 || offset >= Math.max(1, entries.size())) throw invalid("Invalid catalog audit offset.");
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
    boolean compareEvidence = projections(source, target);
    var evidenceForward = new ArrayList<String>();
    var evidenceReverse = new ArrayList<String>();
    for (var entry : rows) {
      var left = preview.evidence(source, entry);
      var f = new StringJoiner(" ");
      var r = new StringJoiner(" ");
      var ef = new StringJoiner(" ");
      var er = new StringJoiner(" ");
      for (var right : targets) {
        var pair = preview.pair(left, right);
        f.add(token(pair.forward(), pair.exact(), pair.exact().leftForRight()));
        r.add(token(pair.reverse(), pair.exact(), pair.exact().rightForLeft()));
        if (compareEvidence) {
          ef.add(evidence(pair.exact(), true));
          er.add(evidence(pair.exact(), false));
        }
      }
      forward.add(f.toString());
      reverse.add(r.toString());
      if (compareEvidence) {
        evidenceForward.add(ef.toString());
        evidenceReverse.add(er.toString());
      }
    }
    var result = new LinkedHashMap<String,Object>(Map.of("revision", preview.revision,
        "policyFingerprint", fingerprint, "sourceOffset", start, "targetOffset", column,
        "forward", forward, "reverse", reverse));
    if (compareEvidence) {
      result.put("evidenceForward", evidenceForward);
      result.put("evidenceReverse", evidenceReverse);
    }
    return result;
  }

  static boolean projections(PatternCatalog source, PatternCatalog target) {
    return EcosystemCatalogs.projection(source) && EcosystemCatalogs.projection(target);
  }

  /** Does the offered diagnosis supply the requested evidence? This never confers membership. */
  static String evidence(PatternComparison exact, boolean forward) {
    var direction = forward ? exact.leftForRight() : exact.rightForLeft();
    if (exact.status() == PatternComparison.Status.DISJOINT) return "D";
    if (direction.missingCoverage()) return "X";
    if (exact.status() == PatternComparison.Status.EQUIVALENT) return "0";
    if (exact.status() == (forward ? PatternComparison.Status.LEFT_REFINES_RIGHT : PatternComparison.Status.RIGHT_REFINES_LEFT))
      return Integer.toString(Math.max(1, direction.refinementDistance()));
    return "?";
  }

  /** Record the actual policy decision first. Only refusals are qualified by the exact evidence. */
  static String token(Authority.SemanticDistance verdict, PatternComparison exact, PatternComparison.Direction direction) {
    return switch (verdict.status()) {
      case COMPATIBLE -> Integer.toString(verdict.distance());
      case UNKNOWN, UNSUPPORTED -> "?";
      case INCOMPATIBLE -> exact.status() == PatternComparison.Status.DISJOINT ? "D" : direction.missingCoverage() ? "X" : "I";
    };
  }
}
