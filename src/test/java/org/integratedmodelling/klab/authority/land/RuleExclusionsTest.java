package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.PatternComparison.Status.*;
import static org.integratedmodelling.klab.authority.land.PatternRule.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.Test;

class RuleExclusionsTest {
  private static final Support PATCH = new Support("patch", "year", "character");
  private static final Participant ROOT = new Participant("patch", List.of(), "test:Patch");
  private static final Qualification OTHER = positive("test:Other");
  private static final Qualification FORBIDDEN = positive("test:Forbidden");
  private static final Qualification ABSENT =
      new Qualification("patch", PredicateType.ATTRIBUTE, "test:Forbidden", false, PATCH);

  private static final RuleSemantics HOST = new RuleSemantics() {
    public String worldview() { return "test"; }
    public boolean isConcreteBearer(String bearer) { return "test:Patch".equals(bearer); }
    public String validate(String reference, Role role) { return reference; }
    public String validateTyped(String reference, String type) { return reference; }
    public String validateObservable(String expression) { return expression; }
    public boolean validateAttribution(String bearer, List<String> predicates) { return true; }
    public String negatedAttribute(String attribute) {
      return attribute.equals("test:Forbidden") ? "not " + attribute : null;
    }
    public Relation relate(String asserted, String required) {
      if (asserted.equals(required)) return Relation.EQUIVALENT;
      if (required.equals("test:Forbidden")) return switch (asserted) {
        case "test:Child" -> Relation.NARROWER;
        case "test:Parent" -> Relation.BROADER;
        default -> Relation.UNKNOWN;
      };
      return Relation.UNKNOWN;
    }
    public boolean impliesAttributedPredicate(String asserted, String required, String bearer) {
      return asserted.equals("test:Implies") && required.equals("test:Forbidden") && bearer.equals("test:Patch");
    }
  };

  private static Qualification positive(String predicate) {
    return new Qualification("patch", PredicateType.ATTRIBUTE, predicate, true, PATCH);
  }

  private static Group all(Clause... clauses) {
    return new Group(Logic.ALL, 0, List.of(clauses));
  }

  private static PatternRule rule(Clause criteria) {
    return new PatternRule(2, "land:ArealCoverage(test:Material)", List.of(ROOT), List.of(), criteria,
        new Provenance("urn:test", "source", "Fixture"));
  }

  private static PatternComparison compare(Clause source, Clause target) {
    return RuleComparison.compareComplete(rule(source), rule(target), HOST);
  }

  @Test void onlyMandatoryPositiveFindingsProveContradictions() {
    for (var positive : List.of(FORBIDDEN, positive("test:Child"), positive("test:Implies"))) {
      var mandatory = all(OTHER, all(positive, positive("test:Extra")));
      assertEquals(DISJOINT, compare(mandatory, ABSENT).status());
      assertEquals(DISJOINT, compare(ABSENT, mandatory).status());
      for (var alternative : List.of(Logic.ANY, Logic.AT_LEAST)) {
        var choice = new Group(alternative, alternative == Logic.ANY ? 0 : 1,
            List.of(mandatory, positive("test:Extra")));
        assertEquals(UNKNOWN, compare(all(OTHER, choice), ABSENT).status());
      }
    }
    assertEquals(UNKNOWN, compare(all(OTHER, positive("test:Parent")), ABSENT).status());
  }

  @Test void anExplicitFindingOnDifferentSupportCannotBeClosedAway() {
    for (var support : List.of(new Support("elsewhere", "year", "character"),
        new Support("patch", "day", "character"), new Support("patch", "year", "other"))) {
      for (var present : List.of(true, false)) {
        var shifted = new Qualification("patch", PredicateType.ATTRIBUTE, "test:Forbidden", present, support);
        assertEquals(UNKNOWN, compare(all(OTHER, shifted), ABSENT).status());
      }
    }
    var a = rule(OTHER);
    var b = rule(ABSENT);
    for (var bearer : new String[] {null, "test:Abstract"}) {
      var unresolved = List.of(new Participant("patch", List.of(), bearer));
      assertEquals(UNKNOWN, RuleComparison.compareComplete(
          new PatternRule(2, a.composition(), unresolved, List.of(), OTHER, a.provenance()),
          new PatternRule(2, b.composition(), unresolved, List.of(), ABSENT, b.provenance()), HOST).status());
    }
  }

  @Test void candidateNeedsSupportInEveryBranchAndAdvisoriesSupplyNone() {
    var shifted = new Qualification("patch", PredicateType.ATTRIBUTE, "test:Elsewhere", true,
        new Support("elsewhere", "year", "character"));
    var choice = new Group(Logic.ANY, 0, List.of(OTHER, shifted));
    assertEquals(UNKNOWN, compare(choice, ABSENT).status());
    assertEquals(LEFT_REFINES_RIGHT, compare(
        new Group(Logic.ANY, 0, List.of(OTHER, positive("test:Extra"))), ABSENT).status());
    // The denial satisfies the explicit alternative in reverse, too.
    assertEquals(EQUIVALENT, compare(
        new Group(Logic.ANY, 0, List.of(OTHER, ABSENT)), ABSENT).status());
    assertEquals(UNKNOWN, compare(new Qualification("patch", PredicateType.ATTRIBUTE, "test:Other", true,
        new Support("patch", "year", "other")), ABSENT).status());
    assertEquals(RIGHT_REFINES_LEFT, compare(new Typical(OTHER, "advisory"), ABSENT).status());
    assertEquals(LEFT_REFINES_RIGHT, compare(all(OTHER, new Typical(FORBIDDEN, "advisory")), ABSENT).status());
  }

  @Test void explicitDenialStillContributesToReverseRefinementCost() {
    var specific = rule(all(OTHER, ABSENT, positive("test:Extra")));
    var broad = rule(OTHER);
    assertEquals(2, RuleComparison.compareComplete(specific, broad, HOST).leftForRight().refinementDistance());
    assertEquals(2, RuleComparison.compareComplete(broad, specific, HOST).rightForLeft().refinementDistance());
    assertEquals(LEFT_REFINES_RIGHT, RuleComparison.compare(specific, rule(ABSENT), HOST).status());
    assertEquals(UNKNOWN, RuleComparison.compare(broad, rule(ABSENT), HOST).status());
    assertEquals(LEFT_REFINES_RIGHT, compare(OTHER, ABSENT).status());
    assertEquals(RuleEvaluation.Truth.UNKNOWN, RuleEvaluation.evaluate(rule(ABSENT),
        new RuleEvaluation.Evidence() {
          public RuleEvaluation.Truth composition(PatternRule rule) { return RuleEvaluation.Truth.TRUE; }
        }).truth());
  }

  @Test void targetAlternativesKeepOnlyTheSuccessfulProof() {
    var omitted = new Qualification("patch", PredicateType.ATTRIBUTE, "test:OtherExclusion", false, PATCH);
    var missing = positive("test:Required");
    var target = new Group(Logic.ANY, 0, List.of(all(omitted, missing), all(OTHER, ABSENT)));
    var proof = compare(OTHER, target);
    assertEquals(LEFT_REFINES_RIGHT, proof.status());
    assertTrue(proof.explanations().stream().anyMatch(x -> x.contains("test:Forbidden")));
    assertFalse(proof.explanations().stream().anyMatch(x -> x.contains("test:OtherExclusion")));
    assertEquals(UNKNOWN, compare(OTHER, all(ABSENT, missing)).status());
    var positives = all(OTHER, FORBIDDEN, positive("test:Extra"));
    var choices = new Group(Logic.ANY, 0, List.of(all(OTHER, FORBIDDEN), missing));
    assertEquals(RuleComparison.compare(rule(positives), rule(choices), HOST).status(),
        compare(positives, choices).status());
  }

  @Test void anotherParticipantProvidesNeitherAnAnchorNorAPatchContradiction() {
    var parts = List.of(ROOT, new Participant("slot", List.of(0), ROOT.bearer()));
    var otherParticipant = new Qualification("slot", PredicateType.ATTRIBUTE, FORBIDDEN.predicate(), true, PATCH);
    var target = new PatternRule(2, rule(ABSENT).composition(), parts, List.of(), ABSENT, rule(ABSENT).provenance());
    var unanchored = new PatternRule(2, target.composition(), parts, List.of(), otherParticipant, target.provenance());
    var anchored = new PatternRule(2, target.composition(), parts, List.of(), all(OTHER, otherParticipant), target.provenance());
    assertEquals(UNKNOWN, RuleComparison.compareComplete(unanchored, target, HOST).status());
    assertEquals(LEFT_REFINES_RIGHT, RuleComparison.compareComplete(anchored, target, HOST).status());
  }

  @Test void rejectsAnExplicitDenialOfAnImpliedArealFindingOnTheSameBearer() {
    var declared = rule(ABSENT);
    var invalid = new PatternRule(2, "land:ArealCoverage(test:Implies)", List.of(ROOT),
        List.of(), ABSENT, declared.provenance());
    var error = assertThrows(IllegalArgumentException.class, () -> RuleValidation.validate(invalid, HOST));
    assertTrue(error.getMessage().contains("test:Forbidden"));
    var separate = new Participant("component", List.of(0), ROOT.bearer());
    var valid = new PatternRule(2, invalid.composition(), List.of(ROOT, separate), List.of(),
        ABSENT, declared.provenance());
    assertTrue(RuleValidation.validate(valid, HOST).ready());
  }

  @Test void boundAndArealIdentityImplicationsPreventOmission() {
    var source = rule(OTHER);
    for (var participant : List.of(ROOT, new Participant("patch", List.of(0), ROOT.bearer()))) {
      var composition = "land:ArealCoverage(test:Implies)";
      var a = new PatternRule(2, composition, List.of(participant), List.of(), OTHER, source.provenance());
      var b = new PatternRule(2, composition, List.of(participant), List.of(), ABSENT, source.provenance());
      assertEquals(UNKNOWN, RuleComparison.compareComplete(a, b, HOST).status());
    }
  }

  @Test void closureRequiresReadyDeniableLandRules() {
    try (var authority = new LandAuthority()) {
      authority.bindWorldview(HOST);
      var candidate = PatternRuleYaml.canonical(rule(OTHER));
      var excluded = PatternRuleYaml.canonical(rule(ABSENT));
      var unresolved = PatternRuleYaml.canonical(rule(
          new Qualification("patch", PredicateType.ATTRIBUTE, "test:NonDeniable", false, PATCH)));
      for (String domain : List.of("LULC", "ECOSYSTEM")) {
        var binding = authority.configure(new Authority.ConfigurationRequest("test",
            domain.equals("LULC") ? "LAND" : "ECOSYSTEM", "test:Root",
            Map.of("urn", LandAuthority.URN, "domain", domain, "coverageComparison", "COMPLETE",
                "mediation", Map.of("version", MediationPolicy.VERSION))));
        assertEquals(domain.equals("LULC") ? Authority.DistanceStatus.COMPATIBLE : Authority.DistanceStatus.UNKNOWN,
            authority.semanticDistance(binding, excluded, candidate).status());
        assertEquals(Authority.DistanceStatus.UNKNOWN, authority.semanticDistance(binding, unresolved, candidate).status());
        assertEquals(Authority.Subsumption.UNKNOWN, authority.subsumption(binding, unresolved, candidate));
      }
    }
  }
}
