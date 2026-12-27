package org.integratedmodelling.klab.authority.land;

import static org.integratedmodelling.klab.authority.land.CrosswalkPreview.invalid;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.integratedmodelling.klab.api.services.Authority;

/** Read-only catalog audit. Only the server's admitted comparison policies can be exercised here. */
final class AuditPreview {
  private static final int ROWS = 12, COLUMNS = 48;
  private static final ObjectReader READER = JsonMapper.builder()
      .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
      .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
      .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
      .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
      .build().readerFor(Request.class);

  private record Request(String operation, boolean published, boolean bundled, String revision,
      String sourceCatalog, String targetCatalog, Integer sourceOffset, Integer targetOffset,
      String sourceCode, String targetCode, String draft) {}

  private record StatusRequest(String revision) {}
  private static final ObjectReader STATUS = READER.forType(StatusRequest.class);
  private record PairId(String source, String target) {}
  private record PairPages(String sourceCatalog, String targetCatalog, int completed, int total) {}
  private record Cache(String state, int completed, int total, String sourceCatalog, String targetCatalog,
                       List<PairPages> pairs) {}

  // The explorer obtains the lower triangle from the reverse decisions in the upper one.
  private static int pageCount(int sources, int targets, boolean same) {
    int columns = Math.ceilDiv(targets, COLUMNS);
    if (!same) return Math.ceilDiv(sources, ROWS) * columns;
    int count = 0;
    for (int row = 0; row < sources; row += ROWS) count += columns - row / COLUMNS;
    return count;
  }
  private record Window(String revision, String policy, String source, String target, int row, int column) {}
  private record Page(String json, boolean reusable) {}

  /**
   * One cache per accepted worldview and rule selection. The complete current sweep fits
   * in 1024 aligned windows. Cache compact tokens only, never explanations or drafts.
   * Share a cold computation without holding a monitor while calling the Reasoner.
   */
  private static final class Pages {
    private final Map<Window, CompletableFuture<String>> entries =
        new LinkedHashMap<>(128, 0.75f, true);

    // A single snapshot of at most 1,024 resident pages. Keep the two layouts
    // separate: a partial matrix in each direction cannot serve a complete request.
    Map<PairId, Integer> completed() {
      var counts = new HashMap<PairId, Integer>();
      synchronized (entries) {
        for (var entry : entries.entrySet()) {
          if (entry.getValue().state() != java.util.concurrent.Future.State.SUCCESS) continue;
          var key = entry.getKey();
          if (key.source.equals(key.target) && key.row >= key.column + COLUMNS) continue;
          counts.merge(new PairId(key.source, key.target), 1, Integer::sum);
        }
      }
      return counts;
    }

    CompletableFuture<String> existing(Window key) {
      synchronized (entries) { return entries.get(key); }
    }

    // Background work must never reserve a future that a foreground request would join.
    // Always give a concurrent request its own result and preserve interactive pages.
    void publish(Window key, String json) {
      synchronized (entries) {
        if (entries.size() < 1024) entries.putIfAbsent(key, CompletableFuture.completedFuture(json));
      }
    }

    String load(Window key, Supplier<Page> compute) {
      CompletableFuture<String> result;
      boolean owner;
      synchronized (entries) {
        result = entries.get(key);
        owner = result == null;
        if (owner) {
          result = new CompletableFuture<>();
          if (entries.size() >= 1024) entries.remove(entries.keySet().iterator().next());
          entries.put(key, result);
        }
      }
      if (!owner) {
        try {
          return result.join();
        } catch (CompletionException failure) {
          if (failure.getCause() instanceof RuntimeException cause) throw cause;
          throw failure;
        }
      }
      try {
        var page = compute.get();
        if (!page.reusable()) synchronized (entries) { entries.remove(key, result); }
        result.complete(page.json());
        return page.json();
      } catch (RuntimeException | Error failure) {
        synchronized (entries) { entries.remove(key, result); }
        result.completeExceptionally(failure);
        throw failure;
      }
    }
  }

  /** One optional validated review per live bridge. Revalidation replaces the whole state. */
  static final class State {
    private final String revision = UUID.randomUUID().toString();
    private LandAuthority.Bridge review;
    private final Pages acceptedPages = new Pages();
    private volatile Plan plan = new Plan("on-demand", 0, Map.of(), null, null);

    void queued() {
      plan = new Plan("queued", 0, Map.of(), null, null);
    }

    Cache cache(List<PatternCatalog> catalogs) {
      var snapshot = plan;
      var sizes = new HashMap<String, Integer>();
      for (var catalog : catalogs) sizes.put(catalog.id(), catalog.entries().size());
      var pairs = new ArrayList<PairPages>();
      int done = 0;
      for (var entry : acceptedPages.completed().entrySet()) {
        var id = entry.getKey();
        int total = pageCount(sizes.get(id.source), sizes.get(id.target), id.source.equals(id.target));
        pairs.add(new PairPages(id.source, id.target, entry.getValue(), total));
        // Foreground requests may have filled the opposite orientation or preceded
        // scheduling altogether. Only scheduled pages contribute to global progress.
        if (snapshot.directions.getOrDefault(id.source, Set.of()).contains(id.target)) done += entry.getValue();
      }
      pairs.sort(Comparator.comparing(PairPages::sourceCatalog).thenComparing(PairPages::targetCatalog));
      String state = snapshot.state;
      if (snapshot.total > 0 && done == snapshot.total) state = "ready";
      else if ("finished".equals(state)) state = "partial";
      return new Cache(state, done, snapshot.total, snapshot.source, snapshot.target, pairs);
    }

    private AuditStore storage;
    private boolean checkedStorage;

    synchronized void attach(AuditStore store) {
      if (checkedStorage) throw new IllegalStateException("Audit store already selected");
      storage = store;
      checkedStorage = true;
    }

    synchronized AuditStore store() {
      if (!checkedStorage && comparisons != null) attach(comparisons.auditStore());
      return storage;
    }

    private Pages publishedPages;
    private Authority.PreviewData publication;

    synchronized Pages pages(Authority.PreviewData latest) {
      if (latest == null) return acceptedPages;
      // The host normally pins the repository revision. Also check the exact definitions
      // so previews with the same revision label cannot reuse a different rule.
      if (!latest.equals(publication)) {
        var snapshot = new HashMap<String, Map<String, String>>();
        latest.entryDefinitions().forEach((id, definitions) -> snapshot.put(id, Map.copyOf(definitions)));
        publication = new Authority.PreviewData(latest.revision(), Map.copyOf(snapshot), latest.catalogNames());
        publishedPages = new Pages();
      }
      return publishedPages;
    }
    private ReasonerPatternSemantics comparisons;
    private CrosswalkPreview.PublishedProofs publishedProofs;

    synchronized PatternSemantics comparisons(LandAuthority.Bridge binding) {
      if (!(binding.semantics() instanceof ReasonerPatternSemantics adapter)) return binding.semantics();
      if (comparisons == null) comparisons = adapter.comparisonView();
      return comparisons;
    }

    // At most the finite, immutable admitted dictionary. Drafts and published overrides
    // outside it are decoded in the request only, after their own proof has succeeded.
    private final Map<String, RuleComparison.Prepared> canonicalRules = new java.util.concurrent.ConcurrentHashMap<>();

    RuleComparison.Prepared canonicalRule(LandAuthority.Bridge binding, String id) {
      return binding.proofs().containsKey(id)
          ? canonicalRules.computeIfAbsent(id, RuleComparison.Prepared::decode)
          : RuleComparison.Prepared.decode(id);
    }

    synchronized CrosswalkPreview.PublishedProofs publishedProofs(String revision) {
      if (publishedProofs == null || !publishedProofs.revision.equals(revision))
        publishedProofs = new CrosswalkPreview.PublishedProofs(revision);
      return publishedProofs;
    }

    synchronized LandAuthority.Bridge review(LandAuthority authority, LandAuthority.Bridge binding) {
      if (review == null) {
        try {
          review = authority.bundledReview(binding);
        } catch (IllegalArgumentException | IllegalStateException e) {
          throw invalid("Bundled rules could not be validated against this worldview. " + e.getMessage());
        }
      }
      return review;
    }
  }

  /** Only accepted, compiled rules have a background sweep. Read only resident page metadata and catalog sizes. */
  static String status(LandAuthority.Bridge binding, String json) {
    if (!"RULES".equals(binding.request().parameters().get("mode")))
      throw invalid("Cache status requires a RULES binding.");
    StatusRequest request;
    try { request = STATUS.readValue(json); }
    catch (JsonProcessingException e) { throw invalid("Invalid audit status request."); }
    if (request == null || request.revision == null || request.revision.isBlank())
      throw invalid("An audit revision is required.");
    var state = binding.audit();
    if (!state.revision.equals(request.revision)) throw new ConcurrentModificationException("The audit revision changed");
    return CrosswalkPreview.render(Map.of("revision", state.revision, "cache", state.cache(binding.catalogs())));
  }

  static String execute(LandAuthority authority, LandAuthority.Bridge accepted, String json, Authority.PreviewData latest) {
    var parameters = accepted.request().parameters();
    if (!"RULES".equals(parameters.get("mode")))
      throw invalid("Catalog audit requires a LAND or ECOSYSTEM binding in RULES mode.");
    Request request;
    try { request = READER.readValue(json); }
    catch (JsonProcessingException e) { throw invalid("Invalid audit request. Check the JSON fields and numbers."); }
    if (request == null || request.operation == null ||
        !Set.of("describe", "audit", "detail", "edit", "test").contains(request.operation))
      throw invalid("Choose a catalog audit operation.");
    if ("test".equals(request.operation) != (request.draft != null))
      throw invalid("Only a draft test accepts and requires a rule definition.");
    if (request.published && request.bundled) throw invalid("Choose either published or bundled rules.");
    if (request.published && latest == null) throw invalid("No published definitions are available for this binding.");
    var binding = request.bundled ? accepted.audit().review(authority, accepted) : accepted;
    var preview = new CrosswalkPreview(authority, binding, binding.audit().revision, null, request.published ? latest : null);
    if ("describe".equals(request.operation))
      return CrosswalkPreview.render(describe(binding, preview, request, latest != null));
    if (!preview.revision.equals(request.revision)) throw new ConcurrentModificationException("The audit revision changed");
    var source = catalog(binding, request.sourceCatalog);
    var semantics = binding.audit().comparisons(binding);
    if ("audit".equals(request.operation)) {
      var target = catalog(binding, request.targetCatalog);
      var window = new Window(preview.revision, binding.comparisonFingerprint(), source.id(), target.id(),
          Objects.requireNonNullElse(request.sourceOffset, 0), Objects.requireNonNullElse(request.targetOffset, 0));
      Supplier<Page> calculate = () -> {
        preview.prepare(semantics, binding.mediation());
        return new PageWork(preview, window, source, target).advance(null);
      };
      // Revision-guarded external adapters must still perform their own live checks.
      if ((semantics instanceof FixedRuleSemantics
              || semantics instanceof ReasonerPatternSemantics adapter && adapter.isComparisonView())
          && window.row() % ROWS == 0 && window.column() % COLUMNS == 0)
        return binding.audit().pages(request.published ? latest : null).load(window, calculate);
      return calculate.get().json();
    }
    preview.prepare(semantics, binding.mediation());
    if ("edit".equals(request.operation) || "test".equals(request.operation)) {
      var selected = CrosswalkPreview.entry(source, request.sourceCode);
      var editor = new RuleDraftPreview(preview, source, selected,
          request.published ? latest.revision() : null, request.bundled);
      return CrosswalkPreview.render(request.draft == null ? editor.edit() : editor.test(request.draft));
    }
    var target = catalog(binding, request.targetCatalog);
    var first = CrosswalkPreview.entry(source, request.sourceCode);
    var second = CrosswalkPreview.entry(target, request.targetCode);
    var detail = preview.detail(source, first, target, second);
    if (projections(source, target)) {
      var exact = (PatternComparison) detail.get("exact");
      detail.put("evidenceForward", evidence(exact, true));
      detail.put("evidenceReverse", evidence(exact, false));
    }
    return CrosswalkPreview.render(detail);
  }

  static String kind(PatternCatalog catalog) {
    if (EcosystemCatalogs.projection(catalog)) return "native";
    return switch (catalog.id()) {
      case "land_dependencies_v1", EcosystemCatalogs.SHARED -> "shared";
      default -> "rules";
    };
  }

  private static Object describeEntry(CrosswalkPreview preview, PatternCatalog catalog, PatternCatalog.Entry entry) {
    var result = new LinkedHashMap<String,Object>();
    result.put("code", entry.sourceCode());
    result.put("label", entry.label());
    result.put("alias", entry.alias());
    result.put("parents", entry.classParents());
    if (catalog.domain() == PatternCatalog.Domain.ECOSYSTEM) {
      try {
        var meaning = preview.definition(catalog, entry).rule().provenance().note();
        if (meaning.length() <= 512) result.put("meaning", meaning);
      } catch (IllegalArgumentException | IllegalStateException ignored) {
        // A malformed edit is explained by detail. Never attribute the seed's note to it.
      }
    }
    return result;
  }

  private static Object describe(LandAuthority.Bridge binding, CrosswalkPreview preview, Request request, boolean publishedAvailable) {
    var catalogs = binding.catalogs().stream().map(c -> Map.of(
        "id", c.id(), "title", c.metadata().title(), "edition", c.metadata().sourceVersion(), "version", c.version(),
        "kind", kind(c), "entries", c.entries().stream().map(e -> describeEntry(preview, c, e)).toList())).toList();
    var result = new LinkedHashMap<String,Object>(Map.ofEntries(
        Map.entry("revision", preview.revision), Map.entry("policyFingerprint", binding.comparisonFingerprint()),
        Map.entry("mode", "RULES"), Map.entry("domain", binding.request().parameters().get("domain")),
        Map.entry("worldview", binding.request().worldview()),
        Map.entry("coverageComparison", LandAuthority.completeCoverage(binding.request()) ? "COMPLETE" : "OPEN"),
        Map.entry("published", request.published), Map.entry("publishedAvailable", publishedAvailable),
        Map.entry("bundled", request.bundled), Map.entry("catalogs", catalogs),
        Map.entry("pageRows", ROWS), Map.entry("pageColumns", COLUMNS)));
    if (!request.published && !request.bundled) result.put("cache", binding.audit().cache(binding.catalogs()));
    return result;
  }

  private static PatternCatalog catalog(LandAuthority.Bridge binding, String id) {
    // Provider IDs stay stable even when repository namespaces differ.
    return binding.catalogs().stream().filter(c -> c.id().equals(id)).findFirst()
        .orElseThrow(() -> invalid("Choose a catalog included in this audit."));
  }

  private static List<PatternCatalog.Entry> slice(PatternCatalog catalog, int offset, int limit) {
    var entries = catalog.entries();
    if (offset < 0 || offset >= Math.max(1, entries.size())) throw invalid("Invalid catalog audit offset.");
    return entries.subList(offset, offset + Math.min(limit, entries.size() - offset));
  }

  // Only immutable schedule metadata crosses from the worker to dashboard requests.
  private record Plan(String state, int total, Map<String, Set<String>> directions, String source, String target) {}

  /** One cursor per accepted binding. Only the host's single idle worker advances it. */
  static final class Warmup implements Predicate<BooleanSupplier> {
    private final LandAuthority authority;
    private final LandAuthority.Bridge binding;
    private record Pair(PatternCatalog source, PatternCatalog target) {}
    private final Deque<Pair> pending = new ArrayDeque<>();
    private PageWork work;
    private int row, column;
    private String policy;

    Warmup(LandAuthority authority, LandAuthority.Bridge binding) {
      this.authority = authority;
      this.binding = binding;
    }

    private void plan() {
      policy = binding.comparisonFingerprint();
      var catalogs = binding.catalogs().stream().filter(c -> !c.entries().isEmpty()).toList();
      if (catalogs.isEmpty()) { report("on-demand"); return; }
      var shared = catalogs.stream().filter(c -> kind(c).equals("shared")).findFirst().orElse(null);
      // Stable ordering leaves all other inventories in their configured order.
      var priority = List.of("worldcover_2021_rules_v1", "igbp_modis61_rules_v1", "get21_ecosystem_pilot");
      var inventories = catalogs.stream().filter(c -> c != shared).sorted(Comparator.comparingInt(c -> {
        int index = priority.indexOf(c.id());
        return index < 0 ? priority.size() : index;
      })).toList();
      var source = inventories.isEmpty() ? shared : inventories.getFirst();
      var target = shared != null ? shared : inventories.size() > 1 ? inventories.get(1) : source;
      // Match the browser's default, Dependencies, then All catalogs. Each tile contains
      // both directions, including the native evidence decisions.
      pending.add(new Pair(source, target));
      if (shared != null)
        for (var item : inventories)
          if (item != source) pending.add(new Pair(item, shared));
      for (int i = 0; i < catalogs.size(); i++) {
        for (int j = i; j < catalogs.size(); j++) {
          var a = catalogs.get(i);
          var b = catalogs.get(j);
          if (a == source && b == target || a == target && b == source) continue;
          if (a != b && (a == shared || b == shared)) continue;
          pending.add(new Pair(a, b));
        }
      }
      var directions = new HashMap<String, Set<String>>();
      int total = 0;
      for (var pair : pending) {
        directions.computeIfAbsent(pair.source.id(), unused -> new HashSet<>()).add(pair.target.id());
        total += pageCount(pair.source.entries().size(), pair.target.entries().size(), pair.source == pair.target);
      }
      directions.replaceAll((id, values) -> Set.copyOf(values));
      var first = pending.getFirst();
      binding.audit().plan = new Plan("warming", total, Map.copyOf(directions), first.source.id(), first.target.id());
    }

    private void report(String state) {
      var old = binding.audit().plan;
      var next = pending.peekFirst();
      binding.audit().plan = new Plan(state, old.total, old.directions,
          next == null ? null : next.source.id(), next == null ? null : next.target.id());
    }

    @Override public boolean test(BooleanSupplier stop) {
      try {
        return advance(stop);
      } catch (RuntimeException | LinkageError failure) {
        report("failed");
        throw failure;
      }
    }

    private boolean advance(BooleanSupplier stop) {
      if (policy == null) plan();
      if (pending.isEmpty()) return true;
      if (stop.getAsBoolean()) return false;
      var pair = pending.getFirst();
      var state = binding.audit();
      var key = new Window(state.revision, policy, pair.source.id(), pair.target.id(), row, column);
      var existing = state.acceptedPages.existing(key);
      if (existing != null && !existing.isDone()) return false;
      if (existing == null) {
        if (work == null) {
          var preview = new CrosswalkPreview(authority, binding, state.revision, null, null);
          var semantics = state.comparisons(binding);
          if (semantics instanceof ReasonerPatternSemantics adapter) semantics = adapter.warmupView();
          preview.prepare(semantics, binding.mediation());
          work = new PageWork(preview, key, pair.source, pair.target);
        }
        var result = work.advance(stop);
        if (result == null) return false;
        if (result.reusable()) state.acceptedPages.publish(key, result.json());
      }
      work = null;
      column += COLUMNS;
      if (column >= pair.target.entries().size()) {
        row += ROWS;
        // The dashboard transposes complete off-diagonal blocks on a self comparison.
        column = pair.source == pair.target ? row / COLUMNS * COLUMNS : 0;
        if (row >= pair.source.entries().size()) {
          pending.removeFirst();
          report(pending.isEmpty() ? "finished" : "warming");
          row = column = 0;
        }
      }
      return pending.isEmpty();
    }
  }

  /** A request runs through to completion. The idle worker can park between any two cells. */
  private static final class PageWork {
    private final CrosswalkPreview preview;
    private final Window key;
    private final List<CrosswalkPreview.Evidence> sources, targets;
    private final boolean reusable, compareEvidence;
    private final AuditStore.Window window;
    private final AuditStore.Decision[] decisions;
    private AuditStore.Row row;
    private int next;

    PageWork(CrosswalkPreview preview, Window key, PatternCatalog source, PatternCatalog target) {
      this.preview = preview;
      this.key = key;
      var rows = slice(source, key.row(), ROWS);
      var columns = slice(target, key.column(), COLUMNS);
      targets = columns.stream().map(e -> preview.evidence(target, e)).toList();
      sources = rows.stream().map(e -> preview.evidence(source, e)).toList();
      reusable = targets.stream().allMatch(e -> e.issue() == null)
          && sources.stream().allMatch(e -> e.issue() == null);
      compareEvidence = projections(source, target);
      decisions = new AuditStore.Decision[sources.size() * targets.size()];
      var binding = preview.local();
      var store = binding.audit().store();
      window = store == null ? null :
          store.new Window(binding, key.policy(), source, target, sources, targets, rows, columns);
    }

    Page advance(BooleanSupplier stop) {
      while (next < decisions.length) {
        if (stop != null && stop.getAsBoolean()) return null;
        int i = next / targets.size(), j = next % targets.size();
        if (window != null && j == 0) row = window.row(i);
        var decision = row == null ? null : row.get(j);
        if (decision == null) {
          var pair = preview.pair(sources.get(i), targets.get(j));
          decision = new AuditStore.Decision(
              token(pair.forward(), pair.exact(), pair.exact().leftForRight()),
              token(pair.reverse(), pair.exact(), pair.exact().rightForLeft()),
              compareEvidence ? evidence(pair.exact(), true) : null,
              compareEvidence ? evidence(pair.exact(), false) : null);
          if (row != null) row.put(j, decision);
        }
        decisions[next++] = decision;
      }
      if (stop != null && stop.getAsBoolean()) return null;
      if (window != null) window.save();
      var forward = new ArrayList<String>();
      var reverse = new ArrayList<String>();
      var evidenceForward = new ArrayList<String>();
      var evidenceReverse = new ArrayList<String>();
      int index = 0;
      for (int i = 0; i < sources.size(); i++) {
        var f = new StringJoiner(" ");
        var r = new StringJoiner(" ");
        var ef = new StringJoiner(" ");
        var er = new StringJoiner(" ");
        for (int j = 0; j < targets.size(); j++) {
          var decision = decisions[index++];
          f.add(decision.forward());
          r.add(decision.reverse());
          if (compareEvidence) {
            ef.add(decision.evidenceForward());
            er.add(decision.evidenceReverse());
          }
        }
        forward.add(f.toString());
        reverse.add(r.toString());
        if (compareEvidence) {
          evidenceForward.add(ef.toString());
          evidenceReverse.add(er.toString());
        }
      }
      var result = new LinkedHashMap<String,Object>(Map.of("revision", preview.revision,
          "policyFingerprint", key.policy(), "sourceOffset", key.row(), "targetOffset", key.column(),
          "forward", forward, "reverse", reverse));
      if (compareEvidence) {
        result.put("evidenceForward", evidenceForward);
        result.put("evidenceReverse", evidenceReverse);
      }
      return new Page(CrosswalkPreview.render(result), reusable);
    }
  }

  static boolean projections(PatternCatalog source, PatternCatalog target) {
    return EcosystemCatalogs.projection(source) && EcosystemCatalogs.projection(target);
  }

  /** Does the offered diagnosis supply the requested evidence? This never confers membership. */
  static String evidence(PatternComparison exact, boolean forward) {
    var direction = forward ? exact.leftForRight() : exact.rightForLeft();
    if (exact.status() == PatternComparison.Status.DISJOINT) return "D";
    if (direction.missingCoverage()) return "X";
    if (exact.status() == PatternComparison.Status.EQUIVALENT) return "0";
    if (exact.status() == (forward ? PatternComparison.Status.LEFT_REFINES_RIGHT : PatternComparison.Status.RIGHT_REFINES_LEFT))
      return Integer.toString(Math.max(1, direction.refinementDistance()));
    return "?";
  }

  /** Record the actual policy decision first. Only refusals are qualified by the exact evidence. */
  static String token(Authority.SemanticDistance verdict, PatternComparison exact, PatternComparison.Direction direction) {
    return switch (verdict.status()) {
      case COMPATIBLE -> Integer.toString(verdict.distance());
      case UNKNOWN, UNSUPPORTED -> "?";
      case INCOMPATIBLE -> exact.status() == PatternComparison.Status.DISJOINT ? "D" : direction.missingCoverage() ? "X" : "I";
    };
  }
}
