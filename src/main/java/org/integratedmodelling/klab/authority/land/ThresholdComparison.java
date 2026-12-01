package org.integratedmodelling.klab.authority.land;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import static org.integratedmodelling.klab.authority.land.PatternRule.*;

/** Aligned absolute measurements on the classified patch. Candidate cores keep their published bounds. */
final class ThresholdComparison {
  record Pair(Constraint left, Constraint right, BigDecimal halfWidth) {
    private BigDecimal slack(ExactFraction alpha) {
      return halfWidth.multiply(BigDecimal.ONE.subtract(alpha.decimal()));
    }

    boolean overlaps(ExactFraction alpha) {
      BigDecimal slack = slack(alpha);
      return !separated(left, right, slack) && !separated(right, left, slack);
    }

    private static boolean separated(Constraint a, Constraint b, BigDecimal slack) {
      if (a.maximum() == null || b.minimum() == null) return false;
      int order = a.maximum().add(slack).compareTo(b.minimum().subtract(slack));
      return order < 0 || order == 0 && slack.signum() == 0 && !(a.maximumInclusive() && b.minimumInclusive());
    }

    boolean coreFits(Constraint candidate, Constraint target, ExactFraction alpha) {
      BigDecimal slack = slack(alpha);
      boolean expanded = slack.signum() > 0;
      return (target.minimum() == null || RuleComparison.lower(candidate.minimum(), candidate.minimumInclusive(),
              target.minimum().subtract(slack), expanded || target.minimumInclusive()))
          && (target.maximum() == null || RuleComparison.upper(candidate.maximum(), candidate.maximumInclusive(),
              target.maximum().add(slack), expanded || target.maximumInclusive()));
    }
  }

  private record Measurement(String observable, String unit, Support support) {}
  private final List<Pair> pairs = new ArrayList<>();
  // Only these two occurrences may delegate their bounds; identical criteria in an ANY remain exact.
  private final Map<Constraint, Constraint> partners = new IdentityHashMap<>();

  List<Pair> pairs() { return pairs; }
  boolean aligned(Constraint a, Constraint b) { return partners.get(a) == b; }

  ThresholdComparison(PatternRule left, PatternRule right, RuleValidation leftProof,
      RuleValidation rightProof, MediationPolicy policy) {
    if (policy.thresholdTolerances().isEmpty() || left == null || !leftProof.ready() || !rightProof.ready()
        || !left.participants().equals(right.participants()) || !left.profiles().equals(right.profiles())) return;
    for (var patch : left.participants()) {
      if (!patch.path().isEmpty() || patch.bearer() == null) continue;
      var first = measurements(left.criteria(), patch.id());
      var second = measurements(right.criteria(), patch.id());
      first.forEach((key, constraints) -> {
        var tolerance = policy.thresholdTolerances().get(leftProof.dependencies().get(key.observable()));
        var other = second.getOrDefault(key, List.of());
        if (tolerance == null || !key.unit().equals(tolerance.unit()) || constraints.size() != 1 || other.size() != 1) return;
        var a = constraints.getFirst();
        var b = other.getFirst();
        pairs.add(new Pair(a, b, tolerance.halfWidth()));
        partners.put(a, b);
        partners.put(b, a);
      });
    }
  }

  private static Map<Measurement,List<Constraint>> measurements(Clause criteria, String patch) {
    var result = new LinkedHashMap<Measurement,List<Constraint>>();
    for (var fact : RuleComparison.requiredFacts(criteria, patch))
      if (fact instanceof Constraint c)
        result.computeIfAbsent(new Measurement(c.observable(), c.unit(), c.support()), k -> new ArrayList<>()).add(c);
    return result;
  }
}
