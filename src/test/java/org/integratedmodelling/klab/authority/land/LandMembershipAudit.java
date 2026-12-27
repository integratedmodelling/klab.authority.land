package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import java.io.StringReader;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.resource.impl.ResourceImpl;
import org.eclipse.xtext.parser.IParser;
import org.integratedmodelling.klab.api.knowledge.Concept;
import org.integratedmodelling.klab.api.lang.kim.KimModel;
import org.integratedmodelling.klab.api.scope.ContextScope;
import org.integratedmodelling.klab.api.services.Authority;
import org.integratedmodelling.klab.api.services.Reasoner;
import org.integratedmodelling.klab.runtime.computation.CompiledValueMapping;
import org.integratedmodelling.klab.runtime.language.LanguageAdapter;
import org.integratedmodelling.languages.KimStandaloneSetup;
import org.integratedmodelling.languages.NamespaceSyntaxImpl;
import org.integratedmodelling.languages.api.ParsedObject;
import org.integratedmodelling.languages.api.SemanticSyntax;
import org.integratedmodelling.languages.kim.Model;
import org.integratedmodelling.languages.validation.LanguageValidationScope;
import org.junit.jupiter.api.Test;

/** Match a classification value AFTER finding a general model. The context adapter
 * delegates Reasoner.is(candidate, request) to the real provider's subsumption
 * operation. No model search, OWL or Runtime storage is simulated here. */
class LandMembershipAudit {
  private static String text(String path) throws Exception {
    try (var in = LandMembershipAudit.class.getResourceAsStream(path)) {
      return new String(Objects.requireNonNull(in, path).readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static <T> T service(Class<T> type, java.lang.reflect.InvocationHandler handler) {
    return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type }, handler));
  }

  private static Concept term(String urn) {
    return service(Concept.class, (self, method, args) -> switch (method.getName()) {
      case "getUrn", "toString" -> urn;
      case "hashCode" -> urn.hashCode();
      case "equals" -> self == args[0];
      default -> throw new AssertionError(method);
    });
  }

  @Test void sharedLookupKeepsOnlyMatchingLandCoverValues() throws Exception {
    var template = text("/land-membership.kim");
    var vocabulary = LandCoverPrototypeTest.parseVocabulary(
        Files.readString(Path.of(Objects.requireNonNull(System.getProperty("land.ontology"), "Set -Dland.ontology"))));
    try (var provider = new LandAuthority()) {
      provider.bindWorldview(vocabulary);
      var catalogs = List.of("corine_2018_rules_v1", "igbp_modis61_rules_v1", "worldcover_2021_rules_v1",
          "nlcd_us_rules_v1", "land_dependencies_v1");
      var id = provider.configure(new Authority.ConfigurationRequest(vocabulary.worldview(),
          "LAND", "land:LandCover", Map.of("urn", LandAuthority.URN, "domain", "LULC",
              "mode", "RULES", "coverageComparison", "COMPLETE", "catalogs", catalogs)));
      var requests = provider.getCatalogs().get(catalogs.getLast());
      var sources = catalogs.subList(0, 4).stream().map(provider.getCatalogs()::get).toList();
      verifyLookups(provider, id, sources, requests, template, "cover", "land.dependencies:", "Trees",
          Map.of(), 4416, 239);
      provider.releaseConfiguration(id);
    }
  }

  @Test void sharedLookupKeepsOnlyMatchingEcosystems() throws Exception {
    var template = text("/ecosystem-membership.kim");
    try (var provider = new LandAuthority()) {
      var vocabulary = new EcosystemWorldview();
      provider.bindWorldview(vocabulary);
      var catalogs = provider.getEcosystemRuleCatalogs();
      var id = provider.configure(new Authority.ConfigurationRequest(vocabulary.worldview(),
          "ECOSYSTEM", "ecology:Ecosystem", Map.of("urn", LandAuthority.URN, "domain", "ECOSYSTEM",
              "mode", "RULES", "catalogs", List.copyOf(catalogs.keySet()))));
      var sources = catalogs.values().stream().filter(EcosystemCatalogs::projection).toList();
      verifyLookups(provider, id, sources, catalogs.get(EcosystemCatalogs.SHARED), template,
          "habitat", "ecosystems.dependencies:", "MarineSeagrass",
          Map.of("MarineSeagrass", Set.of("MA522", "MA623", "MB522", "M1.1"),
              "SeagrassHabitat", Set.of("MA522", "MA623", "MB522", "M1.1", "MB252"),
              "SalineStillWater", Set.of("C1.5", "F2.6", "F2.7"),
              "PeatFen", Set.of("Q22", "TF1.7"),
              "IntermittentFlow", Set.of("C2.5", "F1.6"),
              "ManagedCropland", Set.of("V11", "V12", "V13", "V14", "V54", "F3.3", "T7.1")),
          4140, 23);
      provider.releaseConfiguration(id);
    }
  }

  private static void verifyLookups(LandAuthority provider, String id, List<PatternCatalog> sources,
      PatternCatalog requests, String template, String inputName, String prefix, String placeholder,
      Map<String, Set<String>> expectedCodes, int total, int admitted) {
    var parser = new KimStandaloneSetup().createInjectorAndDoEMFRegistration().getInstance(IParser.class);
    var reasoner = service(Reasoner.class, (self, method, args) -> switch (method.getName()) {
      case "resolveConcept" -> {
        String name = args[0].toString();
        var requested = requests.entries().stream()
            .filter(e -> name.equals(prefix + e.alias())).findFirst().orElseThrow();
        yield term(requests.identityCode(requested));
      }
      case "is" -> provider.subsumption(id, ((Concept) args[1]).getUrn(), ((Concept) args[0]).getUrn())
          == Authority.Subsumption.SUBSUMES;
      default -> throw new AssertionError(method);
    });
    var context = service(ContextScope.class, (self, method, args) -> {
      assertEquals("getService", method.getName());
      assertEquals(Reasoner.class, args[0]);
      return reasoner;
    });
    int accepted = 0, evaluated = 0;
    for (var request : requests.entries()) {
      if (!expectedCodes.isEmpty() && !expectedCodes.containsKey(request.alias())) continue;
      var result = parser.parse(new StringReader(template.replace(
          prefix + placeholder, prefix + request.alias())));
      for (var error : result.getSyntaxErrors()) {
        fail("Line " + error.getStartLine() + " " + error.getSyntaxErrorMessage().getMessage());
      }
      var root = (Model) result.getRootASTElement();
      new ResourceImpl(URI.createURI("memory:/membership.kim")).getContents().add(root);
      var syntax = new NamespaceSyntaxImpl(root, scope()) {
        @Override protected void logWarning(ParsedObject o, EObject e, EStructuralFeature f, String m) {}
        @Override protected void logError(ParsedObject o, EObject e, EStructuralFeature f, String m) {
          fail(m);
        }
      };
      var ns = LanguageAdapter.INSTANCE.adaptNamespace(syntax, "example", List.of(), 1L);
      var model = (KimModel) ns.getStatements().getFirst();
      assertEquals(1, model.getDependencies().size());
      var table = model.getContextualization().getFirst().getLookupTable();
      assertNotNull(table);
      var mapping = CompiledValueMapping.compile(table, context);
      assertEquals(List.of(inputName), mapping.inputNames());
      for (var nativeCatalog : sources) {
        for (var entry : nativeCatalog.entries()) {
          var code = nativeCatalog.identityCode(entry);
          evaluated++;
          var expected = provider.semanticDistance(id, requests.identityCode(request), code);
          var value = mapping.lookup(new Object[] { term(code) }, context);
          if (!expectedCodes.isEmpty())
            assertEquals(expectedCodes.get(request.alias()).contains(entry.sourceCode()), value != null,
                () -> entry.sourceCode() + " -> " + request.alias());
          if (expected.status() == Authority.DistanceStatus.COMPATIBLE) {
            assertInstanceOf(Concept.class, value, entry.alias() + " -> " + request.alias());
            assertEquals(requests.identityCode(request), ((Concept) value).getUrn());
            accepted++;
          } else assertNull(value);
        }
      }
      assertNull(mapping.lookup(new Object[] { null }, context));
    }
    assertEquals(total, evaluated);
    assertEquals(admitted, accepted);
  }

  private static LanguageValidationScope scope() {
    return new LanguageValidationScope() {
      @Override public ConceptDescriptor getConceptDescriptor(String urn) {
        var parts = urn.split(":", 2);
        return new ConceptDescriptor(parts[0], parts[1], SemanticSyntax.Type.IDENTITY, urn, urn, false, false);
      }
      @Override public void notifyCoreConcept(String urn, SemanticSyntax.Type type) {}
      @Override public LanguageValidationScope contextualize(EObject context) { return this; }
    };
  }
}
