package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/** Exercise the same compact, directional pages the Reasoner dashboard consumes. */
class AuditPreviewTest {
  private static final ObjectMapper JSON = new ObjectMapper();
  private static final String CLC = "corine_2018_rules_v1", IGBP = "igbp_modis61_rules_v1",
      WC = "worldcover_2021_rules_v1", LAND = "land_dependencies_v1", NLCD = "nlcd_us_rules_v1";
  private static final List<String> ALL_RULES = List.of(CLC, IGBP, WC, LAND, NLCD);
  private static final Map<String, String> PREFIX = Map.of(CLC, "CLC-", IGBP, "IGBP-", WC, "WC-");
  private static LandAuthority authority;
  private static Authority.ConfigurationRequest request;
  private static View accepted;

  private static String resource(String path) throws Exception {
    try (var in = AuditPreviewTest.class.getResourceAsStream(path)) {
      return new String(Objects.requireNonNull(in).readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  @BeforeAll static void configure() throws Exception {
    var vocabulary = LandCoverPrototypeTest.parseVocabulary(resource("/vocabularies/landcover.kwv"));
    authority = new LandAuthority();
    authority.bindWorldview(vocabulary);
    request = new Authority.ConfigurationRequest(vocabulary.worldview(), "LAND", "land:LandCover",
        Map.of("urn", LandAuthority.URN, "domain", "LULC", "mode", "RULES", "coverageComparison", "COMPLETE",
            "catalogs", List.of(CLC, IGBP, WC, LAND)));
    accepted = new View(authority, authority.configure(request), null);
  }

  @AfterAll static void release() {
    authority.close();
  }

  private record Cell(String source, String target, String forward, String reverse) {
    boolean matches() { return Character.isDigit(forward.charAt(0)); }
    boolean reverseMatches() { return Character.isDigit(reverse.charAt(0)); }
    boolean self() { return source.equals(target); }
  }

  private record View(LandAuthority provider, String id, Authority.PreviewData latest) {
    JsonNode send(ObjectNode request) throws Exception {
      return JSON.readTree(provider.preview(id, "audit", request.toString(), null, latest));
    }

    JsonNode describe() throws Exception {
      return send(JSON.createObjectNode().put("operation", "describe"));
    }

    ObjectNode query(JsonNode descriptor, String source, String target) {
      return JSON.createObjectNode().put("operation", "audit").put("revision", descriptor.required("revision").asText())
          .put("published", descriptor.required("published").asBoolean()).put("bundled", descriptor.required("bundled").asBoolean())
          .put("sourceCatalog", source).put("targetCatalog", target);
    }

    List<Cell> grid(JsonNode descriptor, String source, String target) throws Exception {
      var sourceEntries = entries(descriptor, source);
      var targetEntries = entries(descriptor, target);
      int rows = descriptor.required("pageRows").asInt(), columns = descriptor.required("pageColumns").asInt();
      assertTrue(rows > 0 && columns > 0 && rows * columns <= 576);
      var result = new ArrayList<Cell>();
      for (int i = 0; i < sourceEntries.size(); i += rows) {
        for (int j = 0; j < targetEntries.size(); j += columns) {
          var page = send(query(descriptor, source, target).put("sourceOffset", i).put("targetOffset", j));
          assertEquals(descriptor.required("revision"), page.required("revision"));
          assertEquals(descriptor.required("policyFingerprint"), page.required("policyFingerprint"));
          assertEquals(i, page.required("sourceOffset").asInt());
          assertEquals(j, page.required("targetOffset").asInt());
          assertEquals(Math.min(rows, sourceEntries.size() - i), page.required("forward").size());
          assertEquals(page.get("forward").size(), page.required("reverse").size());
          for (int r = 0; r < page.get("forward").size(); r++) {
            var forward = page.get("forward").get(r).asText().split(" ");
            var reverse = page.get("reverse").get(r).asText().split(" ");
            assertEquals(Math.min(columns, targetEntries.size() - j), forward.length);
            assertEquals(forward.length, reverse.length);
            for (int c = 0; c < forward.length; c++)
              result.add(new Cell(sourceEntries.get(i + r).required("code").asText(),
                  targetEntries.get(j + c).required("code").asText(), forward[c], reverse[c]));
          }
        }
      }
      assertEquals(sourceEntries.size() * targetEntries.size(), result.size());
      return result;
    }
  }

  private static JsonNode entries(JsonNode descriptor, String id) {
    for (var c : descriptor.required("catalogs")) if (c.required("id").asText().equals(id)) return c.required("entries");
    throw new AssertionError(id);
  }

  @Test void stageSixDependenciesAndPeerDecisions() throws Exception {
    var descriptor = accepted.describe();
    assertEquals("COMPLETE", descriptor.required("coverageComparison").asText());
    assertEquals(4, descriptor.required("catalogs").size());
    assertFalse(descriptor.required("published").asBoolean());
    assertFalse(descriptor.required("bundled").asBoolean());
    assertFalse(descriptor.required("publishedAvailable").asBoolean());
    var expected = new TreeMap<String, Set<String>>();
    for (var line : resource("/land-dependencies.tsv").lines().skip(1).toList()) {
      var cells = line.split("\t");
      expected.put(cells[1], Set.of(cells[3].split(" ")));
    }
    var matches = new TreeMap<String, Set<String>>();
    var reverse = new TreeSet<String>();
    var peers = new ArrayList<Cell>();
    for (var id : PREFIX.keySet()) {
      peers.addAll(accepted.grid(descriptor, id, id));
      for (var cell : accepted.grid(descriptor, id, LAND)) {
        var source = PREFIX.get(id) + cell.source;
        if (cell.matches()) matches.computeIfAbsent(cell.target, k -> new TreeSet<>()).add(source);
        if (cell.reverseMatches()) reverse.add(cell.target + " -> " + source);
      }
    }
    assertEquals(expected, matches);
    assertEquals(188, matches.values().stream().mapToInt(Set::size).sum());
    assertEquals(Set.of("DenseTallTrees -> WC-10"), reverse);
    assertEquals(72, peers.stream().filter(c -> c.self() && c.forward.equals("0") && c.reverse.equals("0")).count());
    assertEquals(76, peers.stream().filter(c -> c.forward.equals("D")).count());
    assertEquals(2198, peers.stream().filter(c -> c.forward.equals("X")).count());

    var seed = authority.getCatalogs().get(LAND);
    var classes = entries(descriptor, LAND);
    for (int i = 0; i < classes.size(); i++)
      assertEquals(JSON.valueToTree(seed.entries().get(i).classParents()), classes.get(i).required("parents"));
    var hierarchy = accepted.grid(descriptor, LAND, LAND);
    assertEquals(48, hierarchy.stream().filter(c -> c.self() && c.forward.equals("0")).count());
    assertEquals(53, hierarchy.stream().filter(c -> !c.self() && c.matches()).count());
    assertEquals(53, hierarchy.stream().filter(c -> !c.self() && c.reverseMatches()).count());
  }

  @Test void draftOffersTypedTemplatesAndReportsNewPeerMatches() throws Exception {
    var query = accepted.query(accepted.describe(), CLC, null).put("operation", "edit").put("sourceCode", "111");
    var editor = accepted.send(query);
    var catalog = authority.getCatalogs().get(CLC);
    assertEquals(catalog.identityCode(CrosswalkPreview.entry(catalog, "111")), editor.required("entryId").asText());
    var minimum = editor.at("/rule/criteria/children/1/minimum");
    assertTrue(minimum.isTextual());
    assertEquals("0.8", minimum.asText());
    var kinds = new HashSet<String>();
    for (var option : editor.required("vocabulary")) {
      String kind = option.required("kind").asText();
      kinds.add(kind);
      if ("composition".equals(kind))
        assertEquals(option.required("reference"), option.at("/template/composition"));
      else assertEquals(kind, option.at("/template/kind").asText());
    }
    assertTrue(kinds.containsAll(List.of("qualification", "composition", "constraint")));
    var replacement = CatalogRuleEditor.json(CrosswalkPreview.entry(catalog, "112").rule());
    var result = accepted.send(query.deepCopy().put("operation", "test").put("draft", replacement));
    assertEquals(239, result.required("checked").asInt());
    assertTrue(result.required("valid").asBoolean(), () -> result.get("errors").toString());
    assertTrue(result.required("issues").toString().contains("Admitted peer"));
    assertEquals(editor, accepted.send(query));
  }

  @Test void draftChecksLastWitnessLastRequestAndAncestryAcrossAllSelectedCatalogs() throws Exception {
    var coverage = accepted.query(accepted.describe(), CLC, null).put("operation", "test").put("sourceCode", "122")
        .put("draft", CatalogRuleEditor.json(CrosswalkPreview.entry(authority.getCatalogs().get(CLC), "511").rule()));
    var report = accepted.send(coverage);
    assertEquals("TransportNetwork", report.at("/lostWitnesses/0/code").asText());
    assertTrue(report.required("lostCoverage").isEmpty());
    coverage.put("sourceCatalog", LAND).put("sourceCode", "TransportNetwork")
        .put("draft", CatalogRuleEditor.json(CrosswalkPreview.entry(authority.getCatalogs().get(LAND), "Peat").rule()));
    var broken = accepted.send(coverage);
    assertFalse(broken.required("valid").asBoolean());
    assertEquals(CLC, broken.at("/lostCoverage/0/catalog").asText());
    assertEquals("122", broken.at("/lostCoverage/0/code").asText());
    assertTrue(broken.required("lostWitnesses").isEmpty());
    var closure = accepted.send(coverage.put("sourceCode", "Vegetation"));
    assertTrue(closure.required("issues").toString().contains("Missing ancestor"));
  }

  @Test void testingPublishedRulesAlsoChecksTheActiveSaveGate() throws Exception {
    var shared = authority.getCatalogs().get(LAND);
    var peat = CrosswalkPreview.entry(shared, "Peat");
    var road = CrosswalkPreview.entry(shared, "TransportNetwork");
    // Swapping the two independent roots is well-formed only after both edits land.
    var latest = new Authority.PreviewData("pending",
        Map.of(LAND, Map.of(shared.identityCode(peat), CatalogRuleEditor.json(road.rule()))));
    var view = new View(authority, accepted.id, latest);
    var published = view.send(JSON.createObjectNode().put("operation", "describe").put("published", true));
    var report = view.send(view.query(published, LAND, null).put("operation", "test")
        .put("sourceCode", road.sourceCode()).put("draft", CatalogRuleEditor.json(peat.rule())));
    assertFalse(report.required("valid").asBoolean());
    assertTrue(report.at("/errors/0").asText().contains("active catalog"));
  }

  private static Authority.PreviewData edit(LandAuthority provider) {
    var catalog = provider.getCatalogs().get(CLC);
    var urban = CrosswalkPreview.entry(catalog, "111");
    var replacement = CatalogRuleEditor.json(CrosswalkPreview.entry(provider.getCatalogs().get(IGBP), "13").rule());
    return new Authority.PreviewData("edited", Map.of(CLC, Map.of(catalog.identityCode(urban), replacement)),
        Map.of(CLC, "corine", IGBP, "igbp"));
  }

  @Test void publishedOverridesAreExplicitAndRevisionBound() throws Exception {
    var view = new View(authority, accepted.id, edit(authority));
    var initial = view.describe();
    assertTrue(initial.required("publishedAvailable").asBoolean());
    assertFalse(initial.required("published").asBoolean());
    var query = view.query(initial, CLC, IGBP).put("operation", "detail").put("sourceCode", "111").put("targetCode", "13");
    var original = view.send(query);
    assertTrue(original.at("/forward/distance").asInt() > 0);
    assertEquals("INCOMPATIBLE", original.at("/reverse/status").asText());
    assertEquals(initial.get("policyFingerprint"), original.get("policyFingerprint"));
    assertEquals(initial.get("revision"), original.get("revision"));
    var published = view.send(JSON.createObjectNode().put("operation", "describe").put("published", true));
    assertNotEquals(initial.get("revision"), published.get("revision"));
    assertEquals(initial.get("catalogs"), published.get("catalogs"));
    query.put("published", true);
    assertThrows(ConcurrentModificationException.class, () -> view.send(query));
    query.put("revision", published.required("revision").asText());
    var changed = view.send(query);
    assertEquals("EQUIVALENT", changed.at("/exact/status").asText());
    assertEquals(0, changed.at("/forward/distance").asInt(-1));
    assertEquals(0, changed.at("/reverse/distance").asInt(-1));
    assertEquals(changed.at("/source/criteria"), changed.at("/target/criteria"));
    assertEquals(initial.get("policyFingerprint"), changed.get("policyFingerprint"));
    var newer = new View(authority, accepted.id, new Authority.PreviewData("newer", Map.of()));
    assertThrows(ConcurrentModificationException.class, () -> newer.send(query));
    assertThrows(Authority.PreviewInputException.class, () -> view.send(query.deepCopy().put("sourceCatalog", "corine")));
    assertEquals(original, accepted.send(query.put("published", false).put("revision", initial.get("revision").asText())));
  }

  @Test void rejectUnselectedInputsAndUnavailableWorldviews() throws Exception {
    var page = accepted.query(accepted.describe(), CLC, IGBP);
    for (var bad : List.of(page.deepCopy().put("policy", "disabled"), page.deepCopy().put("published", true),
        page.deepCopy().put("basis", "interpretations"), page.deepCopy().put("sourceCatalog", NLCD),
        page.deepCopy().put("targetOffset", 17), page.deepCopy().put("sourceOffset", -1),
        page.deepCopy().put("sourceOffset", 0.5), page.deepCopy().put("published", "true"),
        page.deepCopy().put("published", true).put("bundled", true)))
      assertThrows(Authority.PreviewInputException.class, () -> accepted.send(bad), bad::toString);
    assertThrows(ConcurrentModificationException.class, () -> accepted.send(page.deepCopy().put("revision", "old")));
    var pending = new View(authority, authority.prepareConfiguration(request), null);
    assertThrows(Authority.PreviewInputException.class, pending::describe);
    var ecosystem = new Authority.ConfigurationRequest(request.worldview(), "ECOSYSTEM", "land:LandCover",
        Map.of("urn", LandAuthority.URN, "domain", "ECOSYSTEM", "mode", "ENTRY_ONLY"));
    var entries = new View(authority, authority.configure(ecosystem), null);
    assertThrows(Authority.PreviewInputException.class, entries::describe);
    var before = accepted.describe();
    var failure = assertThrows(Authority.PreviewInputException.class,
        () -> accepted.send(JSON.createObjectNode().put("operation", "describe").put("bundled", true)));
    assertTrue(failure.getMessage().contains("AgriculturalUse"), failure::getMessage);
    assertEquals(before, accepted.describe());
    assertTrue(authority.getCatalogs().containsKey(NLCD));
    assertEquals(Set.of(CLC, IGBP, WC, LAND), authority.getCodelists(accepted.id).keySet());
  }

  @Test void malformedPublishedRuleRemainsInspectableAsUnknown() throws Exception {
    var catalog = authority.getCatalogs().get(CLC);
    var entry = catalog.entries().getFirst();
    var data = new Authority.PreviewData("broken", Map.of(CLC, Map.of(catalog.identityCode(entry), "{}")));
    var view = new View(authority, accepted.id, data);
    var descriptor = view.send(JSON.createObjectNode().put("operation", "describe").put("published", true));
    var query = view.query(descriptor, CLC, IGBP);
    assertTrue(view.send(query).at("/forward/0").asText().startsWith("? "));
    var detail = view.send(query.put("operation", "detail").put("sourceCode", entry.sourceCode()).put("targetCode", "13"));
    assertEquals("UNKNOWN", detail.at("/forward/status").asText());
    assertFalse(detail.at("/exact/explanations/0").asText().isBlank());
    assertEquals(entry.alias(), detail.at("/source/alias").asText());
    assertEquals("", detail.at("/source/criteria").asText());
    assertEquals("", detail.at("/source/composition").asText());
  }

  @Test void bindingAdvisoriesApplyToBothDirectionsWithoutHidingNativeContradictions() throws Exception {
    var selector = Map.of("observable", "land:ShrubFraction", "unit", "1",
        "support", Map.of("space", "reference-patch", "time", "reference-year", "aggregation", "area-fraction"));
    var params = new LinkedHashMap<>(request.parameters());
    params.put("catalogs", List.of(IGBP));
    params.put(QuantitativeComparisonPolicy.PARAMETER, Map.of(
        "version", QuantitativeComparisonPolicy.VERSION, "advisory", List.of(selector)));
    var configured = authority.configure(new Authority.ConfigurationRequest(
        request.worldview(), request.name(), request.rootIdentity(), params));
    var view = new View(authority, configured, null);
    var descriptor = view.describe();
    assertNotEquals(accepted.describe().get("policyFingerprint"), descriptor.get("policyFingerprint"));
    var query = view.query(descriptor, IGBP, IGBP).put("sourceOffset", 5).put("targetOffset", 6);
    var page = view.send(query);
    var catalog = authority.getCatalogs().get(IGBP);
    var left = catalog.identityCode(CrosswalkPreview.entry(catalog, "6"));
    var right = catalog.identityCode(CrosswalkPreview.entry(catalog, "7"));
    assertEquals("0", page.at("/forward/0").asText().split(" ")[0]);
    assertEquals("0", page.at("/reverse/0").asText().split(" ")[0]);
    assertEquals(0, authority.semanticDistance(configured, right, left).distance());
    assertEquals(0, authority.semanticDistance(configured, left, right).distance());
    var detail = view.send(query.put("operation", "detail").put("sourceCode", "6").put("targetCode", "7"));
    assertEquals(page.get("policyFingerprint"), detail.get("policyFingerprint"));
    assertEquals("EQUIVALENT", detail.at("/exact/status").asText());
    assertEquals("DISJOINT", detail.at("/nativeExact/status").asText());
  }

  private static Authority.ConfigurationRequest allRules(String worldview) {
    var parameters = new LinkedHashMap<>(request.parameters());
    parameters.put("catalogs", ALL_RULES);
    return new Authority.ConfigurationRequest(worldview, request.name(), request.rootIdentity(), parameters);
  }

  private static void assertAllRules(View view) {
    var lists = view.provider.getCodelists(view.id);
    assertEquals(Set.copyOf(ALL_RULES), lists.keySet());
    assertEquals(140, lists.values().stream().mapToInt(list -> list.size()).sum());
    for (var id : ALL_RULES)
      for (var entry : view.provider.getCatalogs().get(id).entries())
        assertEquals(entry.definitionCode(), lists.get(id).value(entry.alias()), id + "/" + entry.sourceCode());
  }

  @Test void allRuleAliasesSurviveSnapshotReplayPendingHostValidation() {
    var binding = allRules(request.worldview());
    var snapshot = EntrySnapshotCodec.capture(binding, ALL_RULES.stream().map(authority.getCatalogs()::get).toList());
    try (var reader = new LandAuthority()) {
      var replay = new View(reader, reader.restoreConfiguration(binding, snapshot), null);
      assertAllRules(replay);
      assertThrows(Authority.PreviewInputException.class, replay::describe);
    }
  }

  @Test @EnabledIfSystemProperty(named = "land.ontology", matches = ".+")
  void warmupStartsWithWorldCoverThenModisAndCountsEveryLandPage() throws Exception {
    var vocabulary = LandCoverPrototypeTest.parseVocabulary(Files.readString(Path.of(System.getProperty("land.ontology"))));
    try (var provider = new LandAuthority()) {
      provider.bindWorldview(vocabulary);
      var id = provider.configure(allRules(vocabulary.worldview()));
      var view = new View(provider, id, null);
      var revision = view.describe().required("revision").asText();
      var cursor = new AuditPreview.Warmup(provider, PersistentAuditTest.bridge(provider, id));
      assertFalse(cursor.test(() -> true));
      var initial = PersistentAuditTest.status(provider, id, revision);
      assertEquals(39, initial.required("total").intValue());
      assertTrue(initial.required("pairs").isEmpty());
      assertEquals(WC, initial.required("sourceCatalog").asText());
      assertEquals(LAND, initial.required("targetCatalog").asText());
      assertFalse(cursor.test(() -> false));
      var modis = PersistentAuditTest.status(provider, id, revision);
      assertEquals(IGBP, modis.required("sourceCatalog").asText());
      assertEquals(1, modis.required("completed").intValue());
      var worldCover = PersistentAuditTest.pair(modis, WC, LAND);
      assertEquals(1, worldCover.required("completed").intValue());
      assertEquals(1, worldCover.required("total").intValue());
      assertNull(PersistentAuditTest.pair(modis, LAND, WC));
      assertNull(PersistentAuditTest.pair(modis, IGBP, LAND));
      for (int i = 2; i <= 39; i++) {
        assertEquals(i == 39, cursor.test(() -> false));
        var progress = PersistentAuditTest.status(provider, id, revision);
        assertEquals(i, progress.required("completed").intValue());
        var igbp = PersistentAuditTest.pair(progress, IGBP, LAND);
        assertEquals(Math.min(2, i - 1), igbp.required("completed").intValue());
        assertEquals(2, igbp.required("total").intValue());
        if (i == 39) assertEquals(15, progress.required("pairs").size());
        assertEquals(i == 39 ? "ready" : "warming", progress.required("state").asText());
      }
    }
  }

  /** Run with the same full Stage 6 candidate as NlcdTransferAudit. */
  @Test @EnabledIfSystemProperty(named = "land.ontology", matches = ".+")
  void bundledTransferUsesProviderSeedsWithoutPublishingOrChangingAcceptedRules() throws Exception {
    var vocabulary = LandCoverPrototypeTest.parseVocabulary(Files.readString(Path.of(System.getProperty("land.ontology"))));
    try (var provider = new LandAuthority()) {
      provider.bindWorldview(vocabulary);
      var overrides = edit(provider);
      var parameters = new LinkedHashMap<>(request.parameters());
      parameters.put("catalogs", List.of(CLC, IGBP));
      parameters.put("repositoryEntryDefinitions", overrides.entryDefinitions());
      var binding = new Authority.ConfigurationRequest(vocabulary.worldview(), "LAND", "land:LandCover", parameters);
      var view = new View(provider, provider.configure(binding), overrides);
      var before = view.describe();
      var query = view.query(before, CLC, IGBP).put("operation", "detail").put("sourceCode", "111").put("targetCode", "13");
      var acceptedEdit = view.send(query);
      assertEquals("EQUIVALENT", acceptedEdit.at("/exact/status").asText());
      var describe = JSON.createObjectNode().put("operation", "describe").put("bundled", true);
      var review = view.send(describe);
      assertEquals(5, review.required("catalogs").size());
      assertTrue(review.required("bundled").asBoolean());
      assertFalse(review.required("published").asBoolean());
      assertEquals(before.get("policyFingerprint"), review.get("policyFingerprint"));
      assertNotEquals(before.get("revision"), review.get("revision"));
      var detail = query.deepCopy().put("bundled", true).put("revision", review.get("revision").asText());
      assertTrue(view.send(detail).at("/forward/distance").asInt() > 0);
      assertThrows(ConcurrentModificationException.class, () -> view.send(detail.deepCopy().put("bundled", false)));

      var peers = view.grid(review, NLCD, NLCD);
      var coverage = view.grid(review, NLCD, LAND);
      var active = new View(provider, provider.configure(allRules(vocabulary.worldview())), null);
      assertAllRules(active);
      var selected = active.describe();
      assertFalse(selected.required("bundled").asBoolean());
      assertEquals(5, selected.required("catalogs").size());
      assertEquals(peers, active.grid(selected, NLCD, NLCD));
      assertEquals(coverage, active.grid(selected, NLCD, LAND));
      assertEquals(20, peers.stream().filter(c -> c.self() && c.forward.equals("0")).count());
      assertEquals(22, peers.stream().filter(c -> c.forward.equals("D")).count());
      assertEquals(358, peers.stream().filter(c -> c.forward.equals("X")).count());
      assertEquals(0, peers.stream().filter(c -> c.forward.equals("?")).count());
      assertEquals(51, coverage.stream().filter(Cell::matches).count());
      assertEquals(54, coverage.stream().filter(c -> c.forward.equals("?")).count());
      assertEquals(23, coverage.stream().filter(c -> c.reverse.equals("?")).count());
      assertEquals(List.of(new Cell("12", "PerennialSnowOrIce", "0", "0")),
          coverage.stream().filter(Cell::reverseMatches).toList());
      for (var line : resource("/nlcd-current.tsv").lines().skip(1).toList()) {
        var fields = line.split("\t");
        assertEquals(fields[1], recorded(peers, fields[0], true), line);
        assertEquals(fields[2], recorded(coverage, fields[0], false), line);
      }
      assertEquals(acceptedEdit, view.send(query));
      assertEquals(before, view.describe());
      assertTrue(provider.getCatalogs().containsKey(NLCD));
      assertEquals(Set.of(CLC, IGBP), provider.getCodelists(view.id).keySet());
      provider.releaseConfiguration(view.id);
      assertThrows(IllegalArgumentException.class, view::describe);
      var replacement = new View(provider, provider.configure(binding), null);
      assertThrows(ConcurrentModificationException.class, () -> replacement.send(detail));
    }
  }

  private static String recorded(List<Cell> cells, String source, boolean peers) {
    var result = new StringJoiner(" ").setEmptyValue("-");
    for (var cell : cells)
      if (cell.source.equals(source) && !cell.self() && (cell.matches() || peers && cell.forward.equals("?")))
        result.add(cell.target + "=" + cell.forward);
    return result.toString();
  }
}
