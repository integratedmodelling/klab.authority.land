package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.PatternRule.*;
import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.Test;

/**
 * Opt-in published audit and shared flat-classification checks. See docs/landcover/MEDIATION_PLAN.md.
 * Uses LAND's comparison code and the prototype's declaration reader, not an OWL Reasoner.
 */
class LandMediationAudit {
  static final List<String> CATALOGS = List.of(
      "corine_2018_rules_v1", "igbp_modis61_rules_v1", "worldcover_2021_rules_v1");
  private static final List<String> LABELS = List.of("CLC", "IGBP", "WC");
  private record Row(String legend, String code, String entryId, String identity, PatternRule rule) {
    String key() { return legend + "-" + code; }
  }

  // These are migration groups for replay, never consulted by the matcher.
  private static final List<Set<String>> BATCHES = List.of(
      Set.of("CLC-123", "CLC-141", "CLC-311", "CLC-312", "CLC-511"),
      Set.of("IGBP-1", "IGBP-2", "IGBP-3", "IGBP-4", "IGBP-9", "IGBP-11", "IGBP-14"),
      Set.of("WC-30"));

  private record Revision(String published, String candidate) {}

  private static Map<String, Revision> revisions() throws Exception {
    var revisions = new LinkedHashMap<String, Revision>();
    try (var in = LandMediationAudit.class.getResourceAsStream("/catalogs/land-rule-rationales.json")) {
      var editions = new ObjectMapper().readTree(in);
      for (var id : CATALOGS) {
        var label = LABELS.get(CATALOGS.indexOf(id));
        editions.required(id).required("entries").fields().forEachRemaining(entry -> {
          var record = entry.getValue();
          if (record.has("previousRuleSha256"))
            revisions.put(label + "-" + entry.getKey(), new Revision(record.required("previousRuleSha256").asText(),
                record.required("ruleSha256").asText()));
        });
      }
    }
    assertEquals(33, revisions.size());
    return revisions;
  }

  // Read only the three selected RULES namespaces. Keep the provider's pinned entry IDs.
  private static Map<String, Map<String, String>> overrides(LandAuthority authority, int batch) throws Exception {
    var json = new ObjectMapper().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
    var root = json.readTree(Path.of(System.getProperty("land.codelists")).toFile());
    assertEquals(1, root.path("format").asInt());
    var result = new LinkedHashMap<String, Map<String, String>>();
    var changes = revisions();
    var deferred = deferredRevisions(batch);
    assertTrue(changes.keySet().containsAll(deferred));
    for (var list : root.required("codelists")) {
      String id = list.required("listId").asText();
      if (!CATALOGS.contains(id)) continue;
      var catalog = authority.getCatalogs().get(id);
      var entries = list.required("entries");
      var definitions = list.required("definitions");
      var values = new TreeMap<String, String>();
      for (var entry : catalog.entries()) {
        String key = catalog.identityCode(entry);
        assertEquals(key, entries.required(entry.alias()).asText(), entry.alias());
        var source = LABELS.get(CATALOGS.indexOf(id)) + "-" + entry.sourceCode();
        var definition = definitions.required(key);
        var effective = CatalogRuleEditor.withRule(entry, CatalogRuleEditor.parse(definition.toString()));
        assertNotNull(authority.ruleRationale(catalog, effective), source);
        var revision = changes.remove(source);
        if (revision != null) {
          assertEquals(revision.candidate(), HarmonizedComparison.ruleDigest(entry.rule()), source);
          var digest = HarmonizedComparison.ruleDigest(effective.rule());
          if (digest.equals(revision.published()))
            assertFalse(effective.notes().contains(entry.rule().provenance().note()), source);
          if (!deferred.contains(source)) {
            assertEquals(revision.published(), digest, "Refusing to overwrite an unreviewed rule for " + source);
            definition = json.readTree(CatalogRuleEditor.json(entry.rule()));
            ((com.fasterxml.jackson.databind.node.ObjectNode) definitions).set(key, definition);
          } else {
            assertTrue(digest.equals(revision.published()) || digest.equals(revision.candidate()), source);
          }
        }
        values.put(key, definition.toString());
      }
      assertEquals(definitions.size(), values.size(), id);
      assertNull(result.put(id, values), id);
    }
    assertEquals(Set.copyOf(CATALOGS), result.keySet());
    assertTrue(changes.isEmpty());
    if (batch == BATCHES.size()) {
      var writer = json.writerWithDefaultPrettyPrinter();
      writer.writeValue(Path.of("target", "land-stage5-codelists.json").toFile(), root);
      if (Boolean.getBoolean("land.stage3"))
        writer.writeValue(Path.of("target", "land-stage3-codelists.json").toFile(), root);
    }
    return result;
  }

  static Map<String, Map<String, String>> candidateDefinitions(LandAuthority authority) throws Exception {
    return overrides(authority, BATCHES.size());
  }

  private static Set<String> deferredRevisions(int batch) throws Exception {
    if (batch < 0) return revisions().keySet();
    var deferred = new TreeSet<String>();
    BATCHES.subList(batch, BATCHES.size()).forEach(deferred::addAll);
    return deferred;
  }

  @Test void audit() throws Exception {
    if (Boolean.getBoolean("land.steps"))
      for (int batch = 0; batch < BATCHES.size(); batch++) audit(batch);
    audit(Boolean.getBoolean("land.stage5") || Boolean.getBoolean("land.stage3") || Boolean.getBoolean("land.steps")
        ? BATCHES.size() : -1);
  }

  private static void audit(int batch) throws Exception {
    var semantics = LandCoverPrototypeTest.parseVocabulary(
        Files.readString(Path.of(System.getProperty("land.ontology"))));
    // Both denials must coexist with other findings from the same taxonomy.
    Map.of("land:RegularIrrigation", "land:CultivationWaterRegime",
        "land:WasteDisposal", "land:FacilityOrWorkingCharacter").forEach((term, parent) -> {
          assertTrue(semantics.standaloneAttribute(term), term);
          assertNotNull(semantics.negatedAttribute(term), term);
          assertEquals(PatternSemantics.Relation.NARROWER, semantics.relate(term, parent), term);
        });
    ImpliedCoverageTest.checkLinks(semantics);
    var authority = new LandAuthority();
    try {
      authority.bindWorldview(semantics);
      var request = new Authority.ConfigurationRequest(semantics.worldview(), "LAND", "land:LandCover",
          Map.of("urn", LandAuthority.URN, "domain", "LULC", "mode", "RULES", "catalogs", CATALOGS,
              "coverageComparison", "COMPLETE", "repositoryEntryDefinitions", overrides(authority, batch)));
      var binding = authority.configure(request);
      boolean intermediate = batch >= 0 && batch < BATCHES.size();
      var output = Files.createDirectories(Path.of("target", intermediate ? "land-step-" + batch : "land-audit"));
      var snapshot = snapshot(authority, binding, batch);
      if (batch < 0 && !snapshot.published()) batch = BATCHES.size();
      var rows = snapshot.rows();
      Files.write(output.resolve("rules.tsv"), rows.stream()
          .map(row -> row.key() + "\t" + row.identity).toList());
      writeUses(rows, output);
      var byCode = new TreeMap<String, Row>();
      rows.forEach(row -> byCode.put(row.key(), row));
      assertEquals(2, checkRoutes(authority, binding, byCode.get("CLC-332"), byCode.get("IGBP-16")).rule.distance());
      for (var check : List.of(List.of("CLC-213", "IGBP-12", "CroplandFraction"),
          List.of("WC-95", "CLC-421", "SeaFloodProne"), List.of("IGBP-11", "IGBP-17", "PermanentWaterFraction"))) {
        var source = byCode.get(check.getFirst());
        var target = byCode.get(check.get(1));
        var expectedStatus = batch >= 2 && source.key().equals("IGBP-11")
            ? Authority.DistanceStatus.INCOMPATIBLE : Authority.DistanceStatus.UNKNOWN;
        assertEquals(expectedStatus, checkRoutes(authority, binding, source, target).rule.status(), check.toString());
        var missing = RuleComparison.unprovenRequirements(source.rule, target.rule, semantics, true);
        assertEquals(1, missing.size(), missing.toString());
        assertTrue(missing.getFirst().contains(check.getLast()), missing.toString());
      }
      if (!snapshot.published()) {
        for (var pair : List.of(List.of("CLC-213", "CLC-423"), List.of("CLC-423", "WC-95"), List.of("CLC-324", "CLC-334"))) {
          var left = byCode.get(pair.getFirst()).identity;
          var right = byCode.get(pair.getLast()).identity;
          assertEquals(PatternComparison.Status.DISJOINT, authority.compareIdentities(binding, left, right).status(), pair.toString());
          assertEquals(PatternComparison.Status.DISJOINT, authority.compareIdentities(binding, right, left).status(), pair.toString());
        }
      }
      var pairs = new ArrayList<String>();
      var admitted = new TreeSet<String>();
      pairs.add("candidate\ttarget\tentryDecision\truleDecision\texact\tmissingCoverage\tunproven\tdistance");
      for (var source : rows) {
        for (var target : rows) {
          if (source.legend.equals(target.legend)) continue;
          var scores = checkRoutes(authority, binding, source, target);
          if (scores.rule.status() == Authority.DistanceStatus.COMPATIBLE)
            admitted.add(source.key() + " -> " + target.key());
          var proof = authority.compareIdentities(binding, source.identity, target.identity);
          var unmet = RuleComparison.unprovenRequirements(source.rule, target.rule, semantics, true);
          pairs.add(String.join("\t", source.key(), target.key(), scores.entry.status().name(), scores.rule.status().name(),
              proof.status().name(), Boolean.toString(proof.leftForRight().missingCoverage()),
              String.join(" | ", unmet).replaceAll("\\s+", " "), Integer.toString(scores.rule.distance())));
        }
      }
      assertEquals(2838, pairs.size() - 1);
      Files.write(output.resolve("directions.tsv"), pairs);
      probeTreeDependencies(authority, binding, rows, output);
      probeCoverDependencies(authority, binding, byCode, snapshot.published(), output);
      checkClassifications(authority, binding, rows, output.resolve("within-catalog.tsv"), batch);
      var expected = new TreeSet<>(Set.of("CLC-111 -> IGBP-13", "CLC-112 -> IGBP-13", "CLC-332 -> IGBP-16", "CLC-335 -> WC-70",
          "IGBP-1 -> WC-10", "IGBP-2 -> WC-10", "IGBP-3 -> WC-10", "IGBP-4 -> WC-10"));
      if (!snapshot.published()) expected.add("IGBP-5 -> WC-10");
      assertEquals(expected, admitted,
          "Review every changed admission against the pinned classifications");
    } finally {
      authority.close();
    }
  }

  private record Snapshot(List<Row> rows, boolean published) {}

  private static Snapshot snapshot(LandAuthority authority, String binding, int batch) throws Exception {
    var lists = authority.getCodelists(binding);
    var rows = new ArrayList<Row>();
    var changes = new ArrayList<String>();
    for (var id : CATALOGS) {
      var catalog = authority.getCatalogs().get(id);
      for (var entry : catalog.entries()) {
        var identity = (String) lists.get(id).value(entry.alias());
        var row = new Row(LABELS.get(CATALOGS.indexOf(id)), entry.sourceCode(),
            catalog.identityCode(entry), identity, PatternRuleYaml.decode(identity));
        if (!identity.equals(PatternRuleYaml.canonical(entry.rule()))) changes.add(row.key());
        rows.add(row);
      }
    }
    assertEquals(72, rows.size());
    System.out.println("Different from bundled canonical rules: " + changes);
    if (batch >= 0 || !changes.isEmpty())
      assertEquals(deferredRevisions(batch), Set.copyOf(changes), "Unexpected or partial catalog revision");
    return new Snapshot(rows, batch < 0 && !changes.isEmpty());
  }

  private record Routes(Authority.SemanticDistance entry, Authority.SemanticDistance rule) {}

  private static Routes checkRoutes(LandAuthority authority, String binding, Row source, Row target) {
    var entry = authority.semanticDistance(binding, target.entryId, source.entryId);
    var distance = authority.semanticDistance(binding, target.identity, source.identity);
    assertEquals(distance.status(), entry.status(), source.key() + " -> " + target.key());
    assertEquals(distance.distance(), entry.distance(), source.key() + " -> " + target.key());
    return new Routes(entry, distance);
  }

  static void checkBundledClassifications(LandAuthority authority, String binding) throws Exception {
    checkCandidateClassifications(authority, binding, Path.of("target", "bundled-within-catalog.tsv"));
  }

  static void checkCandidateClassifications(LandAuthority authority, String binding, Path report) throws Exception {
    var snapshot = snapshot(authority, binding, BATCHES.size());
    assertFalse(snapshot.published());
    checkClassifications(authority, binding, snapshot.rows(), report, BATCHES.size());
  }

  // Only for the three flat, mutually exclusive legends. A hierarchical catalog needs child-to-parent matches.
  private static void checkClassifications(LandAuthority authority, String binding, List<Row> rows,
      Path report, int batch) throws Exception {
    checkDominantCoverage(authority, binding, rows, batch < 0 ? 23 : 26);
    var within = new ArrayList<String>();
    within.add("candidate\ttarget\tstatus\tdistance\texact\tmissingCoverage");
    var unresolved = new TreeSet<String>();
    var exact = new HashSet<String>();
    for (var source : rows) {
      for (var target : rows) {
        if (!source.legend.equals(target.legend)) continue;
        var distance = checkRoutes(authority, binding, source, target).rule;
        var proof = authority.compareIdentities(binding, source.identity, target.identity);
        if (source == target) {
          assertEquals(PatternComparison.Status.EQUIVALENT, proof.status(), source.key());
          assertEquals(Authority.DistanceStatus.COMPATIBLE, distance.status(), source.key());
          assertEquals(0, distance.distance(), source.key());
          continue;
        }
        if (proof.status() == PatternComparison.Status.DISJOINT) exact.add(source.key() + "->" + target.key());
        within.add(String.join("\t", source.key(), target.key(), distance.status().name(),
            Integer.toString(distance.distance()), proof.status().name(),
            Boolean.toString(proof.leftForRight().missingCoverage())));
        if (distance.status() != Authority.DistanceStatus.INCOMPATIBLE || distance.distance() != -1)
          unresolved.add(source.key() + "\t" + target.key() + "\t" + distance.status() + "\t" + distance.distance());
      }
    }
    assertEquals(2274, within.size() - 1);
    Files.write(report, within);
    var regressions = new TreeSet<>(unresolved);
    boolean intermediate = batch >= 0 && batch < BATCHES.size();
    if (intermediate || (batch < 0 && !Boolean.getBoolean("land.requireDisjoint"))) {
      // Only historical inputs have unresolved pairs. No exceptions for current seeds.
      var known = new HashSet<String>();
      var resource = batch < 0 ? "/land-published-peer-unknown.tsv" : "/land-peer-unknown.tsv";
      try (var in = LandMediationAudit.class.getResourceAsStream(resource)) {
        new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).lines().skip(1).forEach(known::add);
      }
      known.forEach(pair -> regressions.remove(pair + "\tUNKNOWN\t-1"));
    }
    if (batch == BATCHES.size()) {
      for (var pair : List.of("CLC-123 CLC-124", "CLC-141 CLC-142", "CLC-511 CLC-522",
          "IGBP-1 IGBP-5", "IGBP-2 IGBP-5", "IGBP-3 IGBP-5", "IGBP-4 IGBP-5",
          "IGBP-8 IGBP-9", "IGBP-11 IGBP-17", "IGBP-12 IGBP-14", "WC-30 WC-90", "WC-30 WC-95")) {
        var sides = pair.split(" ");
        for (int i = 0; i < 2; i++)
          assertTrue(exact.contains(sides[i] + "->" + sides[1-i]), "Expected a contradiction for " + pair);
      }
    }
    System.out.println("Within-catalog directions without explicit incompatibility: " + unresolved.size());
    assertTrue(regressions.isEmpty(), () -> regressions.size() + " directions need review in "
        + report + ". First examples: " + regressions.stream().limit(5).toList());
  }

  // Change only the configuration. Preserve every measurement, exclusion, slot and support.
  private static void checkDominantCoverage(LandAuthority authority, String binding, List<Row> rows, int expected) {
    int count = 0;
    for (var row : rows) {
      var r = row.rule;
      if (!r.composition().startsWith("land:DominantCover(")) continue;
      count++;
      var parent = new PatternRule(2, r.composition().replace("land:DominantCover(", "land:ArealCoverage("),
          r.participants(), r.profiles(), r.criteria(), r.provenance());
      assertTrue(authority.validateRule(binding, parent).ready(), row.key());
      var area = PatternRuleYaml.canonical(parent);
      assertEquals(PatternComparison.Status.LEFT_REFINES_RIGHT,
          authority.compareIdentities(binding, row.identity, area).status(), row.key());
      for (var id : List.of(row.entryId, row.identity)) {
        assertEquals(1, authority.semanticDistance(binding, area, id).distance(), row.key());
        assertEquals(Authority.DistanceStatus.INCOMPATIBLE,
            authority.semanticDistance(binding, id, area).status(), row.key());
      }
    }
    assertEquals(expected, count);
  }

  // Keep the experiment in memory. None of these target identities is published or registered.
  private static void probeTreeDependencies(LandAuthority authority, String binding, List<Row> rows,
      Path output) throws Exception {
    var wc = rows.stream().filter(r -> r.key().equals("WC-10")).findFirst().orElseThrow().rule;
    var forest = rows.stream().filter(r -> r.key().equals("IGBP-1")).findFirst().orElseThrow().rule;
    var fraction = ((Group) wc.criteria()).children().stream()
        .filter(c -> c instanceof Constraint x && x.observable().equals("land:TreeFraction"))
        .findFirst().orElseThrow();
    var levels = new LinkedHashMap<String, Clause>();
    levels.put("DominantTrees", new Typical(fraction, "WorldCover 10 cover threshold, advisory here"));
    levels.put("DominantTreesAtLeast10", fraction);
    // Leaf habit is independent of the height and area tests.
    var structure = ((Group) forest.criteria()).children().stream()
        .filter(c -> c instanceof Constraint x && Set.of("land:TreeFraction", "land:CanopyHeight").contains(x.observable()))
        .toList();
    assertEquals(2, structure.size());
    levels.put("DenseTallTrees", new Group(Logic.ALL, 0, structure));
    var table = new ArrayList<String>();
    table.add("target\tcompatibleCandidates");
    String parent = null;
    for (var level : levels.entrySet()) {
      var rule = new PatternRule(2, wc.composition(), wc.participants(), wc.profiles(), level.getValue(),
          new Provenance("urn:land:experiment", level.getKey(), "Offline tree hierarchy probe"));
      assertTrue(authority.validateRule(binding, rule).ready(), level.getKey());
      var target = PatternRuleYaml.canonical(rule);
      if (parent != null) {
        assertEquals(Authority.DistanceStatus.COMPATIBLE,
            authority.semanticDistance(binding, parent, target).status());
        assertNotEquals(Authority.DistanceStatus.COMPATIBLE,
            authority.semanticDistance(binding, target, parent).status());
      }
      var admitted = new ArrayList<String>();
      for (var row : rows) {
        var direct = authority.semanticDistance(binding, target, row.identity);
        var alias = authority.semanticDistance(binding, target, row.entryId);
        assertEquals(direct.status(), alias.status(), row.key());
        assertEquals(direct.distance(), alias.distance(), row.key());
        if (alias.status() == Authority.DistanceStatus.COMPATIBLE) admitted.add(row.key());
      }
      table.add(level.getKey() + "\t" + String.join(" ", admitted));
      parent = target;
    }
    Files.write(output.resolve("trees.tsv"), table);
  }

  // A typical measurement carries no threshold requirement. Inspect all 72 candidates,
  // including negatives, so a change in slot alignment cannot silently expand a dependency.
  private static void probeCoverDependencies(LandAuthority authority, String binding,
      Map<String, Row> rows, boolean published, Path output) throws Exception {
    var parcels = "CLC-211 CLC-212 CLC-221 CLC-222 CLC-223";
    var herbs = "CLC-321 CLC-411 IGBP-10 WC-30 WC-90";
    record Probe(String composition, String typicalSource, String candidates) {}
    var probes = List.of(
        new Probe("land:ArealCoverage(land:ImperviousSurface)", "IGBP-13", "CLC-111 CLC-112 IGBP-13"),
        new Probe("land:ArealCoverage(land:SaltTolerantVegetation)", "IGBP-11", "CLC-421 WC-95"),
        new Probe("land:ArealCoverage(land:SurfaceWater)", "IGBP-17", "CLC-512 CLC-523 IGBP-11 IGBP-17 WC-80"),
        new Probe("land:ArealCoverage(land:Cropland)", "IGBP-12", parcels + " CLC-213 IGBP-12 WC-40"),
        new Probe("land:ParcelCoverage(land:Cropland)", "IGBP-12", parcels + (published ? " WC-40" : "")),
        new Probe("land:WithinParcelMixture(land:AnnualCrop,land:PerennialCrop)", "CLC-241", "CLC-241"),
        new Probe("land:ParcelMosaic(land:AgriculturalLand,land:NaturalCover)", "CLC-243", "CLC-243 IGBP-14"),
        new Probe("land:ArealCoverage(land:Herb)", "IGBP-10", published ? herbs : "CLC-231 " + herbs),
        new Probe("land:ArealCoverage(land:Shrub)", "IGBP-6", "CLC-322 CLC-323 IGBP-6 IGBP-7 WC-20"),
        new Probe("land:ArealCoverage(land:NaturalVegetation)", "WC-30", "CLC-321 WC-20 WC-30 WC-90"),
        new Probe("land:ArealCoverage(land:ExposedMineral)", "IGBP-16", "CLC-331 CLC-332 IGBP-16 WC-60"),
        new Probe("land:ArealCoverage(land:SnowOrIce)", "CLC-335", "CLC-335 IGBP-15 WC-70"),
        new Probe("land:ChangingCoverage(land:WoodyVegetation)", "CLC-334", "CLC-324 CLC-334"),
        new Probe("land:RecurringAlternation(land:InundatedGround,land:ExposedGround)", "IGBP-11",
            published ? "" : "CLC-213 CLC-423 WC-95"));
    var report = new ArrayList<String>();
    report.add("composition\tcompatibleCandidates");
    for (var probe : probes) {
      var template = rows.get(probe.typicalSource()).rule;
      var example = template.criteria() instanceof Group g ? g.children().getFirst() : template.criteria();
      var rule = new PatternRule(2, probe.composition(), template.participants(), template.profiles(),
          new Typical(example, "Advisory only for the common cover dependency"),
          new Provenance("urn:land:experiment", probe.typicalSource(), "Offline cover probe"));
      assertTrue(authority.validateRule(binding, rule).ready(), probe.composition());
      var target = PatternRuleYaml.canonical(rule);
      var matches = new TreeSet<String>();
      for (var row : rows.values()) {
        var direct = authority.semanticDistance(binding, target, row.identity);
        var alias = authority.semanticDistance(binding, target, row.entryId);
        assertEquals(direct.status(), alias.status(), row.key());
        assertEquals(direct.distance(), alias.distance(), row.key());
        if (alias.status() == Authority.DistanceStatus.COMPATIBLE) matches.add(row.key());
      }
      report.add(probe.composition() + "\t" + String.join(" ", matches));
      assertEquals(probe.candidates().isBlank() ? Set.of() : Set.of(probe.candidates().split(" ")),
          matches, probe.composition());
    }
    Files.write(output.resolve("cover-dependencies.tsv"), report);
  }

  private static void writeUses(List<Row> rows, Path output) throws Exception {
    var uses = new TreeMap<String, Map<String, Set<String>>>();
    for (var row : rows) {
      var refs = new TreeSet<String>();
      row.rule.participants().forEach(p -> refs.add("bearer\t" + p.bearer()));
      index(PatternParser.parse(row.rule.composition()), refs);
      index(row.rule.criteria(), refs);
      refs.forEach(key -> uses.computeIfAbsent(key, k -> new TreeMap<>())
          .computeIfAbsent(row.legend, k -> new LinkedHashSet<>()).add(row.code));
    }
    var table = new ArrayList<String>();
    table.add("role\tconcept\tcatalogs\tclasses\t" + String.join("\t", LABELS));
    uses.forEach((key, map) -> table.add(key + "\t" + map.size() + "\t"
        + map.values().stream().mapToInt(Set::size).sum() + "\t"
        + String.join("\t", LABELS.stream()
            .map(label -> String.join(" ", map.getOrDefault(label, Set.of("-")))).toList())));
    Files.writeString(output.resolve("concepts.tsv"), String.join("\n", table) + "\n");
  }

  private static void index(CoverPattern pattern, Set<String> refs) {
    refs.add((pattern.isConfiguration() ? "configuration" : "argument") + "\t" + pattern.concept());
    pattern.arguments().forEach(child -> index(child, refs));
  }

  private static void index(Clause clause, Set<String> refs) {
    switch (clause) {
      case Group g -> g.children().forEach(child -> index(child, refs));
      case Typical t -> index(t.criterion(), refs);
      case Qualification q -> refs.add("qualification\t" + q.predicate());
      case Constraint c -> refs.add("measurement\t" + c.observable());
      case DurationWhere d -> index(d.condition(), refs);
      case Occurrent o -> refs.add("occurrent\t" + o.concept());
      case Relationship r -> {
        if (r.type() == RelationType.SEMANTIC) refs.add("relationship\t" + r.relation());
      }
    }
  }
}
