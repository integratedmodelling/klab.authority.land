package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.PatternComparison.Status.*;
import static org.integratedmodelling.klab.authority.land.PatternRule.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** A flat areal list can supply a material on the same patch without transferring its arrangement. */
class ArealProjectionTest {
  private static final String MIX = "land:ArealCoverage(land:SurfaceWater,land:LocalReed)";
  private static final String HERBS = "land:ArealCoverage(land:Herb)";
  private static final Participant ROOT = new Participant("patch", List.of(), "land:CoverPatch");
  private static final Support AREA = new Support("reference-patch", "reference-year", "area-fraction");
  private static final Constraint WATER = minimum("WaterFraction", AREA);
  private static final Constraint HERB = minimum("HerbFraction", AREA);
  private static final Typical EXAMPLE = new Typical(HERB, "Example only");
  private static final Provenance SOURCE = new Provenance("urn:test:country", "RF", "Synthetic reed fringe");
  private static LandCoverPrototypeTest.Vocabulary vocabulary;

  @BeforeAll static void load() throws Exception {
    try (var in = ArealProjectionTest.class.getResourceAsStream("/vocabularies/landcover.kwv")) {
      // Extend the vocabulary independently of the bundled catalogs and their codes.
      var source = new String(Objects.requireNonNull(in).readAllBytes(), StandardCharsets.UTF_8);
      vocabulary = LandCoverPrototypeTest.parseVocabulary(source + """

          identity LocalReed is land:Graminoid;
          identity ReedDesignation is land:LandCover implies land:Graminoid;
          identity ProtectedReed is land:LocalReed implies land:ReedDesignation;
          """);
    }
  }

  private static Constraint minimum(String observable, Support support) {
    return new Constraint("patch", "land:" + observable, "1", new BigDecimal("0.3"), true,
        null, false, support);
  }

  private static PatternRule rule(String composition, Clause criterion) {
    return new PatternRule(2, composition, List.of(ROOT), List.of(), criterion, SOURCE);
  }

  private static void noProjection(PatternRule source, PatternRule target) {
    var result = RuleComparison.compareComplete(source, target, vocabulary);
    assertEquals(UNKNOWN, result.status(), () -> source + " -> " + target);
    assertTrue(RuleComparison.unprovenRequirements(source, target, vocabulary, true).stream()
        .anyMatch(m -> m.startsWith("Required cover composition")), () -> source + " -> " + target);
  }

  @Test void countryLegendRetainsLocalBandsAndServesTheBundledRequests() {
    var low = new Constraint("patch", WATER.observable(), WATER.unit(),
        null, false, WATER.minimum(), false, AREA);
    var dry = new PatternRule(2, MIX, List.of(ROOT), List.of(), low,
        new Provenance(SOURCE.source(), "RL", "Same local reeds with less open water"));
    var country = new PatternCatalog("local_reeds", PatternCatalog.Domain.LULC, "v1",
        URI.create(SOURCE.source()), List.of(
            new PatternCatalog.Entry("ReedFringe", "Reed fringe", null, "RF", null, List.of(), rule(MIX, WATER)),
            new PatternCatalog.Entry("LowWaterReeds", "Low water reeds", null, "RL", null, List.of(), dry)));
    try (var provider = new LandAuthority()) {
      provider.registerCatalog(country);
      provider.bindWorldview(vocabulary);
      var shared = provider.getCatalogs().get("land_dependencies_v1");
      var binding = provider.configure(new Authority.ConfigurationRequest(vocabulary.worldview(),
          "LAND", "land:LandCover", Map.of("urn", LandAuthority.URN, "domain", "LULC", "mode", "RULES",
              "coverageComparison", "COMPLETE", "catalogs", List.of(country.id(), shared.id()))));
      for (var entry : country.entries()) {
        var id = country.identityCode(entry);
        for (var peer : country.entries()) {
          var result = provider.semanticDistance(binding, country.identityCode(peer), id);
          assertEquals(entry == peer ? Authority.DistanceStatus.COMPATIBLE : Authority.DistanceStatus.INCOMPATIBLE,
              result.status());
          assertEquals(entry == peer ? 0 : -1, result.distance());
        }
        var matches = new java.util.TreeSet<String>();
        for (var dependency : shared.entries()) {
          var alias = provider.semanticDistance(binding, shared.identityCode(dependency), id);
          var direct = provider.semanticDistance(binding, dependency.definitionCode(), entry.definitionCode());
          assertEquals(direct.status(), alias.status(), dependency.alias());
          assertEquals(direct.distance(), alias.distance(), dependency.alias());
          if (alias.status() == Authority.DistanceStatus.COMPATIBLE) matches.add(dependency.alias());
        }
        // Reeds beside open water do not establish regular flooding, soil
        // saturation, persistence or a natural origin for the vegetation.
        assertEquals(java.util.Set.of("SurfaceWater", "Graminoids", "HerbaceousCover", "Vegetation"), matches);
      }
    }
  }

  @Test void newNationalClassUsesTheSameRuleThroughEntryAndDefinition() {
    var source = rule(MIX, WATER);
    var entry = new PatternCatalog.Entry("ReedFringe", "Reed fringe", null, "RF", null, List.of(), source);
    var country = new PatternCatalog("country_cover", PatternCatalog.Domain.LULC, "v1",
        URI.create(SOURCE.source()), List.of(entry));
    var target = PatternRuleYaml.canonical(rule(HERBS, EXAMPLE));
    try (var provider = new LandAuthority()) {
      provider.registerCatalog(country);
      provider.bindWorldview(vocabulary);
      for (var coverage : List.of("OPEN", "COMPLETE")) {
        var binding = provider.configure(new Authority.ConfigurationRequest(vocabulary.worldview(),
            "LAND", "land:LandCover", Map.of("urn", LandAuthority.URN, "domain", "LULC",
            "mode", "RULES", "coverageComparison", coverage, "catalogs", List.of(country.id()))));
        var alias = (String) provider.getCodelists(binding).get(country.id()).value(entry.alias());
        assertEquals(PatternRuleYaml.canonical(source), alias);
        for (var candidate : List.of(country.identityCode(entry), alias)) {
          var result = provider.semanticDistance(binding, target, candidate);
          if (coverage.equals("COMPLETE")) {
            assertEquals(Authority.DistanceStatus.COMPATIBLE, result.status());
            assertTrue(result.distance() > 0);
            assertEquals(Authority.Subsumption.SUBSUMES, provider.subsumption(binding, target, candidate));
            assertEquals(Authority.DistanceStatus.INCOMPATIBLE,
                provider.semanticDistance(binding, candidate, target).status());
          } else {
            assertEquals(Authority.DistanceStatus.UNKNOWN, result.status());
            assertEquals(Authority.Subsumption.UNKNOWN, provider.subsumption(binding, target, candidate));
          }
        }
      }
    }
  }

  @Test void extractsEitherDirectMaterialAndItsAncestorsOnlyInCompleteComparison() {
    var source = rule(MIX, WATER);
    for (var material : List.of("SurfaceWater", "LocalReed", "Graminoid", "Herb", "Vegetation", "SurfaceComponent")) {
      var target = rule("land:ArealCoverage(land:" + material + ")", EXAMPLE);
      assertEquals(UNKNOWN, RuleComparison.compare(source, target, vocabulary).status());
      assertEquals(UNKNOWN, PatternComparison.compare(PatternParser.parse(MIX),
          PatternParser.parse(target.composition()), vocabulary).status());
      var forward = RuleComparison.compareComplete(source, target, vocabulary);
      var reverse = RuleComparison.compareComplete(target, source, vocabulary);
      assertEquals(LEFT_REFINES_RIGHT, forward.status(), material);
      assertEquals(RIGHT_REFINES_LEFT, reverse.status(), material);
      assertFalse(forward.leftForRight().missingCoverage());
      assertTrue(forward.rightForLeft().missingCoverage());
      assertEquals(forward.leftForRight(), reverse.rightForLeft());
      assertTrue(forward.explanations().stream().anyMatch(x -> x.contains("land:" + material)));
      assertTrue(RuleComparison.unprovenRequirements(source, target, vocabulary, true).isEmpty());
    }
    var absent = rule("land:ArealCoverage(land:Tree)", EXAMPLE);
    noProjection(source, absent);
    assertTrue(RuleComparison.compareComplete(source, absent, vocabulary).leftForRight().missingCoverage());
  }

  @Test void aWindowCanBeAdvisoryButTheRequestedMeasurementStillNeedsProof() {
    var advisory = rule(MIX, EXAMPLE);
    assertEquals(LEFT_REFINES_RIGHT,
        RuleComparison.compareComplete(advisory, rule(HERBS, EXAMPLE), vocabulary).status());
    var target = rule(HERBS, HERB);
    for (var offer : List.of(advisory, rule(MIX, WATER))) {
      var result = RuleComparison.compareComplete(offer, target, vocabulary);
      assertEquals(UNKNOWN, result.status());
      assertFalse(result.leftForRight().missingCoverage());
      var unmet = RuleComparison.unprovenRequirements(offer, target, vocabulary, true);
      assertEquals(1, unmet.size());
      assertTrue(unmet.getFirst().contains(HERB.observable()));
    }
    assertEquals(LEFT_REFINES_RIGHT, RuleComparison.compareComplete(rule(MIX, HERB), target, vocabulary).status());
    noProjection(rule("land:ArealCoverage(land:ArtificialSurface,land:Vegetation)",
        minimum("ImperviousFraction", AREA)), rule("land:ArealCoverage(land:ImperviousSurface)", EXAMPLE));
  }

  @Test void doesNotFlattenOrderedNestedMarkedOrMulticomponentRequests() {
    var target = rule(HERBS, EXAMPLE);
    for (var source : List.of("land:OverstoreyAbove(land:Tree,land:Herb)",
        "land:RecurringAlternation(land:SurfaceWater,land:Herb)",
        "land:WithinParcelMixture(land:SurfaceWater,land:Herb)",
        "land:ArealCoverage(land:SurfaceWater,land:DominantCover(land:Herb))",
        "land:ArealCoverage(land:ContinuousCoverage(land:SurfaceWater),land:Herb)",
        "+" + MIX, "land:ArealCoverage(+land:SurfaceWater,land:Herb)",
        "land:ArealCoverage(land:SurfaceWater,+land:Herb)"))
      noProjection(rule(source, WATER), target);
    for (var requested : List.of("land:DominantCover(land:Herb)", "land:ParcelCoverage(land:Herb)",
        "land:ContinuousCoverage(land:Herb)", "land:DiscontinuousCoverage(land:Herb)",
        "+" + HERBS, "land:ArealCoverage(+land:Herb)", "land:ArealCoverage(" + HERBS + ")",
        "land:ArealCoverage(land:Herb,land:SurfaceWater)"))
      noProjection(rule(MIX, WATER), rule(requested, EXAMPLE));
    noProjection(rule("land:ArealCoverage(land:SurfaceWater,land:Herb,land:Rock)", WATER),
        rule("land:ArealCoverage(land:SurfaceWater,land:Herb)", EXAMPLE));
    assertEquals(UNKNOWN, RuleComparison.compareCanonical(rule(MIX, WATER), target, vocabulary,
        (a, b) -> false, true, false).status(), "Stripping fuzzy marks cannot authorize a projection");
  }

  @Test void aDesignationIsNotASurfaceComponentEvenWhenItImpliesOne() {
    assertTrue(vocabulary.impliesAttributedPredicate("land:ReedDesignation", "land:Herb", ROOT.bearer()));
    var source = rule("land:ArealCoverage(land:SurfaceWater,land:ReedDesignation)", WATER);
    noProjection(source, rule("land:ArealCoverage(land:LandCover)", EXAMPLE));
    noProjection(source, rule(HERBS, EXAMPLE));
    noProjection(source, rule("land:ArealCoverage(land:SurfaceWater)", EXAMPLE));
    assertTrue(vocabulary.impliesAttributedPredicate("land:ProtectedReed", "land:ReedDesignation", ROOT.bearer()));
    noProjection(rule("land:ArealCoverage(land:SurfaceWater,land:ProtectedReed)", WATER),
        rule("land:ArealCoverage(land:ReedDesignation)", EXAMPLE));
  }

  @Test void onlyOneConcretePatchWithNoExplicitComponentBindingOrProfileQualifies() {
    var profile = new Profile(List.of(), "urn:test:sequence", Measure.AREA, Order.SEQUENCE, AREA, true);
    for (var participants : List.of(List.of(ROOT), List.of(new Participant("patch", List.of(), null)),
        List.of(new Participant("patch", List.of(), "earth:Location")),
        List.of(new Participant("patch", List.of(0), ROOT.bearer())),
        List.of(ROOT, new Participant("water", List.of(0), ROOT.bearer())))) {
      var profiles = participants.equals(List.of(ROOT)) ? List.of(profile) : List.<Profile>of();
      noProjection(new PatternRule(2, MIX, participants, profiles, WATER, SOURCE),
          new PatternRule(2, HERBS, participants, profiles, EXAMPLE, SOURCE));
    }
  }

  @Test void everyBranchMustReferToTheSamePatchAndWindow() {
    var source = rule(MIX, WATER);
    var target = rule(HERBS, EXAMPLE);
    for (var elsewhere : List.of(new Support("other-patch", AREA.time(), AREA.aggregation()),
        new Support(AREA.space(), "prior-year", AREA.aggregation()))) {
      var shifted = minimum("WaterFraction", elsewhere);
      noProjection(rule(MIX, shifted), target);
      noProjection(source, rule(HERBS, new Typical(shifted, "Different extent")));
      for (var logic : List.of(Logic.ALL, Logic.ANY)) {
        var mixed = new Group(logic, 0, List.of(WATER, shifted));
        noProjection(rule(MIX, mixed), target);
        noProjection(source, rule(HERBS, mixed));
      }
    }
    var elapsed = new DurationWhere(WATER, "month", BigDecimal.TEN, BigDecimal.ONE, true, AREA);
    var complex = new Group(Logic.ALL, 0, List.of(WATER, elapsed));
    noProjection(rule(MIX, complex), target);
    noProjection(source, rule(HERBS, complex));
  }
}
