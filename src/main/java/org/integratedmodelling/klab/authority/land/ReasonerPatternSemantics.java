package org.integratedmodelling.klab.authority.land;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.Supplier;
import org.integratedmodelling.klab.api.data.mediation.impl.UnitImpl;
import org.integratedmodelling.klab.api.knowledge.Concept;
import org.integratedmodelling.klab.api.knowledge.Observable;
import org.integratedmodelling.klab.api.knowledge.SemanticType;
import org.integratedmodelling.klab.api.services.Reasoner;

/** Adapter to a loaded Reasoner, including worldview and knowledge-revision guards. */
public final class ReasonerPatternSemantics implements RuleSemantics {
  private final Reasoner reasoner;
  private final String worldview;
  private final String worldviewId;
  private final long revision;
  private Map<String, Concept> catalogConcepts = Map.of();
  private Set<String> catalogObservables = Set.of();
  private AdmissionChecks admission;
  private ComparisonChecks comparisons;
  private boolean background;

  private record Attribution(String bearer, List<String> predicates) {}

  private record ObservableBinding(String observable, String bearer, String unit) {}

  private record Joint(String bearer, Observable.Builder builder, List<Concept> required,
                       boolean withRoles) {}

  // Older Reasoners lack the optional API. Look up only that interface, never a method
  // on a provider implementation. Both paths must build and check every distinct joint.
  private static final Method PREDECLARE = predeclaration();

  private static Method predeclaration() {
    try {
      return Class.forName("org.integratedmodelling.klab.api.knowledge.AttributionPredeclaration",
          false, Observable.class.getClassLoader()).getMethod("predeclareAttributions", List.class);
    } catch (ClassNotFoundException | NoSuchMethodException unavailable) {
      return null;
    }
  }

  /** Reuse semantic checks within one admission to a compiled worldview. */
  private static final class AdmissionChecks {
    final Map<String, String> observables = new HashMap<>();
    final Map<ObservableBinding, Boolean> bindings = new HashMap<>();
    final Map<Attribution, Boolean> attributions = new HashMap<>();
    final HashSet<String> denials = new HashSet<>();
    List<Joint> pending;
  }

  /** The host owns the actor and replaces its bridge proofs after each ontology compilation. */
  ReasonerPatternSemantics(Reasoner reasoner, String worldview) {
    this.reasoner = Objects.requireNonNull(reasoner);
    this.worldview = Objects.requireNonNull(worldview);
    this.worldviewId = null;
    this.revision = -1;
    catalogConcepts = new HashMap<>();
    admission = new AdmissionChecks();
  }

  boolean actorOwned() { return worldviewId == null; }

  /** Called only on a private candidate, before any bridge or hierarchy proof is usable. */
  void beginJointChecks() {
    if (admission != null && PREDECLARE != null && PREDECLARE.getDeclaringClass().isInstance(reasoner))
      admission.pending = new ArrayList<>();
  }

  void finishJointChecks() {
    if (admission == null || admission.pending == null) return;
    if (!admission.pending.isEmpty()) {
      try {
        // The host can unwrap the local transport strategies while keeping the original
        // builders intact. The hint is never a proof, even if all branches were staged.
        var builders = admission.pending.stream().map(Joint::builder).toList();
        var staged = PREDECLARE.invoke(reasoner, builders);
        System.getLogger(ReasonerPatternSemantics.class.getName()).log(
            System.Logger.Level.DEBUG, "Staged {0} of {1} attributions", staged, builders.size());
      } catch (ReflectiveOperationException error) {
        throw new IllegalStateException("Cannot stage joint attributions",
            error instanceof InvocationTargetException ? error.getCause() : error);
      }
    }
    admission.pending.forEach(this::checkJoint);
    admission.pending = null;
  }

  /** Only catalog references validated during this actor's admission occupy the persistent map. */
  void sealCatalog() {
    if (admission.pending != null) throw new IllegalStateException("Unvalidated catalog attributions");
    catalogConcepts = Map.copyOf(catalogConcepts);
    catalogObservables = Set.copyOf(admission.observables.keySet());
    admission = null;
  }

  /**
   * A dashboard sweep repeatedly asks the same concept questions in thousands of rule
   * comparisons. Memoize only the sealed actor's admitted vocabulary, in a view owned by
   * its audit revision. User edits cannot grow the tables or survive actor replacement.
   */
  ReasonerPatternSemantics comparisonView() {
    if (!actorOwned() || admission != null || isComparisonView()) return this;
    return view(new ComparisonChecks(catalogConcepts), false);
  }

  ReasonerPatternSemantics warmupView() {
    if (!isComparisonView()) throw new IllegalStateException("Warm-up requires a sealed comparison view");
    return view(comparisons, true);
  }

  private ReasonerPatternSemantics view(ComparisonChecks tables, boolean background) {
    var view = new ReasonerPatternSemantics(reasoner, worldview);
    view.admission = null;
    view.catalogConcepts = catalogConcepts;
    view.catalogObservables = catalogObservables;
    view.comparisons = tables;
    view.background = background;
    return view;
  }

  boolean isComparisonView() { return comparisons != null; }

  AuditStore auditStore() {
    return isComparisonView() ? AuditStore.open(reasoner, worldview) : null;
  }

  private static final class ComparisonChecks {
    final Map<String,Integer> indices = new HashMap<>();
    final AtomicReferenceArray<Relation> relations;
    final AtomicReferenceArray<Integer> distances;
    final AtomicReferenceArray<Boolean> habitatImplications;
    final AtomicReferenceArray<Boolean> coverImplications;
    final AtomicReferenceArray<Boolean> diagnosticUses;
    final Map<String,Concept> qualities = new ConcurrentHashMap<>();

    ComparisonChecks(Map<String,Concept> admitted) {
      // Only allocate implication tables for admitted bearers. Unknown references use normal resolution.
      admitted.keySet().stream().sorted().limit(512).forEach(name -> indices.put(name, indices.size()));
      // Complete-cover comparisons also test this fixed vocabulary root even when
      // no catalog names it directly. Resolve it on demand, exactly as before.
      indices.putIfAbsent("land:SurfaceComponent", indices.size());
      int cells = indices.size() * indices.size();
      relations = new AtomicReferenceArray<>(cells);
      distances = new AtomicReferenceArray<>(cells);
      diagnosticUses = new AtomicReferenceArray<>(indices.size());
      habitatImplications = admitted.containsKey("ecology:HabitatPatch") ? new AtomicReferenceArray<>(cells) : null;
      coverImplications = admitted.containsKey("land:CoverPatch") ? new AtomicReferenceArray<>(cells) : null;
    }

    // Hits avoid locks. On a cold page, concurrent readers share the first successful
    // query for each entry. Exceptions are never cached as negative decisions.
    static <T> T lookup(boolean background, AtomicReferenceArray<T> table, int index, Supplier<T> query) {
      T known = table.get(index);
      if (known != null) return known;
      // Do not hold a table monitor across speculative Reasoner work. A foreground
      // comparison can finish independently and publish the same answer first.
      if (background) {
        table.compareAndSet(index, null, query.get());
        return table.get(index);
      }
      synchronized (table) {
        known = table.get(index);
        if (known == null) {
          known = query.get();
          table.set(index, known);
        }
        return known;
      }
    }

    int pair(String left, String right) {
      var a = indices.get(left);
      var b = indices.get(right);
      return a == null || b == null ? -1 : a * indices.size() + b;
    }
  }

  public ReasonerPatternSemantics(Reasoner reasoner) {
    this.reasoner = Objects.requireNonNull(reasoner);
    var capabilities = reasoner.capabilities(reasoner.serviceScope());
    worldview = capabilities.getWorldviewUrn();
    worldviewId = capabilities.getWorldviewId();
    revision = capabilities.getKnowledgeRevision();
    if (worldview == null || worldviewId == null || !capabilities.isConsistent())
      throw new IllegalArgumentException("A consistent loaded worldview is required");
  }

  @Override
  public String worldview() {
    return worldview;
  }

  private void checkRevision() {
    if (actorOwned()) return;
    var capabilities = reasoner.capabilities(reasoner.serviceScope());
    if (!worldview.equals(capabilities.getWorldviewUrn())
        || !worldviewId.equals(capabilities.getWorldviewId())
        || revision != capabilities.getKnowledgeRevision()
        || !capabilities.isConsistent())
      throw new IllegalStateException("Worldview changed; release and reconfigure LAND bridges");
  }

  private Concept resolve(String reference) {
    checkRevision();
    var known = catalogConcepts.get(reference);
    if (known != null) return known;
    var concept = reasoner.resolveConcept(reference);
    if (concept == null || concept.is(SemanticType.NOTHING) || !reasoner.satisfiable(concept))
      throw new IllegalArgumentException("Unresolved or unsatisfiable concept: " + reference);
    if (admission != null) catalogConcepts.put(reference, concept);
    return concept;
  }

  @Override
  public String validate(String reference, Role role) {
    var concept = resolve(reference);
    if (!concept.is(
        role == Role.CONFIGURATION ? SemanticType.CONFIGURATION : SemanticType.IDENTITY))
      throw new IllegalArgumentException("Expected " + role + ": " + reference);
    return concept.getUrn();
  }

  @Override
  public Relation relate(String left, String right) {
    int index = comparisons == null ? -1 : comparisons.pair(left, right);
    if (index < 0) return relation(left, right);
    return ComparisonChecks.lookup(background, comparisons.relations, index, () -> {
      // This operation already asks both directions of is(). Keep both answers.
      var result = relation(left, right);
      comparisons.relations.set(comparisons.pair(right, left), switch (result) {
        case NARROWER -> Relation.BROADER;
        case BROADER -> Relation.NARROWER;
        default -> result;
      });
      return result;
    });
  }

  private Relation relation(String left, String right) {
    var a = resolve(left);
    var b = resolve(right);
    boolean ab = reasoner.is(a, b), ba = reasoner.is(b, a);
    return ab && ba
        ? Relation.EQUIVALENT
        : ab ? Relation.NARROWER : ba ? Relation.BROADER : Relation.UNKNOWN;
  }

  @Override
  public boolean isConcreteBearer(String bearer) {
    return bearer != null && !resolve(bearer).isAbstract();
  }

  @Override
  public boolean impliesAttributedPredicate(String asserted, String required, String bearer) {
    var table = comparisons == null ? null
        : "ecology:HabitatPatch".equals(bearer) ? comparisons.habitatImplications
        : "land:CoverPatch".equals(bearer) ? comparisons.coverImplications : null;
    int index = table == null ? -1 : comparisons.pair(asserted, required);
    return index < 0 ? implies(asserted, required, bearer)
        : ComparisonChecks.lookup(background, table, index, () -> implies(asserted, required, bearer));
  }

  private boolean implies(String asserted, String required, String bearer) {
    var concrete = resolve(bearer);
    return !concrete.isAbstract()
        && reasoner.entailsAttributedPredicate(resolve(asserted), resolve(required), concrete);
  }

  @Override
  public int refinementDistance(String narrower, String broader) {
    int index = comparisons == null ? -1 : comparisons.pair(narrower, broader);
    return index < 0 ? distance(narrower, broader)
        : ComparisonChecks.lookup(background, comparisons.distances, index, () -> distance(narrower, broader));
  }

  private int distance(String narrower, String broader) {
    return Math.clamp(reasoner.assertedDistance(resolve(narrower), resolve(broader)), 1, 100);
  }

  @Override
  public boolean sameUnaryArgumentContract(String left, String right) {
    var contract = resolve(left).getMetadata().get(UNARY_ARGUMENT_CONTRACT);
    return contract instanceof String signature && !signature.isBlank()
        && signature.equals(resolve(right).getMetadata().get(UNARY_ARGUMENT_CONTRACT));
  }

  @Override
  public boolean isAreaFractionSubset(String subset, String superset) {
    if (subset.equals(superset)) return false;
    var source = quality(subset);
    if (!subset.equals(source.getUrn()) || !source.is(SemanticType.QUALITY)
        || !superset.equals(source.getMetadata().get(AREA_FRACTION_SUBSET_OF))
        || !"1".equals(source.getMetadata().get("odo:unit"))) return false;
    var target = quality(superset);
    return superset.equals(target.getUrn()) && target.is(SemanticType.QUALITY)
        && "1".equals(target.getMetadata().get("odo:unit"));
  }

  private Concept quality(String name) {
    // Numeric observations are admitted through resolveObservable, not resolveConcept.
    // Check the latter independently once for each admitted fraction used in comparisons.
    if (comparisons == null || !catalogObservables.contains(name)) return resolve(name);
    if (!background) return comparisons.qualities.computeIfAbsent(name, this::resolve);
    var known = comparisons.qualities.get(name);
    if (known == null) comparisons.qualities.putIfAbsent(name, resolve(name));
    return comparisons.qualities.get(name);
  }

  @Override
  public boolean isArealCoverage(String configuration) {
    return RuleSemantics.super.isArealCoverage(configuration)
        || AREAL_MATERIAL_CONTRACT.equals(resolve(configuration).getMetadata().get(UNARY_ARGUMENT_CONTRACT));
  }

  @Override
  public String validateTyped(String reference, String type) {
    PatternRule.reference(reference);
    var concept = resolve(reference);
    boolean valid =
        "SUBSTANTIAL".equals(type)
            ? concept.is(SemanticType.SUBJECT)
                || concept.is(SemanticType.AGENT)
                || concept.is(SemanticType.EVENT)
                || concept.is(SemanticType.PROCESS)
                || concept.is(SemanticType.CONFIGURATION)
                || concept.is(SemanticType.RELATIONSHIP)
            : concept.is(SemanticType.valueOf(type));
    if (!valid) throw new IllegalArgumentException("Expected " + type + ": " + reference);
    return concept.getUrn();
  }

  @Override
  public String validateObservable(String expression) {
    PatternRule.text(expression);
    checkRevision();
    return admission == null ? requireNumericObservable(expression)
        : admission.observables.computeIfAbsent(expression, this::requireNumericObservable);
  }

  private String requireNumericObservable(String expression) {
    var observable = reasoner.resolveObservable(expression);
    if (observable == null
        || !observable.is(SemanticType.QUALITY)
        || observable.getArtifactType() == null
        || !observable.getArtifactType().isNumeric()
        || !reasoner.satisfiable(observable))
      throw new IllegalArgumentException(
          "Expected a satisfiable numeric quality observable: " + expression);
    return observable.getUrn();
  }

  @Override
  public boolean isDiagnosticUse(String predicate) {
    var index = comparisons == null ? null : comparisons.indices.get(predicate);
    return index == null ? diagnosticUse(predicate)
        : ComparisonChecks.lookup(background, comparisons.diagnosticUses, index, () -> diagnosticUse(predicate));
  }

  private boolean diagnosticUse(String predicate) {
    var concept = resolve(predicate);
    return predicate.equals(concept.getUrn()) && concept.is(SemanticType.ATTRIBUTE)
        && "true".equals(concept.getMetadata().get(DIAGNOSTIC_USE))
        && negatedAttribute(predicate) != null;
  }

  @Override
  public boolean isDiagnosticFinding(String predicate) {
    var concept = resolve(predicate);
    return predicate.equals(concept.getUrn()) && concept.is(SemanticType.ATTRIBUTE)
        && ("true".equals(concept.getMetadata().get(DIAGNOSTIC_FINDING)) || isDiagnosticUse(predicate));
  }

  /** Editor hint only. Actual negation and satisfiability are checked on the chosen rule. */
  boolean deniable(String attribute) {
    return resolve(attribute).is(SemanticType.DENIABLE);
  }

  @Override
  public String negatedAttribute(String attribute) {
    var concept = resolve(attribute);
    if (!concept.is(SemanticType.DENIABLE)) return null;
    var negative = reasoner.negated(concept);
    if (negative == null || !reasoner.satisfiable(negative)) return null;
    if (admission != null) admission.denials.add(negative.getUrn());
    return negative.getUrn();
  }

  @Override
  public boolean validateAttribution(String bearer, List<String> predicates) {
    resolve(bearer);
    if (predicates.isEmpty()) return true;
    var branch = new Attribution(bearer, List.copyOf(predicates));
    return admission == null ? requireAttribution(branch)
        : admission.attributions.computeIfAbsent(branch, this::requireAttribution);
  }

  private boolean requireAttribution(Attribution branch) {
    var bearer = branch.bearer();
    var predicates = branch.predicates();
    if (predicates.size() == 1) {
      if (!stageSingleton(bearer, predicates.getFirst()))
        checkSingleton(bearer, predicates.getFirst());
      return true;
    }

    // Parsing several names followed by a denial can attach the first attributes to
    // another attribute. Build one joint observable directly on the participant.
    var base = reasoner.resolveObservable(bearer);
    if (base == null) throw new IllegalArgumentException("Invalid participant: " + bearer);
    var builder = base.builder(reasoner.serviceScope());
    var required = predicates.stream().map(this::resolve).toList();
    // Adding traits individually can replace a preceding member of the same
    // family. Submit the full conjunction together, including denied attributes.
    var traits = required.stream().filter(p -> !p.is(SemanticType.ROLE)).toList();
    if (!traits.isEmpty()) builder.withTrait(traits);
    for (var predicate : required)
      if (predicate.is(SemanticType.ROLE)) builder.withRole(predicate);
    var prepared = new Joint(bearer, builder, required, traits.size() < required.size());
    if (admission != null && admission.pending != null) admission.pending.add(prepared);
    else checkJoint(prepared);
    return true;
  }

  /** Queue a hint only for a named subject and a positive, already validated catalog trait. */
  private boolean stageSingleton(String bearer, String predicate) {
    if (admission == null || admission.pending == null || admission.denials.contains(predicate))
      return false;
    var head = catalogConcepts.get(bearer);
    var trait = catalogConcepts.get(predicate);
    if (head == null || trait == null || !head.is(SemanticType.SUBJECT)
        || !bearer.equals(head.getUrn()) || !predicate.equals(trait.getUrn())
        || trait.is(SemanticType.ROLE) || trait.is(SemanticType.AUTHORITY_IDENTITY)
        || !(trait.is(SemanticType.ATTRIBUTE) || trait.is(SemanticType.REALM)
            || trait.is(SemanticType.IDENTITY))) return false;
    try {
      var base = reasoner.resolveObservable(bearer);
      if (base == null) return false;
      var builder = base.builder(reasoner.serviceScope());
      if (builder == null) return false;
      var required = List.of(trait);
      builder.withTrait(required);
      admission.pending.add(new Joint(bearer, builder, required, false));
      return true;
    } catch (UnsupportedOperationException unsupported) {
      // Some transports only provide textual resolution for this bearer.
      return false;
    }
  }

  private void checkSingleton(String bearer, String predicate) {
    var observable = reasoner.resolveObservable(predicate + " " + bearer);
    if (observable == null || !reasoner.satisfiable(observable))
      throw new IllegalArgumentException("Inconsistent participant attribution on " + bearer);
  }

  private void checkJoint(Joint prepared) {
    var bearer = prepared.bearer();
    var joint = prepared.builder().buildObservable();
    if (joint == null || joint.is(SemanticType.NOTHING) || !reasoner.satisfiable(joint))
      throw new IllegalArgumentException("Inconsistent participant attribution on " + bearer);

    // A builder may replace a trait from the same lexical family. A rule requires
    // every assertion in the branch, even if a reduced observable is satisfiable.
    var retained = new HashSet<String>();
    reasoner.directTraits(joint).forEach(t -> retained.add(t.getUrn()));
    if (prepared.withRoles())
      reasoner.directRoles(joint).forEach(r -> retained.add(r.getUrn()));
    for (var predicate : prepared.required())
      if (!retained.contains(predicate.getUrn()))
        throw new IllegalArgumentException("Lost " + predicate.getUrn() + " in attribution on " + bearer);
    // The predeclaration contract requires replaying the builder. Keep the singleton's
    // independent text/grammar check too, including when the host declined the hint.
    if (prepared.required().size() == 1)
      checkSingleton(bearer, prepared.required().getFirst().getUrn());
  }

  @Override
  public boolean validateObservableBinding(String observable, String bearer, String unit) {
    resolve(bearer);
    if (admission != null) {
      return admission.bindings.computeIfAbsent(new ObservableBinding(observable, bearer, unit),
          key -> checkObservableBinding(key.observable(), key.bearer(), key.unit()));
    }
    return checkObservableBinding(observable, bearer, unit);
  }

  private boolean checkObservableBinding(String observable, String bearer, String unit) {
    // The observable grammar accepts named unit elements. Dimensionless "1" and reciprocal
    // area are valid measurement units and must go through the typed builder instead.
    var base = reasoner.resolveObservable("(" + observable + ") of " + bearer);
    if (base == null || !base.is(SemanticType.QUALITY) || !reasoner.satisfiable(base))
      throw new IllegalArgumentException("Invalid observable/bearer binding: " + observable);
    var bound = base.builder(reasoner.serviceScope()).withUnit(new UnitImpl(unit)).buildObservable();
    if (bound == null
        || !bound.is(SemanticType.QUALITY)
        || bound.getArtifactType() == null
        || !bound.getArtifactType().isNumeric()
        || !reasoner.satisfiable(bound)
        || bound.getUnit() == null)
      throw new IllegalArgumentException("Invalid observable/bearer/unit binding: " + observable);
    var expected = base.getUnit();
    if (expected == null) {
      var quality = reasoner.resolveObservable(observable);
      if (quality == null) return false;
      var declared = quality.asConcept().getMetadata().get("odo:unit");
      if (!(declared instanceof String nativeUnit) || nativeUnit.isBlank()) return false;
      expected = new UnitImpl(nativeUnit);
    }
    if (expected == null || !expected.isCompatible(bound.getUnit()))
      throw new IllegalArgumentException("Incompatible unit " + unit + " for " + observable);
    return true;
  }

  @Override
  public boolean validateRelationship(String relation, String source, String target) {
    resolve(relation);
    resolve(source);
    resolve(target);
    var bound = reasoner.resolveObservable(relation + " linking " + source + " to " + target);
    if (bound == null || !reasoner.satisfiable(bound))
      throw new IllegalArgumentException("Invalid relationship endpoints");
    return true;
  }
}
