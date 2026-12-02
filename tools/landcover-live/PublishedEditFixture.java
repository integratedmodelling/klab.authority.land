package org.integratedmodelling.klab.services.reasoner.internal;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import com.sun.net.httpserver.*;
import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import org.eclipse.jgit.api.Git;
import org.integratedmodelling.klab.api.knowledge.Worldview;
import org.integratedmodelling.klab.api.services.Authority;
import org.integratedmodelling.klab.api.services.reasoner.objects.AuthorityCodelistRequest;
import org.integratedmodelling.klab.services.reasoner.ReasonerService;

/** Disposable writer and independent preview reader for the browser edit test. The browser first
 * exercises the stock MVC endpoints; this second fixture supplies a writable, strictly local Git remote. */
final class PublishedEditFixture implements AutoCloseable {
  private static final String DOCUMENT = "authorities/klab.authority.land/land-integration/LAND/codelists.json";
  private final AuthorityBindings bindings = new AuthorityBindings();
  private final AuthorityBindings.Binding binding;
  private final ReasonerService reasoner;
  private final HttpServer server;
  private final AuthorityGitRepository reader, writer;
  private final Path ledger;

  PublishedEditFixture(ReasonerService actor, Path root, Worldview world, CapturedAuthorityCatalog captured) throws Exception {
    reasoner = actor;
    var configuration = world.getAuthorityBindings().getFirst();
    var declaration = world.allConceptStatements().stream().filter(c -> "LAND".equals(c.getAuthorityRequired())).findFirst().orElseThrow();
    var request = new Authority.ConfigurationRequest(world.getUrn(), "LAND", configuration.rootIdentity(), declaration.getAuthorityParameters());
    bindings.configure(request, captured.provider(configuration, request, root, () -> true));
    bindings.validateWorldview(actor);
    binding = bindings.get("LAND");
    // Both editions describe an impervious fraction here. Editing one bound in the real form
    // changes a one-way comparison into equivalence without changing the catalog's identity.
    var yaml = new YAMLMapper();
    var corine = yaml.readTree(LandCoverLive.RESOURCES.resolve("catalogs/corine_2018_rules_v1.yaml").toFile());
    var igbp = yaml.readTree(LandCoverLive.RESOURCES.resolve("catalogs/igbp_modis61_rules_v1.yaml").toFile());
    var typed = (ObjectNode) java.util.stream.StreamSupport.stream(igbp.path("entries").spliterator(), false)
        .filter(e -> e.path("code").asText().equals("13")).findFirst().orElseThrow().path("rule");
    typed.withObject("/criteria").put("minimum", new java.math.BigDecimal("0.8"));
    String catalog = LandCoverLive.CATALOGS.get("corine");
    String code = "entry1:" + Base64.getUrlEncoder().withoutPadding().encodeToString(LandCoverLive.JSON.writeValueAsBytes(
        List.of(catalog, corine.path("version").asText(), corine.path("sourceVersion").asText(), "111")));
    var list = new RepositoryCodelists.Definition(catalog, true, false, Map.of("ContinuousUrbanFabric", code))
        .withDefinition(code, typed.toString());
    var remote = root.resolve("edits");
    try (var git = Git.init().setDirectory(remote.toFile()).setInitialBranch("main").call()) {
      var file = remote.resolve(DOCUMENT);
      Files.createDirectories(file.getParent());
      Files.write(file, RepositoryCodelists.EMPTY.replace("landcover.corine", list).bytes());
      git.add().addFilepattern(".").call();
      git.commit().setMessage("Seed editable class").setAuthor("LAND test","land@example.invalid").call();
    }
    // A bare destination accepts the same fast-forward writes as a hosted origin.
    var bare = root.resolve("published.git");
    try (var git = Git.cloneRepository().setURI(remote.toUri().toString()).setBare(true).setDirectory(bare.toFile()).call()) { }
    writer = new AuthorityGitRepository(root.resolve("writer.git"), bare.toUri().toString());
    reader = new AuthorityGitRepository(root.resolve("reader.git"), bare.toUri().toString());
    ledger = root.resolve("ledger");
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/api/v1/authority/", this::handle);
    server.start();
  }

  private void handle(HttpExchange exchange) throws IOException {
    try (exchange) {
      if (!"POST".equals(exchange.getRequestMethod()) ||
          !("Bearer " + LandCoverLive.TOKEN).equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
        exchange.sendResponseHeaders(403,-1); return;
      }
      String json = new String(exchange.getRequestBody().readNBytes(131073), StandardCharsets.UTF_8);
      String result;
      int status = 200;
      try {
        if (exchange.getRequestURI().getPath().endsWith("/codelists")) {
          var request = LandCoverLive.JSON.readValue(json, AuthorityCodelistRequest.class);
          var base = writer.read(writer.head(true), DOCUMENT);
          var lists = AuthorityCodelists.editing(binding, ledger, base, (doc, message) -> writer.commit(DOCUMENT, base, doc, message, null));
          result = LandCoverLive.JSON.writeValueAsString(lists.execute(request, "local-test-editor"));
        } else if (exchange.getRequestURI().getPath().endsWith("/search")) {
          var request = LandCoverLive.JSON.readValue(json,
              org.integratedmodelling.klab.api.services.reasoner.objects.AuthoritySearchRequest.class);
          result = LandCoverLive.JSON.writeValueAsString(bindings.search(request));
        } else {
          var version = reader.read(reader.head("refresh=true".equals(exchange.getRequestURI().getQuery())), DOCUMENT);
          var published = new Authority.PreviewData(version.blob(), version.document().entryDefinitions(), version.document().catalogNames());
          result = binding.provider().preview(binding.id(), "crosswalking", json, reasoner, published);
        }
      } catch (RuntimeException failure) {
        status = failure instanceof ConcurrentModificationException ? 409 : 400;
        result = LandCoverLive.JSON.writeValueAsString(Map.of("detail", failure.toString()));
      }
      var bytes = result.getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().set("Content-Type","application/json");
      exchange.sendResponseHeaders(status,bytes.length);
      exchange.getResponseBody().write(bytes);
    }
  }
  int port() { return server.getAddress().getPort(); }
  public void close() { server.stop(0); bindings.clear(); }
}
