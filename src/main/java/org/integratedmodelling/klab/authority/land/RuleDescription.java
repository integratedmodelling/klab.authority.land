package org.integratedmodelling.klab.authority.land;

import java.util.ArrayList;
import java.util.stream.Collectors;

/** Human-facing interpretation used in authority documentation and Explorer tooltips. */
final class RuleDescription {
  private RuleDescription() {}

  static String describe(PatternRule rule) {
    return "**Cover pattern**\n\n`" + rule.composition() + "`\n\n**Criteria**\n\n" + criterion(rule.criteria());
  }

  static String name(String reference) {
    return reference.substring(reference.lastIndexOf(':') + 1).replace('_', ' ')
        .replaceAll("([a-z0-9])([A-Z])", "$1 $2");
  }

  private static String criterion(PatternRule.Clause clause) {
    return switch (clause) {
      case PatternRule.Qualification q -> name(q.participant()) + (q.present() ? " has " : " lacks ") + name(q.predicate());
      case PatternRule.Constraint c -> {
        var limits = new ArrayList<String>(2);
        if (c.minimum() != null) limits.add((c.minimumInclusive() ? "at least " : "greater than ") + c.minimum().toPlainString());
        if (c.maximum() != null) limits.add((c.maximumInclusive() ? "at most " : "less than ") + c.maximum().toPlainString());
        yield name(c.observable()) + " of " + name(c.participant()) + " is " + String.join(" and ", limits)
            + (c.unit().equals("1") ? "" : " " + c.unit());
      }
      case PatternRule.DurationWhere d -> "(" + criterion(d.condition()) + ") for "
          + (d.minimumInclusive() ? "at least " : "more than ") + d.minimum().toPlainString() + " " + d.unit()
          + " in a window of " + d.windowLength().toPlainString() + " " + d.unit();
      case PatternRule.Occurrent o -> name(o.concept()) + (o.present() ? " occurs for " : " is absent for ") + name(o.participant());
      case PatternRule.Relationship r -> name(r.source()) + " " + name(r.relation()) + " " + name(r.target());
      case PatternRule.Typical t -> "typically (" + criterion(t.criterion()) + ") — " + t.note();
      case PatternRule.Group group -> {
        String quantifier = switch (group.operator()) {
          case ALL -> "all of";
          case ANY -> "any of";
          case AT_LEAST -> "at least " + group.minimum() + " of";
        };
        yield group.children().stream().map(RuleDescription::criterion).collect(Collectors.joining(", ", quantifier + " (", ")"));
      }
    };
  }
}
