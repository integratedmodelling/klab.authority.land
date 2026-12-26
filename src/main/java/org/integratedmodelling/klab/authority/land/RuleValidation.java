package org.integratedmodelling.klab.authority.land;

import java.util.*;
import static org.integratedmodelling.klab.authority.land.PatternRule.*;

/**
 * Individual type validation plus explicit unresolved execution obligations. Invalid assertions
 * throw.
 */
public record RuleValidation(
    PatternRule rule, List<String> obligations, Map<String, String> dependencies) {
  public RuleValidation {
    obligations = List.copyOf(obligations);
    dependencies = Map.copyOf(dependencies);
  }

  /**
   * No reported semantic/binding obligations. Does not attest data availability or model execution.
   */
  public boolean ready() {
    return obligations.isEmpty();
  }

  static RuleValidation validate(PatternRule rule, PatternSemantics semantics) {
    var pending = new ArrayList<String>();
    var dependencies = new TreeMap<String, String>();
    var participants = new HashMap<String, Participant>();
    rule.participants().forEach(p -> participants.put(p.id(), p));
    if (!(semantics instanceof RuleSemantics typed)) {
      pending.add("Host has no typed rule semantic validation");
      return new RuleValidation(rule, pending, dependencies);
    }
    var predicates = new HashMap<Qualification, String>();
    for (var p : rule.participants()) {
      if (p.bearer() == null) pending.add("Infer bearer for participant " + p.id());
      else dependencies.put("bearer:" + p.id(), typed.validateTyped(p.bearer(), "SUBSTANTIAL"));
    }
    // A standalone example has no required branch on which to condition it. Check the
    // positive attribute on the root bearer in isolation, retaining Typical on the rule
    // for contradiction checks, comparison and evaluation. Nested examples stay conditional.
    var validationClause = rule.criteria();
    if (validationClause instanceof Typical t && t.criterion() instanceof Qualification q
        && q.present() && q.type() == PredicateType.ATTRIBUTE
        && participants.get(q.participant()).path().isEmpty())
      validationClause = q;
    visit(validationClause, typed, participants, predicates, pending, dependencies, false);
    var contradiction = RuleComparison.attributionContradiction(rule, typed);
    if (contradiction != null) throw new IllegalArgumentException(contradiction);
    for (var p : rule.participants())
      if (p.bearer() != null) {
        var component = node(rule.composition(), p.path());
        for (var branch : attributionBranches(validationClause, p.id(), predicates)) {
          var assertions = new ArrayList<>(branch);
          if (!component.isConfiguration()) assertions.add(component.concept());
          if (!typed.validateAttribution(p.bearer(), assertions))
            pending.add("Validate combined attribution on " + p.id());
        }
      }
    for (var profile : rule.profiles())
      pending.add("Bind evaluator for configuration profile " + profile.interpretation());
    if (PatternParser.parse(rule.composition()).marks() > 0)
      pending.add("Root marks need an enclosing measure context");
    checkProfiles(
        PatternParser.parse(rule.composition()), new ArrayList<>(), rule.profiles(), pending);
    return new RuleValidation(rule, pending, dependencies);
  }

  /** Check each ANY alternative together with the ALL assertions that apply in that branch. */
  private static Set<List<String>> attributionBranches(
      Clause clause, String participant, Map<Qualification, String> predicates) {
    if (clause instanceof Qualification q && participant.equals(q.participant()) && predicates.containsKey(q))
      return Set.of(List.of(predicates.get(q)));
    if (!(clause instanceof Group g) || g.operator() == Logic.AT_LEAST) return Set.of(List.of());
    Set<List<String>> branches = new LinkedHashSet<>();
    if (g.operator() == Logic.ALL) branches.add(List.of());
    for (var child : g.children()) {
      var options = attributionBranches(child, participant, predicates);
      if (g.operator() == Logic.ANY) branches.addAll(options);
      else {
        Set<List<String>> combined = new LinkedHashSet<>();
        for (var prefix : branches)
          for (var option : options) {
            var joint = new ArrayList<>(prefix);
            joint.addAll(option);
            combined.add(joint);
            checkBranchCount(combined);
          }
        branches = combined;
      }
      checkBranchCount(branches);
    }
    return branches;
  }

  private static void checkBranchCount(Set<List<String>> branches) {
    if (branches.size() > 64)
      throw new IllegalArgumentException("Rule exceeds 64 attribution branches on one participant");
  }

  private static void checkProfiles(
      CoverPattern node, List<Integer> path, List<Profile> profiles, List<String> pending) {
    if (node.arguments().stream().anyMatch(n -> n.marks() > 0)
        && profiles.stream().noneMatch(p -> p.path().equals(path)))
      pending.add("Declare quantity profile at " + path);
    for (int i = 0; i < node.arguments().size(); i++) {
      var child = new ArrayList<>(path);
      child.add(i);
      checkProfiles(node.arguments().get(i), child, profiles, pending);
    }
  }

  private static void visit(
      Clause c,
      RuleSemantics s,
      Map<String, Participant> ps,
      Map<Qualification, String> predicates,
      List<String> pending,
      Map<String, String> dependencies,
      boolean conditional) {
    if (c instanceof Group g) {
      g.children()
          .forEach(
              n ->
                  visit(
                      n,
                      s,
                      ps,
                      predicates,
                      pending,
                      dependencies,
                      conditional || g.operator() == Logic.AT_LEAST));
    } else if (c instanceof Typical t)
      visit(t.criterion(), s, ps, predicates, pending, dependencies, true);
    else if (c instanceof Qualification q) {
      String predicate = s.validateTyped(q.predicate(), q.type().name());
      dependencies.put(q.predicate(), predicate);
      String assertion = predicate;
      if (!q.present())
        assertion = q.type() == PredicateType.ATTRIBUTE ? s.negatedAttribute(predicate) : null;
      if (!conditional && assertion != null)
        predicates.put(q, assertion);
      else
        pending.add(
            "Validate conditional/negative attribution jointly with its branch on "
                + q.participant()
                + ": "
                + q.predicate());
      if (q.type() == PredicateType.ROLE) pending.add("Bind role context for " + q.predicate());
    } else if (c instanceof DurationWhere d) {
      visit(d.condition(), s, ps, predicates, pending, dependencies, conditional);
    } else if (c instanceof Constraint q) {
      dependencies.put(q.observable(), s.validateObservable(q.observable()));
      var bearer = ps.get(q.participant()).bearer();
      if (bearer != null && !s.validateObservableBinding(q.observable(), bearer, q.unit()))
        pending.add(
            "Validate observable/unit binding on " + q.participant() + ": " + q.observable());
    } else if (c instanceof Occurrent o) {
      dependencies.put(o.concept(), s.validateTyped(o.concept(), o.type().name()));
      pending.add("Bind " + o.type() + " occurrence to participant " + o.participant());
    } else if (c instanceof Relationship r) {
      if (r.type() != RelationType.SEMANTIC) pending.add("Bind relation evaluator " + r.relation());
      else {
        dependencies.put(r.relation(), s.validateTyped(r.relation(), "RELATIONSHIP"));
        var a = ps.get(r.source()).bearer();
        var b = ps.get(r.target()).bearer();
        if (a != null && b != null && !s.validateRelationship(r.relation(), a, b))
          pending.add("Validate relationship endpoints " + r.relation());
      }
    }
  }
}
