package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.integratedmodelling.klab.api.knowledge.Concept;
import org.integratedmodelling.klab.api.knowledge.Observable;
import org.integratedmodelling.klab.api.knowledge.SemanticType;
import org.integratedmodelling.klab.api.services.Authority;
import org.integratedmodelling.klab.api.services.Reasoner;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class PublishedRuleMediationTest {
  private static final String CLC = "corine_2018_rules_v1";
  private static final String IGBP = "igbp_modis61_rules_v1";
  private static final String WC = "worldcover_2021_rules_v1";
  private static LandCoverPrototypeTest.Vocabulary vocabulary;

  @BeforeAll static void loadVocabulary() throws Exception {
    try (var in = PublishedRuleMediationTest.class.getResourceAsStream("/vocabularies/landcover.kwv")) {
      vocabulary = LandCoverPrototypeTest.parseVocabulary(new String(in.readAllBytes(), StandardCharsets.UTF_8));
    }
  }

  private static String pinned(LandAuthority provider, String catalogId, String code) {
    var catalog = provider.getCatalogs().get(catalogId);
    return catalog.identityCode(catalog.entries().stream()
        .filter(e -> e.sourceCode().equals(code)).findFirst().orElseThrow());
  }

  @Test void flatClassificationsHaveZeroSelfDistanceAndNoNewPeerConflicts() throws Exception {
    try (var provider = new LandAuthority()) {
      provider.bindWorldview(vocabulary);
      var id = provider.configure(new Authority.ConfigurationRequest(vocabulary.worldview(), "LAND", "land:LandCover",
          Map.of("urn", LandAuthority.URN, "domain", "LULC", "mode", "RULES", "catalogs", LandMediationAudit.CATALOGS,
              LandAuthority.COVERAGE_COMPARISON, "COMPLETE")));
      LandMediationAudit.checkBundledClassifications(provider, id);
    }
  }

  @Test void mixedCanopiesRetainBothSharesAndChannelsRetainBothQualifiers() {
    try (var provider = new LandAuthority()) {
      provider.bindWorldview(vocabulary);
      var id = provider.configure(new Authority.ConfigurationRequest(vocabulary.worldview(), "LAND", "land:LandCover",
          Map.of("urn", LandAuthority.URN, "domain", "LULC", "mode", "RULES", "catalogs", LandMediationAudit.CATALOGS,
              LandAuthority.COVERAGE_COMPARISON, "COMPLETE")));
      var tree = pinned(provider, WC, "10");
      var mixedHabit = pinned(provider, IGBP, "5");
      var mixedForm = pinned(provider, CLC, "313");
      assertEquals(4, provider.semanticDistance(id, tree, mixedHabit).distance());
      assertEquals(Authority.DistanceStatus.UNKNOWN, provider.semanticDistance(id, mixedHabit, tree).status());
      assertEquals(Authority.DistanceStatus.UNKNOWN, provider.semanticDistance(id, tree, mixedForm).status());
      assertEquals(Authority.DistanceStatus.UNKNOWN, provider.semanticDistance(id, mixedForm, mixedHabit).status());
      assertEquals(Authority.DistanceStatus.UNKNOWN, provider.semanticDistance(id, mixedHabit, mixedForm).status());
      checkRequiredPair(provider, id, CLC, "313", "land:BroadleafCrownShare", "land:ConiferCrownShare");
      checkRequiredPair(provider, id, IGBP, "5", "land:EvergreenCrownShare", "land:DeciduousCrownShare");
      checkRequiredPair(provider, id, CLC, "522", "land:RiverMouth", "land:TidalInfluence");
      assertEquals(Authority.DistanceStatus.INCOMPATIBLE, provider.semanticDistance(id,
          pinned(provider, CLC, "522"), pinned(provider, CLC, "511")).status());
    }
  }

  private static void checkRequiredPair(LandAuthority provider, String id, String catalog, String code,
      String first, String second) {
    var target = pinned(provider, catalog, code);
    var rule = PatternRuleYaml.decode(provider.reconcile(id, Map.of("catalog", catalog, "code", code)).getId());
    var all = (PatternRule.Group) rule.criteria();
    assertEquals(PatternRule.Logic.ALL, all.operator());
    for (var omit : List.of(first, second)) {
      var remaining = all.children().stream().filter(c -> !(c instanceof PatternRule.Qualification q && q.predicate().equals(omit))
          && !(c instanceof PatternRule.Constraint x && x.observable().equals(omit))).toList();
      assertEquals(all.children().size() - 1, remaining.size(), omit);
      var weaker = new PatternRule(2, rule.composition(), rule.participants(), rule.profiles(),
          remaining.size() == 1 ? remaining.getFirst() : new PatternRule.Group(PatternRule.Logic.ALL, 0, remaining),
          rule.provenance());
      assertTrue(provider.validateRule(id, weaker).ready(), omit);
      var candidate = PatternRuleYaml.canonical(weaker);
      assertEquals(Authority.DistanceStatus.UNKNOWN, provider.semanticDistance(id, target, candidate).status(), omit);
      assertEquals(Authority.DistanceStatus.COMPATIBLE, provider.semanticDistance(id, candidate, target).status(), omit);
    }
  }

  @Test void selectedEntriesAndRulesMediateInBothPositionsWithoutChangingSourceAncestry() {
    try (var provider = new LandAuthority()) {
      provider.bindWorldview(vocabulary);
      var id = provider.configure(new Authority.ConfigurationRequest(vocabulary.worldview(), "LAND", "land:LandCover",
          Map.of("urn", LandAuthority.URN, "domain", "LULC", "mode", "RULES", "catalogs", List.of(CLC, IGBP),
              LandAuthority.COVERAGE_COMPARISON, "COMPLETE", "mediation", Map.of("version", MediationPolicy.VERSION))));
      var urban = pinned(provider, CLC, "111");
      var built = pinned(provider, IGBP, "13");
      var urbanRule = provider.reconcile(id, Map.of("catalog", CLC, "code", "111")).getId();
      var builtRule = provider.reconcile(id, Map.of("catalog", IGBP, "code", "13")).getId();
      assertTrue(urbanRule.startsWith(PatternRuleYaml.PREFIX));
      assertTrue(builtRule.startsWith(PatternRuleYaml.PREFIX));
      assertEquals(PatternComparison.Status.UNKNOWN, provider.compareIdentities(id, built, urban).status());
      int expected = provider.semanticDistance(id, builtRule, urbanRule).distance();
      assertTrue(expected > 0);
      for (var target : List.of(built, builtRule)) {
        for (var candidate : List.of(urban, urbanRule)) {
          assertEquals(expected, provider.semanticDistance(id, target, candidate).distance());
          assertEquals(Authority.DistanceStatus.INCOMPATIBLE,
              provider.semanticDistance(id, candidate, target).status());
          assertEquals(Authority.Subsumption.SUBSUMES, provider.subsumption(id, target, candidate));
          assertEquals(Authority.Subsumption.INCOMPATIBLE, provider.subsumption(id, candidate, target));
          var result = provider.mediate(id, target, candidate);
          assertTrue(result.rightAdmittedForLeft());
          assertFalse(result.leftAdmittedForRight());
          assertEquals(target, result.leftIdentity());
          assertEquals(candidate, result.rightIdentity());
        }
      }
      var unselected = pinned(provider, WC, "50");
      var key = CatalogEntryId.decode(urban);
      var stale = new CatalogEntryId(CLC, key.revision(), "unselected-edition", key.sourceCode()).code();
      for (var invalid : List.of(unselected, stale, "entry1:invalid")) {
        assertEquals(Authority.DistanceStatus.UNKNOWN, provider.semanticDistance(id, built, invalid).status());
        assertEquals(Authority.Subsumption.UNKNOWN, provider.subsumption(id, invalid, built));
      }
    }
  }

  @Test void advisoryProjectionAdmitsAnEntryWithoutProvingStrictSubsumption() {
    try (var provider = new LandAuthority()) {
      provider.bindWorldview(vocabulary);
      var advisory = Map.of("observable", "land:PerennialSnowIceFraction", "unit", "1",
          "support", Map.of("space", "reference-patch", "time", "reference-year",
              "aggregation", "annual-minimum-area-fraction"));
      var id = provider.configure(new Authority.ConfigurationRequest(vocabulary.worldview(), "LAND", "land:LandCover",
          Map.of("urn", LandAuthority.URN, "domain", "LULC", "mode", "RULES", "catalogs", List.of(CLC, WC),
              LandAuthority.COVERAGE_COMPARISON, "COMPLETE", QuantitativeComparisonPolicy.PARAMETER,
              Map.of("version", QuantitativeComparisonPolicy.VERSION, "advisory", List.of(advisory)))));
      var glacier = pinned(provider, CLC, "335");
      var snow = pinned(provider, WC, "70");
      assertEquals(0, provider.semanticDistance(id, glacier, snow).distance());
      assertEquals(Authority.Subsumption.UNKNOWN, provider.subsumption(id, glacier, snow));
      assertEquals(Authority.Subsumption.SUBSUMES, provider.subsumption(id, snow, glacier));
    }
  }

  @Test void replayUsesPublishedOverrideOnlyAfterValidationAndPreservesBothSourceIds() {
    try (var producer = new LandAuthority(); var reader = new LandAuthority()) {
      var source = producer.getCatalogs().get(CLC);
      var entries = source.entries().stream().filter(e -> List.of("123", "124").contains(e.sourceCode())).toList();
      var catalog = new PatternCatalog("transport_fixture", source.domain(), source.version(), source.source(), entries);
      producer.registerCatalog(catalog);
      var port = pinned(producer, catalog.id(), "123");
      var airport = pinned(producer, catalog.id(), "124");
      // Both seeds now mention AirTransport (the port excludes it). Bind the
      // earlier water-only interpretation to both published IDs. This host
      // deliberately cannot resolve a predicate from either original.
      var portRule = entries.stream().filter(e -> e.sourceCode().equals("123")).findFirst().orElseThrow().rule();
      var water = ((PatternRule.Group) portRule.criteria()).children().stream()
          .filter(c -> c instanceof PatternRule.Qualification q && q.predicate().equals("land:WaterTransport"))
          .findFirst().orElseThrow();
      var replacement = CatalogRuleEditor.json(new PatternRule(portRule.schemaVersion(), portRule.composition(),
          portRule.participants(), portRule.profiles(), water, new PatternRule.Provenance(
              portRule.provenance().source(), "123", "Original water transport criterion")));
      var request = new Authority.ConfigurationRequest("test", "LAND", "land:LandCover",
          Map.of("urn", LandAuthority.URN, "mode", "RULES", "domain", "LULC", "catalogs", List.of(catalog.id()),
              "repositoryEntryDefinitions", Map.of(catalog.id(), Map.of(port, replacement, airport, replacement))));
      var id = producer.prepareConfiguration(request);
      producer.validateConfiguration(id, transportReasoner());
      assertEquals(0, producer.semanticDistance(id, port, airport).distance());
      var snapshot = producer.captureConfiguration(id);
      assertTrue(EntrySnapshotCodec.containsOriginals(snapshot));
      var replay = reader.restoreConfiguration(request, snapshot);
      assertEquals(Authority.DistanceStatus.UNKNOWN, reader.semanticDistance(replay, port, airport).status());
      assertEquals(Authority.Subsumption.UNKNOWN, reader.subsumption(replay, port, airport));
      assertEquals(MediationResult.Status.UNKNOWN, reader.mediate(replay, port, airport).status());
      reader.validateConfiguration(replay, transportReasoner());
      assertEquals(0, reader.semanticDistance(replay, port, airport).distance());
      assertEquals(0, reader.semanticDistance(replay, airport, port).distance());
      assertEquals(PatternComparison.Status.UNKNOWN, reader.compareIdentities(replay, port, airport).status());
      assertNotEquals(port, airport);
      assertEquals(port, reader.resolveIdentity(replay, port).getId());
      assertEquals(airport, reader.resolveIdentity(replay, airport).getId());
      assertEquals(snapshot, reader.captureConfiguration(replay));
    }
  }

  @Test void entryOnlyBindingsNeverExecuteTheirAnnotations() {
    try (var provider = new LandAuthority()) {
      for (var name : List.of(CLC, "ecosystem_rules_pilot")) {
        var catalog = provider.getCatalogs().get(name);
        boolean land = catalog.domain() == PatternCatalog.Domain.LULC;
        var id = provider.configure(new Authority.ConfigurationRequest("test", land ? "LAND" : "ECOSYSTEM",
            land ? "land:LandCover" : "ecology:Ecosystem",
            Map.of("urn", LandAuthority.URN, "mode", "ENTRY_ONLY", "domain", catalog.domain().name(),
                "catalogs", List.of(name))));
        var first = catalog.entries().getFirst();
        var entry = catalog.identityCode(first);
        var other = catalog.identityCode(catalog.entries().get(1));
        assertEquals(0, provider.semanticDistance(id, entry, entry).distance());
        assertEquals(Authority.DistanceStatus.UNKNOWN, provider.semanticDistance(id, entry, other).status());
        assertEquals(Authority.DistanceStatus.UNKNOWN, provider.semanticDistance(id, entry, first.definitionCode()).status());
        assertEquals(Authority.Subsumption.UNKNOWN, provider.subsumption(id, first.definitionCode(), entry));
        assertEquals(MediationResult.Status.UNKNOWN, provider.mediate(id, entry, other).status());
      }
    }
  }

  // The host validates only the effective rule. The original AirTransport predicate is unavailable.
  private static Reasoner transportReasoner() {
    var types = Map.of("land:LandCover", SemanticType.IDENTITY, "land:ArealCoverage", SemanticType.CONFIGURATION,
        "land:TransportInfrastructure", SemanticType.IDENTITY, "land:CoverPatch", SemanticType.SUBJECT,
        "land:WaterTransport", SemanticType.ATTRIBUTE);
    return proxy(Reasoner.class, (o, m, args) -> switch (m.getName()) {
      case "resolveConcept" -> types.containsKey(args[0]) ? proxy(Concept.class, (c, method, parameters) ->
          switch (method.getName()) {
            case "getUrn" -> args[0];
            case "is" -> types.get(args[0]) == parameters[0];
            default -> throw new UnsupportedOperationException(method.getName());
          }) : null;
      case "resolveObservable" -> "land:WaterTransport land:CoverPatch".equals(args[0])
          ? proxy(Observable.class, (object, method, parameters) -> { throw new UnsupportedOperationException(); })
          : null;
      case "satisfiable" -> true;
      default -> throw new UnsupportedOperationException(m.getName());
    });
  }

  private static <T> T proxy(Class<T> type, InvocationHandler handler) {
    return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler));
  }
}
