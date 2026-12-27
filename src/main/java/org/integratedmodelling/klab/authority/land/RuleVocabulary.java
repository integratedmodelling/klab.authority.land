package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.PatternRule.*;

import java.util.*;
import java.util.stream.Collectors;

/** Usable examples from this view only. Validation still checks the chosen participant and support. */
final class RuleVocabulary {
  // Retain the declared Clause type so Jackson emits the same "kind" as a complete rule.
  private record Criterion(String kind, String type, String reference, String label,
      String unit, boolean deniable, Clause template) {}
  private record Composition(String kind, String type, String reference, String label,
      Map<String, Object> template) {}

  private final Map<String, Object> choices = new TreeMap<>();
  private final PatternSemantics semantics;

  RuleVocabulary(PatternSemantics semantics) {
    this.semantics = semantics;
  }

  Collection<Object> choices() { return choices.values(); }

  void add(PatternRule rule) {
    if (rule == null) return;
    choices.computeIfAbsent("composition:" + rule.composition(), key ->
        new Composition("composition", "CONFIGURATION", rule.composition(),
            label(PatternParser.parse(rule.composition())),
            Map.of("composition", rule.composition(), "participants", rule.participants(), "profiles", rule.profiles())));
    add(rule.criteria());
  }

  private void add(Clause clause) {
    switch (clause) {
      case Group g -> g.children().forEach(this::add);
      case Typical t -> add(t.criterion());
      case Qualification q -> {
        String key = "qualification:" + q.type() + ":" + q.predicate();
        choices.computeIfAbsent(key, k -> new Criterion("qualification", q.type().name(),
            q.predicate(), label(q.predicate()), null,
            q.type() == PredicateType.ATTRIBUTE && deniable(q.predicate()),
            new Qualification(q.participant(), q.type(), q.predicate(), true, q.support())));
      }
      case Constraint c -> add("constraint", "QUALITY", c.observable(), c.unit(), c);
      case DurationWhere d -> add("durationWhere", "DURATION", d.condition().observable(), d.unit(), d);
      case Relationship r -> add("relationship", r.type().name(), r.relation(), null, r);
      case Occurrent o -> add("occurrent", o.type().name(), o.concept(), null, o);
    }
  }

  private void add(String kind, String type, String reference, String unit, Clause clause) {
    choices.putIfAbsent(kind + ":" + type + ":" + reference + ":" + unit,
        new Criterion(kind, type, reference, label(reference), unit, false, clause));
  }

  private boolean deniable(String attribute) {
    if (semantics instanceof ReasonerPatternSemantics adapter) return adapter.deniable(attribute);
    return semantics instanceof RuleSemantics s && s.negatedAttribute(attribute) != null;
  }

  private static String label(CoverPattern pattern) {
    String name = label(pattern.concept());
    if (!pattern.isConfiguration()) return name;
    return name + pattern.arguments().stream().map(RuleVocabulary::label).collect(Collectors.joining(", ", " (", ")"));
  }

  private static String label(String reference) {
    return reference.substring(reference.lastIndexOf(':') + 1).replaceAll("(?<=[a-z0-9])(?=[A-Z])", " ");
  }
}
