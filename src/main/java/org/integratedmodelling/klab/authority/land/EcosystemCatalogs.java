package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.PatternRule.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.*;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Compile necessary ecological findings to ordinary version-2 rules. Source membership
 * remains stronger than this projection. No source code or alias enters the criteria.
 */
final class EcosystemCatalogs {
  static final String SHARED = "ecosystem_dependencies_v1";
  private record Inventory(String table, String reference, String prefix, String title) {}
  private static final Map<String, Inventory> SOURCES = Map.of(
      "get21_ecosystem_pilot", new Inventory("get21", "get21", "Get", "GET 2.1 realms, biomes and functional groups"),
      "eunis2021_terrestrial_pilot", new Inventory("eunis2021", "eunis2021-terrestrial", "Eunis", "EUNIS terrestrial 2021 level 3"),
      "eunis2022_marine_pilot", new Inventory("eunis2022", "eunis2022-marine", "Eunis", "EUNIS marine 2022 level 3 and selected level 4"),
      "eunis2012_inland_pilot", new Inventory("eunis2012", "eunis2012-inland", "Eunis", "EUNIS inland waters 2012 level 3"));
  private static final Support SUPPORT = new Support("habitat-footprint", "characteristic-regime", "patch-character");
  private static final ObjectMapper JSON = new ObjectMapper();
  private record Finding(PredicateType type, String reference, List<String> entails) {}

  static boolean projection(PatternCatalog catalog) {
    return catalog.domain() == PatternCatalog.Domain.ECOSYSTEM && SOURCES.containsKey(catalog.id());
  }

  static boolean habitatRules(String id) {
    return SHARED.equals(id) || SOURCES.containsKey(id);
  }

  static boolean hasExclusion(Clause clause) {
    if (clause instanceof Qualification q) return !q.present();
    if (clause instanceof Group group)
      for (var child : group.children()) if (hasExclusion(child)) return true;
    return false;
  }

  private static final Map<String, Finding> FINDINGS;
  static final PatternCatalog DEPENDENCIES;

  static {
    try {
      var findings = new TreeMap<String, Finding>();
      for (var row : rows("findings", "name\ttype\treference\tentails")) {
        var finding = new Finding(PredicateType.valueOf(row[1]), row[2], words(row[3]));
        require(findings.put(row[0], finding) == null, "Duplicate finding " + row[0]);
      }
      FINDINGS = Map.copyOf(findings);
      DEPENDENCIES = dependencies(FINDINGS);
    } catch (IOException e) {
      throw new UncheckedIOException("Invalid ecosystem vocabulary or dependencies", e);
    }
  }

  static Map<String, PatternCatalog> load(Map<String, PatternCatalog> pilots) {
    try {
      var result = new TreeMap<String, PatternCatalog>();
      for (var entry : SOURCES.entrySet()) {
        var seed = pilots.get(entry.getKey());
        result.put(seed.id(), compile(seed, entry.getValue(), FINDINGS));
      }
      result.put(SHARED, DEPENDENCIES);
      return Map.copyOf(result);
    } catch (IOException e) {
      throw new UncheckedIOException("Invalid ecosystem catalog resources", e);
    }
  }

  private static PatternCatalog compile(PatternCatalog seed, Inventory spec, Map<String, Finding> findings)
      throws IOException {
    JsonNode reference;
    try (var in = resource("/reference/" + spec.reference + "-level3.json")) {
      reference = JSON.readTree(in);
    }
    var labels = new HashMap<String, JsonNode>();
    for (var field : List.of("entries", "selectedDeeperRecords"))
      for (var item : reference.path(field)) {
        var code = item.required("code").asText();
        require(labels.put(code, item) == null, "Duplicate reference " + code);
      }
    var previous = new HashMap<String, PatternCatalog.Entry>();
    seed.entries().forEach(e -> previous.put(e.sourceCode(), e));
    var levels = new HashMap<String, Integer>();
    var lineage = new HashMap<String, String>();
    var inherited = new HashMap<String, Set<String>>();
    var entries = new ArrayList<PatternCatalog.Entry>();
    for (var row : rows(spec.table, "code\tlevel\tparent\tlabel\tfacts\tnote")) {
      String code = row[0], parent = row[2], label = row[3];
      int level = Integer.parseInt(row[1]);
      boolean root = level == (spec.table.equals("get21") ? 1 : 3);
      require(root ? parent.isEmpty() : Objects.equals(levels.get(parent), level - 1),
          "Missing or out-of-order parent for " + code);
      levels.put(code, level);
      lineage.put(code, parent);
      if (level >= 3) {
        var item = labels.remove(code);
        require(item != null && item.required("level").asInt() == level && label.isEmpty(),
            "Invalid inventory row " + code);
        if (item.has("biome"))
          require(parent.equals(item.get("biome").asText())
              && item.required("realm").asText().equals(lineage.get(parent)), "GET lineage " + code);
        label = item.required("label").asText();
      } else require(level >= 1 && spec.table.equals("get21"), "Unexpected level " + code);
      var facts = new TreeSet<>(inherited.getOrDefault(parent, Set.of()));
      facts.addAll(words(row[4]));
      inherited.put(code, facts);
      var old = previous.remove(code);
      var alias = old != null ? old.alias() : spec.prefix + code.replace('.', '_');
      var source = old != null && old.source() != null ? old.source() : seed.source();
      var aliases = old == null ? List.<String>of() : old.aliases();
      entries.add(entry(code, alias, label, source, row[5], aliases, words(parent), facts, findings));
    }
    require(labels.isEmpty() && previous.isEmpty(), "Missing reference or pilot entries in " + spec.table);
    return new PatternCatalog(seed.id(), seed.domain(), seed.version(), seed.source(), entries,
        new PatternCatalog.Metadata(spec.title, seed.metadata().sourceVersion(), true,
            List.of("Necessary evidence for shared dependencies. Only explicit source inclusion licenses a native class."), false));
  }

  private static PatternCatalog dependencies(Map<String, Finding> findings) throws IOException {
    var entries = new ArrayList<PatternCatalog.Entry>();
    var source = URI.create("urn:klab:ecosystem:dependencies:1");
    for (var row : rows("dependencies", "alias\tlabel\tparents\tfacts\tnote"))
      entries.add(entry(row[0], row[0], row[1], source, row[4], List.of(), words(row[2]),
          new TreeSet<>(words(row[3])), findings));
    return new PatternCatalog(SHARED, PatternCatalog.Domain.ECOSYSTEM, "draft-1", source, entries,
        new PatternCatalog.Metadata("Shared ecological dependencies", "imod ecosystem dependencies v1",
            true, List.of("Positive evidence on one habitat footprint over its characteristic regime."), false));
  }

  private static PatternCatalog.Entry entry(String code, String alias, String label, URI source,
      String note, List<String> aliases, List<String> parents, Set<String> facts, Map<String, Finding> findings) {
    require(!facts.isEmpty() && !note.isBlank(), "Missing findings or review note for " + code);
    var required = new TreeSet<String>();
    List<Clause> clauses = new ArrayList<>();
    for (var fact : facts) {
      if (fact.startsWith("!")) {
        var finding = findings.get(fact.substring(1));
        require(finding != null && finding.type == PredicateType.ATTRIBUTE, "Invalid exclusion " + fact);
        // A denial needs its own worldview proof. Never contrapose a positive entailment.
        clauses.add(new Qualification("patch", finding.type, finding.reference, false, SUPPORT));
        continue;
      }
      if (!fact.contains("|")) {
        expand(fact, findings, required, new HashSet<>());
        continue;
      }
      // A union alone cannot establish any particular region or material.
      List<Clause> alternatives = new ArrayList<>();
      for (var name : fact.split("\\|", -1)) {
        // Preserve the implications of each alternative inside that branch only.
        var branch = new TreeSet<String>();
        expand(name, findings, branch, new HashSet<>());
        alternatives.add(conjunction(qualifications(branch, findings)));
      }
      clauses.add(new Group(Logic.ANY, 0, alternatives));
    }
    clauses.addAll(qualifications(required, findings));
    var rule = new PatternRule(2, composition(required),
        List.of(new Participant("patch", List.of(), "ecology:HabitatPatch")), List.of(),
        conjunction(clauses),
        new Provenance(source.toString(), code, note));
    return new PatternCatalog.Entry(alias, label, null, code, source, List.of(note), rule,
        PatternCatalog.EntryVerification.UNVERIFIED, PatternCatalog.DefinitionReview.DRAFT, aliases, parents);
  }

  private static List<Clause> qualifications(Set<String> names, Map<String, Finding> findings) {
    var clauses = new ArrayList<Clause>();
    for (var name : names) {
      var finding = findings.get(name);
      clauses.add(new Qualification("patch", finding.type, finding.reference, true, SUPPORT));
    }
    return clauses;
  }

  private static Clause conjunction(List<Clause> clauses) {
    return clauses.size() == 1 ? clauses.getFirst() : new Group(Logic.ALL, 0, clauses);
  }

  /**
   * Only project a surface component where its occurrence follows from the habitat.
   * In particular, substrate at depth is not exposed land cover. No threshold, use,
   * establishment method or parcel arrangement follows from woody cover alone.
   */
  private static String composition(Set<String> evidence) {
    if (evidence.contains("TreeDominated")) {
      String tree = evidence.contains("Broadleaved") ? "BroadleavedTree"
          : evidence.contains("Coniferous") ? "ConiferTree" : "Tree";
      return "land:DominantCover(land:" + tree + ")";
    }
    if (evidence.contains("ForestOrThicket")) return "land:ArealCoverage(land:WoodyVegetation)";
    if (evidence.contains("Woodland")) return "land:ArealCoverage(land:Tree)";
    if (evidence.contains("Shrubland")) return "land:ArealCoverage(land:Shrub)";
    if (evidence.contains("Herbaceous")) return "land:ArealCoverage(land:Herb)";
    if (evidence.contains("PerennialSnowOrIce")) return "land:ArealCoverage(land:SnowOrIce)";
    if (evidence.contains("BuiltEnvironment")) return "land:ArealCoverage(land:BuiltStructure)";
    if (evidence.contains("Cropland")) return "land:ArealCoverage(land:Cropland)";
    if (evidence.contains("CryptogamDominated")) return "land:DominantCover(land:Cryptogam)";
    if (evidence.contains("InlandWater") && evidence.contains("FlowingWater"))
      return "land:ArealCoverage(land:SurfaceWater)";
    return "earth:ArealCoverage(earth:FootprintComponent)";
  }

  private static void expand(String name, Map<String, Finding> findings, Set<String> complete, Set<String> path) {
    if (complete.contains(name)) return;
    var finding = findings.get(name);
    require(finding != null && path.add(name), "Unknown or circular ecosystem finding " + name);
    for (String parent : finding.entails) expand(parent, findings, complete, path);
    path.remove(name);
    complete.add(name);
  }

  private static List<String> words(String value) {
    return value.isEmpty() ? List.of() : List.of(value.split(" ", -1));
  }

  private static InputStream resource(String name) throws IOException {
    var stream = EcosystemCatalogs.class.getResourceAsStream(name);
    if (stream == null) throw new FileNotFoundException(name);
    return stream;
  }

  private static List<String[]> rows(String name, String header) throws IOException {
    try (var reader = new BufferedReader(new InputStreamReader(
        resource("/ecosystems/" + name + ".tsv"), StandardCharsets.UTF_8))) {
      require(header.equals(reader.readLine()), "Unexpected header in " + name);
      int columns = header.split("\t").length;
      var result = new ArrayList<String[]>();
      for (String line; (line = reader.readLine()) != null; ) {
        var fields = line.split("\t", -1);
        require(fields.length == columns && !fields[0].isBlank(), "Invalid row in " + name + ": " + line);
        result.add(fields);
      }
      return result;
    }
  }

  private static void require(boolean valid, String message) {
    if (!valid) throw new IllegalArgumentException(message);
  }
}
