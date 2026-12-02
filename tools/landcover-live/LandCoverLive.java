package org.integratedmodelling.klab.services.reasoner.internal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.*;
import org.eclipse.emf.ecore.*;
import org.eclipse.xtext.parser.IParser;
import org.integratedmodelling.common.authentication.UserIdentityImpl;
import org.integratedmodelling.common.services.ServiceStartupOptions;
import org.integratedmodelling.common.data.jackson.JacksonConfiguration;
import org.integratedmodelling.klab.api.ServicesAPI;
import org.integratedmodelling.klab.api.authentication.CRUDOperation;
import org.integratedmodelling.klab.api.knowledge.*;
import org.integratedmodelling.klab.api.knowledge.impl.WorldviewImpl;
import org.integratedmodelling.klab.api.lang.kim.KimConceptStatement;
import org.integratedmodelling.klab.api.services.Authority;
import org.integratedmodelling.klab.api.services.KlabService;
import org.integratedmodelling.klab.api.services.reasoner.objects.AuthorityIdentitySyntax;
import org.integratedmodelling.klab.api.services.reasoner.objects.AuthoritySearchRequest;
import org.integratedmodelling.klab.api.services.reasoner.objects.AuthoritySearchResponse;
import org.integratedmodelling.klab.services.resources.lang.WorldviewAuthorityValidator;
import org.integratedmodelling.klab.api.services.runtime.Notification;
import org.integratedmodelling.klab.runtime.language.*;
import org.integratedmodelling.klab.services.reasoner.*;
import org.integratedmodelling.klab.services.reasoner.controllers.ReasonerController;
import org.integratedmodelling.klab.services.reasoner.controllers.AuthoritySearchController;
import org.integratedmodelling.klab.services.reasoner.controllers.AuthorityPreviewController;
import org.integratedmodelling.klab.services.reasoner.controllers.AuthorityCodelistController;
import org.integratedmodelling.klab.services.application.controllers.KlabServiceController;
import org.integratedmodelling.klab.services.application.controllers.KlabWebUiController;
import org.integratedmodelling.klab.services.application.security.EngineAuthorization;
import org.integratedmodelling.klab.services.application.security.Role;
import org.integratedmodelling.klab.services.scopes.ServiceUserScope;
import org.integratedmodelling.languages.*;
import org.integratedmodelling.languages.api.ParsedObject;
import org.integratedmodelling.languages.worldview.Ontology;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServer;
import org.springframework.context.annotation.*;
import org.springframework.http.converter.*;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.config.annotation.*;

/** Local integration runner. It loads the packaged provider through PF4J, then exercises a fresh
 * accepted semantic actor through the Reasoner's stock MVC resolution and distance routes. */
public class LandCoverLive {
  static final ObjectMapper JSON = JacksonConfiguration.newObjectMapper();
  static final Map<String,String> CATALOGS = Map.of("corine","corine_2018_rules_v1",
      "igbp","igbp_modis61_rules_v1","worldcover","worldcover_2021_rules_v1");
  static final Path RESOURCES = Path.of("src/main/resources");
  static final Path FIXTURE = Path.of("tools/landcover-live");
  static final HttpClient CLIENT = HttpClient.newHttpClient();
  static final String TOKEN = UUID.randomUUID().toString();

  static void check(boolean condition, String detail) {
    if (!condition) throw new IllegalStateException(detail);
  }

  static WorldviewImpl parse(boolean removeRequiredConcept) throws Exception {
    var world = new WorldviewImpl();
    world.setUrn("land-integration"); world.setWorldviewId("land-integration-v1"); world.setEmpty(false);
    var parser = new WorldviewStandaloneSetup().createInjectorAndDoEMFRegistration().getInstance(IParser.class);
    for (var file : List.of(FIXTURE.resolve("imod.kwv"), RESOURCES.resolve("vocabularies/landcover.kwv"),
        FIXTURE.resolve("landtest.kwv"))) {
      var source = Files.readString(file);
      if (removeRequiredConcept && file.endsWith("landcover.kwv")) {
        var changed = source.replaceAll("\\bContinuousCoverage\\b", "EditedContinuousCoverage");
        check(!source.equals(changed), "The negative test needs the original configuration declaration");
        source = changed;
      }
      var parsed = parser.parse(new StringReader(source));
      if (parsed.hasSyntaxErrors()) {
        parsed.getSyntaxErrors().forEach(n -> System.err.println(file+":"+n.getStartLine()+" "+n.getSyntaxErrorMessage()));
        throw new IllegalArgumentException("Worldview syntax errors");
      }
      var errors = new ArrayList<String>();
      var syntax = new OntologySyntaxImpl((Ontology)parsed.getRootASTElement(), new WorldviewValidationScope(world)) {
        protected void logError(ParsedObject target, EObject object, EStructuralFeature feature, String message) { errors.add(message); }
        protected void logWarning(ParsedObject target, EObject object, EStructuralFeature feature, String message) {}
      };
      check(errors.isEmpty(), file + " " + errors);
      var doc = new LanguageAdapter().adaptOntology(syntax, "land-integration", List.of(), 1L);
      world.getOntologies().add(doc);
    }
    return world;
  }

  static String hash(byte[] bytes) throws Exception {
    return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
  }

  static CapturedAuthorityCatalog bootstrap(WorldviewImpl world, Path archive, Path root, Map<String,byte[]> core) throws Exception {
    Path knowledge = Files.createDirectories(root.resolve("knowledge"));
    for (var entry : core.entrySet()) Files.write(knowledge.resolve(entry.getKey()),entry.getValue());
    Path state = Files.createDirectories(root.resolve("producer"));
    var scope = new SemanticEnvironmentScope(new CapturedSemanticSourceResolver(world).service());
    var actor = new ReasonerService(scope, knowledge, state, CapturedAuthorityCatalog.empty(), true);
    try {
      var installed = actor.getComponentRegistry().installComponent(archive.toFile(), null);
      var component = installed.getFirst();
      check(component != null, "PF4J installation failed: " + installed.getSecond().getNotifications());
      WorldviewAuthorityValidator.validate(world, List.of(component));
      check(world.getAuthorityBindings().size() == 1 && !world.isEmpty(), "Authority admission failed: " + world.getNotifications());
      actor.bootstrapDisposalBindings(world);
      var evidence = CapturedAuthorityCatalog.captureProviderEvidence(state);
      var loaded = actor.compilePrivateKnowledge(world, scope, () -> false);
      var errors = loaded.getNotifications().stream().filter(n -> n.getLevel() == Notification.Level.Error).toList();
      check(errors.isEmpty() && !scope.hasErrors(), "Producer failed: " + errors + " " + scope.getNotifications());
      var snapshot = Objects.requireNonNull(actor.configuredAuthoritySnapshots().get("LAND"),"Missing validated LAND snapshot");
      var result = AuthorityBootstrap.captureConfigured(actor, state, world, evidence);
      var persistent = root.resolve("captured-authorities.json");
      result.writePersistent(persistent);
      System.out.println("LAND_PRODUCER format=" + snapshot.format() + " registry=" + component.id() + " archiveSHA256=" + hash(Files.readAllBytes(archive)));
      return CapturedAuthorityCatalog.readPersistent(persistent);
    } finally { actor.disposeSemanticEnvironment(); }
  }

  @Configuration(proxyBeanMethods=false) @EnableWebMvc
  public static class Web implements WebMvcConfigurer {
    @Bean ReasonerController controller() { return new ReasonerController(); }
    @Override public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
      converters.add(new ByteArrayHttpMessageConverter());
      converters.add(new StringHttpMessageConverter(StandardCharsets.UTF_8));
      converters.add(new MappingJackson2HttpMessageConverter(JSON));
    }
  }

  @Configuration(proxyBeanMethods=false)
  public static class DashboardWeb implements WebMvcConfigurer {
    @Override public void addResourceHandlers(ResourceHandlerRegistry registry) {
      registry.addResourceHandler("/assets/**").addResourceLocations("classpath:/static/assets/");
      registry.addResourceHandler("/favicon.svg", "/klab-logo.svg").addResourceLocations("classpath:/static/");
    }
    @Bean KlabWebUiController dashboardController(ReasonerServer server) { return new KlabWebUiController(server); }
    @Bean AuthoritySearchController searchController() { return new AuthoritySearchController(); }
    @Bean AuthorityCodelistController codelistController() { return new AuthorityCodelistController(); }
    @Bean AuthorityPreviewController previewController(ReasonerServer server) { return new AuthorityPreviewController(server); }
  }

  static WebServer start(ReasonerService actor, Path root) throws Exception {
    return start(actor, root, false);
  }

  static WebServer start(ReasonerService actor, Path root, boolean dashboard) throws Exception {
    var factory = new TomcatServletWebServerFactory(0);
    factory.setAddress(InetAddress.getByName("127.0.0.1"));
    factory.setBaseDirectory(Files.createDirectories(root.resolve("tomcat")).toFile());
    var server = new ReasonerServer() { @Override public ReasonerService klabService() { return actor; } };
    new org.springframework.beans.DirectFieldAccessor(server).setPropertyValue("environment",
        new org.springframework.core.env.StandardEnvironment());
    var principal = new EngineAuthorization("local", "dashboard-test", TOKEN, Map.of(), List.of(), List.of(Role.ROLE_USER));
    var reader = new UserIdentityImpl();
    reader.setId("dashboard-test");
    reader.setUsername("dashboard-test");
    var userScope = new ServiceUserScope(reader, actor);
    if (dashboard) userScope.setPermissions(EnumSet.of(CRUDOperation.READ, CRUDOperation.ADMINISTER));
    principal.setScope(userScope);
    var web = factory.getWebServer(servlet -> {
      var context = new AnnotationConfigWebApplicationContext();
      context.register(Web.class);
      if (dashboard) context.register(DashboardWeb.class);
      context.addBeanFactoryPostProcessor(b -> {
        b.registerSingleton("reasonerServer",server);
        if (dashboard) {
          var capabilities = new KlabServiceController();
          new org.springframework.beans.DirectFieldAccessor(capabilities).setPropertyValue("instance",server);
          b.registerSingleton("serviceController",capabilities);
        }
      });
      var dispatch = servlet.addServlet("reasoner",new DispatcherServlet(context));
      dispatch.setLoadOnStartup(1); dispatch.addMapping("/");
      servlet.addFilter("testOwner",(request,response,chain) -> {
        var http = (HttpServletRequest) request;
        if (("Bearer "+TOKEN).equals(http.getHeader("Authorization"))) {
          chain.doFilter(new HttpServletRequestWrapper(http) {
            @Override public java.security.Principal getUserPrincipal() { return principal; }
          }, response);
        } else if (dashboard && "GET".equals(http.getMethod()) && (http.getRequestURI().startsWith("/public/")
            || http.getRequestURI().startsWith("/assets/") || Set.of("/ui/authorities","/klab-logo.svg","/favicon.svg").contains(http.getRequestURI()))) {
          chain.doFilter(request,response);
        }
        else ((HttpServletResponse)response).sendError(401);
      }).addMappingForUrlPatterns(EnumSet.of(DispatcherType.REQUEST),false,"/*");
    });
    web.start(); return web;
  }

  static String post(int port, String path, String mediaType, String body) throws Exception {
    var req = HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+path))
        .timeout(Duration.ofSeconds(30))
        .header("Authorization","Bearer "+TOKEN).header("Content-Type",mediaType)
        .POST(HttpRequest.BodyPublishers.ofString(body)).build();
    var response = CLIENT.send(req,HttpResponse.BodyHandlers.ofString());
    check(response.statusCode()==200, path + " HTTP " + response.statusCode() + " " + response.body());
    return response.body();
  }

  record PairCase(String target, String candidate, Authority.DistanceStatus expected) {}
  static int distance(int port, Concept target, Concept candidate) throws Exception {
    return Integer.parseInt(post(port, ServicesAPI.REASONER.DISTANCE, "application/json",
        JSON.writeValueAsString(new Semantics[]{target, candidate})));
  }

  static long elapsedMillis(long start) {
    return Duration.ofNanos(System.nanoTime() - start).toMillis();
  }

  static List<Map<String,Object>> thresholdExamples(ReasonerService actor, int port, Concept target) throws Exception {
    var entries = new YAMLMapper().readTree(RESOURCES.resolve("catalogs/" + CATALOGS.get("corine") + ".yaml").toFile())
        .required("entries");
    var source = entries.findParents("alias").stream().filter(e -> "111".equals(e.path("code").asText()))
        .findFirst().orElseThrow().required("rule");
    var results = new ArrayList<Map<String,Object>>();
    for (String minimum : List.of("0.75", "0.7499")) {
      ObjectNode rule = source.deepCopy();
      rule.remove("provenance");
      var measured = rule.required("criteria").findParents("observable").stream()
          .filter(c -> "landcover:ImperviousFraction".equals(c.path("observable").asText())).findFirst().orElseThrow();
      ((ObjectNode) measured).put("minimum", new java.math.BigDecimal(minimum)).put("minimumInclusive", true);
      var terminal = AuthorityIdentitySyntax.encode("LAND", "rule2:" + rule);
      var candidate = JSON.readValue(post(port, ServicesAPI.REASONER.RESOLVE_CONCEPT, "text/plain", terminal), Concept.class);
      check(candidate.is(SemanticType.AUTHORITY_IDENTITY) && !candidate.is(SemanticType.NOTHING), "Synthetic urban rule unresolved");
      var result = actor.authoritySemanticDistance(target, candidate);
      int http = distance(port, target, candidate);
      boolean admitted = minimum.equals("0.75");
      check(result.status() == (admitted ? Authority.DistanceStatus.COMPATIBLE : Authority.DistanceStatus.UNKNOWN)
          && result.distance() == (admitted ? 50 : -1) && (admitted ? http > 0 : http < 0),
          "Unexpected threshold admission for " + minimum + " " + result + " HTTP " + http);
      results.add(Map.of("candidateMinimum", minimum, "target", "corine/111", "provider", result, "httpDistance", http));
    }
    return results;
  }

  static void checkHierarchy(ReasonerService actor, KimConceptStatement statement, Concept enclosing,
      String root, Map<String,Integer> counts) {
    String urn = statement.getNamespace() + ":" + statement.getUrn();
    var concept = actor.resolveConcept(urn);
    check(concept != null && !concept.is(SemanticType.NOTHING), "Unresolved declaration " + urn);
    if (concept.is(SemanticType.IDENTITY) || concept.is(SemanticType.ATTRIBUTE)) {
      var actual = actor.lexicalRoot(concept);
      check(actual != null && root.equals(actual.getUrn()), urn + " expected lexical root " + root + ", got " + actual);
      counts.merge("predicateRootsChecked", 1, Integer::sum);
    }
    if (enclosing != null) {
      check(actor.is(concept, enclosing), urn + " should specialize " + enclosing.getUrn());
      counts.merge("enclosingParentsChecked", 1, Integer::sum);
      if (statement.getDeclaredParent() != null) {
        String other = statement.getDeclaredParent().getUrn();
        var parent = actor.resolveConcept(other);
        check(parent != null && !parent.is(SemanticType.NOTHING) && actor.is(concept, parent),
            urn + " should also specialize " + other);
        counts.merge("additionalParentsChecked", 1, Integer::sum);
      }
    }
    for (var child : statement.getChildren()) checkHierarchy(actor, child, concept, root, counts);
  }

  static List<Map<String,Object>> crosswalkExamples(int port) throws Exception {
    String path = ServicesAPI.REASONER.AUTHORITY_PREVIEW.replace("{authority}", "LAND").replace("{page}", "crosswalking");
    String describe = "{\"operation\":\"describe\"}";
    var info = JSON.readTree(post(port, path + "?refresh=true", "application/json", describe));
    check(info.path("catalogs").size() == 3, "Missing crosswalk catalogs");
    var report = new ArrayList<Map<String,Object>>();
    for (var pair : List.of(List.of("corine","111","igbp","13","COMPATIBLE","UNKNOWN"),
        List.of("corine","335","worldcover","70","COMPATIBLE","UNKNOWN"),
        List.of("corine","131","worldcover","50","INCOMPATIBLE","INCOMPATIBLE"))) {
      var query = JSON.createObjectNode().put("operation","matrix").put("revision",info.path("revision").asText())
          .put("basis","binding").put("sourceCatalog",CATALOGS.get(pair.get(0))).put("targetCatalog",CATALOGS.get(pair.get(2)))
          .put("sourceFilter",pair.get(1)).put("targetFilter",pair.get(3));
      var matrix = JSON.readTree(post(port,path,"application/json",query.toString()));
      var cell = matrix.at("/cells/0/0");
      check(matrix.at("/source/classes/0/code").asText().equals(pair.get(1))
          && matrix.at("/target/classes/0/code").asText().equals(pair.get(3)), "Wrong matrix window");
      query.put("operation","detail").put("sourceCode",pair.get(1)).put("targetCode",pair.get(3));
      var detail = JSON.readTree(post(port,path,"application/json",query.toString()));
      check(cell.at("/forward/status").asText().equals(pair.get(4)) && cell.at("/reverse/status").asText().equals(pair.get(5))
          && cell.at("/forward/status").equals(detail.at("/forward/status")) && cell.at("/reverse/status").equals(detail.at("/reverse/status"))
          && !detail.at("/exact/explanations").isEmpty(), "Unexpected crosswalk for " + pair + ": " + cell);
      report.add(Map.of("source",pair.get(0)+"/"+pair.get(1),"target",pair.get(2)+"/"+pair.get(3),"directions",cell,
          "evidence",detail.at("/exact/explanations")));
      query.set("policy", ((ObjectNode)info.get("policy")).deepCopy().put("admissionAlpha","0.625"));
      check(!JSON.readTree(post(port,path,"application/json",query.toString())).path("policyFingerprint")
          .equals(matrix.path("policyFingerprint")), "Local policy did not change");
    }
    check(info.equals(JSON.readTree(post(port,path+"?refresh=true","application/json",describe))), "Preview changed the binding");
    System.out.println("LAND_CROSSWALK " + JSON.writeValueAsString(report));
    return report;
  }

  static HttpResponse<byte[]> get(URI uri) throws Exception {
    return CLIENT.send(HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(30)).GET().build(),
        HttpResponse.BodyHandlers.ofByteArray());
  }

  static void checkDashboard(int port, String archiveHash) throws Exception {
    var base = URI.create("http://127.0.0.1:" + port + "/");
    var manifest = get(base.resolve("public/ui/config"));
    check(manifest.statusCode() == 200, "Dashboard HTTP " + manifest.statusCode());
    var config = JSON.readTree(manifest.body());
    var names = new HashSet<String>();
    for (var page : config.path("authorityPages")) {
      check("klab.authority.land".equals(page.path("providerUrn").asText()), "Unexpected provider " + page);
      var name = page.path("name").asText();
      check(names.add(name), "Duplicate authority page " + name);
      var path = "public/ui/components/klab.authority.land/sha256-" + archiveHash + "/land-" + name + ".js";
      check(config.path("modules").path(page.path("component").asText()).asText().equals(path), "Unpinned module for " + name);
      var asset = get(base.resolve(path));
      check(asset.statusCode() == 200 && asset.headers().firstValue("Content-Type").orElse("").contains("javascript")
          && Arrays.equals(asset.body(), Files.readAllBytes(RESOURCES.resolve("META-INF/klab/webui/land-"+name+".js"))),
          "Unexpected dashboard module for " + name);
      check(get(base.resolve(path.replace(archiveHash, "0".repeat(64)))).statusCode() == 404, "Served the wrong archive");
    }
    check(names.equals(Set.of("catalogs","crosswalking")), "Missing accepted authority pages: " + names);
    check(get(base.resolve("public/ui/components/klab.authority.land/sha256-"+archiveHash+"/unused.js")).statusCode() == 404,
        "Published an undeclared file");
    System.out.println("LAND_DASHBOARD pages=" + names + " publicModules=2 archiveSHA256=" + archiveHash);
  }

  static Map<String,Object> exercise(ReasonerService facade, ReasonerService actor, Path root,
      Worldview worldview, CapturedAuthorityCatalog captured, String archiveHash) throws Exception {
    var web = start(facade,root,true);
    try {
      int port = web.getPort();
      checkDashboard(port, archiveHash);
      if (Boolean.getBoolean("land.browser")) {
        try (var edits = new PublishedEditFixture(actor, root.resolve("crosswalk-edits"), worldview, captured)) {
          var browser = new ProcessBuilder("node", FIXTURE.resolve("crosswalking.browser.cjs").toString(),
              root.toString(), String.valueOf(port), String.valueOf(edits.port()));
          browser.environment().put("LAND_FIXTURE_SESSION",TOKEN);
          check(browser.inheritIO().start().waitFor() == 0, "Crosswalking browser checks failed");
        }
      }
      var concepts = new HashMap<String,Concept>();
      var coverage = new TreeMap<String,Integer>();
      var searchTotals = new TreeMap<String,Integer>();
      var distinct = new HashSet<String>();
      var codelists = JSON.readTree(post(port, ServicesAPI.REASONER.AUTHORITY_CODELISTS, "application/json",
          JSON.writeValueAsString(Map.of("authority", "LAND", "operation", "LIST")))).path("codelists");
      for (var family : CATALOGS.keySet().stream().sorted().toList()) {
        var yaml = new YAMLMapper().readTree(RESOURCES.resolve("catalogs/"+CATALOGS.get(family)+".yaml").toFile());
        int before = distinct.size();
        check(codelists.has("landcover." + family), "Missing published codelist for " + family);
        for (var e : yaml.path("entries")) {
          String alias = "landcover."+family+":"+e.get("alias").asText();
          var resolved = JSON.readValue(post(port,ServicesAPI.REASONER.RESOLVE_CONCEPT,"text/plain",alias),Concept.class);
          check(resolved.is(SemanticType.AUTHORITY_IDENTITY) && !resolved.is(SemanticType.NOTHING) && distinct.add(resolved.getUrn()),
              "Unresolved or duplicate alias: " + alias + " " + resolved.getUrn());
          check(distance(port, resolved, resolved) == 0, "Nonzero HTTP self-distance for " + alias);
          concepts.put(family+"/"+e.get("code").asText(),resolved);
        }
        coverage.put(family, distinct.size() - before);
        var query = new AuthoritySearchRequest("LAND", CATALOGS.get(family), null, 0, 20);
        var search = JSON.readValue(post(port, ServicesAPI.REASONER.AUTHORITY_SEARCH, "application/json",
            JSON.writeValueAsString(query)), AuthoritySearchResponse.class);
        check(search.status() == AuthoritySearchResponse.Status.OK && search.total() == coverage.get(family),
            "Catalog search for " + family + " returned " + search.status() + " with " + search.total() + " identities");
        searchTotals.put(family, search.total());
        System.out.println("LAND_HTTP catalog="+family+" resolved="+coverage.get(family)+" selfDistance=0 port="+port);
      }
      check(coverage.equals(Map.of("corine",44,"igbp",17,"worldcover",11)), "Coverage: "+coverage);
      var pairs = List.of(new PairCase("igbp/13","corine/111",Authority.DistanceStatus.COMPATIBLE),
          new PairCase("corine/111","igbp/13",Authority.DistanceStatus.UNKNOWN),
          new PairCase("worldcover/70","corine/335",Authority.DistanceStatus.COMPATIBLE),
          new PairCase("worldcover/50","corine/131",Authority.DistanceStatus.INCOMPATIBLE),
          new PairCase("igbp/5","corine/313",Authority.DistanceStatus.UNKNOWN));
      var report = new ArrayList<Map<String,Object>>();
      for (var pair : pairs) {
        var target = concepts.get(pair.target); var candidate = concepts.get(pair.candidate);
        int distance = distance(port,target,candidate);
        var result = actor.authoritySemanticDistance(target,candidate);
        System.out.println("LAND_HTTP target="+pair.target+" candidate="+pair.candidate+" distance="+distance+" provider="+result);
        boolean admitted = pair.expected == Authority.DistanceStatus.COMPATIBLE;
        check(result.status()==pair.expected && distance == (admitted ? 50 : -50)
            && result.distance() == (admitted ? 1 : -1), pair.toString());
        report.add(Map.of("target",pair.target,"candidate",pair.candidate,"httpDistance",distance,"provider",result));
      }
      var timings = new ArrayList<Long>();
      var before = actor.owl().compilationMetrics();
      for (int trial = 0; trial < 5; trial++) {
        long start = System.nanoTime();
        for (var pair : pairs) {
          int score = distance(port,concepts.get(pair.target),concepts.get(pair.candidate));
          check(score == (pair.expected==Authority.DistanceStatus.COMPATIBLE ? 50 : -50), "Unstable score " + pair);
        }
        timings.add(elapsedMillis(start));
      }
      var after = actor.owl().compilationMetrics();
      var deltas = new TreeMap<String,Long>();
      for (var key : List.of("reasonerCreations","actualFlushes","satisfiabilityQueries","entailmentQueries"))
        deltas.put(key, after.get(key) - before.get(key));
      timings.sort(Long::compare);
      System.out.println("LAND_WARM fivePairMedianMs="+timings.get(2)+" owlWork="+deltas);
      return Map.of("httpPort",port,"resolved",coverage,"catalogSearchTotals",searchTotals,"zeroSelfDistances",concepts.size(),
          "pairs",report,"fivePairWarmMedianMs",timings.get(2),"warmOwlWork25Requests",deltas,
          "thresholdCalibration", thresholdExamples(actor, port, concepts.get("corine/111")), "crosswalking", crosswalkExamples(port));
    } finally { web.stop(); }
  }

  static String rejectChangedWorldview(SemanticEnvironmentFactory factory, WorldviewImpl accepted) throws Exception {
    var changed = parse(true);
    // Only the configuration declaration changed. Reuse the same admitted component and exact binding.
    changed.setAuthorityBindings(accepted.getAuthorityBindings());
    var input = factory.capture(changed);
    check(input.beanStatus()==CandidatePublicationCoordinator.BeanStatus.VALID,input.diagnostics().toString());
    String reason;
    try {
      var result = factory.build(input,()->false);
      try (var rejected = result.state()) {
        check(result.logicalStatus()!=CandidatePublicationCoordinator.LogicalStatus.VALID,
            "Changed worldview was admitted");
        reason = String.join(" ",result.diagnostics());
      }
    } catch (RuntimeException failure) {
      var causes = new ArrayList<String>();
      for (Throwable cause = failure; cause != null; cause = cause.getCause()) causes.add(cause.toString());
      reason = String.join(" / ",causes);
    }
    check(reason.contains("landcover:ContinuousCoverage"), "Unexpected rejection: " + reason);
    return reason;
  }

  private static void run(String[] args) throws Exception {
    // Initialize the standard service runtime, including its native measurement unit service.
    org.integratedmodelling.klab.configuration.ServiceConfiguration.injectInstantiators();
    var root = Files.createDirectories(Path.of(args[1]).toAbsolutePath());
    var world = parse(false);
    var core = new TreeMap<String,byte[]>();
    for (var name : List.of("odo.owl","klab.owl","dc.owl"))
      try (var in = LandCoverLive.class.getResourceAsStream("/knowledge/"+name)) { core.put(name,Objects.requireNonNull(in,name).readAllBytes()); }
    Path archive = Path.of(args[0]).toRealPath();
    long start = System.nanoTime();
    var captured = bootstrap(world,archive,root,core);
    long producerMillis = elapsedMillis(start);
    var factory = new SemanticEnvironmentFactory(root.resolve("accepted"),core,Map.of(),Map.of(),captured);
    start = System.nanoTime();
    var input = factory.capture(world);
    check(input.beanStatus()==CandidatePublicationCoordinator.BeanStatus.VALID,input.diagnostics().toString());
    var scope = new SemanticEnvironmentScope(new CapturedSemanticSourceResolver(world).service());
    var options = ServiceStartupOptions.testOptions(KlabService.Type.REASONER);
    options.setDataDir(root.resolve("data").toFile());
    var facade = new ReasonerService(scope, options);
    scope.bind(facade);
    facade.enableCandidatePublication(factory);
    try (var runtime = facade.candidateRuntime()) {
      check(facade.authorityWebUi().isEmpty(), "Advertised pages before worldview publication");
      runtime.submit(world);
      check(runtime.awaitIdle(Duration.ofMinutes(2)) && runtime.status().logicalStatus()==CandidatePublicationCoordinator.LogicalStatus.VALID,
          "Publication failed: " + runtime.status().diagnostics());
      long restoredMillis = elapsedMillis(start);
      try (var lease = runtime.lease()) {
        var actor = lease.state().actor();
        check(facade.getComponentRegistry().getInstalledComponents(null).stream().noneMatch(c -> c.id().equals("klab.authority.land")),
            "The serving Reasoner has a local LAND installation");
        check(actor.capabilities(actor.serviceScope()).isConsistent(),"Worldview is not consistent");
        var rejected = rejectChangedWorldview(factory, world);
        System.out.println("LAND_REJECTED " + rejected);
        String archiveHash = hash(Files.readAllBytes(archive));
        var report = new TreeMap<String,Object>(exercise(facade,actor,root,world,captured,archiveHash));
        var hierarchy = new TreeMap<String,Integer>();
        var landcover = world.getOntologies().stream().filter(o -> "landcover".equals(o.getUrn())).findFirst().orElseThrow();
        for (var statement : landcover.getStatements())
          checkHierarchy(actor, statement, null, "landcover:" + statement.getUrn(), hierarchy);
        report.put("landcoverHierarchy", hierarchy);
        report.put("worldview",world.getUrn());
        report.put("archiveSha256",archiveHash);
        report.put("producerAndCaptureMs",producerMillis);
        report.put("freshActorBuildMs",restoredMillis);
        report.put("changedWorldviewRejection",rejected);
        JSON.writerWithDefaultPrettyPrinter().writeValue(root.resolve("results.json").toFile(),report);
      }
    }
  }

  public static void main(String[] args) {
    // The service runtime owns process-wide background executors. This runner owns its JVM.
    try {
      run(args);
    } catch (Throwable failure) {
      failure.printStackTrace();
      System.exit(1);
    }
    System.exit(0);
  }
}
