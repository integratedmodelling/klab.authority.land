package org.integratedmodelling.klab.services.reasoner.internal;

import static org.integratedmodelling.klab.services.reasoner.internal.LandCoverLive.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.integratedmodelling.klab.api.ServicesAPI;
import org.integratedmodelling.klab.api.data.Metadata;
import org.integratedmodelling.klab.api.knowledge.*;
import org.integratedmodelling.klab.api.knowledge.impl.WorldviewImpl;
import org.integratedmodelling.klab.api.services.Authority;
import org.integratedmodelling.klab.api.services.runtime.Notification;
import org.integratedmodelling.klab.services.reasoner.ReasonerService;
import org.integratedmodelling.klab.services.resources.lang.WorldviewAuthorityValidator;

/** Compare identical Resources source, ODO bytes and installed authority data on two hosts. */
public class ImodAuthoritiesLive {
  private record Probe(String terminal, String root) {}
  private static final String SPAIN = "UN.M49:[https://unstats.un.org/classifications/geo/M49/724]";

  private static final List<Probe> PROBES = List.of(
      new Probe("TAXA:[6MB3T]", "life:TaxonomicIdentity"),
      new Probe("CHEM:CID_962", "chemistry:ChemicalIdentity"),
      new Probe("WRB:LV", "soil:SoilType"),
      new Probe("soil.groups:Luvisol", "soil:SoilType"),
      new Probe(SPAIN, "geography:M49GeographicalIdentity"),
      new Probe("UN.ICC:[https://stats.fao.org/classifications/ICC/v1.1/1-01]", "agriculture:CropType"),
      new Probe("land.corine:ContinuousUrbanFabric", "land:LandCover"),
      new Probe("land.corine:UrbanFabric", "land:LandCover"),
      new Probe("ecosystems.get:LowlandRainforest", "ecology:Ecosystem"));

  private static Concept resolve(int port, String name) throws Exception {
    return JSON.readValue(post(port, ServicesAPI.REASONER.RESOLVE_CONCEPT, "text/plain", name), Concept.class);
  }

  private static Map<String,Object> probe(ReasonerService actor, Path work) throws Exception {
    var web = start(actor, work);
    var observations = new TreeMap<String,Object>();
    var concepts = new HashMap<String,Concept>();
    try {
      for (var request : PROBES) {
        var value = resolve(web.getPort(), request.terminal());
        check(value.is(SemanticType.AUTHORITY_IDENTITY) && !value.is(SemanticType.NOTHING), request.terminal());
        check(distance(web.getPort(), value, value) == 0, "Self distance: " + request.terminal());
        check(actor.is(value, actor.resolveConcept(request.root())), "Missing root " + request.root() + " for " + request.terminal());
        var parents = actor.parents(value).stream().map(Concept::getUrn).sorted().toList();
        observations.put(request.terminal(), Map.of("urn", value.getUrn(), "root", request.root(),
            "label", Objects.toString(value.getMetadata().get(Metadata.DISPLAY_LABEL), ""),
            "parents", parents, "selfDistance", 0));
        concepts.put(request.terminal(), value);
        System.out.println("IMOD_HTTP resolved " + request.terminal());
      }
      var human = concepts.get("TAXA:[6MB3T]");
      var water = concepts.get("CHEM:CID_962");
      var luvisol = concepts.get("WRB:LV");
      check(luvisol.getUrn().equals(concepts.get("soil.groups:Luvisol").getUrn()), "WRB alias drift");
      for (var alias : Map.of("society:Human",human,"chemistry:Water",water).entrySet()) {
        var named = resolve(web.getPort(), alias.getKey());
        check(actor.is(named,alias.getValue()) && actor.is(alias.getValue(),named), "Lost equivalence for " + alias.getKey());
        observations.put(alias.getKey(), Map.of("equivalentTo",alias.getValue().getUrn()));
      }
      var spain = concepts.get(SPAIN);
      check(actor.is(spain,actor.resolveConcept("geography:M49SelfGoverningIdentity")), "Lost M49 mapped boundary");
      observations.put("Spain boundary", "geography:M49SelfGoverningIdentity");
      var parent = concepts.get("land.corine:UrbanFabric");
      var child = concepts.get("land.corine:ContinuousUrbanFabric");
      var match = actor.authoritySemanticDistance(parent,child);
      check(match.status() == Authority.DistanceStatus.COMPATIBLE, "Lost entry hierarchy: " + match);
      observations.put("CORINE entry hierarchy", distance(web.getPort(), parent, child));
      var lists = JSON.valueToTree(actor.semanticCodelists());
      var mappings = new TreeMap<String,Object>();
      for (var binding : lists.properties()) {
        for (var namespace : binding.getValue().properties()) {
          var entries = new TreeMap<String,Object>();
          var definition = namespace.getValue();
          for (var entry : definition.get(2)) {
            var alias = namespace.getKey() + ":" + entry.get(0).asText();
            var value = resolve(web.getPort(), alias);
            check(value.is(SemanticType.AUTHORITY_IDENTITY) && !value.is(SemanticType.NOTHING),
                "Unresolved published alias " + alias);
            entries.put(alias, Map.of("code",entry.get(1),"urn",value.getUrn()));
          }
          mappings.put(namespace.getKey(), Map.of("binding",binding.getKey(),"root",definition.get(1),"aliases",entries));
          System.out.println("IMOD_HTTP namespace=" + namespace.getKey() + " aliases=" + entries.size());
        }
      }
      observations.put("publishedCodelists",mappings);
      return observations;
    } finally {
      web.stop();
    }
  }

  private static void run(String[] args) throws Exception {
    org.integratedmodelling.klab.configuration.ServiceConfiguration.injectInstantiators();
    var work = Files.createDirectories(Path.of(args[3]));
    byte[] source = Files.readAllBytes(Path.of(args[0]));
    var worlds = JSON.readValue(source, Worldview[].class);
    check(worlds.length == 1 && "imod".equals(worlds[0].getUrn()), "Expected the established imod worldview");
    var world = (WorldviewImpl) worlds[0];
    var catalog = CapturedAuthorityCatalog.readPersistent(Path.of(args[1]));
    var discovery = world.getNotifications().stream().map(Notification::getMessage).toList();
    // Re-run the real Resources authority validator with the verified local descriptor set.
    // Preserve every other diagnostic from the original export.
    if (world.getNotifications().removeIf(n -> n.getLevel() == Notification.Level.Error
        && n.getMessage().equals("Authority WRB at soil:SoilType: Missing authority provider descriptor")))
      world.setEmpty(false);
    WorldviewAuthorityValidator.validate(world, catalog.components());
    var bindings = world.getAuthorityBindings().stream().map(Worldview.AuthorityBinding::localId).sorted().toList();
    check(bindings.equals(List.of("CHEM","ECOSYSTEM","LAND","TAXA","UN.ICC","UN.M49","WRB")) && !world.isEmpty()
        && world.getNotifications().stream().noneMatch(n -> n.getLevel() == Notification.Level.Error),
        "Authority discovery: " + world.getNotifications());
    var imports = world.getOntologies().stream().flatMap(o -> o.getOwlImports().stream())
        .filter(i -> "odo".equals(i.getFirst())).map(i -> i.getSecond()).distinct().toList();
    check(imports.size() == 1, "Expected a single declared ODO locator");
    var core = new TreeMap<String,byte[]>();
    for (var name : List.of("klab.owl","dc.owl")) {
      try (var in = ImodAuthoritiesLive.class.getResourceAsStream("/knowledge/" + name)) {
        core.put(name, Objects.requireNonNull(in,name).readAllBytes());
      }
    }
    core.put("odo.owl", Files.readAllBytes(Path.of(args[2])));
    var factory = new SemanticEnvironmentFactory(work.resolve("actors"),core,Map.of("odo",imports.getFirst()),Map.of(),catalog);
    var input = factory.capture(world);
    check(input.beanStatus() == CandidatePublicationCoordinator.BeanStatus.VALID, input.diagnostics().toString());
    var result = factory.build(input, () -> false);
    try (var environment = result.state()) {
      check(result.logicalStatus() == CandidatePublicationCoordinator.LogicalStatus.VALID, result.diagnostics().toString());
      var report = new TreeMap<String,Object>();
      report.put("worldviewSha256",hash(source));
      report.put("catalogRevision",catalog.revision());
      report.put("odoSha256",hash(core.get("odo.owl")));
      report.put("ontologies",world.getOntologies().size());
      report.put("strategies",world.getObservationStrategies().size());
      report.put("bindings",bindings);
      report.put("originalResourcesDiagnostics",discovery);
      report.put("logicalStatus",result.logicalStatus());
      report.put("probes",probe(environment.actor(),work));
      JSON.writerWithDefaultPrettyPrinter().writeValue(work.resolve("imod.json").toFile(),report);
    }
  }

  public static void main(String[] args) {
    try {
      run(args);
    } catch (Throwable failure) {
      failure.printStackTrace();
      System.exit(1);
    }
    System.exit(0);
  }
}
