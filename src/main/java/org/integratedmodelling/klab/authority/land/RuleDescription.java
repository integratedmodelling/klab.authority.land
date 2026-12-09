package org.integratedmodelling.klab.authority.land;

import java.util.ArrayList;
import java.util.Map;
import java.util.stream.Collectors;

/** Human-facing interpretation used in authority documentation and Explorer tooltips. */
final class RuleDescription {
  private RuleDescription() {}

  static String describe(PatternRule rule) {
    return describeCover(rule.composition()) + "\n\n" + codeBlock("Criteria", criteria(rule));
  }

  static String describeCover(String expression) {
    return codeBlock("Cover pattern", formatCover(expression));
  }

  static String formatCover(String expression) {
    try {
      return formatCover(PatternParser.parse(expression), "");
    } catch (IllegalArgumentException invalidDraft) {
      // Draft catalog entries may contain expressions that are not yet valid patterns.
      return expression;
    }
  }

  private static String formatCover(CoverPattern pattern, String indent) {
    String head = "+".repeat(pattern.marks()) + pattern.concept();
    if (!pattern.isConfiguration()) return head;
    String childIndent = indent + "  ";
    return head + pattern.arguments().stream()
        .map(child -> childIndent + formatCover(child, childIndent))
        .collect(Collectors.joining(",\n", "(\n", "\n" + indent + ")"));
  }

  private static String codeBlock(String label, String text) {
    return "**" + label + "**\n\n```\n" + text + "\n```";
  }

  static String name(String reference) {
    return reference.substring(reference.lastIndexOf(':') + 1).replace('_', ' ')
        .replaceAll("([a-z0-9])([A-Z])", "$1 $2");
  }

  static String criterion(PatternRule.Clause clause, Map<String, String> bearers) {
    return criterion(clause, bearers, "", false);
  }

  static String criteria(PatternRule rule) {
    return criteria(rule.criteria(), rule.explicitBearers());
  }

  static String criteria(PatternRule.Clause clause, Map<String, String> bearers) {
    return criterion(clause, bearers, "", true);
  }

  private static String criterion(
      PatternRule.Clause clause, Map<String, String> bearers, String indent, boolean multiline) {
    return switch (clause) {
      case PatternRule.Qualification q -> bearers.getOrDefault(q.participant(), q.participant())
          + (q.present() ? " has " : " lacks ") + q.predicate();
      case PatternRule.Constraint c -> {
        var limits = new ArrayList<String>(2);
        if (c.minimum() != null) limits.add((c.minimumInclusive() ? "at least " : "greater than ") + c.minimum().toPlainString());
        if (c.maximum() != null) limits.add((c.maximumInclusive() ? "at most " : "less than ") + c.maximum().toPlainString());
        yield c.observable() + " of " + bearers.getOrDefault(c.participant(), c.participant())
            + " is " + String.join(" and ", limits)
            + (c.unit().equals("1") ? "" : " " + c.unit());
      }
      case PatternRule.DurationWhere d -> "(" + criterion(d.condition(), bearers) + ") for "
          + (d.minimumInclusive() ? "at least " : "more than ") + d.minimum().toPlainString() + " " + d.unit()
          + " in a window of " + d.windowLength().toPlainString() + " " + d.unit();
      case PatternRule.Occurrent o -> o.concept() + (o.present() ? " occurs for " : " is absent for ")
          + bearers.getOrDefault(o.participant(), o.participant());
      case PatternRule.Relationship r -> bearers.getOrDefault(r.source(), r.source()) + " "
          + r.relation() + " " + bearers.getOrDefault(r.target(), r.target());
      case PatternRule.Typical t -> {
        String childIndent = indent + "  ";
        yield (multiline
            ? "typically (\n" + childIndent + criterion(t.criterion(), bearers, childIndent, true) + "\n" + indent + ")"
            : "typically (" + criterion(t.criterion(), bearers) + ")") + " — " + t.note();
      }
      case PatternRule.Group group -> {
        String quantifier = switch (group.operator()) {
          case ALL -> "all of";
          case ANY -> "any of";
          case AT_LEAST -> "at least " + group.minimum() + " of";
        };
        String childIndent = multiline ? indent + "  " : "";
        yield group.children().stream()
            .map(child -> childIndent + criterion(child, bearers, childIndent, multiline))
            .collect(Collectors.joining(
                multiline ? ",\n" : ", ",
                quantifier + (multiline ? " (\n" : " ("),
                multiline ? "\n" + indent + ")" : ")"));
      }
    };
  }
}
