package org.integratedmodelling.klab.authority.land;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.integratedmodelling.klab.authority.land.PatternSemantics.Relation;

/**
 * Conservative structural comparison. Configuration-specific quantity semantics need a mediation
 * policy.
 */
public record PatternComparison(
    Status status, List<String> explanations, Direction leftForRight, Direction rightForLeft) {
  /** A closed structural miss is directional; it is not evidence of disjoint classes. */
  public record Direction(boolean missingCoverage, int refinementDistance, List<String> reasons) {
    public Direction {
      reasons = List.copyOf(reasons);
    }
    static Direction unassessed() { return new Direction(false, 0, List.of()); }
  }

  public PatternComparison(Status status, List<String> explanations) {
    this(status, explanations, Direction.unassessed(), Direction.unassessed());
  }

  public enum Status {
    EQUIVALENT,
    LEFT_REFINES_RIGHT,
    RIGHT_REFINES_LEFT,
    DISJOINT,
    UNKNOWN
  }

  public PatternComparison {
    explanations = List.copyOf(explanations);
  }

  static PatternComparison compare(CoverPattern a, CoverPattern b, PatternSemantics semantics) {
    return compare(a, b, semantics, Map.of());
  }

  static PatternComparison compare(
      CoverPattern a, CoverPattern b, PatternSemantics semantics, Map<List<Integer>, String> bearers) {
    if (a.marks() != b.marks())
      return new PatternComparison(
          Status.UNKNOWN,
          List.of("Root quantitative marks have no shared enclosing configuration"));
    var status = nodes(a, b, semantics, bearers, List.of());
    return new PatternComparison(
        status,
        List.of(
            switch (status) {
              case EQUIVALENT ->
                  "Same ordered structure, equivalent concepts and identical local quantitative marks";
              case LEFT_REFINES_RIGHT ->
                  "Left entails the right under ordered, positive-presence pattern semantics";
              case RIGHT_REFINES_LEFT ->
                  "Right entails the left under ordered, positive-presence pattern semantics";
              case DISJOINT -> "Required criteria cannot hold on the same support";
              case UNKNOWN ->
                  "Structure, concept relationships or relative quantities require further evidence; incompatibility is not established";
            }));
  }

  enum Fit { MATCH, MISSING, UNASSESSED }

  record Coverage(Fit fit, int distance, String reason) {
    static Coverage match(int distance) { return new Coverage(Fit.MATCH, distance, ""); }
    static Coverage missing(String reason) { return new Coverage(Fit.MISSING, 0, reason); }
    static Coverage unassessed() { return new Coverage(Fit.UNASSESSED, 0, ""); }
  }

  /** Compare required, ordered coverage slots, without making any OWL disjointness claim. */
  static Coverage completeCoverage(CoverPattern candidate, CoverPattern target,
      PatternSemantics semantics, Map<List<Integer>, String> bearers) {
    return completeCoverage(candidate, target, semantics, bearers, List.of());
  }

  private static Coverage completeCoverage(CoverPattern candidate, CoverPattern target,
      PatternSemantics semantics, Map<List<Integer>, String> bearers, List<Integer> path) {
    if (candidate.marks() != 0 || target.marks() != 0) return Coverage.unassessed();
    if (candidate.isConfiguration() != target.isConfiguration()) return Coverage.unassessed();
    var match = relation(candidate, target, semantics, bearers.get(path));
    var relation = match.relation();
    if (relation == PatternSemantics.Relation.UNKNOWN)
      return Coverage.missing("Required coverage " + target.concept() + " is not supplied by " + candidate.concept());
    if (candidate.arguments().size() != target.arguments().size()) return Coverage.unassessed();
    if (candidate.isConfiguration() && relation != PatternSemantics.Relation.EQUIVALENT
        && (candidate.arguments().size() != 1
            || !semantics.sameUnaryArgumentContract(candidate.concept(), target.concept())))
      return Coverage.unassessed();
    if (relation == PatternSemantics.Relation.BROADER)
      return Coverage.missing("Coverage " + candidate.concept() + " is broader than required " + target.concept());
    int distance = relation == PatternSemantics.Relation.NARROWER
        ? (match.attributed() ? 1 : semantics.refinementDistance(candidate.concept(), target.concept()))
        : 0;
    boolean unassessed = false;
    for (int i = 0; i < candidate.arguments().size(); i++) {
      var child = completeCoverage(candidate.arguments().get(i), target.arguments().get(i),
          semantics, bearers, childPath(path, i));
      if (child.fit() == Fit.MISSING) return child;
      unassessed |= child.fit() == Fit.UNASSESSED;
      distance = Math.min(100, distance + child.distance());
    }
    return unassessed ? Coverage.unassessed() : Coverage.match(distance);
  }

  private record ConceptMatch(Relation relation, boolean attributed) {}

  private static ConceptMatch relation(
      CoverPattern a, CoverPattern b, PatternSemantics semantics, String bearer) {
    var ordinary = a.concept().equals(b.concept()) ? Relation.EQUIVALENT
        : semantics.relate(a.concept(), b.concept());
    if (a.isConfiguration() || bearer == null || ordinary == Relation.EQUIVALENT)
      return new ConceptMatch(ordinary, false);
    boolean ab = ordinary == Relation.NARROWER
        || semantics.impliesAttributedPredicate(a.concept(), b.concept(), bearer);
    boolean ba = ordinary == Relation.BROADER
        || semantics.impliesAttributedPredicate(b.concept(), a.concept(), bearer);
    var effective = ab && ba ? Relation.EQUIVALENT
        : ab ? Relation.NARROWER : ba ? Relation.BROADER : Relation.UNKNOWN;
    return new ConceptMatch(effective, effective != ordinary);
  }

  private static List<Integer> childPath(List<Integer> path, int index) {
    var child = new ArrayList<>(path);
    child.add(index);
    return child;
  }

  private static Status nodes(CoverPattern a, CoverPattern b, PatternSemantics semantics,
      Map<List<Integer>, String> bearers, List<Integer> path) {
    if (a.isConfiguration() != b.isConfiguration() || a.arguments().size() != b.arguments().size())
      return Status.UNKNOWN;
    var relation = relation(a, b, semantics, bearers.get(path)).relation();
    if (a.isConfiguration() && relation != PatternSemantics.Relation.EQUIVALENT) {
      if (relation == PatternSemantics.Relation.UNKNOWN || a.arguments().size() != 1
          || !semantics.sameUnaryArgumentContract(a.concept(), b.concept())) return Status.UNKNOWN;
    }
    Status result =
        switch (relation) {
          case EQUIVALENT -> Status.EQUIVALENT;
          case NARROWER -> Status.LEFT_REFINES_RIGHT;
          case BROADER -> Status.RIGHT_REFINES_LEFT;
          case UNKNOWN -> Status.UNKNOWN;
        };
    boolean coupled = hasRatios(a.arguments()) || hasRatios(b.arguments());
    for (int i = 0; i < a.arguments().size(); i++) {
      var child = nodes(a.arguments().get(i), b.arguments().get(i), semantics, bearers, childPath(path, i));
      // Abundance of a taxon does not entail the same abundance of its broader genus.
      if (child != Status.EQUIVALENT && coupled) return Status.UNKNOWN;
      result = merge(result, child);
    }
    return merge(result, abundance(a.arguments(), b.arguments()));
  }

  private static Status abundance(List<CoverPattern> a, List<CoverPattern> b) {
    if (a.stream()
        .map(CoverPattern::marks)
        .toList()
        .equals(b.stream().map(CoverPattern::marks).toList())) return Status.EQUIVALENT;
    // Even proportional counts may encode different uncertainty under a future fuzzy policy.
    if (a.stream().allMatch(n -> n.marks() == 0) && hasRatios(b)) return Status.RIGHT_REFINES_LEFT;
    if (b.stream().allMatch(n -> n.marks() == 0) && hasRatios(a)) return Status.LEFT_REFINES_RIGHT;
    return Status.UNKNOWN;
  }

  private static boolean hasRatios(List<CoverPattern> nodes) {
    return nodes.stream().filter(n -> n.marks() > 0).limit(2).count() == 2;
  }

  private static Status merge(Status a, Status b) {
    if (a == b || b == Status.EQUIVALENT) return a;
    if (a == Status.EQUIVALENT) return b;
    return Status.UNKNOWN;
  }
}
