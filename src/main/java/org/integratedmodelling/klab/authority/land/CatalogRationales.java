package org.integratedmodelling.klab.authority.land;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.Map;

/** Catalogue documentation, never part of a pattern, its canonical ID or its mediation. */
final class CatalogRationales {
  // A reviewed rationale can still describe the pinned repository definition during migration.
  private record Note(
      String ruleSha256, String previousRuleSha256, String rationale, String previousRationale) {
    Note {
      if (ruleSha256 == null || !ruleSha256.matches("[0-9a-f]{64}")
          || previousRuleSha256 != null && !previousRuleSha256.matches("[0-9a-f]{64}")
          || previousRationale != null && (previousRuleSha256 == null || previousRationale.isBlank())
          || rationale == null || rationale.isBlank())
        throw new IllegalArgumentException("Expected a pinned rule rationale");
    }
  }

  private record Edition(String version, String edition, Map<String, Note> entries) {
    Edition {
      PatternRule.text(version);
      PatternRule.text(edition);
      entries = Map.copyOf(entries);
    }
  }

  private final Map<String, Edition> catalogues;

  private CatalogRationales(Map<String, Edition> catalogues) {
    this.catalogues = Map.copyOf(catalogues);
  }

  static CatalogRationales load() {
    try (var in = CatalogRationales.class.getResourceAsStream("/catalogs/land-rule-rationales.json")) {
      if (in == null) return new CatalogRationales(Map.of());
      var json = new ObjectMapper().enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
          .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
      return new CatalogRationales(json.readValue(in, new TypeReference<Map<String, Edition>>() {}));
    } catch (IOException | RuntimeException e) {
      // The documentation is optional. A damaged sidecar cannot invalidate native rules.
      System.getLogger(CatalogRationales.class.getName()).log(System.Logger.Level.WARNING,
          "Cannot read bundled LAND catalogue rationales", e);
      return new CatalogRationales(Map.of());
    }
  }

  String match(PatternCatalog catalog, PatternCatalog.Entry entry) {
    var edition = catalogues.get(catalog.id());
    if (entry.rule() == null || edition == null || !edition.version().equals(catalog.version())
        || !edition.edition().equals(catalog.metadata().sourceVersion())) return null;
    var note = edition.entries().get(entry.sourceCode());
    if (note == null) return null;
    var digest = HarmonizedComparison.ruleDigest(entry.rule());
    if (digest.equals(note.ruleSha256())) return note.rationale();
    if (!digest.equals(note.previousRuleSha256())) return null;
    // Earlier migrations use one explanation when it still describes both versions.
    return note.previousRationale() == null ? note.rationale() : note.previousRationale();
  }
}
