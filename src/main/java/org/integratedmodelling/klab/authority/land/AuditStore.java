package org.integratedmodelling.klab.authority.land;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import org.integratedmodelling.klab.api.configuration.DataRootSelection;
import org.integratedmodelling.klab.api.knowledge.SemanticContentFingerprint;
import org.integratedmodelling.klab.api.services.Reasoner;

/**
 * Disposable, local Audit results, never a source of proofs for mediation or validation.
 * Each file groups up to 12 source rows against one target catalog. Rows are addressed by
 * stable names, cells by effective definitions, independent of display order or offsets.
 */
final class AuditStore {
  // Bump when the token contract or the comparison algorithm changes.
  private static final String VERSION = "land-audit-v1";
  private static final int GROUP = 12, LIMIT = 2048, MAX_BYTES = 3 * 1024 * 1024;
  private static final Pattern TOKENS = Pattern.compile("[DXI?]|0|[1-9][0-9]{0,9}");
  private final Path directory;
  private final String worldview;
  private final LongAdder hits = new LongAdder(), misses = new LongAdder();
  private final Map<String, Map<String, Integer>> layouts = new HashMap<>();
  private final Map<Path, Snapshot> recent = new LinkedHashMap<>(32, .75f, true);
  private boolean warned;

  AuditStore(Path directory, String fingerprint) {
    if (!valid(fingerprint)) throw new IllegalArgumentException("Expected a sealed worldview fingerprint");
    this.directory = directory;
    this.worldview = fingerprint;
  }

  private static boolean valid(String fingerprint) {
    return SemanticContentFingerprint.scoped(fingerprint)
        || fingerprint != null && fingerprint.matches("authority-preview-v1:[0-9a-f]{64}");
  }

  private static Class<?> previewContext() throws ClassNotFoundException {
    return Class.forName("org.integratedmodelling.klab.api.services.AuthorityPreviewContext",
        false, Reasoner.class.getClassLoader());
  }

  /** Offer a deferred cursor only. No disk access, fingerprinting or reasoning at startup. */
  static boolean register(Reasoner actor, String name, Predicate<BooleanSupplier> warmup) {
    try {
      var context = previewContext();
      if (!context.isInstance(actor)) return false;
      try {
        return Boolean.TRUE.equals(context.getMethod("tryRegisterAuthorityPreviewWarmup", String.class, Predicate.class)
            .invoke(actor, name, warmup));
      } catch (NoSuchMethodException previous) {
        // The first warm-up API had a void hook with a no-op default.
        String method = "registerAuthorityPreviewWarmup";
        if ("false".equalsIgnoreCase(System.getProperty("klab.reasoner.warmAuthorityPreviews"))
            || actor.getClass().getMethod(method, String.class, Predicate.class).isDefault()) return false;
        context.getMethod(method, String.class, Predicate.class).invoke(actor, name, warmup);
        return true;
      }
    } catch (ReflectiveOperationException | LinkageError | RuntimeException unavailable) {
      return false;
    }
  }

  static AuditStore open(Reasoner actor, String worldview) {
    try {
      String fingerprint;
      try {
        // Optional host API, like AttributionPredeclaration. Older hosts expose only
        // the complete accepted recipe, which also invalidates on catalog changes.
        var context = previewContext();
        if (!context.isInstance(actor)) return null;
        fingerprint = (String) context.getMethod("authorityPreviewFingerprint", String.class)
            .invoke(actor, LandAuthority.URN);
      } catch (ClassNotFoundException legacy) {
        var capabilities = actor.capabilities(actor.serviceScope());
        if (capabilities == null || !worldview.equals(capabilities.getWorldviewUrn())) return null;
        fingerprint = capabilities.getSemanticContentFingerprint();
      }
      if (!valid(fingerprint)) return null;
      var root = DataRootSelection.select(System.getProperties());
      return new AuditStore(root.resolve("services/reasoner/land-audit/v1"), fingerprint);
    } catch (ReflectiveOperationException | LinkageError | RuntimeException unavailable) {
      return null;
    }
  }

  long hits() { return hits.sum(); }
  long misses() { return misses.sum(); }

  record Decision(String forward, String reverse, String evidenceForward, String evidenceReverse) {
    String encode() {
      return forward + " " + reverse
          + (evidenceForward == null ? "" : " " + evidenceForward + " " + evidenceReverse);
    }

    static Decision decode(String value, boolean evidence) throws IOException {
      var parts = value.split(" ", -1);
      if (parts.length != (evidence ? 4 : 2)) throw new IOException("Wrong number of decisions");
      for (var part : parts) {
        if (!TOKENS.matcher(part).matches()) throw new IOException("Invalid decision");
        if (part.length() == 10) Integer.parseInt(part);
      }
      return new Decision(parts[0], parts[1], evidence ? parts[2] : null, evidence ? parts[3] : null);
    }
  }

  private record Entry(String code, String fingerprint, Set<String> ancestors) {
    String rowKey() { return hash(code) + fingerprint; }
  }
  private record Snapshot(String pin, Map<String, Map<String, Decision>> rows) {}

  final class Window {
    private final String scope;
    private final Map<String, Integer> layout;
    private final Map<Path, Map<String, Map<String, Decision>>> updates = new LinkedHashMap<>();
    private final Path rows;
    private final boolean evidence;
    private final List<Entry> sources, targets;

    Window(LandAuthority.Bridge binding, String policy, PatternCatalog source, PatternCatalog target,
        List<CrosswalkPreview.Evidence> left, List<CrosswalkPreview.Evidence> right,
        List<PatternCatalog.Entry> sourceEntries, List<PatternCatalog.Entry> targetEntries) {
      var request = binding.request();
      String address = hash(request.worldview(), request.name(), source.id(), target.id());
      rows = directory.resolve(address);
      layout = layout(hash(request.worldview(), request.name(), source.id()), source);
      scope = hash(VERSION, worldview, address, request.rootIdentity(), request.parameters().get("domain").toString(),
          AuditPreview.kind(source), AuditPreview.kind(target), policy,
          Boolean.toString(LandAuthority.completeCoverage(request)), Boolean.toString(binding.closeExclusions()));
      evidence = AuditPreview.projections(source, target);
      // Only a native catalog compared to itself can grant membership by lineage.
      var parents = new HashMap<String, List<String>>();
      if (evidence && source == target)
        for (var entry : source.entries()) parents.put(entry.sourceCode(), entry.classParents());
      sources = keys(binding, sourceEntries, left, parents);
      targets = keys(binding, targetEntries, right, parents);
    }

    Row row(int index) {
      var source = sources.get(index);
      if (source == null) return null;
      var path = rows.resolve(layout.get(source.code) + ".bin");
      var known = read(path, scope, evidence).getOrDefault(source.rowKey(), Map.of());
      return new Row(this, path, known, source, targets);
    }

    void save() {
      updates.forEach((path, changes) -> merge(path, scope, evidence, changes));
    }
  }

  // This small placement hint keeps the original row groups when a class moves or is
  // inserted. It is never part of a hit decision. A lost index costs only cache misses.
  private synchronized Map<String, Integer> layout(String id, PatternCatalog catalog) {
    return layouts.computeIfAbsent(id, unused -> {
      var index = directory.resolve(id + ".order");
      var order = new LinkedHashMap<String, Integer>();
      try (var in = new DataInputStream(new BufferedInputStream(Files.newInputStream(index, LinkOption.NOFOLLOW_LINKS)))) {
        int count = in.readInt();
        if (count < 0 || count > 65536) throw new IOException("Invalid catalog layout");
        for (int i = 0; i < count; i++) {
          var key = in.readUTF();
          if (key.length() != 64) throw new IOException("Invalid class digest");
          order.putIfAbsent(key, order.size() / GROUP);
        }
      } catch (IOException | RuntimeException ignored) {
        order.clear();
      }
      var result = new HashMap<String, Integer>();
      int before = order.size();
      for (var entry : catalog.entries()) {
        String code = entry.sourceCode(), key = hash(code);
        order.putIfAbsent(key, order.size() / GROUP);
        result.put(code, order.get(key));
      }
      if (order.size() != before && order.size() <= 65536) {
        try {
          var buffer = new ByteArrayOutputStream();
          var out = new DataOutputStream(buffer);
          out.writeInt(order.size());
          for (var key : order.keySet()) out.writeUTF(key);
          replace(index, buffer.toByteArray());
        } catch (IOException | RuntimeException error) {
          report(error);
        }
      }
      return result;
    });
  }

  private static List<Entry> keys(LandAuthority.Bridge binding, List<PatternCatalog.Entry> entries,
      List<CrosswalkPreview.Evidence> evidence, Map<String, List<String>> parents) {
    var keys = new ArrayList<Entry>(entries.size());
    for (int i = 0; i < entries.size(); i++) {
      var code = entries.get(i).sourceCode();
      var item = evidence.get(i);
      if (item.issue() != null || item.identity() == null) {
        keys.add(null);
        continue;
      }
      var id = item.identity();
      var fields = new ArrayList<>(List.of(code, id));
      var proof = binding.proofs().get(id);
      if (proof != null) {
        if (!binding.mediation().thresholdTolerances().isEmpty())
          new TreeMap<>(proof.dependencies()).forEach((key, value) -> { fields.add(key); fields.add(value); });
        if (binding.quantitative().active())
          fields.add(PatternRuleYaml.canonical(binding.quantitative().project(proof.rule()).rule()));
      }
      var ancestors = new HashSet<String>();
      var pending = new ArrayDeque<>(parents.getOrDefault(code, List.of()));
      while (!pending.isEmpty()) {
        var parent = pending.removeFirst();
        if (ancestors.add(parent)) pending.addAll(parents.getOrDefault(parent, List.of()));
      }
      keys.add(new Entry(code, hash(fields.toArray(String[]::new)), ancestors));
    }
    return keys;
  }

  final class Row {
    private final Window window;
    private final Path path;
    private final Map<String, Decision> known;
    private final Entry source;
    private final List<Entry> targets;

    Row(Window window, Path path, Map<String, Decision> known, Entry source, List<Entry> targets) {
      this.window = window;
      this.path = path;
      this.known = known;
      this.source = source;
      this.targets = targets;
    }

    private String key(int column) {
      var target = targets.get(column);
      // The catalog pair is pinned in the row scope. A changed edge affects just
      // the pairs whose transitive membership changed, including indirect children.
      return target.fingerprint + (source.ancestors.contains(target.code) ? ">" :
          target.ancestors.contains(source.code) ? "<" : "=");
    }

    Decision get(int column) {
      if (targets.get(column) == null) return null;
      var result = known.get(key(column));
      if (result == null) misses.increment();
      else hits.increment();
      return result;
    }

    void put(int column, Decision decision) {
      if (targets.get(column) != null)
        window.updates.computeIfAbsent(path, ignored -> new LinkedHashMap<>())
            .computeIfAbsent(source.rowKey(), ignored -> new LinkedHashMap<>())
            .put(key(column), decision);
    }
  }

  // Serialize only row I/O. No catalog validation, OWL query or pair comparison runs under this lock.
  private synchronized Map<String, Map<String, Decision>> read(Path file, String pin, boolean evidence) {
    var cached = recent.get(file);
    if (cached != null && cached.pin.equals(pin)) return cached.rows;
    try (var stream = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
      byte[] bytes = stream.readNBytes(MAX_BYTES + 1);
      if (bytes.length < 32 || bytes.length > MAX_BYTES) return Map.of();
      var payload = Arrays.copyOfRange(bytes, 32, bytes.length);
      if (!MessageDigest.isEqual(Arrays.copyOf(bytes, 32), checksum(pin, payload))) return Map.of();
      var data = new DataInputStream(new ByteArrayInputStream(payload));
      var rows = new LinkedHashMap<String, Map<String, Decision>>();
      while (data.available() > 0) {
        String source = data.readUTF();
        int count = data.readInt();
        if (source.length() != 128 || rows.size() >= GROUP || count < 0 || count > LIMIT) return Map.of();
        var cells = new LinkedHashMap<String, Decision>();
        for (int i = 0; i < count; i++) {
          String key = data.readUTF();
          if (key.length() != 65) return Map.of();
          cells.put(key, Decision.decode(data.readUTF(), evidence));
        }
        rows.put(source, cells);
      }
      remember(file, pin, rows);
      return rows;
    } catch (NoSuchFileException missing) {
      return Map.of();
    } catch (IOException | RuntimeException error) {
      report(error);
      return Map.of();
    }
  }

  private synchronized void merge(Path file, String pin, boolean evidence,
      Map<String, Map<String, Decision>> delta) {
    var rows = new LinkedHashMap<>(read(file, pin, evidence));
    delta.forEach((source, updates) -> {
      var cells = new LinkedHashMap<>(rows.getOrDefault(source, Map.of()));
      cells.putAll(updates);
      while (cells.size() > LIMIT) cells.pollFirstEntry();
      // Retire only the previous meaning of this source code, never another
      // still-valid row in a full group.
      rows.keySet().removeIf(k -> k.regionMatches(0, source, 0, 64));
      rows.putLast(source, cells);
    });
    while (rows.size() > GROUP) rows.pollFirstEntry();
    remember(file, pin, rows);
    try {
      var buffer = new ByteArrayOutputStream();
      var data = new DataOutputStream(buffer);
      for (var row : rows.entrySet()) {
        data.writeUTF(row.getKey());
        data.writeInt(row.getValue().size());
        for (var entry : row.getValue().entrySet()) {
          data.writeUTF(entry.getKey());
          data.writeUTF(entry.getValue().encode());
        }
      }
      if (buffer.size() > MAX_BYTES - 32) return;
      var payload = buffer.toByteArray();
      replace(file, checksum(pin, payload), payload);
    } catch (IOException | RuntimeException error) {
      report(error);
    }
  }

  private static void replace(Path file, byte[]... chunks) throws IOException {
    Files.createDirectories(file.getParent());
    var temp = Files.createTempFile(file.getParent(), "rows-", ".tmp");
    try {
      try (var out = new BufferedOutputStream(Files.newOutputStream(temp))) {
        for (var chunk : chunks) out.write(chunk);
      }
      Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    } finally {
      Files.deleteIfExists(temp);
    }
  }

  private void remember(Path file, String pin, Map<String, Map<String, Decision>> rows) {
    recent.put(file, new Snapshot(pin, rows));
    while (recent.size() > 3) recent.remove(recent.keySet().iterator().next());
  }

  private void report(Exception error) {
    if (warned) return;
    warned = true;
    System.getLogger(AuditStore.class.getName()).log(System.Logger.Level.WARNING,
        "Audit storage unavailable or unreadable. Continuing with live comparisons ({0}).",
        error.getClass().getSimpleName());
  }

  private static byte[] checksum(String pin, byte[] payload) {
    var digest = digest();
    digest.update(pin.getBytes(StandardCharsets.US_ASCII));
    return digest.digest(payload);
  }

  private static String hash(String... fields) {
    var digest = digest();
    for (var field : fields) {
      var bytes = field.getBytes(StandardCharsets.UTF_8);
      digest.update(java.nio.ByteBuffer.allocate(4).putInt(bytes.length).array());
      digest.update(bytes);
    }
    return HexFormat.of().formatHex(digest.digest());
  }

  private static MessageDigest digest() {
    try { return MessageDigest.getInstance("SHA-256"); }
    catch (NoSuchAlgorithmException impossible) { throw new AssertionError(impossible); }
  }
}
