package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.PatternRule.*;
import static org.integratedmodelling.klab.authority.land.PatternSemantics.Relation;

import java.util.List;

/** Required findings and negative qualifications in a pair of validated, exhaustive LAND definitions. */
final class RuleExclusions {
  private RuleExclusions() {}

  // RuleValidation has already checked deniability and the joint attributions. Never manufacture
  // a negated concept or ask the host to infer an absence from a missing observation here.
  static boolean omitted(PatternRule candidate, Qualification exclusion, PatternSemantics semantics) {
    if (exclusion.present() || exclusion.type() != PredicateType.ATTRIBUTE
        || !(semantics instanceof RuleSemantics typed)) return false;
    return absent(candidate, exclusion, typed);
  }

  private static boolean absent(PatternRule candidate, Qualification exclusion, RuleSemantics typed) {
    var participant = candidate.participants().stream()
        .filter(p -> p.id().equals(exclusion.participant())).findFirst().orElseThrow();
    var bearer = participant.bearer();
    if (bearer == null || !typed.isConcreteBearer(bearer)) return false;
    if (!aligned(candidate.criteria(), exclusion)
        || mentions(candidate.criteria(), exclusion, bearer, typed)) return false;

    return !compositionImplies(candidate, participant, exclusion, typed);
  }

  // The target may require a diagnostic finding through a choice. Fail only when every
  // way to meet that part of its definition is closed on the candidate patch.
  static String missingDiagnostic(PatternRule candidate, Clause target, RuleSemantics semantics) {
    if (target instanceof Group group) {
      int viable = group.children().size();
      var reasons = new java.util.ArrayList<String>();
      for (var child : group.children()) {
        var reason = missingDiagnostic(candidate, child, semantics);
        if (reason != null) {
          reasons.add(reason);
          if (--viable < required(group)) return String.join(", ", reasons);
        }
      }
    } else if (target instanceof Qualification q && q.present() && q.type() == PredicateType.ATTRIBUTE
        && q.support().aggregation().equals("patch-character")
        && semantics.isDiagnosticFinding(q.predicate())
        && candidate.participants().stream().anyMatch(p -> p.id().equals(q.participant())
            && p.path().isEmpty() && "land:CoverPatch".equals(p.bearer()))) {
      // No synthetic negation. A positive diagnostic needs evidence even
      // when the worldview does not define a deniable counterpart.
      if (absent(candidate, q, semantics)) return q.predicate();
    }
    return null;
  }

  static int required(Group g) {
    return switch (g.operator()) {
      case ALL -> g.children().size();
      case ANY -> 1;
      case AT_LEAST -> g.minimum();
    };
  }

  static boolean compositionImplies(PatternRule candidate, Participant participant,
      Qualification exclusion, PatternSemantics semantics) {
    var bearer = participant.bearer();
    // An identity bound directly to this participant also asserts a predicate. Only direct
    // areal slots inherit the patch binding, and a separately bound slot takes precedence.
    var node = PatternParser.parse(candidate.composition());
    for (int index : participant.path()) node = node.arguments().get(index);
    if (!node.isConfiguration())
      return semantics.impliesAttributedPredicate(node.concept(), exclusion.predicate(), bearer);
    if (participant.path().isEmpty() && semantics.isArealCoverage(node.concept())) {
      for (int i = 0; i < node.arguments().size(); i++) {
        var slot = node.arguments().get(i);
        var path = List.of(i);
        if (!slot.isConfiguration() && candidate.participants().stream().noneMatch(p -> p.path().equals(path))
            && semantics.impliesAttributedPredicate(slot.concept(), exclusion.predicate(), bearer))
          return true;
      }
    }
    return false;
  }

  // A measurement can establish the patch and window even though its aggregation differs
  // from that of a categorical finding. Every possible branch must anchor the participant.
  private static boolean aligned(Clause clause, Qualification exclusion) {
    if (clause instanceof Group g) {
      return g.children().stream().filter(c -> !aligned(c, exclusion)).count() < required(g);
    }
    if (clause instanceof Qualification q)
      return q.participant().equals(exclusion.participant()) && q.support().equals(exclusion.support());
    return clause instanceof Constraint c && c.participant().equals(exclusion.participant())
        && c.support().space().equals(exclusion.support().space())
        && c.support().time().equals(exclusion.support().time());
  }

  // Scan the whole definition, including alternatives. A possible positive, a coarser
  // predicate or an explicit finding on different support prevents a default.
  private static boolean mentions(Clause clause, Qualification exclusion, String bearer, PatternSemantics semantics) {
    if (clause instanceof Group group)
      return group.children().stream().anyMatch(c -> mentions(c, exclusion, bearer, semantics));
    if (!(clause instanceof Qualification q) || !q.participant().equals(exclusion.participant())) return false;
    if (q.type() == exclusion.type()) {
      var relation = semantics.relate(q.predicate(), exclusion.predicate());
      // One alternative may already deny the attribute while another omits it.
      if (!q.present() && relation == Relation.EQUIVALENT && q.support().equals(exclusion.support()))
        return false;
      if (relation != Relation.UNKNOWN) return true;
    }
    return q.present() && q.type() != PredicateType.ROLE
        && semantics.impliesAttributedPredicate(q.predicate(), exclusion.predicate(), bearer);
  }

  /** Called only for mandatory facts on the same root participant and identical support. */
  static boolean contradicts(Qualification positive, Qualification negative, String bearer,
      PatternSemantics semantics) {
    if (negative.type() != PredicateType.ATTRIBUTE || positive.type() == PredicateType.ROLE
        || !(semantics instanceof RuleSemantics typed) || !typed.isConcreteBearer(bearer)) return false;
    if (positive.type() == negative.type()) {
      var relation = semantics.relate(positive.predicate(), negative.predicate());
      if (relation == Relation.EQUIVALENT || relation == Relation.NARROWER) return true;
    }
    return semantics.impliesAttributedPredicate(positive.predicate(), negative.predicate(), bearer);
  }
}
