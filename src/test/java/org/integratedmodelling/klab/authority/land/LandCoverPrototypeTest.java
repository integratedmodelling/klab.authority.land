package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;
import static org.integratedmodelling.klab.authority.land.RuleEvaluation.Truth.*;

import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.eclipse.xtext.parser.IParser;
import org.integratedmodelling.klab.api.services.Authority;
import org.integratedmodelling.klab.data.mediation.UnitServiceImpl;
import org.integratedmodelling.languages.WorldviewStandaloneSetup;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class LandCoverPrototypeTest {
  private static final String CLC = "corine_2018_rules_v1";
  private static final String IGBP = "igbp_modis61_rules_v1";
  private static final String WC = "worldcover_2021_rules_v1";
  private static final String PATCH = "landcover:CoverPatch";
  private static final List<String> CATALOGS = List.of(CLC, IGBP, WC);
  private static final Pattern DOCUMENTED_RULE = Pattern.compile("(?ms)^```text\\n([^\\n]+)\\n(.+?)\\n```$");
  private static LandAuthority authority;
  private static String bridge;
  private static Vocabulary vocabulary;

  /** Offline fixture for the proposed vocabulary. The deployed bridge supplies a Reasoner. */
  private static class Vocabulary implements RuleSemantics {
    private record Declaration(String type, String clauses) {}
    private final Map<String, Declaration> declarations = new HashMap<>();
    private final UnitServiceImpl units = new UnitServiceImpl();

    Vocabulary(String source) {
      var matcher = Pattern.compile("(?m)^(\\w+) (\\w+)\\s+\"[^\"]*\"([^;]*);").matcher(source);
      while (matcher.find()) {
        assertNull(declarations.put("landcover:" + matcher.group(2),
            new Declaration(matcher.group(1), matcher.group(3).trim())));
      }
    }

    public String worldview() { return "prototype.test"; }
    public String validate(String reference, Role role) {
      return validateTyped(reference, role.name());
    }
    public String validateTyped(String ref, String type) {
      var d = declarations.get(ref);
      String expected = type.equals("SUBSTANTIAL") ? "thing" : type.toLowerCase(Locale.ROOT);
      if (d == null || !d.type.equals(expected))
        throw new IllegalArgumentException("Missing " + type + " declaration for " + ref);
      return ref;
    }
    public String validateObservable(String ref) {
      var d = declarations.get(ref);
      if (d == null || !Set.of("quantity", "length", "duration", "area").contains(d.type))
        throw new IllegalArgumentException("Missing numeric observable " + ref);
      return ref;
    }
    public boolean validateObservableBinding(String ref, String bearer, String unit) {
      var d = declarations.get(ref);
      if (!PATCH.equals(bearer) || !d.clauses.contains(" of " + PATCH)) return false;
      String nativeUnit = metadata(ref, "odo:unit");
      return nativeUnit != null && units.isCompatible(units.getUnit(nativeUnit), units.getUnit(unit));
    }
    private String metadata(String ref, String key) {
      var matcher = Pattern.compile("\"" + Pattern.quote(key) + "\": \"([^\"]+)\"").matcher(declarations.get(ref).clauses);
      return matcher.find() ? matcher.group(1) : null;
    }
    public boolean sameUnaryArgumentContract(String a, String b) {
      String contract = metadata(a, UNARY_ARGUMENT_CONTRACT);
      return contract != null && contract.equals(metadata(b, UNARY_ARGUMENT_CONTRACT));
    }
    public String negatedAttribute(String ref) {
      return declarations.get(ref).clauses.contains("deniable") ? "not " + ref : null;
    }
    public boolean validateAttribution(String bearer, List<String> assertions) {
      return PATCH.equals(bearer) && assertions.stream().allMatch(p -> {
        var d = declarations.get(p.replace("not ", ""));
        return d != null && d.clauses.contains("applies to " + PATCH)
            && !(p.startsWith("not ") && assertions.contains(p.substring(4)));
      });
    }
    public Relation relate(String a, String b) {
      return a.equals(b) ? Relation.EQUIVALENT : specializes(a, b) ? Relation.NARROWER
          : specializes(b, a) ? Relation.BROADER : Relation.UNKNOWN;
    }
    private boolean specializes(String a, String b) {
      var d = declarations.get(a);
      if (d == null || !d.clauses.startsWith("is ")) return false;
      String parents = d.clauses.substring(3).split("\\s+metadata\\s+", 2)[0];
      for (String parent : parents.split(" and ")) {
        if (parent.equals(b) || specializes(parent, b)) return true;
      }
      return false;
    }
  }

  private static Authority.ConfigurationRequest request(List<String> catalogs, String mode) {
    var params = new HashMap<String, Object>();
    params.put("urn", LandAuthority.URN);
    params.put("domain", "LULC");
    params.put("catalogs", catalogs);
    if (mode != null) params.put("mode", mode);
    if ("RULES".equals(mode)) params.put("mediation", Map.of("version", MediationPolicy.VERSION));
    return new Authority.ConfigurationRequest("prototype.test", "LAND", "landcover:CoverType", params);
  }

  @BeforeAll static void configure() throws Exception {
    String source;
    try (var in = LandCoverPrototypeTest.class.getResourceAsStream("/vocabularies/landcover.kwv")) {
      source = new String(Objects.requireNonNull(in).readAllBytes(), StandardCharsets.UTF_8);
    }
    var parser = new WorldviewStandaloneSetup().createInjectorAndDoEMFRegistration().getInstance(IParser.class);
    var parsed = parser.parse(new StringReader(source));
    var errors = new ArrayList<String>();
    parsed.getSyntaxErrors().forEach(e -> errors.add("Line " + e.getStartLine() + " " + e.getSyntaxErrorMessage()));
    assertFalse(parsed.hasSyntaxErrors(), errors.toString());
    vocabulary = new Vocabulary(source);
    authority = new LandAuthority();
    authority.bindWorldview(vocabulary);
    bridge = authority.configure(request(CATALOGS, "RULES"));
  }

  private static String code(String catalog, String sourceCode) {
    var result = authority.reconcile(bridge, Map.of("catalog", catalog, "code", sourceCode));
    assertTrue(result.getNotifications().isEmpty(), result.getDescription());
    return result.getId();
  }

  @Test void everyDocumentedRuleIsReachableThroughTheCodelist() throws Exception {
    var lists = authority.getCodelists(bridge);
    var guides = Map.of(CLC, "CORINE", IGBP, "IGBP", WC, "WORLDCOVER");
    for (var id : CATALOGS) {
      var catalog = authority.getCatalogs().get(id);
      var guide = Files.readString(Path.of("docs", "landcover", guides.get(id) + ".md")).replace("\r\n", "\n");
      var distinct = new HashSet<String>();
      for (var entry : catalog.entries()) {
        String value = (String) lists.get(id).value(entry.alias());
        assertTrue(distinct.add(value), entry.alias());
        assertEquals(value, code(id, entry.sourceCode()));
        assertEquals(value, authority.resolveIdentity(bridge, value).getId());
        assertTrue(authority.validateRule(bridge, entry.rule()).ready());
        assertEquals(value, PatternRuleYaml.canonical(PatternRuleYaml.decode(value)));
        assertEquals(MediationResult.Status.DEFINED, authority.mediate(bridge, value, value).status());
        assertEquals(entry.sourceCode(), entry.rule().provenance().sourceCode());
        assertEquals(entry.source().toString(), entry.rule().provenance().source());
        String title = "\n## " + entry.sourceCode() + " · " + entry.label() + "\n";
        int start = guide.indexOf(title);
        assertTrue(start >= 0, title);
        int end = guide.indexOf("\n## ", start + title.length());
        String section = guide.substring(start, end < 0 ? guide.length() : end);
        var example = DOCUMENTED_RULE.matcher(section);
        assertTrue(example.find(), entry.alias());
        assertEquals(entry.expression(), example.group(1));
        assertEquals(documented(entry.rule().criteria()).replace(" ", ""),
            example.group(2).replaceAll("\\s+", ""), entry.alias());
        entry.notes().forEach(note -> assertTrue(section.contains(note), note));
        assertFalse(entry.expression().contains("+"));
      }
      assertEquals(Map.of(CLC, 44, IGBP, 17, WC, 11).get(id), distinct.size());
    }
    var catalogs = authority.getCatalogs();
    for (var pair : Map.of(CLC, "corine_2018_draft", IGBP, "igbp_modis61_draft").entrySet()) {
      var old = catalogs.get(pair.getValue()).entries().stream().map(PatternCatalog.Entry::sourceCode).toList();
      assertEquals(old, catalogs.get(pair.getKey()).entries().stream().map(PatternCatalog.Entry::sourceCode).toList());
    }
    assertEquals(Set.of("10","20","30","40","50","60","70","80","90","95","100"),
        catalogs.get(WC).entries().stream().map(PatternCatalog.Entry::sourceCode).collect(Collectors.toSet()));
  }

  /** Check the guides' shorthand against the exact bounds, modality, unit and support in YAML. */
  private static String documented(PatternRule.Clause c) {
    if (c instanceof PatternRule.Group g) {
      String label = g.operator().toString() + (g.operator() == PatternRule.Logic.AT_LEAST ? " " + g.minimum() : "");
      return g.children().stream().map(LandCoverPrototypeTest::documented)
          .collect(Collectors.joining(", ", label + "(", ")"));
    }
    if (c instanceof PatternRule.DurationWhere d)
      return "DURATION WHERE (" + documented(d.condition()) + ") " + (d.minimumInclusive() ? "≥ " : "> ")
          + d.minimum().toPlainString() + " " + d.unit() + " @" + d.support().aggregation()
          + " IN " + d.windowLength().toPlainString() + " " + d.unit();
    if (c instanceof PatternRule.Qualification q) {
      assertEquals(new PatternRule.Support("reference-patch", "reference-year", "patch-character"), q.support());
      return (q.present() ? "" : "ABSENT ") + q.predicate().substring("landcover:".length());
    }
    var q = (PatternRule.Constraint)c;
    assertEquals("reference-patch", q.support().space());
    return q.observable().substring("landcover:".length()) + " ∈ " + (q.minimumInclusive() ? "[" : "(")
        + (q.minimum() == null ? "−∞" : q.minimum().toPlainString()) + ", "
        + (q.maximum() == null ? "+∞" : q.maximum().toPlainString()) + (q.maximumInclusive() ? "]" : ")")
        + " " + q.unit() + " @" + q.support().aggregation()
        + ("reference-year".equals(q.support().time()) ? "" : "/" + q.support().time());
  }

  @Test void stagingExposesOnlyDeclaredRulesAndGrantsNoMediationProof() {
    try (var staged = new LandAuthority()) {
      var id = staged.prepareConfiguration(request(CATALOGS, "RULES"));
      var rule = (String)staged.getCodelists(id).get(CLC).value("ContinuousUrbanFabric");
      assertEquals(rule, staged.resolveIdentity(id, rule).getId());
      assertFalse(staged.resolveIdentity(id, rule + "x").getNotifications().isEmpty());
      assertEquals(Authority.DistanceStatus.UNKNOWN, staged.semanticDistance(id, rule, rule).status());
      assertEquals(MediationResult.Status.UNKNOWN, staged.mediate(id, rule, rule).status());
      assertThrows(IllegalStateException.class, () -> staged.captureConfiguration(id));
    }
  }

  @Test void crossSchemeMediationIsDirectionalAndPreservesSourceIdentities() {
    String built = code(IGBP, "13"), urban = code(CLC, "111"), snow = code(WC, "70");
    assertEquals(1, authority.semanticDistance(bridge, built, urban).distance());
    assertEquals(Authority.DistanceStatus.UNKNOWN, authority.semanticDistance(bridge, urban, built).status());
    assertEquals(Authority.Subsumption.SUBSUMES, authority.subsumption(bridge, snow, code(CLC, "335")));
    assertTrue(authority.mediate(bridge, snow, code(CLC, "335")).rightAdmittedForLeft());
    assertEquals(Authority.DistanceStatus.UNKNOWN,
        authority.semanticDistance(bridge, code(IGBP, "5"), code(CLC, "313")).status());
    var found = authority.search("continuous urban fabric", null, bridge);
    assertTrue(found.stream().anyMatch(hit -> hit.getId().equals(urban) && hit.getDescription().contains("111")));
    var annotations = authority.configure(request(CATALOGS, null));
    var id = authority.reconcile(annotations, Map.of("catalog", CLC, "code", "111")).getId();
    assertTrue(CatalogEntryId.isEntryCode(id));
    assertEquals(id, authority.reconcile(bridge, Map.of("entry", id)).getId());
    assertEquals(Authority.DistanceStatus.UNKNOWN, authority.semanticDistance(bridge, id, urban).status());
    assertThrows(IllegalArgumentException.class,
        () -> authority.configure(request(List.of("corine_2018_draft"), "RULES")));
  }

  @Test void distinguishesDisjointRangesFromTouchingRangesAndUnmatchedSupport() {
    String closed = code(IGBP, "6"), open = code(IGBP, "7");
    var disjoint = authority.mediate(bridge, closed, open);
    assertEquals(MediationResult.Status.DEFINED, disjoint.status());
    assertEquals(BigDecimal.ZERO, disjoint.overlap().upper());
    assertEquals(Authority.DistanceStatus.INCOMPATIBLE, authority.semanticDistance(bridge, open, closed).status());
    assertEquals(Authority.Subsumption.INCOMPATIBLE, authority.subsumption(bridge, closed, open));
    assertEquals(Authority.DistanceStatus.UNKNOWN,
        authority.semanticDistance(bridge, code(IGBP, "8"), code(IGBP, "9")).status());
    String otherSupport = open.replace("area-fraction", "annual-maximum-area-fraction");
    assertEquals(Authority.DistanceStatus.UNKNOWN, authority.semanticDistance(bridge, closed, otherSupport).status());
  }

  @Test void checksAlternativesAndExclusionsOnTheBoundPatch() {
    assertEquals(Authority.DistanceStatus.INCOMPATIBLE,
        authority.semanticDistance(bridge, code(WC,"10"), code(WC,"95")).status());
    assertEquals(Authority.DistanceStatus.INCOMPATIBLE,
        authority.semanticDistance(bridge, code(WC,"50"), code(CLC,"131")).status());
    var rule = PatternRuleYaml.decode(code(WC, "90"));
    var all = (PatternRule.Group)rule.criteria();
    var excluded = all.children().stream().filter(c -> c instanceof PatternRule.Qualification q && !q.present())
        .map(PatternRule.Qualification.class::cast).findFirst().orElseThrow();
    var included = new PatternRule.Qualification(excluded.participant(), excluded.type(), excluded.predicate(),
        true, excluded.support());
    var alternatives = new PatternRule.Group(PatternRule.Logic.ANY, 0, List.of(included, all.children().stream()
        .filter(c -> c instanceof PatternRule.Constraint).findFirst().orElseThrow()));
    var invalid = new PatternRule(2, rule.composition(), rule.participants(), rule.profiles(),
        new PatternRule.Group(PatternRule.Logic.ALL, 0, List.of(excluded, alternatives)), rule.provenance());
    assertFalse(authority.validateRule(bridge, invalid).ready());
    assertEquals(PatternComparison.Status.UNKNOWN,
        authority.comparePatterns(bridge, "landcover:TidalChannel(landcover:FlowingWater)",
            "landcover:LinearChannel(landcover:FlowingWater)").status());
  }

  private static RuleEvaluation.Truth measure(String catalog, String sourceCode, Map<String, String> values) {
    var rule = PatternRuleYaml.decode(code(catalog, sourceCode));
    return RuleEvaluation.evaluate(rule, new RuleEvaluation.Evidence() {
      public RuleEvaluation.Truth composition(PatternRule r) { return TRUE; }
      public Optional<RuleEvaluation.NumericObservation> measurement(PatternRule r, PatternRule.Constraint c) {
        return Optional.ofNullable(values.get(c.observable().substring("landcover:".length())))
            .map(v -> new RuleEvaluation.NumericObservation(new BigDecimal(v), c.unit(), c.support()));
      }
    }).truth();
  }

  @Test void exercisesPublishedCoverBoundariesAgainstSyntheticEvidence() {
    var shrubs = Map.of("ShrubFraction","0.60","ShrubHeight","1");
    assertEquals(FALSE, measure(IGBP,"6",shrubs));
    assertEquals(TRUE, measure(IGBP,"7",shrubs));
    var savanna = Map.of("TreeFraction","0.30","CanopyHeight","2.1");
    assertEquals(TRUE, measure(IGBP,"8",savanna));
    assertEquals(TRUE, measure(IGBP,"9",savanna));
    assertEquals(TRUE, measure(WC,"60",Map.of("VegetationFraction","0.10")));
    assertEquals(FALSE, measure(IGBP,"16",Map.of("BarrenFraction","0.90","VegetationFraction","0.10")));
    assertEquals(UNKNOWN, measure(WC,"10",Map.of("TreeFraction","0.40")));
    assertEquals(FALSE, measure(CLC,"244",Map.of("TreeFraction","0.31")));
    assertEquals(UNKNOWN, measure(CLC,"244",Map.of("TreeFraction","0.30")));
  }

  @Test void evaluatesBothCorineAgriculturalMosaicsAtTheNaturalCoverBoundary() {
    var patch = new HashMap<>(Map.of("LargestComponentParcelArea", "12", "NaturalPatchFraction", "0.25",
        "HouseAndHutFraction", "0", "VineParcelFraction", "0", "FruitParcelFraction", "0", "OliveParcelFraction", "0"));
    patch.putAll(Map.of("ArableParcelFraction", "0.50", "PastureParcelFraction", "0.25",
        "PermanentCropParcelFraction", "0", "LargestCultivationTypeFraction", "0.50"));
    assertEquals(TRUE, measure(CLC, "242", patch));
    assertEquals(FALSE, measure(CLC, "243", patch));
    patch.putAll(Map.of("ArableParcelFraction", "0", "PastureParcelFraction", "0",
        "PermanentCropParcelFraction", "0.75", "LargestCultivationTypeFraction", "0.75",
        "VineParcelFraction", "0.40", "FruitParcelFraction", "0.30", "OliveParcelFraction", "0.05"));
    assertEquals(TRUE, measure(CLC, "242", patch));
    patch.putAll(Map.of("NaturalPatchFraction", "0.26", "PermanentCropParcelFraction", "0.74",
        "LargestCultivationTypeFraction", "0.74", "VineParcelFraction", "0.39"));
    assertEquals(FALSE, measure(CLC, "242", patch));
    assertEquals(TRUE, measure(CLC, "243", patch));
    assertEquals(Authority.DistanceStatus.INCOMPATIBLE,
        authority.semanticDistance(bridge, code(CLC, "242"), code(CLC, "243")).status());
  }

  @Test void accumulatesOnlyTimeAboveTheSnowCoverThreshold() {
    var rule = PatternRuleYaml.decode(code(IGBP, "15"));
    var d = (PatternRule.DurationWhere)rule.criteria();
    var snow = new RuleEvaluation.NumericObservation(new BigDecimal("0.60"), "1", d.condition().support());
    var thin = new RuleEvaluation.NumericObservation(new BigDecimal("0.59"), "1", d.condition().support());
    var first = new RuleEvaluation.TimeSlice(BigDecimal.ZERO, new BigDecimal("6.5"), snow);
    var last = new RuleEvaluation.TimeSlice(new BigDecimal("8.5"), new BigDecimal("12"), snow);
    var thaw = new RuleEvaluation.TimeSlice(new BigDecimal("6.5"), new BigDecimal("10"), thin);
    assertEquals(TRUE, timed(rule, d, 12, List.of(first, last)));
    assertEquals(UNKNOWN, timed(rule, d, 12, List.of(first)));
    assertEquals(FALSE, timed(rule, d, 12, List.of(first, thaw)));
    assertEquals(UNKNOWN, timed(rule, d, 7, List.of(first)));
    assertEquals(UNKNOWN, timed(rule, d, 24, List.of(first, last)));
    assertThrows(IllegalArgumentException.class, () -> timed(rule, d, 12, List.of(first, first)));
  }

  private static RuleEvaluation.Truth timed(PatternRule rule, PatternRule.DurationWhere d, int months,
      List<RuleEvaluation.TimeSlice> slices) {
    return RuleEvaluation.evaluate(rule, new RuleEvaluation.Evidence() {
      public RuleEvaluation.Truth composition(PatternRule r) { return TRUE; }
      public Optional<RuleEvaluation.TimeSeries> series(PatternRule r, PatternRule.DurationWhere criterion) {
        return Optional.of(new RuleEvaluation.TimeSeries(BigDecimal.valueOf(months), "month", d.support(), slices));
      }
    }).truth();
  }
}
