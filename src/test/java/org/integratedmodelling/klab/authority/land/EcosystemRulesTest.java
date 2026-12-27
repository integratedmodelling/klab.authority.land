package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.*;
import java.util.*;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class EcosystemRulesTest {
  private final LandAuthority authority = new LandAuthority();
  private final Map<String, PatternCatalog> catalogs = authority.getEcosystemRuleCatalogs();
  private final Map<String, String> ids = new HashMap<>();
  private final List<String> names = catalogs.keySet().stream().sorted().toList();
  private String binding;
  private Authority.ConfigurationRequest request;

  @BeforeAll void configure() {
    var semantics = new EcosystemWorldview();
    authority.bindWorldview(semantics);
    request = new Authority.ConfigurationRequest("imod", "ECOSYSTEM", "ecology:Ecosystem",
        Map.of("urn", LandAuthority.URN, "domain", "ECOSYSTEM", "mode", "RULES", "catalogs", names));
    binding = authority.configure(request);
    catalogs.forEach((name, catalog) -> catalog.entries().forEach(entry -> {
      String key = (name.startsWith("get") ? "GET/" : "") + entry.sourceCode();
      assertNull(ids.put(key, catalog.identityCode(entry)), key);
    }));
  }

  @AfterAll void close() {
    if (binding != null) authority.releaseConfiguration(binding);
    authority.close();
  }

  @Test void preservesPublishedAliasesAndRestoresFrozenRules() throws Exception {
    assertEquals(5, catalogs.size());
    assertEquals(146, catalogs.get("get21_ecosystem_pilot").entries().size());
    assertEquals(270, catalogs.get("eunis2021_terrestrial_pilot").entries().size());
    assertEquals(253, catalogs.get("eunis2022_marine_pilot").entries().size());
    assertEquals(21, catalogs.get("eunis2012_inland_pilot").entries().size());
    var lists = authority.getCodelists(binding);
    var snapshot = EntrySnapshotCodec.capture(request, names.stream().map(catalogs::get).toList());
    var pending = authority.restoreConfiguration(request, snapshot);
    try {
      var staged = authority.getCodelists(pending);
      var repo = System.getProperty("ecosystem.codelists");
      var overlay = repo == null ? null : new ObjectMapper().readTree(Files.readString(Path.of(repo))).required("codelists");
      for (var catalog : catalogs.values()) {
        var list = lists.get(catalog.id());
        if (EcosystemCatalogs.projection(catalog)) {
          var pilot = authority.getCatalogs().get(catalog.id());
          for (var entry : pilot.entries()) assertEquals(pilot.identityCode(entry), list.value(entry.alias()));
        }
        var actual = new TreeMap<String, String>();
        for (var entry : catalog.entries()) {
          var id = catalog.identityCode(entry);
          actual.put(entry.alias(), id);
          assertEquals(id, list.value(entry.alias()));
          assertEquals(id, staged.get(catalog.id()).value(entry.alias()));
          assertEquals(id, authority.resolveIdentity(binding, id).getId());
          assertEquals(0, authority.semanticDistance(binding, id, id).distance(), entry.sourceCode());
        }
        if (overlay != null) {
          var data = java.util.stream.StreamSupport.stream(overlay.spliterator(), false).filter(x -> x.path("listId").asText().equals(catalog.id()))
              .map(x -> x.required("entries")).toList();
          assertEquals(1, data.size());
          assertEquals(new ObjectMapper().valueToTree(actual), data.getFirst());
        }
      }
      assertEquals(Authority.DistanceStatus.UNKNOWN,
          authority.semanticDistance(pending, ids.get("Marine"), ids.get("MA522")).status());
    } finally {
      authority.releaseConfiguration(pending);
    }
  }

  /** Independent check for a stated denial and its positive counterpart on the same patch.
   * A possible alternative alone never proves that two full descriptions conflict. */
  private static Set<String> required(PatternRule.Clause clause) {
    if (clause instanceof PatternRule.Qualification q)
      return Set.of((q.present() ? "" : "!") + q.predicate());
    var group = (PatternRule.Group) clause;
    if (group.operator() == PatternRule.Logic.ANY) return Set.of();
    assertEquals(PatternRule.Logic.ALL, group.operator());
    var result = new HashSet<String>();
    group.children().forEach(child -> result.addAll(required(child)));
    return result;
  }

  private static boolean contradicts(Set<String> left, Set<String> right) {
    for (String fact : left) {
      if (fact.startsWith("!") && right.contains(fact.substring(1))) return true;
    }
    return false;
  }

  @Test void onlySourceInclusionCanIssueANativeClass() {
    for (var catalog : catalogs.values()) {
      if (!EcosystemCatalogs.projection(catalog)) continue;
      var keys = new HashMap<String, String>();
      var facts = new HashMap<String, Set<String>>();
      for (var entry : catalog.entries()) {
        keys.put(entry.sourceCode(), catalog.identityCode(entry));
        facts.put(entry.sourceCode(), required(entry.rule().criteria()));
      }
      for (var target : catalog.entries()) {
        for (var candidate : catalog.entries()) {
          var left = facts.get(target.sourceCode());
          var right = facts.get(candidate.sourceCode());
          var result = authority.semanticDistance(binding, keys.get(target.sourceCode()), keys.get(candidate.sourceCode()));
          if (candidate == target) {
            assertEquals(Authority.DistanceStatus.COMPATIBLE, result.status());
            assertEquals(0, result.distance());
          } else if (catalog.strictlyIncludes(target, candidate)) {
            assertEquals(Authority.DistanceStatus.COMPATIBLE, result.status());
            assertTrue(result.distance() > 0);
          } else if (contradicts(left, right) || contradicts(right, left)) {
            assertEquals(Authority.DistanceStatus.INCOMPATIBLE, result.status(),
                () -> candidate.sourceCode() + " vs " + target.sourceCode());
          } else assertEquals(Authority.DistanceStatus.UNKNOWN, result.status(),
              () -> candidate.sourceCode() + " supplied " + target.sourceCode());
        }
      }
    }
    reject("GET/M1.1", "MB522");
    reject("GET/T2", "TemperateOrBorealForest");
    reject("N11", "N12");
    reject("C3.2", "C3.3");
    accept("GET/M", "GET/M1.1");
    accept("MA52", "MA522");
    reject("MA522", "MA52");
  }

  @Test void explicitExclusionsAndAlternativesRemainLocalToTheSource() {
    var inland = catalogs.get("eunis2012_inland_pilot");
    var byCode = new HashMap<String, PatternCatalog.Entry>();
    inland.entries().forEach(e -> byCode.put(e.sourceCode(), e));
    var otherReeds = byCode.get("C3.2").definitionCode();
    var canes = byCode.get("C3.3").definitionCode();
    assertEquals(PatternComparison.Status.DISJOINT,
        authority.compareIdentities(binding, otherReeds, canes).status());
    assertEquals(Authority.DistanceStatus.INCOMPATIBLE,
        authority.semanticDistance(binding, otherReeds, canes).status());
    var shore = (PatternRule.Group) byCode.get("C3.6").rule().criteria();
    var alternatives = shore.children().stream().filter(PatternRule.Group.class::isInstance)
        .map(PatternRule.Group.class::cast).findFirst().orElseThrow();
    assertEquals(PatternRule.Logic.ANY, alternatives.operator());
    assertEquals(Set.of("ecology:SoftSubstrate", "ecology:MobileSubstrate"),
        alternatives.children().stream().map(PatternRule.Qualification.class::cast)
            .map(PatternRule.Qualification::predicate).collect(java.util.stream.Collectors.toSet()));
    reject("C3.6", "C3.7");
    reject("C3.7", "C3.6");
  }

  @Test void classifierAxesAreAbstractAndDoNotCollapseIndependentTraits() {
    var worldview = new EcosystemWorldview();
    var patch = "ecology:HabitatPatch";
    assertEquals(PatternSemantics.Relation.NARROWER,
        worldview.relate("ecology:Eutrophic", "ecology:TrophicState"));
    assertEquals(PatternSemantics.Relation.NARROWER,
        worldview.relate("ecology:ScotsPineDominated", "ecology:PrincipalWoodySpecies"));
    assertTrue(worldview.validateAttribution(patch,
        List.of("ecology:PineFormation", "not ecology:ScotsPineDominated")));
    assertFalse(worldview.validateAttribution(patch,
        List.of("ecology:ScotsPineDominated", "ecology:ItalianAlderDominated")));
    assertNull(worldview.negatedAttribute("ecology:PrincipalWoodySpecies"));
    // GET M2.4 is abyssal water, M3.3 is seabed. Depth must not entail a bottom habitat.
    assertEquals(PatternSemantics.Relation.NARROWER,
        worldview.relate("ecology:Abyssal", "ecology:MarineDepthZone"));
    assertTrue(worldview.validateAttribution(patch,
        List.of("ecology:Abyssal", "ecology:WaterColumn")));
    assertEquals(PatternSemantics.Relation.NARROWER,
        worldview.relate("ecology:BlackAlderFormation", "ecology:AlderFormation"));
    assertTrue(worldview.validateAttribution(patch,
        List.of("ecology:Mesotrophic", "ecology:Moist", "ecology:Submediterranean")));
    assertFalse(worldview.validateAttribution(patch, List.of("ecology:TrophicState")));
    assertFalse(worldview.validateAttribution(patch,
        List.of("ecology:Mesotrophic", "ecology:Eutrophic")));
    assertFalse(worldview.validateAttribution(patch,
        List.of("ecology:Deciduous", "ecology:Evergreen")));
    assertTrue(worldview.validateAttribution(patch,
        List.of("ecology:MixedLeafPersistence", "ecology:ShallowSoil")));
    assertTrue(worldview.validateAttribution(patch,
        List.of("ecology:AnnualVegetation", "ecology:PerennialVegetation")));
  }

  @Test void terrestrialCorrectionsPreserveExceptionsAndSeparateUnknownFromConflict() {
    accept("ForestOrThicket", "T22");
    for (String request : List.of("Forest", "BroadleavedForest", "EvergreenForest", "TerrestrialForest"))
      reject(request, "T22");
    accept("Humid", "T22");
    accept("Rocky", "T3D");
    accept("SeasonalDrought", "R1B");
    accept("LowStature", "R1S");
    reject("Montane", "R56");
    for (var pair : List.of("R41 S21", "S26 S27", "Q25 Q44", "Q42 Q46", "U33 U32", "V53 V54",
        "U23 U22", "U27 U26", "U37 U36", "V63 V42", "T22 T23",
        "T12 T1G", "T3F T3G", "T3D T33", "T3D T37", "T3D T38", "T3D T3A")) {
      var codes = pair.split(" ");
      assertEquals(Authority.DistanceStatus.INCOMPATIBLE,
          authority.semanticDistance(binding, ids.get(codes[0]), ids.get(codes[1])).status(), pair);
    }
    for (var pair : List.of("V37 V34", "U2A U27", "Q42 Q41")) {
      var codes = pair.split(" ");
      assertEquals(Authority.DistanceStatus.UNKNOWN,
          authority.semanticDistance(binding, ids.get(codes[0]), ids.get(codes[1])).status(), pair);
    }
  }

  @Test void ecologicalControls() {
    for (String code : List.of("MA522", "MB522", "MA623", "GET/M1.1")) accept("Seagrass", code);
    accept("SeagrassHabitat", "MB252");
    reject("Seagrass", "MB252");
    reject("Seagrass", "MA52");
    accept("InlandWater", "GET/F2.6");
    accept("SalineStillWater", "GET/F2.6");
    accept("SalineStillWater", "C1.5");
    reject("Freshwater", "GET/F2.6");
    reject("Freshwater", "C1.5");
    accept("PermanentStillFreshwater", "GET/F2.2");
    accept("PermanentStillFreshwater", "C1.2");
    reject("PermanentStillFreshwater", "C1.6");
    accept("Fen", "Q45");
    reject("Peatland", "Q45");
    accept("PeatFen", "Q22");
    accept("PeatFen", "GET/TF1.7");
    accept("TreeDominated", "T17");
    accept("TreeDominated", "GET/T2.2");
    accept("TerrestrialCropland", "V11");
    accept("TerrestrialCropland", "GET/T7.1");
    reject("TerrestrialCropland", "GET/F3.3");
    reject("Marine", "GET/MT");
    reject("Marine", "GET/MFT");
    reject("Tidal", "MA13");
    accept("ForestOrThicket", "T3D");
    reject("Forest", "T3D");
    reject("EvergreenForest", "T3D");
    reject("ConiferForest", "T3D");
    reject("TerrestrialForest", "T3D");
    accept("IntermittentFlow", "GET/F1.6");
    accept("IntermittentFlow", "C2.5");
    accept("ManagedCropland", "GET/F3.3");
    accept("EvergreenForest", "GET/T2.4");
  }

  private void accept(String target, String candidate) { check(target, candidate, true); }
  private void reject(String target, String candidate) { check(target, candidate, false); }

  private void check(String target, String candidate, boolean expected) {
    var left = Objects.requireNonNull(ids.get(target), target);
    var right = Objects.requireNonNull(ids.get(candidate), candidate);
    var result = authority.semanticDistance(binding, left, right);
    assertEquals(expected, result.status() == Authority.DistanceStatus.COMPATIBLE,
        () -> target + " from " + candidate + " " + result);
    assertEquals(expected, authority.subsumption(binding, left, right) == Authority.Subsumption.SUBSUMES);
  }
}
