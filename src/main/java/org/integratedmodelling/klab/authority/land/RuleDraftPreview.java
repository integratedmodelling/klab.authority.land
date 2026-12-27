package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.AuditPreview.*;

import java.util.*;
import org.integratedmodelling.klab.authority.land.CrosswalkPreview.Evidence;
import org.integratedmodelling.klab.authority.land.LandAuthority.CrosswalkPair;

/**
 * One draft over the selected audit revision. All cells outside its row and column stay
 * unchanged. Only affected coverage rows and requests may need extra comparisons.
 */
final class RuleDraftPreview {
  private record Ref(String catalog, String code) {}
  private record Match(String before, String after) {}
  private record Decision(String sourceCatalog, String sourceCode, String targetCatalog, String targetCode,
      String before, String after, String beforeEvidence, String afterEvidence) {}
  private record Issue(String sourceCatalog, String sourceCode, String targetCatalog, String targetCode,
      String issue, String before, String after) {}

  private final CrosswalkPreview preview;
  private final PatternCatalog catalog;
  private final PatternCatalog.Entry selected;
  private final Map<String, Object> response = new LinkedHashMap<>();
  private final List<String> errors = new ArrayList<>(), warnings = new ArrayList<>();
  private final List<Decision> changes = new ArrayList<>();
  private final Set<Issue> issues = new LinkedHashSet<>();
  private final Set<Ref> lostCoverage = new LinkedHashSet<>(), lostWitnesses = new LinkedHashSet<>();
  private final Map<Ref, Map<String, Match>> coverage = new LinkedHashMap<>();
  private final List<PatternCatalog> catalogs;
  private final boolean hierarchy;
  private int checked;

  RuleDraftPreview(CrosswalkPreview preview, PatternCatalog catalog, PatternCatalog.Entry selected,
      String repositoryRevision, boolean bundled) {
    this.preview = preview;
    this.catalog = catalog;
    this.selected = selected;
    this.catalogs = preview.local().catalogs();
    this.hierarchy = catalog.entries().stream().anyMatch(e -> !e.classParents().isEmpty());
    response.put("revision", preview.revision);
    response.put("policyFingerprint", preview.local().comparisonFingerprint());
    response.put("published", repositoryRevision != null);
    if (repositoryRevision != null) response.put("repositoryRevision", repositoryRevision);
    response.put("bundled", bundled);
    response.put("sourceCatalog", catalog.id());
    response.put("sourceCode", selected.sourceCode());
    response.put("entryId", catalog.identityCode(selected));
    response.put("alias", selected.alias());
  }

  Map<String, Object> edit() {
    var definition = preview.definition(catalog, selected);
    response.put("label", selected.label());
    response.put("source", Objects.requireNonNullElse(selected.source(), catalog.source()));
    response.put("notes", definition.notes());
    response.put("rule", definition.rule());
    var vocabulary = new RuleVocabulary(preview.local().semantics());
    vocabulary.add(definition.rule());
    for (var c : catalogs) {
      for (var entry : c.entries()) {
        try {
          var candidate = preview.definition(c, entry);
          if (candidate == entry || preview.evidence(c, entry).issue() == null) vocabulary.add(candidate.rule());
        } catch (IllegalArgumentException ex) {
          // A malformed published sibling cannot supply a template. Testing still reports it.
        }
      }
    }
    response.put("vocabulary", vocabulary.choices());
    return response;
  }

  Map<String, Object> test(String draft) {
    try {
      var proposed = preview.draft(catalog, selected, draft);
      try {
        preview.validateEdit(catalog, selected, proposed);
      } catch (IllegalArgumentException ex) {
        // Keep the impact report available even if a lineage assertion is broken.
        errors.add(ex.getMessage());
      }
      var original = preview.evidence(catalog, selected);
      for (var peerCatalog : catalogs) {
        for (var peer : peerCatalog.entries()) {
          boolean self = catalog == peerCatalog && selected == peer;
          var other = preview.evidence(peerCatalog, peer);
          if (other.issue() != null)
            errors.add(peerCatalog.id() + "/" + peer.sourceCode() + ": " + other.issue());
          var before = preview.pair(original, other);
          var after = preview.pair(proposed, self ? proposed : other);
          check(catalog, selected, peerCatalog, peer, before, after, true);
          if (!self) check(peerCatalog, peer, catalog, selected, before, after, false);
        }
      }
      catalogs.stream().filter(RuleDraftPreview::shared).forEach(this::checkCoverage);
      if (!issues.isEmpty()) warnings.add(issues.size() == 1
          ? "Review one new classification issue." : "Review " + issues.size() + " new classification issues.");
      if (!lostCoverage.isEmpty()) warnings.add(lostCoverage.size() == 1
          ? "One source class loses all shared matches." : lostCoverage.size() + " source classes lose all shared matches.");
      if (!lostWitnesses.isEmpty()) warnings.add(lostWitnesses.size() == 1
          ? "One shared request loses its last source class." : lostWitnesses.size() + " shared requests lose their last source class.");
    } catch (IllegalArgumentException ex) {
      errors.add(ex.getMessage());
    }
    response.put("valid", errors.isEmpty());
    response.put("checked", checked);
    response.put("errors", errors);
    response.put("warnings", warnings);
    response.put("changes", changes);
    response.put("issues", issues);
    response.put("lostCoverage", lostCoverage);
    response.put("lostWitnesses", lostWitnesses);
    return response;
  }

  private static String verdict(CrosswalkPair pair, boolean forward) {
    var exact = pair.exact();
    return forward ? token(pair.forward(), exact, exact.leftForRight())
        : token(pair.reverse(), exact, exact.rightForLeft());
  }

  private static boolean match(String token) {
    return token != null && Character.isDigit(token.charAt(0));
  }

  private void check(PatternCatalog a, PatternCatalog.Entry source, PatternCatalog b, PatternCatalog.Entry target,
      CrosswalkPair oldPair, CrosswalkPair newPair, boolean forward) {
    checked++;
    var before = verdict(oldPair, forward);
    var after = verdict(newPair, forward);
    var oldEvidence = projections(a, b) ? evidence(oldPair.exact(), forward) : null;
    var newEvidence = projections(a, b) ? evidence(newPair.exact(), forward) : null;
    var from = source.sourceCode();
    var to = target.sourceCode();
    if (!shared(a) && shared(b))
      coverage.computeIfAbsent(new Ref(a.id(), from), key -> new LinkedHashMap<>()).put(to, new Match(before, after));
    if (before.equals(after) && Objects.equals(oldEvidence, newEvidence)) return;
    changes.add(new Decision(a.id(), from, b.id(), to, before, after, oldEvidence, newEvidence));
    if (a == b) {
      boolean ancestor = catalog.strictlyIncludes(target, source);
      var issue = peerIssue(source == target, ancestor, after);
      if (issue != null && !issue.equals(peerIssue(source == target, ancestor, before)))
        issues.add(new Issue(a.id(), from, b.id(), to, issue, before, after));
      if (source != target && !ancestor && !match(oldEvidence) && match(newEvidence))
        issues.add(new Issue(a.id(), from, b.id(), to, "Evidence containment", oldEvidence, newEvidence));
      else if ("D".equals(oldEvidence) && !before.equals(after) && "?".equals(after))
        issues.add(new Issue(a.id(), from, b.id(), to, "Lost explicit exclusion", before, after));
    }
  }

  private String peerIssue(boolean self, boolean ancestor, String token) {
    if (self) return "0".equals(token) ? null : "Self-distance must be zero";
    if (!hierarchy && !EcosystemCatalogs.projection(catalog))
      return match(token) ? "Admitted peer" : "?".equals(token) ? "Unresolved peer" : null;
    if (ancestor) return !match(token) || "0".equals(token) ? "Missing strict inclusion" : null;
    return match(token) ? "Undeclared inclusion" : null;
  }

  private static boolean shared(PatternCatalog c) {
    return "shared".equals(kind(c));
  }

  /** One shared catalog per authority. Search for prior and new matches only on affected rows. */
  private void checkCoverage(PatternCatalog shared) {
    var requests = new LinkedHashMap<String, PatternCatalog.Entry>();
    shared.entries().forEach(e -> requests.put(e.sourceCode(), e));
    var lost = new LinkedHashSet<String>();
    for (var c : catalogs) {
      if (shared(c)) continue;
      for (var source : c.entries()) {
        var key = new Ref(c.id(), source.sourceCode());
        var row = coverage.get(key);
        if (row == null || row.values().stream().noneMatch(m -> match(m.before) != match(m.after))) continue;
        var before = new LinkedHashSet<String>();
        var after = new LinkedHashSet<String>();
        for (var request : shared.entries()) {
          var code = request.sourceCode();
          var decision = row.computeIfAbsent(code, ignored -> {
            // Only the edited row or column can differ. The other cells are unchanged.
            var token = verdict(preview.pair(preview.evidence(c, source), preview.evidence(shared, request)), true);
            return new Match(token, token);
          });
          if (match(decision.before)) before.add(code);
          if (match(decision.after)) after.add(code);
        }
        if (!before.isEmpty() && after.isEmpty()) lostCoverage.add(key);
        var missing = missingAncestors(requests, after);
        missing.removeAll(missingAncestors(requests, before));
        for (var code : missing) {
          var decision = row.get(code);
          issues.add(new Issue(key.catalog(), key.code(), shared.id(), code,
              "Missing ancestor", decision.before, decision.after));
        }
        before.removeAll(after);
        lost.addAll(before);
      }
    }
    for (var code : lost) {
      if (!stillServed(shared, requests.get(code))) lostWitnesses.add(new Ref(shared.id(), code));
    }
  }

  private static Set<String> missingAncestors(Map<String, PatternCatalog.Entry> requests, Set<String> matches) {
    var ancestors = new LinkedHashSet<String>();
    var queue = new ArrayDeque<>(matches);
    while (!queue.isEmpty()) {
      for (var parent : requests.get(queue.removeFirst()).classParents())
        if (ancestors.add(parent)) queue.addLast(parent);
    }
    ancestors.removeAll(matches);
    return ancestors;
  }

  private boolean stillServed(PatternCatalog shared, PatternCatalog.Entry request) {
    for (var c : catalogs) {
      if (shared(c)) continue;
      for (var source : c.entries()) {
        var row = coverage.get(new Ref(c.id(), source.sourceCode()));
        var cell = row == null ? null : row.get(request.sourceCode());
        if (cell != null ? match(cell.after)
            : match(verdict(preview.pair(preview.evidence(c, source), preview.evidence(shared, request)), true))) return true;
      }
    }
    return false;
  }
}
