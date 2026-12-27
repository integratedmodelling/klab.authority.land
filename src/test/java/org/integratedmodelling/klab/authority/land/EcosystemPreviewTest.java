package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.*;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.Test;

class EcosystemPreviewTest extends EcosystemPreviewFixture {
  @Test void warmupCountsOnlyScheduledWindowsAndPrioritizesGet() throws Exception {
    // Keep progress out of the shared descriptor used by the other tests.
    var id = authority.configure(PersistentAuditTest.bridge(authority, binding).request());
    try {
      var cursor = new AuditPreview.Warmup(authority, PersistentAuditTest.bridge(authority, id));
      assertFalse(cursor.test(() -> true));
      var request = JSON.createObjectNode().put("operation", "describe");
      var info = JSON.readTree(authority.preview(id, "audit", request.toString(), null, null));
      var progress = PersistentAuditTest.status(authority, id, info.required("revision").asText());
      assertEquals(info.required("cache"), progress);
      assertEquals(GET, progress.required("sourceCatalog").asText());
      assertEquals(SHARED, progress.required("targetCatalog").asText());
      assertEquals(833, progress.required("total").intValue());
      assertFalse(cursor.test(() -> false));
      var revision = info.required("revision").asText();
      // Foreground pages in the other layout have their own denominator.
      var reverse = query("audit", SHARED, INLAND).put("revision", revision);
      authority.preview(id, "audit", reverse.toString(), null, null);
      var current = PersistentAuditTest.status(authority, id, revision);
      assertEquals(1, current.required("completed").intValue());
      var get = PersistentAuditTest.pair(current, GET, SHARED);
      assertEquals(1, get.required("completed").intValue());
      assertEquals(52, get.required("total").intValue());
      var other = PersistentAuditTest.pair(current, SHARED, INLAND);
      assertEquals(1, other.required("completed").intValue());
      assertEquals(13, other.required("total").intValue());
      assertNull(PersistentAuditTest.pair(current, INLAND, SHARED));

      // The explorer skips a self-comparison window entirely below the diagonal.
      var self = query("audit", GET, GET).put("revision", revision);
      authority.preview(id, "audit", self.put("sourceOffset", 48).toString(), null, null);
      authority.preview(id, "audit", self.put("sourceOffset", 0).toString(), null, null);
      var triangle = PersistentAuditTest.pair(PersistentAuditTest.status(authority, id, revision), GET, GET);
      assertEquals(1, triangle.required("completed").intValue());
      assertEquals(37, triangle.required("total").intValue());
    } finally {
      authority.releaseConfiguration(id);
    }
  }

  @Test void descriptorUsesSelectedRulesAndKeepsEveryParentAndSourceKey() throws Exception {
    assertEquals("ECOSYSTEM", descriptor.required("domain").asText());
    assertEquals("RULES", descriptor.required("mode").asText());
    checkCatalogs(descriptor);
    var review = send(JSON.createObjectNode().put("operation", "describe").put("bundled", true), null);
    checkCatalogs(review);
    assertNotEquals(descriptor.get("revision"), review.get("revision"));
    var query = query("audit", GET, SHARED);
    assertThrows(ConcurrentModificationException.class, () -> send(query.deepCopy().put("bundled", true), null));
    assertThrows(Authority.PreviewInputException.class,
        () -> send(query.deepCopy().put("targetCatalog", "land_dependencies_v1"), null));
    assertThrows(Authority.PreviewInputException.class, () -> page(GET, 146, SHARED, 0));
    var current = send(JSON.createObjectNode().put("operation", "describe"), null);
    // Resident pages can change independently of the catalog descriptor.
    var expected = ((ObjectNode) descriptor).deepCopy();
    expected.set("cache", PersistentAuditTest.status(authority, binding, descriptor.required("revision").asText()));
    assertEquals(expected, current);
  }

  private void checkCatalogs(JsonNode info) {
    var ids = new HashSet<String>();
    for (var c : info.required("catalogs")) {
      var id = c.required("id").asText();
      assertTrue(ids.add(id));
      assertEquals(SHARED.equals(id) ? "shared" : "native", c.required("kind").asText());
      var records = catalogs.get(id).entries();
      var entries = c.required("entries");
      assertEquals(records.size(), entries.size());
      for (int i = 0; i < entries.size(); i++) {
        var record = records.get(i);
        var item = entries.get(i);
        assertEquals(record.sourceCode(), item.required("code").asText());
        assertEquals(record.alias(), item.required("alias").asText());
        assertEquals(record.rule().provenance().note(), item.required("meaning").asText());
        assertEquals(JSON.valueToTree(record.classParents()), item.required("parents"));
      }
    }
    assertEquals(Set.copyOf(IDS), ids);
  }

  @Test void snapshotKeepsHabitatInterpretationsUntilARealEditReplacesThem() {
    var request = new Authority.ConfigurationRequest("imod", "ECOSYSTEM", "ecology:Ecosystem",
        Map.of("urn", LandAuthority.URN, "domain", "ECOSYSTEM", "mode", "RULES", "catalogs", IDS));
    var snapshot = EntrySnapshotCodec.capture(request, IDS.stream().map(catalogs::get).toList());
    var restored = EntrySnapshotCodec.restore(request, snapshot);
    for (var c : restored) {
      var original = catalogs.get(c.id());
      assertTrue(EntrySnapshotCodec.sameCatalog(c, original));
      for (int i = 0; i < c.entries().size(); i++) {
        var source = original.entries().get(i);
        assertEquals(source.rule().provenance(), c.entries().get(i).rule().provenance());
      }
    }
    var inland = restored.stream().filter(c -> INLAND.equals(c.id())).findFirst().orElseThrow();
    var prior = CrosswalkPreview.entry(inland, "C1.5");
    var replacement = CrosswalkPreview.entry(inland, "C1.1").rule();
    var edited = CatalogRuleEditor.withRule(prior, replacement);
    assertFalse(edited.notes().contains(prior.rule().provenance().note()));
    assertEquals(replacement.provenance(), edited.rule().provenance());
  }

  @Test void membershipAndEvidenceAreDifferentQuestions() throws Exception {
    var equal = probe(GET, "M", SHARED, "Marine");
    assertEquals(0, equal.at("/forward/distance").asInt(-1));
    assertEquals("UNKNOWN", equal.at("/reverse/status").asText());
    var cross = probe(MARINE, "MA522", GET, "M");
    assertEquals("UNKNOWN", cross.at("/forward/status").asText());
    assertTrue(cross.required("evidenceForward").asInt() > 0);
    var ancestor = probe(GET, "M1.1", GET, "M");
    assertTrue(ancestor.at("/forward/distance").asInt() > 0);
    assertEquals("UNKNOWN", ancestor.at("/reverse/status").asText());
    var missing = probe(TERRESTRIAL, "N18", TERRESTRIAL, "N1A");
    assertEquals("UNKNOWN", missing.at("/forward/status").asText());
    assertEquals("?", missing.required("evidenceForward").asText());
    assertFalse(missing.required("forwardUnproven").isEmpty());
    var conflict = probe(TERRESTRIAL, "Q46", TERRESTRIAL, "Q42");
    assertEquals("INCOMPATIBLE", conflict.at("/forward/status").asText());
    assertEquals("D", conflict.required("evidenceForward").asText());
    assertEquals("D", conflict.required("evidenceReverse").asText());
    var end = page(MARINE, 252, SHARED, 150);
    assertEquals(1, end.required("forward").size());
    assertEquals(1, end.at("/forward/0").asText().split(" ").length);
  }

  /** Match compact tokens and expanded decisions against the public entry route in both directions. */
  private JsonNode probe(String source, String a, String target, String b) throws Exception {
    var response = detail(source, a, target, b);
    var page = page(source, index(source, a), target, index(target, b));
    checkDecision(entryId(target, b), entryId(source, a), page, response, "forward");
    checkDecision(entryId(source, a), entryId(target, b), page, response, "reverse");
    for (var key : List.of("evidenceForward", "evidenceReverse")) {
      if (!SHARED.equals(source) && !SHARED.equals(target))
        assertEquals(response.required(key).asText(), page.required(key).get(0).asText().split(" ")[0]);
    }
    return response;
  }

  private int index(String id, String code) {
    var catalog = catalogs.get(id);
    return catalog.entries().indexOf(CrosswalkPreview.entry(catalog, code));
  }

  private void checkDecision(String target, String candidate, JsonNode page, JsonNode detail, String key) {
    var verdict = authority.semanticDistance(binding, target, candidate);
    assertEquals(verdict.status().name(), detail.required(key).required("status").asText());
    assertEquals(verdict.distance(), detail.required(key).required("distance").asInt());
    var token = page.required(key).get(0).asText().split(" ")[0];
    switch (verdict.status()) {
      case COMPATIBLE -> assertEquals(Integer.toString(verdict.distance()), token);
      case INCOMPATIBLE -> assertTrue(Set.of("D", "X", "I").contains(token));
      default -> assertEquals("?", token);
    }
  }

  @Test void repositoryEditsChangeEvidenceWithoutIssuingAnotherNativeIdentity() throws Exception {
    var replacement = CatalogRuleEditor.json(CrosswalkPreview.entry(catalogs.get(INLAND), "C1.1").rule());
    var latest = new Authority.PreviewData("edited",
        Map.of(INLAND, Map.of(entryId(INLAND, "C1.5"), replacement)));
    var info = send(JSON.createObjectNode().put("operation", "describe").put("published", true), latest);
    var query = query("detail", INLAND, SHARED).put("sourceCode", "C1.5").put("targetCode", "Freshwater");
    var original = send(query, latest);
    assertEquals("UNKNOWN", original.at("/forward/status").asText());
    var preview = query.deepCopy().put("published", true);
    assertThrows(ConcurrentModificationException.class, () -> send(preview, latest));
    preview.put("revision", info.required("revision").asText());
    var changed = send(preview, latest);
    assertEquals("COMPATIBLE", changed.at("/forward/status").asText());
    assertEquals(CrosswalkPreview.entry(catalogs.get(INLAND), "C1.1").rule().provenance().note(),
        changed.at("/source/rationale").asText());
    var same = send(preview.put("targetCatalog", INLAND).put("targetCode", "C1.1"), latest);
    assertEquals("0", same.required("evidenceForward").asText());
    assertEquals("UNKNOWN", same.at("/forward/status").asText());
    assertEquals("UNKNOWN", same.at("/reverse/status").asText());
    assertEquals(original, send(query, latest));
  }
}
