package org.integratedmodelling.klab.authority.land;

import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;
import org.eclipse.xtext.parser.IParser;
import org.integratedmodelling.languages.WorldviewStandaloneSetup;
import org.integratedmodelling.languages.worldview.ConceptDefinition;
import org.integratedmodelling.languages.worldview.Ontology;

/**
 * Offline declaration checks for the positive, single-patch ecosystem rules.
 * Set -Dland.worldview to an imod checkout or its src directory to test live sources.
 * This fixture only follows asserted parents and applicability in the three namespaces.
 */
final class EcosystemWorldview implements FixedRuleSemantics {
  private static final String PATCH = "ecology:HabitatPatch";
  private record Declaration(String type, boolean abstractType, String family,
      Set<String> parents, Set<String> targets, String contract) {}
  private final Set<String> deniable = new HashSet<>();
  private final Map<String, Declaration> declarations = new HashMap<>();

  EcosystemWorldview() {
    var parser = new WorldviewStandaloneSetup().createInjectorAndDoEMFRegistration()
        .getInstance(IParser.class);
    String checkout = System.getProperty("land.worldview");
    try {
      for (String namespace : List.of("earth", "land", "ecology")) {
        var parsed = parser.parse(new StringReader(source(checkout, namespace)));
        var errors = new ArrayList<String>();
        parsed.getSyntaxErrors().forEach(e ->
            errors.add(namespace + ".kwv:" + e.getStartLine() + " " + e.getSyntaxErrorMessage()));
        if (parsed.hasSyntaxErrors()) throw new IllegalArgumentException(errors.toString());
        var ontology = (Ontology) parsed.getRootASTElement();
        if (!namespace.equals(ontology.getNamespace().getName()))
          throw new IllegalArgumentException("Expected ontology " + namespace);
        for (var statement : ontology.getConcepts()) {
          var type = statement.getConceptType();
          var tokens = text(type).split("\\s+");
          var body = statement.getBody();
          if (type.getDeclarableType().isDeniable()) deniable.add(namespace + ":" + body.getName());
          add(namespace, tokens[tokens.length - 1], type.isAbstract(), body.getName(), body, null);
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    validate("ecology:Ecosystem", Role.IDENTITY);
    if (!isConcreteBearer(PATCH) || relate(PATCH, "earth:Region") != Relation.NARROWER)
      throw new IllegalArgumentException("Expected a concrete habitat patch specializing earth:Region");
  }

  private static String source(String checkout, String namespace) throws IOException {
    if (checkout != null) {
      Path dir = Path.of(checkout);
      if (Files.isDirectory(dir.resolve("src"))) dir = dir.resolve("src");
      return Files.readString(dir.resolve(namespace + ".kwv"));
    }
    var path = "/vocabularies/" + (namespace.equals("land") ? "landcover" : namespace) + ".kwv";
    try (var in = EcosystemWorldview.class.getResourceAsStream(path)) {
      if (in == null) throw new IOException("Missing " + path);
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static String text(EObject node) {
    return NodeModelUtils.getTokenText(NodeModelUtils.getNode(node)).strip();
  }

  private void add(String namespace, String type, boolean abstractType, String name,
      ConceptDefinition body, String enclosing) {
    String ref = namespace + ":" + name;
    var outer = declarations.get(enclosing);
    var parents = new HashSet<String>();
    var targets = new HashSet<String>();
    String contract = null;
    if (outer != null) parents.add(enclosing);
    if (body != null) {
      // A child declares its own denial inside the lexical family.
      if (body.getDeniabilityClause() != null) deniable.add(ref);
      var is = body.getIsClause();
      if (is != null && is.getContext() == null && !is.isEquality()) {
        String expression = text(is.getConcept());
        // A simple named parent, optionally qualified by traits as in
        // earth:Region is imod:Areal earth:Location. Ignore operators and contextual clauses.
        if (expression.matches("(?:[a-z]+:[A-Z]\\w*\\s+)*[a-z]+:[A-Z]\\w*"))
          parents.add(expression.substring(expression.lastIndexOf(' ') + 1));
      }
      if (body.getAppliesToClause() != null)
        body.getAppliesToClause().getApplicableTargets().forEach(t -> targets.add(text(t)));
      if (body.getMetadata() != null)
        for (var entry : body.getMetadata().getEntries())
          if (UNARY_ARGUMENT_CONTRACT.equals(entry.getClassifierString()))
            contract = entry.getValue().getString();
    }
    if (outer != null && targets.isEmpty()) targets.addAll(outer.targets);
    var declaration = new Declaration(type, abstractType, outer == null ? ref : outer.family,
        Set.copyOf(parents), Set.copyOf(targets), contract);
    if (declarations.putIfAbsent(ref, declaration) != null)
      throw new IllegalArgumentException("Duplicate declaration " + ref);
    if (body != null && body.getChildrenClause() != null)
      for (var child : body.getChildrenClause().getChildren()) {
        var def = child.getChildDefinition();
        add(namespace, type, def != null && def.isAbstract(),
            def == null ? child.getChildId() : def.getName(), def, ref);
      }
  }

  @Override public String worldview() { return "imod"; }

  @Override public String validate(String reference, Role role) {
    return validateTyped(reference, role.name());
  }

  @Override public String validateTyped(String reference, String semanticType) {
    var declaration = declarations.get(reference);
    String type = semanticType.equals("SUBSTANTIAL") ? "thing" : semanticType.toLowerCase(Locale.ROOT);
    if (declaration == null || !declaration.type.equals(type))
      throw new IllegalArgumentException("Expected " + semanticType + " declaration for " + reference);
    return reference;
  }

  @Override public String validateObservable(String expression) {
    throw new IllegalArgumentException("No numeric ecosystem observations in this fixture: " + expression);
  }

  @Override public boolean isConcreteBearer(String bearer) {
    var d = declarations.get(bearer);
    return PATCH.equals(bearer) && d != null && d.type.equals("thing") && !d.abstractType;
  }

  @Override public String negatedAttribute(String reference) {
    return deniable.contains(reference) ? "not " + reference : null;
  }

  @Override public boolean validateAttribution(String bearer, List<String> predicates) {
    if (!isConcreteBearer(bearer)) return false;
    var families = new HashMap<String, String>();
    for (String predicate : predicates) {
      if (predicate.startsWith("not ")) {
        predicate = predicate.substring(4);
        if (!deniable.contains(predicate) || predicates.contains(predicate)) return false;
      }
      var d = declarations.get(predicate);
      if (d == null || d.abstractType) return false;
      if (d.type.equals("attribute")) {
        if (!d.targets.contains(PATCH)) return false;
        if (!declarations.get(d.family).type.equals("attribute")) return false;
      } else if (d.type.equals("realm")) {
        if (d.targets.isEmpty() ? !d.family.equals("earth:MarineStratum")
            : d.targets.stream().noneMatch(target -> distance(bearer, target) >= 0)) return false;
      } else return false;
      String previous = families.putIfAbsent(d.family, predicate);
      if (previous != null && !previous.equals(predicate)) return false;
    }
    return true;
  }

  @Override public boolean sameUnaryArgumentContract(String left, String right) {
    var a = declarations.get(left);
    var b = declarations.get(right);
    return a != null && b != null && a.type.equals("configuration") && b.type.equals("configuration")
        && a.contract != null && !a.contract.isBlank() && a.contract.equals(b.contract);
  }

  @Override public boolean isArealCoverage(String configuration) {
    var d = declarations.get(configuration);
    return d != null && d.type.equals("configuration") && AREAL_MATERIAL_CONTRACT.equals(d.contract);
  }

  @Override public boolean requiresOnlyArealPresence(String configuration) {
    return isArealCoverage(configuration)
        && ("earth:ArealCoverage".equals(configuration) || "land:ArealCoverage".equals(configuration));
  }

  @Override public Relation relate(String left, String right) {
    int up = distance(left, right);
    if (up >= 0) return up == 0 ? Relation.EQUIVALENT : Relation.NARROWER;
    return distance(right, left) > 0 ? Relation.BROADER : Relation.UNKNOWN;
  }

  @Override public int refinementDistance(String narrower, String broader) {
    return Math.max(1, distance(narrower, broader));
  }

  private int distance(String from, String to) {
    if (!declarations.containsKey(from) || !declarations.containsKey(to)) return -1;
    if (from.equals(to)) return 0;
    var queue = new ArrayDeque<String>();
    var seen = new HashSet<String>();
    queue.add(from);
    for (int steps = 1; !queue.isEmpty(); steps++)
      for (int n = queue.size(); n > 0; n--) {
        var d = declarations.get(queue.removeFirst());
        for (var parent : d.parents) {
          if (parent.equals(to)) return steps;
          if (declarations.containsKey(parent) && seen.add(parent)) queue.addLast(parent);
        }
      }
    return -1;
  }
}
