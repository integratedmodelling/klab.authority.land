package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Exercise the dashboard API across independent provider instances sharing only the disk cache. */
class PersistentAuditTest {
  private static final ObjectMapper JSON = new ObjectMapper();
  private static final String CATALOG = "restart_fixture";
  private static final String ORIGINAL = "authority-preview-v1:" + "a".repeat(64);
  private static final String REVISED = "authority-preview-v1:" + "b".repeat(64);
  @TempDir Path directory;

  private record Vocabulary(boolean treeImpliesGreen) implements FixedRuleSemantics {
    public String worldview() { return "test"; }
    public String validate(String reference, Role role) { return reference; }
    public String validateTyped(String reference, String type) {
      if ("test:Invalid".equals(reference)) throw new IllegalArgumentException("Invalid finding");
      return reference;
    }
    public String validateObservable(String expression) { throw new UnsupportedOperationException(); }
    public boolean validateAttribution(String bearer, List<String> predicates) { return true; }
    public boolean impliesAttributedPredicate(String asserted, String required, String bearer) {
      return treeImpliesGreen && "land:CoverPatch".equals(bearer)
          && "test:Tree".equals(asserted) && "test:Green".equals(required);
    }
  }

  private static PatternCatalog.Entry entry(String code, String finding) {
    var rule = new PatternRule(2, "land:ArealCoverage(test:Vegetation)",
        List.of(new PatternRule.Participant("patch", List.of(), "land:CoverPatch")), List.of(),
        new PatternRule.Qualification("patch", PatternRule.PredicateType.ATTRIBUTE, "test:" + finding, true,
            new PatternRule.Support("reference-patch", "reference-year", "patch-character")),
        new PatternRule.Provenance("urn:test", code, "Test rule"));
    return new PatternCatalog.Entry(code, code, null, code, null, List.of(), rule,
        PatternCatalog.EntryVerification.UNVERIFIED, PatternCatalog.DefinitionReview.DRAFT, List.of(), List.of());
  }

  private record Session(LandAuthority provider, String id, AuditStore store, String firstKey) implements AutoCloseable {
    @Override public void close() { provider.close(); }

    JsonNode query(String draft, String publishedFinding) throws Exception {
      var latest = publishedFinding == null ? null : new Authority.PreviewData("head",
          Map.of(CATALOG, Map.of(firstKey, CatalogRuleEditor.json(entry("First", publishedFinding).rule()))));
      var request = JSON.createObjectNode().put("operation", "describe").put("published", latest != null);
      var describe = JSON.readTree(provider.preview(id, "audit", request.toString(), null, latest));
      request.put("revision", describe.required("revision").asText()).put("sourceCatalog", CATALOG);
      if (draft == null) request.put("operation", "audit").put("targetCatalog", CATALOG);
      else request.put("operation", "test").put("sourceCode", "First")
          .put("draft", CatalogRuleEditor.json(entry("First", draft).rule()));
      return JSON.readTree(provider.preview(id, "audit", request.toString(), null, latest));
    }

    JsonNode audit(String publishedFinding) throws Exception { return query(null, publishedFinding); }

    void counts(long hits, long misses) {
      assertEquals(hits, store.hits(), "reused cells");
      assertEquals(misses, store.misses(), "recomputed cells");
    }
  }

  static LandAuthority.Bridge bridge(LandAuthority provider, String id) throws Exception {
    var method = LandAuthority.class.getDeclaredMethod("bridge", String.class);
    method.setAccessible(true);
    return (LandAuthority.Bridge) method.invoke(provider, id);
  }

  private Session open(String first, String scope, Map<String, Object> options) throws Exception {
    var catalog = new PatternCatalog(CATALOG, PatternCatalog.Domain.LULC, "v1", URI.create("urn:test"),
        List.of(entry("First", first), entry("Second", "Green")));
    var provider = new LandAuthority();
    provider.registerCatalog(catalog);
    provider.bindWorldview(new Vocabulary(ORIGINAL.equals(scope)));
    var parameters = new HashMap<String, Object>(options);
    parameters.put("urn", LandAuthority.URN);
    parameters.put("domain", "LULC");
    parameters.put("mode", "RULES");
    parameters.put("catalogs", List.of(CATALOG));
    var id = provider.configure(new Authority.ConfigurationRequest("test", "LAND", "land:LandCover", parameters));
    var binding = bridge(provider, id);
    var store = new AuditStore(directory, scope);
    binding.audit().attach(store);
    return new Session(provider, id, store, catalog.identityCode(catalog.entries().getFirst()));
  }

  static JsonNode status(LandAuthority provider, String id, String revision) throws Exception {
    var request = JSON.createObjectNode().put("revision", revision);
    var raw = provider.preview(id, "audit-status", request.toString(), null, null);
    var result = JSON.readTree(raw);
    assertEquals(revision, result.required("revision").asText());
    assertEquals(2, result.size());
    return result.required("cache");
  }

  static JsonNode pair(JsonNode cache, String source, String target) {
    for (var pair : cache.required("pairs")) {
      if (source.equals(pair.required("sourceCatalog").asText())
          && target.equals(pair.required("targetCatalog").asText())) return pair;
    }
    return null;
  }

  @Test void foregroundSelfComparisonIsVisibleWithoutAScheduledWarmup() throws Exception {
    try (var first = open("Tree", ORIGINAL, Map.of())) {
      var revision = first.audit(null).required("revision").asText();
      var cache = status(first.provider(), first.id(), revision);
      assertEquals("on-demand", cache.required("state").asText());
      assertEquals(0, cache.required("completed").intValue());
      var self = pair(cache, CATALOG, CATALOG);
      assertEquals(1, self.required("completed").intValue());
      assertEquals(1, self.required("total").intValue());
      first.counts(0, 4);
    }
  }

  @Test void statusIsReadOnlyAndRejectsOtherRevisionsAndRuleSources() throws Exception {
    try (var first = open("Tree", ORIGINAL, Map.of())) {
      var provider = first.provider();
      var id = first.id();
      var request = JSON.createObjectNode().put("operation", "describe");
      var info = JSON.readTree(provider.preview(id, "audit", request.toString(), null, null));
      var revision = info.required("revision").asText();
      assertEquals("on-demand", info.at("/cache/state").asText());
      assertEquals(info.required("cache"), status(provider, id, revision));
      assertThrows(java.util.ConcurrentModificationException.class, () -> status(provider, id, "old"));
      var invalid = JSON.createObjectNode().put("revision", revision).put("published", true).toString();
      assertThrows(Authority.PreviewInputException.class, () -> provider.preview(id, "audit-status", invalid, null, null));
      var published = new Authority.PreviewData("head", Map.of());
      assertFalse(JSON.readTree(provider.preview(id, "audit", request.put("published", true).toString(),
          null, published)).has("cache"));
      var bridge = bridge(provider, id);
      bridge.audit().queued();
      assertEquals("queued", status(provider, id, revision).required("state").asText());
      var cursor = new AuditPreview.Warmup(provider, bridge);
      assertFalse(cursor.test(() -> true));
      var starting = status(provider, id, revision);
      assertEquals("warming", starting.required("state").asText());
      assertEquals(1, starting.required("total").intValue());
      assertEquals(0, starting.required("completed").intValue());
      first.counts(0, 0);
      assertThrows(IllegalStateException.class, () -> cursor.test(() -> { throw new IllegalStateException(); }));
      assertEquals("failed", status(provider, id, revision).required("state").asText());
      assertEquals("0 1", first.audit(null).required("forward").get(0).asText());
      assertEquals("ready", status(provider, id, revision).required("state").asText());
    }
  }

  @Test void warmupResumesBetweenCellsAndOnlyPublishesACompletePage() throws Exception {
    try (var first = open("Tree", ORIGINAL, Map.of())) {
      var cursor = new AuditPreview.Warmup(first.provider(), bridge(first.provider(), first.id()));
      assertFalse(cursor.test(() -> true));
      first.counts(0, 0);
      assertFalse(cursor.test(() -> first.store().misses() == 2));
      first.counts(0, 2);
      var info = JSON.readTree(first.provider().preview(first.id(), "audit", "{\"operation\":\"describe\"}", null, null));
      assertTrue(info.required("cache").required("pairs").isEmpty());
      assertTrue(cursor.test(() -> false));
      first.counts(0, 4);
      assertEquals("0 1", first.audit(null).required("forward").get(0).asText());
      first.counts(0, 4); // First interactive request already has the in-memory page.
    }
    try (var restarted = open("Tree", ORIGINAL, Map.of())) {
      var cursor = new AuditPreview.Warmup(restarted.provider(), bridge(restarted.provider(), restarted.id()));
      assertTrue(cursor.test(() -> false));
      restarted.counts(4, 0);
      restarted.audit(null);
      restarted.counts(4, 0);
    }
  }

  @Test void aForegroundRequestNeverWaitsForAPartlyWarmedPage() throws Exception {
    var paused = new java.util.concurrent.CountDownLatch(1);
    var finish = new java.util.concurrent.CountDownLatch(1);
    try (var first = open("Tree", ORIGINAL, Map.of());
        var pool = java.util.concurrent.Executors.newFixedThreadPool(2)) {
      var cursor = new AuditPreview.Warmup(first.provider(), bridge(first.provider(), first.id()));
      var task = pool.submit(() -> cursor.test(() -> {
        if (first.store().misses() == 0) return false;
        paused.countDown();
        try { finish.await(10, java.util.concurrent.TimeUnit.SECONDS); }
        catch (InterruptedException error) { throw new AssertionError(error); }
        return true;
      }));
      try {
        assertTrue(paused.await(5, java.util.concurrent.TimeUnit.SECONDS));
        var page = pool.submit(() -> first.audit(null)).get(5, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals("0 1", page.required("forward").get(0).asText());
        var cache = status(first.provider(), first.id(), page.required("revision").asText());
        assertEquals("ready", cache.required("state").asText());
        assertEquals(1, cache.required("completed").intValue());
        first.counts(0, 5);
      } finally {
        finish.countDown();
      }
      assertFalse(task.get());
      assertTrue(cursor.test(() -> false)); // The foreground page wins.
      first.counts(0, 5);
    }
  }

  @Test void restartAndSingleAcceptedEditReuseOnlyUnaffectedCells() throws Exception {
    JsonNode before;
    try (var first = open("Shrub", ORIGINAL, Map.of())) {
      before = first.audit(null);
      first.counts(0, 4);
    }
    try (var restarted = open("Shrub", ORIGINAL, Map.of())) {
      var page = restarted.audit(null);
      assertNotEquals(before.get("revision"), page.get("revision"));
      assertEquals(before.required("forward"), page.required("forward"));
      assertEquals(before.required("reverse"), page.required("reverse"));
      restarted.counts(4, 0);
    }
    try (var edited = open("Tree", ORIGINAL, Map.of())) {
      var page = edited.audit(null);
      assertEquals("0 1", page.required("forward").get(0).asText());
      assertEquals("1 0", page.required("reverse").get(1).asText());
      edited.counts(1, 3);
    }
  }

  @Test void samePublicationLabelCannotHideAnEditOrSupplyAnInvalidOrDraftProof() throws Exception {
    try (var first = open("Grass", ORIGINAL, Map.of())) {
      first.audit("Shrub");
      first.counts(0, 4);
      var draft = first.query("Tree", "Shrub");
      assertTrue(draft.required("valid").asBoolean(), draft.toString());
      assertEquals(3, draft.required("checked").asInt());
      first.counts(0, 4);
    }
    try (var restarted = open("Grass", ORIGINAL, Map.of())) {
      var page = restarted.audit("Tree");
      assertEquals("0 1", page.required("forward").get(0).asText());
      restarted.counts(1, 3);
      var invalid = restarted.audit("Invalid");
      assertEquals("? ?", invalid.required("forward").get(0).asText());
      assertEquals("? 0", invalid.required("forward").get(1).asText());
      restarted.counts(2, 3);
      assertEquals(page.required("forward"), restarted.audit("Tree").required("forward"));
      restarted.counts(6, 3);
    }
  }

  @Test void coveragePolicyAndSemanticContentAreIndependentOfTheWorldviewName() throws Exception {
    try (var original = open("Tree", ORIGINAL, Map.of())) {
      assertEquals("0 1", original.audit(null).required("forward").get(0).asText());
      original.counts(0, 4);
    }
    try (var complete = open("Tree", ORIGINAL, Map.of("coverageComparison", "COMPLETE"))) {
      complete.audit(null);
      complete.counts(0, 4);
    }
    try (var policy = open("Tree", ORIGINAL, Map.of("mediation", Map.of("version", MediationPolicy.VERSION)))) {
      policy.audit(null);
      policy.counts(0, 4);
    }
    try (var revised = open("Tree", REVISED, Map.of())) {
      assertEquals("0 ?", revised.audit(null).required("forward").get(0).asText());
      revised.counts(0, 4);
    }
  }

  @Test void damagedBlockIsRepairedWithoutReusingAnInvalidDecision() throws Exception {
    JsonNode original;
    try (var first = open("Tree", ORIGINAL, Map.of())) {
      original = first.audit(null);
    }
    try (var files = Files.walk(directory)) {
      var row = files.filter(p -> p.toString().endsWith(".bin")).findFirst().orElseThrow();
      var bytes = Files.readAllBytes(row);
      bytes[bytes.length - 1] ^= 1;
      Files.write(row, bytes);
    }
    try (var repair = open("Tree", ORIGINAL, Map.of())) {
      var result = repair.audit(null);
      assertEquals(original.get("forward"), result.get("forward"));
      assertEquals(original.get("reverse"), result.get("reverse"));
      repair.counts(0, 4);
    }
    try (var restored = open("Tree", ORIGINAL, Map.of())) {
      assertEquals(original.get("forward"), restored.audit(null).get("forward"));
      restored.counts(4, 0);
    }
  }

  @Test void unwritableStorageDoesNotDisableTheLiveAudit() throws Exception {
    directory = Files.createFile(directory.resolve("not-a-directory"));
    try (var live = open("Tree", ORIGINAL, Map.of())) {
      assertEquals("0 1", live.audit(null).required("forward").get(0).asText());
      live.counts(0, 4);
    }
    assertThrows(IllegalArgumentException.class, () -> new AuditStore(directory, "imod"));
  }

  private static PatternCatalog.Entry nativeEntry(String code, String... parents) {
    var e = entry(code, "Green");
    return new PatternCatalog.Entry(e.alias(), e.label(), null, code, null, List.of(), e.rule(),
        e.entryVerification(), e.definitionReview(), List.of(), List.of(parents));
  }

  private static AuditStore.Window window(AuditStore store, LandAuthority.Bridge binding,
      List<PatternCatalog.Entry> entries) {
    var catalog = new PatternCatalog(EcosystemPreviewFixture.GET, PatternCatalog.Domain.ECOSYSTEM,
        "v1", URI.create("urn:test"), entries);
    var evidence = entries.stream().map(e ->
        new CrosswalkPreview.Evidence(PatternRuleYaml.canonical(e.rule()), e.rule(), null)).toList();
    return store.new Window(binding, "policy", catalog, catalog, evidence, evidence, entries, entries);
  }

  @Test void rowKeysFollowSourceCodesAndIndirectAncestryAcrossReordering() throws Exception {
    var root = nativeEntry("Root");
    var parent = nativeEntry("Parent", "Root");
    var child = nativeEntry("Child", "Parent");
    var decision = new AuditStore.Decision("1", "?", "0", "0");
    try (var first = open("Tree", ORIGINAL, Map.of())) {
      var scope = bridge(first.provider(), first.id());
      var original = window(first.store(), scope, List.of(root, parent, child));
      var left = original.row(2);
      var other = window(first.store(), scope, List.of(root, parent, child));
      var right = other.row(2);
      left.put(0, decision);
      right.put(1, decision);
      try (var pool = java.util.concurrent.Executors.newFixedThreadPool(2)) {
        var a = pool.submit(original::save);
        var b = pool.submit(other::save);
        a.get();
        b.get();
      }
      var reordered = window(new AuditStore(directory, ORIGINAL), scope, List.of(child, parent, root));
      assertEquals(decision, reordered.row(0).get(2));
      assertEquals(decision, reordered.row(0).get(1));
      var changed = window(new AuditStore(directory, ORIGINAL), scope,
          List.of(child, nativeEntry("Parent"), root));
      assertEquals(decision, changed.row(0).get(1));
      assertNull(changed.row(0).get(2), "Removing a grandparent must invalidate the indirect edge");
    }
  }
}
