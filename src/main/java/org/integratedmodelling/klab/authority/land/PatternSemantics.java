package org.integratedmodelling.klab.authority.land;

/** Host-supplied, worldview-scoped semantic access. Implementations must be thread safe. */
public interface PatternSemantics {
  String UNARY_ARGUMENT_CONTRACT = "land:unaryArgumentContract";
  String AREAL_MATERIAL_CONTRACT = "urn:land:arguments:areal-material:1";
  String AREA_FRACTION_SUBSET_OF = "land:areaFractionSubsetOf";
  enum Role {
    CONFIGURATION,
    IDENTITY
  }

  enum Relation {
    EQUIVALENT,
    NARROWER,
    BROADER,
    UNKNOWN
  }

  String worldview();

  /**
   * Resolve, verify satisfiability and role, and return a parseable canonical reference. Must
   * reject unresolved references, wrong roles and stale worldview contexts. This validates
   * individual concepts, not the inherency/bearer of the whole expression.
   */
  String validate(String reference, Role role);

  /** Proven semantic relation; unrelated names do not imply disjoint patterns. */
  default Relation relate(String left, String right) {
    return left.equals(right) ? Relation.EQUIVALENT : Relation.UNKNOWN;
  }

  /**
   * Prove a positive worldview implication on the same concrete bearer. This does not imply
   * global predicate subsumption and does not change observation or role state.
   */
  default boolean impliesAttributedPredicate(String asserted, String required, String bearer) {
    return false;
  }

  /** Cost for an already proven strict refinement. A non-asserted proof has unit cost. */
  default int refinementDistance(String narrower, String broader) {
    return 1;
  }

  /** Both functors explicitly promise the same positive material slot under specialization. */
  default boolean sameUnaryArgumentContract(String left, String right) {
    return false;
  }

  /**
   * Direct declaration that the first fraction's numerator is contained in the second's on
   * the same patch. Only an aligned lower bound can follow from this declaration.
   */
  default boolean isAreaFractionSubset(String subset, String superset) {
    return false;
  }

  /** The configuration's direct identity arguments assert presence on the classified patch. */
  default boolean isArealCoverage(String configuration) {
    return switch (configuration) {
      case "earth:ArealCoverage", "land:ArealCoverage", "land:ContinuousCoverage", "land:DiscontinuousCoverage" -> true;
      default -> false;
    };
  }

  /**
   * Presence alone fulfils an unbound material slot. A specialization can guarantee presence
   * without accepting it as proof of the required arrangement.
   */
  default boolean requiresOnlyArealPresence(String configuration) {
    return "land:ArealCoverage".equals(configuration) || "earth:ArealCoverage".equals(configuration);
  }
}
