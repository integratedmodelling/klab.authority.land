package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.*;
import org.integratedmodelling.klab.api.services.Authority;
import org.junit.jupiter.api.*;

/** Offline IMOD binding exercised through the same read-only route as the Reasoner dashboard. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
abstract class EcosystemPreviewFixture {
  static final ObjectMapper JSON = new ObjectMapper();
  static final String GET = "get21_ecosystem_pilot", MARINE = "eunis2022_marine_pilot",
      TERRESTRIAL = "eunis2021_terrestrial_pilot", INLAND = "eunis2012_inland_pilot",
      SHARED = "ecosystem_dependencies_v1";
  static final List<String> IDS = List.of(GET, TERRESTRIAL, MARINE, INLAND, SHARED);
  final LandAuthority authority = new LandAuthority();
  final Map<String, PatternCatalog> catalogs = authority.getEcosystemRuleCatalogs();
  String binding;
  JsonNode descriptor;

  @BeforeAll void configure() throws Exception {
    authority.bindWorldview(new EcosystemWorldview());
    binding = authority.configure(new Authority.ConfigurationRequest("imod", "ECOSYSTEM", "ecology:Ecosystem",
        Map.of("urn", LandAuthority.URN, "domain", "ECOSYSTEM", "mode", "RULES", "catalogs", IDS)));
    descriptor = send(JSON.createObjectNode().put("operation", "describe"), null);
  }

  @AfterAll void close() {
    authority.close();
  }

  JsonNode send(ObjectNode request, Authority.PreviewData latest) throws Exception {
    return JSON.readTree(authority.preview(binding, "audit", request.toString(), null, latest));
  }

  ObjectNode query(String operation, String source, String target) {
    return JSON.createObjectNode().put("operation", operation).put("revision", descriptor.required("revision").asText())
        .put("sourceCatalog", source).put("targetCatalog", target);
  }

  JsonNode detail(String source, String code, String target, String request) throws Exception {
    return send(query("detail", source, target).put("sourceCode", code).put("targetCode", request), null);
  }

  JsonNode page(String source, int row, String target, int column) throws Exception {
    var page = send(query("audit", source, target).put("sourceOffset", row).put("targetOffset", column), null);
    assertEquals(descriptor.get("revision"), page.required("revision"));
    assertEquals(descriptor.get("policyFingerprint"), page.required("policyFingerprint"));
    assertEquals(row, page.required("sourceOffset").asInt());
    assertEquals(column, page.required("targetOffset").asInt());
    return page;
  }

  String entryId(String id, String code) {
    var catalog = catalogs.get(id);
    return catalog.identityCode(CrosswalkPreview.entry(catalog, code));
  }
}
