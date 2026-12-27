package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.Test;

/** Explicitly selected browser fixtures with all catalogs enabled. Never publish or update an entry. */
class RuleDraftPreviewAudit extends EcosystemPreviewFixture {
  private static final Path OUTPUT = Path.of("target", "stage14", "editor");

  @Test void exportEditors() throws Exception {
    Files.createDirectories(OUTPUT);
    export("ecosystem", authority, binding, catalogs.get(TERRESTRIAL), "N18", "N1A");
    var vocabulary = LandCoverPrototypeTest.parseVocabulary(Files.readString(Path.of(System.getProperty("land.ontology"))));
    try (var provider = new LandAuthority()) {
      provider.bindWorldview(vocabulary);
      var clc = "corine_2018_rules_v1";
      var configuration = provider.configure(new Authority.ConfigurationRequest(vocabulary.worldview(),
          "LAND", "land:LandCover", Map.of("urn", LandAuthority.URN, "domain", "LULC", "mode", "RULES",
          "coverageComparison", "COMPLETE", "catalogs", List.of(clc, "igbp_modis61_rules_v1",
              "worldcover_2021_rules_v1", "land_dependencies_v1", "nlcd_us_rules_v1"))));
      export("land", provider, configuration, provider.getCatalogs().get(clc), "111", "112");
    }
  }

  private static void export(String prefix, LandAuthority provider, String id, PatternCatalog catalog,
      String code, String peer) throws Exception {
    var descriptor = JSON.readTree(provider.preview(id, "audit", "{\"operation\":\"describe\"}", null, null));
    int total = 0;
    for (var c : descriptor.required("catalogs")) total += c.required("entries").size();
    assertEquals(5, descriptor.required("catalogs").size());
    // Include catalogs with no repository overrides, as well as both shared hierarchies.
    for (var c : descriptor.required("catalogs")) {
      var catalogId = c.required("id").asText();
      var first = c.required("entries").get(0);
      var open = JSON.createObjectNode().put("revision", descriptor.required("revision").asText())
          .put("operation", "edit").put("sourceCatalog", catalogId).put("sourceCode", first.required("code").asText());
      var sample = JSON.readTree(provider.preview(id, "audit", open.toString(), null, null));
      String identity = sample.required("entryId").asText();
      var seed = provider.codelistEntryEditor(id, catalogId, identity).value();
      var unchanged = provider.validateCodelistEntry(id, catalogId, identity, seed);
      open.put("operation", "test").put("draft", unchanged);
      var result = JSON.readTree(provider.preview(id, "audit", open.toString(), null, null));
      assertTrue(result.required("valid").asBoolean(), () -> catalogId + result.get("errors"));
      assertEquals(total * 2 - 1, result.required("checked").asInt());
      for (String field : List.of("changes", "issues", "lostCoverage", "lostWitnesses"))
        assertTrue(result.required(field).isEmpty(), () -> catalogId + " " + field + " " + result.get(field));
    }
    var query = JSON.createObjectNode().put("revision", descriptor.required("revision").asText())
        .put("operation", "edit").put("sourceCatalog", catalog.id()).put("sourceCode", code);
    var editor = JSON.readTree(provider.preview(id, "audit", query.toString(), null, null));
    var original = CrosswalkPreview.entry(catalog, code).rule();
    var replacement = CrosswalkPreview.entry(catalog, peer).rule();
    var collision = new PatternRule(2, replacement.composition(), replacement.participants(), replacement.profiles(),
        replacement.criteria(), original.provenance());
    query.put("operation", "test").put("draft", CatalogRuleEditor.json(collision));
    var report = JSON.readTree(provider.preview(id, "audit", query.toString(), null, null));
    save(prefix + "-describe", descriptor);
    save(prefix + "-edit", editor);
    save(prefix + "-request", query);
    save(prefix + "-test", report);
    assertTrue(report.required("valid").asBoolean(), () -> report.get("errors").toString());
    assertFalse(report.required("changes").isEmpty());
    assertFalse(report.required("issues").isEmpty());
  }

  private static void save(String name, JsonNode body) throws Exception {
    Files.writeString(OUTPUT.resolve(name + ".json"), body.toString());
  }
}
