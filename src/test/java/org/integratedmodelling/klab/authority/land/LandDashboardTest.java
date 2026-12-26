package org.integratedmodelling.klab.authority.land;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.util.List;
import org.integratedmodelling.klab.api.services.KlabService;
import org.integratedmodelling.klab.extension.KlabComponent;
import org.integratedmodelling.klab.services.application.web.WebUiConfiguration;
import org.junit.jupiter.api.Test;
import org.pf4j.DefaultPluginDescriptor;
import org.pf4j.DefaultPluginManager;
import org.pf4j.PluginWrapper;

class LandDashboardTest {
  @Test void reasonerDiscoversThePackagedAuthorityTabs() {
    var descriptor = new DefaultPluginDescriptor() {
      @Override public String getVersion() { return "1.0.0"; }
      @Override public String getPluginId() { return "klab.authority.land"; }
    };
    var loader = KlabLandComponent.class.getClassLoader();
    var manager = new DefaultPluginManager(Path.of("target"));
    var component = new KlabLandComponent(new PluginWrapper(manager, descriptor, Path.of("."), loader));
    var dashboard = WebUiConfiguration.builder(KlabService.Type.REASONER);
    component.configureWebUi(dashboard);
    var pages = dashboard.build().authorityPages();
    assertEquals(List.of("catalogs", "crosswalking", "audit"),
        pages.stream().map(WebUiConfiguration.AuthorityPage::name).toList());
    assertEquals(new WebUiConfiguration.AuthorityPage(LandAuthority.URN, "audit", "Audit", "land-audit", 30),
        pages.get(2));
    for (var page : pages) {
      String asset = component.webUiModules().get(page.component());
      assertNotNull(asset, page.component());
      assertNotNull(loader.getResource(KlabComponent.WEB_UI_RESOURCE_ROOT + asset), asset);
    }
  }
}
