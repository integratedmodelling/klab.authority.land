package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;

/** Explicit full dashboard sweep. Run with -Dtest=EcosystemPreviewAudit. */
class EcosystemPreviewAudit extends EcosystemPreviewFixture {
  private static final Path OUTPUT = Path.of("target", "stage13", "preview");
  private static final List<String> MEMBERSHIP = List.of("forward", "reverse");
  private static final List<String> NATIVE = List.of("forward", "reverse", "evidenceForward", "evidenceReverse");

  @Test void allCatalogDirections() throws Exception {
    Files.createDirectories(OUTPUT);
    write("describe", descriptor);
    writeDetails();
    var matrices = JSON.createObjectNode();
    IDS.forEach(id -> matrices.putObject(id));
    var support = new HashMap<String, Set<String>>();
    int cells = 0;
    for (int i = 0; i < IDS.size(); i++) {
      for (int j = i; j < IDS.size(); j++) {
        String a = IDS.get(i), b = IDS.get(j);
        var block = collect(a, b);
        int size = size(a) * size(b);
        cells += i == j ? size : 2 * size;
        matrices.withObjectProperty(a).set(b, JSON.valueToTree(lines(block)));
        if (i != j) matrices.withObjectProperty(b).set(a, JSON.valueToTree(lines(transpose(block))));
        if (b.equals(SHARED)) checkShared(a, block, support);
        if (i == j) checkConsistency(a, block);
        else if (!b.equals(SHARED)) {
          // Neither a common witness nor a complete projection issues another inventory's code.
          for (var key : MEMBERSHIP)
            for (var row : block.get(key))
              for (var token : row) assertFalse(admitted(token));
        }
        System.out.printf("%s / %s checked, %d directions%n", a, b, cells);
      }
    }
    assertEquals(841 * 841, cells);
    assertEquals(151, support.size());
    assertEquals(118, support.values().stream().filter(s -> s.size() > 1).count());
    write("matrices", matrices);
  }

  private void checkShared(String id, Map<String, String[][]> block, Map<String, Set<String>> support) {
    var matched = new HashSet<String>();
    int admissions = 0;
    for (int i = 0; i < size(id); i++) {
      int hits = 0;
      for (int j = 0; j < size(SHARED); j++) {
        if (!id.equals(SHARED)) assertEquals("?", block.get("reverse")[i][j]);
        if (!admitted(block.get("forward")[i][j])) continue;
        var dependency = catalogs.get(SHARED).entries().get(j).sourceCode();
        if (!id.equals(SHARED)) support.computeIfAbsent(dependency, k -> new HashSet<>()).add(id);
        matched.add(dependency);
        admissions++;
        hits++;
      }
      assertTrue(hits > 0, id + " row " + i);
    }
    assertEquals(Map.of(GET, 755, TERRESTRIAL, 1661, MARINE, 1364, INLAND, 100, SHARED, 337).get(id), admissions);
    assertEquals(Map.of(GET, 135, TERRESTRIAL, 96, MARINE, 29, INLAND, 28, SHARED, 151).get(id), matched.size());
  }

  private void checkConsistency(String id, Map<String, String[][]> block) {
    var catalog = catalogs.get(id);
    int ancestors = 0, conflicts = 0, unknown = 0;
    for (int i = 0; i < size(id); i++) {
      for (int j = 0; j < size(id); j++) {
        String value = block.get("forward")[i][j];
        assertEquals(value, block.get("reverse")[j][i]);
        if (!id.equals(SHARED))
          assertEquals(block.get("evidenceForward")[i][j], block.get("evidenceReverse")[j][i]);
        if (i == j) assertEquals("0", value);
        else if (catalog.strictlyIncludes(catalog.entries().get(j), catalog.entries().get(i))) {
          assertTrue(admitted(value) && Integer.parseInt(value) > 0);
          ancestors++;
        } else {
          assertFalse(admitted(value));
          if (!id.equals(SHARED)) {
            assertFalse(admitted(block.get("evidenceForward")[i][j]), "Unrelated native projection containment");
            if (value.equals("D")) conflicts++;
            else {
              assertEquals("?", value);
              unknown++;
            }
          }
        }
      }
    }
    assertEquals(Map.of(GET, 245, MARINE, 4, SHARED, 186).getOrDefault(id, 0), ancestors);
    assertEquals(Map.of(TERRESTRIAL, 192, INLAND, 2).getOrDefault(id, 0), conflicts);
    assertEquals(Map.of(GET, 20925, TERRESTRIAL, 72438, MARINE, 63752, INLAND, 418, SHARED, 0).get(id), unknown);
  }

  private static boolean admitted(String token) {
    return Character.isDigit(token.charAt(0));
  }

  private int size(String id) { return catalogs.get(id).entries().size(); }

  private Map<String, String[][]> collect(String a, String b) throws Exception {
    int rows = descriptor.required("pageRows").asInt(), columns = descriptor.required("pageColumns").asInt();
    assertTrue(rows > 0 && columns > 0 && rows * columns <= 576);
    var fields = a.equals(SHARED) || b.equals(SHARED) ? MEMBERSHIP : NATIVE;
    var block = new LinkedHashMap<String, String[][]>();
    fields.forEach(key -> block.put(key, new String[size(a)][size(b)]));
    for (int i = 0; i < size(a); i += rows) {
      for (int j = 0; j < size(b); j += columns) {
        var response = page(a, i, b, j);
        for (var key : fields) {
          var lines = response.required(key);
          assertEquals(Math.min(rows, size(a) - i), lines.size());
          for (int r = 0; r < lines.size(); r++) {
            var tokens = lines.get(r).asText().split(" ");
            assertEquals(Math.min(columns, size(b) - j), tokens.length);
            System.arraycopy(tokens, 0, block.get(key)[i + r], j, tokens.length);
          }
        }
      }
    }
    return block;
  }

  private static Map<String, String[][]> transpose(Map<String, String[][]> block) {
    var transposed = new LinkedHashMap<String, String[][]>();
    block.forEach((key, cells) -> {
      var matrix = new String[cells[0].length][cells.length];
      for (int i = 0; i < cells.length; i++)
        for (int j = 0; j < matrix.length; j++) matrix[j][i] = cells[i][j];
      transposed.put(switch (key) {
        case "forward" -> "reverse";
        case "reverse" -> "forward";
        case "evidenceForward" -> "evidenceReverse";
        case "evidenceReverse" -> "evidenceForward";
        default -> throw new AssertionError(key);
      }, matrix);
    });
    return transposed;
  }

  private static Map<String, List<String>> lines(Map<String, String[][]> block) {
    var result = new LinkedHashMap<String, List<String>>();
    block.forEach((key, cells) -> result.put(key, Arrays.stream(cells).map(row -> String.join(" ", row)).toList()));
    return result;
  }

  private void writeDetails() throws Exception {
    var examples = JSON.createArrayNode();
    var probes = List.of(
        List.of(TERRESTRIAL, "Q46", TERRESTRIAL, "Q42"), List.of(TERRESTRIAL, "N18", TERRESTRIAL, "N1A"),
        List.of(INLAND, "C3.2", INLAND, "C3.3"), List.of(MARINE, "MA522", MARINE, "MA52"),
        List.of(GET, "M1.1", GET, "M"), List.of(MARINE, "MA522", GET, "M"),
        List.of(GET, "M1.1", MARINE, "MA522"), List.of(GET, "M", SHARED, "Marine"),
        List.of(MARINE, "MA522", SHARED, "MarineSeagrass"), List.of(MARINE, "MB252", SHARED, "MarineSeagrass"),
        List.of(GET, "M1.1", SHARED, "MarineSeagrass"), List.of(MARINE, "MB252", SHARED, "SeagrassHabitat"),
        List.of(SHARED, "MarineSeagrass", SHARED, "Seagrass"), List.of(INLAND, "C1.5", SHARED, "SalineStillWater"));
    for (var probe : probes) {
      for (var i : List.of(0, 2)) {
        var a = probe.get(i);
        var code = probe.get(i + 1);
        var b = probe.get(2 - i);
        var request = probe.get(3 - i);
        examples.addObject().put("sourceCatalog", a).put("sourceCode", code)
            .put("targetCatalog", b).put("targetCode", request).set("response", detail(a, code, b, request));
      }
    }
    write("details", examples);
  }

  private static void write(String name, Object data) throws Exception {
    JSON.writeValue(OUTPUT.resolve(name + ".json").toFile(), data);
  }
}
