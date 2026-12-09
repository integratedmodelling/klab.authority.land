package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.PatternRule.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * An accepted worldview's selection of advisory numerical statements. Default is native
 * requirements. Policy affects comparison, never class membership, identity or source rules.
 */
record QuantitativeComparisonPolicy(String version, List<Selector> advisory) {
  static final String PARAMETER = "quantitativeComparison";
  static final String VERSION = "advisory-criteria-1";
  static final QuantitativeComparisonPolicy NATIVE = new QuantitativeComparisonPolicy(VERSION, List.of());
  private static final ObjectMapper FINGERPRINT_JSON = new ObjectMapper();
  private static final String NOTE = "Advisory for LAND comparison by accepted worldview policy";

  QuantitativeComparisonPolicy {
    if (!VERSION.equals(version)) throw new IllegalArgumentException("Expected " + PARAMETER + ".version: " + VERSION);
    advisory = advisory.stream().sorted(Comparator.comparing(Selector::label)).toList();
    if (advisory.size() > 64 || new HashSet<>(advisory).size() != advisory.size())
      throw new IllegalArgumentException(PARAMETER + ".advisory requires at most 64 distinct selectors");
  }

  record DurationSupport(String unit, BigDecimal windowLength, Support support) {
    DurationSupport {
      text(unit);
      windowLength = windowLength.stripTrailingZeros();
      if (!Set.of("s", "d", "month").contains(unit) || windowLength.signum() <= 0)
        throw new IllegalArgumentException("Invalid advisory duration unit or window");
    }
  }

  record Selector(String observable, String unit, Support support, DurationSupport duration) {
    Selector {
      text(observable);
      text(unit);
    }

    boolean matches(Clause clause) {
      if (duration == null) return clause instanceof Constraint c && matchesMeasurement(c);
      return clause instanceof DurationWhere d
          && duration.unit().equals(d.unit()) && duration.windowLength().compareTo(d.windowLength()) == 0
          && duration.support().equals(d.support()) && matchesMeasurement(d.condition());
    }

    private boolean matchesMeasurement(Constraint c) {
      return observable.equals(c.observable()) && unit.equals(c.unit()) && support.equals(c.support());
    }

    String label() {
      return observable + " [" + unit + "] on " + support
          + (duration == null ? "" : " within " + duration.windowLength() + " " + duration.unit() + " on " + duration.support());
    }
  }

  record Projection(PatternRule rule, List<String> advisoryReasons) {
    Projection { advisoryReasons = List.copyOf(advisoryReasons); }
  }

  static QuantitativeComparisonPolicy configured(Map<String, Object> parameters) {
    if (!parameters.containsKey(PARAMETER)) return NATIVE;
    var doc = fields(parameters.get(PARAMETER), Set.of("version", "advisory"), Set.of());
    if (!(doc.get("advisory") instanceof List<?> entries) || entries.size() > 64)
      throw new IllegalArgumentException(PARAMETER + ".advisory must be a list of at most 64 selectors");
    var selectors = new ArrayList<Selector>();
    for (Object value : entries) {
      var m = fields(value, Set.of("observable", "unit", "support"), Set.of("duration"));
      DurationSupport duration = null;
      if (m.containsKey("duration")) {
        var d = fields(m.get("duration"), Set.of("unit", "windowLength", "support"), Set.of());
        try {
          duration = new DurationSupport(string(d.get("unit")),
              new BigDecimal(d.get("windowLength").toString()), support(d.get("support")));
        } catch (NumberFormatException e) {
          throw new IllegalArgumentException("Expected a decimal duration windowLength", e);
        }
      }
      selectors.add(new Selector(string(m.get("observable")), string(m.get("unit")), support(m.get("support")), duration));
    }
    return new QuantitativeComparisonPolicy(string(doc.get("version")), selectors);
  }

  private static Support support(Object value) {
    var m = fields(value, Set.of("space", "time", "aggregation"), Set.of());
    return new Support(string(m.get("space")), string(m.get("time")), string(m.get("aggregation")));
  }

  private static Map<?, ?> fields(Object value, Set<String> required, Set<String> optional) {
    if (!(value instanceof Map<?, ?> m) || !m.keySet().containsAll(required)
        || m.entrySet().stream().anyMatch(e -> e.getValue() == null
            || !required.contains(e.getKey()) && !optional.contains(e.getKey())))
      throw new IllegalArgumentException(PARAMETER + " expects " + required + " (optional " + optional + ")");
    return m;
  }

  private static String string(Object value) {
    if (!(value instanceof String text)) throw new IllegalArgumentException(PARAMETER + " requires text fields");
    PatternRule.text(text);
    return text;
  }

  boolean active() { return !advisory.isEmpty(); }

  String fingerprint() {
    try {
      return UUID.nameUUIDFromBytes(FINGERPRINT_JSON.writeValueAsBytes(this)).toString();
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Cannot fingerprint quantitative comparison policy", e);
    }
  }

  record Pair(Projection left, Projection right) {}
  private record Extent(String space, String time) {}

  Pair project(PatternRule left, PatternRule right) {
    if (active()) {
      var support = rootExtents(left);
      if (!support.isEmpty() && support.equals(rootExtents(right)))
        return new Pair(project(left), project(right));
    }
    return new Pair(new Projection(left, List.of()), new Projection(right, List.of()));
  }

  private static Set<Extent> rootExtents(PatternRule rule) {
    var roots = rule.participants().stream().filter(p -> p.path().isEmpty() && p.bearer() != null)
        .map(Participant::id).toList();
    var extents = new HashSet<Extent>();
    extents(rule.criteria(), roots, extents);
    return extents;
  }

  private static void extents(Clause clause, List<String> roots, Set<Extent> into) {
    switch (clause) {
      case Group g -> g.children().forEach(c -> extents(c, roots, into));
      case Constraint c -> addExtent(c.participant(), c.support(), roots, into);
      case Qualification q -> addExtent(q.participant(), q.support(), roots, into);
      case Occurrent o -> addExtent(o.participant(), o.support(), roots, into);
      case Relationship r -> {
        addExtent(r.source(), r.support(), roots, into);
        addExtent(r.target(), r.support(), roots, into);
      }
      case DurationWhere d -> {
        addExtent(d.condition().participant(), d.support(), roots, into);
        extents(d.condition(), roots, into);
      }
      case Typical ignored -> { }
    }
  }

  private static void addExtent(String participant, Support support, List<String> roots, Set<Extent> into) {
    if (roots.contains(participant)) into.add(new Extent(support.space(), support.time()));
  }

  Projection project(PatternRule rule) {
    if (!active()) return new Projection(rule, List.of());
    var reasons = new ArrayList<String>();
    var rootBearers = new HashMap<String, String>();
    for (var participant : rule.participants()) {
      if (participant.path().isEmpty() && participant.bearer() != null)
        rootBearers.put(participant.id(), participant.bearer());
    }
    var criterion = required(rule.criteria(), reasons, rootBearers);
    return new Projection(criterion.equals(rule.criteria()) ? rule : new PatternRule(
        rule.schemaVersion(), rule.composition(), rule.participants(), rule.profiles(), criterion, rule.provenance()), reasons);
  }

  private Clause required(Clause clause, List<String> reasons, Map<String, String> rootBearers) {
    if (clause instanceof Group g && g.operator() == Logic.ALL) {
      var children = new ArrayList<Clause>();
      Typical neutral = null;
      for (var child : g.children()) {
        var effective = required(child, reasons, rootBearers);
        if (!effective.equals(child) && effective instanceof Typical t) neutral = t;
        else children.add(effective);
      }
      if (children.isEmpty()) return neutral;
      if (children.equals(g.children())) return clause;
      if (children.size() == 1) return children.getFirst();
      return new Group(g.operator(), g.minimum(), children.stream().distinct().toList());
    }
    // Dropping a leaf of ANY or AT_LEAST would change the authored alternatives, not simply
    // lower its importance; no recursion into those clauses (or pre-existing Typical clauses).
    String participant = clause instanceof Constraint c ? c.participant()
        : clause instanceof DurationWhere d ? d.condition().participant() : null;
    if (participant == null || !rootBearers.containsKey(participant)) return clause;
    for (var selector : advisory) if (selector.matches(clause)) {
      reasons.add(RuleDescription.criterion(clause, rootBearers) + " (" + selector.label() + ")");
      return new Typical(clause, NOTE);
    }
    return clause;
  }
}
