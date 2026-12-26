package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.PatternComparison.Status.*;
import static org.integratedmodelling.klab.authority.land.PatternRule.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AreaFractionSubsetTest {
  private static final String ROCK = "land:RockFraction";
  private static final String BARE = "land:BarrenFraction";
  private static final String COVER = "land:ArealCoverage(land:ExposedMineral)";
  private static final Participant PATCH = new Participant("patch", List.of(), "land:CoverPatch");
  private static final Support AREA = new Support("reference-patch", "reference-year", "area-fraction");
  private static final Constraint ROCK_90 = minimum(ROCK, "0.9");
  private static final Constraint BARE_60 = minimum(BARE, "0.6");

  private static class Host implements RuleSemantics {
    public String worldview() { return "test"; }
    public String validate(String reference, Role role) { return reference; }
    public String validateTyped(String reference, String type) { return reference; }
    public String validateObservable(String expression) { return expression; }
    public boolean isConcreteBearer(String bearer) { return true; }
  }

  private static final Host DECLARED = new Host() {
    public boolean isAreaFractionSubset(String subset, String superset) {
      return ROCK.equals(subset) && BARE.equals(superset);
    }
  };

  private static Constraint minimum(String reference, String value) {
    return new Constraint("patch", reference, "1", new BigDecimal(value), true, null, false, AREA);
  }

  private static PatternRule rule(Clause criteria, Participant... participants) {
    return new PatternRule(2, COVER, participants.length == 0 ? List.of(PATCH) : List.of(participants),
        List.of(), criteria, new Provenance("urn:test", "1", "Area inclusion"));
  }

  @Test void onlyTheDeclaredLowerBoundIsDischargedAndExplained() {
    var lowVegetation = new Constraint("patch", "land:VegetationFraction", "1",
        null, false, new BigDecimal("0.1"), false, AREA);
    var source = rule(new Group(Logic.ALL, 0, List.of(ROCK_90, lowVegetation)));
    var target = rule(new Group(Logic.ALL, 0, List.of(BARE_60, lowVegetation)));
    assertEquals(UNKNOWN, RuleComparison.compare(source, target, new Host()).status());
    assertEquals(LEFT_REFINES_RIGHT, RuleComparison.compare(source, target, DECLARED).status());
    assertEquals(RIGHT_REFINES_LEFT, RuleComparison.compare(target, source, DECLARED).status());
    var proof = RuleComparison.compareComplete(source, target, DECLARED);
    assertEquals(LEFT_REFINES_RIGHT, proof.status());
    assertEquals(1, proof.leftForRight().refinementDistance());
    assertTrue(proof.explanations().stream().anyMatch(s -> s.contains(ROCK) && s.contains(BARE)));
    assertTrue(RuleComparison.unprovenRequirements(source, target, DECLARED, true).isEmpty());
    var missing = RuleComparison.unprovenRequirements(rule(ROCK_90), target, DECLARED);
    assertEquals(1, missing.size());
    assertTrue(missing.getFirst().contains("land:VegetationFraction"));
    var partial = RuleComparison.compare(rule(ROCK_90), target, DECLARED);
    assertEquals(UNKNOWN, partial.status());
    assertFalse(partial.explanations().stream().anyMatch(s -> s.contains(ROCK)));
  }

  @Test void aContainedMinimumCanContradictOnlyAnAlignedSupersetCap() {
    var below = new Constraint("patch", BARE, "1", null, false, new BigDecimal("0.9"), false, AREA);
    var touching = new Constraint("patch", BARE, "1", null, false, new BigDecimal("0.9"), true, AREA);
    var other = new Constraint("patch", BARE, "1", null, false, new BigDecimal("0.9"), false,
        new Support(AREA.space(), "other-period", AREA.aggregation()));
    var reverse = new Constraint("patch", ROCK, "1", null, false, new BigDecimal("0.5"), false, AREA);
    assertEquals(DISJOINT, RuleComparison.compare(rule(ROCK_90), rule(below), DECLARED).status());
    assertEquals(DISJOINT, RuleComparison.compare(rule(below), rule(ROCK_90), DECLARED).status());
    assertEquals(UNKNOWN, RuleComparison.compare(rule(ROCK_90), rule(below), new Host()).status());
    assertEquals(UNKNOWN, RuleComparison.compare(rule(ROCK_90), rule(touching), DECLARED).status());
    assertEquals(UNKNOWN, RuleComparison.compare(rule(ROCK_90), rule(other), DECLARED).status());
    assertEquals(UNKNOWN, RuleComparison.compare(rule(BARE_60), rule(reverse), DECLARED).status());
  }

  @Test void noReverseUpperBoundEqualityOrCalibrationTransfer() {
    assertEquals(LEFT_REFINES_RIGHT, RuleComparison.compare(rule(ROCK_90), rule(minimum(BARE, "0.9")), DECLARED).status());
    assertEquals(UNKNOWN, RuleComparison.compare(rule(minimum(BARE, "0.9")), rule(minimum(ROCK, "0.6")), DECLARED).status());
    for (var target : List.of(
        new Constraint("patch", BARE, "1", ROCK_90.minimum(), false, null, false, AREA),
        new Constraint("patch", BARE, "1", null, false, BigDecimal.ONE, true, AREA),
        new Constraint("patch", BARE, "1", ROCK_90.minimum(), true, ROCK_90.minimum(), true, AREA),
        new Constraint("patch", BARE, "1", BARE_60.minimum(), true, BigDecimal.ONE, true, AREA),
        minimum(BARE, "0.91"), minimum("land:VegetationFraction", "0.5"))) {
      assertEquals(UNKNOWN, RuleComparison.compareCanonical(rule(ROCK_90), rule(target), DECLARED,
          (a, b) -> true, true).status(), target.toString());
    }
    var cap = new Constraint("patch", BARE, "1", null, false, new BigDecimal("0.7"), true, AREA);
    var conflicting = rule(new Group(Logic.ALL, 0, List.of(ROCK_90, cap)));
    assertEquals(UNKNOWN, RuleComparison.compare(conflicting, rule(BARE_60), DECLARED).status());
  }

  @Test void requiresAMandatoryMeasurementOnTheSameConcreteRootPatch() {
    var abstractPatch = new Host() {
      public boolean isAreaFractionSubset(String a, String b) { return true; }
      public boolean isConcreteBearer(String bearer) { return false; }
    };
    assertEquals(UNKNOWN, RuleComparison.compare(rule(ROCK_90), rule(BARE_60), abstractPatch).status());
    for (var participant : List.of(new Participant("patch", List.of(), null),
        new Participant("patch", List.of(), "land:Field"),
        new Participant("patch", List.of(0), PATCH.bearer()))) {
      assertEquals(UNKNOWN, RuleComparison.compare(rule(ROCK_90, participant),
          rule(BARE_60, participant), DECLARED).status());
    }
    var choice = List.<Clause>of(ROCK_90, minimum("land:VegetationFraction", "0.1"));
    for (var alternative : List.of(new Group(Logic.ANY, 0, choice), new Group(Logic.AT_LEAST, 1, choice))) {
      assertEquals(UNKNOWN, RuleComparison.compare(rule(alternative), rule(BARE_60), DECLARED).status());
    }
    var advisory = rule(new Typical(ROCK_90, "Example only"));
    assertEquals(RIGHT_REFINES_LEFT, RuleComparison.compare(advisory, rule(BARE_60), DECLARED).status());
  }

  @Test void identicalSupportAndNamedUnitFractionsAreRequired() {
    var overbroad = new Host() {
      public boolean isAreaFractionSubset(String a, String b) { return true; }
    };
    for (var support : List.of(new Support("other", AREA.time(), AREA.aggregation()),
        new Support(AREA.space(), "other", AREA.aggregation()),
        new Support(AREA.space(), AREA.time(), "annual-maximum-area-fraction"))) {
      var source = new Constraint("patch", ROCK, "1", ROCK_90.minimum(), true, null, false, support);
      assertEquals(UNKNOWN, RuleComparison.compare(rule(source), rule(BARE_60), DECLARED).status());
    }
    for (var source : List.of(minimum(ROCK + " of land:CoverPatch", "0.9"), minimum(ROCK, "1.1"),
        new Constraint("patch", ROCK, "m", ROCK_90.minimum(), true, null, false, AREA),
        new Constraint("patch", ROCK, "1", ROCK_90.minimum(), true, null, false,
            new Support(AREA.space(), AREA.time(), "annual-maximum-area-fraction")))) {
      var target = new Constraint("patch", BARE, source.unit(), BARE_60.minimum(), true, null, false, source.support());
      assertEquals(UNKNOWN, RuleComparison.compare(rule(source), rule(target), overbroad).status());
    }
  }

  @Test void inclusionDoesNotAlignComponentsMarksOrDurationConditions() {
    var child = new Participant("component", List.of(0), PATCH.bearer());
    var component = new Constraint(child.id(), ROCK, "1", ROCK_90.minimum(), true, null, false, AREA);
    assertEquals(UNKNOWN, RuleComparison.compare(rule(component, PATCH, child),
        rule(BARE_60, PATCH, child), DECLARED).status());
    var marked = new PatternRule(2, "land:ArealCoverage(+land:ExposedMineral)", List.of(PATCH),
        List.of(), ROCK_90, rule(ROCK_90).provenance());
    assertEquals(UNKNOWN, RuleComparison.compare(marked, rule(BARE_60), DECLARED).status());
    var window = new Support(AREA.space(), AREA.time(), "total-elapsed-time");
    var source = new DurationWhere(ROCK_90, "month", BigDecimal.TEN, BigDecimal.ONE, true, window);
    var target = new DurationWhere(BARE_60, "month", BigDecimal.TEN, BigDecimal.ONE, true, window);
    assertEquals(UNKNOWN, RuleComparison.compare(rule(source), rule(target), DECLARED).status());
  }

  @Test void aSeparateExclusionStillNeedsClosureOrAnExplicitDenial() {
    var exclusion = new Qualification("patch", PredicateType.ATTRIBUTE, "land:MineralExtraction",
        false, new Support(AREA.space(), AREA.time(), "patch-character"));
    var target = rule(new Group(Logic.ALL, 0, List.of(BARE_60, exclusion)));
    assertEquals(UNKNOWN, RuleComparison.compareComplete(rule(ROCK_90), target, DECLARED, false).status());
    var proof = RuleComparison.compareComplete(rule(ROCK_90), target, DECLARED, true);
    assertEquals(LEFT_REFINES_RIGHT, proof.status());
    assertTrue(proof.explanations().stream().anyMatch(s -> s.contains(RuleComparison.CLOSURE_REASON)));
    assertTrue(proof.explanations().stream().anyMatch(s -> s.contains(ROCK) && s.contains(BARE)));
  }

  @Test void doesNotSupplyAnObservation() {
    var evidence = new RuleEvaluation.Evidence() {
      public RuleEvaluation.Truth composition(PatternRule rule) { return RuleEvaluation.Truth.TRUE; }
      public Optional<RuleEvaluation.NumericObservation> measurement(PatternRule rule, Constraint c) {
        return ROCK.equals(c.observable())
            ? Optional.of(new RuleEvaluation.NumericObservation(ROCK_90.minimum(), "1", AREA))
            : Optional.empty();
      }
    };
    assertEquals(RuleEvaluation.Truth.TRUE, RuleEvaluation.evaluate(rule(ROCK_90), evidence).truth());
    assertEquals(RuleEvaluation.Truth.UNKNOWN, RuleEvaluation.evaluate(rule(BARE_60), evidence).truth());
  }
}
