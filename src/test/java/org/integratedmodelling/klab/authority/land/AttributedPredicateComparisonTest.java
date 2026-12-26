package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.PatternRule.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class AttributedPredicateComparisonTest {
  private static final String COMPOSITION = "land:Areal(land:Artificial)";
  private static final String PATCH = "land:Patch";
  private static final Support SUPPORT = new Support("patch", "year", "character");
  private static final List<Participant> PARTICIPANTS = List.of(
      new Participant("patch", List.of(), PATCH),
      new Participant("cover", List.of(0), PATCH));
  private static final Qualification A = positive("land:Asserted");
  private static final Qualification B =
      new Qualification("patch", PredicateType.IDENTITY, "land:Required", true, SUPPORT);
  private static final Qualification C = positive("land:Other");

  private static Qualification positive(String predicate) {
    return new Qualification("patch", PredicateType.ATTRIBUTE, predicate, true, SUPPORT);
  }

  private static PatternRule rule(Clause criteria) {
    return rule(PARTICIPANTS, criteria);
  }

  private static PatternRule rule(List<Participant> participants, Clause criteria) {
    return new PatternRule(2, COMPOSITION, participants, List.of(), criteria,
        new Provenance("urn:test", "source", "Fixture"));
  }

  private static Group all(Clause... clauses) {
    return new Group(Logic.ALL, 0, List.of(clauses));
  }

  private static class Host implements PatternSemantics {
    final AtomicInteger probes = new AtomicInteger();

    @Override public String worldview() { return "test"; }

    @Override public String validate(String reference, Role role) { return reference; }

    @Override public boolean impliesAttributedPredicate(String asserted, String required, String bearer) {
      probes.incrementAndGet();
      return asserted.equals(A.predicate()) && required.equals(B.predicate()) && bearer.equals(PATCH);
    }

    @Override public int refinementDistance(String narrower, String broader) {
      fail("The attributed proof is not global predicate subsumption");
      return 0;
    }
  }

  private static class ExampleHost extends Host implements RuleSemantics {
    final List<List<String>> attributions = new ArrayList<>();
    public String validateTyped(String reference, String type) { return reference; }
    public String validateObservable(String expression) { return expression; }
    public boolean validateAttribution(String bearer, List<String> predicates) {
      assertEquals(PATCH, bearer);
      attributions.add(List.copyOf(predicates));
      return true;
    }
  }

  @Test void standaloneExampleChecksApplicabilityWithoutAssertingItsPredicate() {
    var host = new ExampleHost();
    var root = List.of(PARTICIPANTS.getFirst());
    var example = rule(root, new Typical(A, "Illustrative attribute"));
    var validation = RuleValidation.validate(example, host);
    assertTrue(validation.ready(), validation.obligations().toString());
    assertEquals(A.predicate(), validation.dependencies().get(A.predicate()));
    assertEquals(List.of(List.of(A.predicate())), host.attributions);
    assertSame(example, validation.rule());
    for (var required : List.of(A, B))
      assertFalse(RuleComparison.unprovenRequirements(
          validation.rule(), rule(root, required), host).isEmpty());
    var evaluated = RuleEvaluation.evaluate(validation.rule(), new RuleEvaluation.Evidence() {
      public RuleEvaluation.Truth composition(PatternRule rule) { return RuleEvaluation.Truth.TRUE; }
    });
    assertEquals(RuleEvaluation.Truth.TRUE, evaluated.truth());
    assertTrue(evaluated.explanation().stream().anyMatch(RuleEvaluation.Step::advisory));
    assertFalse(RuleValidation.validate(example, new Host()).ready());
    assertFalse(RuleValidation.validate(example, new ExampleHost() {
      public boolean validateAttribution(String bearer, List<String> predicates) {
        return !predicates.contains(A.predicate());
      }
    }).ready());
  }

  @Test void negativeNestedAndComponentExamplesStillNeedConditionalValidation() {
    var negative = new Qualification("patch", A.type(), A.predicate(), false, SUPPORT);
    var component = new Qualification("cover", A.type(), A.predicate(), true, SUPPORT);
    for (var clause : List.of(new Typical(negative, "Negative"), new Typical(B, "Identity"),
        new Typical(component, "Component"), all(C, new Typical(A, "Nested"))))
      assertTrue(RuleValidation.validate(rule(clause), new ExampleHost()).obligations().stream()
          .anyMatch(message -> message.contains("conditional/negative")));
  }

  @Test void contextualImplicationIsDirectionalAndAffectsRuleExplanation() {
    var host = new Host();
    var left = rule(A);
    var right = rule(B);
    var comparison = RuleComparison.compareComplete(left, right, host);
    assertEquals(PatternComparison.Status.LEFT_REFINES_RIGHT, comparison.status());
    assertEquals(1, comparison.leftForRight().refinementDistance());
    assertTrue(RuleComparison.unprovenRequirements(left, right, host).isEmpty());
    assertFalse(RuleComparison.unprovenRequirements(right, left, host).isEmpty());
    int before = host.probes.get();
    assertEquals(PatternComparison.Status.UNKNOWN, PatternComparison.compare(
        PatternParser.parse("land:Areal(land:Asserted)"),
        PatternParser.parse("land:Areal(land:Required)"), host).status());
    assertEquals(before, host.probes.get());
  }

  @Test void contextualImplicationDoesNotCrossParticipantsSupportsNegationOrRoles() {
    var host = new Host();
    var variants = List.of(
        new Qualification("cover", B.type(), B.predicate(), true, SUPPORT),
        new Qualification("patch", B.type(), B.predicate(), true, new Support("other", "year", "character")),
        new Qualification("patch", B.type(), B.predicate(), true, new Support("patch", "other", "character")),
        new Qualification("patch", B.type(), B.predicate(), true, new Support("patch", "year", "other")),
        new Qualification("patch", B.type(), B.predicate(), false, SUPPORT),
        new Qualification("patch", PredicateType.ROLE, B.predicate(), true, SUPPORT));
    for (var variant : variants)
      assertEquals(PatternComparison.Status.UNKNOWN, RuleComparison.compare(rule(A), rule(variant), host).status());
    assertEquals(PatternComparison.Status.UNKNOWN, RuleComparison.compare(
        rule(new Qualification("patch", PredicateType.ROLE, A.predicate(), true, SUPPORT)), rule(variants.getLast()), host).status());
    assertEquals(PatternComparison.Status.UNKNOWN, RuleComparison.compare(
        rule(new Qualification("patch", A.type(), A.predicate(), false, SUPPORT)), rule(variants.get(4)), host).status());
    assertEquals(PatternComparison.Status.RIGHT_REFINES_LEFT, RuleComparison.compare(
        rule(new Typical(A, "advisory")), rule(B), host).status());
    var missing = new ArrayList<>(PARTICIPANTS);
    missing.set(0, new Participant("patch", List.of(), null));
    assertEquals(PatternComparison.Status.UNKNOWN,
        RuleComparison.compare(rule(missing, A), rule(missing, B), host).status());
    assertEquals(PatternComparison.Status.UNKNOWN,
        RuleComparison.compare(rule(A), rule(missing, B), host).status());
    assertEquals(0, host.probes.get());
  }

  @Test void onlyMandatorySourceFindingsUseContextualImplication() {
    var host = new Host() {
      @Override public boolean impliesAttributedPredicate(String asserted, String required, String bearer) {
        return super.impliesAttributedPredicate(asserted, required, bearer)
            || asserted.equals(C.predicate()) && required.equals(B.predicate()) && bearer.equals(PATCH);
      }
    };
    assertEquals(PatternComparison.Status.LEFT_REFINES_RIGHT,
        RuleComparison.compare(rule(all(A, C)), rule(B), host).status());
    assertEquals(PatternComparison.Status.UNKNOWN,
        RuleComparison.compare(rule(new Group(Logic.ANY, 0, List.of(A, C))), rule(B), host).status());
    var ordinaryHost = new Host() {
      @Override public Relation relate(String asserted, String required) {
        if (asserted.equals(required)) return Relation.EQUIVALENT;
        if ((asserted.equals(A.predicate()) || asserted.equals(C.predicate()))
            && required.equals("land:GlobalParent")) return Relation.NARROWER;
        return Relation.UNKNOWN;
      }
    };
    assertEquals(PatternComparison.Status.LEFT_REFINES_RIGHT,
        RuleComparison.compare(rule(new Group(Logic.ANY, 0, List.of(A, C))),
            rule(positive("land:GlobalParent")), ordinaryHost).status());
  }

  @Test void mandatoryDenialOfAnImpliedFindingCannotMatch() {
    var host = new Host();
    var denial = new Qualification("patch", B.type(), B.predicate(), false, SUPPORT);
    var contradiction = rule(all(A, denial));
    for (var target : List.of(rule(B), contradiction)) {
      var result = RuleComparison.compareComplete(contradiction, target, host);
      assertEquals(PatternComparison.Status.UNKNOWN, result.status());
      assertFalse(result.leftForRight().missingCoverage());
      assertTrue(result.explanations().getFirst().contains("explicitly denies"));
    }
    var offSupport = new Qualification("patch", B.type(), B.predicate(), false,
        new Support("patch", "other-year", "character"));
    assertEquals(PatternComparison.Status.LEFT_REFINES_RIGHT,
        RuleComparison.compare(rule(all(A, offSupport)), rule(B), host).status());
  }

  @Test void admissionRejectsContradictoryRequiredAttributionWithoutChangingEvaluation() {
    var host = new Host();
    var typedHost = new RuleSemantics() {
      public String worldview() { return host.worldview(); }
      public String validate(String reference, Role role) { return reference; }
      public String validateTyped(String reference, String type) { return reference; }
      public String validateObservable(String expression) { return expression; }
      public boolean validateAttribution(String bearer, List<String> predicates) { return true; }
      public boolean impliesAttributedPredicate(String asserted, String required, String bearer) {
        return host.impliesAttributedPredicate(asserted, required, bearer);
      }
    };
    var contradictory = rule(all(A, new Qualification("patch", B.type(), B.predicate(), false, SUPPORT)));
    var error = assertThrows(IllegalArgumentException.class, () -> RuleValidation.validate(contradictory, typedHost));
    assertTrue(error.getMessage().contains("explicitly denies"));
    assertEquals(RuleEvaluation.Truth.UNKNOWN,
        RuleEvaluation.evaluate(contradictory, new RuleEvaluation.Evidence() {}).truth());
  }

  @Test void reassertingAnAlreadyImpliedFindingDoesNotAddRefinementCost() {
    var host = new Host();
    var target = rule(C);
    var narrow = rule(all(A, C));
    var restated = rule(all(A, B, C));
    assertEquals(PatternComparison.Status.EQUIVALENT, RuleComparison.compare(narrow, restated, host).status());
    var first = RuleComparison.compareComplete(narrow, target, host);
    var second = RuleComparison.compareComplete(restated, target, host);
    assertEquals(PatternComparison.Status.LEFT_REFINES_RIGHT, second.status());
    assertEquals(1, first.leftForRight().refinementDistance());
    assertEquals(first.leftForRight().refinementDistance(), second.leftForRight().refinementDistance());
  }
}
