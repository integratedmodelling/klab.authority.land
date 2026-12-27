package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.PatternRule.*;
import static org.integratedmodelling.klab.authority.land.PatternComparison.Status.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Implications supply presence on a patch without transporting a component's arrangement. */
class ImpliedCoverageTest {
  private static final String PATCH = "land:CoverPatch";
  private static final String SOURCE = "land:DominantCover(land:BuiltStructure)";
  private static final String TARGET = "land:ArealCoverage(land:ImperviousSurface)";
  private static final Participant ROOT = new Participant("patch", List.of(), PATCH);
  private static final Support WINDOW = new Support("reference-patch", "reference-year", "patch-character");
  private static final Qualification HOME = attribute("ResidentialFabric");
  private static final Constraint MINIMUM = new Constraint("patch", "land:ImperviousFraction", "1",
      new BigDecimal("0.3"), true, null, false, new Support(WINDOW.space(), WINDOW.time(), "area-fraction"));
  private static final Typical EXAMPLE = new Typical(MINIMUM, "Only the patch and window are relevant");
  private static final PatternRule PRESENCE = rule(TARGET, EXAMPLE);
  private static LandCoverPrototypeTest.Vocabulary vocabulary;

  @BeforeAll static void load() throws Exception {
    try (var in = ImpliedCoverageTest.class.getResourceAsStream("/vocabularies/landcover.kwv")) {
      vocabulary = LandCoverPrototypeTest.parseVocabulary(
          new String(Objects.requireNonNull(in).readAllBytes(), StandardCharsets.UTF_8));
    }
  }

  private static Qualification attribute(String name) {
    return new Qualification("patch", PredicateType.ATTRIBUTE, "land:" + name, true, WINDOW);
  }

  private static PatternRule rule(String composition, Clause criterion) {
    return new PatternRule(2, composition, List.of(ROOT), List.of(), criterion,
        new Provenance("urn:test", "example", "Synthetic dependency"));
  }

  private static void noProof(PatternRule source, PatternRule target) {
    var p = RuleComparison.compareComplete(source, target, vocabulary);
    assertNotEquals(LEFT_REFINES_RIGHT, p.status(), source.toString());
    assertNotEquals(EQUIVALENT, p.status(), source.toString());
    assertTrue(RuleComparison.unprovenRequirements(source, target, vocabulary, true).stream()
        .anyMatch(x -> x.startsWith("Required cover composition")), target.toString());
  }

  @Test void checksTheSameLinksInTheBundledVocabulary() {
    checkLinks(vocabulary);
  }

  static void checkLinks(RuleSemantics host) {
    for (var edge : List.of(
        "ResidentialFabric ImperviousSurface", "UrbanGreenSpace Vegetation", "ArableCultivation Cropland",
        "PaddyRiceCultivation Cropland", "PersistentSward Graminoid", "Perennial SnowOrIce",
        "RegularlyFlooded FloodProne", "SeasonalInundation FloodProne", "TidalInundation FloodProne",
        "PermanentlyInundated SurfaceWater", "MossCover Cryptogam", "LichenCover Cryptogam",
        "MangroveStand SaltTolerantVegetation", "MangroveStand Vegetation")) {
      var split = edge.split(" ");
      var source = "land:" + split[0];
      var target = "land:" + split[1];
      assertTrue(host.impliesAttributedPredicate(source, target, PATCH), edge);
      assertFalse(host.impliesAttributedPredicate(target, source, PATCH), edge);
      assertFalse(host.impliesAttributedPredicate(source, target, "earth:Location"), edge);
      assertEquals(PatternSemantics.Relation.UNKNOWN, host.relate(source, target), edge);
    }
    for (var use : List.of("ServiceUse", "CommercialUse", "PublicServiceUse", "IndustrialUse",
        "Transportation", "RoadTransport", "RailTransport", "WaterTransport", "AirTransport"))
      assertFalse(host.impliesAttributedPredicate("land:" + use, "land:ImperviousSurface", PATCH), use);
    for (var trait : List.of("FloodProne", "Waterlogged", "TidalInfluence", "RegularlyFlooded"))
      assertFalse(host.impliesAttributedPredicate("land:" + trait, "land:SurfaceWater", PATCH), trait);
    assertFalse(host.impliesAttributedPredicate("land:PriorNaturalVegetation", "land:Vegetation", PATCH));
    assertFalse(host.impliesAttributedPredicate("land:TidalInundation", "land:SeaFloodProne", PATCH));
    assertFalse(host.impliesAttributedPredicate("land:PaddyRiceCultivation", "land:AnnualCrop", PATCH));
    assertFalse(host.impliesAttributedPredicate("land:MangroveStand", "land:Tree", PATCH));
  }

  @Test void aWindowOrAnAlternativeCannotManufactureARequiredMaterial() {
    var denied = new Qualification("patch", PredicateType.ATTRIBUTE, "land:MangroveStand", false, WINDOW);
    var salt = rule("land:ArealCoverage(land:SaltTolerantVegetation)", EXAMPLE);
    noProof(rule(SOURCE, denied), salt);
    var alternatives = new Group(Logic.ANY, 0,
        List.of(attribute("PermanentlyInundated"), attribute("RegularlyFlooded")));
    noProof(rule(SOURCE, alternatives), rule("land:ArealCoverage(land:SurfaceWater)", EXAMPLE));
    assertEquals(UNKNOWN, RuleComparison.compareCanonical(rule(SOURCE, HOME), PRESENCE, vocabulary,
        (x, y) -> false, true, false).status(), "Removing quantitative marks cannot unlock a projection");
  }

  @Test void alternativesCanLocateARequestButCannotAssertItsMaterial() {
    var flooding = attribute("PermanentlyInundated");
    var source = rule("land:ArealCoverage(land:SurfaceWater,land:Vegetation)", flooding);
    String material = "land:ArealCoverage(land:SurfaceComponent)";
    var wet = new Group(Logic.ANY, 0, List.of(flooding, attribute("Waterlogged")));
    assertEquals(LEFT_REFINES_RIGHT,
        RuleComparison.compareComplete(source, rule(material, wet), vocabulary).status());
    // The configuration supplies the component independently of any alternative.
    assertEquals(LEFT_REFINES_RIGHT, RuleComparison.compareComplete(
        rule(source.composition(), wet), rule(material, wet), vocabulary).status());
    noProof(rule(SOURCE, wet), rule("land:ArealCoverage(land:SurfaceWater)", wet));
    var otherYear = new Qualification("patch", PredicateType.ATTRIBUTE, "land:Waterlogged", true,
        new Support(WINDOW.space(), "other-year", WINDOW.aggregation()));
    noProof(source, rule(material, new Group(Logic.ANY, 0, List.of(flooding, otherYear))));
    assertEquals(LEFT_REFINES_RIGHT, RuleComparison.compareComplete(
        source, rule("land:ArealCoverage(land:Vegetation)", wet), vocabulary).status());
  }

  @Test void explainsOneWayPresenceWithoutRewritingTheRuleOrChargingTheWitnessTwice() {
    var source = rule(SOURCE, HOME);
    var original = PatternRuleYaml.canonical(source);
    var result = RuleComparison.compareComplete(source, PRESENCE, vocabulary);
    assertEquals(LEFT_REFINES_RIGHT, result.status());
    assertEquals(RIGHT_REFINES_LEFT, RuleComparison.compareComplete(PRESENCE, source, vocabulary).status());
    assertEquals(LEFT_REFINES_RIGHT, RuleComparison.compare(source, PRESENCE, vocabulary).status());
    assertEquals(1, result.leftForRight().refinementDistance());
    assertFalse(result.leftForRight().missingCoverage());
    assertTrue(result.rightForLeft().missingCoverage());
    assertTrue(result.explanations().stream().anyMatch(x ->
        x.contains("ResidentialFabric") && x.contains("ImperviousSurface") && x.contains(PATCH)));
    assertTrue(RuleComparison.unprovenRequirements(source, PRESENCE, vocabulary).isEmpty());
    assertEquals(original, PatternRuleYaml.canonical(source));
    assertEquals(UNKNOWN, PatternComparison.compare(PatternParser.parse(SOURCE),
        PatternParser.parse(TARGET), vocabulary).status());
  }

  @Test void requiresIndependentMeasurementAndPreservesDenials() {
    var target = rule(TARGET, MINIMUM);
    var source = rule(SOURCE, HOME);
    var missing = RuleComparison.unprovenRequirements(source, target, vocabulary, true);
    assertEquals(1, missing.size());
    assertTrue(missing.getFirst().contains("ImperviousFraction"));
    var partial = RuleComparison.compareComplete(source, target, vocabulary);
    assertEquals(UNKNOWN, partial.status());
    assertFalse(partial.leftForRight().missingCoverage());
    var measured = rule(SOURCE, new Group(Logic.ALL, 0, List.of(HOME, MINIMUM)));
    assertEquals(LEFT_REFINES_RIGHT, RuleComparison.compareComplete(measured, target, vocabulary).status());
    var denied = new Qualification("patch", PredicateType.ATTRIBUTE, HOME.predicate(), false, WINDOW);
    assertEquals(DISJOINT, RuleComparison.compareComplete(source, rule(TARGET, denied), vocabulary).status());
    noProof(rule(SOURCE, denied), PRESENCE);
    noProof(rule(SOURCE, attribute("IndustrialUse")), PRESENCE);
    noProof(rule(SOURCE, attribute("AirTransport")), PRESENCE);
  }

  @Test void requiredDiagnosticsNeedEvidenceButDoNotEstablishPhysicalContradictions() {
    var offer = rule(SOURCE, HOME);
    var wet = new Group(Logic.ANY, 0,
        List.of(attribute("RegularlyFlooded"), attribute("Waterlogged")));
    for (var criterion : List.of(wet, attribute("MossCover"), attribute("LichenCover"),
        attribute("SedgeForbDominance"))) {
      var target = rule(SOURCE, criterion);
      var result = RuleComparison.compareComplete(offer, target, vocabulary);
      assertEquals(UNKNOWN, result.status());
      assertTrue(result.leftForRight().missingCoverage());
      assertFalse(RuleComparison.compare(offer, target, vocabulary).leftForRight().missingCoverage());
      assertFalse(RuleComparison.compareComplete(offer, target, vocabulary, false).leftForRight().missingCoverage());
    }
    // A mapped flood subtype proves the wet regime. A possible alternative alone
    // prevents a closed refusal but does not entail the wetland.
    var flood = attribute("SeasonalInundation");
    var target = rule(SOURCE, wet);
    assertEquals(LEFT_REFINES_RIGHT, RuleComparison.compareComplete(
        rule(SOURCE, flood), target, vocabulary).status());
    var possible = rule(SOURCE, new Group(Logic.ANY, 0, List.of(HOME, flood)));
    var result = RuleComparison.compareComplete(possible, target, vocabulary);
    assertEquals(UNKNOWN, result.status());
    assertFalse(result.leftForRight().missingCoverage());
    assertFalse(RuleComparison.compareComplete(offer, rule(SOURCE, attribute("IndustrialUse")), vocabulary)
        .leftForRight().missingCoverage());
    var past = new Qualification("patch", PredicateType.ATTRIBUTE, "land:Waterlogged", true,
        new Support(WINDOW.space(), "last-year", WINDOW.aggregation()));
    assertFalse(RuleComparison.compareComplete(offer, rule(SOURCE, past), vocabulary)
        .leftForRight().missingCoverage());
  }

  @Test void onlyTheMarkedSiteUsesAreClosedAndOnlyIfAllRoutesFail() {
    var park = attribute("UrbanGreenSpace");
    var sport = attribute("SportUse");
    var leisure = attribute("LeisureUse");
    var use = new Group(Logic.ANY, 0, List.of(sport, leisure));
    var offer = rule(SOURCE, HOME);
    for (var criterion : List.of(park, use)) {
      var target = rule(SOURCE, criterion);
      var result = RuleComparison.compareComplete(offer, target, vocabulary);
      assertEquals(UNKNOWN, result.status());
      assertTrue(result.leftForRight().missingCoverage());
      assertTrue(result.leftForRight().reasons().getFirst().contains("diagnostic use"));
      assertFalse(RuleComparison.compare(offer, target, vocabulary).leftForRight().missingCoverage());
      assertFalse(RuleComparison.compareComplete(offer, target, vocabulary, false).leftForRight().missingCoverage());
    }
    var alternatives = new Group(Logic.ANY, 0, List.of(park, attribute("IndustrialUse")));
    var possibleSport = new Group(Logic.ANY, 0, List.of(HOME, sport));
    assertFalse(RuleComparison.compareComplete(offer, rule(SOURCE, alternatives), vocabulary)
        .leftForRight().missingCoverage());
    for (var fact : List.of(possibleSport, attribute("RecreationAndSportUse"), new Typical(sport, "Example"))) {
      var result = RuleComparison.compareComplete(rule(SOURCE, fact), rule(SOURCE, use), vocabulary);
      assertFalse(result.leftForRight().missingCoverage());
    }
  }

  @Test void aSingleContradictedAlternativeIsNotEnough() {
    var noSport = new Qualification("patch", PredicateType.ATTRIBUTE, "land:SportUse", false, WINDOW);
    var noLeisure = new Qualification("patch", PredicateType.ATTRIBUTE, "land:LeisureUse", false, WINDOW);
    var one = rule(SOURCE, noSport);
    var both = rule(SOURCE, new Group(Logic.ALL, 0, List.of(noSport, noLeisure)));
    var either = rule(SOURCE, new Group(Logic.ANY, 0, List.of(attribute("SportUse"), attribute("LeisureUse"))));
    assertEquals(UNKNOWN, RuleComparison.compareComplete(one, either, vocabulary).status());
    assertEquals(DISJOINT, RuleComparison.compareComplete(both, either, vocabulary).status());
    var two = rule(SOURCE, new Group(Logic.AT_LEAST, 2, List.of(attribute("SportUse"), attribute("LeisureUse"), HOME)));
    assertNotEquals(DISJOINT, RuleComparison.compareComplete(one, two, vocabulary).status());
    assertEquals(DISJOINT, RuleComparison.compareComplete(two, both, vocabulary).status());
    var shifted = new Qualification("patch", PredicateType.ATTRIBUTE, "land:SportUse", true,
        new Support(WINDOW.space(), "prior-year", WINDOW.aggregation()));
    var other = rule(SOURCE, new Group(Logic.ANY, 0, List.of(shifted, attribute("LeisureUse"))));
    assertEquals(UNKNOWN, RuleComparison.compareComplete(both, other, vocabulary).status());
  }

  @Test void flatListsRejectMissingMaterialsWithoutDroppingSharedOrMarkedSlots() {
    var source = rule("land:ArealCoverage(land:SurfaceWater,land:Vegetation)", HOME);
    var supplied = rule("land:ArealCoverage(land:SurfaceWater)", HOME);
    var absent = rule("land:ArealCoverage(land:Tree)", HOME);
    var match = RuleComparison.compareComplete(source, supplied, vocabulary);
    assertEquals(LEFT_REFINES_RIGHT, match.status());
    assertEquals(UNKNOWN, RuleComparison.compare(source, supplied, vocabulary).status());
    assertFalse(match.leftForRight().missingCoverage());
    assertTrue(match.rightForLeft().missingCoverage());
    var result = RuleComparison.compareComplete(source, absent, vocabulary);
    assertTrue(result.leftForRight().missingCoverage());
    assertTrue(result.rightForLeft().missingCoverage());
    assertFalse(RuleComparison.compareComplete(source, rule("land:ArealCoverage(+land:Tree)", HOME), vocabulary)
        .leftForRight().missingCoverage());
  }

  @Test void anotherClockDoesNotMoveThePatchOrProveItsMeasurements() {
    var cycle = new Constraint("patch", "land:TimeToHarvestability", "month", null, false,
        BigDecimal.valueOf(12), true, new Support(WINDOW.space(), "crop-cycle", "planting-to-harvestability"));
    var original = rule("land:ArealCoverage(land:AnnualCrop)", cycle);
    var anchored = rule(original.composition(), new Group(Logic.ALL, 0, List.of(cycle, HOME)));
    var absent = rule("land:ArealCoverage(land:SurfaceWater)", MINIMUM);
    assertFalse(RuleComparison.compareComplete(original, absent, vocabulary).leftForRight().missingCoverage());
    assertTrue(RuleComparison.compareComplete(anchored, absent, vocabulary).leftForRight().missingCoverage());
    noProof(anchored, PRESENCE);
    var shifted = new Constraint("patch", cycle.observable(), cycle.unit(), null, false, cycle.maximum(), true, MINIMUM.support());
    assertEquals(UNKNOWN, RuleComparison.compareComplete(anchored, rule(anchored.composition(), shifted), vocabulary).status());
  }

  @Test void noTransportOfShapeOrRank() {
    for (var head : List.of("ContinuousCoverage", "DiscontinuousCoverage", "DominantCover", "ParcelCoverage"))
      noProof(rule(SOURCE, HOME), rule(TARGET.replace("ArealCoverage", head), EXAMPLE));
    noProof(rule(SOURCE, HOME), rule("land:ArealCoverage(land:ImperviousSurface,land:Vegetation)", EXAMPLE));
    noProof(rule(SOURCE, HOME), rule("land:ArealCoverage(" + TARGET + ")", EXAMPLE));
    noProof(rule("land:ArealCoverage(" + SOURCE + ")", HOME), PRESENCE);
    noProof(rule(SOURCE, HOME), rule("land:ArealCoverage(+land:ImperviousSurface)", EXAMPLE));
    var profile = new Profile(List.of(), "urn:test:area", Measure.AREA, Order.DECLARED, WINDOW, true);
    for (var participants : List.of(List.of(ROOT), List.of(new Participant("patch", List.of(0), PATCH)),
        List.of(ROOT, new Participant("component", List.of(0), PATCH)),
        List.of(new Participant("patch", List.of(), "earth:Location")),
        List.of(new Participant("patch", List.of(), null)))) {
      var profiles = participants.equals(List.of(ROOT)) ? List.of(profile) : List.<Profile>of();
      noProof(new PatternRule(2, SOURCE, participants, profiles, HOME, PRESENCE.provenance()),
          new PatternRule(2, TARGET, participants, profiles, EXAMPLE, PRESENCE.provenance()));
    }
  }

  @Test void ignoresAnAlternativeAdvisoryRoleOrDifferentSupport() {
    for (var logic : List.of(Logic.ANY, Logic.AT_LEAST))
      noProof(rule(SOURCE, new Group(logic, logic == Logic.ANY ? 0 : 1,
          List.of(HOME, attribute("IndustrialUse")))), PRESENCE);
    noProof(rule(SOURCE, new Typical(HOME, "No mandatory finding")), PRESENCE);
    noProof(rule(SOURCE, new Qualification("patch", PredicateType.ROLE, HOME.predicate(), true, WINDOW)), PRESENCE);
    for (var support : List.of(new Support("elsewhere", WINDOW.time(), WINDOW.aggregation()),
        new Support(WINDOW.space(), "prior-year", WINDOW.aggregation()),
        new Support(WINDOW.space(), WINDOW.time(), "unrelated-character"))) {
      var other = new Qualification("patch", PredicateType.ATTRIBUTE, HOME.predicate(), true, support);
      noProof(rule(SOURCE, other), PRESENCE);
      noProof(rule(SOURCE, HOME), rule(TARGET, other));
      noProof(rule(SOURCE, new Group(Logic.ALL, 0, List.of(HOME, other))), PRESENCE);
    }
  }
}
