package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;
import java.io.StringReader;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.eclipse.xtext.parser.IParser;
import org.integratedmodelling.languages.WorldviewStandaloneSetup;
import org.junit.jupiter.api.Test;

/** Parse the binding statements read directly from the checked-in documentation. */
class DocumentationSyntaxTest {
  private record Snippet(Path path, String declaration) {}
  private static final Pattern FENCE = Pattern.compile("(?ms)^```(?:text|kwv)\\R(.*?)^```[\\t ]*");
  private static final Pattern BINDING = Pattern.compile(
      "(?s)identity\\s+\\w+\\s+(?:applies\\s+to\\s+[\\w.:]+\\s+)?requires\\s+authority\\s+\\w+\\s*\\{.*?\\};");
  private static final String HEADER = "ontology example in domain root version 1.0.0;\n";

  private static List<Snippet> snippets() throws Exception {
    var paths = new ArrayList<Path>(); paths.add(Path.of("README.md"));
    try (var files = Files.walk(Path.of("docs"))) {
      paths.addAll(files.filter(p -> p.toString().endsWith(".md")).sorted().toList());
    }
    var result = new ArrayList<Snippet>();
    for (var path : paths) {
      var fences = FENCE.matcher(Files.readString(path));
      while (fences.find()) {
        var bindings = BINDING.matcher(fences.group(1));
        while (bindings.find()) result.add(new Snippet(path, bindings.group()));
      }
    }
    return result;
  }

  @Test void everyDocumentedAuthorityBindingParsesWithoutChangingItsText() throws Exception {
    var parser = new WorldviewStandaloneSetup().createInjectorAndDoEMFRegistration().getInstance(IParser.class);
    var snippets = snippets(); assertEquals(8, snippets.size(), "Audit all documented binding examples");
    for (var snippet : snippets) {
      var parsed = parser.parse(new StringReader(HEADER + snippet.declaration()));
      var errors = new ArrayList<String>();
      for (var node : parsed.getSyntaxErrors()) errors.add(node.getSyntaxErrorMessage() + " at " + node.getText());
      assertFalse(parsed.hasSyntaxErrors(), snippet.path() + ": " + errors);
      assertFalse(Pattern.compile("catalogs\\s*:\\s*\\[").matcher(snippet.declaration()).find(), snippet.path().toString());
      System.out.println("DOCUMENTED_BINDING_PARSED " + snippet.path());
    }
  }

  @Test void squareBracketsRemainInvalidForTheWorldviewListRule() throws Exception {
    var snippet = snippets().stream().filter(s -> s.path().endsWith("ENTRY_IDENTITIES.md")).findFirst().orElseThrow();
    String old = snippet.declaration().replace("(\"igbp_modis61_draft\")", "[\"igbp_modis61_draft\"]");
    assertNotEquals(snippet.declaration(), old, "Negative control must restore the original defect");
    var parser = new WorldviewStandaloneSetup().createInjectorAndDoEMFRegistration().getInstance(IParser.class);
    assertTrue(parser.parse(new StringReader(HEADER + old)).hasSyntaxErrors());
  }

  @Test void readmeExpandedRuleIsTheExecutableCorineDefinition() throws Exception {
    String readme = Files.readString(Path.of("README.md"));
    var block = Pattern.compile("(?ms)^```yaml\\R(schemaVersion: 2\\R.*?)^```").matcher(readme);
    assertTrue(block.find(), "Complete schema-2 rule example");
    var rule = PatternRuleYaml.load(new ByteArrayInputStream(block.group(1).getBytes(StandardCharsets.UTF_8)));
    var source = PatternCatalogYaml.loadClasspath("/catalogs/corine_2018_rules_v1.yaml").entries().stream()
        .filter(e -> "111".equals(e.sourceCode())).findFirst().orElseThrow().rule();
    assertEquals(PatternRuleYaml.canonical(source), PatternRuleYaml.canonical(rule));
  }

  @Test void documentedThresholdPolicyIsTheLiveWorldviewPolicy() throws Exception {
    var example = Pattern.compile("(?ms)^```kwv\\R(mediation:.*?})\\R```").matcher(Files.readString(Path.of("README.md")));
    assertTrue(example.find(), "Worldview calibration example");
    String binding = Files.readString(Path.of("tools", "landcover-live", "landtest.kwv"));
    assertTrue(binding.replaceAll("\\s+", "").contains(example.group(1).replaceAll("\\s+", "")));
  }
}
