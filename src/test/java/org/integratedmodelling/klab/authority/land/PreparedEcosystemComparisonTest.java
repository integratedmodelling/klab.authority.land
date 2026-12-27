package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;
import static org.integratedmodelling.klab.authority.land.PatternRule.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class PreparedEcosystemComparisonTest {
  private static final Support WINDOW = new Support("patch", "year", "patch-character");
  private static Qualification finding(String name, boolean present) {
    return new Qualification("habitat", PredicateType.ATTRIBUTE, name, present, WINDOW);
  }

  private static RuleComparison.Prepared prepare(String composition, Clause criteria) {
    var rule = new PatternRule(2, composition,
        List.of(new Participant("habitat", List.of(), "ecology:HabitatPatch")), List.of(),
        criteria, new Provenance("urn:test", "habitat", "Test findings"));
    return RuleComparison.Prepared.decode(PatternRuleYaml.canonical(rule));
  }

  @Test void preparedAndGeneralComparisonsGiveIdenticalProofsInBothDirections() {
    var semantics = new PatternSemantics() {
      public String worldview() { return "test"; }
      public String validate(String reference, Role role) { return reference; }
      public boolean impliesAttributedPredicate(String asserted, String required, String bearer) {
        return "ecology:HabitatPatch".equals(bearer) && "test:Marsh".equals(asserted) && "test:Wet".equals(required);
      }
    };
    String footprint = "earth:ArealCoverage(earth:FootprintComponent)";
    var wet = finding("test:Wet", true);
    var marsh = finding("test:Marsh", true);
    var coastal = finding("test:Coastal", true);
    var rules = List.of(prepare(footprint, wet), prepare(footprint, marsh),
        prepare(footprint, new Group(Logic.ALL, 0, List.of(marsh, coastal))),
        prepare(footprint, new Group(Logic.ANY, 0, List.of(marsh, coastal))),
        prepare(footprint, finding("test:Wet", false)),
        prepare("land:ArealCoverage(land:Herb)", wet));
    assertTrue(rules.get(2).positive());
    assertFalse(rules.get(3).positive());
    assertFalse(rules.get(4).positive());
    for (var a : rules) for (var b : rules) {
      assertEquals(RuleComparison.compareCanonical(a.rule(), b.rule(), semantics, (x, y) -> false, false),
          RuleComparison.compareOpen(a, b, semantics));
      assertEquals(RuleComparison.compareComplete(a.rule(), b.rule(), semantics, false),
          RuleComparison.compareCanonicalComplete(a.rule(), b.rule(), semantics, false));
    }
  }
}
