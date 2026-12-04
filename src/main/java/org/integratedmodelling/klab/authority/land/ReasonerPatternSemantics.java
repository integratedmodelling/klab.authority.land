package org.integratedmodelling.klab.authority.land;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.integratedmodelling.klab.api.data.mediation.impl.UnitImpl;
import org.integratedmodelling.klab.api.knowledge.Concept;
import org.integratedmodelling.klab.api.knowledge.SemanticType;
import org.integratedmodelling.klab.api.services.Reasoner;

/** Adapter to a loaded Reasoner, including worldview and knowledge-revision guards. */
public final class ReasonerPatternSemantics implements RuleSemantics {
  private final Reasoner reasoner;
  private final String worldview;
  private final String worldviewId;
  private final long revision;
  private Map<String, Concept> catalogConcepts = Map.of();
  private boolean collectingCatalog;

  /** The host owns the actor and replaces its bridge proofs after each ontology compilation. */
  ReasonerPatternSemantics(Reasoner reasoner, String worldview) {
    this.reasoner = Objects.requireNonNull(reasoner);
    this.worldview = Objects.requireNonNull(worldview);
    this.worldviewId = null;
    this.revision = -1;
    catalogConcepts = new HashMap<>();
    collectingCatalog = true;
  }

  boolean actorOwned() { return worldviewId == null; }

  /** Only catalog references validated during this actor's admission occupy the persistent map. */
  void sealCatalog() {
    catalogConcepts = Map.copyOf(catalogConcepts);
    collectingCatalog = false;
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
    if (collectingCatalog) catalogConcepts.put(reference, concept);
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
    var a = resolve(left);
    var b = resolve(right);
    boolean ab = reasoner.is(a, b), ba = reasoner.is(b, a);
    return ab && ba
        ? Relation.EQUIVALENT
        : ab ? Relation.NARROWER : ba ? Relation.BROADER : Relation.UNKNOWN;
  }

  @Override
  public boolean impliesAttributedPredicate(String asserted, String required, String bearer) {
    var concrete = resolve(bearer);
    return !concrete.isAbstract()
        && reasoner.entailsAttributedPredicate(resolve(asserted), resolve(required), concrete);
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
    // Reuse the revision guard even when resolving a complete observable expression.
    checkRevision();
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
  public String negatedAttribute(String attribute) {
    var concept = resolve(attribute);
    if (!concept.is(SemanticType.DENIABLE)) return null;
    var negative = reasoner.negated(concept);
    return negative == null || !reasoner.satisfiable(negative) ? null : negative.getUrn();
  }

  @Override
  public boolean validateAttribution(String bearer, java.util.List<String> predicates) {
    resolve(bearer);
    if (predicates.isEmpty()) return true;
    var observable = reasoner.resolveObservable(String.join(" ", predicates) + " " + bearer);
    if (observable == null || !reasoner.satisfiable(observable))
      throw new IllegalArgumentException("Inconsistent participant attribution on " + bearer);
    return true;
  }

  @Override
  public boolean validateObservableBinding(String observable, String bearer, String unit) {
    resolve(bearer);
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
