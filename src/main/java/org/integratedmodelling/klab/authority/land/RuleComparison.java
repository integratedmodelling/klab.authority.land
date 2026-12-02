package org.integratedmodelling.klab.authority.land;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.BiPredicate;
import static org.integratedmodelling.klab.authority.land.PatternRule.*;

/**
 * Conservative implications and exclusions for typed patch criteria.
 */
public final class RuleComparison {
  private RuleComparison() {}

  public static PatternComparison compare(
      PatternRule left, PatternRule right, PatternSemantics semantics) {
    var a = PatternRuleYaml.decode(PatternRuleYaml.canonical(left));
    var b = PatternRuleYaml.decode(PatternRuleYaml.canonical(right));
    return compareCanonical(a, b, semantics, (x, y) -> false);
  }

  /** Bounds of aligned mandatory pairs are checked separately by the fuzzy engine. */
  static PatternComparison compareCanonical(PatternRule a, PatternRule b, PatternSemantics semantics,
      BiPredicate<Constraint, Constraint> aligned) {
    if (!a.participants().equals(b.participants()) || !a.profiles().equals(b.profiles()))
      return unknown();
    var composition =
        PatternComparison.compare(
                PatternParser.parse(a.composition()),
                PatternParser.parse(b.composition()),
                semantics)
            .status();
    boolean ab =
        (composition == PatternComparison.Status.EQUIVALENT
                || composition == PatternComparison.Status.LEFT_REFINES_RIGHT)
            && entails(a.criteria(), b.criteria(), semantics, aligned, 0);
    boolean ba =
        (composition == PatternComparison.Status.EQUIVALENT
                || composition == PatternComparison.Status.RIGHT_REFINES_LEFT)
            && entails(b.criteria(), a.criteria(), semantics, aligned, 0);
    if (!ab && !ba) {
      for (var p : a.participants()) {
        if (!p.path().isEmpty() || p.bearer() == null) continue;
        var rightFacts = requiredFacts(b.criteria(), p.id());
        for (var leftFact : requiredFacts(a.criteria(), p.id()))
          for (var rightFact : rightFacts) {
            if (leftFact instanceof Constraint x && rightFact instanceof Constraint y
                && x.observable().equals(y.observable()) && x.unit().equals(y.unit())
                && x.support().equals(y.support()) && !aligned.test(x, y)
                && (endsBefore(x, y) || endsBefore(y, x)))
              return disjoint("Disjoint required intervals for " + x.observable() + " in " + x.unit(), x.support());
            if (leftFact instanceof Qualification x && rightFact instanceof Qualification y
                && x.predicate().equals(y.predicate()) && x.type() == y.type()
                && x.present() != y.present() && x.support().equals(y.support()))
              return disjoint("Opposite required findings for " + x.predicate(), x.support());
          }
      }
      return unknown();
    }
    return new PatternComparison(
        ab && ba
            ? PatternComparison.Status.EQUIVALENT
            : ab
                ? PatternComparison.Status.LEFT_REFINES_RIGHT
                : PatternComparison.Status.RIGHT_REFINES_LEFT,
        List.of(
            "Proven directional entailment of composition, bindings, profiles and required criteria; typical descriptions are advisory"));
  }

  private static PatternComparison disjoint(String reason, Support support) {
    return new PatternComparison(PatternComparison.Status.DISJOINT,
        List.of(reason + " on the same root bearer and support " + support));
  }

  // A class can exclude another by a required finding on the classified patch itself.
  // Two constituent occurrences, alternative branches or typical values cannot establish that.
  static List<Clause> requiredFacts(Clause clause, String participant) {
    if (clause instanceof Constraint c && c.participant().equals(participant)) return List.of(c);
    if (clause instanceof Qualification q && q.participant().equals(participant)) return List.of(q);
    if (clause instanceof Group g && g.operator() == Logic.ALL)
      return g.children().stream().flatMap(c -> requiredFacts(c, participant).stream()).toList();
    return List.of();
  }

  private static boolean endsBefore(Constraint a, Constraint b) {
    if (a.maximum() == null || b.minimum() == null) return false;
    int comparison = a.maximum().compareTo(b.minimum());
    return comparison < 0 || comparison == 0 && !(a.maximumInclusive() && b.minimumInclusive());
  }

  private static PatternComparison unknown() {
    return new PatternComparison(
        PatternComparison.Status.UNKNOWN,
        List.of(
            "No entailment proven for these bindings, profiles or criteria; this does not establish disjointness"));
  }

  /** Explain the actual exact implication tests on demand for an inspected crosswalk cell. */
  static List<String> unprovenRequirements(PatternRule candidate, PatternRule target, PatternSemantics semantics) {
    if (!candidate.participants().equals(target.participants()) || !candidate.profiles().equals(target.profiles()))
      return List.of("Participant bindings or interpretation profiles differ.");
    var missing = new java.util.ArrayList<String>();
    var composition = PatternComparison.compare(PatternParser.parse(candidate.composition()),
        PatternParser.parse(target.composition()), semantics).status();
    if (composition != PatternComparison.Status.EQUIVALENT && composition != PatternComparison.Status.LEFT_REFINES_RIGHT)
      missing.add("Required cover composition: " + target.composition());
    var clauses = target.criteria() instanceof Group group && group.operator() == Logic.ALL
        ? group.children() : List.of(target.criteria());
    for (var clause : clauses)
      if (!entails(candidate.criteria(), clause, semantics, (x, y) -> false, 0)) missing.add(RuleDescription.criterion(clause));
    return List.copyOf(missing);
  }

  private static boolean entails(Clause a, Clause b, PatternSemantics s,
      BiPredicate<Constraint, Constraint> aligned, int depth) {
    if (depth > 64) return false;
    if (b instanceof Typical) return true;
    if (a.equals(b)) return true;
    if (a instanceof Typical) return false;
    if (b instanceof Group g && g.operator() == Logic.ALL)
      return g.children().stream().allMatch(c -> entails(a, c, s, aligned, depth + 1));
    if (a instanceof Group g && g.operator() == Logic.ANY)
      return g.children().stream().allMatch(c -> entails(c, b, s, aligned, depth + 1));
    if (a instanceof Group g && g.operator() == Logic.ALL)
      return g.children().stream().anyMatch(c -> entails(c, b, s, aligned, depth + 1));
    if (b instanceof Group g && g.operator() == Logic.ANY)
      return g.children().stream().anyMatch(c -> entails(a, c, s, aligned, depth + 1));
    if (a instanceof DurationWhere x && b instanceof DurationWhere y)
      return x.unit().equals(y.unit()) && x.support().equals(y.support())
          && x.windowLength().compareTo(y.windowLength()) == 0
          && lower(x.minimum(), x.minimumInclusive(), y.minimum(), y.minimumInclusive())
          && entails(x.condition(), y.condition(), s, aligned, depth + 1);
    if (a instanceof Constraint x && b instanceof Constraint y)
      return x.participant().equals(y.participant())
          && x.observable().equals(y.observable())
          && x.unit().equals(y.unit())
          && x.support().equals(y.support())
          && (aligned.test(x, y)
              || lower(x.minimum(), x.minimumInclusive(), y.minimum(), y.minimumInclusive())
                  && upper(x.maximum(), x.maximumInclusive(), y.maximum(), y.maximumInclusive()));
    if (a instanceof Qualification x
        && b instanceof Qualification y
        && x.type() == y.type()
        && x.present() == y.present()
        && x.participant().equals(y.participant())
        && x.support().equals(y.support())) {
      var relation = s.relate(x.predicate(), y.predicate());
      return relation == PatternSemantics.Relation.EQUIVALENT
          || (x.present() && relation == PatternSemantics.Relation.NARROWER);
    }
    return false;
  }

  static boolean lower(BigDecimal a, boolean ai, BigDecimal b, boolean bi) {
    return b == null || a != null && (a.compareTo(b) > 0 || a.compareTo(b) == 0 && (!ai || bi));
  }

  static boolean upper(BigDecimal a, boolean ai, BigDecimal b, boolean bi) {
    return b == null || a != null && (a.compareTo(b) < 0 || a.compareTo(b) == 0 && (!ai || bi));
  }
}
