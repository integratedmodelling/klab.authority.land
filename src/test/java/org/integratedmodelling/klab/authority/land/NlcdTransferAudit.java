package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.Test;

/**
 * Reproduce the first independent NLCD transfer, including its failures. Supply the Stage 6
 * candidate with -Dland.ontology. LandTransferAudit remains the separate strict acceptance gate.
 */
class NlcdTransferAudit {
  private static final String REQUESTS = "land_dependencies_v1";
  private enum Matrix {
    WITHIN("within", 12, 21), FORWARD("coverage", 0, 60), REVERSE("reverse", 0, 33);

    final String name;
    final int contradictions;
    final int unresolved;

    Matrix(String name, int contradictions, int unresolved) {
      this.name = name;
      this.contradictions = contradictions;
      this.unresolved = unresolved;
    }
  }

  private record Item(String code, String id, String rule, PatternCatalog.Entry entry) {}

  @Test void firstTransfer() throws Exception {
    var ontology = Files.readString(Path.of(System.getProperty("land.ontology")));
    NlcdTest.checkDigest(ontology, "fa4a3cce45daea6a55c9d328a3b0735283ff5bc174ccc5040e673ca3212fd172");
    var vocabulary = LandCoverPrototypeTest.parseVocabulary(ontology);
    var out = Files.createDirectories(Path.of("target", "nlcd-transfer"));
    try (var authority = new LandAuthority()) {
      var source = authority.getCatalogs().get("nlcd_us_rules_v1");
      assertEquals(NlcdTest.source(), source);
      authority.bindWorldview(vocabulary);
      var requests = authority.getCatalogs().get(REQUESTS);
      var binding = authority.configure(new Authority.ConfigurationRequest(vocabulary.worldview(),
          "LAND", "land:LandCover", Map.of("urn", LandAuthority.URN, "domain", "LULC", "mode", "RULES",
              "coverageComparison", "COMPLETE", "catalogs", List.of(source.id(), REQUESTS))));
      var codes = items(authority, binding, source);
      var nodes = items(authority, binding, requests);
      assertEquals(48, nodes.size());
      Files.writeString(out.resolve("rules.tsv"), String.join("", codes.stream()
          .map(c -> c.code + "\t" + c.rule + "\n").toList()));
      var peers = matrix(authority, binding, vocabulary, codes, codes, out, Matrix.WITHIN);
      var forward = matrix(authority, binding, vocabulary, codes, nodes, out, Matrix.FORWARD);
      var reverse = matrix(authority, binding, vocabulary, nodes, codes, out, Matrix.REVERSE);

      // A checked-in record of the observation, never used to define a rule or select a match.
      List<String> rows;
      try (var in = getClass().getResourceAsStream("/nlcd-transfer.tsv")) {
        rows = new String(Objects.requireNonNull(in).readAllBytes(), StandardCharsets.UTF_8).lines().toList();
      }
      assertEquals(codes.size() + 1, rows.size());
      for (int i = 0; i < codes.size(); i++) {
        var c = codes.get(i);
        var cells = rows.get(i + 1).split("\t");
        assertEquals(c.code, cells[0]);
        assertEquals(cells[1], peers.get(c.code), c.code + " peers");
        assertEquals(cells[2], forward.get(c.code), c.code + " requests");
        var supplied = Set.of(cells[2].split(" "));
        for (var n : nodes)
          if (supplied.stream().anyMatch(x -> x.startsWith(n.code + "=")))
            for (var parent : n.entry.classParents())
              assertTrue(supplied.stream().anyMatch(x -> x.startsWith(parent + "=")), c.code + " -> " + parent);
      }
      var accepted = new TreeMap<String, String>();
      reverse.forEach((request, results) -> {
        if (!results.equals("-")) accepted.put(request, results);
      });
      assertEquals(Map.of("PerennialSnowOrIce", "12=0"), accepted);
    }
  }

  private static List<Item> items(LandAuthority authority, String binding, PatternCatalog catalog) {
    var list = authority.getCodelists(binding).get(catalog.id());
    return catalog.entries().stream().map(entry -> {
      var rule = entry.definitionCode();
      assertEquals(rule, list.value(entry.alias()), entry.alias());
      return new Item(entry.sourceCode(), catalog.identityCode(entry), rule, entry);
    }).toList();
  }

  private static Map<String, String> matrix(LandAuthority authority, String binding, RuleSemantics vocabulary,
      List<Item> sources, List<Item> targets, Path out, Matrix kind) throws Exception {
    var file = out.resolve(kind.name + ".tsv");
    int unresolved = 0;
    int contradictions = 0;
    var rows = new ArrayList<>(List.of("source\ttarget\tstatus\tdistance\tproof\tmissingCoverage\texplanation"));
    var results = new LinkedHashMap<String, String>();
    for (var candidate : sources) {
      var recorded = new ArrayList<String>();
      for (var target : targets) {
        String key = candidate.code + " -> " + target.code;
        var id = authority.semanticDistance(binding, target.id, candidate.id);
        var rule = authority.semanticDistance(binding, target.rule, candidate.rule);
        assertEquals(rule.status(), id.status(), key);
        assertEquals(rule.distance(), id.distance(), key);
        var proof = authority.compareIdentities(binding, candidate.rule, target.rule);
        boolean missing = proof.leftForRight().missingCoverage();
        boolean admitted = id.status() == Authority.DistanceStatus.COMPATIBLE;
        if (candidate == target) {
          assertTrue(admitted, key);
          assertEquals(0, id.distance(), key);
          assertEquals(PatternComparison.Status.EQUIVALENT, proof.status(), key);
        } else if (admitted) {
          assertEquals(id.distance() == 0 ? PatternComparison.Status.EQUIVALENT
              : PatternComparison.Status.LEFT_REFINES_RIGHT, proof.status(), key);
          recorded.add(target.code + "=" + id.distance());
        } else {
          assertEquals(-1, id.distance(), key);
          assertEquals(missing || proof.status() == PatternComparison.Status.DISJOINT,
              id.status() == Authority.DistanceStatus.INCOMPATIBLE, key);
          if (kind == Matrix.WITHIN && id.status() == Authority.DistanceStatus.UNKNOWN)
            recorded.add(target.code + "=?");
        }
        if (id.status() == Authority.DistanceStatus.UNKNOWN) unresolved++;
        if (proof.status() == PatternComparison.Status.DISJOINT) contradictions++;
        if (kind == Matrix.FORWARD && Set.of("21", "22", "23").contains(candidate.code)) {
          // A flat two-material description cannot currently discharge even one of its slots.
          // The positive sealing bounds for 22 and 23 have a separate, quantitative gap.
          if (Set.of("ArtificialSurface", "Vegetation").contains(target.code)
              || candidate.code.equals("21") && Set.of("HerbaceousCover", "Graminoids").contains(target.code))
            assertEquals(Authority.DistanceStatus.UNKNOWN, id.status(), key);
          if (target.code.equals("SealedSurface")) assertTrue(missing, key);
        }
        var why = id.status() == Authority.DistanceStatus.UNKNOWN
            ? RuleComparison.unprovenRequirements(candidate.entry.rule(), target.entry.rule(), vocabulary, true)
            : id.explanations();
        rows.add(String.join("\t", candidate.code, target.code, id.status().name(),
            Integer.toString(id.distance()), proof.status().name(), Boolean.toString(missing),
            String.join(" | ", why).replaceAll("\\s+", " ")));
      }
      results.put(candidate.code, recorded.isEmpty() ? "-" : String.join(" ", recorded));
    }
    Files.write(file, rows);
    assertEquals(kind.contradictions, contradictions, file.toString());
    assertEquals(kind.unresolved, unresolved, file.toString());
    return results;
  }
}
