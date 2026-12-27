package org.integratedmodelling.klab.authority.land;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.integratedmodelling.klab.api.data.Metadata;
import java.util.concurrent.atomic.AtomicLong;
import org.integratedmodelling.klab.api.knowledge.Concept;
import org.integratedmodelling.klab.api.knowledge.Observable;
import org.integratedmodelling.klab.api.knowledge.SemanticType;
import org.integratedmodelling.klab.api.services.Reasoner;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReasonerPatternSemanticsTest {
  @SuppressWarnings("unchecked")
  private static <T> T proxy(Class<T> type, java.lang.reflect.InvocationHandler handler) {
    return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler);
  }
  private static Concept concept(String urn, SemanticType type) {
    return proxy(Concept.class, (object, method, args) -> switch (method.getName()) {
      case "getUrn" -> urn;
      case "is" -> type == args[0];
      case "isAbstract" -> false;
      default -> throw new UnsupportedOperationException(method.getName());
    });
  }
  private static Reasoner reasoner(AtomicLong revision) {
    var concepts = Map.of("physical:Cover", concept("physical:Cover", SemanticType.CONFIGURATION),
        "taxonomy:Alias", concept("taxonomy:Canonical", SemanticType.IDENTITY));
    var capabilities = proxy(Reasoner.Capabilities.class, (object, method, args) -> switch (method.getName()) {
      case "getWorldviewUrn" -> "test.worldview";
      case "getWorldviewId" -> "loaded-1";
      case "getKnowledgeRevision" -> revision.get();
      case "isConsistent" -> true;
      default -> throw new UnsupportedOperationException(method.getName());
    });
    return proxy(Reasoner.class, (object, method, args) -> switch (method.getName()) {
      case "serviceScope" -> null;
      case "capabilities" -> capabilities;
      case "resolveConcept" -> concepts.get(args[0]);
      case "satisfiable" -> true;
      case "is" -> args[0] == args[1];
      default -> throw new UnsupportedOperationException(method.getName());
    });
  }

  @Test void onlyCatalogReferencesReuseSatisfiabilityInTheirOwningActor() {
    var checks = new AtomicLong();
    var host = proxy(Reasoner.class, (object, method, args) -> switch (method.getName()) {
      case "resolveConcept" -> concept((String) args[0], SemanticType.IDENTITY);
      case "satisfiable" -> { checks.incrementAndGet(); yield true; }
      default -> throw new UnsupportedOperationException(method.getName());
    });
    var actor = new ReasonerPatternSemantics(host, "imod");
    var role = PatternSemantics.Role.IDENTITY;
    actor.validate("land:Tree", role);
    actor.sealCatalog();
    actor.validate("land:Tree", role);
    assertEquals(1, checks.get());
    actor.validate("land:Other", role);
    actor.validate("land:Other", role);
    assertEquals(3, checks.get());
    new ReasonerPatternSemantics(host, "imod").validate("land:Tree", role);
    assertEquals(4, checks.get());
  }

  @Test void comparisonViewSeparatesAdmittedBearersAndNeverMemoizesUnknownReferences() {
    var comparisons = new AtomicLong();
    var implications = new AtomicLong();
    var distances = new AtomicLong();
    var host = proxy(Reasoner.class, (object, method, args) -> switch (method.getName()) {
      case "resolveConcept" -> concept((String) args[0], SemanticType.IDENTITY);
      case "satisfiable" -> true;
      case "is" -> {
        comparisons.incrementAndGet();
        yield ((Concept) args[0]).getUrn().equals("land:Tree");
      }
      case "entailsAttributedPredicate" -> {
        implications.incrementAndGet();
        yield ((Concept) args[2]).getUrn().equals("land:CoverPatch");
      }
      case "assertedDistance" -> { distances.incrementAndGet(); yield 3; }
      default -> throw new UnsupportedOperationException(method.getName());
    });
    var actor = new ReasonerPatternSemantics(host, "imod");
    String tree = "land:Tree", cover = "land:Cover", habitat = "ecology:HabitatPatch";
    actor.validate(tree, PatternSemantics.Role.IDENTITY);
    actor.validate(cover, PatternSemantics.Role.IDENTITY);
    actor.isConcreteBearer(habitat);
    actor.isConcreteBearer("land:CoverPatch");
    actor.isConcreteBearer("earth:Region");
    assertSame(actor, actor.comparisonView());
    actor.sealCatalog();
    var view = actor.comparisonView();
    for (int i = 0; i < 2; i++) {
      assertEquals(PatternSemantics.Relation.NARROWER, view.relate(tree, cover));
      assertEquals(PatternSemantics.Relation.BROADER, view.relate(cover, tree));
      assertEquals(3, view.refinementDistance(tree, cover));
      assertFalse(view.impliesAttributedPredicate(tree, cover, habitat));
      assertTrue(view.impliesAttributedPredicate(tree, cover, "land:CoverPatch"));
    }
    assertEquals(2, comparisons.get()); // is(a,b), is(b,a)
    assertEquals(2, implications.get());
    assertEquals(1, distances.get());
    for (int i = 0; i < 2; i++) {
      view.relate(tree, "land:Other");
      view.impliesAttributedPredicate(tree, "land:Other", habitat);
      view.impliesAttributedPredicate(tree, cover, "earth:Region");
    }
    assertEquals(6, comparisons.get());
    assertEquals(6, implications.get());
  }

  @Test void validatesRolesAndCanonicalizesAliasesThroughReasoner() {
    var semantics = new ReasonerPatternSemantics(reasoner(new AtomicLong(1)));
    assertEquals("test.worldview", semantics.worldview());
    assertEquals("taxonomy:Canonical", semantics.validate("taxonomy:Alias", PatternSemantics.Role.IDENTITY));
    assertEquals("physical:Cover", semantics.validate("physical:Cover", PatternSemantics.Role.CONFIGURATION));
    assertThrows(IllegalArgumentException.class, () -> semantics.validate("taxonomy:Alias", PatternSemantics.Role.CONFIGURATION));
    assertThrows(IllegalArgumentException.class, () -> semantics.validate("physical:Cover", PatternSemantics.Role.IDENTITY));
    assertThrows(IllegalArgumentException.class, () -> semantics.validate("missing:Identity", PatternSemantics.Role.IDENTITY));
  }

  @Test void rejectsStaleKnowledgeAndDoesNotEquateUnrelatedConcepts() {
    var revision = new AtomicLong(1);
    var semantics = new ReasonerPatternSemantics(reasoner(revision));
    assertEquals(PatternSemantics.Relation.EQUIVALENT, semantics.relate("taxonomy:Alias", "taxonomy:Alias"));
    assertEquals(PatternSemantics.Relation.UNKNOWN, semantics.relate("taxonomy:Alias", "physical:Cover"));
    revision.incrementAndGet();
    assertThrows(IllegalStateException.class, () -> semantics.validate("taxonomy:Alias", PatternSemantics.Role.IDENTITY));
  }

  @Test void usesDeclaredWorldviewSlotContractsAndDeniability() {
    var shared = Metadata.create(PatternSemantics.UNARY_ARGUMENT_CONTRACT, "urn:test:material:1");
    var names = Map.of("test:Cover", shared, "test:Continuous", shared,
        "test:Tide", Metadata.create(), "test:Mangrove", Metadata.create());
    var negative = concept("test:NonMangrove", SemanticType.ATTRIBUTE);
    var delegate = reasoner(new AtomicLong(1));
    var host = proxy(Reasoner.class, (o,m,args) -> switch (m.getName()) {
      case "resolveConcept" -> proxy(Concept.class, (c,method,a) -> switch (method.getName()) {
        case "getUrn" -> args[0];
        case "getMetadata" -> names.get(args[0]);
        case "is" -> args[0].equals("test:Mangrove") && a[0] == SemanticType.DENIABLE;
        default -> throw new UnsupportedOperationException(method.getName());
      });
      case "negated" -> negative;
      default -> m.invoke(delegate, args);
    });
    var semantics = new ReasonerPatternSemantics(host);
    assertTrue(semantics.sameUnaryArgumentContract("test:Cover", "test:Continuous"));
    assertFalse(semantics.sameUnaryArgumentContract("test:Tide", "test:Tide"));
    assertEquals("test:NonMangrove", semantics.negatedAttribute("test:Mangrove"));
    assertNull(semantics.negatedAttribute("test:Cover"));
  }

  private static List<Class<?>> candidateInterfaces() {
    var types = new ArrayList<Class<?>>();
    types.add(Reasoner.class);
    try {
      types.add(Class.forName("org.integratedmodelling.klab.api.knowledge.AttributionPredeclaration"));
    } catch (ClassNotFoundException legacy) {
      // The released API has only the eager builder. Exercise the same admission on both.
    }
    return types;
  }

  @Test void onlyNamedPositiveSingletonsAreStagedAndBothChecksStillRun() {
    var types = candidateInterfaces();
    boolean batching = types.size() == 2;
    var patch = "land:CoverPatch";
    var trait = concept("land:Wooded", SemanticType.ATTRIBUTE);
    for (int staged : List.of(0, 1)) {
      var events = new ArrayList<String>();
      var built = proxy(Observable.class, (o, m, args) -> false);
      var builder = proxy(Observable.Builder.class, (o, m, args) -> switch (m.getName()) {
        case "withTrait" -> {
          assertSame(trait, ((List<?>) args[0]).getFirst());
          yield o;
        }
        case "buildObservable" -> { events.add("build"); yield built; }
        default -> throw new UnsupportedOperationException(m.getName());
      });
      var base = proxy(Observable.class, (o, m, args) -> switch (m.getName()) {
        case "builder" -> builder;
        default -> throw new UnsupportedOperationException(m.getName());
      });
      var host = (Reasoner) Proxy.newProxyInstance(Reasoner.class.getClassLoader(),
          types.toArray(Class<?>[]::new), (o, m, args) -> switch (m.getName()) {
        case "resolveConcept" -> switch ((String) args[0]) {
          case "land:CoverPatch" -> concept(patch, SemanticType.SUBJECT);
          case "land:Use" -> concept("land:Use", SemanticType.ROLE);
          default -> trait;
        };
        case "serviceScope" -> null;
        case "resolveObservable" -> {
          var text = (String) args[0];
          if (patch.equals(text)) yield base;
          events.add(text);
          // A staged builder cannot rescue a rejected textual interpretation.
          yield staged == 1 && text.startsWith("land:Wooded ") ? null : built;
        }
        case "predeclareAttributions" -> {
          var hints = (List<?>) args[0];
          assertEquals(1, hints.size());
          assertSame(builder, hints.getFirst());
          events.add("stage");
          yield staged;
        }
        case "directTraits" -> { assertSame(built, args[0]); yield List.of(trait); }
        case "satisfiable" -> true;
        default -> throw new UnsupportedOperationException(m.getName());
      });
      var actor = new ReasonerPatternSemantics(host, "imod");
      actor.beginJointChecks();
      actor.validateTyped("land:Wooded", "ATTRIBUTE");
      actor.validateTyped("land:Use", "ROLE");
      actor.validateAttribution(patch, List.of("land:Use"));
      actor.validateAttribution(patch, List.of("not land:Wooded"));
      assertEquals(List.of("land:Use " + patch, "not land:Wooded " + patch), events);
      events.clear();
      Runnable validate = () -> {
        for (int i = 0; i < 2; i++) actor.validateAttribution(patch, List.of("land:Wooded"));
        actor.finishJointChecks();
      };
      if (staged == 0) {
        validate.run();
        actor.sealCatalog();
      } else {
        assertThrows(IllegalArgumentException.class, validate::run);
        if (batching) assertThrows(IllegalStateException.class, actor::sealCatalog);
      }
      assertEquals(batching ? List.of("stage", "build", "land:Wooded " + patch)
          : List.of("land:Wooded " + patch), events);
    }
  }

  @Test void candidateMustReplayEveryJointEvenWhenTheActorCanPredeclareIt() {
    var types = candidateInterfaces();
    boolean batching = types.size() == 2;
    var events = new ArrayList<String>();
    var joints = new java.util.IdentityHashMap<Observable, List<Concept>>();
    var observable = proxy(Observable.class, (o, m, args) -> {
      if (!m.getName().equals("builder")) throw new UnsupportedOperationException(m.getName());
      var traits = new ArrayList<Concept>();
      return proxy(Observable.Builder.class,
          (builder, action, values) -> switch (action.getName()) {
            case "withTrait" -> {
              for (var trait : (java.util.Collection<?>) values[0]) traits.add((Concept) trait);
              yield builder;
            }
            case "buildObservable" -> {
              events.add("build");
              var result = proxy(Observable.class, (j, op, ignored) -> false);
              joints.put(result, traits);
              yield result;
            }
            default -> throw new UnsupportedOperationException(action.getName());
          });
    });
    var host = (Reasoner) Proxy.newProxyInstance(Reasoner.class.getClassLoader(),
        types.toArray(Class<?>[]::new), (o, m, args) -> switch (m.getName()) {
      case "predeclareAttributions" -> {
        assertEquals(2, ((List<?>) args[0]).size());
        events.add("stage");
        yield 1;
      }
      case "resolveConcept" -> concept((String) args[0], SemanticType.ATTRIBUTE);
      case "resolveObservable" -> observable;
      case "serviceScope" -> null;
      case "satisfiable" -> true;
      case "directTraits" -> {
        var retained = joints.get(args[0]);
        // Simulate a builder dropping one trait from the second branch.
        yield joints.size() == 2 ? retained.subList(0, 1) : retained;
      }
      default -> throw new UnsupportedOperationException(m.getName());
    });
    var actor = new ReasonerPatternSemantics(host, "test.worldview");
    actor.beginJointChecks();
    var patch = "test:Patch";
    for (int i = 0; i < 2; i++)
      assertTrue(actor.validateAttribution(patch, List.of("test:A", "test:B")));
    assertEquals(batching ? List.of() : List.of("build"), events);
    var error = assertThrows(IllegalArgumentException.class, () -> {
      actor.validateAttribution(patch, List.of("test:A", "test:C"));
      actor.finishJointChecks();
    });
    assertTrue(error.getMessage().contains("Lost test:C"));
    if (batching) assertThrows(IllegalStateException.class, actor::sealCatalog);
    assertEquals(batching ? List.of("stage", "build", "build") : List.of("build", "build"),
        events);
  }

  @Test void eachPredicateInAMixedBranchQualifiesTheSamePatch() {
    var expressions = new ArrayList<String>();
    var traits = new ArrayList<Concept>();
    var roles = new ArrayList<Concept>();
    var joint = proxy(Observable.class, (o, m, args) -> switch (m.getName()) {
      case "is" -> false;
      default -> throw new UnsupportedOperationException(m.getName());
    });
    var builder = proxy(Observable.Builder.class, (o, m, args) -> switch (m.getName()) {
      case "withTrait" -> {
        assertTrue(traits.isEmpty(), "Traits must arrive together to avoid replacement");
        for (var predicate : (java.util.Collection<?>) args[0]) traits.add((Concept) predicate);
        yield o;
      }
      case "withRole" -> { roles.add((Concept) args[0]); yield o; }
      case "buildObservable" -> joint;
      default -> throw new UnsupportedOperationException(m.getName());
    });
    var delegate = reasoner(new AtomicLong(1));
    var host = proxy(Reasoner.class, (o, m, args) -> switch (m.getName()) {
      case "resolveConcept" -> concept((String) args[0], switch ((String) args[0]) {
        case "land:CoverPatch" -> SemanticType.SUBJECT;
        case "test:Role" -> SemanticType.ROLE;
        default -> SemanticType.ATTRIBUTE;
      });
      case "resolveObservable" -> {
        expressions.add((String) args[0]);
        yield proxy(Observable.class, (observable, method, parameters) -> switch (method.getName()) {
          case "builder" -> builder;
          default -> throw new UnsupportedOperationException(method.getName());
        });
      }
      case "directTraits" -> { assertSame(joint, args[0]); yield traits; }
      case "directRoles" -> { assertSame(joint, args[0]); yield roles; }
      default -> m.invoke(delegate, args);
    });
    var semantics = new ReasonerPatternSemantics(host, "test.worldview");
    var branch = List.of("land:IntertidalFlat", "land:TidalInundation",
        "not land:MangroveStand", "not land:ArableCultivation");
    assertTrue(semantics.validateAttribution("land:CoverPatch", branch));
    assertTrue(semantics.validateAttribution("land:CoverPatch", branch));
    assertEquals(List.of("land:CoverPatch"), expressions);
    assertEquals(branch, traits.stream().map(Concept::getUrn).toList());
    traits.clear();
    assertTrue(semantics.validateAttribution("land:CoverPatch", List.of("test:Role", "land:IntertidalFlat")));
    assertEquals(List.of("test:Role"), roles.stream().map(Concept::getUrn).toList());

    traits.clear();
    var dropsTrait = proxy(Reasoner.class, (o, m, args) ->
        m.getName().equals("directTraits") ? traits.subList(1, 4) : m.invoke(host, args));
    var lossy = new ReasonerPatternSemantics(dropsTrait, "test.worldview");
    var failure = assertThrows(IllegalArgumentException.class,
        () -> lossy.validateAttribution("land:CoverPatch", branch));
    assertTrue(failure.getMessage().contains("land:IntertidalFlat"));
  }

  @Test void areaFractionsUseOnlyDirectNamedUnitQualityDeclarations() {
    var revision = new AtomicLong(1);
    var delegate = reasoner(revision);
    var link = PatternSemantics.AREA_FRACTION_SUBSET_OF;
    var rock = Metadata.create(link, "land:BarrenFraction", "odo:unit", "1");
    var names = Map.of("land:RockFraction", rock,
        "land:BarrenFraction", Metadata.create(link, "land:Other", "odo:unit", "1"),
        "land:Other", Metadata.create("odo:unit", "1"),
        "land:WrongUnit", Metadata.create(link, "land:BarrenFraction", "odo:unit", "m"),
        "land:WrongKind", rock);
    var host = proxy(Reasoner.class, (o, m, args) -> switch (m.getName()) {
      case "resolveConcept" -> proxy(Concept.class, (c, method, parameters) -> {
        var name = "land:Alias".equals(args[0]) ? "land:RockFraction" : (String) args[0];
        return switch (method.getName()) {
          case "getUrn" -> name;
          case "is" -> !"land:WrongKind".equals(name) && parameters[0] == SemanticType.QUALITY;
          case "getMetadata" -> names.get(name);
          default -> throw new UnsupportedOperationException(method.getName());
        };
      });
      default -> m.invoke(delegate, args);
    });
    var semantics = new ReasonerPatternSemantics(host);
    assertTrue(semantics.isAreaFractionSubset("land:RockFraction", "land:BarrenFraction"));
    assertFalse(semantics.isAreaFractionSubset("land:BarrenFraction", "land:RockFraction"));
    assertFalse(semantics.isAreaFractionSubset("land:RockFraction", "land:Other"));
    assertFalse(semantics.isAreaFractionSubset("land:Alias", "land:BarrenFraction"));
    assertFalse(semantics.isAreaFractionSubset("land:WrongUnit", "land:BarrenFraction"));
    assertFalse(semantics.isAreaFractionSubset("land:WrongKind", "land:BarrenFraction"));
    revision.incrementAndGet();
    assertThrows(IllegalStateException.class,
        () -> semantics.isAreaFractionSubset("land:RockFraction", "land:BarrenFraction"));
  }

  @Test void comparisonChecksTheAdmittedQualityConceptAndDiagnosticOppositeOncePerView() {
    var qualityCalls = new AtomicLong();
    var negations = new AtomicLong();
    var host = proxy(Reasoner.class, (o, m, args) -> switch (m.getName()) {
      case "resolveObservable" -> proxy(Observable.class, (value, method, parameters) -> switch (method.getName()) {
        case "getUrn" -> args[0];
        case "is" -> parameters[0] == SemanticType.QUALITY;
        case "getArtifactType" -> org.integratedmodelling.klab.api.knowledge.Artifact.Type.NUMBER;
        default -> throw new UnsupportedOperationException(method.getName());
      });
      case "resolveConcept" -> {
        String name = (String) args[0];
        boolean use = name.equals("land:Industrial");
        if (!use) qualityCalls.incrementAndGet();
        yield proxy(Concept.class, (c, method, parameters) -> switch (method.getName()) {
          case "getUrn" -> name;
          case "is" -> use ? parameters[0] == SemanticType.ATTRIBUTE || parameters[0] == SemanticType.DENIABLE
              : parameters[0] == SemanticType.QUALITY;
          case "getMetadata" -> use ? Metadata.create(RuleSemantics.DIAGNOSTIC_USE, "true")
              : Metadata.create(PatternSemantics.AREA_FRACTION_SUBSET_OF, "land:Total", "odo:unit", "1");
          default -> throw new UnsupportedOperationException(method.getName());
        });
      }
      case "satisfiable" -> true;
      case "negated" -> {
        negations.incrementAndGet();
        yield concept("land:OtherUse", SemanticType.ATTRIBUTE);
      }
      default -> throw new UnsupportedOperationException(m.getName());
    });
    var actor = new ReasonerPatternSemantics(host, "imod");
    actor.validateTyped("land:Industrial", "ATTRIBUTE");
    actor.validateObservable("land:Partial");
    actor.validateObservable("land:Total");
    actor.sealCatalog();
    var view = actor.comparisonView();
    for (int i = 0; i < 2; i++) {
      assertTrue(view.isAreaFractionSubset("land:Partial", "land:Total"));
      assertTrue(view.isDiagnosticFinding("land:Industrial"));
    }
    assertEquals(2, qualityCalls.get());
    assertEquals(1, negations.get());
    // Unadmitted expressions and validating an actual denial must still be checked every time.
    for (int i = 0; i < 2; i++) {
      assertTrue(view.isAreaFractionSubset("land:Unadmitted", "land:Total"));
      assertNotNull(view.negatedAttribute("land:Industrial"));
    }
    assertEquals(4, qualityCalls.get());
    assertEquals(3, negations.get());
  }

  @Test void contextualAttributionUsesResolvedConceptsAndRejectsAbstractOrStaleBearers() {
    var revision = new AtomicLong(1);
    var delegate = reasoner(revision);
    var seen = new java.util.ArrayList<String>();
    var host = proxy(Reasoner.class, (o, m, args) -> switch (m.getName()) {
      case "resolveConcept" -> proxy(Concept.class, (c, method, parameters) -> switch (method.getName()) {
        case "getUrn" -> args[0];
        case "isAbstract" -> "test:Abstract".equals(args[0]);
        case "is" -> false;
        default -> throw new UnsupportedOperationException(method.getName());
      });
      case "entailsAttributedPredicate" -> {
        for (var argument : args) seen.add(((Concept) argument).getUrn());
        yield true;
      }
      default -> m.invoke(delegate, args);
    });
    var semantics = new ReasonerPatternSemantics(host);
    assertTrue(semantics.isConcreteBearer("test:Patch"));
    assertFalse(semantics.isConcreteBearer("test:Abstract"));
    assertTrue(semantics.impliesAttributedPredicate("test:Given", "test:Inferred", "test:Patch"));
    assertFalse(semantics.impliesAttributedPredicate("test:Given", "test:Inferred", "test:Abstract"));
    assertEquals(java.util.List.of("test:Given", "test:Inferred", "test:Patch"), seen);
    revision.incrementAndGet();
    assertThrows(IllegalStateException.class,
        () -> semantics.impliesAttributedPredicate("test:Given", "test:Inferred", "test:Patch"));
  }

  @Test void typedValidationBuildsCombinedAttributionUnitsAndRelationshipEndpoints() {
    var revision = new AtomicLong(1);
    var seen = new java.util.ArrayList<String>();
    var capabilities = proxy(Reasoner.Capabilities.class,(o,m,a)->switch(m.getName()) {
      case "getWorldviewUrn" -> "test.worldview"; case "getWorldviewId" -> "loaded-1";
      case "getKnowledgeRevision" -> revision.get(); case "isConsistent" -> true;
      default -> throw new UnsupportedOperationException(m.getName());
    });
    var concepts = Map.of("test:Soil",concept("test:Soil",SemanticType.SUBJECT),
        "test:Acid",concept("test:Acid",SemanticType.ATTRIBUTE),
        "test:Linked",concept("test:Linked",SemanticType.RELATIONSHIP));
    var unit = proxy(org.integratedmodelling.klab.api.data.mediation.Unit.class,(o,m,a)->m.getName().equals("isCompatible"));
    var numeric = proxy(org.integratedmodelling.klab.api.knowledge.Observable.class,(o,m,a)->switch(m.getName()) {
      case "getUrn" -> "test:PH";
      case "is" -> a[0] == SemanticType.QUALITY;
      case "getArtifactType" -> org.integratedmodelling.klab.api.knowledge.Artifact.Type.NUMBER;
      case "getUnit" -> unit;
      case "builder" -> proxy(org.integratedmodelling.klab.api.knowledge.Observable.Builder.class,
          (builder, call, arguments) -> switch (call.getName()) {
            case "withUnit" -> {
              String definition = ((org.integratedmodelling.klab.api.data.mediation.impl.UnitImpl)
                  arguments[0]).getDefinition();
              seen.add(definition);
              if ("bad".equals(definition)) throw new IllegalArgumentException("Invalid unit");
              yield builder;
            }
            case "buildObservable" -> o;
            default -> throw new UnsupportedOperationException(call.getName());
          });
      default -> throw new UnsupportedOperationException(m.getName());
    });
    var reasoner = proxy(Reasoner.class,(o,m,a)->switch(m.getName()) {
      case "serviceScope" -> null; case "capabilities" -> capabilities;
      case "resolveConcept" -> concepts.get(a[0]); case "satisfiable" -> true;
      case "resolveObservable" -> { seen.add((String)a[0]); yield ((String)a[0]).contains("bad") ? null : numeric; }
      default -> throw new UnsupportedOperationException(m.getName());
    });
    var s = new ReasonerPatternSemantics(reasoner);
    assertEquals("test:Soil",s.validateTyped("test:Soil","SUBSTANTIAL"));
    assertThrows(IllegalArgumentException.class,()->s.validateTyped("test:Acid","IDENTITY"));
    assertTrue(s.validateAttribution("test:Soil",java.util.List.of("test:Acid")));
    assertTrue(s.validateObservableBinding("test:PH","test:Soil","1"));
    assertTrue(s.validateRelationship("test:Linked","test:Soil","test:Soil"));
    assertEquals(java.util.List.of("test:Acid test:Soil","(test:PH) of test:Soil","1","test:Linked linking test:Soil to test:Soil"),seen);
    assertThrows(IllegalArgumentException.class,()->s.validateObservableBinding("test:PH","test:Soil","bad"));
    revision.incrementAndGet();
    assertThrows(IllegalStateException.class,()->s.validateObservable("test:PH"));

    seen.clear();
    var admission = new ReasonerPatternSemantics(reasoner, "test.worldview");
    for (int i = 0; i < 2; i++) {
      assertEquals("test:PH", admission.validateObservable("test:PH"));
      assertTrue(admission.validateAttribution("test:Soil", java.util.List.of("test:Acid")));
      assertTrue(admission.validateObservableBinding("test:PH", "test:Soil", "1"));
    }
    assertEquals(java.util.List.of("test:PH", "test:Acid test:Soil", "(test:PH) of test:Soil", "1"), seen);
    assertThrows(IllegalArgumentException.class,
        () -> admission.validateObservableBinding("test:PH", "test:Soil", "bad"));
    admission.sealCatalog();
    seen.clear();
    assertTrue(admission.validateObservableBinding("test:PH", "test:Soil", "1"));
    assertEquals(java.util.List.of("(test:PH) of test:Soil", "1"), seen);
  }
}
