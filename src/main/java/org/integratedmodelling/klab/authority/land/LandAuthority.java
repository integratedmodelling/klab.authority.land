package org.integratedmodelling.klab.authority.land;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import org.integratedmodelling.klab.api.collections.Pair;
import org.integratedmodelling.klab.api.knowledge.Codelist;
import org.integratedmodelling.klab.api.knowledge.impl.CodelistImpl;
import org.integratedmodelling.klab.api.services.Authority;
import org.integratedmodelling.klab.api.services.SnapshottingAuthority;
import org.integratedmodelling.klab.api.services.WorldviewBoundAuthority;
import org.integratedmodelling.klab.api.services.Reasoner;
import org.integratedmodelling.klab.api.services.ConfiguredAuthoritySnapshot;
import org.integratedmodelling.klab.api.services.reasoner.objects.AuthorityIdentitySyntax;
import org.integratedmodelling.klab.api.services.runtime.Notification;

/** Earth-cover patterns and worldview-scoped legend translations. */
@org.integratedmodelling.klab.api.services.reasoner.Authority(
    urn = LandAuthority.URN,
    version = "1.0.0",
    embeddable = true,
    searchable = true,
    codelists = {
      "corine_entry_hierarchy_example",
      "corine_2018_draft",
      "igbp_modis61_draft",
      "corine_2018_rules_v1",
      "igbp_modis61_rules_v1",
      "worldcover_2021_rules_v1",
      "nlcd_us_rules_v1",
      "land_dependencies_v1",
      "get21_ecosystem_pilot",
      "eunis2021_terrestrial_pilot",
      "eunis2022_marine_pilot",
      "eunis2012_inland_pilot",
      "ecosystem_dependencies_v1",
      "ecosystem_rules_pilot"
    })
public final class LandAuthority implements SnapshottingAuthority, WorldviewBoundAuthority {
  public static final String URN = "klab.authority.land";
  static final String COVERAGE_COMPARISON = "coverageComparison";

  static boolean completeCoverage(ConfigurationRequest request) {
    Object value = request.parameters().getOrDefault(COVERAGE_COMPARISON, "OPEN");
    if (!"OPEN".equals(value) && !"COMPLETE".equals(value))
      throw new IllegalArgumentException("LAND coverageComparison must be OPEN or COMPLETE");
    return "COMPLETE".equals(value);
  }
  private final Map<String, PatternSemantics> worldviews = new ConcurrentHashMap<>();
  private final Map<String, PatternCatalog> catalogs = new ConcurrentHashMap<>();
  private final List<PatternCatalog> bundledRules;
  private final CatalogRationales rationales;
  private final Map<String, Bridge> bridges = new ConcurrentHashMap<>();
  private boolean closed;

  /** Entry bridges carry no pattern reasoning capability. The host checks the declared root. */
  private record EntrySemantics(String worldview) implements PatternSemantics {
    @Override
    public String validate(String reference, Role role) {
      throw new IllegalStateException(
          "ENTRY_ONLY bridges cannot validate or execute pattern/rule definitions");
    }
  }

  record BoundEntry(PatternCatalog catalog, PatternCatalog.Entry entry, String aliasValue) {
    // Distinct ecological classes can have identical necessary findings.
    String publicId(String entryId) {
      return EcosystemCatalogs.projection(catalog) || EcosystemCatalogs.SHARED.equals(catalog.id())
          ? entryId : aliasValue;
    }
  }

  /** Lexical names are available during compilation. Semantic operations require the completed bridge. */
  private record PendingWorldview(String worldview) implements PatternSemantics {
    public String validate(String reference, Role role) {
      throw new IllegalStateException("LAND rule validation awaits the compiled worldview");
    }
  }

  // Search and codelist browsing resolve the same codes on every keystroke. Keep only
  // immutable identities from this bridge's finite entry and admitted rule dictionaries.
  private static final class CatalogIdentities {
    final Map<String, Identity> resolved = new ConcurrentHashMap<>();
  }

  record Bridge(
      ConfigurationRequest request,
      PatternSemantics semantics,
      List<PatternCatalog> catalogs,
      Map<String, BoundEntry> entries,
      MediationPolicy mediation, Map<String, RuleValidation> proofs, Map<String,List<BoundEntry>> origins,
      Map<String,PatternCatalog> seeds,
      QuantitativeComparisonPolicy quantitative, AuditPreview.State audit, CatalogIdentities identities) {
    Bridge(ConfigurationRequest request, PatternSemantics semantics, List<PatternCatalog> catalogs,
        Map<String,BoundEntry> entries, MediationPolicy mediation, Map<String,RuleValidation> proofs,
        Map<String,List<BoundEntry>> origins, Map<String,PatternCatalog> seeds,
        QuantitativeComparisonPolicy quantitative, AuditPreview.State audit) {
      this(request, semantics, catalogs, entries, mediation, proofs, origins, seeds, quantitative, audit,
          new CatalogIdentities());
    }

    Bridge(ConfigurationRequest request, PatternSemantics semantics, List<PatternCatalog> catalogs,
        Map<String,BoundEntry> entries, MediationPolicy mediation, Map<String,RuleValidation> proofs, Map<String,PatternCatalog> seeds) {
      this(request, semantics, catalogs, entries, mediation, proofs, entries.values().stream()
          .filter(bound -> !CatalogEntryId.isEntryCode(bound.aliasValue()))
          .sorted(Comparator.comparing((BoundEntry bound) -> bound.catalog().id())
              .thenComparing(bound -> bound.entry().sourceCode(), Comparator.nullsLast(Comparator.naturalOrder())))
          .collect(java.util.stream.Collectors.groupingBy(BoundEntry::aliasValue)), seeds,
          QuantitativeComparisonPolicy.configured(request.parameters()), new AuditPreview.State());
    }

    boolean closeExclusions() {
      return completeCoverage(request) && "LULC".equals(request.parameters().get("domain"))
          && !"ENTRY_ONLY".equals(request.parameters().get("mode"));
    }

    String comparisonFingerprint() {
      return mediation.fingerprint() + (quantitative.active() ? "." + quantitative.fingerprint() : "");
    }
  }

  /**
   * Load syntax-checked seed data; worldview validation still occurs separately for each bridge.
   */
  public LandAuthority() {
    registerCatalog(
        PatternCatalogYaml.loadClasspath("/catalogs/corine_entry_hierarchy_example.yaml"));
    registerCatalog(PatternCatalogYaml.loadClasspath("/catalogs/corine_2018_draft.yaml"));
    registerCatalog(PatternCatalogYaml.loadClasspath("/catalogs/igbp_modis61_draft.yaml"));
    registerCatalog(PatternCatalogYaml.loadClasspath("/catalogs/corine_2018_rules_v1.yaml"));
    registerCatalog(PatternCatalogYaml.loadClasspath("/catalogs/igbp_modis61_rules_v1.yaml"));
    registerCatalog(PatternCatalogYaml.loadClasspath("/catalogs/worldcover_2021_rules_v1.yaml"));
    registerCatalog(PatternCatalogYaml.loadClasspath("/catalogs/nlcd_us_rules_v1.yaml"));
    registerCatalog(PatternCatalogYaml.loadClasspath("/catalogs/land_dependencies_v1.yaml"));
    registerCatalog(PatternCatalogYaml.loadClasspath("/catalogs/get21_ecosystem_pilot.yaml"));
    registerCatalog(PatternCatalogYaml.loadClasspath("/catalogs/eunis2021_terrestrial_pilot.yaml"));
    registerCatalog(PatternCatalogYaml.loadClasspath("/catalogs/eunis2022_marine_pilot.yaml"));
    registerCatalog(PatternCatalogYaml.loadClasspath("/catalogs/eunis2012_inland_pilot.yaml"));
    registerCatalog(PatternCatalogYaml.loadClasspath("/catalogs/ecosystem_rules_pilot.yaml"));
    registerCatalog(EcosystemCatalogs.DEPENDENCIES);
    // Freeze the provider's own typed seeds before callers can register additional catalogs.
    bundledRules = catalogs.values().stream().filter(c -> c.domain() == PatternCatalog.Domain.LULC
        && !c.entries().isEmpty() && c.entries().stream().allMatch(e -> e.rule() != null))
        .sorted(Comparator.comparing(PatternCatalog::id)).toList();
    rationales = CatalogRationales.load();
  }

  String ruleRationale(PatternCatalog catalog, PatternCatalog.Entry entry) {
    return rationales.match(catalog, entry);
  }

  /** Includes provenance and known losses; registration does not attest semantic validity. */
  public Map<String, PatternCatalog> getCatalogs() {
    return Map.copyOf(catalogs);
  }

  private Map<String, PatternCatalog> ecosystemRules;

  /** The opt-in typed view retains the source keys of the four ENTRY_ONLY pilots. */
  public synchronized Map<String, PatternCatalog> getEcosystemRuleCatalogs() {
    requireOpen();
    if (ecosystemRules == null) ecosystemRules = EcosystemCatalogs.load(catalogs);
    return ecosystemRules;
  }

  private Map<String, PatternCatalog> available(ConfigurationRequest request) {
    if (!"RULES".equals(request.parameters().get("mode"))
        || !"ECOSYSTEM".equals(request.parameters().get("domain"))) return catalogs;
    var result = new HashMap<>(catalogs);
    result.putAll(getEcosystemRuleCatalogs());
    return result;
  }

  /** Register on the actual provider instance before configuring its worldview bridge. */
  public synchronized void bindWorldview(PatternSemantics semantics) {
    requireOpen();
    Objects.requireNonNull(semantics);
    if (semantics.worldview() == null || semantics.worldview().isBlank())
      throw new IllegalArgumentException("A semantic context needs a worldview");
    var existing = worldviews.putIfAbsent(semantics.worldview(), semantics);
    if (existing != null && existing != semantics)
      throw new IllegalStateException(
          "Unbind the existing worldview before replacing semantic access");
  }

  /** Release every bridge for this worldview when unloading it. */
  public synchronized void unbindWorldview(String worldview) {
    worldviews.remove(worldview);
    bridges.entrySet().removeIf(e -> e.getValue().request.worldview().equals(worldview));
  }

  public synchronized void registerCatalog(PatternCatalog catalog) {
    requireOpen();
    Objects.requireNonNull(catalog);
    var existing = catalogs.putIfAbsent(catalog.id(), catalog);
    if (existing != null && !existing.equals(catalog))
      throw new IllegalArgumentException("Catalog IDs are immutable; use a new versioned ID");
  }

  @Override
  public String getUrn() {
    return URN;
  }

  @Override
  public CachePolicy getCachePolicy() {
    return new CachePolicy("catalog-entry-identities-2", 0, 0, 0);
  }

  @Override
  public synchronized String configure(ConfigurationRequest request) {
    return store(buildBridge(request, worldviews.get(request.worldview()), available(request)));
  }

  @Override public synchronized String prepareConfiguration(ConfigurationRequest request) {
    return "RULES".equals(request.parameters().get("mode"))
        ? store(buildBridge(request, new PendingWorldview(request.worldview()), available(request))) : configure(request);
  }

  private String store(Bridge bridge) {
    String id = UUID.randomUUID().toString();
    bridges.put(id, bridge);
    return id;
  }

  @Override public synchronized void validateConfiguration(String id, Reasoner reasoner) {
    var old = bridge(id);
    if (!"RULES".equals(old.request.parameters().get("mode"))) return;
    var semantics = new ReasonerPatternSemantics(reasoner, old.request.worldview());
    var checked = buildBridge(old.request, semantics, old.seeds);
    semantics.sealCatalog();
    for (var e : old.entries.entrySet())
      if (!e.getValue().aliasValue.equals(checked.entries.get(e.getKey()).aliasValue))
        throw new IllegalArgumentException("Worldview changed the canonical rule for " + e.getValue().entry.sourceCode());
    bridges.put(id, checked);
    var warmup = new AuditPreview.Warmup(this, checked);
    if (AuditStore.register(reasoner, checked.request.name(),
        stop -> bridges.get(id) != checked || warmup.test(stop))) checked.audit.queued();
  }

  private Bridge buildBridge(ConfigurationRequest request, PatternSemantics context, Map<String, PatternCatalog> available) {
    requireOpen();
    if (!URN.equals(request.parameters().get("urn")))
      throw new IllegalArgumentException("Wrong LAND provider URN");
    for (var key : request.parameters().keySet())
      if (!Set.of("urn", "domain", "catalogs", "semanticBoundaries", "mediation", "mode", "repositoryEntryDefinitions", COVERAGE_COMPARISON, QuantitativeComparisonPolicy.PARAMETER, HarmonizedComparison.PARAMETER)
          .contains(key)) throw new IllegalArgumentException("Unknown LAND parameter: " + key);
    request.requireSupportedBoundaries(Set.of());
    completeCoverage(request);
    HarmonizedComparison.configured(request.parameters());
    Object mode = request.parameters().get("mode");
    boolean entriesOnly = "ENTRY_ONLY".equals(mode);
    boolean ruleAliases = "RULES".equals(mode);
    if (request.parameters().containsKey("mode") && !entriesOnly && !ruleAliases)
      throw new IllegalArgumentException("The explicit LAND mode must be ENTRY_ONLY or RULES");
    if (entriesOnly && request.parameters().containsKey("mediation"))
      throw new IllegalArgumentException("ENTRY_ONLY cannot configure pattern mediation");
    if (entriesOnly || ruleAliases)
      request =
          new ConfiguredAuthoritySnapshot(EntrySnapshotCodec.FORMAT, URN, request, new byte[] {1})
              .request();
    PatternSemantics semantics =
        entriesOnly ? new EntrySemantics(request.worldview()) : context;
    if (semantics == null)
      throw new IllegalStateException(
          "Bind semantic access for worldview " + request.worldview() + " before configuring LAND");
    boolean preparing = semantics instanceof PendingWorldview;
    if (!entriesOnly && !preparing) semantics.validate(request.rootIdentity(), PatternSemantics.Role.IDENTITY);
    MediationPolicy mediation =
        !preparing && request.parameters().containsKey("mediation")
            ? MediationPolicy.parse(request.parameters().get("mediation"), semantics)
            : MediationPolicy.disabled();
    if (!(request.parameters().get("domain") instanceof String domainName))
      throw new IllegalArgumentException("domain must be LULC or ECOSYSTEM");
    var domain = PatternCatalog.Domain.valueOf(domainName);
    // Finish the private candidate's complete joint checks before deriving hierarchy proofs.
    var batch = semantics instanceof ReasonerPatternSemantics adapter && adapter.actorOwned()
        ? adapter : null;
    if (batch != null) batch.beginJointChecks();
    Object selection = request.parameters().getOrDefault("catalogs", List.of());
    if (!(selection instanceof List<?> ids))
      throw new IllegalArgumentException("catalogs must be a list of registered catalog IDs");
    CatalogRuleEditor.requireSelected(request, ids);
    var selected = new ArrayList<PatternCatalog>();
    var entries = new LinkedHashMap<String, BoundEntry>();
    var proofs = new HashMap<String, RuleValidation>();
    var unique = new HashSet<String>();
    for (var id : ids) {
      var catalog = id instanceof String ? available.get(id) : null;
      if (catalog == null || catalog.domain() != domain || !unique.add(catalog.id()))
        throw new IllegalArgumentException("Unknown, duplicate or wrong-domain catalog: " + id);
      catalog = CatalogRuleEditor.apply(request, catalog);
      selected.add(catalog);
      for (var entry : catalog.entries()) {
        String entryId = catalog.identityCode(entry);
        String aliasValue = entryId;
        if (ruleAliases && entry.rule() == null)
          throw new IllegalArgumentException("RULES needs a typed rule for " + catalog.id() + "/" + entry.sourceCode());
        if (preparing) aliasValue = PatternRuleYaml.canonical(entry.rule());
        else if (ruleAliases || !entriesOnly && entry.definitionReview() == PatternCatalog.DefinitionReview.REVIEWED) {
          if (entry.rule() == null) validateCode(entry.definitionCode(), semantics);
          else {
            if (!(semantics instanceof RuleSemantics))
              throw new IllegalStateException("Binding typed definitions requires RuleSemantics");
            var validation = validateRule(entry.rule(), semantics);
            if (!validation.ready())
              throw new IllegalArgumentException(
                  catalog.id() + "/" + entry.sourceCode() + ": " + validation.obligations());
            if (ruleAliases) {
              aliasValue = PatternRuleYaml.canonical(validation.rule());
              if (semantics instanceof FixedRuleSemantics
                  || semantics instanceof ReasonerPatternSemantics adapter && adapter.actorOwned())
                proofs.put(aliasValue, validation);
            }
          }
        }
        entries.put(entryId, new BoundEntry(catalog, entry, aliasValue));
      }
    }
    if (batch != null) batch.finishJointChecks();
    var seeds = new LinkedHashMap<String,PatternCatalog>();
    selected.forEach(c -> seeds.put(c.id(), available.get(c.id())));
    var bridge = new Bridge(request, semantics, List.copyOf(selected), Map.copyOf(entries),
        mediation, Map.copyOf(proofs), Map.copyOf(seeds));
    if (ruleAliases && !preparing)
      selected.forEach(catalog -> validateRuleHierarchy(bridge, catalog, Map.of()));
    return bridge;
  }

  /**
   * A published class inclusion in a rule hierarchy must hold on the effective rules.
   * Test every ancestor at native thresholds. A source link alone cannot prove entailment,
   * and an intermediate proof need not be expressible in a direct comparison.
   */
  void validateRuleHierarchy(Bridge bridge, PatternCatalog catalog, Map<String, String> edits) {
    if (catalog.entries().stream().noneMatch(e -> !e.classParents().isEmpty())) return;
    var definitions = new HashMap<String, String>();
    var origins = new HashMap<String, String>();
    var entries = new HashMap<String, PatternCatalog.Entry>();
    for (var entry : catalog.entries()) {
      var id = catalog.identityCode(entry);
      var rule = edits.getOrDefault(id, bridge.entries.get(id).aliasValue());
      var code = entry.sourceCode();
      var other = origins.putIfAbsent(rule, code);
      if (other != null && !EcosystemCatalogs.projection(catalog))
        throw new IllegalArgumentException(catalog.id() + ": duplicate rule for " + other + " and " + code);
      definitions.put(code, rule);
      entries.put(code, entry);
    }
    for (var child : catalog.entries()) {
      var pending = new ArrayDeque<>(child.classParents());
      var seen = new HashSet<String>();
      while (!pending.isEmpty()) {
        var parent = pending.removeFirst();
        if (!seen.add(parent)) continue;
        var proof = compareIdentities(bridge, definitions.get(parent), definitions.get(child.sourceCode()));
        if (proof.status() == PatternComparison.Status.EQUIVALENT && EcosystemCatalogs.projection(catalog)) {
          // A genuine source specialization can add only unmodelled detail.
          pending.addAll(entries.get(parent).classParents());
          continue;
        }
        if (proof.status() != PatternComparison.Status.RIGHT_REFINES_LEFT
            || proof.rightForLeft().missingCoverage())
          throw new IllegalArgumentException(catalog.id() + "/" + child.sourceCode()
              + " must strictly refine " + parent + " by rule: " + proof.status());
        pending.addAll(entries.get(parent).classParents());
      }
    }
  }

  @Override
  public synchronized void releaseConfiguration(String id) {
    if (id != null) bridges.remove(id);
  }

  @Override
  public synchronized ConfiguredAuthoritySnapshot captureConfiguration(String id) {
    var bridge = bridge(id);
    if (!(bridge.semantics instanceof EntrySemantics) && (!(bridge.semantics instanceof ReasonerPatternSemantics adapter)
        || !adapter.actorOwned() || !"RULES".equals(bridge.request.parameters().get("mode"))))
      throw new IllegalStateException("An entry or host-validated RULES bridge is required for capture");
    return EntrySnapshotCodec.capture(bridge.request, bridge.catalogs.stream().map(c -> bridge.seeds.get(c.id())).toList());
  }

  @Override
  public synchronized String restoreConfiguration(
      ConfigurationRequest request, ConfiguredAuthoritySnapshot snapshot) {
    requireOpen();
    var originals = EntrySnapshotCodec.restore(request, snapshot);
    if (!EntrySnapshotCodec.containsOriginals(snapshot) && request.parameters().get("repositoryEntryDefinitions") instanceof Map<?,?> overrides)
      originals = originals.stream().map(c -> originalCatalog(c, overrides.get(c.id()))).toList();
    var seeds = new LinkedHashMap<String,PatternCatalog>();
    originals.forEach(c -> seeds.put(c.id(), c));
    if ("RULES".equals(request.parameters().get("mode"))) {
      return store(buildBridge(snapshot.request(), new PendingWorldview(request.worldview()), seeds));
    }
    var selected = originals.stream().map(c -> CatalogRuleEditor.apply(request, c)).toList();
    var entries = new LinkedHashMap<String, BoundEntry>();
    for (var catalog : selected)
      for (var entry : catalog.entries()) {
        String entryId = catalog.identityCode(entry);
        entries.put(entryId, new BoundEntry(catalog, entry, entryId));
      }
    String id = UUID.randomUUID().toString();
    bridges.put(
        id,
        new Bridge(
            snapshot.request(),
            new EntrySemantics(request.worldview()),
            selected,
            Map.copyOf(entries),
            MediationPolicy.disabled(), Map.of(), Map.copyOf(seeds)));
    return id;
  }

  /** Older captures folded overrides into the catalog. Only a pinned registered edition can
   * recover a replaced definition when the published override is subsequently removed. */
  private PatternCatalog originalCatalog(PatternCatalog effective, Object overrides) {
    if (!(overrides instanceof Map<?,?> codes) || codes.isEmpty()) return effective;
    var known = new HashMap<String,PatternCatalog.Entry>();
    var catalog = catalogs.get(effective.id());
    if (catalog != null && catalog.version().equals(effective.version()) &&
        catalog.metadata().sourceVersion().equals(effective.metadata().sourceVersion()))
      catalog.entries().forEach(e -> known.put(catalog.identityCode(e), e));
    var entries = effective.entries().stream().map(e -> {
      String key = effective.identityCode(e);
      if (!codes.containsKey(key)) return e;
      if (known.containsKey(key)) return known.get(key);
      return new PatternCatalog.Entry(e.alias(), e.label(), null, e.sourceCode(), e.source(), e.notes(), null,
          e.entryVerification(), PatternCatalog.DefinitionReview.ABSENT, e.aliases(), e.classParents());
    }).toList();
    return new PatternCatalog(effective.id(), effective.domain(), effective.version(), effective.source(), entries, effective.metadata());
  }

  @Override
  public synchronized void close() {
    closed = true;
    bridges.clear();
    worldviews.clear();
    catalogs.clear();
    ecosystemRules = null;
  }

  private void requireOpen() {
    if (closed) throw new IllegalStateException("LAND provider is closed");
  }

  /** Validate concepts individually, without imposing inherency or supplying identity bearers. */
  public CoverPattern validatePattern(String configurationId, String expression) {
    var bridge = bridge(configurationId);
    return validate(PatternParser.parse(expression), bridge.semantics);
  }

  CoverPattern validate(CoverPattern node, PatternSemantics semantics) {
    String concept =
        semantics.validate(
            node.concept(),
            node.isConfiguration()
                ? PatternSemantics.Role.CONFIGURATION
                : PatternSemantics.Role.IDENTITY);
    var probe = PatternParser.parse("land:Probe(" + concept + ")");
    if (probe.arguments().size() != 1
        || probe.arguments().getFirst().isConfiguration()
        || probe.arguments().getFirst().marks() != 0
        || !probe.arguments().getFirst().concept().equals(concept))
      throw new IllegalArgumentException("Semantic resolver returned a non-reference");
    return new CoverPattern(
        concept, node.marks(), node.arguments().stream().map(n -> validate(n, semantics)).toList());
  }

  public PatternComparison comparePatterns(String configurationId, String left, String right) {
    var bridge = bridge(configurationId);
    return PatternComparison.compare(
        validatePattern(configurationId, left),
        validatePattern(configurationId, right),
        bridge.semantics);
  }

  /** Validate a richer definition, retaining explicit bearer/evaluator obligations. */
  public RuleValidation validateRule(String configurationId, PatternRule rule) {
    return validateRule(rule, bridge(configurationId).semantics);
  }

  private RuleValidation ruleForCode(Bridge bridge, String code) {
    var existing = bridge.proofs.get(code);
    return existing != null ? existing : validateRule(PatternRuleYaml.decode(code), bridge.semantics);
  }

  RuleValidation validateRule(PatternRule rule, PatternSemantics semantics) {
    String composition = validate(PatternParser.parse(rule.composition()), semantics).canonical();
    return RuleValidation.validate(
        new PatternRule(
            2,
            composition,
            rule.participants(),
            rule.profiles(),
            rule.criteria(),
            rule.provenance()),
        semantics);
  }

  private String validateCode(String code, PatternSemantics semantics) {
    if (code.startsWith(PatternRuleYaml.PREFIX) && !(semantics instanceof RuleSemantics))
      throw new IllegalStateException(
          "Typed rule identities require RuleSemantics; use validateRule for a provisional definition");
    return code.startsWith(PatternRuleYaml.PREFIX)
        ? PatternRuleYaml.canonical(validateRule(PatternRuleYaml.decode(code), semantics).rule())
        : validate(PatternParser.parse(code), semantics).canonical();
  }

  /** Inspect the supplied identities themselves. An entry here denotes its source record. */
  public PatternComparison compareIdentities(String configurationId, String left, String right) {
    return compareIdentities(bridge(configurationId), left, right);
  }

  private PatternComparison compareIdentities(Bridge bridge, String left, String right) {
    return compareIdentities(bridge, left, right, false);
  }

  PatternComparison compareIdentities(Bridge bridge, String left, String right, boolean mediation) {
    if (CatalogEntryId.isEntryCode(left) || CatalogEntryId.isEntryCode(right)) {
      var target = CatalogEntryId.isEntryCode(left) ? requireEntry(bridge, left) : null;
      var candidate = CatalogEntryId.isEntryCode(right) ? requireEntry(bridge, right) : null;
      if (target != null && candidate != null)
        return compareEntries(bridge, target, candidate, target.entry.rule(), candidate.entry.rule(),
            () -> compareIdentities(bridge, target.aliasValue, candidate.aliasValue));
      return new PatternComparison(
          PatternComparison.Status.UNKNOWN,
          List.of(
              "No explicit directional source-class inclusion or reviewed cross-entry mapping"));
    }
    var semantics = bridge.semantics;
    if (semantics instanceof PendingWorldview)
      return new PatternComparison(PatternComparison.Status.UNKNOWN, List.of("Awaiting compiled worldview validation"));
    if (left.startsWith(PatternRuleYaml.PREFIX) && right.startsWith(PatternRuleYaml.PREFIX)) {
      var a = ruleForCode(bridge, left);
      var b = ruleForCode(bridge, right);
      var quantitative = mediation && a.ready() && b.ready() ? bridge.quantitative : QuantitativeComparisonPolicy.NATIVE;
      var pair = quantitative.project(a.rule(), b.rule());
      var leftRule = pair.left();
      var rightRule = pair.right();
      var comparison = completeCoverage(bridge.request) && a.ready() && b.ready()
          ? RuleComparison.compareComplete(leftRule.rule(), rightRule.rule(), semantics, bridge.closeExclusions())
          : RuleComparison.compare(leftRule.rule(), rightRule.rule(), semantics);
      if (!leftRule.advisoryReasons().isEmpty() || !rightRule.advisoryReasons().isEmpty()) {
        var explanations = new ArrayList<>(comparison.explanations());
        leftRule.advisoryReasons().forEach(x -> explanations.add("Left rule, advisory by worldview: " + x));
        rightRule.advisoryReasons().forEach(x -> explanations.add("Right rule, advisory by worldview: " + x));
        explanations.add("Quantitative comparison policy " + bridge.quantitative.fingerprint());
        comparison = new PatternComparison(comparison.status(), explanations, comparison.leftForRight(), comparison.rightForLeft());
      }
      if (comparison.status() == PatternComparison.Status.DISJOINT && !(a.ready() && b.ready()))
        return new PatternComparison(PatternComparison.Status.UNKNOWN,
            List.of("An exclusion needs validated criteria, unit bindings and bearers"));
      return comparison;
    }
    if (left.startsWith(PatternRuleYaml.PREFIX) || right.startsWith(PatternRuleYaml.PREFIX))
      return new PatternComparison(
          PatternComparison.Status.UNKNOWN,
          List.of("Composition-only and typed rule identities require an explicit bridge"));
    return PatternComparison.compare(validate(PatternParser.parse(left), semantics),
        validate(PatternParser.parse(right), semantics), semantics);
  }

  /** Source identity and lineage remain pinned even when a preview supplies edited findings. */
  private static PatternComparison compareEntries(Bridge bridge, BoundEntry target, BoundEntry candidate,
      PatternRule requested, PatternRule offered, Supplier<PatternComparison> evidence) {
    if (target == candidate)
      return new PatternComparison(PatternComparison.Status.EQUIVALENT, List.of("Same pinned source entry"));
    if (target.catalog == candidate.catalog && !candidate.entry.classParents().isEmpty()
        && target.catalog.strictlyIncludes(target.entry, candidate.entry))
      return new PatternComparison(PatternComparison.Status.RIGHT_REFINES_LEFT,
          List.of("Explicit transitive source-class inclusion in the same pinned catalog"));
    // A contradiction rules out membership. Agreement alone cannot establish a native class.
    if (bridge.semantics instanceof RuleSemantics && "RULES".equals(bridge.request.parameters().get("mode"))
        && EcosystemCatalogs.projection(target.catalog) && EcosystemCatalogs.projection(candidate.catalog)
        && (EcosystemCatalogs.hasExclusion(requested.criteria()) || EcosystemCatalogs.hasExclusion(offered.criteria()))) {
      var proof = evidence.get();
      if (proof.status() == PatternComparison.Status.DISJOINT) return proof;
    }
    return new PatternComparison(PatternComparison.Status.UNKNOWN,
        List.of("No explicit directional source-class inclusion or reviewed cross-entry mapping"));
  }

  /**
   * Git codelists publish stable entry IDs even in RULES mode. Use the same validated alias
   * as the provider codelist for semantic operations only. The bound entry already includes
   * the selected edition and any repository override, including after snapshot restoration.
   */
  private static String mediationCode(Bridge binding, String target, String id) {
    // Positive findings can support a dependency. They cannot establish membership
    // of a native class. In that direction retain both source keys for lineage proofs.
    if (CatalogEntryId.isEntryCode(target) && EcosystemCatalogs.projection(requireEntry(binding, target).catalog()))
      return id;
    if (!(binding.semantics instanceof PendingWorldview)
        && "RULES".equals(binding.request.parameters().get("mode"))
        && CatalogEntryId.isEntryCode(id))
      return requireEntry(binding, id).aliasValue();
    return id;
  }

  @Override
  public Subsumption subsumption(String configurationId, String targetId, String candidateId) {
    var bound = bridge(configurationId);
    if (bound.semantics instanceof PendingWorldview) return Subsumption.UNKNOWN;
    try {
      var proof = compareIdentities(bound, mediationCode(bound, targetId, targetId), mediationCode(bound, targetId, candidateId));
      if (proof.status() == PatternComparison.Status.DISJOINT || proof.rightForLeft().missingCoverage())
        return Subsumption.INCOMPATIBLE;
      return proof.status() == PatternComparison.Status.EQUIVALENT
              || proof.status() == PatternComparison.Status.RIGHT_REFINES_LEFT
          ? Subsumption.SUBSUMES
          : Subsumption.UNKNOWN;
    } catch (IllegalArgumentException failure) {
      return Subsumption.UNKNOWN;
    }
  }

  @Override
  public SemanticDistance semanticDistance(
      String configurationId, String targetId, String candidateId) {
    var bound = bridge(configurationId);
    if (bound.semantics instanceof PendingWorldview)
      return SemanticDistance.unknown("Awaiting compiled worldview validation");
    String target, candidate;
    PatternComparison comparison;
    try {
      target = mediationCode(bound, targetId, targetId);
      candidate = mediationCode(bound, targetId, candidateId);
      comparison = compareIdentities(bound, target, candidate, true);
    } catch (IllegalArgumentException failure) {
      if (!CatalogEntryId.isEntryCode(targetId) && !CatalogEntryId.isEntryCode(candidateId)) throw failure;
      return SemanticDistance.unknown("Entry identity is malformed or not selected by this bridge");
    }
    boolean entryRoute = CatalogEntryId.isEntryCode(target) || CatalogEntryId.isEntryCode(candidate);
    return directionalDistance(comparison, entryRoute, false, bound.mediation,
        () -> mediate(bound, target, candidate, comparison, targetId, candidateId));
  }

  /** Return null only for rule comparisons for which quantitative mediation might be needed. */
  private static SemanticDistance exactDistance(PatternComparison comparison, boolean entryRoute,
      boolean candidateIsLeft, MediationPolicy policy) {
    var direction = candidateIsLeft ? comparison.leftForRight() : comparison.rightForLeft();
    if (direction.missingCoverage())
      return new SemanticDistance(DistanceStatus.INCOMPATIBLE, -1,
          java.util.stream.Stream.concat(direction.reasons().stream(), advisoryExplanations(comparison)).toList());
    if (comparison.status() == PatternComparison.Status.DISJOINT && policy.thresholdTolerances().isEmpty())
      return new SemanticDistance(DistanceStatus.INCOMPATIBLE, -1, comparison.explanations());
    if (comparison.status() == PatternComparison.Status.EQUIVALENT)
      return new SemanticDistance(DistanceStatus.COMPATIBLE, 0, comparison.explanations());
    if (comparison.status() == (candidateIsLeft ? PatternComparison.Status.LEFT_REFINES_RIGHT : PatternComparison.Status.RIGHT_REFINES_LEFT))
      return new SemanticDistance(DistanceStatus.COMPATIBLE, Math.max(1, direction.refinementDistance()),
          java.util.stream.Stream.concat(comparison.explanations().stream(), direction.reasons().stream()).toList());
    if (entryRoute)
      return SemanticDistance.unknown(
          "No reviewed mapping between these source entries or definitions");
    return null;
  }

  private static SemanticDistance directionalDistance(PatternComparison comparison, boolean entryRoute,
      boolean candidateIsLeft, MediationPolicy policy, Supplier<MediationResult> fuzzy) {
    var exact = exactDistance(comparison, entryRoute, candidateIsLeft, policy);
    if (exact != null) return exact;
    var direction = candidateIsLeft ? comparison.leftForRight() : comparison.rightForLeft();
    var result = fuzzy.get();
    var explanation = new ArrayList<>(result.explanations());
    advisoryExplanations(comparison).forEach(explanation::add);
    explanation.addAll(direction.reasons());
    var fit = result.overlap() == null ? null : result.overlap().lower();
    for (var criterion : result.thresholds()) {
      var bounds = candidateIsLeft ? criterion.leftForRight() : criterion.rightForLeft();
      fit = fit.min(bounds.lower());
      explanation.add(criterion.observable() + " candidate-to-target fit " + bounds
          + " with half-width " + criterion.halfWidth() + " " + criterion.unit());
    }
    explanation.add(
        "Mediation policy " + result.policyFingerprint() + "; overlap=" + result.overlap());
    if (comparison.status() == PatternComparison.Status.DISJOINT && result.overlap() != null
        && result.overlap().upper().signum() == 0)
      return new SemanticDistance(DistanceStatus.INCOMPATIBLE, -1, explanation);
    if (result.status() != MediationResult.Status.DEFINED
        || !(candidateIsLeft ? result.leftAdmittedForRight() : result.rightAdmittedForLeft()))
      return new SemanticDistance(DistanceStatus.UNKNOWN, -1, explanation);
    if (result.leftEntailsRight() && result.rightEntailsLeft())
      return new SemanticDistance(DistanceStatus.COMPATIBLE, 0, explanation);
    int distance =
        java.math.BigDecimal.ONE
            .subtract(fit)
            .multiply(new java.math.BigDecimal("100"))
            .setScale(0, java.math.RoundingMode.CEILING)
            .intValueExact();
    return new SemanticDistance(
        DistanceStatus.COMPATIBLE, Math.clamp(distance + direction.refinementDistance(), 1, 100), explanation);
  }

  private static java.util.stream.Stream<String> advisoryExplanations(PatternComparison comparison) {
    return comparison.explanations().stream().filter(x -> x.contains("advisory by worldview:")
        || x.startsWith("Quantitative comparison policy "));
  }

  /** Immutable snapshot. Changing a policy requires configuring a new independent bridge. */
  public MediationPolicy getMediationPolicy(String configurationId) {
    return bridge(configurationId).mediation;
  }

  /**
   * Symmetric fuzzy overlap plus both directional proofs/admissions; never substitutes overlap for
   * entailment.
   */
  public MediationResult mediate(String configurationId, String left, String right) {
    var bridge = bridge(configurationId);
    var a = mediationCode(bridge, left, left);
    var b = mediationCode(bridge, left, right);
    return mediate(bridge, a, b, compareIdentities(bridge, a, b, true), left, right);
  }

  private MediationResult mediate(Bridge bridge, String left, String right, PatternComparison exact,
      String sourceLeft, String sourceRight) {
    if (bridge.semantics instanceof PendingWorldview || CatalogEntryId.isEntryCode(left) || CatalogEntryId.isEntryCode(right))
      return new MediationResult(
          MediationResult.Status.UNKNOWN,
          null,
          MediationResult.OverlapDecision.UNASSESSED,
          false,
          false,
          false,
          false,
          exact,
          bridge.mediation,
          bridge.mediation.fingerprint(),
          bridge.semantics.worldview(),
          sourceLeft,
          sourceRight,
          List.of(),
          List.of(
               bridge.semantics instanceof PendingWorldview ? "Awaiting compiled worldview validation"
                   : "Source-entry annotations do not supply executable fuzzy definitions or reviewed mappings"));
    boolean a = left.startsWith(PatternRuleYaml.PREFIX),
        b = right.startsWith(PatternRuleYaml.PREFIX);
    if (a != b)
      return new MediationResult(
          MediationResult.Status.UNKNOWN,
          null,
          MediationResult.OverlapDecision.UNASSESSED,
          false,
          false,
          false,
          false,
          exact,
          bridge.mediation,
          bridge.mediation.fingerprint(),
          bridge.semantics.worldview(),
          sourceLeft,
          sourceRight,
          List.of(),
          List.of("Expression-only and typed-rule identities require an explicit semantic bridge"));
    RuleValidation ar = a ? ruleForCode(bridge, left) : null;
    RuleValidation br = b ? ruleForCode(bridge, right) : null;
    boolean projected = false;
    if (ar != null && ar.ready() && br.ready() && bridge.quantitative.active()) {
      var pair = bridge.quantitative.project(ar.rule(), br.rule());
      projected = pair.left().rule() != ar.rule() || pair.right().rule() != br.rule();
      ar = projectedProof(pair.left(), ar);
      br = projectedProof(pair.right(), br);
    }
    CoverPattern ap =
        a ? PatternParser.parse(ar.rule().composition()) : validate(PatternParser.parse(left), bridge.semantics);
    CoverPattern bp =
        b ? PatternParser.parse(br.rule().composition()) : validate(PatternParser.parse(right), bridge.semantics);
    return FuzzyMediation.compare(ap, bp, ar, br, bridge.semantics, bridge.mediation, exact,
        bridge.closeExclusions() && ar != null && ar.ready() && br.ready(),
        projected || !left.equals(sourceLeft) ? sourceLeft : null,
        projected || !right.equals(sourceRight) ? sourceRight : null);
  }

  private static RuleValidation projectedProof(QuantitativeComparisonPolicy.Projection projection, RuleValidation proof) {
    if (projection.rule() == proof.rule()) return proof;
    return new RuleValidation(projection.rule(), proof.obligations(), proof.dependencies());
  }

  /** One exact comparison and at most one fuzzy evaluation supply both matrix directions. */
  record CrosswalkPair(SemanticDistance forward, SemanticDistance reverse, PatternComparison exact, MediationResult fuzzy) {}

  /**
   * The two directions need not compare the same identities. A native request uses the
   * pinned entries, a dependency uses the rule proof. Compare the effective findings once,
   * retaining that proof for diagnosis even when neither direction can issue a source class.
   */
  CrosswalkPair ecosystemPair(Bridge local, CrosswalkPreview.Evidence left, CrosswalkPreview.Evidence right) {
    boolean sourceNative = EcosystemCatalogs.projection(left.origin().catalog());
    boolean targetNative = EcosystemCatalogs.projection(right.origin().catalog());
    boolean bothNative = sourceNative && targetNative;
    if (!bothNative && (local.mediation.enabled() || local.quantitative.active())) {
      var pair = crosswalkPair(local, left.identity(), right.identity());
      if (!sourceNative && !targetNative) return pair;
      return new CrosswalkPair(targetNative ? membership(local, right, left, pair.exact()) : pair.forward(),
          sourceNative ? membership(local, left, right, pair.exact()) : pair.reverse(), pair.exact(), pair.fuzzy());
    }
    // Decoding and normalizing a rule per matrix cell dominates the cost of large inventories.
    // The preview has already validated and decoded each canonical rule.
    var exact = completeCoverage(local.request)
        ? RuleComparison.compareCanonicalComplete(left.rule(), right.rule(), local.semantics, false)
        : RuleComparison.compareOpen(left.canonical(), right.canonical(), local.semantics);
    return new CrosswalkPair(
        targetNative ? membership(local, right, left, exact) : evidenceDistance(exact, true, local.mediation),
        sourceNative ? membership(local, left, right, exact) : evidenceDistance(exact, false, local.mediation),
        exact, null);
  }

  private static SemanticDistance membership(Bridge local, CrosswalkPreview.Evidence target,
      CrosswalkPreview.Evidence candidate, PatternComparison exact) {
    var proof = compareEntries(local, target.origin(), candidate.origin(), target.rule(), candidate.rule(), () -> exact);
    return exactDistance(proof, true, false, local.mediation);
  }

  private static SemanticDistance evidenceDistance(PatternComparison exact, boolean forward, MediationPolicy disabled) {
    var result = exactDistance(exact, false, forward, disabled);
    return result != null ? result : SemanticDistance.unknown("The required findings are not established. Fuzzy mediation is disabled.");
  }

  CrosswalkPair crosswalkPair(Bridge local, String source, String target) {
    var exact = compareIdentities(local, source, target, true);
    boolean entries = CatalogEntryId.isEntryCode(source) || CatalogEntryId.isEntryCode(target);
    if (entries && exact.status() == PatternComparison.Status.UNKNOWN) {
      var reversed = compareIdentities(local, target, source);
      if (reversed.status() == PatternComparison.Status.RIGHT_REFINES_LEFT)
        exact = new PatternComparison(PatternComparison.Status.LEFT_REFINES_RIGHT, reversed.explanations());
    }
    var fuzzy = entries || exact.status() == PatternComparison.Status.EQUIVALENT
        || exact.status() == PatternComparison.Status.DISJOINT && local.mediation.thresholdTolerances().isEmpty()
        ? null : mediate(local, source, target, exact, source, target);
    return new CrosswalkPair(directionalDistance(exact, entries, true, local.mediation, () -> fuzzy),
        directionalDistance(exact, entries, false, local.mediation, () -> fuzzy), exact, fuzzy);
  }

  @Override public String preview(String configurationId, String page, String json, Reasoner reasoner, PreviewData published) {
    boolean status = "audit-status".equals(page);
    if (!"crosswalking".equals(page) && !"audit".equals(page) && !status)
      throw new UnsupportedOperationException("Unknown LAND preview");
    var binding = bridge(configurationId);
    if ("audit".equals(page) || status) {
      if (binding.semantics instanceof PendingWorldview)
        throw new PreviewInputException("Catalog audit requires the compiled worldview.");
      return status ? AuditPreview.status(binding, json) : AuditPreview.execute(this, binding, json, published);
    }
    String revision = UUID.nameUUIDFromBytes(configurationId.getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString();
    return new CrosswalkPreview(this, binding, revision, reasoner, published).execute(json);
  }

  /** Validate against this binding's worldview and policies without storing or publishing a configuration. */
  Bridge bundledReview(Bridge binding) {
    var seeds = new LinkedHashMap<String, PatternCatalog>();
    if ("ECOSYSTEM".equals(binding.request.parameters().get("domain")))
      seeds.putAll(new TreeMap<>(getEcosystemRuleCatalogs()));
    else bundledRules.forEach(c -> seeds.put(c.id(), c));
    // When every effective catalog matches the seed, a restored actor has already checked
    // the same rules. Keep the review revision and its preview state separate.
    if (binding.catalogs.size() == seeds.size() && binding.catalogs.stream().allMatch(c -> EntrySnapshotCodec.sameCatalog(c, seeds.get(c.id())))
        && binding.entries.values().stream().allMatch(entry -> binding.proofs.containsKey(entry.aliasValue)))
      return new Bridge(binding.request, binding.semantics, List.copyOf(seeds.values()), binding.entries,
          binding.mediation, binding.proofs, binding.origins, binding.seeds, binding.quantitative, new AuditPreview.State());
    var request = binding.request;
    var parameters = new LinkedHashMap<>(request.parameters());
    parameters.remove("repositoryEntryDefinitions");
    parameters.put("catalogs", List.copyOf(seeds.keySet()));
    return buildBridge(new ConfigurationRequest(request.worldview(), request.name(), request.rootIdentity(), parameters),
        binding.semantics, seeds);
  }

  public record AuditFinding(String left, String right, PatternComparison comparison) {}

  /**
   * Diagnostic definition audit only, never entry equivalence or mediation authorization. UNKNOWN
   * pairs are unresolved. Cost is quadratic in entry count.
   */
  public List<AuditFinding> auditCatalog(String configurationId, String catalogId) {
    var bridge = bridge(configurationId);
    var catalog =
        bridge.catalogs.stream()
            .filter(c -> c.id().equals(catalogId))
            .findFirst()
            .orElseThrow(
                () -> new IllegalArgumentException("Catalog is not selected by this bridge"));
    var findings = new ArrayList<AuditFinding>();
    for (int i = 0; i < catalog.entries().size(); i++)
      for (int j = i + 1; j < catalog.entries().size(); j++) {
        var a = catalog.entries().get(i);
        var b = catalog.entries().get(j);
        PatternComparison comparison;
        try {
          comparison =
              a.definitionCode() == null || b.definitionCode() == null
                  ? new PatternComparison(
                      PatternComparison.Status.UNKNOWN, List.of("Optional definition absent"))
                  : compareIdentities(configurationId, a.definitionCode(), b.definitionCode());
        } catch (RuntimeException failure) {
          comparison =
              new PatternComparison(
                  PatternComparison.Status.UNKNOWN,
                  List.of("Optional definition cannot be validated"));
        }
        findings.add(new AuditFinding(a.alias(), b.alias(), comparison));
      }
    return List.copyOf(findings);
  }

  @Override
  public Identity resolveIdentity(String configurationId, String identityId) {
    var bridge = bridge(configurationId);
    if (identityId != null && (bridge.entries.containsKey(identityId) || bridge.proofs.containsKey(identityId))) {
      var cache = bridge.identities.resolved;
      var known = cache.get(identityId);
      if (known != null) return known;
      var identity = describeIdentity(bridge, identityId);
      if (identity.getNotifications().isEmpty()) {
        var existing = cache.putIfAbsent(identityId, identity);
        if (existing != null) return existing;
      }
      return identity;
    }
    return describeIdentity(bridge, identityId);
  }

  private Identity describeIdentity(Bridge bridge, String identityId) {
    try {
      if (CatalogEntryId.isEntryCode(identityId)) {
        var bound = requireEntry(bridge, identityId);
        return new LandIdentity(
            identityId,
            conceptName(identityId),
            bridge.request.name(),
            bridge.request.rootIdentity(),
            entryDescription(bound.catalog(), bound.entry()),
            bound.entry().label(),
            AuthorityIdentitySyntax.encode(bridge.request.name(), identityId),
            List.of(),
            bound.entry().classParents().stream()
                .map(
                    parent ->
                        new CatalogEntryId(
                                bound.catalog().id(),
                                bound.catalog().version(),
                                bound.catalog().metadata().sourceVersion(),
                                parent)
                            .code())
                .toList());
      }
      boolean pending = bridge.semantics instanceof PendingWorldview;
      if (pending && !bridge.origins.containsKey(identityId))
        return failure(bridge, identityId, "Unknown staged catalog code");
      String canonical = pending || bridge.proofs.containsKey(identityId)
          ? identityId : validateCode(identityId, bridge.semantics);
      var descriptions = new ArrayList<String>();
      if (!pending && canonical.startsWith(PatternRuleYaml.PREFIX)) {
        var validation = ruleForCode(bridge, canonical);
        descriptions.add(
            validation.ready()
                ? "Typed rule semantic checks completed; observations and evaluator bindings remain separate."
                : "Provisional typed definition. Outstanding obligations:\n\n- "
                    + String.join("\n- ", validation.obligations()));
      }
      var origins = bridge.origins.getOrDefault(canonical, List.of());
      String label;
      if (!origins.isEmpty()) {
        label = String.join(" / ", origins.stream().map(b -> b.entry.label()).distinct().toList());
        origins.forEach(b -> descriptions.add(entryDescription(b.catalog, b.entry)));
      } else if (canonical.startsWith(PatternRuleYaml.PREFIX)) {
        var rule = PatternRuleYaml.decode(canonical);
        label = RuleDescription.name(PatternParser.parse(rule.composition()).concept());
        descriptions.addFirst(RuleDescription.describe(rule));
      } else {
        label = RuleDescription.name(PatternParser.parse(canonical).concept());
        descriptions.addFirst(RuleDescription.describeCover(canonical));
      }
      return new LandIdentity(
          canonical,
          conceptName(canonical),
          bridge.request.name(),
          bridge.request.rootIdentity(),
          String.join("\n\n", descriptions),
          label,
          AuthorityIdentitySyntax.encode(bridge.request.name(), canonical),
          List.of());
    } catch (RuntimeException e) {
      return failure(bridge, identityId, e.getMessage());
    }
  }

  @Override
  public Identity reconcile(String configurationId, Map<String, String> fields) {
    var bridge = bridge(configurationId);
    if (fields == null
        || fields.isEmpty()
        || !Set.of(
                "expression",
                "entry",
                "alias",
                "name",
                "code",
                "catalog",
                "revision",
                "sourceEdition")
            .containsAll(fields.keySet())
        || fields.values().stream().anyMatch(value -> value == null || value.isBlank()))
      return failure(
          bridge,
          "",
          "Use a direct expression, entry envelope, or one exact alias/name/code selector");
    if (fields.containsKey("expression") || fields.containsKey("entry")) {
      if (fields.size() != 1)
        return failure(bridge, "", "Direct identity selectors must be used alone");
      boolean entry = fields.containsKey("entry");
      String code = fields.get(entry ? "entry" : "expression");
      if (entry != CatalogEntryId.isEntryCode(code))
        return failure(bridge, "", "Entry and direct-definition routes are separate");
      return resolveIdentity(configurationId, code);
    }
    if (List.of("alias", "name", "code").stream().filter(fields::containsKey).count() != 1)
      return failure(bridge, "", "Choose one exact alias, name or source code");
    var matches = new TreeSet<String>();
    for (var bound : bridge.entries.entrySet()) {
      var catalog = bound.getValue().catalog();
      var entry = bound.getValue().entry();
      if (fields.containsKey("catalog") && !catalog.id().equals(fields.get("catalog"))
          || fields.containsKey("revision") && !catalog.version().equals(fields.get("revision"))
          || fields.containsKey("sourceEdition")
              && !catalog.metadata().sourceVersion().equals(fields.get("sourceEdition"))) continue;
      boolean alias =
          fields.containsKey("alias")
              && (entry.alias().equals(fields.get("alias"))
                  || entry.aliases().contains(fields.get("alias")));
      boolean name =
          fields.containsKey("name")
              && (entry.label().equals(fields.get("name"))
                  || entry.alias().equals(fields.get("name"))
                  || entry.aliases().contains(fields.get("name")));
      if (fields.containsKey("alias") && alias
          || fields.containsKey("name") && name
          || fields.containsKey("code") && entry.sourceCode().equals(fields.get("code")))
        matches.add(bound.getKey());
    }
    return matches.size() == 1
        ? resolveIdentity(configurationId, bridge.entries.get(matches.first()).publicId(matches.first()))
        : failure(
            bridge,
            "",
            "Exact selector is absent or ambiguous; pin catalog/revision/source edition");
  }

  @Override
  public List<Identity> search(String query, String subAuthority, String configurationId) {
    var bridge = bridge(configurationId);
    if (subAuthority != null && !subAuthority.isBlank())
      throw new IllegalArgumentException("LAND has no sub-authorities");
    if (query == null || query.isBlank())
      throw new IllegalArgumentException("A search query is required");
    String q = query.toLowerCase(Locale.ROOT);
    var matches = new TreeSet<String>();
    for (var catalog : bridge.catalogs)
      for (var entry : catalog.entries())
        if ((catalog.id()
                + " "
                + Objects.toString(entry.sourceCode(), "")
                + " "
                + entry.alias()
                + " "
                + entry.label()
                + " "
                + String.join(" ", entry.aliases()))
            .toLowerCase(Locale.ROOT)
            .contains(q)) matches.add(catalog.identityCode(entry));
    return matches.stream().map(id -> bridge.entries.get(id).publicId(id)).distinct().limit(100)
        .map(id -> resolveIdentity(configurationId, id)).toList();
  }

  @Override
  public Map<String, Codelist> getCodelists(String configurationId) {
    var bridge = bridge(configurationId);
    var result = new LinkedHashMap<String, Codelist>();
    for (var catalog : bridge.catalogs) {
      var list = new CodelistImpl();
      list.setName(catalog.id());
      list.setUrn(URN + ":" + catalog.id() + ":" + catalog.version());
      list.setAuthorityId(bridge.request.name());
      list.setWorldview(bridge.request.worldview());
      list.setDescription(
          (catalog.metadata().tentative() ? "TENTATIVE TEST DATA. " : "")
              + catalog.metadata().title()
              + "; translation "
              + catalog.version()
              + "; source edition: "
              + catalog.metadata().sourceVersion()
              + "; source: "
              + catalog.source()
              + ("RULES".equals(bridge.request.parameters().get("mode"))
                  ? "\n\nAliases resolve to typed class interpretations validated in this worldview." : "")
              + "\n\n"
              + String.join("\n\n", catalog.metadata().notes()));
      list.setEntries(
          catalog.entries().stream()
              .map(
                  entry ->
                      new CodelistImpl.Entry(
                          bridge.request.name(),
                          entry.alias(),
                          bridge.entries.get(catalog.identityCode(entry)).publicId(catalog.identityCode(entry)),
                          entryDescription(catalog, entry),
                          true))
              .toList());
      result.put(catalog.id(), list);
    }
    return Collections.unmodifiableMap(result);
  }

  private BoundEntry editableEntry(Bridge bridge, String listId, String code) {
    var entry = requireEntry(bridge, code);
    if (!entry.catalog().id().equals(listId) || entry.entry().rule() == null)
      throw new IllegalArgumentException("This catalog entry has no interpretation rule");
    return entry;
  }

  @Override public EntryEditor codelistEntryEditor(String configurationId, String listId, String code) {
    var entry = editableEntry(bridge(configurationId), listId, code).entry();
    return new EntryEditor("Interpretation rule · " + entry.label(), CatalogRuleEditor.schema(),
        CatalogRuleEditor.json(entry.rule()));
  }

  @Override public String validateCodelistEntry(String configurationId, String listId, String code, String json) {
    var bridge = bridge(configurationId);
    var bound = editableEntry(bridge, listId, code);
    var rule = CatalogRuleEditor.parse(json);
    if ("RULES".equals(bridge.request.parameters().get("mode"))) {
      var checked = validateRule(rule, bridge.semantics);
      if (!checked.ready()) throw new IllegalArgumentException("Unresolved rule obligations: " + checked.obligations());
      var identity = PatternRuleYaml.canonical(checked.rule());
      validateEdit(bridge, bound.catalog(), Map.of(code, identity), identity);
    }
    return CatalogRuleEditor.json(rule);
  }

  /** Check the diagnosis itself, even when native membership is guaranteed by a pinned code. */
  void validateEdit(Bridge bridge, PatternCatalog catalog, Map<String, String> edits, String identity) {
    var self = crosswalkPair(bridge, identity, identity);
    if (self.forward().status() != DistanceStatus.COMPATIBLE || self.forward().distance() != 0
        || self.reverse().status() != DistanceStatus.COMPATIBLE || self.reverse().distance() != 0)
      throw new IllegalArgumentException("This rule does not match itself at distance zero.");
    validateRuleHierarchy(bridge, catalog, edits);
  }

  @Override
  public Map<String, CodelistDefinition> getCodelistDefinitions(String configurationId) {
    var bridge = bridge(configurationId);
    var result = new LinkedHashMap<String, CodelistDefinition>();
    getCodelists(configurationId)
        .forEach(
            (id, list) ->
                result.put(
                    id,
                    new CodelistDefinition(
                        list,
                        bridge.catalogs.stream()
                            .filter(c -> c.id().equals(id))
                            .findFirst()
                            .orElseThrow()
                            .metadata()
                            .acceptsProposals())));
    return Map.copyOf(result);
  }

  @Override
  public Authority subAuthority(String catalog) {
    throw new IllegalArgumentException("Use separate LAND bridges and codelists");
  }

  @Override
  public Capabilities getCapabilities() {
    return new Capabilities() {
      @Override
      public String getDescription() {
        return "Worldview-validated earth-cover patterns and curated legend translations";
      }

      @Override
      public boolean isSearchable() {
        return true;
      }

      @Override
      public boolean isFuzzy() {
        return false;
      }

      @Override
      public boolean isSemanticDistanceSupported() {
        return true;
      }

      @Override
      public boolean isReconciliationSupported() {
        return true;
      }

      @Override
      public List<Pair<String, String>> getSubAuthorities() {
        return List.of();
      }

      @Override
      public List<String> getDocumentationFormats() {
        return List.of();
      }

      @Override
      public String getWorldview() {
        return null;
      }
    };
  }

  private Bridge bridge(String id) {
    var bridge = id == null ? null : bridges.get(id);
    if (bridge == null)
      throw new IllegalArgumentException("Unknown or released LAND configuration");
    return bridge;
  }

  private static BoundEntry requireEntry(Bridge bridge, String code) {
    CatalogEntryId.decode(code);
    var entry = bridge.entries.get(code);
    if (entry == null)
      throw new IllegalArgumentException(
          "Entry catalog, revision, source edition or exact code is not selected");
    return entry;
  }

  private Identity failure(Bridge bridge, String id, String message) {
    return new LandIdentity(
        id,
        null,
        bridge.request.name(),
        null,
        message,
        id,
        null,
        List.of(Notification.error("LAND: " + message)));
  }

  private static String entryDescription(PatternCatalog catalog, PatternCatalog.Entry entry) {
    String pattern = entry.rule() != null ? RuleDescription.describe(entry.rule())
        : entry.expression() == null ? "" : RuleDescription.describeCover(entry.expression());
    return (pattern.isEmpty() ? "" : pattern + "\n\n") + (catalog.metadata().tentative() ? "**Tentative test translation.** " : "")
        + entry.label()
        + " ("
        + catalog.id()
        + (entry.sourceCode() == null ? "" : ", source code " + entry.sourceCode())
        + "). "
        + "Source edition: "
        + catalog.metadata().sourceVersion()
        + ". "
        + "[Source]("
        + (entry.source() == null ? catalog.source() : entry.source())
        + ").\n\n"
        + "Entry verification: "
        + entry.entryVerification()
        + "; definition review: "
        + entry.definitionReview()
        + ". "
        + "Only explicit class-inclusion ancestry authorizes source-entry refinement; no cross-scheme mapping is implied.\n\n"
        + String.join("\n\n", entry.notes());
  }

  private static String conceptName(String canonical) {
    try {
      return (CatalogEntryId.isEntryCode(canonical) ? "Entry_" : "Pattern_")
          + HexFormat.of()
              .formatHex(
                  MessageDigest.getInstance("SHA-256")
                      .digest(canonical.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }
}
