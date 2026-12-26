package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.Test;

/** Checks actual RULES mediation, independently of the hierarchy on the source entries. */
class LandDependencyTest {
  private static final String ID = "land_dependencies_v1";
  private static final String NAMESPACE = "land.dependencies";
  private static final Path OUTPUT = Path.of("target", "land-dependency-audit");
  private static final String HEADER = "candidate\ttarget\tstatus\tdistance";
  private record Expected(int batch, String reject, Set<String> sources) {}
  private record Item(String key, String alias, String definition, PatternCatalog.Entry entry) {}

  private static Map<String, Expected> expectations() throws Exception {
    var result = new LinkedHashMap<String, Expected>();
    try (var in = LandDependencyTest.class.getResourceAsStream("/land-dependencies.tsv")) {
      for (var line : new String(Objects.requireNonNull(in).readAllBytes(), StandardCharsets.UTF_8)
          .lines().skip(1).toList()) {
        var parts = line.split("\t");
        assertEquals(4, parts.length, line);
        var expected = new Expected(Integer.parseInt(parts[0]), parts[2], Set.of(parts[3].split(" ")));
        assertNull(result.put(parts[1], expected), line);
      }
    }
    return result;
  }

  @Test void dependencyCoverageAndStrictHierarchy() throws Exception {
    var expected = expectations();
    boolean stage = Boolean.getBoolean("land.stage6");
    String ontology;
    if (stage) ontology = Files.readString(Path.of(System.getProperty("land.ontology")));
    else try (var in = getClass().getResourceAsStream("/vocabularies/landcover.kwv")) {
      ontology = new String(Objects.requireNonNull(in).readAllBytes(), StandardCharsets.UTF_8);
    }
    var vocabulary = LandCoverPrototypeTest.parseVocabulary(ontology);
    try (var authority = new LandAuthority()) {
      authority.bindWorldview(vocabulary);
      var seed = authority.getCatalogs().get(ID);
      assertEquals(expected.keySet(), new HashSet<>(seed.entries().stream().map(PatternCatalog.Entry::sourceCode).toList()));
      var overrides = new LinkedHashMap<String, Map<String, String>>();
      if (stage) overrides.putAll(LandMediationAudit.candidateDefinitions(authority));
      var previous = Set.<String>of();
      for (int batch : stage && Boolean.getBoolean("land.steps") ? List.of(1, 2, 3) : List.of(3)) {
        // A separate immutable catalog ID for each prefix avoids changing a configured edition.
        var catalog = batch == 3 ? seed : new PatternCatalog(ID + "_step" + batch, seed.domain(),
            seed.version(), seed.source(), seed.entries().stream()
                .filter(e -> expected.get(e.sourceCode()).batch() <= batch).toList(), seed.metadata());
        if (batch != 3) authority.registerCatalog(catalog);
        var selected = new ArrayList<>(LandMediationAudit.CATALOGS);
        selected.add(catalog.id());
        var definitions = new LinkedHashMap<>(overrides);
        if (stage) definitions.put(catalog.id(), definitions(catalog));
        var request = new Authority.ConfigurationRequest(vocabulary.worldview(), "LAND", "land:LandCover",
            Map.of("urn", LandAuthority.URN, "domain", "LULC", "mode", "RULES", "catalogs", selected,
                "coverageComparison", "COMPLETE", "repositoryEntryDefinitions", definitions));
        var binding = authority.configure(request);
        var out = Files.createDirectories(batch == 3 ? OUTPUT : OUTPUT.resolve("step-" + batch));
        try {
          var covered = audit(authority, binding, catalog, vocabulary, expected, out);
          assertTrue(covered.containsAll(previous));
          if (batch == 3) assertEquals(72, covered.size());
          previous = covered;
          if (stage) {
            LandMediationAudit.checkCandidateClassifications(authority, binding, out.resolve("within-catalog.tsv"));
            if (batch == 3) export(seed, definitions.get(ID), ontology);
          }
        } finally {
          authority.releaseConfiguration(binding);
        }
      }
    }
  }

  private static Map<String, String> definitions(PatternCatalog catalog) {
    var result = new TreeMap<String, String>();
    for (var entry : catalog.entries())
      result.put(catalog.identityCode(entry), CatalogRuleEditor.json(entry.rule()));
    return result;
  }

  private static void export(PatternCatalog seed, Map<String, String> definitions, String ontology) throws Exception {
    var json = new ObjectMapper().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
    var root = json.readTree(Path.of("target", "land-stage5-codelists.json").toFile());
    var lists = (ObjectNode) root.required("codelists");
    assertFalse(lists.has(NAMESPACE));
    for (var list : lists) assertNotEquals(ID, list.required("listId").asText());
    var addition = lists.putObject(NAMESPACE);
    addition.put("listId", ID).put("providerDeclared", true).put("acceptsProposals", false);
    var aliases = addition.putObject("entries");
    var rules = addition.putObject("definitions");
    for (var entry : seed.entries()) {
      var key = seed.identityCode(entry);
      aliases.put(entry.alias(), key);
      rules.set(key, json.readTree(definitions.get(key)));
    }
    var output = Path.of("target", "land-stage6-codelists.json");
    json.writerWithDefaultPrettyPrinter().writeValue(output.toFile(), root);
    assertEquals(root, json.readTree(output.toFile()));
    // Produce a separate opt-in binding. Never edit the user's active worldview or repository.
    String last = "\"worldcover_2021_rules_v1\"";
    String namespace = "worldcover_2021_rules_v1: \"land.worldcover.rules\"";
    for (var anchor : List.of(last, namespace)) {
      assertTrue(ontology.contains(anchor), anchor);
      assertEquals(ontology.indexOf(anchor), ontology.lastIndexOf(anchor));
    }
    var newline = ontology.contains("\r\n") ? "\r\n" : "\n";
    var result = ontology.replace(last, last + "," + newline + "            \"" + ID + "\"")
        .replace(namespace, namespace + "," + newline + "            " + ID + ": \"" + NAMESPACE + "\"");
    LandCoverPrototypeTest.parseVocabulary(result);
    Files.writeString(Path.of("target", "land-stage6.kwv"), result);
  }

  private static Set<String> audit(LandAuthority authority, String binding, PatternCatalog catalog,
      RuleSemantics semantics, Map<String, Expected> expected, Path out) throws Exception {
    var sources = new LinkedHashMap<String, Item>();
    var nodes = new LinkedHashMap<String, Item>();
    var lists = authority.getCodelists(binding);
    var identities = new HashSet<String>();
    var definitions = new HashSet<String>();
    for (var id : lists.keySet()) {
      var dependency = id.equals(catalog.id());
      var current = authority.getCatalogs().get(id);
      var prefix = dependency ? "" :
          List.of("CLC", "IGBP", "WC").get(LandMediationAudit.CATALOGS.indexOf(id)) + "-";
      for (var e : current.entries()) {
        String key = prefix + e.sourceCode();
        var canonical = (String) lists.get(id).value(e.alias());
        assertEquals(PatternRuleYaml.canonical(e.rule()), canonical, key);
        assertTrue(definitions.add(canonical), "Duplicate canonical rule " + key);
        assertTrue(identities.add(current.identityCode(e)), "Duplicate entry " + key);
        var item = new Item(key, current.identityCode(e), canonical, e);
        assertNull((dependency ? nodes : sources).put(key, item));
      }
    }
    assertEquals(72, sources.size());
    assertEquals(catalog.entries().size(), nodes.size());
    Files.write(out.resolve("rules.tsv"), nodes.values().stream()
        .map(n -> n.key + "\t" + n.definition).toList());
    // A permanent inundation or mangrove finding supplies a surface component.
    // Neither definition establishes a dedicated sport or recreation use.
    var recreation = sources.get("CLC-142");
    for (var code : List.of("IGBP-11", "WC-95")) {
      var candidate = sources.get(code);
      assertEquals(Authority.DistanceStatus.INCOMPATIBLE,
          authority.semanticDistance(binding, recreation.alias, candidate.alias).status(), code);
      var missing = RuleComparison.unprovenRequirements(candidate.entry.rule(), recreation.entry.rule(), semantics, true);
      assertEquals(1, missing.size(), code);
      assertTrue(missing.getFirst().contains("LeisureUse") && missing.getFirst().contains("SportUse"), code);
    }
    var coverage = new ArrayList<>(List.of(HEADER));
    var hierarchy = new ArrayList<>(List.of(HEADER));
    var reverse = new ArrayList<>(List.of(HEADER));
    var reverseMatches = new TreeSet<String>();
    var needs = new ArrayList<>(List.of("candidate\ttarget\tproof\tmissingCoverage\tunmet"));
    var covered = new TreeSet<String>();
    var matches = new TreeMap<String, Set<String>>();
    for (var target : nodes.values()) {
      var wanted = expected.get(target.key);
      assertTrue(sources.containsKey(wanted.reject));
      assertFalse(wanted.sources.contains(wanted.reject));
      assertTrue(target.entry.notes().stream().anyMatch(s -> s.contains(wanted.reject)), target.key);
      var got = new TreeSet<String>();
      for (var source : sources.values()) {
        var score = check(authority, binding, source, target, coverage);
        if (check(authority, binding, target, source, reverse).status() == Authority.DistanceStatus.COMPATIBLE)
          reverseMatches.add(target.key + " -> " + source.key);
        if (score.status() == Authority.DistanceStatus.COMPATIBLE) {
          assertTrue(score.distance() > 0, "Unexpected equivalence " + source.key + " -> " + target.key);
          got.add(source.key);
        } else {
          var proof = authority.compareIdentities(binding, source.definition, target.definition);
          var unmet = RuleComparison.unprovenRequirements(source.entry.rule(), target.entry.rule(), semantics, true);
          needs.add(String.join("\t", source.key, target.key, proof.status().name(),
              Boolean.toString(proof.leftForRight().missingCoverage()),
              String.join(" | ", unmet).replaceAll("\\s+", " ")));
        }
      }
      assertEquals(wanted.sources, got, target.key);
      assertFalse(got.isEmpty(), target.key);
      assertTrue(got.size() < sources.size(), target.key);
      matches.put(target.key, got);
      covered.addAll(got);
    }
    for (var source : nodes.values()) {
      for (var target : nodes.values()) {
        var score = check(authority, binding, source, target, hierarchy);
        var pair = source.key + " -> " + target.key;
        boolean self = source == target;
        boolean ancestor = catalog.strictlyIncludes(target.entry, source.entry);
        assertEquals(self || ancestor, score.status() == Authority.DistanceStatus.COMPATIBLE, pair);
        if (self) assertEquals(0, score.distance(), pair);
        if (ancestor) {
          assertTrue(score.distance() > 0, pair);
          assertEquals(PatternComparison.Status.LEFT_REFINES_RIGHT,
              authority.compareIdentities(binding, source.definition, target.definition).status(), pair);
          assertTrue(matches.get(target.key).containsAll(matches.get(source.key)), pair);
        }
      }
    }
    // A dense, dominant stand meets WC 10 under closed omission of mangroves.
    // Generic tree requests alone must not supply a more specific native class.
    assertEquals(nodes.containsKey("DenseTallTrees") ? Set.of("DenseTallTrees -> WC-10") : Set.of(),
        reverseMatches);
    Files.write(out.resolve("reverse.tsv"), reverse);
    Files.write(out.resolve("coverage.tsv"), coverage);
    Files.write(out.resolve("hierarchy.tsv"), hierarchy);
    Files.write(out.resolve("unmet.tsv"), needs);
    System.out.printf("LAND %s: %d dependencies, %d admissions, %d/72 classes%n",
        catalog.id(), nodes.size(), matches.values().stream().mapToInt(Set::size).sum(), covered.size());
    return covered;
  }

  private static Authority.SemanticDistance check(LandAuthority authority, String binding, Item source,
      Item target, List<String> rows) {
    var direct = authority.semanticDistance(binding, target.definition, source.definition);
    var entry = authority.semanticDistance(binding, target.alias, source.alias);
    var pair = source.key + " -> " + target.key;
    assertEquals(direct.status(), entry.status(), pair);
    assertEquals(direct.distance(), entry.distance(), pair);
    rows.add(String.join("\t", source.key, target.key, direct.status().name(), Integer.toString(direct.distance())));
    return direct;
  }
}
