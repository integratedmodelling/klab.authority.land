package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.RuleEvaluation.Truth.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import org.integratedmodelling.klab.authority.land.RuleEvaluation.Truth;
import org.junit.jupiter.api.Test;

/** Source controls for the US legacy legend. No target class is used to evaluate a pixel. */
class NlcdTest {
  private static final String ID = "nlcd_us_rules_v1";
  private static final List<String> CONUS =
      List.of("11", "12", "21", "22", "23", "24", "31", "41", "42", "43", "52", "71", "81", "82", "90", "95");
  private static final List<String> ALASKA_ONLY = List.of("51", "72", "73", "74");

  static PatternCatalog source() {
    return PatternCatalogYaml.loadClasspath("/catalogs/" + ID + ".yaml");
  }

  static void checkDigest(String text, String expected) throws Exception {
    var bytes = text.replace("\r\n", "\n").getBytes(StandardCharsets.UTF_8);
    assertEquals(expected, HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)));
  }

  @Test void firstEditionAndReferenceArePinned() throws Exception {
    var hashes = Map.of(
        ID, "eec4e0ccfa0f3f46c95353b1e60f159f7ae1754b1d7210a47cf6cfb1a360805d",
        "land_dependencies_v1", "dee8c2cfb193774b612d816f02336295014bc8278a1abbfd94488059deeb08be");
    for (var entry : hashes.entrySet())
      try (var in = getClass().getResourceAsStream("/catalogs/" + entry.getKey() + ".yaml")) {
        checkDigest(new String(Objects.requireNonNull(in).readAllBytes(), StandardCharsets.UTF_8), entry.getValue());
      }
    var catalog = source();
    assertEquals(ID, catalog.id());
    assertEquals(PatternCatalog.Domain.LULC, catalog.domain());
    assertTrue(catalog.metadata().tentative());
    assertFalse(catalog.metadata().acceptsProposals());
    var codes = new ArrayList<>(CONUS);
    codes.addAll(ALASKA_ONLY);
    assertEquals(codes, catalog.entries().stream().map(PatternCatalog.Entry::sourceCode).toList());
    var definitions = new HashSet<String>();
    var ids = new HashSet<String>();
    for (var entry : catalog.entries()) {
      assertTrue(entry.classParents().isEmpty());
      assertEquals(PatternCatalog.EntryVerification.VERIFIED, entry.entryVerification());
      assertEquals(PatternCatalog.DefinitionReview.DRAFT, entry.definitionReview());
      assertEquals(catalog.source().toString(), entry.rule().provenance().source());
      assertEquals(entry.sourceCode(), entry.rule().provenance().sourceCode());
      assertTrue(ids.add(catalog.identityCode(entry)));
      assertTrue(definitions.add(entry.definitionCode()));
      assertEquals(entry.definitionCode(), PatternRuleYaml.canonical(PatternRuleYaml.decode(entry.definitionCode())));
    }
  }

  // The host has separately verified the required composition. A missing measurement or
  // finding remains unknown. Only explicit negative evidence has complete coverage.
  private final PatternCatalog catalog = source();

  private Truth evaluate(String code, Map<String, String> values, Map<String, Truth> attributes) {
    var rule = catalog.entries().stream().filter(e -> code.equals(e.sourceCode())).findFirst().orElseThrow().rule();
    return RuleEvaluation.evaluate(rule, new RuleEvaluation.Evidence() {
      public Truth composition(PatternRule r) { return TRUE; }
      public RuleEvaluation.Finding finding(PatternRule r, PatternRule.Clause clause) {
        var key = ((PatternRule.Qualification) clause).predicate();
        var truth = attributes.getOrDefault(key, UNKNOWN);
        return new RuleEvaluation.Finding(truth, truth == FALSE);
      }
      public Optional<RuleEvaluation.NumericObservation> measurement(PatternRule r, PatternRule.Constraint c) {
        return Optional.ofNullable(values.get(c.observable())).map(v ->
            new RuleEvaluation.NumericObservation(new BigDecimal(v), c.unit(), c.support()));
      }
    }).truth();
  }

  @Test void developedWholePercentScale() {
    var developed = List.of("21", "22", "23", "24");
    for (int i = 0; i <= 100; i++) {
      var expected = i < 20 ? "21" : i < 50 ? "22" : i < 80 ? "23" : "24";
      var value = Map.of("land:ImperviousFraction", BigDecimal.valueOf(i, 2).toPlainString());
      for (String code : developed)
        assertEquals(code.equals(expected) ? TRUE : FALSE, evaluate(code, value, Map.of()), code + " at " + i);
    }
    for (String code : developed) {
      assertEquals(UNKNOWN, evaluate(code, Map.of(), Map.of()));
      for (String gap : List.of("0.495", "0.795"))
        assertEquals(FALSE, evaluate(code, Map.of("land:ImperviousFraction", gap), Map.of()));
    }
  }

  @Test void forestAndScrubBounds() {
    // The necessary presence proxies are deliberately weaker than species-count dominance.
    for (String code : List.of("41", "42")) {
      var share = "41".equals(code) ? "land:DeciduousCrownShare" : "land:EvergreenCrownShare";
      assertEquals(FALSE, evaluate(code, Map.of(share, "0"), Map.of()));
      assertEquals(TRUE, evaluate(code, Map.of(share, ".01", "land:CanopyHeight", "4"), Map.of()));
      assertEquals(UNKNOWN, evaluate(code, Map.of("land:TreeFraction", ".9"), Map.of()));
    }
    // A plausible observation currently satisfies all three drafts. Peer UNKNOWN alone
    // must not be interpreted as physical exclusion.
    var mixture = Map.of("land:DeciduousCrownShare", ".5", "land:EvergreenCrownShare", ".5");
    for (String code : List.of("41", "42", "43")) assertEquals(TRUE, evaluate(code, mixture, Map.of()));
    assertEquals(TRUE, evaluate("43", Map.of("land:DeciduousCrownShare", ".75", "land:EvergreenCrownShare", ".25"), Map.of()));
    assertEquals(FALSE, evaluate("43", Map.of("land:DeciduousCrownShare", ".751", "land:EvergreenCrownShare", ".249"), Map.of()));
    assertEquals(TRUE, evaluate("51", Map.of("land:ShrubHeight", ".199"), Map.of()));
    assertEquals(FALSE, evaluate("51", Map.of("land:ShrubHeight", ".2"), Map.of()));
    assertEquals(TRUE, evaluate("52", Map.of("land:ShrubHeight", ".199"), Map.of()));
    assertEquals(TRUE, evaluate("52", Map.of("land:CanopyHeight", "4.99"), Map.of()));
    assertEquals(FALSE, evaluate("52", Map.of("land:CanopyHeight", "5", "land:ShrubHeight", "5"), Map.of()));
  }

  @Test void advisoryAmountsAndRequiredFindings() {
    assertEquals(TRUE, evaluate("11", Map.of("land:VegetationFraction", ".3"), Map.of()));
    assertEquals(TRUE, evaluate("31", Map.of("land:VegetationFraction", ".15"), Map.of()));
    assertEquals(TRUE, evaluate("12", Map.of("land:PerennialSnowIceFraction", ".25"), Map.of("land:Perennial", TRUE)));
    assertEquals(UNKNOWN, evaluate("12", Map.of("land:PerennialSnowIceFraction", ".9"), Map.of()));
    assertEquals(TRUE, evaluate("71", Map.of(), Map.of("land:GrazingUse", FALSE)));
    assertEquals(TRUE, evaluate("72", Map.of("land:HerbFraction", ".1"), Map.of()));
    var both = Map.of("land:LichenCover", TRUE, "land:MossCover", TRUE);
    for (String code : List.of("73", "74")) assertEquals(TRUE, evaluate(code, Map.of(), both));
    assertEquals(UNKNOWN, evaluate("73", Map.of(), Map.of("land:MossCover", TRUE)));
    assertEquals(UNKNOWN, evaluate("74", Map.of(), Map.of("land:LichenCover", TRUE)));
    for (String code : List.of("81", "82")) {
      assertEquals(UNKNOWN, evaluate(code, Map.of(), Map.of()));
      assertEquals(TRUE, evaluate(code, Map.of(), Map.of("land:AgriculturalUse", TRUE)));
    }
    for (String code : List.of("90", "95")) {
      assertEquals(UNKNOWN, evaluate(code, Map.of(), Map.of()));
      assertEquals(TRUE, evaluate(code, Map.of(), Map.of("land:RegularlyFlooded", TRUE)));
      assertEquals(TRUE, evaluate(code, Map.of(), Map.of("land:Waterlogged", TRUE)));
      assertEquals(FALSE, evaluate(code, Map.of(), Map.of("land:RegularlyFlooded", FALSE, "land:Waterlogged", FALSE)));
    }
  }
}
