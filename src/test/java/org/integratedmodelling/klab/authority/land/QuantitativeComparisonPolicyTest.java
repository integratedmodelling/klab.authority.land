package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.PatternRule.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.Test;

class QuantitativeComparisonPolicyTest {
  private static final String QUANTITY = "land:SnowIceFraction";
  private static final Support ANNUAL = new Support("reference-patch", "reference-year", "area-fraction");
  private static final Support WINDOW = new Support("reference-patch", "reference-year", "window");
  private static final String COMPOSITION = "land:ArealCoverage(land:SnowOrIce)";
  private static final Qualification PERENNIAL =
      new Qualification("patch", PredicateType.ATTRIBUTE, "land:Perennial", true, ANNUAL);

  private static Map<String, Object> support(Support s) {
    return Map.of("space", s.space(), "time", s.time(), "aggregation", s.aggregation());
  }

  private static Map<String, Object> interval() {
    return Map.of("observable", QUANTITY, "unit", "1", "support", support(ANNUAL));
  }

  private static QuantitativeComparisonPolicy policy(Map<String, Object> selector) {
    return QuantitativeComparisonPolicy.configured(Map.of(QuantitativeComparisonPolicy.PARAMETER,
        Map.of("version", QuantitativeComparisonPolicy.VERSION, "advisory", List.of(selector))));
  }

  private static Constraint minimum(String min, Support support, String participant) {
    return new Constraint(participant, QUANTITY, "1", new BigDecimal(min), true, null, false, support);
  }

  private static PatternRule rule(Clause clause) {
    return new PatternRule(2, COMPOSITION, List.of(new Participant("patch", List.of(), "land:CoverPatch")),
        List.of(), clause, new Provenance("urn:test", "snow", "A test statement"));
  }

  @Test void onlyExactSupportAndRootParticipantMatch() {
    var p = policy(interval());
    var min = minimum("0.6", ANNUAL, "patch");
    var other = minimum("0.6", WINDOW, "patch");
    var rule = rule(new Group(Logic.ALL, 0, List.of(min, other, PERENNIAL)));
    var effective = p.project(rule);
    assertEquals(1, effective.advisoryReasons().size());
    assertEquals(new Group(Logic.ALL, 0, List.of(other, PERENNIAL)), effective.rule().criteria());
    assertEquals(3, ((Group) rule.criteria()).children().size());

    var componentRule = new PatternRule(2, COMPOSITION, List.of(new Participant("patch", List.of(), "land:CoverPatch"),
        new Participant("component", List.of(0), "land:CoverPatch")), List.of(),
        minimum("0.6", ANNUAL, "component"), rule.provenance());
    assertSame(componentRule, p.project(componentRule).rule());
  }

  @Test void aPairCannotEraseEvidenceOfDifferentSpatialOrTemporalSupport() {
    var p = policy(interval());
    var one = rule(minimum("0.6", ANNUAL, "patch"));
    var shifted = new Support(ANNUAL.space(), "different-year", ANNUAL.aggregation());
    var motion = rule(minimum("0.5", shifted, "patch"));
    assertSame(one, p.project(one, motion).left().rule());
    assertSame(motion, p.project(one, motion).right().rule());
    var comparable = rule(PERENNIAL);
    assertInstanceOf(Typical.class, p.project(one, comparable).left().rule().criteria());
    assertSame(comparable, p.project(one, comparable).right().rule());
  }

  @Test void keepsAlternativesAndCountsIntact() {
    var p = policy(interval());
    var min = minimum("0.6", ANNUAL, "patch");
    for (var operator : List.of(Logic.ANY, Logic.AT_LEAST)) {
      var rule = rule(new Group(operator, operator == Logic.AT_LEAST ? 2 : 0, List.of(min, PERENNIAL)));
      assertSame(rule, p.project(rule).rule());
    }
  }

  @Test void durationRequiresAnExplicitOuterWindowSelector() {
    var duration = new DurationWhere(minimum("0.6", ANNUAL, "patch"), "month",
        new BigDecimal("12"), new BigDecimal("10"), true, WINDOW);
    var nativeRule = rule(duration);
    assertSame(nativeRule, policy(interval()).project(nativeRule).rule());
    var selector = new java.util.HashMap<>(interval());
    selector.put("duration", Map.of("unit", "month", "windowLength", "12.0", "support", support(WINDOW)));
    var effective = policy(selector).project(nativeRule);
    assertInstanceOf(Typical.class, effective.rule().criteria());
    assertEquals(1, effective.advisoryReasons().size());
    selector.put("duration", Map.of("unit", "month", "windowLength", "11", "support", support(WINDOW)));
    assertSame(nativeRule, policy(selector).project(nativeRule).rule());
  }

  @Test void rejectsUnscopedUnknownAndDuplicateSelectors() {
    assertThrows(IllegalArgumentException.class, () -> policy(Map.of("observable", QUANTITY, "unit", "1")));
    var bad = new java.util.HashMap<>(interval());
    bad.put("weight", 0.1);
    assertThrows(IllegalArgumentException.class, () -> policy(bad));
    assertThrows(IllegalArgumentException.class,
        () -> QuantitativeComparisonPolicy.configured(Map.of(QuantitativeComparisonPolicy.PARAMETER,
            Map.of("version", QuantitativeComparisonPolicy.VERSION, "advisory", List.of(interval(), interval())))));
  }

  @Test void snapshotKeepsTheWorldviewPolicyWithoutChangingEntryDistances() throws Exception {
    var parameters = Map.<String, Object>of("urn", LandAuthority.URN, "domain", "LULC",
        "catalogs", List.of("corine_2018_rules_v1"), "mode", "ENTRY_ONLY",
        QuantitativeComparisonPolicy.PARAMETER, Map.of("version", QuantitativeComparisonPolicy.VERSION,
            "advisory", List.of(interval())));
    var request = new Authority.ConfigurationRequest("entry.testing", "LAND", "land:LandCover", parameters);
    try (var source = new LandAuthority(); var receiver = new LandAuthority()) {
      var original = source.configure(request);
      var snapshot = source.captureConfiguration(original);
      var restored = receiver.restoreConfiguration(request, snapshot);
      var description = new com.fasterxml.jackson.databind.ObjectMapper().readTree(receiver.preview(restored,
          "crosswalking", "{\"operation\":\"describe\"}", null, null));
      assertEquals(QUANTITY, description.at("/quantitativeComparison/advisory/0/observable").asText());
      var catalog = receiver.getCatalogs().get("corine_2018_rules_v1");
      var codes = catalog.entries().stream().limit(2).map(catalog::identityCode).toList();
      assertEquals(Authority.DistanceStatus.UNKNOWN, receiver.semanticDistance(restored, codes.getFirst(), codes.getLast()).status());
    }
  }
}
