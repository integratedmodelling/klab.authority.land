package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;
import java.util.Map;
import org.integratedmodelling.klab.api.services.Authority.ConfigurationRequest;
import org.junit.jupiter.api.Test;

class CatalogRuleEditorTest {
  @Test void allThreeFormsUseTheTypedCodecAndChangesSurviveSnapshotRestore() throws Exception {
    var land = new LandAuthority();
    var catalogs = List.of("corine_2018_rules_v1", "igbp_modis61_rules_v1", "worldcover_2021_rules_v1");
    var params = new java.util.LinkedHashMap<String,Object>(Map.of(
        "urn", land.getUrn(), "mode", "ENTRY_ONLY", "domain", "LULC", "catalogs", catalogs));
    var request = new ConfigurationRequest("imod", "LAND", "land:LandCover", params);
    var original = land.configure(request);
    var json = new ObjectMapper();
    try {
      int count = 0;
      for (var entry : land.getCodelists(original).entrySet()) {
        for (var alias : entry.getValue().codes()) {
          String code = (String)entry.getValue().value(alias);
          var form = land.codelistEntryEditor(original, entry.getKey(), code);
          assertEquals(7, json.readTree(form.schema()).at("/$defs/criterion/oneOf").size());
          assertEquals(form.value(), land.validateCodelistEntry(original, entry.getKey(), code, form.value()));
          count++;
        }
      }
      assertEquals(72, count);
      var catalog = catalogs.getFirst();
      var list = land.getCodelists(original).get(catalog);
      var urban = land.resolveIdentity(original, (String) list.value("ContinuousUrbanFabric"));
      assertEquals("Continuous urban fabric", urban.getLabel());
      assertTrue(urban.getDescription().contains("land:ContinuousCoverage"));
      assertTrue(urban.getDescription().contains("land:CoverPatch has land:ResidentialFabric"));
      assertTrue(urban.getDescription().contains("land:ImperviousFraction of land:CoverPatch is greater than 0.8"));
      assertFalse(urban.getDescription().contains(urban.getId()));
      var code = urban.getId();
      var form = land.codelistEntryEditor(original, catalog, code);
      var rule = (ObjectNode)json.readTree(form.value());
      var bound = (ObjectNode)rule.at("/criteria/children/1");
      bound.put("minimum", new java.math.BigDecimal("0.750000000000000000001"));
      bound.put("minimumInclusive", true);
      String changed = land.validateCodelistEntry(original, catalog, code, rule.toString());
      params.put("repositoryEntryDefinitions", Map.of(catalog, Map.of(code, changed)));
      var next = new ConfigurationRequest("imod", "LAND", "land:LandCover", params);
      var updated = land.configure(next);
      var snapshot = land.captureConfiguration(updated);
      var restored = land.restoreConfiguration(next, snapshot);
      assertTrue(EntrySnapshotCodec.containsOriginals(snapshot));
      var oldPayload = EntrySnapshotCodec.capture(next, catalogs.stream()
          .map(c -> CatalogRuleEditor.apply(next, land.getCatalogs().get(c))).toList());
      var old = new org.integratedmodelling.klab.api.services.ConfiguredAuthoritySnapshot(
          EntrySnapshotCodec.FORMAT, LandAuthority.URN, next, oldPayload.state());
      String legacy = land.restoreConfiguration(next, old);
      var removed = new org.integratedmodelling.klab.api.services.Authority.PreviewData("removed", Map.of());
      for (String id : List.of(restored, legacy)) {
        String revision = json.readTree(land.preview(id, "crosswalking", "{\"operation\":\"describe\"}", null, removed))
            .path("revision").asText();
        String query = json.writeValueAsString(Map.of("operation", "detail", "revision", revision, "basis", "binding",
            "sourceCatalog", catalog, "sourceCode", "111", "targetCatalog", catalog, "targetCode", "111"));
        var source = json.readTree(land.preview(id, "crosswalking", query, null, removed)).path("source");
        assertTrue(source.path("criteria").asText()
            .contains("land:ImperviousFraction of land:CoverPatch is greater than 0.8"));
        assertEquals(changed, land.codelistEntryEditor(id, catalog, code).value());
      }
      assertEquals(changed, land.codelistEntryEditor(restored, catalog, code).value());
      assertTrue(land.resolveIdentity(restored, code).getDescription().contains("at least 0.750000000000000000001"));
      assertTrue(land.resolveIdentity(original, code).getDescription().contains("greater than 0.8"));
      assertEquals(form.value(), land.codelistEntryEditor(original, catalog, code).value());
      rule.put("composition", "invalid:");
      assertThrows(IllegalArgumentException.class, () -> land.validateCodelistEntry(restored, catalog, code, rule.toString()));
    } finally { land.close(); }
  }
}
