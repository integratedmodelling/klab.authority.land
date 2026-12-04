package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.integratedmodelling.klab.api.services.Authority;
import org.eclipse.xtext.parser.IParser;
import org.integratedmodelling.languages.WorldviewStandaloneSetup;
import org.junit.jupiter.api.Test;

class HarmonizedComparisonTest {
  private static final String CLC = "corine_2018_rules_v1";
  private static final String IGBP = "igbp_modis61_rules_v1";
  private static final String WC = "worldcover_2021_rules_v1";
  private static final List<String> IDS = List.of(CLC, IGBP, WC);
  private static final List<String> CODES = List.of("335", "15", "70");
  private static final ObjectMapper JSON = new ObjectMapper();

  private static class Host implements RuleSemantics {
    public String worldview() { return "test"; }
    public String validate(String reference, Role role) { return reference; }
    public String validateTyped(String reference, String type) { return reference; }
    public String validateObservable(String expression) { return expression; }
    public boolean validateAttribution(String bearer, List<String> predicates) { return true; }
    public boolean validateObservableBinding(String observable, String bearer, String unit) {
      return true;
    }
  }

  private static Map<String, Object> profile() throws Exception {
    try (var input = HarmonizedComparisonTest.class.getResourceAsStream("/harmonized/persistent-land-snow-ice-v1.json")) {
      return JSON.readValue(input, new TypeReference<>() {});
    }
  }

  private static Authority.ConfigurationRequest request(Object profile, boolean entryOnly) {
    var params = new LinkedHashMap<String,Object>(Map.of(
        "urn", LandAuthority.URN, "domain", "LULC", "catalogs", IDS,
        LandAuthority.COVERAGE_COMPARISON, "COMPLETE"));
    if (entryOnly) params.put("mode", "ENTRY_ONLY");
    if (profile != null) params.put(HarmonizedComparison.PARAMETER, profile);
    return new Authority.ConfigurationRequest("test", "LAND", "land:Cover", params);
  }

  private static String configure(LandAuthority provider, Host host, Object profile) {
    provider.bindWorldview(host);
    return provider.configure(request(profile, false));
  }

  private static JsonNode describe(LandAuthority provider, String configuration, Authority.PreviewData published) throws Exception {
    return JSON.readTree(provider.preview(configuration, "crosswalking", "{\"operation\":\"describe\"}", null, published));
  }

  private static JsonNode detail(LandAuthority provider, String configuration, String source, String sourceCode,
      String target, String targetCode, String basis, Boolean assume, Authority.PreviewData published) throws Exception {
    return detail(provider, configuration, source, sourceCode, target, targetCode, basis, assume, published, null);
  }

  private static JsonNode detail(LandAuthority provider, String configuration, String source, String sourceCode,
      String target, String targetCode, String basis, Boolean assume, Authority.PreviewData published,
      String profileId) throws Exception {
    var query = JSON.createObjectNode().put("operation", "detail")
        .put("revision", describe(provider, configuration, published).path("revision").asText())
        .put("sourceCatalog", source).put("sourceCode", sourceCode)
        .put("targetCatalog", target).put("targetCode", targetCode).put("basis", basis);
    if (assume != null) query.put("assumeCommonEvidence", assume);
    if (profileId != null) query.put("harmonizedProfileId", profileId);
    return JSON.readTree(provider.preview(configuration, "crosswalking", query.toString(), null, published));
  }

  private static PatternCatalog.Entry sourceEntry(PatternCatalog catalog, String code) {
    return catalog.entries().stream().filter(e -> e.sourceCode().equals(code)).findFirst().orElseThrow();
  }

  private static Map<String,Object> waterProfile() throws Exception {
    try (var input = HarmonizedComparisonTest.class.getResourceAsStream(
        "/harmonized/persistent-inland-open-water-v1.json")) {
      assertNotNull(input);
      return JSON.readValue(input, new TypeReference<>() {});
    }
  }

  @Test void waterAndSnowCoexistWithoutSharingEvidenceOrClassPins() throws Exception {
    var water = waterProfile();
    var waterId = (String) water.get("id");
    var waterCodes = List.of("512", "17", "80");
    try (var provider = new LandAuthority()) {
      var cfg = configure(provider, new Host(), List.of(profile(), water));
      var descriptor = describe(provider, cfg, null);
      assertEquals("persistent-land-snow-ice", descriptor.at("/harmonizedProfile/id").asText());
      assertEquals(waterId, descriptor.at("/harmonizedProfiles/1/id").asText());
      assertEquals("land:InlandSetting", descriptor.at("/harmonizedProfiles/1/additionalAttributes/0").asText());

      for (int i = 0; i < IDS.size(); i++) for (int j = i + 1; j < IDS.size(); j++) {
        var hypothetic = detail(provider, cfg, IDS.get(i), waterCodes.get(i), IDS.get(j), waterCodes.get(j),
            "harmonized", true, null, waterId);
        assertEquals("EQUIVALENT", hypothetic.at("/exact/status").asText());
        assertEquals(0, hypothetic.at("/forward/distance").asInt());
        assertEquals(0, hypothetic.at("/reverse/distance").asInt());
        assertNotEquals("EQUIVALENT", hypothetic.at("/nativeExact/status").asText());
        var missing = detail(provider, cfg, IDS.get(i), waterCodes.get(i), IDS.get(j), waterCodes.get(j),
            "harmonized", false, null, waterId);
        assertEquals("UNKNOWN", missing.at("/forward/status").asText());
        assertNotEquals(hypothetic.path("policyFingerprint"), missing.path("policyFingerprint"));
      }
      var wrongProfile = detail(provider, cfg, CLC, "512", WC, "80", "harmonized", true, null);
      assertEquals("UNKNOWN", wrongProfile.at("/forward/status").asText());
      assertTrue(wrongProfile.at("/policyFingerprint").asText().contains("persistent-land-snow-ice"));
      for (var code : List.of("511", "521", "522", "523", "335")) {
        var wrongClass = detail(provider, cfg, CLC, code, WC, "80", "harmonized", true, null, waterId);
        assertEquals("UNKNOWN", wrongClass.at("/forward/status").asText(), code);
      }
      assertThrows(Authority.PreviewInputException.class,
          () -> detail(provider, cfg, CLC, "512", WC, "80", "harmonized", true, null, "unconfigured"));
      assertThrows(IllegalArgumentException.class,
          () -> provider.configure(request(List.of(water, water), false)));

      var request = request(List.of(profile(), water), true);
      var entryOnly = provider.configure(request);
      var restored = provider.restoreConfiguration(request, provider.captureConfiguration(entryOnly));
      assertEquals(waterId, describe(provider, restored, null).at("/harmonizedProfiles/1/id").asText());
    }
  }

  @Test void waterRetainsHumanRationaleOutsideExactRuleAndWithholdsItForEdits() throws Exception {
    try (var provider = new LandAuthority()) {
      var cfg = configure(provider, new Host(), waterProfile());
      var original = detail(provider, cfg, CLC, "512", WC, "80", "binding", null, null);
      assertFalse(original.at("/source/rationale").asText().isBlank());
      assertFalse(original.at("/target/rationale").asText().isBlank());
      var catalog = provider.getCatalogs().get(CLC);
      var seed = sourceEntry(catalog, "512");
      var edited = sourceEntry(catalog, "521").rule();
      var raw = JSON.writeValueAsString(edited);
      var published = new Authority.PreviewData("edited-water", Map.of(CLC, Map.of(catalog.identityCode(seed), raw)));
      var changed = detail(provider, cfg, CLC, "512", WC, "80", "binding", null, published);
      assertTrue(changed.at("/source/rationale").isMissingNode());
      assertEquals(original.at("/target/rationale"), changed.at("/target/rationale"));
      for (var id : IDS) {
        var rules = provider.getCatalogs().get(id);
        for (var entry : rules.entries()) assertNotNull(provider.ruleRationale(rules, entry), id + "/" + entry.sourceCode());
      }
    }
  }

  @Test void documentedWorldviewOptInParsesUsingTheProductionGrammar() throws Exception {
    var maps = new java.util.ArrayList<String>();
    for (var file : List.of("HARMONIZED_COMPARISON.md", "HARMONIZED_INLAND_WATER.md")) {
      var docs = Files.readString(Path.of("docs", file));
      var start = docs.indexOf("harmonizedComparison: {");
      var end = docs.indexOf("\n```", start);
      assertTrue(start >= 0 && end > start);
      maps.add(docs.substring(docs.indexOf('{', start), end));
    }
    var parser = new WorldviewStandaloneSetup().createInjectorAndDoEMFRegistration().getInstance(IParser.class);
    for (var value : List.of(maps.getFirst(), maps.getLast(), "(" + String.join(",\n", maps) + ")")) {
      var parsed = parser.parse(new StringReader("ontology example in domain root version 1.0.0;\n"
          + "identity Cover requires authority LAND { urn: \"klab.authority.land\", harmonizedComparison: "
          + value + " };"));
      var issues = new java.util.ArrayList<String>();
      parsed.getSyntaxErrors().forEach(error -> issues.add(error.getSyntaxErrorMessage() + " at " + error.getText()));
      assertFalse(parsed.hasSyntaxErrors(), issues.toString());
    }
  }

  @Test void unconfiguredWorldviewCannotRunAnAssumedProjection() throws Exception {
    try (var provider = new LandAuthority()) {
      var cfg = configure(provider, new Host(), null);
      assertTrue(describe(provider, cfg, null).path("harmonizedProfile").isMissingNode());
      var result = detail(provider, cfg, CLC, "335", WC, "70", "harmonized", true, null);
      assertEquals("UNKNOWN", result.at("/forward/status").asText());
      assertTrue(result.at("/forward/explanations/0").asText().contains("No worldview-authorized"));
    }
  }

  @Test void allThreePairsAreEquivalentOnlyOnThePinnedConditionalBasis() throws Exception {
    try (var provider = new LandAuthority()) {
      var cfg = configure(provider, new Host(), profile());
      for (int i = 0; i < IDS.size(); i++) for (int j = i + 1; j < IDS.size(); j++) {
        var before = detail(provider, cfg, IDS.get(i), CODES.get(i), IDS.get(j), CODES.get(j), "binding", true, null);
        assertEquals("UNKNOWN", before.at("/forward/status").asText());
        var absent = detail(provider, cfg, IDS.get(i), CODES.get(i), IDS.get(j), CODES.get(j), "harmonized", null, null);
        assertEquals("UNKNOWN", absent.at("/forward/status").asText());
        var result = detail(provider, cfg, IDS.get(i), CODES.get(i), IDS.get(j), CODES.get(j), "harmonized", true, null);
        assertEquals("EQUIVALENT", result.at("/exact/status").asText());
        assertEquals("COMPATIBLE", result.at("/forward/status").asText());
        assertEquals("COMPATIBLE", result.at("/reverse/status").asText());
        assertEquals(0, result.at("/forward/distance").asInt());
        assertEquals(0, result.at("/reverse/distance").asInt());
        assertEquals(CODES.get(i), result.at("/sourceProjection/code").asText());
        assertEquals(CODES.get(j), result.at("/targetProjection/code").asText());
        assertTrue(result.at("/sourceProjection/residual").isArray());
        assertNotEquals("EQUIVALENT", result.at("/nativeExact/status").asText());
        assertEquals("UNKNOWN", detail(provider, cfg, IDS.get(i), CODES.get(i), IDS.get(j), CODES.get(j), "binding", false, null)
            .at("/forward/status").asText());
      }
    }
  }

  @Test void profileSelectionDoesNotInferMappingsForUnpinnedOrChangedDefinitions() throws Exception {
    try (var provider = new LandAuthority()) {
      var cfg = configure(provider, new Host(), profile());
      var outside = detail(provider, cfg, CLC, "334", IGBP, "15", "harmonized", true, null);
      assertEquals("UNKNOWN", outside.at("/forward/status").asText());
      var catalog = provider.getCatalogs().get(CLC);
      var source = sourceEntry(catalog, "335");
      var edited = sourceEntry(catalog, "334").rule();
      var raw = JSON.writeValueAsString(edited);
      var published = new Authority.PreviewData("edited", Map.of(CLC, Map.of(catalog.identityCode(source), raw)));
      var changed = detail(provider, cfg, CLC, "335", IGBP, "15", "harmonized", true, published);
      assertEquals("UNKNOWN", changed.at("/forward/status").asText());
      assertTrue(changed.at("/forward/explanations/0").asText().contains("changed"));
    }
  }

  @Test void profilesNeedValidationAndSnapshotPreservesOnlyTheDefinitionNotEvidence() throws Exception {
    try (var provider = new LandAuthority()) {
      var cfg = configure(provider, new Host() {
        @Override public String validate(String reference, Role role) {
          if (reference.equals("land:PersistentCoverage")) throw new IllegalArgumentException("Unresolved profile");
          return reference;
        }
      }, profile());
      var failed = detail(provider, cfg, CLC, "335", WC, "70", "harmonized", true, null);
      assertEquals("UNKNOWN", failed.at("/forward/status").asText());
      assertTrue(failed.at("/forward/explanations/0").asText().contains("Unresolved profile"));
      var request = request(profile(), true);
      var bound = provider.configure(request);
      var restored = provider.restoreConfiguration(request, provider.captureConfiguration(bound));
      var descriptor = describe(provider, restored, null);
      assertEquals("persistent-land-snow-ice", descriptor.at("/harmonizedProfile/id").asText());
      assertEquals("1", descriptor.at("/harmonizedProfile/revision").asText());
      var unvalidated = detail(provider, restored, CLC, "335", WC, "70", "harmonized", true, null);
      assertEquals("UNKNOWN", unvalidated.at("/forward/status").asText());
    }
  }

  @Test void matricesAndSummariesUseTheSameConditionalVerdictAsDetail() throws Exception {
    try (var provider = new LandAuthority()) {
      var cfg = configure(provider, new Host(), profile());
      var query = JSON.createObjectNode().put("basis", "harmonized")
          .put("revision", describe(provider, cfg, null).path("revision").asText())
          .put("sourceCatalog", CLC).put("sourceFilter", "335")
          .put("targetCatalog", IGBP).put("targetFilter", "Permanent snow and ice")
          .put("assumeCommonEvidence", true);
      var matrix = JSON.readTree(provider.preview(cfg, "crosswalking", query.put("operation", "matrix").toString(), null, null));
      var summary = JSON.readTree(provider.preview(cfg, "crosswalking", query.put("operation", "summary").toString(), null, null));
      assertEquals("COMPATIBLE", matrix.at("/cells/0/0/forward/status").asText());
      assertEquals(1, summary.path("nonUnknownCount").asInt());
      assertEquals(matrix.path("policyFingerprint"), summary.path("policyFingerprint"));
      var unknown = JSON.readTree(provider.preview(cfg, "crosswalking", query.put("assumeCommonEvidence", false).toString(), null, null));
      assertEquals(0, unknown.path("nonUnknownCount").asInt());
      assertNotEquals(summary.path("policyFingerprint"), unknown.path("policyFingerprint"));
    }
  }

}
