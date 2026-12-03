// Open the packaged provider page in the Reasoner's Vue dashboard against the loopback test service.
const path = require("node:path");
const { pathToFileURL } = require("node:url");
const { createRequire } = require("node:module");
const [dir, port, editPort] = process.argv.slice(2);
let editActive = false, delayMatrix;
const ui = path.resolve(process.env.KLAB_DASHBOARD_UI || "../klab-services/klab.core.services/src/main/webui");
const { chromium, expect } = createRequire(path.join(ui, "package.json"))("@playwright/test");
const normalize = p => p.split(path.sep).join("/");
const entry = normalize(path.join(ui, "land-dashboard-live.js"));
const hostVue = normalize(path.join(ui, "land-host-vue.js"));
const app = [
  'import {createApp,h} from "vue"; import {Quasar} from "quasar"; import FullPage from "/src/components/FullPageExtension.vue";',
  'import "quasar/dist/quasar.css"; import "/src/styles/theme.css"; import "/src/styles.css";',
  'const [config,capabilities]=await Promise.all(["/public/ui/config","/public/capabilities"].map(p=>fetch(p).then(r=>r.json())));',
  'const api={request:async(path,init)=>{const r=await fetch("/"+path,init); if(!r.ok) throw Error(r.status+" "+await r.text()); return r.json();}};',
  'const context={config,capabilities,auth:{ready:true,authenticated:true},api};',
  'createApp({render:()=>h(FullPage,{context,page:config.pages.find(p=>p.name==="authorities")})}).use(Quasar).mount("#app");',
].join("\n");
async function main() {
  const { createServer } = await import(pathToFileURL(path.join(ui, "node_modules/vite/dist/node/index.js")));
  const srv = await createServer({root:ui, configFile:path.join(ui,"vite.config.ts"), logLevel:"error", plugins:[{
    name:"live-land-crosswalking", enforce:"pre",
    resolveId(id) {
      if (id === "/land-dashboard-live.js") return entry;
      if (id === "/land-host-vue.js") return hostVue;
    },
    load(id) {
      if (id === entry) return app;
      if (id === hostVue) return 'export * from "vue";';
    },
    configureServer(server) {
      server.middlewares.use(async (req,res,next)=>{
        if (editActive && req.url.startsWith("/api/v1/authority/")) {
          try {
            const parts = [];
            for await (const chunk of req) parts.push(chunk);
            const body = Buffer.concat(parts).toString();
            const response = await fetch("http://127.0.0.1:"+editPort+req.url,{method:"POST",
              headers:{"Content-Type":"application/json",Authorization:"Bearer "+process.env.LAND_FIXTURE_SESSION}, body});
            const payload = await response.text();
            if (!response.ok) console.error("Edit fixture returned",response.status,payload);
            if (delayMatrix && JSON.parse(body).operation === "matrix") {
              const delay = delayMatrix; delayMatrix = undefined; await delay();
            }
            if (!res.destroyed) { res.writeHead(response.status,{"Content-Type":"application/json"}); res.end(payload); }
          } catch (e) { if (!res.destroyed) next(e); }
          return;
        }
        if (req.url === "/ui/authorities") {
          res.setHeader("Content-type","text/html");
          res.end('<!doctype html><html lang="en"><head><base href="/"><meta name="viewport" content="width=device-width, initial-scale=1"><script type="importmap">{"imports":{"vue":"/land-host-vue.js"}}</script></head><body><div id="app"></div><script type="module" src="/land-dashboard-live.js"></script></body></html>');
        } else next();
      });
    }
  }],server:{host:"127.0.0.1",port:0,proxy:{
    "/public/ui":"http://127.0.0.1:"+port,
    ...Object.fromEntries(["/public/capabilities","/api/v1/authority"].map(path=>[path,{
      target:"http://127.0.0.1:"+port, headers:{Authorization:"Bearer "+process.env.LAND_FIXTURE_SESSION}
    }]))
  }}});
  let browser;
  try {
    await srv.listen();
    browser = await chromium.launch({channel:"msedge",headless:true});
    const ctx = await browser.newContext({viewport:{width:1280,height:900}});
    const page = await ctx.newPage(), errors=[];
    page.on("pageerror", e=>errors.push(e.message));
    const url = "http://127.0.0.1:"+srv.httpServer.address().port+"/ui/authorities";
    await page.goto(url);
    const tab = (p,name) => p.getByRole("tab",{name,exact:true});
    await tab(page,"Crosswalking").click();
    const grid = page.getByRole("region",{name:"Crosswalk comparison matrix"});
    await expect(grid.locator("tbody tr")).toHaveCount(12,{timeout:45000});
    await expect(grid.locator("tbody tr").first().getByRole("button")).toHaveCount(8);
    const pairCount = page.getByRole("status").filter({hasText:"pairs with a non-UNKNOWN result across all pages"});
    await expect(pairCount).toContainText("of 748 pairs",{timeout:45000});
    const firstCount = await pairCount.textContent();
    await page.getByRole("button",{name:"Next target classes"}).click();
    await expect(page.getByRole("navigation",{name:"target class pages"})).toContainText("9–16");
    await expect(pairCount).toHaveText(firstCount);
    await page.getByRole("button",{name:"Expand to full page"}).click();
    await page.screenshot({path:path.join(dir,"crosswalking-matrix.png")});
    await page.getByRole("button",{name:"Exit full page"}).click();
    await page.getByRole("button",{name:"Next source classes"}).click();
    await expect(page.getByRole("navigation",{name:"source class pages"})).toContainText("13–24");
    await page.getByLabel("Filter source classes").fill("111");
    await page.getByLabel("Filter target classes").fill("13");
    const cell = grid.getByRole("button").first();
    await expect(cell).toHaveText("→",{timeout:30000});
    await expect(pairCount).toContainText("1 of 1 pairs");
    const hideUnknown = page.getByRole("checkbox",{name:"Hide pairs that are unknown in both directions"});
    await expect(hideUnknown).not.toBeChecked();
    await hideUnknown.check();
    await expect(cell).toHaveText("→");
    await page.getByLabel("Filter source classes").fill("313");
    await page.getByLabel("Filter target classes").fill("Mixed forests");
    await expect(page.getByText("All comparisons on this page are unknown in both directions.")).toBeVisible();
    await expect(pairCount).toContainText("0 of 1 pairs");
    await expect(grid).toHaveCount(0);
    await expect(page.getByRole("navigation",{name:"target class pages"})).toBeVisible();
    await hideUnknown.uncheck();
    await expect(cell).toHaveText("?");
    await page.getByLabel("Filter source classes").fill("111");
    await page.getByLabel("Filter target classes").fill("13");
    await expect(cell).toHaveText("→");
    await hideUnknown.check();
    await cell.click();
    const detail = page.getByRole("dialog",{name:"Match explanation"});
    await expect(detail).toContainText("Exact requirements without proof");
    await expect(detail).toContainText("Impervious Fraction");
    await page.screenshot({path:path.join(dir,"crosswalking-explanation.png")});
    await detail.getByRole("button",{name:"Close"}).click();
    await page.getByText("Mediation parameters",{exact:false}).first().click();
    const alpha = page.getByLabel("Admission alpha");
    const apply = page.getByRole("button",{name:"Apply and recalculate"});
    await expect(alpha).toHaveValue("0.5");
    await expect(apply).toBeDisabled();
    await alpha.fill("0.625");
    await expect(page.getByText("Unapplied changes",{exact:true})).toBeVisible();
    await page.getByText("Inspect local configuration",{exact:true}).click();
    const config = page.getByLabel("Local comparison configuration");
    if (JSON.parse(await config.inputValue()).mediation.admissionAlpha !== "0.5") throw Error("A draft changed the active policy");
    const recomputed = page.waitForResponse(r=>r.url().includes("/preview/crosswalking") &&
        r.request().postDataJSON()?.operation === "matrix" && r.request().postDataJSON().policy.admissionAlpha === "0.625");
    const recounted = page.waitForResponse(r=>r.url().includes("/preview/crosswalking") &&
        r.request().postDataJSON()?.operation === "summary" && r.request().postDataJSON().policy.admissionAlpha === "0.625");
    await apply.click();
    if (!(await recomputed).ok()) throw Error("Edited policy was rejected");
    if (!(await recounted).ok()) throw Error("Count did not use the edited policy");
    await expect(cell).toHaveText("→");
    await expect(page.getByText("Local parameters active",{exact:true})).toBeVisible();
    if (JSON.parse(await config.inputValue()).mediation.admissionAlpha !== "0.625") throw Error("Local configuration mismatch");
    await page.getByText("Inspect local configuration",{exact:true}).click();
    const steps = page.getByLabel("Precision steps");
    const previousSteps = await steps.inputValue();
    await steps.fill("0");
    await expect(apply).toBeDisabled();
    await expect(page.getByRole("alert")).toContainText("Use 4 to 40 precision steps");
    await expect(cell).toHaveText("→");
    await steps.fill(previousSteps);
    const tolerance = page.getByLabel("Half-width");
    const previousWidth = await tolerance.inputValue();
    await tolerance.fill("-1");
    const rejected = page.waitForResponse(r=>r.url().includes("/preview/crosswalking") &&
        r.request().postDataJSON()?.operation === "matrix" &&
        r.request().postDataJSON().policy.thresholdTolerances["land:ImperviousFraction"]?.halfWidth === "-1");
    await apply.click();
    if ((await rejected).status() !== 400) throw Error("Invalid policy was not rejected");
    await expect(page.getByRole("alert")).toContainText("Local mediation policy");
    await expect(cell).toHaveText("→");
    await tolerance.fill(previousWidth);
    await page.getByText("Mediation parameters",{exact:false}).first().click();
    await page.getByRole("button",{name:"Expand to full page"}).click();
    const full = page.getByRole("dialog",{name:"Full-page crosswalking"});
    await expect(full).toBeVisible();
    const width = await full.evaluate(d=>d.getBoundingClientRect().width);
    if (width < 1279) throw Error("Comparison did not expand to the full window");
    await cell.click();
    await expect(detail).toContainText("Source → target");
    await page.keyboard.press("Escape");
    await expect(detail).toBeHidden();
    await expect(full).toBeVisible();
    await page.screenshot({path:path.join(dir,"crosswalking-full.png")});
    await page.keyboard.press("Escape");
    await expect(full).toBeHidden();
    await expect(page.getByRole("button",{name:"Expand to full page"})).toBeFocused();
    await tab(page,"Codelists").click();
    const latest = page.waitForRequest(r=>r.url().includes("/preview/crosswalking?refresh=true"));
    await tab(page,"Crosswalking").click();
    await latest;
    await expect(cell).toHaveText("→");
    await expect(hideUnknown).toBeChecked();
    await hideUnknown.uncheck();
    await page.getByText("Mediation parameters",{exact:false}).first().click();
    await expect(alpha).toHaveValue("0.625");
    await page.getByText("Mediation parameters",{exact:false}).first().click();
    if (editPort) await testPublishedEdit(ctx, page, url, tab, grid, cell, detail);
    await page.getByText("Mediation parameters",{exact:false}).first().click();
    await page.getByRole("button",{name:"Reset to worldview"}).click();
    await expect(page.getByText("Worldview defaults active",{exact:true})).toBeVisible();
    await expect(alpha).toHaveValue("0.5");
    await page.getByText("Mediation parameters",{exact:false}).first().click();
    await page.getByLabel("Target catalog · columns").selectOption("worldcover_2021_rules_v1");
    await page.getByLabel("Filter source classes").fill("131");
    await page.getByLabel("Filter target classes").fill("50");
    await expect(cell).toHaveText("×",{timeout:30000});
    await cell.click();
    await expect(detail).toContainText("Excluded");
    await detail.getByRole("button",{name:"Close"}).click();
    await page.setViewportSize({width:390,height:844});
    await page.getByRole("button",{name:"Expand to full page"}).click();
    await expect(full).toBeVisible();
    if (await full.evaluate(d=>d.scrollWidth>d.clientWidth+1)) throw Error("Full-page comparison overflows on mobile");
    await page.screenshot({path:path.join(dir,"crosswalking-mobile.png")});
    if (errors.length) throw Error(errors.join("\n"));
    await testPublicationWhileOpen(ctx, "http://127.0.0.1:"+port+"/ui/authorities");
    console.log("LAND_BROWSER passed matrix, explanations, local recalculation, navigation refresh, and desktop/mobile full page");
  } finally { if(browser) await browser.close(); await srv.close(); }
}
async function testPublicationWhileOpen(ctx, url) {
  const page = await ctx.newPage();
  let published = false;
  try {
    await page.route("**/public/status", route=>route.fulfill({json:{available:true}}));
    await page.route("**/api/v1/authority/**", route=>route.continue({headers:{
      ...route.request().headers(), Authorization:"Bearer "+process.env.LAND_FIXTURE_SESSION
    }}));
    await page.route("**/public/capabilities", async route=>{
      if (published) return route.continue();
      await route.fulfill({json:{knowledgeRevision:0,authorityBindings:[],components:[]}});
    });
    await page.route("**/public/ui/config", async route=>{
      const actual = await (await route.fetch()).json();
      // Exercise the real shell in an anonymous test session without a Keycloak server.
      actual.pages.find(p=>p.name==="authorities").requiresAuthentication = false;
      if (!published) { actual.authorityPages = []; actual.modules = {}; }
      await route.fulfill({json:actual});
    });
    await page.goto(url);
    await expect(page.getByRole("heading",{name:"Authorities",exact:true})).toBeVisible();
    await expect(page.getByRole("tab",{name:"Crosswalking",exact:true})).toHaveCount(0);
    published = true;
    const crossing = page.getByRole("tab",{name:"Crosswalking",exact:true});
    await expect(crossing).toBeVisible({timeout:22000});
    await crossing.click();
    await expect(page.getByRole("region",{name:"Crosswalk comparison matrix"}).locator("tbody tr"))
        .toHaveCount(12,{timeout:45000});
    console.log("LAND_BROWSER packaged dashboard discovered Crosswalking after publication and displayed its matrix");
  } finally { await page.close(); }
}
async function testPublishedEdit(ctx, page, url, tab, grid, cell, detail) {
  let releaseOld, announceOld;
  const pending = new Promise(resolve => { releaseOld = resolve; });
  const held = new Promise(resolve => { announceOld = resolve; });
  editActive = true;
  let second;
  try {
    await tab(page,"Codelists").click();
    await tab(page,"Crosswalking").click();
    await expect(cell).toHaveText("→",{timeout:30000});
    await page.getByText("Mediation parameters",{exact:false}).first().click();
    const width = page.getByLabel("Half-width");
    const apply = page.getByRole("button",{name:"Apply and recalculate"});
    const baseline = await width.inputValue();
    await width.fill("2");
    await expect(cell).toHaveText("→");
    await apply.click();
    await expect(cell).toHaveText("↔",{timeout:30000});
    await width.fill(baseline);
    await apply.click();
    await expect(cell).toHaveText("→",{timeout:30000});
    await page.getByText("Mediation parameters",{exact:false}).first().click();
    // Keep an old matrix response in flight while leaving the first page.
    delayMatrix = async () => { announceOld(); await pending; };
    await page.getByLabel("Filter source classes").fill("Continuous urban fabric");
    await Promise.race([held, new Promise((_,reject) =>
      setTimeout(()=>reject(Error("The pending matrix was never requested")),30000).unref())]);
    await tab(page,"Codelists").click();
    // Also leave a second tab on the comparison to verify the save notification.
    second = await ctx.newPage();
    await second.goto(url);
    await tab(second,"Crosswalking").click();
    await second.getByLabel("Filter source classes").fill("111");
    await second.getByLabel("Filter target classes").fill("13");
    const otherCell = second.getByRole("region",{name:"Crosswalk comparison matrix"}).getByRole("button").first();
    await expect(otherCell).toHaveText("→",{timeout:30000});
    const row = page.getByRole("row").filter({hasText:"ContinuousUrbanFabric"});
    await row.getByRole("button",{name:"Edit rule"}).click();
    const form = page.locator("form.review");
    await form.getByText("Criteria",{exact:true}).click();
    const minimum = form.getByLabel("Minimum",{exact:true});
    await expect(minimum).toHaveValue("0.8");
    await minimum.fill("0.3");
    const committed = page.waitForResponse(r=>r.request().postDataJSON()?.operation==="UPDATE_DEFINITION");
    await form.getByRole("button",{name:"Save rule"}).click();
    if (!(await committed).ok()) throw Error("The new interpretation did not reach the disposable repository");
    await expect(form).toHaveCount(0);
    await tab(page,"Crosswalking").click();
    await expect(cell).toHaveText("=",{timeout:30000});
    releaseOld();
    await expect(grid.getByRole("button").first()).toHaveText("=");
    if (await second.evaluate(()=>document.hidden)) await second.bringToFront();
    await expect(otherCell).toHaveText("=",{timeout:30000});
    await page.bringToFront();
    await expect(cell).toHaveText("=");
    await cell.click();
    await expect(detail).toContainText("Match · distance 0");
    await detail.getByText("Source definition",{exact:false}).click();
    await expect(detail).toContainText("at least 0.3");
    await detail.getByRole("button",{name:"Close"}).click();
    await page.getByText("Mediation parameters",{exact:false}).first().click();
    await expect(page.getByLabel("Admission alpha")).toHaveValue("0.625");
    await page.getByText("Mediation parameters",{exact:false}).first().click();
    console.log("LAND_BROWSER_EDIT saved 0.80 → 0.30; one-way → equivalent in both tabs; local alpha 0.625 retained");
    // Keep CORINE on the non-default axis in the other tab while both names change in Git.
    await second.getByLabel("Source catalog · rows").selectOption("igbp_modis61_rules_v1");
    await second.getByLabel("Target catalog · columns").selectOption("corine_2018_rules_v1");
    await second.getByLabel("Filter source classes").fill("13");
    await second.getByLabel("Filter target classes").fill("111");
    await expect(otherCell).toHaveText("=",{timeout:30000});
    await tab(page,"Codelists").click();
    await page.getByRole("button",{name:"Rename codelist",exact:true}).click();
    await page.getByLabel("New codelist namespace").fill("land.cover");
    await page.getByRole("button",{name:"Save rename"}).click();
    await expect(page.getByLabel("Codelist",{exact:true})).toHaveValue("land.cover");
    await page.getByRole("button",{name:"Rename catalog",exact:true}).click();
    await page.getByLabel("New catalog name").fill("corine-reviewed");
    await page.getByRole("button",{name:"Save rename"}).click();
    await expect(page.getByRole("status")).toHaveText("Catalog renamed to corine-reviewed.");
    await tab(page,"Catalogs").click();
    await expect(page.getByText("corine-reviewed",{exact:true})).toBeVisible();
    await page.getByRole("button",{name:"Find classes"}).click();
    await expect(page.getByLabel("Search identities")).toHaveValue("corine-reviewed");
    await expect(page.getByRole("status")).toContainText("matches for “corine-reviewed”",{timeout:30000});
    await tab(page,"Crosswalking").click();
    await expect(page.getByLabel("Source catalog · rows").locator("option:checked")).toContainText("corine-reviewed");
    await expect(cell).toHaveText("=",{timeout:30000});
    await second.bringToFront();
    await expect(second.getByLabel("Target catalog · columns").locator("option:checked")).toContainText("corine-reviewed");
    await expect(otherCell).toHaveText("=",{timeout:30000});
    await page.bringToFront();
    console.log("LAND_BROWSER_RENAME land.cover / corine-reviewed; both matrix directions, saved axes and cell verdicts survived publication");
  } catch (error) {
    console.error("Edit scenario at failure:", (await page.locator("#app").innerText()).slice(-2200));
    throw error;
  } finally {
    releaseOld();
    if (second) await second.close();
    editActive = false; delayMatrix = undefined;
    await tab(page,"Codelists").click();
    await tab(page,"Crosswalking").click();
  }
}
main().catch(e=>{ console.error(e); process.exitCode=1; });
