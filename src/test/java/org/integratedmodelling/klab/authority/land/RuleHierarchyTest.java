package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.PatternRule.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.Test;

/** Source links are independent assertions. RULES must support each with a strict rule proof. */
class RuleHierarchyTest {
  private static final String CATALOG = "fraction_hierarchy";
  private static final String DEPENDENCIES = "land_dependencies_v1";

  // Two explicit fraction inclusions. This host cannot establish a direct link between the ends.
  private static final RuleSemantics HOST = new RuleSemantics() {
    public String worldview() { return "test"; }
    public String validate(String reference, Role role) { return reference; }
    public String validateTyped(String reference, String type) { return reference; }
    public String validateObservable(String expression) { return expression; }
    public boolean validateObservableBinding(String observable, String bearer, String unit) {
      return "land:CoverPatch".equals(bearer) && "1".equals(unit);
    }
    public boolean validateAttribution(String bearer, List<String> predicates) { return true; }
    public boolean isConcreteBearer(String bearer) { return "land:CoverPatch".equals(bearer); }
    public boolean isAreaFractionSubset(String subset, String superset) {
      return subset.equals("test:Tree") && superset.equals("test:Woody")
          || subset.equals("test:Woody") && superset.equals("test:Vegetated");
    }
  };

  private static PatternCatalog.Entry entry(String code, String fraction, String minimum, String... parents) {
    var constraint = new Constraint("patch", "test:" + fraction, "1", new BigDecimal(minimum),
        true, null, false, new Support("reference-patch", "reference-year", "area-fraction"));
    var rule = new PatternRule(2, "land:ArealCoverage(land:Vegetation)",
        List.of(new Participant("patch", List.of(), "land:CoverPatch")), List.of(), constraint,
        new Provenance("urn:test", code, "Synthetic fraction threshold"));
    return new PatternCatalog.Entry(code, code, null, code, null, List.of(), rule,
        PatternCatalog.EntryVerification.UNVERIFIED, PatternCatalog.DefinitionReview.DRAFT,
        List.of(), List.of(parents));
  }

  private static PatternCatalog catalog(PatternCatalog.Entry... entries) {
    return new PatternCatalog(CATALOG, PatternCatalog.Domain.LULC, "v1", URI.create("urn:test"), List.of(entries));
  }

  private static Authority.ConfigurationRequest request(Map<String, String> edits) {
    return new Authority.ConfigurationRequest("test", "LAND", "land:LandCover", Map.of(
        "urn", LandAuthority.URN, "mode", "RULES", "domain", "LULC", "catalogs", List.of(CATALOG),
        "coverageComparison", "COMPLETE", "repositoryEntryDefinitions", Map.of(CATALOG, edits)));
  }

  @Test void registrationDoesNotSelectTheDependencyCatalog() {
    try (var provider = new LandAuthority()) {
      provider.bindWorldview(HOST);
      var catalog = provider.getCatalogs().get(DEPENDENCIES);
      assertTrue(catalog.entries().stream().allMatch(e -> e.rule() != null));
      assertTrue(catalog.entries().stream().anyMatch(e -> !e.classParents().isEmpty()));
      var empty = provider.configure(new Authority.ConfigurationRequest("test", "LAND", "land:LandCover",
          Map.of("urn", LandAuthority.URN, "mode", "RULES", "domain", "LULC")));
      assertTrue(provider.getCodelists(empty).isEmpty());
      var selection = new Authority.ConfigurationRequest("test", "LAND", "land:LandCover",
          Map.of("urn", LandAuthority.URN, "mode", "RULES", "domain", "LULC", "catalogs", List.of(DEPENDENCIES)));
      var pending = provider.prepareConfiguration(selection);
      var list = provider.getCodelists(pending).get(DEPENDENCIES);
      for (var entry : catalog.entries()) {
        assertEquals(entry.definitionCode(), list.value(entry.alias()));
        var id = catalog.identityCode(entry);
        assertEquals(Authority.DistanceStatus.UNKNOWN, provider.semanticDistance(pending, id, id).status());
      }
    }
  }

  @Test void publishedOverridesAndInteractiveEditsMustPreserveTheHierarchy() {
    var broad = entry("Broad", "Vegetated", "0.1");
    var dense = entry("Dense", "Vegetated", "0.5", "Broad");
    var closed = entry("Closed", "Vegetated", "0.8", "Dense");
    var catalog = catalog(broad, dense, closed);
    try (var provider = new LandAuthority()) {
      provider.bindWorldview(HOST);
      provider.registerCatalog(catalog);
      var binding = provider.configure(request(Map.of()));
      var target = catalog.identityCode(broad);
      var source = catalog.identityCode(closed);
      assertTrue(provider.semanticDistance(binding, target, source).distance() > 0);
      assertNotEquals(Authority.DistanceStatus.COMPATIBLE,
          provider.semanticDistance(binding, source, target).status());
      for (var replacement : List.of(entry("Other", "Vegetated", "0.1"), entry("Other", "Vegetated", "0.4"))) {
        var json = CatalogRuleEditor.json(replacement.rule());
        assertThrows(IllegalArgumentException.class,
            () -> provider.validateCodelistEntry(binding, CATALOG, source, json));
        assertThrows(IllegalArgumentException.class, () -> provider.configure(request(Map.of(source, json))));
      }
      var valid = CatalogRuleEditor.json(entry("Other", "Vegetated", "0.9").rule());
      assertEquals(valid, provider.validateCodelistEntry(binding, CATALOG, source, valid));
      var revised = provider.configure(request(Map.of(source, valid)));
      assertNotEquals(provider.getCodelists(binding).get(CATALOG).value("Closed"),
          provider.getCodelists(revised).get(CATALOG).value("Closed"));
    }
  }

  @Test void directProofsAloneCannotJustifyATransitiveAlias() {
    var broad = entry("Broad", "Vegetated", "0.1");
    var woody = entry("Woody", "Woody", "0.5", "Broad");
    var trees = entry("Trees", "Tree", "0.8", "Woody");
    assertEquals(PatternComparison.Status.RIGHT_REFINES_LEFT,
        RuleComparison.compareComplete(broad.rule(), woody.rule(), HOST).status());
    assertEquals(PatternComparison.Status.RIGHT_REFINES_LEFT,
        RuleComparison.compareComplete(woody.rule(), trees.rule(), HOST).status());
    try (var provider = new LandAuthority()) {
      provider.bindWorldview(HOST);
      provider.registerCatalog(catalog(broad, woody, trees));
      var failure = assertThrows(IllegalArgumentException.class, () -> provider.configure(request(Map.of())));
      assertTrue(failure.getMessage().contains("Trees must strictly refine Broad"), failure.getMessage());
    }
  }
}
