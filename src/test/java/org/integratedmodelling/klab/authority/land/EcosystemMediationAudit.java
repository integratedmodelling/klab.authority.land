package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;
import java.util.*;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.Test;

/** Full public-API sweep. Select explicitly with -Dtest=EcosystemMediationAudit. */
class EcosystemMediationAudit {
  private record Row(PatternCatalog catalog, PatternCatalog.Entry entry, String id, String definition, Set<String> mandatory) {
    Row(PatternCatalog catalog, PatternCatalog.Entry entry) {
      this(catalog, entry, catalog.identityCode(entry), entry.definitionCode(), findings(entry.rule().criteria()));
    }

    private static Set<String> findings(PatternRule.Clause clause) {
      if (clause instanceof PatternRule.Qualification q)
        return Set.of((q.present() ? "" : "!") + q.predicate());
      if (clause instanceof PatternRule.Group group) {
        // The shared vocabulary has no disjunctions. No particular alternative is
        // guaranteed by a union. Only unconditional facts may justify a dependency.
        if (group.operator() == PatternRule.Logic.ANY) return Set.of();
        if (group.operator() == PatternRule.Logic.ALL) {
          var result = new TreeSet<String>();
          group.children().forEach(child -> result.addAll(findings(child)));
          return result;
        }
      }
      throw new IllegalStateException("Extend the independent expectation for " + clause);
    }
  }

  @Test void checkAllNativeAndSharedCandidatesAgainstEveryDependency() throws Exception {
    var dir = Files.createDirectories(Path.of("target", "ecosystem-mediation"));
    try (var authority = new LandAuthority();
         var overlaps = Files.newBufferedWriter(dir.resolve("containments.tsv"));
         var output = Files.newBufferedWriter(dir.resolve("matches.tsv"))) {
      var catalogs = new TreeMap<>(authority.getEcosystemRuleCatalogs());
      var shared = catalogs.get(EcosystemCatalogs.SHARED);
      authority.bindWorldview(new EcosystemWorldview());
      var request = new Authority.ConfigurationRequest("imod", "ECOSYSTEM", "ecology:Ecosystem",
          Map.of("urn", LandAuthority.URN, "domain", "ECOSYSTEM", "mode", "RULES",
              "catalogs", List.copyOf(catalogs.keySet())));
      var id = authority.configure(request);
      var targets = shared.entries().stream().map(e -> new Row(shared, e)).toList();
      var support = new TreeMap<String, Set<String>>();
      overlaps.write("catalog\tbroaderEvidence\tnarrowerEvidence\n");
      output.write("catalog\tcode\talias\tdependency\tdistance\n");
      int failures = 0;
      var examples = new ArrayList<String>();
      for (var catalog : catalogs.values()) {
        int matches = 0;
        var signatures = new HashSet<String>();
        var rows = catalog.entries().stream().map(e -> new Row(catalog, e)).toList();
        int residual = 0;
        for (var source : rows) {
          var entry = source.entry;
          // Shared facts can also accidentally look sufficient to issue another native class.
          // Compare definitions, including unions, for every possible same-catalog containment.
          if (catalog != shared) {
            for (var peer : rows) {
              // A term can also be supplied by a subclass or every arm of a union.
              // Comparing raw sets here would hide precisely those containment failures.
              if (peer == source || catalog.strictlyIncludes(peer.entry, entry)) continue;
              var interpretation = authority.compareIdentities(id, peer.definition, source.definition);
              if (interpretation.status() != PatternComparison.Status.RIGHT_REFINES_LEFT
                  && interpretation.status() != PatternComparison.Status.EQUIVALENT) continue;
              assertNotEquals(Authority.DistanceStatus.COMPATIBLE,
                  authority.semanticDistance(id, peer.id, source.id).status());
              overlaps.write(catalog.id() + "\t" + peer.entry.sourceCode() + "\t" + entry.sourceCode() + "\n");
              residual++;
            }
          }
          assertTrue(signatures.add(source.definition), "Duplicate projection " + entry.sourceCode());
          int hits = 0;
          for (var target : targets) {
            var proof = authority.semanticDistance(id, target.id, source.id);
            boolean compatible = proof.status() == Authority.DistanceStatus.COMPATIBLE;
            boolean expected = source.mandatory.containsAll(target.mandatory);
            if (catalog == shared)
              assertEquals(expected, entry == target.entry || shared.strictlyIncludes(target.entry, entry),
                  () -> "Hierarchy drift " + entry.alias() + " -> " + target.entry.alias());
            if (compatible != expected) {
              failures++;
              if (examples.size() < 12)
                examples.add(entry.sourceCode() + " -> " + target.entry.alias() + " " + proof.status());
            }
            if (compatible) {
              if (catalog == shared && target.entry != entry) assertTrue(proof.distance() > 0);
              hits++;
              if (catalog != shared)
                support.computeIfAbsent(target.entry.alias(), key -> new TreeSet<>()).add(catalog.id());
              output.write(String.join("\t", catalog.id(), entry.sourceCode(), entry.alias(),
                  target.entry.alias(), Integer.toString(proof.distance())) + "\n");
            }
          }
          assertTrue(hits > 0, "No shared dependency for " + entry.sourceCode());
          matches += hits;
        }
        output.flush();
        overlaps.flush();
        failures += residual;
        if (residual != 0) examples.add(catalog.id() + " has " + residual
            + " peer projections. See " + dir.resolve("containments.tsv"));
        System.out.println(catalog.id() + " covered " + catalog.entries().size() + ", matches " + matches
            + ", unresolved evidence containments " + residual);
      }
      assertEquals(0, failures, examples.toString());
      assertEquals(targets.size(), support.size(), "Missing native witnesses");
      System.out.println("Shared dependencies supported by multiple source catalogs "
          + support.values().stream().filter(s -> s.size() > 1).count());
      authority.releaseConfiguration(id);
    }
  }
}
