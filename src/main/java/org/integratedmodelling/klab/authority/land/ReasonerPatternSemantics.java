package org.integratedmodelling.klab.authority.land;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReferenceArray;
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
  private AdmissionChecks admission;
  private ComparisonChecks comparisons;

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
            System.Logger.Level.DEBUG, "Staged {0} of {1} joint attributions", staged, builders.size());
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
    admission = null;
  }

  /**
   * A dashboard sweep repeatedly asks the same concept questions in thousands of rule
   * comparisons. Memoize only the sealed actor's admitted vocabulary, in a view owned by
   * its audit revision. User edits cannot grow the tables or survive actor replacement.
   */
  ReasonerPatternSemantics comparisonView() {
    if (!actorOwned() || admission != null) return this;
    var view = new ReasonerPatternSemantics(reasoner, worldview);
    view.admission = null;
    view.catalogConcepts = catalogConcepts;
    view.comparisons = new ComparisonChecks(catalogConcepts);
    return view;
  }

  private static final class ComparisonChecks {
    final Map<String,Integer> indices = new HashMap<>();
    final AtomicReferenceArray<Relation> relations;
    final AtomicReferenceArray<Boolean> habitatImplications;

    ComparisonChecks(Map<String,Concept> admitted) {
      // At most two 512 x 512 reference arrays. Further concepts use normal resolution.
      admitted.keySet().stream().sorted().limit(512).forEach(name -> indices.put(name, indices.size()));
      int cells = indices.size() * indices.size();
      relations = new AtomicReferenceArray<>(cells);
      habitatImplications = new AtomicReferenceArray<>(cells);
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
    if (index >= 0) {
      var known = comparisons.relations.get(index);
      if (known != null) return known;
    }
    var a = resolve(left);
    var b = resolve(right);
    boolean ab = reasoner.is(a, b), ba = reasoner.is(b, a);
    var result = ab && ba
        ? Relation.EQUIVALENT
        : ab ? Relation.NARROWER : ba ? Relation.BROADER : Relation.UNKNOWN;
    if (index >= 0) comparisons.relations.set(index, result);
    return result;
  }

  @Override
  public boolean isConcreteBearer(String bearer) {
    return bearer != null && !resolve(bearer).isAbstract();
  }

  @Override
  public boolean impliesAttributedPredicate(String asserted, String required, String bearer) {
    // Implications are bearer-specific. Never reuse habitat evidence on another patch.
    int index = comparisons != null && "ecology:HabitatPatch".equals(bearer) && catalogConcepts.containsKey(bearer)
        ? comparisons.pair(asserted, required) : -1;
    if (index >= 0) {
      var known = comparisons.habitatImplications.get(index);
      if (known != null) return known;
    }
    var concrete = resolve(bearer);
    boolean result = !concrete.isAbstract()
        && reasoner.entailsAttributedPredicate(resolve(asserted), resolve(required), concrete);
    if (index >= 0) comparisons.habitatImplications.set(index, result);
    return result;
  }

  @Override
  public int refinementDistance(String narrower, String broader) {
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
    var source = resolve(subset);
    if (!subset.equals(source.getUrn()) || !source.is(SemanticType.QUALITY)
        || !superset.equals(source.getMetadata().get(AREA_FRACTION_SUBSET_OF))
        || !"1".equals(source.getMetadata().get("odo:unit"))) return false;
    var target = resolve(superset);
    return superset.equals(target.getUrn()) && target.is(SemanticType.QUALITY)
        && "1".equals(target.getMetadata().get("odo:unit"));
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
    return negative == null || !reasoner.satisfiable(negative) ? null : negative.getUrn();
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
      var observable = reasoner.resolveObservable(predicates.getFirst() + " " + bearer);
      if (observable == null || !reasoner.satisfiable(observable))
        throw new IllegalArgumentException("Inconsistent participant attribution on " + bearer);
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
