package org.integratedmodelling.klab.authority.land;

import java.math.BigDecimal;
import java.util.*;
import static org.integratedmodelling.klab.authority.land.PatternRule.*;

/**
 * Crisp, three-valued reference evaluator. Hosts supply scoped evidence; this does not discover
 * data.
 */
public record RuleEvaluation(Truth truth, List<Step> explanation) {
  public enum Truth {
    TRUE,
    FALSE,
    UNKNOWN
  }

  public record Step(Clause criterion, Truth truth, boolean advisory, String reason) {}

  public record Finding(Truth present, boolean complete) {
    public Finding {
      Objects.requireNonNull(present);
    }

    public static Finding unknown() {
      return new Finding(Truth.UNKNOWN, false);
    }
  }

  public record NumericObservation(BigDecimal value, String unit, Support support) {
    public NumericObservation {
      Objects.requireNonNull(value);
      text(unit);
      Objects.requireNonNull(support);
    }
  }

  /** Half-open elapsed offsets. The measurement holds throughout the interval. */
  public record TimeSlice(BigDecimal start, BigDecimal end, NumericObservation measurement) {
    public TimeSlice {
      if (start.signum() < 0 || end.compareTo(start) <= 0)
        throw new IllegalArgumentException("Expected an increasing nonnegative time interval");
      Objects.requireNonNull(measurement);
    }
  }

  /** Sorted, nonoverlapping observations in one window. Gaps are unobserved time. */
  public record TimeSeries(BigDecimal length, String unit, Support support, List<TimeSlice> slices) {
    public TimeSeries {
      if (length.signum() <= 0) throw new IllegalArgumentException("Expected positive window length");
      text(unit);
      Objects.requireNonNull(support);
      slices = List.copyOf(slices);
      BigDecimal previous = BigDecimal.ZERO;
      for (var slice : slices) {
        if (slice.start().compareTo(previous) < 0 || slice.end().compareTo(length) > 0)
          throw new IllegalArgumentException("Overlapping, unordered or out-of-window measurements");
        previous = slice.end();
      }
    }
  }

  /** Evidence must concern the supplied rule, participant occurrence and exact stated support. */
  public interface Evidence {
    default Truth composition(PatternRule rule) {
      return Truth.UNKNOWN;
    }

    default Finding finding(PatternRule rule, Clause criterion) {
      return Finding.unknown();
    }

    default Optional<NumericObservation> measurement(PatternRule rule, Constraint criterion) {
      return Optional.empty();
    }

    default Optional<TimeSeries> series(PatternRule rule, DurationWhere criterion) {
      return Optional.empty();
    }
  }

  public RuleEvaluation {
    explanation = List.copyOf(explanation);
  }

  public static RuleEvaluation evaluate(PatternRule rule, Evidence evidence) {
    Objects.requireNonNull(evidence);
    var steps = new ArrayList<Step>();
    Truth criteria = evaluate(rule, rule.criteria(), evidence, steps, false);
    Truth composition = Objects.requireNonNull(evidence.composition(rule));
    Truth result = all(List.of(composition, criteria));
    steps.add(
        new Step(
            null,
            composition,
            false,
            "Composition evidence (including declared arrangement/profile interpretation)"));
    return new RuleEvaluation(result, steps);
  }

  private static Truth evaluate(
      PatternRule rule, Clause c, Evidence e, List<Step> steps, boolean advisory) {
    Truth result;
    String reason;
    if (c instanceof Typical t) {
      evaluate(rule, t.criterion(), e, steps, true);
      steps.add(
          new Step(
              c, Truth.TRUE, true, "Typical description does not decide membership: " + t.note()));
      return Truth.TRUE;
    }
    if (c instanceof Group g) {
      var values = g.children().stream().map(n -> evaluate(rule, n, e, steps, advisory)).toList();
      long yes = values.stream().filter(v -> v == Truth.TRUE).count();
      long unknown = values.stream().filter(v -> v == Truth.UNKNOWN).count();
      int required =
          g.operator() == Logic.ALL ? values.size() : g.operator() == Logic.ANY ? 1 : g.minimum();
      result =
          yes >= required ? Truth.TRUE : yes + unknown < required ? Truth.FALSE : Truth.UNKNOWN;
      reason = "Logical " + g.operator() + ": " + yes + " true, " + unknown + " unknown";
    } else if (c instanceof DurationWhere d) {
      result = e.series(rule, d).map(series -> duration(d, series)).orElse(Truth.UNKNOWN);
      reason = "Elapsed time satisfying the scoped measurement; gaps have unknown membership";
    } else if (c instanceof Constraint q) {
      result = e.measurement(rule, q).map(v -> measured(q, v)).orElse(Truth.UNKNOWN);
      reason = result == Truth.UNKNOWN ? "Missing measurement or unmatched unit/support"
          : "Exact decimal interval comparison in " + q.unit();
    } else {
      Finding f = Objects.requireNonNull(e.finding(rule, c));
      boolean expected =
          c instanceof Qualification q ? q.present() : !(c instanceof Occurrent o) || o.present();
      Truth present = f.present() == Truth.FALSE && !f.complete() ? Truth.UNKNOWN : f.present();
      result =
          expected || present == Truth.UNKNOWN
              ? present
              : present == Truth.TRUE ? Truth.FALSE : Truth.TRUE;
      reason = "Scoped evidence; a negative finding requires complete coverage";
    }
    steps.add(new Step(c, result, advisory, reason));
    return result;
  }

  private static Truth measured(Constraint q, NumericObservation v) {
    if (!v.unit().equals(q.unit()) || !v.support().equals(q.support())) return Truth.UNKNOWN;
    boolean lower = q.minimum() == null || above(v.value(), q.minimum(), q.minimumInclusive());
    boolean upper = q.maximum() == null || above(q.maximum(), v.value(), q.maximumInclusive());
    return lower && upper ? Truth.TRUE : Truth.FALSE;
  }

  private static boolean above(BigDecimal value, BigDecimal bound, boolean inclusive) {
    return inclusive ? value.compareTo(bound) >= 0 : value.compareTo(bound) > 0;
  }

  private static Truth duration(DurationWhere d, TimeSeries series) {
    if (!d.unit().equals(series.unit()) || !d.support().equals(series.support())
        || d.windowLength().compareTo(series.length()) != 0) return Truth.UNKNOWN;
    BigDecimal certain = BigDecimal.ZERO, possible = series.length();
    for (var slice : series.slices()) {
      var elapsed = slice.end().subtract(slice.start());
      switch (measured(d.condition(), slice.measurement())) {
        case TRUE -> certain = certain.add(elapsed);
        case FALSE -> possible = possible.subtract(elapsed);
        case UNKNOWN -> { }
      }
    }
    if (above(certain, d.minimum(), d.minimumInclusive())) return Truth.TRUE;
    return above(possible, d.minimum(), d.minimumInclusive()) ? Truth.UNKNOWN : Truth.FALSE;
  }

  private static Truth all(List<Truth> values) {
    return values.contains(Truth.FALSE)
        ? Truth.FALSE
        : values.contains(Truth.UNKNOWN) ? Truth.UNKNOWN : Truth.TRUE;
  }
}
