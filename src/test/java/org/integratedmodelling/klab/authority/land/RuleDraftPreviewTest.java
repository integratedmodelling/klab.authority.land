package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.*;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.Test;

class RuleDraftPreviewTest extends EcosystemPreviewFixture {
  private JsonNode test(String catalog, String code, String json) throws Exception {
    return send(query("test", catalog, null).put("sourceCode", code).put("draft", json), null);
  }

  @Test void onlyEvidenceCanCrossNativeCodesAndTheDraftNeverLeaks() throws Exception {
    var before = detail(TERRESTRIAL, "N18", TERRESTRIAL, "N1A");
    var original = CrosswalkPreview.entry(catalogs.get(TERRESTRIAL), "N18").rule();
    var replacement = CrosswalkPreview.entry(catalogs.get(TERRESTRIAL), "N1A").rule();
    var report = test(TERRESTRIAL, "N18", CatalogRuleEditor.json(replacement));
    assertTrue(report.required("valid").asBoolean(), () -> report.get("errors").toString());
    assertEquals(entryId(TERRESTRIAL, "N18"), report.required("entryId").asText());
    assertEquals(2 * IDS.stream().mapToInt(id -> catalogs.get(id).entries().size()).sum() - 1,
        report.required("checked").asInt());
    int directions = 0;
    for (var change : report.required("changes")) {
      if (!TERRESTRIAL.equals(change.path("sourceCatalog").asText())
          || !TERRESTRIAL.equals(change.path("targetCatalog").asText())
          || !"N1A".equals(change.path("sourceCode").asText()) && !"N1A".equals(change.path("targetCode").asText())) continue;
      assertEquals("?", change.required("after").asText());
      assertEquals("0", change.required("afterEvidence").asText());
      directions++;
    }
    assertEquals(2, directions);
    assertFalse(report.required("issues").isEmpty());
    assertEquals(before, detail(TERRESTRIAL, "N18", TERRESTRIAL, "N1A"));
    var noChange = test(TERRESTRIAL, "N18", CatalogRuleEditor.json(original));
    assertTrue(noChange.required("valid").asBoolean());
    for (String key : List.of("changes", "lostCoverage", "lostWitnesses", "issues", "warnings", "errors"))
      assertTrue(noChange.required(key).isEmpty(), key);
  }

  @Test void invalidRulesAndBrokenLineageFailBeforeSave() throws Exception {
    var malformed = test(GET, "M1.1", "{}");
    assertFalse(malformed.required("valid").asBoolean());
    assertFalse(malformed.required("errors").isEmpty());
    assertEquals(0, malformed.required("checked").asInt());
    var unrelated = CatalogRuleEditor.json(CrosswalkPreview.entry(catalogs.get(GET), "T").rule());
    var failed = test(GET, "M1.1", unrelated);
    assertFalse(failed.required("valid").asBoolean());
    var error = assertThrows(IllegalArgumentException.class,
        () -> authority.validateCodelistEntry(binding, GET, entryId(GET, "M1.1"), unrelated));
    assertEquals(error.getMessage(), failed.at("/errors/0").asText());
    assertTrue(error.getMessage().contains("must strictly refine"));
  }

  @Test void freshPublishedDefinitionKeepsStableEditTarget() throws Exception {
    var code = entryId(TERRESTRIAL, "N18");
    var replacement = CrosswalkPreview.entry(catalogs.get(TERRESTRIAL), "N1A").rule();
    var latest = new Authority.PreviewData("edited",
        Map.of(TERRESTRIAL, Map.of(code, CatalogRuleEditor.json(replacement))));
    var query = query("edit", TERRESTRIAL, null).put("sourceCode", "N18").put("published", true);
    assertThrows(ConcurrentModificationException.class, () -> send(query, latest));
    var info = send(JSON.createObjectNode().put("operation", "describe").put("published", true), latest);
    query.put("revision", info.required("revision").asText());
    var editor = send(query, latest);
    assertEquals("edited", editor.required("repositoryRevision").asText());
    assertEquals(code, editor.required("entryId").asText());
    assertEquals("N18", editor.required("sourceCode").asText());
    assertEquals(replacement.provenance().note(), editor.at("/rule/provenance/note").asText());
    assertFalse(editor.required("vocabulary").isEmpty());
    assertThrows(Authority.PreviewInputException.class, () -> send(query.deepCopy().put("draft", "{}"), latest));
    query.put("operation", "test").put("draft", CatalogRuleEditor.json(replacement));
    var report = send(query, latest);
    assertTrue(report.required("valid").asBoolean());
    assertTrue(report.required("changes").isEmpty());
    assertThrows(ConcurrentModificationException.class,
        () -> send(query, new Authority.PreviewData("later", latest.entryDefinitions())));
  }
}
