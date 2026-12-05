package org.integratedmodelling.klab.authority.land;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.function.BiPredicate;
import static org.integratedmodelling.klab.authority.land.PatternRule.*;

/** Conservative implications and exclusions for typed patch criteria. */
public final class RuleComparison {
  private RuleComparison() {}

  public static PatternComparison compare(
      PatternRule left, PatternRule right, PatternSemantics semantics) {
    var a = PatternRuleYaml.decode(PatternRuleYaml.canonical(left));
    var b = PatternRuleYaml.decode(PatternRuleYaml.canonical(right));
    return compareCanonical(a, b, semantics, (x, y) -> false);
  }

  static PatternComparison compareComplete(
      PatternRule left, PatternRule right, PatternSemantics semantics) {
    var a = PatternRuleYaml.decode(PatternRuleYaml.canonical(left));
    var b = PatternRuleYaml.decode(PatternRuleYaml.canonical(right));
    var refusal = contradictoryRules(a, b, semantics);
    if (refusal != null) return refusal;
    var exact = compareConsistent(a, b, semantics, (x, y) -> false);
    if (!a.participants().equals(b.participants()) || !a.profiles().equals(b.profiles()))
      return exact;
    var leftSupport = rootSupport(a);
    var rightSupport = rootSupport(b);
    if (!leftSupport.isEmpty() && !rightSupport.isEmpty() && !leftSupport.equals(rightSupport))
      return exact;
    var leftComposition = PatternParser.parse(a.composition());
    var rightComposition = PatternParser.parse(b.composition());
    var coverageBearers = coverageBearers(a, b, leftComposition, rightComposition, semantics);
    return new PatternComparison(
        exact.status(),
        exact.explanations(),
        completeDirection(
            a,
            b,
            semantics,
            exact.status() == PatternComparison.Status.LEFT_REFINES_RIGHT,
            leftComposition,
            rightComposition,
            coverageBearers),
        completeDirection(
            b,
            a,
            semantics,
            exact.status() == PatternComparison.Status.RIGHT_REFINES_LEFT,
            rightComposition,
            leftComposition,
            coverageBearers));
  }

  private record Extent(String space, String time) {}

  private static Set<Extent> rootSupport(PatternRule rule) {
    return rule.participants().stream()
        .filter(p -> p.path().isEmpty())
        .flatMap(p -> participantSupport(rule, p.id()).stream())
        .collect(Collectors.toSet());
  }

  private static Set<Extent> participantSupport(PatternRule rule, String participant) {
    return requiredFacts(rule.criteria(), participant).stream()
        .map(c -> c instanceof Constraint x ? x.support() : ((Qualification) c).support())
        .map(s -> new Extent(s.space(), s.time()))
        .collect(Collectors.toSet());
  }

  private static Map<List<Integer>, String> coverageBearers(
      PatternRule a,
      PatternRule b,
      CoverPattern left,
      CoverPattern right,
      PatternSemantics semantics) {
    if (left.equals(right)) return Map.of();
    var bearers = new HashMap<List<Integer>, String>();
    var boundPaths = new HashSet<List<Integer>>();
    for (var participant : a.participants()) {
      boundPaths.add(participant.path());
      if (participant.bearer() == null) continue;
      var first = participantSupport(a, participant.id());
      var second = participantSupport(b, participant.id());
      if (first.isEmpty() || second.isEmpty() || first.equals(second))
        bearers.put(participant.path(), participant.bearer());
    }

    // Direct areal slots assert material presence on the patch. An explicit slot binding,
    // including one whose bearer is deferred, takes precedence over the patch binding.
    var patch = bearers.get(List.of());
    if (patch != null
        && left.isConfiguration()
        && right.isConfiguration()
        && left.arguments().size() == right.arguments().size()) {
      boolean areal = false;
      for (int i = 0; i < left.arguments().size(); i++) {
        var path = List.of(i);
        var x = left.arguments().get(i);
        var y = right.arguments().get(i);
        if (boundPaths.contains(path)
            || x.isConfiguration()
            || y.isConfiguration()
            || x.concept().equals(y.concept())) continue;
        if (!areal) {
          areal =
              semantics.isArealCoverage(left.concept())
                  && (left.concept().equals(right.concept())
                      || semantics.isArealCoverage(right.concept()));
          if (!areal) break;
        }
        bearers.put(path, patch);
      }
    }
    return bearers;
  }

  private static PatternComparison.Direction completeDirection(
      PatternRule candidate,
      PatternRule target,
      PatternSemantics semantics,
      boolean refines,
      CoverPattern candidateComposition,
      CoverPattern targetComposition,
      Map<List<Integer>, String> coverageBearers) {
    var coverage =
        PatternComparison.completeCoverage(
            candidateComposition, targetComposition, semantics, coverageBearers);
    if (coverage.fit() == PatternComparison.Fit.MISSING)
      return new PatternComparison.Direction(
          true, 0, List.of("Complete coverage: " + coverage.reason()));
    if (!refines) {
      // A calibrated threshold may later admit this direction. Retain the proven structural
      // cost, but leave criterion scoring to the fuzzy comparison in that case.
      return coverage.distance() == 0
          ? PatternComparison.Direction.unassessed()
          : new PatternComparison.Direction(
              false,
              coverage.distance(),
              List.of("Proven coverage refinement cost: " + coverage.distance()));
    }
    int coverageCost = coverage.distance();
    int criteriaCost = 0;
    var bearers = explicitBearers(candidate);
    var candidateLeaves = mandatoryLeaves(candidate.criteria()).stream().distinct().toList();
    for (var clause : candidateLeaves) {
      if (entails(target.criteria(), clause, semantics, bearers, (x, y) -> false, 0)) continue;
      if (clause instanceof Qualification q
          && redundantAttribution(q, candidateLeaves, semantics, bearers)) continue;
      int cost = 1;
      if (clause instanceof Qualification q && q.present()) {
        cost =
            mandatoryLeaves(target.criteria()).stream()
                .filter(c ->
                    c instanceof Qualification
                        && entails(q, c, semantics, bearers, (x, y) -> false, 0))
                .mapToInt(c -> {
                  var targetQualification = (Qualification) c;
                  return q.type() == targetQualification.type()
                          && semantics.relate(q.predicate(), targetQualification.predicate())
                              == PatternSemantics.Relation.NARROWER
                      ? semantics.refinementDistance(q.predicate(), targetQualification.predicate())
                      : 1;
                })
                .max()
                .orElse(1);
      }
      criteriaCost = Math.min(100, criteriaCost + cost);
    }
    return new PatternComparison.Direction(
        false,
        Math.clamp(coverageCost + criteriaCost, 1, 100),
        List.of(
            "Refinement cost: coverage " + coverageCost + ", required criteria " + criteriaCost));
  }

  private static List<Clause> mandatoryLeaves(Clause clause) {
    if (clause instanceof Typical) return List.of();
    if (clause instanceof Group g && g.operator() == Logic.ALL)
      return g.children().stream().flatMap(c -> mandatoryLeaves(c).stream()).toList();
    return List.of(clause);
  }

  private static Map<String, String> explicitBearers(PatternRule rule) {
    var result = new HashMap<String, String>();
    for (var participant : rule.participants())
      if (participant.bearer() != null) result.put(participant.id(), participant.bearer());
    return result;
  }

  private static boolean sameAttributionScope(Qualification a, Qualification b) {
    return a.participant().equals(b.participant()) && a.support().equals(b.support());
  }

  private static boolean contextualImplication(
      Qualification a, Qualification b, PatternSemantics semantics, Map<String, String> bearers) {
    return a.present() && b.present() && positiveProof(a, b, semantics, bearers);
  }

  private static boolean positiveProof(
      Qualification asserted,
      Qualification required,
      PatternSemantics semantics,
      Map<String, String> bearers) {
    if (asserted.type() == PredicateType.ROLE
        || required.type() == PredicateType.ROLE
        || !sameAttributionScope(asserted, required)) return false;
    var bearer = bearers.get(asserted.participant());
    return bearer != null
        && semantics.impliesAttributedPredicate(asserted.predicate(), required.predicate(), bearer);
  }

  /**
   * A proven positive implication can invalidate a simultaneous explicit negative requirement.
   * Neither the negative requirement nor a missing finding is itself used as a proof.
   */
  static String attributionContradiction(PatternRule rule, PatternSemantics semantics) {
    var bearers = explicitBearers(rule);
    if (bearers.isEmpty()) return null;
    var qualifications =
        mandatoryLeaves(rule.criteria()).stream()
            .filter(Qualification.class::isInstance)
            .map(Qualification.class::cast)
            .toList();
    for (var positive : qualifications) {
      if (!positive.present()) continue;
      for (var negative : qualifications)
        if (!negative.present()
            && !positive.predicate().equals(negative.predicate())
            && positiveProof(positive, negative, semantics, bearers))
          return "Inconsistent required attribution on "
              + positive.participant()
              + " at "
              + positive.support()
              + ": "
              + positive.predicate()
              + " implies "
              + negative.predicate()
              + ", which the rule explicitly denies";
    }
    return null;
  }

  private static PatternComparison contradictoryRules(
      PatternRule a, PatternRule b, PatternSemantics semantics) {
    var left = attributionContradiction(a, semantics);
    if (left != null)
      return new PatternComparison(PatternComparison.Status.UNKNOWN, List.of("Left rule: " + left));
    var right = attributionContradiction(b, semantics);
    return right == null
        ? null
        : new PatternComparison(PatternComparison.Status.UNKNOWN, List.of("Right rule: " + right));
  }

  // An additional explicit positive fact already implied by a mandatory assertion is not a
  // second refinement. For mutual implication keep one deterministic representative.
  private static boolean redundantAttribution(
      Qualification clause,
      List<Clause> leaves,
      PatternSemantics semantics,
      Map<String, String> bearers) {
    for (var leaf : leaves) {
      if (leaf instanceof Qualification other
          && !clause.equals(other)
          && contextualImplication(other, clause, semantics, bearers)
          && (!entails(clause, other, semantics, bearers, (x, y) -> false, 0)
              || comparePredicate(other, clause) < 0)) return true;
    }
    return false;
  }

  private static int comparePredicate(Qualification a, Qualification b) {
    int byReference = a.predicate().compareTo(b.predicate());
    return byReference == 0 ? a.type().compareTo(b.type()) : byReference;
  }

  /** Bounds of aligned mandatory pairs are checked separately by the fuzzy engine. */
  static PatternComparison compareCanonical(
      PatternRule a,
      PatternRule b,
      PatternSemantics semantics,
      BiPredicate<Constraint, Constraint> aligned) {
    var refusal = contradictoryRules(a, b, semantics);
    return refusal == null ? compareConsistent(a, b, semantics, aligned) : refusal;
  }

  private static PatternComparison compareConsistent(
      PatternRule a,
      PatternRule b,
      PatternSemantics semantics,
      BiPredicate<Constraint, Constraint> aligned) {
    if (!a.participants().equals(b.participants()) || !a.profiles().equals(b.profiles()))
      return unknown();
    var bearers = explicitBearers(a);
    var composition = compareComposition(a, b, semantics).status();
    boolean ab =
        (composition == PatternComparison.Status.EQUIVALENT
                || composition == PatternComparison.Status.LEFT_REFINES_RIGHT)
            && entails(a.criteria(), b.criteria(), semantics, bearers, aligned, 0);
    boolean ba =
        (composition == PatternComparison.Status.EQUIVALENT
                || composition == PatternComparison.Status.RIGHT_REFINES_LEFT)
            && entails(b.criteria(), a.criteria(), semantics, bearers, aligned, 0);
    if (!ab && !ba) {
      for (var p : a.participants()) {
        if (!p.path().isEmpty() || p.bearer() == null) continue;
        var rightFacts = requiredFacts(b.criteria(), p.id());
        for (var leftFact : requiredFacts(a.criteria(), p.id()))
          for (var rightFact : rightFacts) {
            if (leftFact instanceof Constraint x
                && rightFact instanceof Constraint y
                && x.observable().equals(y.observable())
                && x.unit().equals(y.unit())
                && x.support().equals(y.support())
                && !aligned.test(x, y)
                && (endsBefore(x, y) || endsBefore(y, x)))
              return disjoint(
                  "Disjoint required intervals for " + x.observable() + " in " + x.unit(),
                  x.support());
            if (leftFact instanceof Qualification x
                && rightFact instanceof Qualification y
                && x.predicate().equals(y.predicate())
                && x.type() == y.type()
                && x.present() != y.present()
                && x.support().equals(y.support()))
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
    return new PatternComparison(
        PatternComparison.Status.DISJOINT,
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

  private static PatternComparison compareComposition(
      PatternRule a, PatternRule b, PatternSemantics semantics) {
    var left = PatternParser.parse(a.composition());
    var right = PatternParser.parse(b.composition());
    return PatternComparison.compare(
        left, right, semantics, coverageBearers(a, b, left, right, semantics));
  }

  /** Explain the actual exact implication tests on demand for an inspected crosswalk cell. */
  static List<String> unprovenRequirements(
      PatternRule candidate, PatternRule target, PatternSemantics semantics) {
    if (!candidate.participants().equals(target.participants())
        || !candidate.profiles().equals(target.profiles()))
      return List.of("Participant bindings or interpretation profiles differ.");
    var refusal = contradictoryRules(candidate, target, semantics);
    if (refusal != null) return refusal.explanations();
    var missing = new java.util.ArrayList<String>();
    var bearers = explicitBearers(candidate);
    var composition = compareComposition(candidate, target, semantics).status();
    if (composition != PatternComparison.Status.EQUIVALENT
        && composition != PatternComparison.Status.LEFT_REFINES_RIGHT)
      missing.add("Required cover composition: " + target.composition());
    var clauses =
        target.criteria() instanceof Group group && group.operator() == Logic.ALL
            ? group.children()
            : List.of(target.criteria());
    for (var clause : clauses)
      if (!entails(candidate.criteria(), clause, semantics, bearers, (x, y) -> false, 0))
        missing.add(RuleDescription.criterion(clause));
    return List.copyOf(missing);
  }

  private static boolean entails(
      Clause a,
      Clause b,
      PatternSemantics s,
      Map<String, String> bearers,
      BiPredicate<Constraint, Constraint> aligned,
      int depth) {
    return entails(a, b, s, bearers, aligned, depth, true);
  }

  private static boolean entails(
      Clause a,
      Clause b,
      PatternSemantics s,
      Map<String, String> bearers,
      BiPredicate<Constraint, Constraint> aligned,
      int depth,
      boolean allowContextualImplication) {
    if (depth > 64) return false;
    if (b instanceof Typical) return true;
    if (a.equals(b)) return true;
    if (a instanceof Typical) return false;
    if (b instanceof Group g && g.operator() == Logic.ALL)
      return g.children().stream()
          .allMatch(c -> entails(a, c, s, bearers, aligned, depth + 1, allowContextualImplication));
    if (a instanceof Group g && g.operator() == Logic.ANY)
      // Use same-bearer worldview implications only for mandatory positive findings.
      return g.children().stream()
          .allMatch(c -> entails(c, b, s, bearers, aligned, depth + 1, false));
    if (a instanceof Group g && g.operator() == Logic.ALL)
      return g.children().stream()
          .anyMatch(c -> entails(c, b, s, bearers, aligned, depth + 1, allowContextualImplication));
    if (b instanceof Group g && g.operator() == Logic.ANY)
      return g.children().stream()
          .anyMatch(c -> entails(a, c, s, bearers, aligned, depth + 1, allowContextualImplication));
    if (a instanceof DurationWhere x && b instanceof DurationWhere y)
      return x.unit().equals(y.unit())
          && x.support().equals(y.support())
          && x.windowLength().compareTo(y.windowLength()) == 0
          && lower(x.minimum(), x.minimumInclusive(), y.minimum(), y.minimumInclusive())
          && entails(
              x.condition(),
              y.condition(),
              s,
              bearers,
              aligned,
              depth + 1,
              allowContextualImplication);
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
        && x.present() == y.present()
        && sameAttributionScope(x, y)) {
      if (x.type() == y.type()) {
        var relation = s.relate(x.predicate(), y.predicate());
        if (relation == PatternSemantics.Relation.EQUIVALENT
            || (x.present() && relation == PatternSemantics.Relation.NARROWER)) return true;
      }
      return allowContextualImplication && contextualImplication(x, y, s, bearers);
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
