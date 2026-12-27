package org.integratedmodelling.klab.authority.land;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import org.integratedmodelling.klab.api.services.Authority;
import org.integratedmodelling.klab.api.services.Reasoner;

/** Request-local comparison against the catalogs and overrides admitted with one LAND binding. */
final class CrosswalkPreview {
  private static final int ROWS = 12, COLUMNS = 8;
  private static final ObjectMapper JSON = new ObjectMapper()
      .enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
      .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS, DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
      .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
      .registerModule(new SimpleModule().addSerializer(BigDecimal.class, ToStringSerializer.instance));

  record Request(String operation, String revision, String basis, Map<String,Object> policy,
      String sourceCatalog, String targetCatalog, Integer sourceOffset, Integer targetOffset,
      String sourceFilter, String targetFilter, String sourceCode, String targetCode,
      Boolean assumeCommonEvidence, String harmonizedProfileId) {}
  record Catalog(String id, String providerId, String title, String edition, int count) {}
  record Item(String code, String label, String alias) {
    Item(PatternCatalog.Entry e) { this(e.sourceCode(), e.label(), e.alias()); }
  }
  record Axis(int total, int offset, int limit, List<Item> classes) {}
  record Verdict(Authority.DistanceStatus status, int distance) {
    Verdict(Authority.SemanticDistance result) { this(result.status(), result.distance()); }
  }
  record Cell(Verdict forward, Verdict reverse) {}
  record Evidence(String identity, PatternRule rule, String issue, HarmonizedComparison.Projection projection,
                  LandAuthority.BoundEntry origin, RuleComparison.Prepared canonical) {
    Evidence(String identity, PatternRule rule, String issue, HarmonizedComparison.Projection projection) {
      this(identity, rule, issue, projection, null, null);
    }
    Evidence(String identity, PatternRule rule, String issue) { this(identity, rule, issue, null); }
  }
  record Window(Axis axis, List<PatternCatalog.Entry> entries) {}

  private final LandAuthority authority;
  private final LandAuthority.Bridge binding;
  final String revision;
  private final Reasoner reasoner;
  private final Authority.PreviewData published;
  private final Map<String,PatternCatalog.Entry> definitions = new HashMap<>();
  private final Map<String,Evidence> prepared = new HashMap<>();
  private PublishedProofs publishedProofs;
  private LandAuthority.Bridge local;
  private boolean interpretations;
  private boolean harmonized;
  private boolean assumeCommonEvidence;
  private final List<HarmonizedComparison.Profile> profiles;
  private HarmonizedComparison.Profile profile;
  private String sharedRuleIssue;

  CrosswalkPreview(LandAuthority authority, LandAuthority.Bridge binding, String revision, Reasoner reasoner, Authority.PreviewData published) {
    this.authority = authority;
    this.binding = binding;
    this.revision = published == null ? revision : revision + "." + published.revision();
    this.reasoner = reasoner;
    this.published = published;
    this.profiles = HarmonizedComparison.configured(binding.request().parameters());
  }

  String execute(String json) {
    Request request;
    try { request = JSON.readValue(json, Request.class); }
    catch (JsonProcessingException e) { throw invalid("Invalid crosswalking request. Check the JSON fields and numbers."); }
    if (request == null || request.operation() == null) throw invalid("Choose a crosswalking operation.");
    Object response;
    if (request.operation().equals("describe")) {
      var catalogs = binding.catalogs().stream().map(c -> new Catalog(catalogName(c), c.id(), c.metadata().title(),
          c.metadata().sourceVersion(), c.entries().size())).toList();
      var descriptor = new LinkedHashMap<String, Object>(Map.of(
          "revision", revision, "worldview", binding.request().worldview(),
          "mode", binding.request().parameters().getOrDefault("mode", "SOURCE_ENTRIES"),
          "catalogs", catalogs, "policy", policyDocument(binding.mediation()),
          "coverageComparison", LandAuthority.completeCoverage(binding.request()) ? "COMPLETE" : "OPEN",
          "quantitativeComparison", binding.quantitative()));
      if (!profiles.isEmpty()) {
        descriptor.put("harmonizedProfile", profiles.getFirst().descriptor());
        descriptor.put("harmonizedProfiles", profiles.stream()
            .map(HarmonizedComparison.Profile::descriptor).toList());
      }
      response = descriptor;
    } else {
      if (!revision.equals(request.revision())) throw new ConcurrentModificationException("The binding changed");
      if (!Set.of("matrix", "detail", "summary").contains(request.operation())) throw invalid("Unknown crosswalking operation.");
      var source = catalog(request.sourceCatalog());
      var target = catalog(request.targetCatalog());
      if (!"binding".equals(request.basis()) && !"interpretations".equals(request.basis())
          && !"harmonized".equals(request.basis()))
        throw invalid("Choose binding identities, local interpretations or harmonized meaning.");
      harmonized = "harmonized".equals(request.basis());
      if (harmonized) {
        profile = request.harmonizedProfileId() == null ? profiles.stream().findFirst().orElse(null)
            : profiles.stream().filter(p -> p.id().equals(request.harmonizedProfileId())).findFirst()
                .orElseThrow(() -> invalid("Unknown harmonized comparison profile."));
      }
      interpretations = harmonized || "interpretations".equals(request.basis());
      assumeCommonEvidence = Boolean.TRUE.equals(request.assumeCommonEvidence());
      var semantics = binding.audit().comparisons(binding);
      if ("ENTRY_ONLY".equals(binding.request().parameters().get("mode")) && reasoner != null)
        semantics = new ReasonerPatternSemantics(reasoner, binding.request().worldview());
      var policy = harmonized ? binding.mediation() : localPolicy(request.policy(), semantics);
      if (harmonized && profile != null) {
        try {
          var proof = authority.validateRule(profile.rule(), semantics);
          if (!proof.ready()) sharedRuleIssue = "The shared profile is unvalidated: " + String.join("; ", proof.obligations());
        } catch (IllegalArgumentException | IllegalStateException ex) {
          sharedRuleIssue = "The shared profile could not be validated: " + ex.getMessage();
        }
      }
      prepare(semantics, policy);
      response = switch (request.operation()) {
        case "matrix" -> matrix(request, source, target);
        case "summary" -> summary(request, source, target);
        default -> detail(source, entry(source, request.sourceCode()), target, entry(target, request.targetCode()));
      };
    }
    return render(response);
  }

  /** Evidence for a preview, including revalidated edits, never changes the admitted proofs. */
  void prepare(PatternSemantics semantics, MediationPolicy policy) {
    local = new LandAuthority.Bridge(binding.request(), semantics, binding.catalogs(), binding.entries(),
        policy, new HashMap<>(binding.proofs()), binding.origins(), binding.seeds(), binding.quantitative(), binding.audit());
    if (published != null && semantics instanceof ReasonerPatternSemantics adapter && adapter.isComparisonView())
      publishedProofs = binding.audit().publishedProofs(published.revision());
  }

  /** One slot per published entry on a sealed actor. Never store user drafts or failed checks. */
  static final class PublishedProofs {
    private record Checked(PatternRule input, RuleValidation result) {}
    private final Map<String,Checked> entries = new ConcurrentHashMap<>();
    final String revision;

    PublishedProofs(String revision) { this.revision = revision; }

    RuleValidation proof(String key, PatternRule rule, Supplier<RuleValidation> validate) {
      var checked = entries.compute(key, (id, current) -> {
        if (current != null && current.input().equals(rule)) return current;
        return new Checked(rule, validate.get());
      });
      if (!checked.result().ready()) entries.remove(key, checked);
      return checked.result();
    }
  }

  private RuleValidation proof(String key, PatternCatalog.Entry admitted, PatternRule rule) {
    if (rule.equals(admitted.rule())) {
      var proof = binding.proofs().get(binding.entries().get(key).aliasValue());
      if (proof != null) return proof;
    }
    return publishedProofs == null ? authority.validateRule(rule, local.semantics())
        : publishedProofs.proof(key, rule, () -> authority.validateRule(rule, local.semantics()));
  }

  static String render(Object response) {
    try { return JSON.writeValueAsString(response); }
    catch (JsonProcessingException e) { throw new IllegalStateException("Cannot serialize crosswalk", e); }
  }

  private String comparisonFingerprint() {
    return harmonized
        ? "harmonized/" + (profile == null ? "unconfigured" : profile.id() + "/" + profile.revision())
            + "/" + (assumeCommonEvidence ? "assumed" : "unestablished")
        : local.comparisonFingerprint();
  }

  private static ObjectNode policyDocument(MediationPolicy policy) {
    ObjectNode node = JSON.valueToTree(policy);
    if (!node.has("thresholdTolerances")) node.putObject("thresholdTolerances");
    return node;
  }

  private MediationPolicy localPolicy(Map<String,Object> input, PatternSemantics semantics) {
    if (input == null || policyDocument(binding.mediation()).equals(JSON.valueToTree(input))) return binding.mediation();
    var fields = new LinkedHashMap<>(input);
    boolean disabled = "disabled".equals(fields.get("version"));
    if (disabled) fields.put("version", MediationPolicy.VERSION);
    try {
      var p = MediationPolicy.parse(fields, semantics);
      return disabled ? new MediationPolicy("disabled", p.spreadMode(), p.spread(), p.steps(), p.overlapThreshold(),
          p.admission(), p.admissionAlpha(), p.configurations(), p.thresholdTolerances()) : p;
    } catch (IllegalArgumentException e) { throw invalid("Local mediation policy: " + e.getMessage()); }
  }

  private String catalogName(PatternCatalog catalog) {
    return published == null ? catalog.id() : published.catalogName(catalog.id());
  }

  private PatternCatalog catalog(String id) {
    return binding.catalogs().stream().filter(c -> catalogName(c).equals(id)).findFirst()
        .orElseThrow(() -> invalid("Choose a catalog enabled in this binding."));
  }
  static PatternCatalog.Entry entry(PatternCatalog catalog, String code) {
    return catalog.entries().stream().filter(e -> e.sourceCode().equals(code)).findFirst()
        .orElseThrow(() -> invalid("The selected class is outside this catalog."));
  }
  private static List<PatternCatalog.Entry> matchingEntries(PatternCatalog catalog, String filter) {
    String term = Objects.toString(filter, "").strip().toLowerCase(Locale.ROOT);
    if (term.length() > 256) throw invalid("Invalid class filter or offset.");
    return catalog.entries().stream().filter(e -> term.isEmpty() ||
        (e.sourceCode() + " " + e.label() + " " + e.alias()).toLowerCase(Locale.ROOT).contains(term)).toList();
  }

  private static Window window(PatternCatalog catalog, String filter, Integer start, int limit) {
    if (start != null && start < 0) throw invalid("Invalid class filter or offset.");
    var all = matchingEntries(catalog, filter);
    int offset = Math.min(Objects.requireNonNullElse(start, 0), Math.max(0, (all.size() - 1) / limit * limit));
    var entries = all.subList(offset, Math.min(offset + limit, all.size()));
    return new Window(new Axis(all.size(), offset, limit, entries.stream().map(Item::new).toList()), entries);
  }

  private Object matrix(Request request, PatternCatalog source, PatternCatalog target) {
    var rows = window(source, request.sourceFilter(), request.sourceOffset(), ROWS);
    var columns = window(target, request.targetFilter(), request.targetOffset(), COLUMNS);
    var targets = columns.entries().stream().map(e -> evidence(target, e)).toList();
    var cells = new ArrayList<List<Cell>>();
    for (var entry : rows.entries()) {
      var left = evidence(source, entry);
      var row = new ArrayList<Cell>();
      for (var right : targets) {
        var result = pair(left, right);
        row.add(new Cell(new Verdict(result.forward()), new Verdict(result.reverse())));
      }
      cells.add(row);
    }
    return Map.of("revision", revision, "policyFingerprint", comparisonFingerprint(),
        "source", rows.axis(), "target", columns.axis(), "cells", cells);
  }

  private Object summary(Request request, PatternCatalog source, PatternCatalog target) {
    var rows = matchingEntries(source, request.sourceFilter());
    var columns = matchingEntries(target, request.targetFilter());
    long nonUnknown = 0;
    if (!rows.isEmpty() && !columns.isEmpty()) {
      var targets = columns.stream().map(entry -> evidence(target, entry)).toList();
      for (var entry : rows) {
        var left = evidence(source, entry);
        for (var right : targets) {
          var result = pair(left, right);
          if (result.forward().status() != Authority.DistanceStatus.UNKNOWN
              || result.reverse().status() != Authority.DistanceStatus.UNKNOWN) nonUnknown++;
        }
      }
    }
    return Map.of("revision", revision, "policyFingerprint", comparisonFingerprint(),
        "pairCount", (long) rows.size() * columns.size(), "nonUnknownCount", nonUnknown);
  }

  PatternCatalog.Entry definition(PatternCatalog catalog, PatternCatalog.Entry admitted) {
    if (published == null) return admitted;
    String key = catalog.identityCode(admitted);
    return definitions.computeIfAbsent(key, ignored -> {
      var seed = entry(binding.seeds().get(catalog.id()), admitted.sourceCode());
      var latest = published.entryDefinitions().getOrDefault(catalog.id(), Map.of()).get(key);
      return latest == null ? seed : CatalogRuleEditor.withRule(seed, CatalogRuleEditor.parse(latest));
    });
  }

  Evidence evidence(PatternCatalog catalog, PatternCatalog.Entry admitted) {
    String key = catalog.identityCode(admitted);
    return prepared.computeIfAbsent(key, ignored -> {
      if (harmonized) {
        var definition = definition(catalog, admitted);
        var projection = profile == null ? new HarmonizedComparison.Projection(null, null)
            : profile.project(catalog, definition);
        if (projection.pin() == null || projection.issue() != null)
          return new Evidence(null, null, null, projection);
        try {
          var proof = proof(key, admitted, definition.rule());
          if (proof.ready()) return new Evidence(null, proof.rule(), null, projection);
          return new Evidence(null, null, null, new HarmonizedComparison.Projection(projection.pin(),
              "The native rule is unvalidated: " + String.join("; ", proof.obligations())));
        } catch (IllegalArgumentException | IllegalStateException ex) {
          return new Evidence(null, null, null, new HarmonizedComparison.Projection(projection.pin(),
              "The native rule could not be validated: " + ex.getMessage()));
        }
      }
      String id = binding.entries().get(key).aliasValue();
      if (!interpretations && CatalogEntryId.isEntryCode(id)) return new Evidence(id, null, null);
      try {
        var entry = definition(catalog, admitted);
        if (entry.rule() != null) {
          boolean changed = !Objects.equals(admitted.rule(), entry.rule());
          var proof = proof(key, admitted, entry.rule());
          if (!proof.ready()) return new Evidence(null, null, String.join("; ", proof.obligations()));
          if (changed || CatalogEntryId.isEntryCode(id)) id = PatternRuleYaml.canonical(proof.rule());
          return validated(catalog, key, id, proof);
        }
        if (entry.expression() == null) return new Evidence(null, null, "No catalog interpretation is available.");
        return new Evidence(authority.validate(PatternParser.parse(entry.expression()), local.semantics()).canonical(), null, null);
      } catch (IllegalArgumentException | IllegalStateException e) {
        return new Evidence(null, null, "The interpretation could not be validated: "
            + Objects.toString(e.getMessage(), e.getClass().getSimpleName()));
      }
    });
  }

  private Evidence validated(PatternCatalog catalog, String key, String id, RuleValidation proof) {
    local.proofs().put(id, proof);
    if (!interpretations && catalog.domain() == PatternCatalog.Domain.ECOSYSTEM
        && "RULES".equals(binding.request().parameters().get("mode"))) {
      var canonical = binding.audit().canonicalRule(binding, id);
      return new Evidence(id, canonical.rule(), null, null, binding.entries().get(key), canonical);
    }
    return new Evidence(id, proof.rule(), null);
  }

  LandAuthority.Bridge local() { return local; }

  Evidence draft(PatternCatalog catalog, PatternCatalog.Entry entry, String json) {
    var proof = authority.validateRule(CatalogRuleEditor.parse(json), local.semantics());
    if (!proof.ready()) throw new IllegalArgumentException("Unresolved rule obligations: " + proof.obligations());
    return validated(catalog, catalog.identityCode(entry), PatternRuleYaml.canonical(proof.rule()), proof);
  }

  void validateEdit(PatternCatalog catalog, PatternCatalog.Entry entry, Evidence draft) {
    var edits = new HashMap<String, String>();
    boolean otherEdits = false;
    for (var peer : catalog.entries()) {
      var current = entry == peer ? draft : evidence(catalog, peer);
      if (current.issue() != null) throw new IllegalArgumentException(peer.sourceCode() + ": " + current.issue());
      var id = catalog.identityCode(peer);
      edits.put(id, current.identity());
      if (entry != peer && !current.identity().equals(binding.entries().get(id).aliasValue())) otherEdits = true;
    }
    authority.validateEdit(local, catalog, edits, draft.identity());
    // The host's UPDATE_DEFINITION gate validates against the active snapshot. A newer
    // published sibling may already pass the first check while the active one still fails.
    if (published != null && otherEdits) {
      try {
        authority.validateRuleHierarchy(local, catalog, Map.of(catalog.identityCode(entry), draft.identity()));
      } catch (IllegalArgumentException ex) {
        throw new IllegalArgumentException("The active catalog must also permit this change. " + ex.getMessage(), ex);
      }
    }
  }

  LandAuthority.CrosswalkPair pair(Evidence left, Evidence right) {
    if (harmonized)
      return HarmonizedComparison.compare(profile, sharedRuleIssue, left.projection(), right.projection(), assumeCommonEvidence);
    if (left.issue() == null && right.issue() == null)
      return left.origin() != null && right.origin() != null
          ? authority.ecosystemPair(local, left, right)
          : authority.crosswalkPair(local, left.identity(), right.identity());
    var issues = new ArrayList<String>();
    if (left.issue() != null) issues.add("Source: " + left.issue());
    if (right.issue() != null) issues.add("Target: " + right.issue());
    var unknown = new Authority.SemanticDistance(Authority.DistanceStatus.UNKNOWN, -1, issues);
    return new LandAuthority.CrosswalkPair(unknown, unknown,
        new PatternComparison(PatternComparison.Status.UNKNOWN, issues), null);
  }

  Map<String,Object> detail(PatternCatalog a, PatternCatalog.Entry source, PatternCatalog b, PatternCatalog.Entry target) {
    var left = evidence(a, source);
    var right = evidence(b, target);
    var pair = pair(left, right);
    var result = new LinkedHashMap<String,Object>();
    result.put("revision", revision);
    result.put("policyFingerprint", comparisonFingerprint());
    result.put("forward", pair.forward());
    result.put("reverse", pair.reverse());
    result.put("exact", pair.exact());
    result.put("source", describeClass(a, source, left));
    result.put("target", describeClass(b, target, right));
    if (harmonized) {
      result.put("basis", "harmonized");
      result.put("assumeCommonEvidence", assumeCommonEvidence);
      if (profile != null) result.put("harmonizedProfile", profile.descriptor());
      if (left.projection().pin() != null) result.put("sourceProjection", left.projection().pin());
      if (right.projection().pin() != null) result.put("targetProjection", right.projection().pin());
      if (left.rule() != null && right.rule() != null) {
        var exact = LandAuthority.completeCoverage(binding.request())
            ? RuleComparison.compareComplete(left.rule(), right.rule(), local.semantics(), local.closeExclusions())
            : RuleComparison.compare(left.rule(), right.rule(), local.semantics());
        result.put("nativeExact", exact);
      }
    }
    if (!harmonized && left.rule() != null && right.rule() != null) {
      var x = PatternRuleYaml.decode(left.identity());
      var y = PatternRuleYaml.decode(right.identity());
      if (local.quantitative().active() && !(left.origin() != null && right.origin() != null
          && EcosystemCatalogs.projection(a) && EcosystemCatalogs.projection(b))) {
        var projected = local.quantitative().project(x, y);
        var p = projected.left();
        var q = projected.right();
        result.put("nativeExact", authority.compareIdentities(local, left.identity(), right.identity(), false));
        result.put("sourceAdvisory", p.advisoryReasons());
        result.put("targetAdvisory", q.advisoryReasons());
        x = p.rule();
        y = q.rule();
      }
      result.put("forwardUnproven", RuleComparison.unprovenRequirements(x, y, local.semantics(), local.closeExclusions()));
      result.put("reverseUnproven", RuleComparison.unprovenRequirements(y, x, local.semantics(), local.closeExclusions()));
    }
    var fuzzy = pair.fuzzy();
    if (fuzzy != null) {
      result.put("quantitativeStatus", fuzzy.status());
      result.put("overlap", fuzzy.overlap());
      result.put("overlapDecision", fuzzy.overlapDecision());
      result.put("thresholds", fuzzy.thresholds());
      result.put("scopes", fuzzy.scopes());
      result.put("quantitativeReasons", fuzzy.explanations());
    }
    return result;
  }

  private Object describeClass(PatternCatalog catalog, PatternCatalog.Entry admitted, Evidence evidence) {
    // A malformed published edit never entered the definition cache. Preserve its diagnostic
    // without parsing it twice or attributing the accepted rule to the failed preview.
    var entry = published != null && evidence.issue() != null
        ? definitions.get(catalog.identityCode(admitted)) : definition(catalog, admitted);
    String composition = entry == null ? "" : Objects.toString(entry.expression(), "");
    String criteria = entry == null || entry.rule() == null ? "" : RuleDescription.criteria(entry.rule());
    var result = new LinkedHashMap<String,Object>(Map.of(
        "code", admitted.sourceCode(), "label", admitted.label(), "alias", admitted.alias(),
        "edition", catalog.metadata().sourceVersion(), "review", entry == null ? PatternCatalog.DefinitionReview.ABSENT : entry.definitionReview(),
        "composition", composition, "criteria", criteria,
        "formattedComposition", composition.isEmpty() ? "" : RuleDescription.formatCover(composition),
        "source", Objects.toString(admitted.source() == null ? catalog.source() : admitted.source(), "")));
    if (entry == null) return result;
    var rationale = authority.ruleRationale(catalog, entry);
    if (catalog.domain() == PatternCatalog.Domain.ECOSYSTEM && entry.rule() != null)
      rationale = entry.rule().provenance().note();
    if (rationale != null) result.put("rationale", rationale);
    return result;
  }

  static Authority.PreviewInputException invalid(String message) { return new Authority.PreviewInputException(message); }
}
