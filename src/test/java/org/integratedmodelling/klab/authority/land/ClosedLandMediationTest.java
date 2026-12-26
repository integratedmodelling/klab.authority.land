package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.PatternRule.*;
import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ClosedLandMediationTest {
  private static final String IGBP = "igbp_modis61_rules_v1";
  private static final String WC = "worldcover_2021_rules_v1";
  private final LandAuthority authority = new LandAuthority();
  private String closed, open, calibrated, tree;

  @BeforeAll void configure() throws Exception {
    try (var in = getClass().getResourceAsStream("/vocabularies/landcover.kwv")) {
      var vocabulary = LandCoverPrototypeTest.parseVocabulary(new String(in.readAllBytes(), StandardCharsets.UTF_8));
      authority.bindWorldview(vocabulary);
      var parameters = new HashMap<String, Object>(Map.of("urn", LandAuthority.URN, "domain", "LULC",
          "mode", "RULES", "catalogs", List.of(IGBP, WC), LandAuthority.COVERAGE_COMPARISON, "OPEN"));
      var request = new Authority.ConfigurationRequest(vocabulary.worldview(), "LAND", "land:LandCover", parameters);
      open = authority.configure(request);
      parameters.put(LandAuthority.COVERAGE_COMPARISON, "COMPLETE");
      closed = authority.configure(new Authority.ConfigurationRequest(
          request.worldview(), request.name(), request.rootIdentity(), parameters));
      parameters.put("mediation", Map.of("version", MediationPolicy.VERSION, "admission", "ALPHA_CUT",
          "admissionAlpha", "0.5", "thresholdTolerances", Map.of("land:TreeFraction",
              Map.of("unit", "1", "halfWidth", "0.02"))));
      calibrated = authority.configure(new Authority.ConfigurationRequest(
          request.worldview(), request.name(), request.rootIdentity(), parameters));
      tree = rule(WC, "10");
    }
  }

  @AfterAll void close() { authority.close(); }

  private String rule(String catalog, String code) {
    return authority.reconcile(closed, Map.of("catalog", catalog, "code", code)).getId();
  }

  @Test void onlyCompleteDefinitionsSupplyTheOmittedMangroveExclusion() {
    for (var code : List.of("1", "2", "3", "4")) {
      var forest = rule(IGBP, code);
      var match = authority.semanticDistance(closed, tree, forest);
      assertEquals(Authority.DistanceStatus.COMPATIBLE, match.status(), code);
      assertEquals(5, match.distance(), code);
      assertTrue(match.explanations().stream().anyMatch(reason ->
          reason.contains("Closed-world") && reason.contains("land:MangroveStand")), match::toString);
      assertEquals(Authority.Subsumption.SUBSUMES, authority.subsumption(closed, tree, forest));
      assertEquals(Authority.DistanceStatus.INCOMPATIBLE, authority.semanticDistance(closed, forest, tree).status());
      assertEquals(Authority.Subsumption.INCOMPATIBLE, authority.subsumption(closed, forest, tree));
      assertEquals(Authority.DistanceStatus.UNKNOWN, authority.semanticDistance(open, tree, forest).status());
      assertEquals(Authority.Subsumption.UNKNOWN, authority.subsumption(open, tree, forest));
      assertEquals(MediationResult.Status.DISABLED, authority.mediate(closed, tree, forest).status());
      var measured = authority.mediate(calibrated, tree, forest);
      assertEquals(MediationResult.Status.DEFINED, measured.status());
      assertTrue(measured.rightAdmittedForLeft());
    }
  }

  @Test void crosswalkingReportsTheAssumptionAndOnlyOutstandingRequirements() throws Exception {
    var json = new ObjectMapper();
    var data = new Authority.PreviewData("test", Map.of());
    for (var binding : List.of(open, closed)) {
      var descriptor = json.readTree(authority.preview(binding, "crosswalking", "{\"operation\":\"describe\"}", null, data));
      var query = json.createObjectNode().put("operation", "detail").put("basis", "binding")
          .put("revision", descriptor.required("revision").asText()).put("sourceCatalog", IGBP)
          .put("sourceCode", "2").put("targetCatalog", WC).put("targetCode", "10");
      var detail = json.readTree(authority.preview(binding, "crosswalking", query.toString(), null, data));
      var missing = detail.required("forwardUnproven");
      if (binding.equals(open)) {
        assertEquals("UNKNOWN", detail.at("/forward/status").asText());
        assertTrue(missing.toString().contains("land:MangroveStand"));
      } else {
        assertEquals("COMPATIBLE", detail.at("/forward/status").asText());
        assertTrue(detail.at("/forward/explanations").toString().contains("Closed-world"));
        assertTrue(missing.isEmpty(), missing::toString);
        assertFalse(detail.required("reverseUnproven").isEmpty());
      }
    }
  }

  // Keep the WC 10 composition fixed to isolate the exclusion from any structural mismatch.
  private String treePatch(String minimum, boolean mangrove) {
    var template = PatternRuleYaml.decode(tree);
    var fraction = new Constraint(template.participants().getFirst().id(), "land:TreeFraction", "1", new BigDecimal(minimum), true,
        null, false, new Support("reference-patch", "reference-year", "area-fraction"));
    // WC 95 supplies both the positive mangrove finding and an unrelated coastal qualification.
    Clause criteria = mangrove ? new Group(Logic.ALL, 0,
        List.of(fraction, PatternRuleYaml.decode(rule(WC, "95")).criteria())) : fraction;
    return PatternRuleYaml.canonical(new PatternRule(2, template.composition(), template.participants(),
        template.profiles(), criteria, template.provenance()));
  }

  @Test void anExplicitMangroveFindingVetoesTheMatchEvenWithOtherSiblings() {
    var mangrove = treePatch("0.6", true);
    for (var binding : List.of(open, closed, calibrated)) {
      assertEquals(PatternComparison.Status.DISJOINT, authority.compareIdentities(binding, tree, mangrove).status());
      assertEquals(Authority.DistanceStatus.INCOMPATIBLE, authority.semanticDistance(binding, tree, mangrove).status());
    }
  }

  @Test void thresholdRecheckRetainsClosureWithoutChangingTheNativeCoverMinimum() {
    var ninePercent = treePatch("0.09", false);
    assertEquals(Authority.DistanceStatus.UNKNOWN, authority.semanticDistance(closed, tree, ninePercent).status());
    assertEquals(Authority.Subsumption.UNKNOWN, authority.subsumption(calibrated, tree, ninePercent));
    var result = authority.mediate(calibrated, tree, ninePercent);
    assertEquals(MediationResult.Status.DEFINED, result.status());
    assertEquals(1, result.thresholds().size());
    assertTrue(result.explanations().stream().anyMatch(reason -> reason.contains("land:MangroveStand")));
    assertTrue(result.rightAdmittedForLeft());
    assertFalse(result.rightEntailsLeft());
    assertEquals(Authority.DistanceStatus.COMPATIBLE, authority.semanticDistance(calibrated, tree, ninePercent).status());
    assertEquals(Authority.DistanceStatus.UNKNOWN,
        authority.semanticDistance(calibrated, tree, treePatch("0.089", false)).status());
  }
}
