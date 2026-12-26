package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CatalogRationalesTest {
  @Test void explanationFollowsTheDefinitionWhenAnEditionKeepsItsEntryIds() {
    var catalog = PatternCatalogYaml.loadClasspath("/catalogs/corine_2018_rules_v1.yaml");
    var port = catalog.entries().stream().filter(e -> e.sourceCode().equals("123")).findFirst().orElseThrow();
    var notes = CatalogRationales.load();
    var current = notes.match(catalog, port);
    assertTrue(current.contains("airfield"));

    // The published port definition required only the positive water transport finding.
    var rule = port.rule();
    var water = ((PatternRule.Group) rule.criteria()).children().stream()
        .filter(c -> c instanceof PatternRule.Qualification q && q.predicate().equals("land:WaterTransport"))
        .findFirst().orElseThrow();
    var original = new PatternRule(rule.schemaVersion(), rule.composition(), rule.participants(), rule.profiles(),
        water, new PatternRule.Provenance(rule.provenance().source(), "123", "Original port interpretation"));
    var published = CatalogRuleEditor.withRule(port, original);
    var previous = notes.match(catalog, published);
    assertNotNull(previous);
    assertFalse(previous.contains("airfield"));
    assertFalse(published.notes().contains(rule.provenance().note()));
    assertTrue(published.notes().contains(port.notes().getFirst()));

    // An override has no claim to a rationale reviewed for another source entry.
    var airport = catalog.entries().stream().filter(e -> e.sourceCode().equals("124")).findFirst().orElseThrow();
    assertNull(notes.match(catalog, CatalogRuleEditor.withRule(port, airport.rule())));
  }
}
