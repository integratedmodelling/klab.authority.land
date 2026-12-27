package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.Test;

/**
 * Opt-in Stage 8 audit. Set -Dland.ontology=.../land.kwv and run -Dtest=LandPilotAudit.
 * CLI arguments (or -Dland.pilot.steps=classpath,dir1,dir2) name independent runs. Each
 * directory supplies one or both replacement YAML files. No changes carry between steps.
 * Outputs go to -Dland.pilot.out=target/land-pilot under each step's basename. Add
 * -Dland.pilot.strict=true to require disjoint peers and complete, ancestor-closed coverage.
 * With classpath, -Dland.pilot.repository=.../codelists.json verifies every published
 * alias and applies just the actual repository overrides before measuring the grid.
 */
public final class LandPilotAudit {
  private static final ObjectMapper JSON = new ObjectMapper();
  private static final java.util.regex.Pattern TOKEN = java.util.regex.Pattern.compile("0|[1-9][0-9]*|[DXI?]");
  private enum Legend {
    CLC("corine_2018_rules_v1", 44), IGBP("igbp_modis61_rules_v1", 17),
    WC("worldcover_2021_rules_v1", 11), NLCD("nlcd_us_rules_v1", 20),
    DEP("land_dependencies_v1", 0);

    final String id;
    final int size;
    Legend(String id, int size) { this.id = id; this.size = size; }
    String key(PatternCatalog.Entry e) { return name() + "-" + e.sourceCode(); }
  }

  @Test void pilot() throws Exception { main(); }

  public static void main(String... steps) throws Exception {
    if (steps.length == 0) steps = System.getProperty("land.pilot.steps", "classpath").split(",", -1);
    var file = Path.of(Objects.requireNonNull(System.getProperty("land.ontology"), "Set -Dland.ontology"));
    byte[] ontology = Files.readAllBytes(file);
    var vocabulary = LandCoverPrototypeTest.parseVocabulary(new String(ontology, StandardCharsets.UTF_8));
    var base = Path.of(System.getProperty("land.pilot.out", "target/land-pilot"));
    var names = new HashSet<String>();
    var failed = new ArrayList<String>();
    try (var provider = new LandAuthority()) {
      provider.bindWorldview(vocabulary);
      for (var step : steps) {
        Path input = step.equals("classpath") ? null : Path.of(step).toAbsolutePath().normalize();
        String name = input == null ? "classpath" : input.getFileName().toString();
        assertTrue(!step.isBlank() && names.add(name), "Empty or duplicate step name " + step);
        var run = new LandPilotAudit();
        run.digests.put("land.ontology", digest(ontology));
        run.select(provider, input);
        var parameters = new LinkedHashMap<String,Object>();
        parameters.put("urn", LandAuthority.URN);
        parameters.put("domain", "LULC");
        parameters.put("mode", "RULES");
        parameters.put("coverageComparison", "COMPLETE");
        parameters.put("catalogs", run.catalogs.values().stream().map(PatternCatalog::id).toList());
        if (System.getProperty("land.pilot.repository") != null) {
          assertNull(input, "Repository aliases identify the installed catalog editions");
          parameters.put("repositoryEntryDefinitions",
              run.repository(Path.of(System.getProperty("land.pilot.repository"))));
        }
        var id = provider.configure(new Authority.ConfigurationRequest(
            vocabulary.worldview(), "LAND", "land:LandCover", parameters));
        try {
          var info = run.measure(provider, id);
          if (!run.report(Files.createDirectories(base.resolve(name)), info)) failed.add(name);
        } finally {
          provider.releaseConfiguration(id);
        }
      }
    }
    assertTrue(failed.isEmpty(), "LAND audit failed in " + failed);
  }

  private final Map<Legend,PatternCatalog> catalogs = new EnumMap<>(Legend.class);
  private final Map<String,String> digests = new TreeMap<>();
  private final Map<String,Map<String,String>> cells = new LinkedHashMap<>();

  private static String digest(byte[] raw) throws Exception {
    return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw));
  }

  private void select(LandAuthority provider, Path dir) throws Exception {
    boolean replaced = false;
    for (var legend : Legend.values()) {
      String file = legend.id + ".yaml";
      var catalog = provider.getCatalogs().get(legend.id);
      if (dir != null && (legend == Legend.DEP || legend == Legend.NLCD) && Files.exists(dir.resolve(file))) {
        var bytes = Files.readAllBytes(dir.resolve(file));
        digests.put(file, digest(bytes));
        var parsed = PatternCatalogYaml.load(new ByteArrayInputStream(bytes));
        assertEquals(legend.id, parsed.id(), file);
        // Catalog IDs are immutable. Register a private edition, never replace a provider seed.
        catalog = new PatternCatalog(legend.id + "_pilot_" + digests.get(file).substring(0, 16),
            parsed.domain(), parsed.version(), parsed.source(), parsed.entries(), parsed.metadata());
        provider.registerCatalog(catalog);
        replaced = true;
      } else {
        try (var in = LandPilotAudit.class.getResourceAsStream("/catalogs/" + file)) {
          digests.put(file, digest(Objects.requireNonNull(in, file).readAllBytes()));
        }
      }
      if (legend != Legend.DEP) {
        assertEquals(legend.size, catalog.entries().size(), legend.id);
        assertTrue(catalog.entries().stream().allMatch(e -> e.classParents().isEmpty()), legend.id);
      } else assertFalse(catalog.entries().isEmpty());
      catalogs.put(legend, catalog);
      for (var entry : catalog.entries()) cells.put(legend.key(entry), new LinkedHashMap<>());
    }
    assertTrue(dir == null || replaced, "No variant catalog in " + dir);
  }

  private Map<String,Map<String,String>> repository(Path file) throws Exception {
    byte[] raw = Files.readAllBytes(file);
    digests.put("codelists.json", digest(raw));
    var document = JSON.readTree(raw);
    assertEquals(1, document.required("format").asInt());
    var namespaces = Map.of(Legend.CLC, "land.corine.rules", Legend.IGBP, "land.modis.rules",
        Legend.WC, "land.worldcover.rules", Legend.NLCD, "land.nlcd.us", Legend.DEP, "land.dependencies");
    var overrides = new TreeMap<String,Map<String,String>>();
    for (var item : catalogs.entrySet()) {
      var catalog = item.getValue();
      var list = document.required("codelists").required(namespaces.get(item.getKey()));
      assertEquals(catalog.id(), list.required("listId").asText());
      for (var entry : catalog.entries())
        assertEquals(catalog.identityCode(entry), list.required("entries").required(entry.alias()).asText());
    }
    for (var list : document.required("codelists")) {
      var rules = list.path("definitions");
      if (rules.isMissingNode()) continue;
      assertTrue(rules.isObject());
      var definitions = new TreeMap<String,String>();
      rules.fields().forEachRemaining(e -> definitions.put(e.getKey(), e.getValue().toString()));
      if (!definitions.isEmpty()) assertNull(overrides.put(list.required("listId").asText(), definitions));
    }
    return overrides;
  }

  private JsonNode measure(LandAuthority provider, String id) throws Exception {
    var info = JSON.readTree(provider.preview(id, "audit", "{\"operation\":\"describe\"}", null, null));
    assertEquals("COMPLETE", info.required("coverageComparison").asText());
    assertEquals(catalogs.size(), info.required("catalogs").size());
    int height = info.required("pageRows").asInt(), width = info.required("pageColumns").asInt();
    assertTrue(height > 0 && width > 0);
    for (var source : Legend.values()) {
      var from = catalogs.get(source);
      var entries = info.required("catalogs").required(source.ordinal());
      assertEquals(from.id(), entries.required("id").asText());
      assertEquals(from.entries().size(), entries.required("entries").size());
      for (int i = 0; i < from.entries().size(); i++) {
        var e = from.entries().get(i);
        var received = entries.required("entries").required(i);
        assertEquals(e.sourceCode(), received.required("code").asText());
        assertEquals(JSON.valueToTree(e.classParents()), received.required("parents"));
      }
      for (var target : Legend.values()) {
        // The API evaluates both directions separately. Use the actual reverse tokens,
        // never the converse of a forward admission. Self blocks check each cell twice.
        if (target.ordinal() < source.ordinal()) continue;
        var to = catalogs.get(target);
        var request = JSON.createObjectNode().put("operation", "audit").put("revision", info.required("revision").asText())
            .put("sourceCatalog", from.id()).put("targetCatalog", to.id());
        for (int i = 0; i < from.entries().size(); i += height) {
          for (int j = 0; j < to.entries().size(); j += width) {
            request.put("sourceOffset", i).put("targetOffset", j);
            var page = JSON.readTree(provider.preview(id, "audit", request.toString(), null, null));
            for (var field : List.of("revision", "policyFingerprint")) assertEquals(info.required(field), page.required(field));
            for (var field : List.of("sourceOffset", "targetOffset")) assertEquals(request.required(field), page.required(field));
            int rows = Math.min(height, from.entries().size() - i);
            int cols = Math.min(width, to.entries().size() - j);
            assertEquals(rows, page.required("forward").size());
            assertEquals(rows, page.required("reverse").size());
            for (int r = 0; r < rows; r++) {
              String a = source.key(from.entries().get(i + r));
              var forward = page.required("forward").required(r).asText().split(" ", -1);
              var reverse = page.required("reverse").required(r).asText().split(" ", -1);
              assertEquals(cols, forward.length);
              assertEquals(cols, reverse.length);
              for (int c = 0; c < cols; c++) {
                String b = target.key(to.entries().get(j + c));
                record(a, b, forward[c]);
                record(b, a, reverse[c]);
              }
            }
          }
        }
      }
    }
    cells.forEach((key, row) -> assertEquals(cells.keySet(), row.keySet(), key));
    return info;
  }

  private void record(String a, String b, String value) {
    assertTrue(TOKEN.matcher(value).matches(), value);
    var prior = cells.get(a).putIfAbsent(b, value);
    if (prior != null) assertEquals(prior, value, a + " -> " + b);
  }

  private static boolean admitted(String token) { return Character.isDigit(token.charAt(0)); }

  private static void write(Path path, List<String> rows) throws Exception {
    Files.writeString(path, String.join("\n", rows) + "\n");
  }

  private boolean report(Path out, JsonNode info) throws Exception {
    var dep = catalogs.get(Legend.DEP);
    var parents = new LinkedHashMap<String,List<String>>();
    for (var child : dep.entries()) parents.put(Legend.DEP.key(child), dep.entries().stream()
        .filter(p -> dep.strictlyIncludes(p, child)).map(Legend.DEP::key).toList());
    var decisions = new ArrayList<>(List.of("candidate\ttarget\ttoken"));
    var peers = new ArrayList<>(List.of("candidate\ttarget\ttoken"));
    var missing = new ArrayList<>(List.of("candidate\trequest\tancestor\ttoken"));
    var coverage = new ArrayList<>(List.of("candidate\trequests"));
    var issues = new ArrayList<String>();
    var uncovered = new ArrayList<String>();
    var served = new TreeSet<String>();
    var blocks = new LinkedHashMap<String,Map<String,Integer>>();
    int diagonal = 0, strict = 0, admissions = 0;
    for (var source : Legend.values()) {
      for (var entry : catalogs.get(source).entries()) {
        String a = source.key(entry);
        var row = cells.get(a);
        var hits = new ArrayList<String>();
        for (var target : Legend.values()) {
          var counts = blocks.computeIfAbsent(source + "->" + target, k -> new TreeMap<>());
          for (var requested : catalogs.get(target).entries()) {
            String b = target.key(requested), token = row.get(b);
            boolean compatible = admitted(token);
            counts.merge(compatible ? "compatible" : token, 1, Integer::sum);
            String line = String.join("\t", a, b, token);
            decisions.add(line);
            if (a.equals(b)) {
              if (token.equals("0")) diagonal++;
              else issues.add("Self-distance: " + line);
            } else if (target == Legend.DEP && source == Legend.DEP) {
              if (parents.get(a).contains(b)) {
                if (compatible && !token.equals("0")) strict++;
                else issues.add("Missing strict inclusion: " + line);
              } else if (compatible) issues.add("Undeclared inclusion: " + line);
            } else if (source == target) {
              if (compatible || token.equals("?")) peers.add(line);
            } else if (target == Legend.DEP && compatible) {
              admissions++;
              hits.add(b + "=" + token);
              served.add(b);
              for (var parent : parents.get(b))
                if (!admitted(row.get(parent))) missing.add(String.join("\t", a, b, parent, row.get(parent)));
            }
          }
        }
        if (source != Legend.DEP) {
          coverage.add(a + "\t" + String.join(" ", hits));
          if (hits.isEmpty()) uncovered.add(a);
        }
      }
    }
    write(out.resolve("cells.tsv"), decisions);
    write(out.resolve("peers.tsv"), peers);
    write(out.resolve("coverage.tsv"), coverage);
    write(out.resolve("missing-ancestors.tsv"), missing);
    int covered = coverage.size() - 1 - uncovered.size();
    int sources = cells.size() - dep.entries().size();
    boolean clean = issues.isEmpty() && peers.size() == 1 && covered == sources && missing.size() == 1
        && served.size() == dep.entries().size();
    var summary = new LinkedHashMap<String,Object>();
    summary.put("sha256", digests);
    summary.put("policyFingerprint", info.required("policyFingerprint"));
    summary.put("coverageComparison", info.required("coverageComparison"));
    summary.put("cells", decisions.size() - 1);
    summary.put("zeroDiagonal", diagonal);
    summary.put("strictInclusions", strict);
    summary.put("structuralIssues", issues);
    summary.put("peerIssues", peers.size() - 1);
    summary.put("covered", covered);
    summary.put("uncovered", uncovered);
    summary.put("admissions", admissions);
    summary.put("servedRequests", served.size());
    summary.put("missingAncestors", missing.size() - 1);
    summary.put("passesStrictGate", clean);
    summary.put("blocks", blocks);
    write(out.resolve("summary.json"), List.of(JSON.writerWithDefaultPrettyPrinter().writeValueAsString(summary)
        .replace("\r\n", "\n")));
    System.out.printf("%s: %d cells, %d zero diagonals, %d strict inclusions, %d peer issues, %d/%d covered, %d missing ancestors%n",
        out, decisions.size() - 1, diagonal, strict, peers.size() - 1, covered, sources, missing.size() - 1);
    return issues.isEmpty() && (!Boolean.getBoolean("land.pilot.strict") || clean);
  }
}
