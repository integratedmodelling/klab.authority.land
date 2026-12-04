package org.integratedmodelling.klab.authority.land;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.integratedmodelling.klab.api.services.Authority;

/** Pinned, worldview-authorized comparison profiles, separate from native class definitions. */
final class HarmonizedComparison {
  static final String PARAMETER = "harmonizedComparison";
  private static final ObjectMapper JSON = new ObjectMapper()
      .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES);

  record Pin(String catalog, String version, String edition, String code, String nativeRuleSha256,
      List<String> residual) {
    Pin {
      PatternRule.text(catalog);
      PatternRule.text(version);
      PatternRule.text(edition);
      PatternRule.text(code);
      if (nativeRuleSha256 == null || !nativeRuleSha256.matches("[0-9a-f]{64}"))
        throw new IllegalArgumentException("Expected SHA-256 of the canonical native rule");
      residual = List.copyOf(residual);
      if (residual.isEmpty() || residual.size() > 16)
        throw new IllegalArgumentException("Record 1 to 16 residual requirements per projection");
      residual.forEach(PatternRule::text);
    }

    private boolean matches(PatternCatalog c, PatternCatalog.Entry e) {
      return catalog.equals(c.id()) && version.equals(c.version()) && edition.equals(c.metadata().sourceVersion())
          && code.equals(e.sourceCode());
    }
  }

  record Profile(String id, String revision, String label, String composition, String bearer,
      String persistenceAttribute, List<String> additionalAttributes, PatternRule.Support support,
      List<String> preconditions,
      List<Pin> projections) {
    Profile {
      PatternRule.text(id);
      PatternRule.text(revision);
      PatternRule.text(label);
      PatternParser.parse(composition);
      PatternRule.reference(bearer);
      PatternRule.reference(persistenceAttribute);
      additionalAttributes = List.copyOf(additionalAttributes);
      if (additionalAttributes.size() > 8)
        throw new IllegalArgumentException("Expected at most 8 additional comparison attributes");
      var qualifications = new HashSet<String>();
      qualifications.add(persistenceAttribute);
      for (var attribute : additionalAttributes) {
        PatternRule.reference(attribute);
        if (!qualifications.add(attribute))
          throw new IllegalArgumentException("Duplicate shared profile attribute: " + attribute);
      }
      Objects.requireNonNull(support);
      preconditions = List.copyOf(preconditions);
      if (preconditions.isEmpty() || preconditions.size() > 16)
        throw new IllegalArgumentException("Record 1 to 16 comparison preconditions");
      preconditions.forEach(PatternRule::text);
      projections = List.copyOf(projections);
      if (projections.size() < 2 || projections.size() > 64)
        throw new IllegalArgumentException("Expected 2 to 64 pinned source projections");
      var unique = new HashSet<List<String>>();
      for (var p : projections)
        if (!unique.add(List.of(p.catalog(), p.version(), p.edition(), p.code())))
          throw new IllegalArgumentException("Duplicate harmonized source projection");
    }

    PatternRule rule() {
      var criteria = new ArrayList<PatternRule.Clause>();
      criteria.add(new PatternRule.Qualification("patch", PatternRule.PredicateType.ATTRIBUTE,
          persistenceAttribute, true, support));
      for (var attribute : additionalAttributes)
        criteria.add(new PatternRule.Qualification("patch", PatternRule.PredicateType.ATTRIBUTE,
            attribute, true, support));
      return new PatternRule(2, composition,
          List.of(new PatternRule.Participant("patch", List.of(), bearer)), List.of(),
          criteria.size() == 1 ? criteria.getFirst()
              : new PatternRule.Group(PatternRule.Logic.ALL, 0, criteria),
          new PatternRule.Provenance("urn:land:harmonized-comparison", id + "/" + revision, label));
    }

    Map<String, Object> descriptor() {
      return Map.of("id", id, "revision", revision, "label", label,
          "composition", composition, "bearer", bearer, "persistenceAttribute", persistenceAttribute,
          "additionalAttributes", additionalAttributes, "support", support, "preconditions", preconditions);
    }

    Projection project(PatternCatalog catalog, PatternCatalog.Entry entry) {
      for (var pin : projections) {
        if (!pin.matches(catalog, entry)) continue;
        if (entry.rule() == null || !pin.nativeRuleSha256().equals(ruleDigest(entry.rule())))
          return new Projection(pin, "The native rule has changed since this projection was pinned.");
        return new Projection(pin, null);
      }
      return new Projection(null, "No reviewed projection for this exact catalog, version, edition and code.");
    }
  }

  record Projection(Pin pin, String issue) {}

  static List<Profile> configured(Map<String, Object> parameters) {
    if (!parameters.containsKey(PARAMETER)) return List.of();
    var value = parameters.get(PARAMETER);
    Collection<?> entries = value instanceof Collection<?> list
        ? list : java.util.Collections.singletonList(value);
    if (entries.isEmpty() || entries.size() > 16)
      throw new IllegalArgumentException("Expected 1 to 16 harmonized comparison profiles");
    var profiles = new ArrayList<Profile>();
    var ids = new HashSet<String>();
    for (var entry : entries) {
      if (!(entry instanceof Map<?, ?> map))
        throw new IllegalArgumentException(PARAMETER + " must contain named profiles with pinned projections");
      com.fasterxml.jackson.databind.node.ObjectNode fields = JSON.valueToTree(map);
      // This member was absent in the original single-profile contract and its saved snapshots.
      if (!fields.has("additionalAttributes")) fields.putArray("additionalAttributes");
      var profile = JSON.convertValue(fields, Profile.class);
      if (!ids.add(profile.id()))
        throw new IllegalArgumentException("Duplicate harmonized profile id: " + profile.id());
      profiles.add(profile);
    }
    return List.copyOf(profiles);
  }

  static String ruleDigest(PatternRule rule) {
    try {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
          .digest(PatternRuleYaml.canonical(rule).getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException ex) {
      throw new IllegalStateException(ex);
    }
  }

  static LandAuthority.CrosswalkPair compare(Profile profile, String validationIssue,
      Projection source, Projection target, boolean assumedEvidence) {
    var reasons = new ArrayList<String>();
    if (profile == null) reasons.add("No worldview-authorized harmonized profile is configured.");
    if (validationIssue != null) reasons.add(validationIssue);
    if (source.issue() != null) reasons.add("Source: " + source.issue());
    if (target.issue() != null) reasons.add("Target: " + target.issue());
    if (!assumedEvidence) reasons.add("Common occurrence and persistence evidence on the same support is not established.");
    if (!reasons.isEmpty()) {
      var unknown = new Authority.SemanticDistance(Authority.DistanceStatus.UNKNOWN, -1, reasons);
      return new LandAuthority.CrosswalkPair(unknown, unknown,
          new PatternComparison(PatternComparison.Status.UNKNOWN, reasons), null);
    }
    var explanation = List.of("Equivalent on harmonized profile " + profile.id() + "/" + profile.revision()
        + " under the stated common-evidence assumption. Native rules and observed membership are not equated.");
    var same = new Authority.SemanticDistance(Authority.DistanceStatus.COMPATIBLE, 0, explanation);
    return new LandAuthority.CrosswalkPair(same, same,
        new PatternComparison(PatternComparison.Status.EQUIVALENT, explanation), null);
  }

  private HarmonizedComparison() {}
}
