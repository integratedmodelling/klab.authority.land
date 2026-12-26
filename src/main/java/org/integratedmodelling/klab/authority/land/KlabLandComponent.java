package org.integratedmodelling.klab.authority.land;

import java.util.Map;
import org.integratedmodelling.klab.extension.KlabComponent;
import org.integratedmodelling.klab.services.application.web.WebUiConfiguration;
import org.pf4j.PluginWrapper;

/** PF4J entry point required by the k.LAB component manager. */
public class KlabLandComponent extends KlabComponent {

  public KlabLandComponent(PluginWrapper wrapper) {
    super(wrapper);
  }

  @Override
  public void configureWebUi(WebUiConfiguration.Builder dashboard) {
    dashboard.authorityPage(LandAuthority.URN, "catalogs", "Catalogs", "land-catalogs", 10);
    dashboard.authorityPage(LandAuthority.URN, "crosswalking", "Crosswalking", "land-crosswalking", 20);
    dashboard.authorityPage(LandAuthority.URN, "audit", "Audit", "land-audit", 30);
  }

  @Override
  public Map<String, String> webUiModules() {
    return Map.of(
        "land-catalogs", "land-catalogs.js",
        "land-crosswalking", "land-crosswalking.js",
        "land-audit", "land-audit.js");
  }
}
