package org.integratedmodelling.klab.authority.land;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import org.integratedmodelling.klab.api.services.Authority.ConfigurationRequest;

/** The LAND editor owns its form, typed validation and application to a configured catalog. */
final class CatalogRuleEditor {
  private static final ObjectMapper JSON = new ObjectMapper();
  private static final class Form {
    private static final String SCHEMA = load();
    private static String load() {
      try (var in = CatalogRuleEditor.class.getResourceAsStream("/editors/land-rule.json")) {
        if (in == null) throw new IllegalStateException("Missing LAND editor schema");
        return new String(in.readAllBytes(), StandardCharsets.UTF_8);
      } catch (IOException e) { throw new IllegalStateException("Cannot read LAND editor schema", e); }
    }
  }
  static String schema() { return Form.SCHEMA; }
  static String json(PatternRule rule) {
    try { return JSON.writeValueAsString(rule); }
    catch (IOException failure) { throw new IllegalStateException("Cannot serialize LAND rule", failure); }
  }
  static PatternRule parse(String text) {
    var rule = PatternRuleYaml.load(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    PatternRuleYaml.canonical(rule);
    return rule;
  }
  static void requireSelected(ConfigurationRequest request, List<?> selected) {
    if (request.parameters().containsKey("repositoryEntryDefinitions")
        && (!(request.parameters().get("repositoryEntryDefinitions") instanceof Map<?,?> definitions)
            || !selected.containsAll(definitions.keySet())))
      throw new IllegalArgumentException("Repository rules must belong to selected LAND catalogs");
  }
  static PatternCatalog apply(ConfigurationRequest request, PatternCatalog catalog) {
    if (!(request.parameters().get("repositoryEntryDefinitions") instanceof Map<?,?> catalogs)
        || !catalogs.containsKey(catalog.id())) return catalog;
    if (!(catalogs.get(catalog.id()) instanceof Map<?,?> overrides))
      throw new IllegalArgumentException("Invalid repository rules for " + catalog.id());
    var pending = new HashSet<>(overrides.keySet());
    var entries = new ArrayList<PatternCatalog.Entry>();
    for (var entry : catalog.entries()) {
      String code = catalog.identityCode(entry);
      if (!pending.remove(code)) { entries.add(entry); continue; }
      if (!(overrides.get(code) instanceof String json)) throw new IllegalArgumentException("Invalid LAND rule value");
      var rule = parse(json);
      entries.add(withRule(entry, rule));
    }
    if (!pending.isEmpty()) throw new IllegalArgumentException("Unknown source entries in " + catalog.id());
    return new PatternCatalog(catalog.id(), catalog.domain(), catalog.version(), catalog.source(), entries, catalog.metadata());
  }

  static PatternCatalog.Entry withRule(PatternCatalog.Entry entry, PatternRule rule) {
    if (rule.equals(entry.rule())) return entry;
    // Keep source notes, but do not describe an override with the seed rule's own interpretation.
    var notes = entry.notes();
    if (entry.rule() != null && notes.contains(entry.rule().provenance().note())
        && !PatternRuleYaml.canonical(rule).equals(PatternRuleYaml.canonical(entry.rule())))
      notes = notes.stream().filter(note -> !note.equals(entry.rule().provenance().note())).toList();
    return new PatternCatalog.Entry(entry.alias(), entry.label(), rule.composition(), entry.sourceCode(),
        entry.source(), notes, rule, entry.entryVerification(), PatternCatalog.DefinitionReview.DRAFT,
        entry.aliases(), entry.classParents());
  }
}
