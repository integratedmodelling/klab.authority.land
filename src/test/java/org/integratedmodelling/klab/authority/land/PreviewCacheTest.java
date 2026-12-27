package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import org.integratedmodelling.klab.api.configuration.DataRootSelection;
import org.integratedmodelling.klab.api.data.Metadata;
import org.integratedmodelling.klab.api.knowledge.Concept;
import org.integratedmodelling.klab.api.knowledge.Observable;
import org.integratedmodelling.klab.api.knowledge.SemanticType;
import org.integratedmodelling.klab.api.services.Authority;
import org.integratedmodelling.klab.api.services.Reasoner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

/** Count Reasoner operations through the same provider entry point as the dashboard. */
class PreviewCacheTest {
  private static final ObjectMapper JSON = new ObjectMapper();
  private static final String CATALOG = "cache_fixture";
  private final AtomicInteger relations = new AtomicInteger();
  private final AtomicInteger implications = new AtomicInteger();
  private final AtomicInteger attributions = new AtomicInteger();

  private static <T> T proxy(Class<T> type, java.lang.reflect.InvocationHandler handler) {
    return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
  }

  private static Concept concept(String name) {
    var type = switch (name) {
      case "land:CoverPatch" -> SemanticType.SUBJECT;
      case "land:ArealCoverage" -> SemanticType.CONFIGURATION;
      case "test:Canopy", "test:Understorey", "test:Invalid" -> SemanticType.ATTRIBUTE;
      default -> SemanticType.IDENTITY;
    };
    return proxy(Concept.class, (o, m, args) -> switch (m.getName()) {
      case "getUrn" -> name;
      case "is" -> type == args[0];
      case "isAbstract" -> false;
      case "getMetadata" -> Metadata.create();
      default -> throw new UnsupportedOperationException(m.getName());
    });
  }

  private Reasoner host() {
    var observable = proxy(Observable.class, (o, m, args) -> false);
    return proxy(Reasoner.class, (o, m, args) -> switch (m.getName()) {
      case "resolveConcept" -> concept((String) args[0]);
      case "resolveObservable" -> {
        attributions.incrementAndGet();
        yield ((String) args[0]).startsWith("test:Invalid ") ? null : observable;
      }
      case "satisfiable" -> true;
      case "is" -> {
        relations.incrementAndGet();
        yield ((Concept) args[0]).getUrn().equals(((Concept) args[1]).getUrn());
      }
      case "entailsAttributedPredicate" -> { implications.incrementAndGet(); yield false; }
      default -> throw new UnsupportedOperationException(m.getName());
    });
  }

  private static PatternCatalog.Entry entry(String code, String trait) {
    var rule = new PatternRule(2, "land:ArealCoverage(test:" + code + ")",
        List.of(new PatternRule.Participant("patch", List.of(), "land:CoverPatch")), List.of(),
        new PatternRule.Qualification("patch", PatternRule.PredicateType.ATTRIBUTE, "test:" + trait, true,
            new PatternRule.Support("reference-patch", "reference-year", "patch-character")),
        new PatternRule.Provenance("urn:test", code, "Test rule"));
    return new PatternCatalog.Entry(code, code, null, code, null, List.of(), rule,
        PatternCatalog.EntryVerification.UNVERIFIED, PatternCatalog.DefinitionReview.DRAFT, List.of(), List.of());
  }

  private static String page(LandAuthority provider, String id, String path, Authority.PreviewData latest)
      throws Exception {
    var describe = JSON.createObjectNode().put("operation", "describe").put("published", latest != null);
    boolean audit = path.equals("audit");
    if (!audit) describe.remove("published");
    var info = JSON.readTree(provider.preview(id, path, describe.toString(), null, latest));
    describe.put("operation", audit ? "audit" : "matrix").put("revision", info.required("revision").asText())
        .put("sourceCatalog", CATALOG).put("targetCatalog", CATALOG);
    if (!audit) describe.put("basis", "binding");
    return provider.preview(id, path, describe.toString(), null, latest);
  }

  // Exercise the same selection as a component loaded by the current or a previous Reasoner.
  private Predicate<BooleanSupplier> warmup;

  @SuppressWarnings("unchecked")
  private Reasoner sealedHost(String digest) {
    var loader = Reasoner.class.getClassLoader();
    var types = new java.util.ArrayList<Class<?>>();
    types.add(Reasoner.class);
    try {
      types.add(Class.forName("org.integratedmodelling.klab.api.services.AuthorityPreviewContext", false, loader));
    } catch (ClassNotFoundException legacy) {
      // Older API. The full accepted fingerprint is the only available scope.
    }
    var delegate = Proxy.getInvocationHandler(host());
    return (Reasoner) Proxy.newProxyInstance(loader, types.toArray(Class<?>[]::new), (o, m, args) -> switch (m.getName()) {
      case "registerAuthorityPreviewWarmup", "tryRegisterAuthorityPreviewWarmup" -> {
        assertEquals("LAND", args[0]);
        warmup = (Predicate<BooleanSupplier>) args[1];
        yield m.getReturnType() == boolean.class ? Boolean.TRUE : null;
      }
      case "authorityPreviewFingerprint" -> {
        assertEquals(LandAuthority.URN, args[0]);
        yield "authority-preview-v1:" + digest;
      }
      case "serviceScope" -> null;
      case "capabilities" -> proxy(Reasoner.Capabilities.class, (c, method, parameters) -> switch (method.getName()) {
        case "getWorldviewUrn" -> "test";
        case "getSemanticContentFingerprint" -> "semantic-content-v2:" + digest;
        default -> throw new UnsupportedOperationException(method.getName());
      });
      default -> delegate.invoke(o, m, args);
    });
  }

  @Test @ResourceLock(Resources.SYSTEM_PROPERTIES)
  void sealedActorsDiscoverTheSameDataRootAndRevalidateBeforeReuse(@TempDir Path data) throws Exception {
    var catalog = new PatternCatalog(CATALOG, PatternCatalog.Domain.LULC, "v1", URI.create("urn:test"),
        List.of(entry("Tree", "Canopy"), entry("Shrub", "Understorey")));
    var request = new Authority.ConfigurationRequest("test", "LAND", "land:LandCover", Map.of(
        "urn", LandAuthority.URN, "mode", "RULES", "domain", "LULC", "catalogs", List.of(CATALOG),
        "coverageComparison", "COMPLETE"));
    var previous = System.setProperty(DataRootSelection.DATA_DIRECTORY, data.toString());
    try {
      for (int pass = 0; pass < 3; pass++) {
        try (var provider = new LandAuthority()) {
          provider.registerCatalog(catalog);
          var id = provider.prepareConfiguration(request);
          var before = attributions.get();
          var actor = sealedHost((pass == 2 ? "b" : "a").repeat(64));
          warmup = null;
          provider.validateConfiguration(id, actor);
          assertTrue(attributions.get() > before);
          if (pass == 0) assertFalse(Files.exists(data.resolve("services")));
          boolean supportsWarmup = java.util.Arrays.stream(actor.getClass().getMethods())
              .anyMatch(m -> m.getName().equals("registerAuthorityPreviewWarmup"));
          assertEquals(supportsWarmup, warmup != null);
          int calls = relations.get() + implications.get();
          if (supportsWarmup) {
            var describe = JSON.createObjectNode().put("operation", "describe");
            var info = JSON.readTree(provider.preview(id, "audit", describe.toString(), null, null));
            assertEquals("queued", info.at("/cache/state").asText());
            assertTrue(warmup.test(() -> false));
            var status = PersistentAuditTest.status(provider, id, info.required("revision").asText());
            assertEquals("ready", status.required("state").asText());
          }
          int warmed = relations.get() + implications.get();
          page(provider, id, "audit", null);
          if (supportsWarmup) assertEquals(warmed, relations.get() + implications.get());
          assertEquals(pass == 1, calls == relations.get() + implications.get());
          assertTrue(Files.isDirectory(data.resolve("services/reasoner/land-audit/v1")));
        }
      }
    } finally {
      if (previous == null) System.clearProperty(DataRootSelection.DATA_DIRECTORY);
      else System.setProperty(DataRootSelection.DATA_DIRECTORY, previous);
    }
  }

  @Test void backgroundReasoningDoesNotOwnTheForegroundComparisonTable() throws Exception {
    var catalog = new PatternCatalog(CATALOG, PatternCatalog.Domain.LULC, "v1", URI.create("urn:test"),
        List.of(entry("Tree", "Canopy"), entry("Shrub", "Understorey")));
    var request = new Authority.ConfigurationRequest("test", "LAND", "land:LandCover", Map.of(
        "urn", LandAuthority.URN, "mode", "RULES", "domain", "LULC", "catalogs", List.of(CATALOG),
        "coverageComparison", "COMPLETE"));
    var worker = new java.util.concurrent.atomic.AtomicReference<Thread>();
    var paused = new java.util.concurrent.CountDownLatch(1);
    var resume = new java.util.concurrent.CountDownLatch(1);
    var delegate = Proxy.getInvocationHandler(host());
    var actor = proxy(Reasoner.class, (o, m, args) -> {
      if ("is".equals(m.getName()) && Thread.currentThread() == worker.get()) {
        paused.countDown();
        if (!resume.await(15, java.util.concurrent.TimeUnit.SECONDS)) throw new AssertionError("Blocked user");
      }
      return delegate.invoke(o, m, args);
    });
    try (var provider = new LandAuthority(); var pool = Executors.newFixedThreadPool(2)) {
      provider.registerCatalog(catalog);
      var id = provider.prepareConfiguration(request);
      provider.validateConfiguration(id, actor);
      var method = LandAuthority.class.getDeclaredMethod("bridge", String.class);
      method.setAccessible(true);
      var cursor = new AuditPreview.Warmup(provider, (LandAuthority.Bridge) method.invoke(provider, id));
      var background = pool.submit(() -> {
        worker.set(Thread.currentThread());
        return cursor.test(() -> false);
      });
      String result;
      try {
        assertTrue(paused.await(8, java.util.concurrent.TimeUnit.SECONDS));
        result = pool.submit(() -> page(provider, id, "audit", null)).get(8, java.util.concurrent.TimeUnit.SECONDS);
      } finally {
        resume.countDown();
      }
      assertTrue(background.get());
      assertSame(result, page(provider, id, "audit", null));
    }
  }

  @Test void concurrentPagesShareOnlySealedActorAnswersAndExactPublishedRules() throws Exception {
    var trees = entry("Tree", "Canopy");
    var catalog = new PatternCatalog(CATALOG, PatternCatalog.Domain.LULC, "v1", URI.create("urn:test"),
        List.of(trees, entry("Shrub", "Understorey")));
    var request = new Authority.ConfigurationRequest("test", "LAND", "land:LandCover", Map.of(
        "urn", LandAuthority.URN, "mode", "RULES", "domain", "LULC", "catalogs", List.of(CATALOG),
        "coverageComparison", "COMPLETE"));
    try (var provider = new LandAuthority(); var pool = Executors.newFixedThreadPool(4)) {
      provider.registerCatalog(catalog);
      var id = provider.prepareConfiguration(request);
      provider.validateConfiguration(id, host());
      var entryCode = catalog.identityCode(trees);
      var entryIdentity = provider.resolveIdentity(id, entryCode);
      var result = provider.search("Tree", null, id).getFirst();
      assertSame(result, provider.resolveIdentity(id, result.getId()));
      assertSame(entryIdentity, provider.resolveIdentity(id, entryCode));
      int validations = attributions.get();
      String original = page(provider, id, "audit", null);
      int is = relations.get(), entails = implications.get();
      assertTrue(is > 0 && entails > 0);
      assertSame(original, page(provider, id, "audit", null));
      page(provider, id, "crosswalking", null);
      assertEquals(is, relations.get());
      assertEquals(entails, implications.get());
      assertEquals(validations, attributions.get());

      // A fresh actor cannot inherit any answers. Simultaneous cold requests compute each
      // question once, including when a second dashboard is open.
      provider.validateConfiguration(id, host());
      assertNotSame(entryIdentity, provider.resolveIdentity(id, entryCode));
      assertNotSame(result, provider.search("Tree", null, id).getFirst());
      int beforeRelations = relations.get(), beforeEntailments = implications.get();
      Callable<String> compare = () -> page(provider, id, "audit", null);
      var concurrent = pool.invokeAll(List.of(compare, compare, compare, compare));
      var first = concurrent.getFirst().get();
      assertNotSame(original, first);
      for (var future : concurrent) assertSame(first, future.get());
      assertEquals(is, relations.get() - beforeRelations);
      assertEquals(entails, implications.get() - beforeEntailments);

      var key = catalog.identityCode(trees);
      var overrides = Map.of(CATALOG, Map.of(key, CatalogRuleEditor.json(entry("Tree", "Understorey").rule())));
      var latest = new Authority.PreviewData("edited", overrides);
      int before = attributions.get();
      Callable<String> changed = () -> page(provider, id, "audit", latest);
      for (var future : pool.invokeAll(List.of(changed, changed, changed))) future.get();
      page(provider, id, "crosswalking", latest);
      assertEquals(before + 1, attributions.get());
      var updated = page(provider, id, "audit", latest);
      assertSame(updated, page(provider, id, "audit", latest));
      assertSame(first, page(provider, id, "audit", null));
      assertNotSame(updated, page(provider, id, "audit", new Authority.PreviewData("next", overrides)));
      assertEquals(before + 2, attributions.get());
      var broken = new Authority.PreviewData("next",
          Map.of(CATALOG, Map.of(key, CatalogRuleEditor.json(entry("Tree", "Invalid").rule()))));
      page(provider, id, "audit", broken);
      page(provider, id, "audit", broken);
      assertEquals(before + 4, attributions.get());
    }
  }
}
