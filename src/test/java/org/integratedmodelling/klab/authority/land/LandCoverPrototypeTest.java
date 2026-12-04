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
import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;
import org.eclipse.xtext.parser.IParser;
import org.integratedmodelling.klab.api.services.Authority;
import org.integratedmodelling.klab.data.mediation.UnitServiceImpl;
import org.integratedmodelling.languages.WorldviewStandaloneSetup;
import org.integratedmodelling.languages.worldview.ConceptDefinition;
import org.integratedmodelling.languages.worldview.Ontology;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class LandCoverPrototypeTest {
  private static final String CLC = "corine_2018_rules_v1";
  private static final String IGBP = "igbp_modis61_rules_v1";
  private static final String WC = "worldcover_2021_rules_v1";
  private static final String PATCH = "land:CoverPatch";
  private static final List<String> CATALOGS = List.of(CLC, IGBP, WC);
  private static final Pattern DOCUMENTED_RULE = Pattern.compile("(?ms)^```text\\n([^\\n]+)\\n(.+?)\\n```$");
  private static LandAuthority authority;
  private static String bridge;
  private static Vocabulary vocabulary;

  /** Offline land vocabulary fixture. The deployed bridge supplies a Reasoner. */
  private static class Vocabulary implements RuleSemantics {
    private record Declaration(String type, String enclosing, String declaredParent,
        Set<String> appliesTo, boolean deniable, Map<String, String> metadata) {}
    private final Map<String, Declaration> declarations = new HashMap<>();
    private final UnitServiceImpl units = new UnitServiceImpl();

    Vocabulary(Ontology ontology) {
      for (var statement : ontology.getConcepts()) {
        var body = statement.getBody();
        var type = text(statement.getConceptType()).strip().split("\\s+");
        add(type[type.length - 1], body.getName(), body, null,
            statement.getConceptType().getDeclarableType().isDeniable());
      }
    }

    private static String text(EObject element) {
      return NodeModelUtils.getTokenText(NodeModelUtils.getNode(element));
    }

    private void add(String type, String name, ConceptDefinition body, String enclosing, boolean deniableType) {
      String urn = "land:" + name;
      String parent = body == null || body.getIsClause() == null ? null : text(body.getIsClause().getConcept());
      var metadata = new HashMap<String, String>();
      if (body != null && body.getMetadata() != null)
        for (var entry : body.getMetadata().getEntries())
          metadata.put(entry.getClassifierString(), entry.getValue().getString());
      var appliesTo = new HashSet<String>();
      if (body != null && body.getAppliesToClause() != null)
        body.getAppliesToClause().getApplicableTargets().forEach(target -> appliesTo.add(text(target)));
      var parentDeclaration = declarations.get(enclosing);
      if (appliesTo.isEmpty() && parentDeclaration != null) appliesTo.addAll(parentDeclaration.appliesTo());
      boolean deniable = deniableType || body != null && body.getDeniabilityClause() != null
          || parentDeclaration != null && parentDeclaration.deniable();
      assertNull(declarations.put(urn, new Declaration(type, enclosing, parent, appliesTo,
          deniable, metadata)), urn);
      if (body != null && body.getChildrenClause() != null) {
        for (var child : body.getChildrenClause().getChildren()) {
          var definition = child.getChildDefinition();
          add(type, definition == null ? child.getChildId() : definition.getName(), definition, urn, false);
        }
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
      if (!PATCH.equals(bearer) || d.declaredParent == null || !d.declaredParent.endsWith(" of " + PATCH)) return false;
      String nativeUnit = metadata(ref, "odo:unit");
      return nativeUnit != null && units.isCompatible(units.getUnit(nativeUnit), units.getUnit(unit));
    }
    private String metadata(String ref, String key) {
      return declarations.get(ref).metadata.get(key);
    }
    public boolean sameUnaryArgumentContract(String a, String b) {
      String contract = metadata(a, UNARY_ARGUMENT_CONTRACT);
      return contract != null && contract.equals(metadata(b, UNARY_ARGUMENT_CONTRACT));
    }
    public String negatedAttribute(String ref) {
      return declarations.get(ref).deniable ? "not " + ref : null;
    }
    public boolean validateAttribution(String bearer, List<String> assertions) {
      return PATCH.equals(bearer) && assertions.stream().allMatch(p -> {
        var d = declarations.get(p.replace("not ", ""));
        return d != null && d.appliesTo.contains(bearer)
            && !(p.startsWith("not ") && assertions.contains(p.substring(4)));
      });
    }
    public Relation relate(String a, String b) {
      return a.equals(b) ? Relation.EQUIVALENT : isA(a, b) ? Relation.NARROWER
          : isA(b, a) ? Relation.BROADER : Relation.UNKNOWN;
    }
    private boolean isA(String a, String b) {
      if (b.equals(a)) return true;
      var d = declarations.get(a);
      return d != null && (isA(d.enclosing, b) || isA(d.declaredParent, b));
    }
  }

  private static Authority.ConfigurationRequest request(List<String> catalogs, String mode) {
    var params = new HashMap<String, Object>();
    params.put("urn", LandAuthority.URN);
    params.put("domain", "LULC");
    params.put("catalogs", catalogs);
    if (mode != null) params.put("mode", mode);
    if ("RULES".equals(mode)) params.put("mediation", Map.of("version", MediationPolicy.VERSION));
    return new Authority.ConfigurationRequest("prototype.test", "LAND", "land:LandCover", params);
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
    vocabulary = new Vocabulary((Ontology) parsed.getRootASTElement());
    authority = new LandAuthority();
    authority.bindWorldview(vocabulary);
    bridge = authority.configure(request(CATALOGS, "RULES"));
  }

  @Test void crosswalkUsesPublishedEditsAndRejectsResultsFromAnOlderRevision() throws Exception {
    var json = new com.fasterxml.jackson.databind.ObjectMapper();
    var original = new Authority.PreviewData("original", Map.of());
    var catalog = authority.getCatalogs().get(CLC);
    var urban = catalog.entries().stream().filter(e -> e.sourceCode().equals("111")).findFirst().orElseThrow();
    var target = authority.getCatalogs().get(IGBP).entries().stream().filter(e -> e.sourceCode().equals("13")).findFirst().orElseThrow();
    var replacement = CatalogRuleEditor.json(target.rule());
    var edited = new Authority.PreviewData("edited", Map.of(CLC, Map.of(catalog.identityCode(urban), replacement)));
    var desc = json.readTree(authority.preview(bridge, "crosswalking", "{\"operation\":\"describe\"}", null, original));
    var query = json.createObjectNode().put("operation", "matrix").put("revision", desc.path("revision").asText())
        .put("basis", "binding").put("sourceCatalog", CLC).put("targetCatalog", IGBP)
        .put("sourceFilter", "111").put("targetFilter", "13");
    var initial = json.readTree(authority.preview(bridge, "crosswalking", query.toString(), null, original));
    assertEquals("COMPATIBLE", initial.at("/cells/0/0/forward/status").asText());
    assertEquals("UNKNOWN", initial.at("/cells/0/0/reverse/status").asText());
    assertThrows(ConcurrentModificationException.class, () -> authority.preview(bridge, "crosswalking", query.toString(), null, edited));
    var latest = json.readTree(authority.preview(bridge, "crosswalking", "{\"operation\":\"describe\"}", null, edited));
    query.put("revision", latest.path("revision").asText());
    var changed = json.readTree(authority.preview(bridge, "crosswalking", query.toString(), null, edited));
    assertEquals(0, changed.at("/cells/0/0/forward/distance").asInt(-1));
    assertEquals(0, changed.at("/cells/0/0/reverse/distance").asInt(-1));
    query.put("operation","detail").put("sourceCode","111").put("targetCode","13");
    var detail = json.readTree(authority.preview(bridge, "crosswalking", query.toString(), null, edited));
    assertEquals("EQUIVALENT", detail.at("/exact/status").asText());
    assertEquals(detail.at("/source/criteria"), detail.at("/target/criteria"));
    var localPolicy = desc.withObject("/policy").deepCopy().put("spread", "0.37");
    query.set("policy", localPolicy);
    assertNotEquals(detail.path("policyFingerprint"), json.readTree(
        authority.preview(bridge, "crosswalking", query.toString(), null, edited)).path("policyFingerprint"));
    assertEquals(latest, json.readTree(authority.preview(bridge, "crosswalking", "{\"operation\":\"describe\"}", null, edited)));
    assertEquals(Authority.DistanceStatus.UNKNOWN, authority.semanticDistance(bridge, code(CLC, "111"), code(IGBP, "13")).status());
    query.remove("policy");
    query.put("revision", desc.path("revision").asText()).put("operation","matrix");
    assertEquals(initial, json.readTree(authority.preview(bridge, "crosswalking", query.toString(), null, original)));
    var renamed = new Authority.PreviewData("renamed", edited.entryDefinitions(), Map.of(CLC, "corine", IGBP, "igbp"));
    var named = json.readTree(authority.preview(bridge, "crosswalking", "{\"operation\":\"describe\"}", null, renamed));
    assertTrue(java.util.stream.StreamSupport.stream(named.path("catalogs").spliterator(), false)
        .anyMatch(c -> CLC.equals(c.path("providerId").asText()) && "corine".equals(c.path("id").asText())));
    query.put("revision", named.path("revision").asText());
    assertThrows(Authority.PreviewInputException.class, () -> authority.preview(bridge,"crosswalking",query.toString(),null,renamed));
    query.put("sourceCatalog","corine").put("targetCatalog","igbp");
    var renamedMatrix = json.readTree(authority.preview(bridge, "crosswalking", query.toString(), null, renamed));
    assertEquals(changed.path("cells"), renamedMatrix.path("cells"));
    query.put("operation","detail");
    assertEquals(detail.path("exact"), json.readTree(authority.preview(bridge,"crosswalking",query.toString(),null,renamed)).path("exact"));
  }

  @Test void completeCoverageReportsDirectionalMissInTheCrosswalkingMatrix() throws Exception {
    var baseline = request(CATALOGS, "RULES");
    var parameters = new HashMap<>(baseline.parameters());
    parameters.put(LandAuthority.COVERAGE_COMPARISON, "COMPLETE");
    var closed = authority.configure(new Authority.ConfigurationRequest(
        baseline.worldview(), "LAND", baseline.rootIdentity(), parameters));
    try {
      var json = new com.fasterxml.jackson.databind.ObjectMapper();
      var published = new Authority.PreviewData("complete", Map.of());
      var descriptor = json.readTree(authority.preview(closed, "crosswalking",
          "{\"operation\":\"describe\"}", null, published));
      assertEquals("COMPLETE", descriptor.path("coverageComparison").asText());
      var query = json.createObjectNode().put("operation", "matrix")
          .put("revision", descriptor.path("revision").asText()).put("basis", "binding")
          .put("sourceCatalog", CLC).put("targetCatalog", IGBP)
          .put("sourceFilter", "111").put("targetFilter", "13");
      var matrix = json.readTree(authority.preview(closed, "crosswalking", query.toString(), null, published));
      assertEquals("COMPATIBLE", matrix.at("/cells/0/0/forward/status").asText());
      assertTrue(matrix.at("/cells/0/0/forward/distance").asInt() > 0);
      assertEquals("INCOMPATIBLE", matrix.at("/cells/0/0/reverse/status").asText());
      assertEquals(Authority.DistanceStatus.INCOMPATIBLE,
          authority.semanticDistance(closed, code(CLC, "111"), code(IGBP, "13")).status());
      assertEquals(Authority.Subsumption.INCOMPATIBLE,
          authority.subsumption(closed, code(CLC, "111"), code(IGBP, "13")));

      query.put("operation", "detail").put("sourceCode", "111").put("targetCode", "13");
      var detail = json.readTree(authority.preview(closed, "crosswalking", query.toString(), null, published));
      assertTrue(detail.at("/reverse/explanations/0").asText().startsWith("Complete coverage:"));
      assertNotEquals("DISJOINT", detail.at("/exact/status").asText());
    } finally {
      authority.releaseConfiguration(closed);
    }
  }

  @Test void worldviewAdvisoryMinimumChangesMediationButNotNativeRuleOrIdentity() throws Exception {
    var parameters = new HashMap<>(request(CATALOGS, "RULES").parameters());
    parameters.put(LandAuthority.COVERAGE_COMPARISON, "COMPLETE");
    parameters.put(QuantitativeComparisonPolicy.PARAMETER, Map.of(
        "version", QuantitativeComparisonPolicy.VERSION, "advisory", List.of(Map.of(
            "observable", "land:PerennialSnowIceFraction", "unit", "1",
            "support", Map.of("space", "reference-patch", "time", "reference-year",
                "aggregation", "annual-minimum-area-fraction")))));
    var governed = authority.configure(new Authority.ConfigurationRequest(
        "prototype.test", "LAND", "land:LandCover", parameters));
    try {
      var clc = code(CLC, "335");
      var wc = code(WC, "70");
      var igbp = code(IGBP, "15");
      assertEquals(clc, authority.reconcile(governed, Map.of("catalog", CLC, "code", "335")).getId());
      assertEquals(Authority.Subsumption.UNKNOWN, authority.subsumption(governed, clc, wc));
      assertEquals(Authority.DistanceStatus.UNKNOWN, authority.semanticDistance(bridge, clc, wc).status());
      var operational = authority.semanticDistance(governed, clc, wc);
      assertEquals(Authority.DistanceStatus.COMPATIBLE, operational.status());
      assertEquals(0, operational.distance());
      assertTrue(operational.explanations().stream().anyMatch(x -> x.contains("advisory by worldview")));
      assertEquals(Authority.DistanceStatus.INCOMPATIBLE, authority.semanticDistance(governed, clc, igbp).status());

      var json = new com.fasterxml.jackson.databind.ObjectMapper();
      var data = new Authority.PreviewData("governed", Map.of());
      var descriptor = json.readTree(authority.preview(governed, "crosswalking",
          "{\"operation\":\"describe\"}", null, data));
      var request = json.createObjectNode().put("operation", "detail").put("basis", "binding")
          .put("revision", descriptor.path("revision").asText()).put("sourceCatalog", CLC)
          .put("targetCatalog", WC).put("sourceCode", "335").put("targetCode", "70");
      var detail = json.readTree(authority.preview(governed, "crosswalking", request.toString(), null, data));
      assertEquals("LEFT_REFINES_RIGHT", detail.at("/nativeExact/status").asText());
      assertEquals("EQUIVALENT", detail.at("/exact/status").asText());
      assertEquals(0, detail.at("/reverse/distance").asInt(-1));
      assertTrue(detail.at("/sourceAdvisory/0").asText().contains("PerennialSnowIceFraction"));
      assertTrue(detail.at("/source/criteria").asText().contains("0.5"));
      assertEquals(0, detail.path("reverseUnproven").size());
      request.put("operation","matrix").put("sourceFilter","335").put("targetFilter","70");
      var matrix = json.readTree(authority.preview(governed, "crosswalking", request.toString(), null, data));
      assertEquals(detail.path("policyFingerprint"), matrix.path("policyFingerprint"));
      assertEquals(0, matrix.at("/cells/0/0/reverse/distance").asInt(-1));
      // Public mediation retains the source IDs even though it compares projected criteria.
      var mediation = authority.mediate(governed, clc, wc);
      assertEquals(clc, mediation.leftIdentity());
      assertEquals(wc, mediation.rightIdentity());
    } finally {
      authority.releaseConfiguration(governed);
    }
  }

  private static String code(String catalog, String sourceCode) {
    var result = authority.reconcile(bridge, Map.of("catalog", catalog, "code", sourceCode));
    assertTrue(result.getNotifications().isEmpty(), result.getDescription());
    return result.getId();
  }

  @Test void identitiesAndConfigurationsKeepTheirLexicalFamilies() {
    for (var family : Map.of(
        "identity", Set.of("land:SurfaceComponent", "land:LandCover"),
        "configuration", Set.of("land:HorizontalArrangement", "land:VerticalArrangement",
            "land:TemporalArrangement")).entrySet()) {
      var roots = vocabulary.declarations.entrySet().stream()
          .filter(e -> e.getValue().type.equals(family.getKey()) && e.getValue().enclosing == null)
          .map(Map.Entry::getKey).collect(Collectors.toSet());
      assertEquals(family.getValue(), roots);
    }

    var intersections = Map.of(
        "NaturalVegetation", List.of("Vegetation", "NaturalCover"),
        "NaturalShrub", List.of("Shrub", "NaturalVegetation"),
        "NaturalHerb", List.of("Herb", "NaturalVegetation"),
        "EvergreenBroadleafTree", List.of("BroadleavedTree", "EvergreenTree"),
        "DeciduousBroadleafTree", List.of("BroadleavedTree", "DeciduousTree"),
        "EvergreenNeedleleafTree", List.of("ConiferTree", "EvergreenTree"),
        "DeciduousNeedleleafTree", List.of("ConiferTree", "DeciduousTree"));
    intersections.forEach((name, parents) -> {
      var declaration = vocabulary.declarations.get("land:" + name);
      assertEquals("land:" + parents.get(0), declaration.enclosing, name);
      assertEquals("land:" + parents.get(1), declaration.declaredParent, name);
    });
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

  @Test void readmeCompositionExamplesResolveAgainstTheLandcoverVocabulary() throws Exception {
    String readme = Files.readString(Path.of("README.md"));
    String introduction = readme.substring(readme.indexOf("## Pattern language"), readme.indexOf("## Expanded rules"));
    var examples = Pattern.compile("(?ms)^```text\\R(.*?)\\R```").matcher(introduction);
    int count = 0;
    while (examples.find()) {
      String expression = examples.group(1).trim();
      assertEquals(PatternParser.parse(expression).canonical(), authority.validatePattern(bridge, expression).canonical());
      count++;
    }
    assertEquals(2, count);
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
      return (q.present() ? "" : "ABSENT ") + q.predicate().substring("land:".length());
    }
    var q = (PatternRule.Constraint)c;
    assertEquals("reference-patch", q.support().space());
    return q.observable().substring("land:".length()) + " ∈ " + (q.minimumInclusive() ? "[" : "(")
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

  private static String calibrated(String observable, String unit, String width, String admission, String alpha) {
    var policy = Map.of("version", MediationPolicy.VERSION, "admission", admission, "admissionAlpha", alpha,
        "thresholdTolerances", Map.of(observable, Map.of("unit", unit, "halfWidth", width)));
    return authority.configure(new Authority.ConfigurationRequest("prototype.test", "LAND", "land:LandCover",
        Map.of("urn", LandAuthority.URN, "domain", "LULC", "mediation", policy)));
  }

  private static String urbanInterval(String minimum, boolean lowerInclusive, String maximum, boolean upperInclusive) {
    var rule = PatternRuleYaml.decode(code(CLC, "111"));
    var group = (PatternRule.Group) rule.criteria();
    var children = group.children().stream().map(child -> child instanceof PatternRule.Constraint c
        ? new PatternRule.Constraint(c.participant(), c.observable(), c.unit(),
            minimum == null ? null : new BigDecimal(minimum), lowerInclusive,
            maximum == null ? null : new BigDecimal(maximum), upperInclusive, c.support()) : child).toList();
    return PatternRuleYaml.canonical(new PatternRule(2, rule.composition(), rule.participants(), rule.profiles(),
        new PatternRule.Group(group.operator(), group.minimum(), children), rule.provenance()));
  }

  @Test void worldviewCanAdmitSeventyFivePercentForCorineWithoutChangingItsDefinition() throws Exception {
    String observable = "land:ImperviousFraction";
    String target = code(CLC, "111"), candidate = urbanInterval("0.75", true, null, false);
    String tolerant = calibrated(observable, "1", "0.10", "ALPHA_CUT", "0.5");
    var result = authority.mediate(tolerant, target, candidate);
    assertTrue(result.rightAdmittedForLeft());
    assertFalse(result.rightEntailsLeft());
    assertTrue(result.leftEntailsRight());
    assertEquals(0, BigDecimal.ONE.compareTo(result.overlap().lower()));
    assertEquals(0, new BigDecimal("0.5").compareTo(result.thresholds().getFirst().rightForLeft().lower()));
    assertEquals(50, authority.semanticDistance(tolerant, target, candidate).distance());
    assertEquals(1, authority.semanticDistance(tolerant, candidate, target).distance());
    for (var strict : List.of(bridge, calibrated(observable, "1", "0.1", "PROVEN_ONLY", "0.5"),
        calibrated(observable, "1", "0.1", "ALPHA_CUT", "0.50000001"),
        calibrated(observable, "%", "10", "ALPHA_CUT", "0.5")))
      assertEquals(Authority.DistanceStatus.UNKNOWN, authority.semanticDistance(strict, target, candidate).status());
    assertEquals(Authority.Subsumption.UNKNOWN, authority.subsumption(tolerant, target, candidate));
    assertEquals(target, authority.resolveIdentity(tolerant, target).getId());
    assertEquals(FALSE, measure(CLC, "111", Map.of("ImperviousFraction", "0.75")));
    assertNotEquals(authority.getMediationPolicy(bridge).fingerprint(), result.policyFingerprint());
    assertEquals("8aa73c48007dc4c3d48e4e32692795645eebad546dac4901d914c5f0ead5e247",
        authority.getMediationPolicy(bridge).fingerprint());
    var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
    for (String id : List.of(bridge, tolerant)) {
      var policy = authority.getMediationPolicy(id);
      assertEquals(policy, mapper.readValue(mapper.writeValueAsBytes(policy), MediationPolicy.class));
    }
  }

  @Test void thresholdOverlapAndAdmissionRespectSupportOpenEndsAndOtherRequirements() {
    String observable = "land:ImperviousFraction";
    String tolerant = calibrated(observable, "1", "0.1", "ALPHA_CUT", "0.5");
    String target = code(CLC, "111"), point = urbanInterval("0.75", true, "0.75", true);
    assertEquals(Authority.Subsumption.INCOMPATIBLE, authority.subsumption(tolerant, target, point));
    assertEquals(50, authority.semanticDistance(tolerant, target, point).distance());
    var pointOverlap = authority.mediate(tolerant, target, point).overlap();
    assertEquals(0, new BigDecimal("0.75").compareTo(pointOverlap.lower()));
    assertFalse(authority.mediate(tolerant, target, urbanInterval(null, false, "0.75", true)).rightAdmittedForLeft());
    assertEquals(Authority.DistanceStatus.INCOMPATIBLE,
        authority.semanticDistance(tolerant, target, urbanInterval(null, false, "0.50", true)).status());
    assertEquals(Authority.DistanceStatus.INCOMPATIBLE, authority.semanticDistance(tolerant, code(WC, "50"), code(CLC, "131")).status());
    assertEquals(Authority.DistanceStatus.UNKNOWN,
        authority.semanticDistance(tolerant, target, point.replace("area-fraction", "different-support")).status());
    assertEquals(Authority.DistanceStatus.UNKNOWN, authority.semanticDistance(tolerant, target, code(IGBP, "13")).status());
    String strictCut = calibrated(observable, "1", "0.1", "ALPHA_CUT", "1");
    assertFalse(authority.mediate(strictCut, target, urbanInterval("0.8", true, "0.8", true)).rightAdmittedForLeft());
    assertEquals(Authority.DistanceStatus.UNKNOWN, authority.semanticDistance(tolerant, point, target).status());
    assertThrows(IllegalArgumentException.class, () -> calibrated(observable, "1", "-0.1", "ALPHA_CUT", "0.5"));
    assertThrows(IllegalArgumentException.class, () -> calibrated("land:Tree", "1", "0.1", "ALPHA_CUT", "0.5"));
  }

  @Test void calibrationKeepsAlternativesAndCategoricalExclusionsExact() {
    String tolerant = calibrated("land:ImperviousFraction", "1", "0.1", "ALPHA_CUT", "0.5");
    String target = code(CLC, "111"), candidate = urbanInterval("0.75", true, null, false);
    String positive = target.replace("land:ResidentialFabric", "land:MineralExtraction");
    String negative = candidate.replace("land:ResidentialFabric", "land:MineralExtraction")
        .replace("\"present\":true", "\"present\":false");
    assertEquals(Authority.DistanceStatus.INCOMPATIBLE, authority.semanticDistance(tolerant, positive, negative).status());
    var alternatives = authority.mediate(tolerant, target.replace("\"ALL\"", "\"ANY\""),
        candidate.replace("\"ALL\"", "\"ANY\""));
    assertTrue(alternatives.thresholds().isEmpty());
    assertFalse(alternatives.rightAdmittedForLeft());
    assertEquals(50, authority.semanticDistance(tolerant,
        urbanInterval(null, false, "0.20", false), urbanInterval(null, false, "0.25", true)).distance());
    assertFalse(authority.mediate(tolerant, urbanInterval("0.30", true, "0.80", true),
        urbanInterval("0.25", true, "0.851", true)).rightAdmittedForLeft());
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
        authority.comparePatterns(bridge, "land:TidalChannel(land:FlowingWater)",
            "land:LinearChannel(land:FlowingWater)").status());
  }

  private static RuleEvaluation.Truth measure(String catalog, String sourceCode, Map<String, String> values) {
    var rule = PatternRuleYaml.decode(code(catalog, sourceCode));
    return RuleEvaluation.evaluate(rule, new RuleEvaluation.Evidence() {
      public RuleEvaluation.Truth composition(PatternRule r) { return TRUE; }
      public Optional<RuleEvaluation.NumericObservation> measurement(PatternRule r, PatternRule.Constraint c) {
        return Optional.ofNullable(values.get(c.observable().substring("land:".length())))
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
