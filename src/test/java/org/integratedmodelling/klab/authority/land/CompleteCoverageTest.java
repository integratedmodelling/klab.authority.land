package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.PatternRule.*;
import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.Test;

class CompleteCoverageTest {
  private static final Support PATCH = new Support("reference-patch", "reference-year", "patch-character");
  private static final String AREAL = "land:Areal(land:Artificial)";
  private static final String CONTINUOUS = "land:Continuous(land:Artificial)";
  private static final String INDUSTRIAL = "land:Dominant(land:Artificial)";
  private static final String ATTRIBUTED = "land:ContinuousCoverage(land:Artificial)";
  private static final String IMPLIED = "land:ArealCoverage(land:Developed)";
  private static final Qualification USE =
      new Qualification("patch", PredicateType.ATTRIBUTE, "land:Use", true, PATCH);
  private static final Qualification HOME =
      new Qualification("patch", PredicateType.ATTRIBUTE, "land:Home", true, PATCH);
  private static final RuleSemantics SEMANTICS = new CoverageHost();
  private static class CoverageHost implements RuleSemantics {
    public String worldview() { return "test"; }
    public String validate(String reference, Role role) { return reference; }
    public String validateTyped(String reference, String type) { return reference; }
    public String validateObservable(String expression) { return expression; }
    public boolean validateAttribution(String bearer, List<String> predicates) { return true; }
    public boolean sameUnaryArgumentContract(String a, String b) { return true; }
    public boolean isArealCoverage(String configuration) {
      return "land:DominantCover".equals(configuration) || RuleSemantics.super.isArealCoverage(configuration);
    }
    public int refinementDistance(String a, String b) { return 2; }
    public Relation relate(String a, String b) {
      if (a.equals(b)) return Relation.EQUIVALENT;
      if (a.equals("land:Continuous") && b.equals("land:Areal")) return Relation.NARROWER;
      if (a.equals("land:Areal") && b.equals("land:Continuous")) return Relation.BROADER;
      if (a.equals("land:Artificial") && b.equals("land:Material")) return Relation.NARROWER;
      if (a.equals("land:Material") && b.equals("land:Artificial")) return Relation.BROADER;
      if (isArealCoverage(a) && b.equals("land:ArealCoverage")) return Relation.NARROWER;
      if (a.equals("land:ArealCoverage") && isArealCoverage(b)) return Relation.BROADER;
      return Relation.UNKNOWN;
    }
    public boolean impliesAttributedPredicate(String asserted, String required, String bearer) {
      return asserted.equals("land:Artificial") && required.equals("land:Developed")
          && bearer.equals("land:Patch");
    }
  }

  private static PatternRule rule(String composition, Clause criteria) {
    return new PatternRule(2, composition,
        List.of(new Participant("patch", List.of(), "land:Patch")), List.of(), criteria,
        new Provenance("urn:test", "source", "Fixture"));
  }

  @Test void unrelatedCompleteCoverageRejectsButDoesNotProveDisjointness() {
    var a = rule(CONTINUOUS, USE);
    var b = rule(INDUSTRIAL, USE);
    var result = RuleComparison.compareComplete(a, b, SEMANTICS);
    assertTrue(result.leftForRight().missingCoverage());
    assertTrue(result.rightForLeft().missingCoverage());
    assertNotEquals(PatternComparison.Status.DISJOINT, result.status());
    assertEquals(PatternComparison.Status.UNKNOWN, RuleComparison.compare(a, b, SEMANTICS).status());
    assertFalse(RuleComparison.compare(a, b, SEMANTICS).leftForRight().missingCoverage());
  }

  @Test void refinementIsDirectionalAndExtraCriteriaDoNotVetoIt() {
    var a = rule(CONTINUOUS, new Group(Logic.ALL, 0, List.of(USE, HOME)));
    var b = rule(AREAL, USE);
    var result = RuleComparison.compareComplete(a, b, SEMANTICS);
    assertEquals(PatternComparison.Status.LEFT_REFINES_RIGHT, result.status());
    assertFalse(result.leftForRight().missingCoverage());
    assertEquals(3, result.leftForRight().refinementDistance());
    assertTrue(result.rightForLeft().missingCoverage());
  }

  @Test void unrelatedMaterialInAnAlignedSlotIsMissing() {
    var result = RuleComparison.compareComplete(rule(AREAL, USE),
        rule("land:Areal(land:Water)", USE), SEMANTICS);
    assertTrue(result.leftForRight().missingCoverage());
    assertTrue(result.rightForLeft().missingCoverage());
  }

  @Test void arealIdentityAttributionSuppliesDirectionalCoverageThroughTheAuthority() {
    var source = rule(ATTRIBUTED, USE);
    var target = rule(IMPLIED, USE);
    var catalog = new PatternCatalog("attribution_fixture", PatternCatalog.Domain.LULC, "v1",
        URI.create("urn:test:attribution"), List.of(
            new PatternCatalog.Entry("Source", "Source", ATTRIBUTED, "1", null, List.of(), source),
            new PatternCatalog.Entry("Target", "Target", IMPLIED, "2", null, List.of(), target)));
    var sourceCode = PatternRuleYaml.canonical(source);
    var targetCode = PatternRuleYaml.canonical(target);
    try (var provider = new LandAuthority()) {
      provider.registerCatalog(catalog);
      provider.bindWorldview(SEMANTICS);
      for (String mode : List.of("OPEN", "COMPLETE")) {
        var request = new Authority.ConfigurationRequest(SEMANTICS.worldview(), "LAND", "land:Cover",
            Map.of("urn", LandAuthority.URN, "domain", "LULC", "catalogs", List.of(catalog.id()),
                "mode", "RULES", LandAuthority.COVERAGE_COMPARISON, mode,
                "mediation", Map.of("version", "fuzzy-ratios-1")));
        String id = provider.configure(request);
        assertEquals(Authority.DistanceStatus.COMPATIBLE,
            provider.semanticDistance(id, targetCode, sourceCode).status());
        var comparison = provider.compareIdentities(id, sourceCode, targetCode);
        assertEquals(PatternComparison.Status.LEFT_REFINES_RIGHT, comparison.status());
        assertFalse(comparison.leftForRight().missingCoverage());
        var mediation = provider.mediate(id, sourceCode, targetCode);
        assertEquals(MediationResult.Status.DEFINED, mediation.status());
        assertTrue(mediation.leftAdmittedForRight());
        assertFalse(mediation.rightAdmittedForLeft());
        if (mode.equals("COMPLETE")) {
          assertEquals(3, comparison.leftForRight().refinementDistance());
          assertTrue(comparison.rightForLeft().missingCoverage());
        }
        provider.releaseConfiguration(id);
      }
    }
  }

  @Test void arealAttributionRequiresTheSameBearerAndAnAlignedPositiveSlot() {
    var sameConfiguration = RuleComparison.compareComplete(rule(IMPLIED, USE),
        rule("land:ArealCoverage(land:Artificial)", USE), SEMANTICS);
    assertEquals(PatternComparison.Status.RIGHT_REFINES_LEFT, sameConfiguration.status());
    assertTrue(sameConfiguration.leftForRight().missingCoverage());
    assertEquals(1, sameConfiguration.rightForLeft().refinementDistance());

    var source = rule("land:ArealCoverage(land:Artificial,land:Water)", USE);
    var swapped = rule("land:ArealCoverage(land:Water,land:Developed)", USE);
    assertEquals(PatternComparison.Status.UNKNOWN, RuleComparison.compare(source, swapped, SEMANTICS).status());

    var shifted = new Qualification("patch", PredicateType.ATTRIBUTE, "land:Use", true,
        new Support("different-patch", PATCH.time(), PATCH.aggregation()));
    assertEquals(PatternComparison.Status.UNKNOWN,
        RuleComparison.compare(rule(ATTRIBUTED, USE), rule(IMPLIED, shifted), SEMANTICS).status());

    var slots = List.of(new Participant("patch", List.of(), "land:Patch"),
        new Participant("material", List.of(0), "land:Other"));
    var boundSource = new PatternRule(2, ATTRIBUTED, slots, List.of(), USE, source.provenance());
    var boundTarget = new PatternRule(2, IMPLIED, slots, List.of(), USE, source.provenance());
    assertEquals(PatternComparison.Status.UNKNOWN,
        RuleComparison.compare(boundSource, boundTarget, SEMANTICS).status());
    assertTrue(RuleComparison.compareComplete(boundSource, boundTarget, SEMANTICS)
        .leftForRight().missingCoverage());
  }

  @Test void differentSupportsOrUnknownArgumentContractsAreNotClosed() {
    var a = rule(CONTINUOUS, USE);
    var shifted = new Qualification("patch", PredicateType.ATTRIBUTE, "land:Use", true,
        new Support("different-patch", PATCH.time(), PATCH.aggregation()));
    var result = RuleComparison.compareComplete(a, rule(INDUSTRIAL, shifted), SEMANTICS);
    assertFalse(result.leftForRight().missingCoverage());
    assertFalse(result.rightForLeft().missingCoverage());

    var shapeWithNoAlignment = rule("land:Areal(land:Artificial,land:Water)", USE);
    result = RuleComparison.compareComplete(shapeWithNoAlignment, rule(AREAL, USE), SEMANTICS);
    assertFalse(result.leftForRight().missingCoverage());
    assertFalse(result.rightForLeft().missingCoverage());
  }

  @Test void patchImplicationsProvePresenceButCannotTransferAnArrangement() {
    for (var head : List.of("land:DominantCover", "land:ContinuousCoverage", "land:DiscontinuousCoverage")) {
      var source = rule(head + "(land:Artificial)", USE);
      var target = rule(head + "(land:Developed)", USE);
      var presence = rule(IMPLIED, USE);
      var proof = RuleComparison.compareComplete(source, presence, SEMANTICS);
      assertEquals(PatternComparison.Status.LEFT_REFINES_RIGHT, proof.status(), head);
      assertEquals(3, proof.leftForRight().refinementDistance(), head);
      assertTrue(proof.rightForLeft().missingCoverage(), head);
      assertEquals(PatternComparison.Status.RIGHT_REFINES_LEFT,
          RuleComparison.compare(presence, source, SEMANTICS).status(), head);
      var unsupported = RuleComparison.compareComplete(source, target, SEMANTICS);
      assertEquals(PatternComparison.Status.UNKNOWN, unsupported.status(), head);
      assertTrue(unsupported.leftForRight().missingCoverage(), head);
      assertEquals(PatternComparison.Status.UNKNOWN, RuleComparison.compare(target, source, SEMANTICS).status(), head);
      // True taxonomy specialization still refines the same arrangement.
      assertEquals(PatternComparison.Status.LEFT_REFINES_RIGHT,
          RuleComparison.compare(source, rule(head + "(land:Material)", USE), SEMANTICS).status(), head);
    }
  }

  @Test void anExplicitSlotUsesItsOwnAttributionOrDefersIt() {
    var composition = "land:DominantCover(land:Artificial)";
    var provenance = rule(composition, USE).provenance();
    var explicit = List.of(new Participant("patch", List.of(), "land:Other"),
        new Participant("material", List.of(0), "land:Patch"));
    var source = new PatternRule(2, composition, explicit, List.of(), USE, provenance);
    var target = new PatternRule(2, "land:DominantCover(land:Developed)", explicit, List.of(), USE, provenance);
    assertEquals(PatternComparison.Status.LEFT_REFINES_RIGHT, RuleComparison.compare(source, target, SEMANTICS).status());

    var deferred = List.of(new Participant("patch", List.of(), "land:Patch"),
        new Participant("material", List.of(0), null));
    source = new PatternRule(2, composition, deferred, List.of(), USE, provenance);
    target = new PatternRule(2, IMPLIED, deferred, List.of(), USE, provenance);
    assertEquals(PatternComparison.Status.UNKNOWN, RuleComparison.compare(source, target, SEMANTICS).status());
  }

  @Test void completeCoverageRefusesOnlyADeclaredUnarySpecializationAgainstAnArealList() {
    var one = rule("land:DominantCover(land:Artificial)", USE);
    var list = rule("land:ArealCoverage(land:Artificial,land:Water)", USE);
    var proof = RuleComparison.compareComplete(one, list, SEMANTICS);
    assertEquals(PatternComparison.Status.UNKNOWN, proof.status());
    assertTrue(proof.leftForRight().missingCoverage());
    assertTrue(proof.rightForLeft().missingCoverage());
    assertFalse(RuleComparison.compare(one, list, SEMANTICS).leftForRight().missingCoverage());
    var unknown = new CoverageHost() {
      @Override public boolean sameUnaryArgumentContract(String a, String b) { return false; }
    };
    for (var target : List.of(list, rule("land:ArealCoverage(land:Artificial)", USE))) {
      var unassessed = RuleComparison.compareComplete(one, target, unknown);
      assertEquals(PatternComparison.Status.UNKNOWN, unassessed.status());
      assertFalse(unassessed.leftForRight().missingCoverage());
      assertFalse(unassessed.rightForLeft().missingCoverage());
    }
  }

  @Test void unaryMaterialContractDoesNotCoverNestedOrQuantifiedOrMultipleSlots() {
    for (var argument : List.of("land:Layer(land:Artificial)", "+land:Artificial",
        "land:Artificial,land:Water", "++land:Artificial,+land:Water")) {
      var one = rule("land:DominantCover(" + argument + ")", USE);
      var other = rule("land:ArealCoverage(" + argument + ")", USE);
      var result = RuleComparison.compareComplete(one, other, SEMANTICS);
      assertEquals(PatternComparison.Status.UNKNOWN, result.status(), argument);
      assertFalse(result.leftForRight().missingCoverage(), argument);
      assertFalse(result.rightForLeft().missingCoverage(), argument);
    }
  }

  @Test void fuzzyComparisonCannotDropUnaryMarksToProveConfigurationRefinement() {
    try (var provider = new LandAuthority()) {
      provider.bindWorldview(SEMANTICS);
      var binding = provider.configure(new Authority.ConfigurationRequest(SEMANTICS.worldview(),
          "LAND", "land:Cover", Map.of("urn", LandAuthority.URN, "domain", "LULC",
              LandAuthority.COVERAGE_COMPARISON, "COMPLETE", "mediation", Map.of("version", MediationPolicy.VERSION))));
      var dominant = "land:DominantCover(land:Artificial)";
      var presence = "land:ArealCoverage(land:Artificial)";
      var marked = "land:DominantCover(+land:Artificial)";
      assertTrue(provider.mediate(binding, dominant, presence).leftAdmittedForRight());
      assertTrue(provider.mediate(binding, marked, dominant).leftAdmittedForRight());
      for (var pair : List.of(List.of(marked, presence), List.of(dominant, "land:ArealCoverage(+land:Artificial)"),
          List.of(PatternRuleYaml.canonical(rule(marked, USE)), PatternRuleYaml.canonical(rule(presence, USE))))) {
        var result = provider.mediate(binding, pair.getFirst(), pair.getLast());
        assertEquals(MediationResult.Status.UNKNOWN, result.status());
        assertFalse(result.leftAdmittedForRight());
        assertFalse(provider.mediate(binding, pair.getLast(), pair.getFirst()).rightAdmittedForLeft());
        assertEquals(Authority.DistanceStatus.UNKNOWN,
            provider.semanticDistance(binding, pair.getLast(), pair.getFirst()).status());
      }
    }
  }

  @Test void completeAndOpenBindingsGiveDifferentMatrixVerdictsWithoutChangingSourceEntries() throws Exception {
    var a = rule(CONTINUOUS, USE);
    var b = rule(INDUSTRIAL, USE);
    var catalog = new PatternCatalog("coverage_fixture", PatternCatalog.Domain.LULC, "v1",
        URI.create("urn:test:coverage"), List.of(
            new PatternCatalog.Entry("Continuous", "Continuous", CONTINUOUS, "1", null, List.of(), a),
            new PatternCatalog.Entry("Industrial", "Industrial", INDUSTRIAL, "2", null, List.of(), b)));
    try (var provider = new LandAuthority()) {
      provider.registerCatalog(catalog);
      provider.bindWorldview(SEMANTICS);
      var json = new ObjectMapper();
      for (String mode : List.of("OPEN", "COMPLETE")) {
        var request = new Authority.ConfigurationRequest(SEMANTICS.worldview(), "LAND", "land:Cover",
            Map.of("urn", LandAuthority.URN, "domain", "LULC", "catalogs", List.of(catalog.id()),
                "mode", "RULES", LandAuthority.COVERAGE_COMPARISON, mode));
        String id = provider.configure(request);
        var published = new Authority.PreviewData("test", Map.of());
        var describe = json.readTree(provider.preview(id, "crosswalking",
            "{\"operation\":\"describe\"}", null, published));
        assertEquals(mode, describe.path("coverageComparison").asText());
        var query = json.createObjectNode().put("operation", "detail")
            .put("revision", describe.path("revision").asText()).put("basis", "binding")
            .put("sourceCatalog", catalog.id()).put("targetCatalog", catalog.id())
            .put("sourceCode", "1").put("targetCode", "2");
        var detail = json.readTree(provider.preview(id, "crosswalking", query.toString(), null, published));
        String verdict = "COMPLETE".equals(mode) ? "INCOMPATIBLE" : "UNKNOWN";
        assertEquals(verdict, detail.at("/forward/status").asText());
        assertEquals(verdict, detail.at("/reverse/status").asText());
        provider.releaseConfiguration(id);
      }

      var entryRequest = new Authority.ConfigurationRequest(SEMANTICS.worldview(), "LAND", "land:Cover",
          Map.of("urn", LandAuthority.URN, "domain", "LULC", "catalogs", List.of(catalog.id()),
              "mode", "ENTRY_ONLY", LandAuthority.COVERAGE_COMPARISON, "COMPLETE"));
      String entries = provider.configure(entryRequest);
      var snapshot = provider.captureConfiguration(entries);
      var restored = provider.restoreConfiguration(entryRequest, snapshot);
      assertEquals(Authority.DistanceStatus.UNKNOWN, provider.semanticDistance(restored,
          catalog.identityCode(catalog.entries().getFirst()), catalog.identityCode(catalog.entries().getLast())).status());
    }
  }

  @Test void genuineIntervalConflictRemainsDisjoint() {
    var low = new Constraint("patch", "land:Fraction", "1", null, false,
        new BigDecimal("0.3"), true, PATCH);
    var high = new Constraint("patch", "land:Fraction", "1", new BigDecimal("0.8"), false,
        null, false, PATCH);
    var result = RuleComparison.compareComplete(rule(AREAL, low), rule(AREAL, high), SEMANTICS);
    assertEquals(PatternComparison.Status.DISJOINT, result.status());
    assertFalse(result.leftForRight().missingCoverage());
  }

  @Test void missingMeasurementIsNotAClosedCoverageMiss() {
    var need = new Constraint("patch", "land:Fraction", "1", null, false,
        new BigDecimal("0.3"), true, PATCH);
    var result = RuleComparison.compareComplete(rule(AREAL, USE), rule(AREAL, need), SEMANTICS);
    assertEquals(PatternComparison.Status.UNKNOWN, result.status());
    assertFalse(result.leftForRight().missingCoverage());
  }
}
