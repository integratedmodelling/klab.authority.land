package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.Test;

/** Opt-in test of an independently authored flat legend against a frozen set of requests. */
class LandTransferAudit {
  private static final String REQUESTS = "land_dependencies_v1";

  @Test void transfer() throws Exception {
    var file = Path.of(System.getProperty("land.holdout"));
    var ontology = Path.of(System.getProperty("land.ontology"));
    var vocabulary = LandCoverPrototypeTest.parseVocabulary(Files.readString(ontology));
    PatternCatalog source;
    try (var in = Files.newInputStream(file)) {
      source = PatternCatalogYaml.load(in);
    }
    assertTrue(source.entries().stream().allMatch(e -> e.rule() != null && e.classParents().isEmpty()),
        "Supply a flat legend with a rule for every code");
    var out = Files.createDirectories(Path.of("target", "land-transfer", source.id()));
    try (var authority = new LandAuthority()) {
      authority.registerCatalog(source);
      authority.bindWorldview(vocabulary);
      var requests = authority.getCatalogs().get(REQUESTS);
      var binding = authority.configure(new Authority.ConfigurationRequest(vocabulary.worldview(),
          "LAND", "land:LandCover", Map.of("urn", LandAuthority.URN, "domain", "LULC", "mode", "RULES",
              "coverageComparison", "COMPLETE", "catalogs", List.of(source.id(), REQUESTS))));
      var matrix = new ArrayList<>(List.of("source\ttarget\tstatus\tdistance"));
      var peers = new ArrayList<>(matrix);
      var rejected = new TreeSet<String>();
      var gaps = new TreeSet<String>();
      var served = new TreeSet<String>();
      for (var candidate : source.entries()) {
        var id = source.identityCode(candidate);
        for (var other : source.entries()) {
          var score = check(authority, binding, source, candidate, other, id, peers);
          if (candidate == other) {
            assertEquals(Authority.DistanceStatus.COMPATIBLE, score.status());
            assertEquals(0, score.distance());
          } else if (score.status() != Authority.DistanceStatus.INCOMPATIBLE || score.distance() != -1) {
            gaps.add(candidate.sourceCode() + " -> " + other.sourceCode());
          }
        }
        var matches = new TreeSet<String>();
        for (var request : requests.entries()) {
          var score = check(authority, binding, requests, candidate, request, id, matrix);
          if (score.status() == Authority.DistanceStatus.COMPATIBLE) matches.add(request.sourceCode());
        }
        for (var request : requests.entries())
          if (matches.contains(request.sourceCode()))
            assertTrue(matches.containsAll(request.classParents()), candidate.sourceCode() + " -> " + request.alias());
        if (matches.isEmpty()) rejected.add(candidate.sourceCode());
        served.addAll(matches);
      }
      Files.write(out.resolve("coverage.tsv"), matrix);
      Files.write(out.resolve("within.tsv"), peers);
      String catalogDigest;
      try (var in = getClass().getResourceAsStream("/catalogs/" + REQUESTS + ".yaml")) {
        catalogDigest = digest(Objects.requireNonNull(in).readAllBytes());
      }
      Files.write(out.resolve("summary.txt"), List.of(
          "Source SHA-256 " + digest(Files.readAllBytes(file)),
          "Ontology SHA-256 " + digest(Files.readAllBytes(ontology)),
          "Dependency catalog SHA-256 " + catalogDigest,
          "Codes " + source.entries().size(), "Uncovered " + rejected, "Peer gaps " + gaps,
          "Supported dependencies " + served.size() + " " + served));
      assertAll(() -> assertTrue(gaps.isEmpty(), "Peer directions to review " + gaps),
          () -> assertTrue(rejected.isEmpty(), "Uncovered classes " + rejected));
    }
  }

  private static String digest(byte[] bytes) throws Exception {
    return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
  }

  private static Authority.SemanticDistance check(LandAuthority authority, String binding, PatternCatalog catalog,
      PatternCatalog.Entry candidate, PatternCatalog.Entry target, String id, List<String> rows) {
    var alias = authority.semanticDistance(binding, catalog.identityCode(target), id);
    var rule = authority.semanticDistance(binding, target.definitionCode(), candidate.definitionCode());
    assertEquals(rule.status(), alias.status());
    assertEquals(rule.distance(), alias.distance());
    rows.add(String.join("\t", candidate.sourceCode(), target.sourceCode(),
        alias.status().name(), Integer.toString(alias.distance())));
    return alias;
  }
}
