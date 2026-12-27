package org.integratedmodelling.klab.authority.land;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.function.BiPredicate;
import static org.integratedmodelling.klab.authority.land.PatternRule.*;

/** Conservative implications and exclusions for typed patch criteria. */
public final class RuleComparison {
  static final String CLOSURE_REASON = "Closed-world exclusion";
  private static final Pattern NAMED_QUALITY = Pattern.compile("[a-z][A-Za-z0-9_.]*:[A-Za-z][A-Za-z0-9_]*");
  private RuleComparison() {}

  public static PatternComparison compare(
      PatternRule left, PatternRule right, PatternSemantics semantics) {
    var a = PatternRuleYaml.decode(PatternRuleYaml.canonical(left));
    var b = PatternRuleYaml.decode(PatternRuleYaml.canonical(right));
    return compareCanonical(a, b, semantics, (x, y) -> false, false);
  }

  static PatternComparison compareComplete(
      PatternRule left, PatternRule right, PatternSemantics semantics) {
    return compareComplete(left, right, semantics, true);
  }

  static PatternComparison compareComplete(
      PatternRule left, PatternRule right, PatternSemantics semantics, boolean closeExclusions) {
    var a = PatternRuleYaml.decode(PatternRuleYaml.canonical(left));
    var b = PatternRuleYaml.decode(PatternRuleYaml.canonical(right));
    return compareCanonicalComplete(a, b, semantics, closeExclusions);
  }

  static PatternComparison compareCanonicalComplete(
      PatternRule a, PatternRule b, PatternSemantics semantics, boolean closeExclusions) {
    var refusal = contradictoryRules(a, b, semantics);
    if (refusal != null) return refusal;
    if (!a.participants().equals(b.participants()) || !a.profiles().equals(b.profiles()))
      return unknown();
    var composition = compareComposition(a, b, semantics, true, true);
    var exact = compareConsistent(a, b, semantics, (x, y) -> false, closeExclusions, composition);
    var leftSupport = rootSupport(a);
    var rightSupport = rootSupport(b);
    if (!leftSupport.isEmpty() && !rightSupport.isEmpty() && !leftSupport.equals(rightSupport)
        && !sharedPatchWindow(a, b, leftSupport, rightSupport)) return exact;
    var leftComposition = PatternParser.parse(a.composition());
    var rightComposition = PatternParser.parse(b.composition());
    var coverageBearers = coverageBearers(a, b, leftComposition, rightComposition);
    return new PatternComparison(
        exact.status(),
        exact.explanations(),
        completeDirection(
            a,
            b,
            semantics,
            exact.status() == PatternComparison.Status.LEFT_REFINES_RIGHT,
            composition.forward(), closeExclusions && exact.status() == PatternComparison.Status.UNKNOWN,
            leftComposition,
            rightComposition,
            coverageBearers),
        completeDirection(
            b,
            a,
            semantics,
            exact.status() == PatternComparison.Status.RIGHT_REFINES_LEFT,
            composition.reverse(), closeExclusions && exact.status() == PatternComparison.Status.UNKNOWN,
            rightComposition,
            leftComposition,
            coverageBearers));
  }

  private record Extent(String space, String time) {}

  // A patch finding can anchor coverage in a shared window even when a
  // measurement (e.g. time to harvest) also has its own clock. Never align
  // the measurements themselves or transport a finding across windows.
  private static boolean sharedPatchWindow(PatternRule a, PatternRule b, Set<Extent> left, Set<Extent> right) {
    if (a.participants().size() != 1 || !a.profiles().isEmpty()
        || !"land:CoverPatch".equals(a.participants().getFirst().bearer())) return false;
    if (left.size() == 1) return anchoredAt(b, left.iterator().next());
    if (right.size() == 1) return anchoredAt(a, right.iterator().next());
    return false;
  }

  private static boolean anchoredAt(PatternRule rule, Extent window) {
    boolean anchored = false;
    for (var fact : requiredFacts(rule.criteria(), rule.participants().getFirst().id())) {
      if (fact instanceof Qualification q) {
        if (!q.support().space().equals(window.space()) || !q.support().time().equals(window.time())
            || !"patch-character".equals(q.support().aggregation())) return false;
        anchored = true;
      } else if (fact instanceof Constraint c && !c.support().space().equals(window.space())) return false;
    }
    return anchored;
  }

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
      CoverPattern right) {
    if (left.equals(right)) return Map.of();
    var bearers = new HashMap<List<Integer>, String>();
    for (var participant : a.participants()) {
      // Reserve even a deferred or misaligned explicit binding. Only an unbound direct
      // material slot can inherit the root patch for a directional presence proof.
      bearers.put(participant.path(), null);
      if (participant.bearer() == null) continue;
      var first = participantSupport(a, participant.id());
      var second = participantSupport(b, participant.id());
      if (first.isEmpty() || second.isEmpty() || first.equals(second))
        bearers.put(participant.path(), participant.bearer());
    }

    return bearers;
  }

  private static PatternComparison.Direction completeDirection(
      PatternRule candidate,
      PatternRule target,
      PatternSemantics semantics,
      boolean refines,
      Presence implied, boolean checkDiagnostic,
      CoverPattern candidateComposition,
      CoverPattern targetComposition,
      Map<List<Integer>, String> coverageBearers) {
    var coverage = implied == null
        ? PatternComparison.completeCoverage(candidateComposition, targetComposition, semantics, coverageBearers)
        : PatternComparison.Coverage.match(1);
    if (coverage.fit() == PatternComparison.Fit.MISSING)
      return new PatternComparison.Direction(
          true, 0, List.of("Complete coverage: " + coverage.reason()));
    if (checkDiagnostic && coverage.fit() == PatternComparison.Fit.MATCH && semantics instanceof RuleSemantics typed) {
      var missing = RuleExclusions.missingDiagnostic(candidate, target.criteria(), typed);
      if (missing != null)
        return new PatternComparison.Direction(true, 0,
            List.of("Complete coverage: missing required diagnostic use or finding on the same patch: " + missing));
    }
    if (!refines) {
      // A calibrated threshold may later admit this direction. Retain the proven structural
      // cost, but leave criterion scoring to the fuzzy comparison in that case.
      return coverage.distance() == 0
          ? PatternComparison.Direction.unassessed()
          : new PatternComparison.Direction(
              false,
              coverage.distance(),
              List.of(implied == null ? "Proven coverage refinement cost: " + coverage.distance()
                  : implied.explanation()));
    }
    int coverageCost = coverage.distance();
    int criteriaCost = 0;
    var bearers = candidate.explicitBearers();
    var candidateLeaves = mandatoryLeaves(candidate.criteria()).stream().distinct().toList();
    for (var clause : candidateLeaves) {
      // The material witness has already paid one coverage step.
      if (implied != null && clause.equals(implied.finding())) continue;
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
    var bearers = rule.explicitBearers();
    if (bearers.isEmpty()) return null;
    var qualifications =
        mandatoryLeaves(rule.criteria()).stream()
            .filter(Qualification.class::isInstance)
            .map(Qualification.class::cast)
            .toList();
    for (var q : qualifications) {
      if (q.present() || q.type() != PredicateType.ATTRIBUTE || !(semantics instanceof RuleSemantics typed))
        continue;
      for (var participant : rule.participants())
        if (participant.id().equals(q.participant()) && participant.bearer() != null
            && typed.isConcreteBearer(participant.bearer())
            && RuleExclusions.compositionImplies(rule, participant, q, semantics))
          return "Inconsistent coverage on " + q.participant() + " implies explicitly denied " + q.predicate();
    }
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

  /** Immutable syntax only. One habitat patch with purely positive findings has no
   * intervals, defaults, or contradictory requirements for the exclusion pass to inspect. */
  record Prepared(PatternRule rule, boolean positive) {
    static Prepared decode(String id) {
      var rule = PatternRuleYaml.decode(id);
      return new Prepared(rule, positiveFindings(rule.criteria()));
    }

    private static boolean positiveFindings(Clause clause) {
      return clause instanceof Qualification q && q.present()
          || clause instanceof Group g && g.operator() == Logic.ALL
              && g.children().stream().allMatch(Prepared::positiveFindings);
    }
  }

  static PatternComparison compareOpen(Prepared left, Prepared right, PatternSemantics semantics) {
    var a = left.rule();
    var b = right.rule();
    if (!left.positive() || !right.positive())
      return compareCanonical(a, b, semantics, (x, y) -> false, false);
    if (!a.participants().equals(b.participants()) || !a.profiles().equals(b.profiles()))
      return unknown();
    var composition = a.composition().equals(b.composition())
        ? new Composition(PatternComparison.Status.EQUIVALENT, null, null)
        : compareComposition(a, b, semantics, true, false);
    // Without exclusions or fractions, prove() can only succeed through entails().
    var bearers = a.explicitBearers();
    boolean ab = composition.suppliesRight() && entails(a.criteria(), b.criteria(), semantics, bearers, (x, y) -> false, 0);
    boolean ba = composition.suppliesLeft() && entails(b.criteria(), a.criteria(), semantics, bearers, (x, y) -> false, 0);
    if (!ab && !ba) return unknown();
    return entailed(composition, ab ? Proof.EXPLICIT : Proof.UNKNOWN, ba ? Proof.EXPLICIT : Proof.UNKNOWN);
  }

  /** Bounds of aligned mandatory pairs are checked separately by the fuzzy engine. */
  static PatternComparison compareCanonical(
      PatternRule a,
      PatternRule b,
      PatternSemantics semantics,
      BiPredicate<Constraint, Constraint> aligned,
      boolean closeExclusions) {
    return compareCanonical(a, b, semantics, aligned, closeExclusions, true);
  }

  static PatternComparison compareCanonical(
      PatternRule a, PatternRule b, PatternSemantics semantics,
      BiPredicate<Constraint, Constraint> aligned, boolean closeExclusions, boolean allowPresence) {
    var refusal = contradictoryRules(a, b, semantics);
    if (refusal != null) return refusal;
    if (!a.participants().equals(b.participants()) || !a.profiles().equals(b.profiles()))
      return unknown();
    return compareConsistent(a, b, semantics, aligned, closeExclusions,
        compareComposition(a, b, semantics, allowPresence, closeExclusions));
  }

  private static PatternComparison compareConsistent(
      PatternRule a,
      PatternRule b,
      PatternSemantics semantics,
      BiPredicate<Constraint, Constraint> aligned,
      boolean closeExclusions,
      Composition composition) {
    var forward = composition.suppliesRight()
        ? prove(a, b.criteria(), semantics, aligned, closeExclusions) : Proof.UNKNOWN;
    var reverse = composition.suppliesLeft()
        ? prove(b, a.criteria(), semantics, aligned, closeExclusions) : Proof.UNKNOWN;
    boolean ab = forward.proven(), ba = reverse.proven();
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
            if (leftFact instanceof Constraint x && rightFact instanceof Constraint y
                && x.support().equals(y.support()) && !x.observable().equals(y.observable())
                && "land:CoverPatch".equals(p.bearer()) && semantics instanceof RuleSemantics typed
                && (excludedArea(x, y, typed) || excludedArea(y, x, typed)))
              return disjoint("Incompatible area bounds by declared inclusion of one footprint in the other: "
                  + x.observable() + " and " + y.observable(), x.support());
            if (leftFact instanceof Qualification x
                && rightFact instanceof Qualification y
                && x.present() != y.present()
                && x.support().equals(y.support())) {
              if (x.type() == y.type() && x.predicate().equals(y.predicate()))
                return disjoint("Opposite required findings for " + x.predicate(), x.support());
              var positive = x.present() ? x : y;
              var negative = x.present() ? y : x;
              if (closeExclusions && RuleExclusions.contradicts(positive, negative, p.bearer(), semantics))
                return disjoint("Required " + positive.predicate() + " entails excluded " + negative.predicate(),
                    x.support());
            }
          }
        var leftFacts = requiredFacts(a.criteria(), p.id());
        if (excludedChoice(a.criteria(), p, rightFacts, semantics, closeExclusions)
            || excludedChoice(b.criteria(), p, leftFacts, semantics, closeExclusions))
          return new PatternComparison(PatternComparison.Status.DISJOINT,
              List.of("Required findings on " + p.bearer()
                  + " contradict every viable choice on the same support"));
      }
      return unknown();
    }
    return entailed(composition, forward, reverse);
  }

  private static PatternComparison entailed(Composition composition, Proof forward, Proof reverse) {
    var explanations = new ArrayList<String>();
    boolean ab = forward.proven(), ba = reverse.proven();
    if (ab && composition.forward() != null) explanations.add(composition.forward().explanation());
    if (ba && composition.reverse() != null) explanations.add(composition.reverse().explanation());
    forward.explain("left", explanations);
    reverse.explain("right", explanations);
    explanations.add("Proven directional entailment of composition, bindings, profiles and required criteria; typical descriptions are advisory");
    return new PatternComparison(
        ab && ba
            ? PatternComparison.Status.EQUIVALENT
            : ab
                ? PatternComparison.Status.LEFT_REFINES_RIGHT
                : PatternComparison.Status.RIGHT_REFINES_LEFT,
        explanations);
  }

  private static boolean excludedArea(Constraint cap, Constraint minimum, RuleSemantics semantics) {
    return endsBefore(cap, minimum) && areaFraction(minimum)
        && "1".equals(cap.unit()) && cap.maximum().signum() >= 0
        && cap.maximum().compareTo(BigDecimal.ONE) <= 0
        && NAMED_QUALITY.matcher(cap.observable()).matches()
        && semantics.isAreaFractionSubset(minimum.observable(), cap.observable())
        && semantics.isConcreteBearer("land:CoverPatch");
  }

  // Contradict a choice only with mandatory opposite facts. One possible
  // conflicting alternative is insufficient. Advisory clauses never count.
  private static boolean excludedChoice(Clause clause, Participant root, List<Clause> facts,
      PatternSemantics semantics, boolean closeExclusions) {
    if (clause instanceof Group group) {
      int viable = group.children().size();
      for (var child : group.children())
        if (excludedChoice(child, root, facts, semantics, closeExclusions)
            && --viable < RuleExclusions.required(group)) return true;
    } else if (clause instanceof Qualification q && q.participant().equals(root.id())) {
      for (var fact : facts)
        if (fact instanceof Qualification r && q.present() != r.present() && q.support().equals(r.support())
            && (q.type() == r.type() && q.predicate().equals(r.predicate())
                || closeExclusions && RuleExclusions.contradicts(q.present() ? q : r, q.present() ? r : q,
                    root.bearer(), semantics))) return true;
    }
    return false;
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

  private record Presence(Qualification finding, String explanation) {}

  // An implication supplies one direction of a rule comparison. It is not a
  // general relation between the two configurations or their identity slots.
  private record Composition(PatternComparison.Status ordinary, Presence forward, Presence reverse) {
    boolean suppliesRight() {
      return ordinary == PatternComparison.Status.EQUIVALENT
          || ordinary == PatternComparison.Status.LEFT_REFINES_RIGHT || forward != null;
    }
    boolean suppliesLeft() {
      return ordinary == PatternComparison.Status.EQUIVALENT
          || ordinary == PatternComparison.Status.RIGHT_REFINES_LEFT || reverse != null;
    }
  }

  private static Composition compareComposition(
      PatternRule a, PatternRule b, PatternSemantics semantics, boolean allowPresence, boolean complete) {
    var left = PatternParser.parse(a.composition());
    var right = PatternParser.parse(b.composition());
    var status = PatternComparison.compare(
        left, right, semantics, coverageBearers(a, b, left, right)).status();
    if (!allowPresence || status == PatternComparison.Status.EQUIVALENT)
      return new Composition(status, null, null);
    return new Composition(status,
        status == PatternComparison.Status.LEFT_REFINES_RIGHT ? null : presence(a, b, left, right, semantics, complete),
        status == PatternComparison.Status.RIGHT_REFINES_LEFT ? null : presence(b, a, right, left, semantics, complete));
  }

  private static Presence presence(PatternRule candidate, PatternRule target,
      CoverPattern source, CoverPattern requested, PatternSemantics semantics, boolean complete) {
    if (!(semantics instanceof RuleSemantics typed) || !candidate.profiles().isEmpty()
        || candidate.participants().size() != 1 || !source.isConfiguration()
        || source.marks() != 0 || !requested.isConfiguration() || requested.marks() != 0
        || requested.arguments().size() != 1 || !semantics.requiresOnlyArealPresence(requested.concept())
        || source.arguments().stream().anyMatch(x -> x.isConfiguration() || x.marks() != 0)) return null;
    var slot = requested.arguments().getFirst();
    var root = candidate.participants().getFirst();
    if (slot.isConfiguration() || slot.marks() != 0 || !root.path().isEmpty()
        || !"land:CoverPatch".equals(root.bearer())) return null;
    // A material-only dependency can carry an advisory measurement to specify
    // its window. Never use an example or an alternative as the positive witness.
    var scope = target.criteria() instanceof Typical t ? t.criterion() : target.criteria();
    if (!anchorsRequest(scope, root.id()) || !typed.isConcreteBearer(root.bearer())
        || !surfaceComponent(slot, semantics)) return null;
    for (var clause : requiredFacts(candidate.criteria(), root.id())) {
      if (!(clause instanceof Qualification q) || !q.present() || q.type() == PredicateType.ROLE
          || !"patch-character".equals(q.support().aggregation())
          || !sameWindow(candidate.criteria(), q.support()) || !sameWindow(scope, q.support())
          || !typed.impliesAttributedPredicate(q.predicate(), slot.concept(), root.bearer())) continue;
      return new Presence(q, "Required " + q.predicate() + " implies presence of " + slot.concept()
          + " on the same land:CoverPatch at " + q.support());
    }
    // A flat unranked list asserts every component. Project only onto a single
    // presence request. Multiple slots, order, dominance and abundance stay intact.
    if (complete && source.arguments().size() > 1 && source.concept().equals(requested.concept())
        && source.arguments().stream().allMatch(x -> surfaceComponent(x, semantics))) {
      var offeredScope = candidate.criteria() instanceof Typical t ? t.criterion() : candidate.criteria();
      if (anchorsRequest(offeredScope, root.id()) && sameExtent(offeredScope, scope)) {
        for (var component : source.arguments()) {
          var relation = semantics.relate(component.concept(), slot.concept());
          if (relation == PatternSemantics.Relation.EQUIVALENT || relation == PatternSemantics.Relation.NARROWER
              || typed.impliesAttributedPredicate(component.concept(), slot.concept(), root.bearer()))
            return new Presence(null, "Direct areal component " + component.concept()
                + " supplies " + slot.concept() + " on the same land:CoverPatch");
        }
      }
    }
    return null;
  }

  private static boolean surfaceComponent(CoverPattern slot, PatternSemantics semantics) {
    var material = semantics.relate(slot.concept(), "land:SurfaceComponent");
    return material == PatternSemantics.Relation.NARROWER || material == PatternSemantics.Relation.EQUIVALENT;
  }

  // An alternative request can still identify one patch and window. Each branch
  // must anchor the root, and sameWindow checks all branches against the actual
  // witness. Only mandatory positive source facts can supply the material.
  private static boolean anchorsRequest(Clause scope, String participant) {
    if (scope instanceof Group g && g.operator() == Logic.ANY)
      return g.children().stream().allMatch(c -> anchorsRequest(c, participant));
    return !requiredFacts(scope, participant).isEmpty();
  }

  private static boolean sameExtent(Clause offered, Clause requested) {
    var windows = new java.util.HashSet<Extent>();
    return collectExtents(offered, windows) && collectExtents(requested, windows) && windows.size() == 1;
  }

  private static boolean collectExtents(Clause clause, Set<Extent> windows) {
    if (clause instanceof Group g) return g.children().stream().allMatch(c -> collectExtents(c, windows));
    if (clause instanceof Typical) return true;
    Support support;
    if (clause instanceof Constraint c) support = c.support();
    else if (clause instanceof Qualification q) support = q.support();
    else return false;
    windows.add(new Extent(support.space(), support.time()));
    return true;
  }

  private static boolean sameWindow(Clause clause, Support support) {
    if (clause instanceof Group g) return g.children().stream().allMatch(c -> sameWindow(c, support));
    if (clause instanceof Typical) return true;
    if (clause instanceof Qualification q) return q.support().equals(support);
    return clause instanceof Constraint c && c.support().space().equals(support.space())
        && c.support().time().equals(support.time());
  }

  /** Explain the actual exact implication tests on demand for an inspected crosswalk cell. */
  static List<String> unprovenRequirements(
      PatternRule candidate, PatternRule target, PatternSemantics semantics) {
    return unprovenRequirements(candidate, target, semantics, false);
  }

  static List<String> unprovenRequirements(
      PatternRule candidate, PatternRule target, PatternSemantics semantics, boolean closeExclusions) {
    if (!candidate.participants().equals(target.participants())
        || !candidate.profiles().equals(target.profiles()))
      return List.of("Participant bindings or interpretation profiles differ.");
    var refusal = contradictoryRules(candidate, target, semantics);
    if (refusal != null) return refusal.explanations();
    var missing = new java.util.ArrayList<String>();
    var bearers = candidate.explicitBearers();
    if (!compareComposition(candidate, target, semantics, true, closeExclusions).suppliesRight())
      missing.add("Required cover composition: " + target.composition());
    var clauses =
        target.criteria() instanceof Group group && group.operator() == Logic.ALL
            ? group.children()
            : List.of(target.criteria());
    for (var clause : clauses)
      if (!prove(candidate, clause, semantics, (x, y) -> false, closeExclusions).proven())
        missing.add(RuleDescription.criteria(clause, bearers));
    return List.copyOf(missing);
  }

  private record FractionProof(Constraint source, Constraint target) {}

  private record Proof(boolean proven, List<Qualification> omissions, List<FractionProof> fractions) {
    static final Proof UNKNOWN = new Proof(false, List.of(), List.of());
    static final Proof EXPLICIT = new Proof(true, List.of(), List.of());

    void explain(String side, List<String> explanations) {
      for (var q : omissions)
        explanations.add(CLOSURE_REASON + " because the complete " + side + " rule omits " + q.predicate()
            + " on " + q.participant() + " at " + q.support());
      for (var proof : fractions) {
        var source = proof.source();
        var target = proof.target();
        explanations.add("Declared area inclusion on the " + side + " patch lets "
            + source.observable() + (source.minimumInclusive() ? " >= " : " > ") + source.minimum()
            + " establish " + target.observable() + (target.minimumInclusive() ? " >= " : " > ")
            + target.minimum() + " on " + source.support());
      }
    }
  }

  // Only a mandatory, directly measured numerator can witness a broader minimum. The
  // declaration does not align calibrated thresholds or supply a value to an evaluator.
  private static Proof areaMinimum(PatternRule candidate, Constraint target, PatternSemantics semantics) {
    if (!(semantics instanceof RuleSemantics typed)
        || target.maximum() != null || !areaFraction(target)
        || candidate.participants().stream().noneMatch(p -> p.id().equals(target.participant())
            && p.path().isEmpty() && "land:CoverPatch".equals(p.bearer()))) return Proof.UNKNOWN;
    var required = requiredFacts(candidate.criteria(), target.participant());
    Constraint witness = null;
    for (var clause : required) {
      if (!(clause instanceof Constraint source) || source.observable().equals(target.observable())
          || !source.support().equals(target.support()) || !areaFraction(source)
          || !lower(source.minimum(), source.minimumInclusive(), target.minimum(), target.minimumInclusive())
          || !typed.isAreaFractionSubset(source.observable(), target.observable())
          || !typed.isConcreteBearer("land:CoverPatch")) continue;
      // Do not admit an impossible source that also caps either area below its stated minimum.
      for (var fact : required)
        if (fact instanceof Constraint limit && limit.support().equals(source.support())
            && limit.unit().equals(source.unit())
            && (limit.observable().equals(source.observable()) || limit.observable().equals(target.observable()))
            && endsBefore(limit, source)) return Proof.UNKNOWN;
      witness = source;
    }
    return witness == null ? Proof.UNKNOWN
        : new Proof(true, List.of(), List.of(new FractionProof(witness, target)));
  }

  private static boolean areaFraction(Constraint c) {
    return c.minimum() != null && c.minimum().signum() >= 0
        && (c.minimum().compareTo(BigDecimal.ONE) < 0
            || c.minimum().equals(BigDecimal.ONE) && c.minimumInclusive())
        && (c.maximum() == null || c.maximum().compareTo(BigDecimal.ONE) <= 0)
        && "1".equals(c.unit()) && "area-fraction".equals(c.support().aggregation())
        && NAMED_QUALITY.matcher(c.observable()).matches();
  }

  // Only discharge a target exclusion against the complete candidate. The ordinary entailment
  // routine also serves the reverse cost calculation, where an explicit exclusion still counts.
  private static Proof prove(PatternRule candidate, Clause target, PatternSemantics semantics,
      BiPredicate<Constraint, Constraint> aligned, boolean closeExclusions) {
    if (entails(candidate.criteria(), target, semantics, candidate.explicitBearers(), aligned, 0))
      return Proof.EXPLICIT;
    if (target instanceof Constraint c) return areaMinimum(candidate, c, semantics);
    if (target instanceof Qualification q)
      return closeExclusions && !q.present() && q.type() == PredicateType.ATTRIBUTE
          && RuleExclusions.omitted(candidate, q, semantics)
          ? new Proof(true, List.of(q), List.of()) : Proof.UNKNOWN;
    if (!(target instanceof Group group) || group.operator() == Logic.AT_LEAST) return Proof.UNKNOWN;
    if (group.operator() == Logic.ANY && !closeExclusions) return Proof.UNKNOWN;
    var omissions = new ArrayList<Qualification>();
    var fractions = new ArrayList<FractionProof>();
    for (var child : group.children()) {
      var branch = prove(candidate, child, semantics, aligned, closeExclusions);
      if (group.operator() == Logic.ANY) {
        // A failed native comparison can only gain a proof by closing a real exclusion.
        if (!branch.omissions().isEmpty() && branch.fractions().isEmpty()) return branch;
      } else {
        if (!branch.proven()) return Proof.UNKNOWN;
        omissions.addAll(branch.omissions());
        fractions.addAll(branch.fractions());
      }
    }
    return omissions.isEmpty() && fractions.isEmpty()
        ? Proof.UNKNOWN : new Proof(true, List.copyOf(omissions), List.copyOf(fractions));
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
