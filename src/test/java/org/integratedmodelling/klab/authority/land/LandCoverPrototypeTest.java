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
  static class Vocabulary implements RuleSemantics {
    private record Declaration(String type, String enclosing, String declaredParent,
        Set<String> appliesTo, boolean deniable, Map<String, String> metadata) {}
    private final Map<String, Declaration> declarations = new HashMap<>();
    private final Map<String, Set<String>> implications = new HashMap<>();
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
      // Only unguarded local predicates in this test vocabulary. Never infer
      // an edge from an operational expression, recipient or context guard.
      if (body != null && body.getImpliesClause() != null) {
        for (var target : body.getImpliesClause().getImplications()) {
          var implied = text(target);
          if (implied.matches("land:[A-Z][A-Za-z0-9_]*"))
            implications.computeIfAbsent(urn, key -> new HashSet<>()).add(implied);
        }
      }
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

    // An explicit "is" parent preserves taxonomy without placing the new
    // declaration in the enclosing predicate's lexical family.
    boolean standaloneAttribute(String name) {
      var d = declarations.get(name);
      return d != null && d.type().equals("attribute") && d.enclosing() == null;
    }

    public String worldview() { return "prototype.test"; }
    public boolean isConcreteBearer(String bearer) { return PATCH.equals(bearer); }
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
    @Override public boolean isDiagnosticFinding(String predicate) {
      return "true".equals(metadata(predicate, DIAGNOSTIC_FINDING)) || isDiagnosticUse(predicate);
    }
    @Override public boolean isDiagnosticUse(String predicate) {
      return "true".equals(metadata(predicate, DIAGNOSTIC_USE)) && negatedAttribute(predicate) != null;
    }

    @Override public boolean impliesAttributedPredicate(String asserted, String required, String bearer) {
      if (!PATCH.equals(bearer) || asserted.equals(required) || !applicable(asserted) || !applicable(required))
        return false;
      var queue = new ArrayDeque<String>();
      var seen = new HashSet<String>();
      queue.add(asserted);
      while (!queue.isEmpty()) {
        var seed = queue.removeFirst();
        if (!seen.add(seed)) continue;
        for (var edge : implications.entrySet()) {
          if (!isA(seed, edge.getKey())) continue;
          for (var target : edge.getValue()) {
            if (!applicable(target)) continue;
            if (isA(target, required)) return true;
            queue.addLast(target);
          }
        }
      }
      return false;
    }

    private boolean applicable(String reference) {
      var d = declarations.get(reference);
      return d != null && Set.of("identity", "attribute", "realm").contains(d.type())
          && (d.appliesTo().isEmpty() || d.appliesTo().contains(PATCH));
    }

    public boolean isAreaFractionSubset(String subset, String superset) {
      return declarations.containsKey(subset) && declarations.containsKey(superset)
          && superset.equals(metadata(subset, AREA_FRACTION_SUBSET_OF))
          && "1".equals(metadata(subset, "odo:unit")) && "1".equals(metadata(superset, "odo:unit"));
    }
    public boolean sameUnaryArgumentContract(String a, String b) {
      String contract = metadata(a, UNARY_ARGUMENT_CONTRACT);
      return contract != null && contract.equals(metadata(b, UNARY_ARGUMENT_CONTRACT));
    }
    public boolean isArealCoverage(String configuration) {
      return RuleSemantics.super.isArealCoverage(configuration)
          || AREAL_MATERIAL_CONTRACT.equals(metadata(configuration, UNARY_ARGUMENT_CONTRACT));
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
    // COMPLETE counts asserted steps. Both enclosing declarations and explicit "is" clauses
    // can supply the shortest path, e.g. EvergreenNeedleleafTree to Tree takes two steps.
    public int refinementDistance(String narrower, String broader) {
      var seen = new HashSet<String>();
      var queue = new ArrayDeque<String>();
      queue.add(narrower);
      for (int steps = 1; !queue.isEmpty(); steps++) {
        for (int n = queue.size(); n > 0; n--) {
          var d = declarations.get(queue.removeFirst());
          if (d == null) continue;
          for (var parent : new String[] {d.enclosing(), d.declaredParent()}) {
            if (broader.equals(parent)) return steps;
            if (parent != null && seen.add(parent)) queue.addLast(parent);
          }
        }
      }
      return 1;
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

  static Vocabulary parseVocabulary(String source) {
    var parser = new WorldviewStandaloneSetup().createInjectorAndDoEMFRegistration().getInstance(IParser.class);
    var parsed = parser.parse(new StringReader(source));
    var errors = new ArrayList<String>();
    parsed.getSyntaxErrors().forEach(e -> errors.add("Line " + e.getStartLine() + " " + e.getSyntaxErrorMessage()));
    assertFalse(parsed.hasSyntaxErrors(), errors.toString());
    return new Vocabulary((Ontology) parsed.getRootASTElement());
  }

  @BeforeAll static void configure() throws Exception {
    try (var in = LandCoverPrototypeTest.class.getResourceAsStream("/vocabularies/landcover.kwv")) {
      vocabulary = parseVocabulary(new String(Objects.requireNonNull(in).readAllBytes(), StandardCharsets.UTF_8));
    }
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
    var sourceId = catalog.identityCode(urban);
    var targetId = authority.getCatalogs().get(IGBP).identityCode(target);
    assertEquals(initial.at("/cells/0/0/forward/distance").asInt(-1),
        authority.semanticDistance(bridge, targetId, sourceId).distance());
    assertEquals(initial.at("/cells/0/0/reverse/status").asText(),
        authority.semanticDistance(bridge, sourceId, targetId).status().name());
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

  @Test void surfaceShapeMaterialAndUseRemainIndependent() {
    var narrower = PatternSemantics.Relation.NARROWER;
    var unknown = PatternSemantics.Relation.UNKNOWN;
    assertEquals(narrower, vocabulary.relate("land:TransportInfrastructure", "land:BuiltStructure"));
    assertEquals(narrower, vocabulary.relate("land:BuiltStructure", "land:ArtificialSurface"));
    assertEquals(narrower, vocabulary.relate("land:ImperviousSurface", "land:ArtificialSurface"));
    assertEquals(unknown, vocabulary.relate("land:TransportInfrastructure", "land:ImperviousSurface"));
    assertEquals(unknown, vocabulary.relate("land:BuiltStructure", "land:ImperviousSurface"));
    assertEquals(unknown, vocabulary.relate("land:LinearNetwork", "land:ArealCoverage"));
    assertEquals(narrower, vocabulary.relate("land:ExcavatedCoverage", "land:SurfaceCut"));
    assertEquals(narrower, vocabulary.relate("land:DepositedCoverage", "land:SurfaceAccumulation"));
    assertEquals(unknown, vocabulary.relate("land:SurfaceCut", "land:ArealCoverage"));
    assertEquals(unknown, vocabulary.relate("land:SurfaceCut", "land:SurfaceAccumulation"));
    for (var site : Map.of("131", "land:MineralExtraction", "132", "land:WasteDisposal").entrySet()) {
      var rule = PatternRuleYaml.decode(code(CLC, site.getKey()));
      var working = (PatternRule.Qualification) rule.criteria();
      assertTrue(working.present());
      assertEquals(site.getValue(), working.predicate());
      var patch = rule.participants().getFirst();
      assertTrue(patch.path().isEmpty());
      assertEquals(PATCH, patch.bearer());
      assertEquals(patch.id(), working.participant());
    }
    assertEquals(narrower, vocabulary.relate("land:MarineWater", "land:SurfaceWater"));
    assertEquals(narrower, vocabulary.relate("land:SalineWater", "land:SurfaceWater"));
    assertEquals(unknown, vocabulary.relate("land:MarineWater", "land:SalineWater"));
    assertEquals(unknown, vocabulary.relate("land:RiverMouth", "land:TidalInfluence"));
    assertEquals(unknown, vocabulary.relate("land:LinearChannel", "land:ArealCoverage"));
    assertEquals(unknown, vocabulary.relate("land:WetlandHerb", "land:NaturalHerb"));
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
      var catalog = staged.getCatalogs().get(CLC);
      var source = catalog.identityCode(catalog.entries().getFirst());
      assertEquals(Authority.Subsumption.UNKNOWN, staged.subsumption(id, source, source));
      assertEquals(Authority.DistanceStatus.UNKNOWN, staged.semanticDistance(id, source, rule).status());
      assertEquals(MediationResult.Status.UNKNOWN, staged.mediate(id, source, rule).status());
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
    assertEquals(PatternComparison.Status.UNKNOWN, authority.compareIdentities(bridge, id, urban).status());
    assertEquals(Authority.DistanceStatus.UNKNOWN, authority.semanticDistance(annotations, id, urban).status());
    var match = authority.semanticDistance(bridge, id, urban);
    assertEquals(Authority.DistanceStatus.COMPATIBLE, match.status());
    assertEquals(0, match.distance());
    assertThrows(IllegalArgumentException.class,
        () -> authority.configure(request(List.of("corine_2018_draft"), "RULES")));
  }

  private static String calibrated(String observable, String unit, String width, String admission, String alpha) {
    return authority.configure(new Authority.ConfigurationRequest("prototype.test", "LAND", "land:LandCover",
        Map.of("urn", LandAuthority.URN, "domain", "LULC", "mediation",
            calibration(observable, unit, width, admission, alpha))));
  }

  private static Map<String, Object> calibration(String observable, String unit, String width, String admission, String alpha) {
    return Map.of("version", MediationPolicy.VERSION, "admission", admission, "admissionAlpha", alpha,
        "thresholdTolerances", Map.of(observable, Map.of("unit", unit, "halfWidth", width)));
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
    var published = authority.configure(new Authority.ConfigurationRequest("prototype.test", "LAND", "land:LandCover",
        Map.of("urn", LandAuthority.URN, "domain", "LULC", "mode", "RULES", "catalogs", List.of(CLC),
            "mediation", calibration(observable, "1", "0.10", "ALPHA_CUT", "0.5"))));
    var catalog = authority.getCatalogs().get(CLC);
    var entry = catalog.identityCode(catalog.entries().stream()
        .filter(e -> e.sourceCode().equals("111")).findFirst().orElseThrow());
    assertEquals(50, authority.semanticDistance(published, entry, candidate).distance());
    assertEquals(Authority.Subsumption.UNKNOWN, authority.subsumption(published, entry, candidate));
    assertEquals(entry, authority.mediate(published, entry, candidate).leftIdentity());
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
    assertEquals(Authority.DistanceStatus.INCOMPATIBLE,
        authority.semanticDistance(bridge, code(IGBP, "8"), code(IGBP, "9")).status());
    String otherSupport = open.replace("area-fraction", "annual-maximum-area-fraction");
    assertEquals(Authority.DistanceStatus.UNKNOWN, authority.semanticDistance(bridge, closed, otherSupport).status());
  }

  @Test void isolatesTheWorldCoverTreeExclusionFromOtherRequirementsInOpenMode() {
    var target = PatternRuleYaml.decode(code(WC, "10"));
    var exclusion = ((PatternRule.Group) target.criteria()).children().stream()
        .filter(c -> c instanceof PatternRule.Qualification q && !q.present()
            && q.predicate().equals("land:MangroveStand"))
        .findFirst().orElseThrow();
    for (var catalog : List.of(IGBP, CLC)) {
      for (var id : catalog.equals(IGBP) ? List.of("1", "2", "3", "4", "8", "9") : List.of("311", "312")) {
        var source = PatternRuleYaml.decode(code(catalog, id));
        var explicit = new PatternRule(2, source.composition(), source.participants(), source.profiles(),
            new PatternRule.Group(PatternRule.Logic.ALL, 0, List.of(source.criteria(), exclusion)),
            source.provenance());
        assertTrue(authority.validateRule(bridge, explicit).ready());
        var proof = RuleComparison.compare(explicit, target, vocabulary);
        if (catalog.equals(IGBP) && Set.of("1", "2", "3", "4").contains(id)) {
          assertEquals(List.of("land:CoverPatch lacks land:MangroveStand"),
              RuleComparison.unprovenRequirements(source, target, vocabulary), id);
          assertEquals(PatternComparison.Status.LEFT_REFINES_RIGHT, proof.status(), id);
        } else {
          // Neither savanna presence nor the stem-count branch proves the target.
          assertEquals(PatternComparison.Status.UNKNOWN, proof.status(), id);
        }
      }
    }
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
    assertEquals(PatternComparison.Status.LEFT_REFINES_RIGHT,
        authority.comparePatterns(bridge, "land:TidalChannel(land:FlowingWater)",
            "land:LinearChannel(land:FlowingWater)").status());
  }

  private static RuleEvaluation.Truth measure(String catalog, String sourceCode, Map<String, String> values) {
    return observe(catalog, sourceCode, values, Map.of());
  }

  private static RuleEvaluation.Truth observe(String catalog, String sourceCode, Map<String, String> values,
      Map<String, RuleEvaluation.Truth> attributes) {
    var rule = PatternRuleYaml.decode(code(catalog, sourceCode));
    return RuleEvaluation.evaluate(rule, new RuleEvaluation.Evidence() {
      public RuleEvaluation.Truth composition(PatternRule r) { return TRUE; }
      public RuleEvaluation.Finding finding(PatternRule r, PatternRule.Clause criterion) {
        if (criterion instanceof PatternRule.Qualification q) {
          var truth = attributes.get(q.predicate().substring("land:".length()));
          if (truth != null) return new RuleEvaluation.Finding(truth, true);
        }
        return RuleEvaluation.Finding.unknown();
      }
      public Optional<RuleEvaluation.NumericObservation> measurement(PatternRule r, PatternRule.Constraint c) {
        return Optional.ofNullable(values.get(c.observable().substring("land:".length())))
            .map(v -> new RuleEvaluation.NumericObservation(new BigDecimal(v), c.unit(), c.support()));
      }
    }).truth();
  }

  @Test void siteUsesAndEstuariesRequireEvidenceAtTheMappedScale() {
    var port = Map.of("WaterTransport", TRUE);
    assertEquals(UNKNOWN, observe(CLC, "123", Map.of(), port));
    assertEquals(TRUE, observe(CLC, "123", Map.of(), Map.of("WaterTransport", TRUE, "AirTransport", FALSE)));
    assertEquals(FALSE, observe(CLC, "123", Map.of(), Map.of("WaterTransport", TRUE, "AirTransport", TRUE)));
    assertEquals(TRUE, observe(CLC, "141", Map.of(), Map.of("UrbanGreenSpace", TRUE, "RecreationAndSportUse", FALSE)));
    assertEquals(FALSE, observe(CLC, "141", Map.of(), Map.of("UrbanGreenSpace", TRUE, "RecreationAndSportUse", TRUE)));
    var channel = Map.of("MappedCorridorWidth", "100");
    assertEquals(UNKNOWN, measure(CLC, "511", channel));
    for (var absent : List.of("RiverMouth", "TidalInfluence"))
      assertEquals(TRUE, observe(CLC, "511", channel, Map.of(absent, FALSE)));
    var mouth = Map.of("RiverMouth", TRUE, "TidalInfluence", TRUE);
    assertEquals(FALSE, observe(CLC, "511", channel, mouth));
    assertEquals(TRUE, observe(CLC, "522", Map.of(), mouth));
  }

  @Test void denseStandsAndSeasonalCrownSharesHaveDifferentDenominators() {
    for (var code : List.of("311", "312")) {
      var share = code.equals("311") ? "BroadleafCrownShare" : "ConiferCrownShare";
      var dense = Map.of("CanopyHeight", "5", "TreeFraction", "0.29", "TreeStemDensity", "500", share, "0.76");
      assertEquals(TRUE, measure(CLC, code, dense));
      var sparse = new HashMap<>(dense);
      sparse.put("TreeStemDensity", "499");
      assertEquals(FALSE, measure(CLC, code, sparse));
    }
    var mixed = Map.of("CanopyHeight", "5", "TreeFraction", "0.29", "TreeStemDensity", "500",
        "BroadleafCrownShare", "0.5", "ConiferCrownShare", "0.5");
    assertEquals(UNKNOWN, measure(CLC, "313", mixed));
    assertEquals(TRUE, observe(CLC, "313", mixed, Map.of("Plantation", TRUE)));
    var canopy = Map.of("TreeFraction", "0.61", "CanopyHeight", "2.1",
        "EvergreenCrownShare", "0.60", "DeciduousCrownShare", "0.4");
    assertEquals(TRUE, measure(IGBP, "5", canopy));
    for (var code : List.of("1", "2", "3", "4")) {
      var habit = List.of("1", "2").contains(code) ? "EvergreenCrownShare" : "DeciduousCrownShare";
      assertEquals(FALSE, measure(IGBP, code, canopy));
      assertEquals(UNKNOWN, measure(IGBP, code, Map.of("TreeFraction", "0.61", "CanopyHeight", "2.1")));
      assertEquals(TRUE, measure(IGBP, code, Map.of("TreeFraction", "0.61", "CanopyHeight", "2.1", habit, "0.601")));
    }
  }

  @Test void grasslandDoesNotDefaultAwayAnUnobservedFloodRegime() {
    var herb = Map.of("NaturalHerbFraction", "0.10", "WoodyFraction", "0.09");
    assertEquals(UNKNOWN, measure(WC, "30", herb));
    assertEquals(TRUE, observe(WC, "30", herb, Map.of("RegularlyFlooded", FALSE, "PermanentlyInundated", FALSE)));
    for (var flood : List.of("RegularlyFlooded", "PermanentlyInundated")) {
      var wet = Map.of(flood, TRUE, "MangroveStand", FALSE);
      assertEquals(FALSE, observe(WC, "30", herb, wet));
      assertEquals(TRUE, observe(WC, "90", herb, wet));
    }
  }

  @Test void distinguishesExposedSubstrateFromVegetationAndLandUse() {
    var narrower = PatternSemantics.Relation.NARROWER;
    assertEquals(narrower, vocabulary.relate("land:Rock", "land:ExposedMineral"));
    assertEquals(narrower, vocabulary.relate("land:Peat", "land:EarthMaterial"));
    assertEquals(PatternSemantics.Relation.UNKNOWN, vocabulary.relate("land:Peat", "land:ExposedMineral"));
    assertEquals(TRUE, observe(CLC, "331", Map.of("VegetationFraction", "0.10"), Map.of("NaturalSedimentLandform", TRUE)));
    var bare = Map.of("RockFraction", "0.90", "VegetationFraction", "0.099");
    assertEquals(TRUE, measure(CLC, "332", bare));
    assertEquals(FALSE, measure(CLC, "332", Map.of("RockFraction", "0.90", "VegetationFraction", "0.10")));
    assertEquals(FALSE, measure(CLC, "332", Map.of("RockFraction", "0.89", "VegetationFraction", "0.09")));
    assertEquals(UNKNOWN, measure(IGBP, "16", bare)); // Rule entailment does not populate observational evidence.
    var sparse = Map.of("VegetationFraction", "0.10");
    assertEquals(TRUE, observe(CLC, "333", sparse, Map.of("NaturallyExposedGround", TRUE, "YoungAfforestation", FALSE)));
    assertEquals(UNKNOWN, observe(CLC, "333", sparse, Map.of("NaturallyExposedGround", TRUE)));
    assertEquals(FALSE, observe(CLC, "333", sparse, Map.of("NaturallyExposedGround", TRUE, "YoungAfforestation", TRUE)));
    var rock = code(CLC, "332");
    var barren = code(IGBP, "16");
    var proof = authority.compareIdentities(bridge, rock, barren);
    assertEquals(PatternComparison.Status.LEFT_REFINES_RIGHT, proof.status());
    assertTrue(proof.explanations().stream().anyMatch(x -> x.contains("RockFraction") && x.contains("BarrenFraction")));
    assertEquals(1, authority.semanticDistance(bridge, barren, rock).distance()); // Open binding uses a flat cost.
    assertEquals(-1, authority.semanticDistance(bridge, rock, barren).distance());
    assertEquals(-1, authority.semanticDistance(bridge, code(WC, "60"), rock).distance());
  }

  @Test void independentWaterFindingSurvivesMediationOfDifferentArgumentCounts() {
    var wetland = code(IGBP, "11");
    var water = PatternRuleYaml.decode(code(IGBP, "17"));
    String presence = PatternRuleYaml.canonical(new PatternRule(2, water.composition(), water.participants(),
        water.profiles(), new PatternRule.Typical(water.criteria(), "Areal presence only"), water.provenance()));
    assertTrue(authority.mediate(bridge, presence, wetland).rightAdmittedForLeft());
    assertTrue(authority.mediate(bridge, wetland, presence).leftAdmittedForRight());
    assertEquals(-1, authority.semanticDistance(bridge, code(IGBP, "17"), wetland).distance());
  }

  @Test void separatesFloodCycleFromDriverUseAndBioticCover() {
    var narrower = PatternSemantics.Relation.NARROWER;
    var unknown = PatternSemantics.Relation.UNKNOWN;
    assertEquals(narrower, vocabulary.relate("land:SeasonalInundation", "land:RegularlyFlooded"));
    assertEquals(narrower, vocabulary.relate("land:TidalInundation", "land:RegularlyFlooded"));
    assertEquals(narrower, vocabulary.relate("land:TidalInundation", "land:TidalInfluence"));
    assertEquals(unknown, vocabulary.relate("land:SeaFloodProne", "land:TidalInundation"));
    assertEquals(unknown, vocabulary.relate("land:SeasonalInundation", "land:TidalInundation"));
    assertEquals(narrower, vocabulary.relate("land:PaddyRiceCultivation", "land:ArableCultivation"));
    assertEquals(UNKNOWN, observe(CLC, "213", Map.of(), Map.of("PaddyRiceCultivation", TRUE)));
    assertEquals(TRUE, observe(CLC, "213", Map.of(),
        Map.of("PaddyRiceCultivation", TRUE, "SeasonalInundation", TRUE, "TidalInundation", TRUE)));
    var flat = Map.of("IntertidalFlat", TRUE, "TidalInundation", TRUE, "MangroveStand", FALSE, "ArableCultivation", FALSE);
    assertEquals(TRUE, observe(CLC, "423", Map.of(), flat));
    for (var excluded : List.of("MangroveStand", "ArableCultivation")) {
      var evidence = new HashMap<>(flat);
      evidence.remove(excluded);
      assertEquals(UNKNOWN, observe(CLC, "423", Map.of(), evidence));
      evidence.put(excluded, TRUE);
      assertEquals(FALSE, observe(CLC, "423", Map.of(), evidence));
    }
    assertEquals(TRUE, observe(WC, "95", Map.of(),
        Map.of("MangroveStand", TRUE, "ShelteredTropicalCoast", TRUE, "TidalInundation", TRUE)));
    assertEquals(UNKNOWN, observe(WC, "95", Map.of(),
        Map.of("MangroveStand", TRUE, "ShelteredTropicalCoast", TRUE, "TidalInfluence", TRUE)));
    assertEquals(PatternComparison.Status.DISJOINT,
        authority.compareIdentities(bridge, code(CLC, "423"), code(WC, "95")).status());
  }

  @Test void keepsWaterloggingPeatOriginAndPermanentInundationIndependent() {
    var marsh = Map.of("InlandSetting", TRUE, "Waterlogged", TRUE, "FloodProne", TRUE);
    assertEquals(TRUE, observe(CLC, "411", Map.of(), marsh));
    assertEquals(UNKNOWN, observe(CLC, "412", Map.of(), marsh));
    assertEquals(TRUE, observe(CLC, "412", Map.of(), Map.of("MireOrigin", TRUE)));
    var wet = Map.of("PermanentlyInundated", TRUE);
    assertEquals(TRUE, observe(IGBP, "11", Map.of("WaterFraction", "0.599", "VegetationFraction", "0.41"), wet));
    assertEquals(FALSE, observe(IGBP, "11", Map.of("WaterFraction", "0.6", "VegetationFraction", "0.41"), wet));
    assertEquals(FALSE, observe(IGBP, "11", Map.of("WaterFraction", "0.3", "VegetationFraction", "0.1"), wet));
    assertEquals(UNKNOWN, observe(IGBP, "11", Map.of("WaterFraction", "0.3", "VegetationFraction", "0.2"), marsh));
    for (var flood : List.of("PermanentlyInundated", "RegularlyFlooded")) {
      assertEquals(TRUE, observe(WC, "90", Map.of("NaturalHerbFraction", "0.1"), Map.of(flood, TRUE, "MangroveStand", FALSE)));
      assertEquals(FALSE, observe(WC, "90", Map.of("NaturalHerbFraction", "0.1"), Map.of(flood, TRUE, "MangroveStand", TRUE)));
    }
  }

  @Test void separatesSnowPersistenceMinimumAreaAndTimeAboveThreshold() {
    for (var type : List.of("PersistentSward", "Perennial"))
      assertEquals(PatternSemantics.Relation.NARROWER, vocabulary.relate("land:" + type, "land:CoverPersistence"));
    assertEquals(PatternSemantics.Relation.UNKNOWN, vocabulary.relate("land:PersistentSward", "land:Perennial"));
    var persists = Map.of("Perennial", TRUE);
    assertEquals(TRUE, observe(WC, "70", Map.of(), persists));
    assertEquals(TRUE, observe(CLC, "335", Map.of("PerennialSnowIceFraction", "0.50"), persists));
    assertEquals(FALSE, observe(CLC, "335", Map.of("PerennialSnowIceFraction", "0.49"), persists));
    assertEquals(UNKNOWN, observe(CLC, "335", Map.of("SnowIceFraction", "1"), persists));
    var timed = code(IGBP, "15");
    for (var minimum : List.of(code(WC, "70"), code(CLC, "335"))) {
      assertEquals(-1, authority.semanticDistance(bridge, timed, minimum).distance());
      assertEquals(-1, authority.semanticDistance(bridge, minimum, timed).distance());
    }
  }

  @Test void distinguishesFreshBurnFromWoodyRecoveryOrLoss() {
    var fresh = Map.of("PriorNaturalVegetation", TRUE, "VisibleBurnScar", TRUE);
    var threshold = Map.of("TimeSinceFire", "1", "PostFireRecoveryFraction", "0.50");
    assertEquals(TRUE, observe(CLC, "334", threshold, fresh));
    assertEquals(UNKNOWN, observe(CLC, "334", threshold, Map.of("VisibleBurnScar", TRUE)));
    assertEquals(UNKNOWN, observe(CLC, "334", Map.of("TimeSinceFire", "0.1"), fresh));
    assertEquals(FALSE, observe(CLC, "334", Map.of("TimeSinceFire", "0", "PostFireRecoveryFraction", "0.51"), fresh));
    for (var invalid : List.of("-0.01", "1.01"))
      assertEquals(FALSE, observe(CLC, "334", Map.of("TimeSinceFire", invalid, "PostFireRecoveryFraction", "0"), fresh));
    for (var state : List.of("WoodlandRecovery", "WoodlandDegradation")) {
      assertEquals(FALSE, observe(CLC, "324", Map.of(), Map.of(state, TRUE, "VisibleBurnScar", TRUE)));
      assertEquals(TRUE, observe(CLC, "324", Map.of(), Map.of(state, TRUE, "VisibleBurnScar", FALSE)));
    }
    assertEquals(PatternComparison.Status.DISJOINT,
        authority.compareIdentities(bridge, code(CLC, "324"), code(CLC, "334")).status());
  }

  @Test void distinguishesParcelLayoutFromCropIdentityAndWaterSupply() {
    var unknown = PatternSemantics.Relation.UNKNOWN;
    assertEquals(unknown, vocabulary.relate("land:AnnualCrop", "land:ArableLand"));
    assertEquals(unknown, vocabulary.relate("land:AnnualCrop", "land:AnnualHerb"));
    assertEquals(unknown, vocabulary.relate("land:WithinParcelMixture", "land:ParcelMosaic"));
    assertEquals(unknown, vocabulary.relate("land:ParcelMosaic", "land:ArealCoverage"));
    assertEquals(unknown, vocabulary.relate("land:WithinParcelMixture", "land:ParcelCoverage"));
    assertEquals(PatternComparison.Status.LEFT_REFINES_RIGHT, authority.comparePatterns(bridge,
        "land:PlantedStand(land:Grapevine)", "land:ParcelCoverage(land:Cropland)").status());
    assertEquals(PatternComparison.Status.UNKNOWN, authority.comparePatterns(bridge,
        "land:ParcelMosaic(land:Cropland,land:NaturalVegetation)", "land:ArealCoverage(land:Cropland)").status());

    assertEquals(UNKNOWN, observe(CLC, "211", Map.of(), Map.of("RainfedCultivation", TRUE)));
    assertEquals(TRUE, observe(CLC, "211", Map.of(),
        Map.of("RainfedCultivation", TRUE, "RegularIrrigation", FALSE, "FixedIrrigationWorks", TRUE)));
    assertEquals(FALSE, observe(CLC, "211", Map.of(), Map.of("RainfedCultivation", TRUE, "RegularIrrigation", TRUE)));
    assertEquals(UNKNOWN, observe(CLC, "212", Map.of(), Map.of("FixedIrrigationWorks", TRUE)));
    assertEquals(TRUE, observe(CLC, "212", Map.of(), Map.of("RegularIrrigation", TRUE, "FixedIrrigationWorks", TRUE)));
    assertEquals(PatternComparison.Status.DISJOINT,
        authority.compareIdentities(bridge, code(CLC, "211"), code(CLC, "212")).status());
  }

  @Test void cropCycleAndCoverThresholdsHaveIndependentSupports() {
    var openAir = Map.of("GreenhouseCultivation", FALSE);
    assertEquals(TRUE, observe(WC, "40", Map.of("TimeToHarvestability", "12"), openAir));
    assertEquals(FALSE, observe(WC, "40", Map.of("TimeToHarvestability", "12.1"), openAir));
    assertEquals(FALSE, observe(WC, "40", Map.of("TimeToHarvestability", "6"), Map.of("GreenhouseCultivation", TRUE)));
    assertEquals(UNKNOWN, observe(WC, "40", Map.of("CroplandFraction", "1"), openAir));
    // At exactly 60% the cropland threshold takes precedence over the mosaic.
    var sixty = Map.of("CroplandFraction", "0.60");
    assertEquals(TRUE, measure(IGBP, "12", sixty));
    var below = Map.of("CroplandFraction", "0.599");
    assertEquals(FALSE, measure(IGBP, "12", below));
    assertEquals(TRUE, observe(IGBP, "14", below, Map.of("FineGrainedCultivation", TRUE)));
    assertEquals(FALSE, observe(IGBP, "14", sixty, Map.of("FineGrainedCultivation", TRUE)));
    assertEquals(FALSE, observe(IGBP, "14", Map.of("CroplandFraction", "0.61"), Map.of("FineGrainedCultivation", TRUE)));
    assertEquals(FALSE, measure(IGBP, "14", sixty));
    assertEquals(UNKNOWN, measure(IGBP, "14", below));
  }

  @Test void distinguishesSwardPersistenceFromUseAndNaturalOrigin() {
    for (var use : List.of("GrazingUse", "ForageMowing", "StrongHumanDisturbance")) {
      assertEquals(UNKNOWN, observe(CLC, "231", Map.of(), Map.of(use, TRUE)), use);
      assertEquals(TRUE, observe(CLC, "231", Map.of(), Map.of(use, TRUE, "PersistentSward", TRUE)), use);
      assertEquals(FALSE, observe(CLC, "231", Map.of(), Map.of(use, TRUE, "PersistentSward", FALSE)), use);
    }
    assertEquals(PatternSemantics.Relation.NARROWER, vocabulary.relate("land:NaturalShrub", "land:NaturalVegetation"));
    assertEquals(PatternSemantics.Relation.NARROWER, vocabulary.relate("land:NaturalHerb", "land:NaturalVegetation"));
    for (var type : List.of("WetlandHerb", "AnnualHerb", "Graminoid", "DwarfShrub", "SclerophyllousShrub"))
      assertEquals(PatternSemantics.Relation.UNKNOWN, vocabulary.relate("land:" + type, "land:NaturalVegetation"), type);
    assertEquals(UNKNOWN, measure(WC, "30", Map.of("HerbFraction", "0.9", "WoodyFraction", "0.05")));
    assertEquals(UNKNOWN, measure(WC, "20", Map.of("ShrubFraction", "0.9", "ShrubHeight", "1", "TreeFraction", "0.05")));
    assertEquals(TRUE, measure(WC, "20", Map.of("NaturalShrubFraction", "0.1", "ShrubHeight", "1", "TreeFraction", "0.05")));
  }

  @Test void admitsManagedHeathButKeepsYoungAfforestationSeparate() {
    var managed = Map.of("ClimaxScrub", FALSE, "HeathMaintenance", TRUE, "YoungAfforestation", FALSE);
    assertEquals(TRUE, observe(CLC, "322", Map.of(), managed));
    assertEquals(FALSE, observe(CLC, "323", Map.of(), managed));
    for (var c : List.of("322", "323")) {
      assertEquals(TRUE, observe(CLC, c, Map.of(), Map.of("ClimaxScrub", TRUE, "YoungAfforestation", FALSE)));
      assertEquals(UNKNOWN, observe(CLC, c, Map.of(), Map.of("ClimaxScrub", TRUE)));
      assertEquals(FALSE, observe(CLC, c, Map.of(),
          Map.of("ClimaxScrub", TRUE, "HeathMaintenance", TRUE, "YoungAfforestation", TRUE)));
    }
    assertEquals(PatternSemantics.Relation.NARROWER,
        vocabulary.relate("land:YoungAfforestation", "land:WoodlandRecovery"));
    assertEquals(UNKNOWN, observe(CLC, "324", Map.of(), Map.of("WoodlandRecovery", TRUE)));
    assertEquals(TRUE, observe(CLC, "324", Map.of(), Map.of("WoodlandRecovery", TRUE, "VisibleBurnScar", FALSE)));
  }

  @Test void exercisesPublishedCoverBoundariesAgainstSyntheticEvidence() {
    var shrubs = Map.of("ShrubFraction","0.60","ShrubHeight","1");
    assertEquals(PatternComparison.Status.DISJOINT,
        authority.compareIdentities(bridge, code(IGBP, "6"), code(IGBP, "7")).status());
    assertEquals(FALSE, measure(IGBP,"6",shrubs));
    assertEquals(TRUE, measure(IGBP,"7",shrubs));
    var savanna = Map.of("TreeFraction","0.30","CanopyHeight","2.1");
    assertEquals(TRUE, measure(IGBP,"8",savanna));
    assertEquals(FALSE, measure(IGBP,"9",savanna));
    var below = Map.of("TreeFraction","0.299","CanopyHeight","2.1");
    assertEquals(FALSE, measure(IGBP,"8",below));
    assertEquals(TRUE, measure(IGBP,"9",below));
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
    patch.put("LargestComponentParcelArea", "25");
    assertEquals(FALSE, measure(CLC, "243", patch));
    patch.put("LargestComponentParcelArea", "24.9");
    patch.put("NaturalPatchFraction", "0.75");
    assertEquals(FALSE, measure(CLC, "243", patch));

    // One vineyard footprint cannot count again as a fruit orchard.
    patch.putAll(Map.of("NaturalPatchFraction", "0.25", "PermanentCropParcelFraction", "0.4",
        "VineParcelFraction", "0.4", "FruitParcelFraction", "0", "OliveParcelFraction", "0"));
    assertEquals(FALSE, measure(CLC, "242", patch));
    patch.remove("FruitParcelFraction");
    assertEquals(UNKNOWN, measure(CLC, "242", patch));
    patch.putAll(Map.of("PermanentCropParcelFraction", "0.75", "FruitParcelFraction", "0.35"));
    assertEquals(TRUE, measure(CLC, "242", patch));
    patch.put("LargestComponentParcelArea", "25");
    assertEquals(FALSE, measure(CLC, "242", patch));
    for (var other : List.of("221", "222", "223", "243"))
      assertEquals(PatternComparison.Status.DISJOINT,
          authority.compareIdentities(bridge, code(CLC, "242"), code(CLC, other)).status(), other);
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
