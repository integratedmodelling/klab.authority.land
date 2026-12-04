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
  private static final Qualification USE =
      new Qualification("patch", PredicateType.ATTRIBUTE, "land:Use", true, PATCH);
  private static final Qualification HOME =
      new Qualification("patch", PredicateType.ATTRIBUTE, "land:Home", true, PATCH);
  private static final RuleSemantics SEMANTICS = new RuleSemantics() {
    public String worldview() { return "test"; }
    public String validate(String reference, Role role) { return reference; }
    public String validateTyped(String reference, String type) { return reference; }
    public String validateObservable(String expression) { return expression; }
    public boolean validateAttribution(String bearer, List<String> predicates) { return true; }
    public boolean sameUnaryArgumentContract(String a, String b) { return true; }
    public int refinementDistance(String a, String b) { return 2; }
    public Relation relate(String a, String b) {
      if (a.equals(b)) return Relation.EQUIVALENT;
      if (a.equals("land:Continuous") && b.equals("land:Areal")) return Relation.NARROWER;
      if (a.equals("land:Areal") && b.equals("land:Continuous")) return Relation.BROADER;
      return Relation.UNKNOWN;
    }
  };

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
