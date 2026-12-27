// Offline smoke test of the actual component bundle using EcosystemPreviewAudit responses.
// node tools/test-audit-ui.mjs [path-to-chromium]
import assert from "node:assert/strict";
import { mkdirSync, readFileSync } from "node:fs";
import { createRequire } from "node:module";
import { resolve } from "node:path";
import { fileURLToPath } from "node:url";
import { collect, match } from "../src/main/webui/land-audit.mjs";

const root=fileURLToPath(new URL("../",import.meta.url));
const dashboard=resolve(root,process.env.KLAB_DASHBOARD_UI || "../klab-services/klab.core.services/src/main/webui");
const host=createRequire(resolve(dashboard,"package.json"));
const {chromium}=host("playwright");
const dir=resolve(root,"target/stage13");
const read=name=>JSON.parse(readFileSync(resolve(dir,"preview",name+".json"),"utf8"));
const fixtures={descriptor:read("describe"),matrices:read("matrices"),details:read("details")};
// Check every reconstructed cell, including the triangles supplied by reverse decisions.
const info=fixtures.descriptor;
let cells=0, crossEvidence=0;
const reviewed=JSON.parse(readFileSync(resolve(root,"src/main/webui/eunis-review.json"),"utf8"));
const flagged=[];
for(const [i,a] of info.catalogs.entries()) for(const b of info.catalogs.slice(i)) {
  const block=fixtures.matrices[a.id][b.id];
  const pair=await collect(info,a,b,({sourceOffset:i,targetOffset:j})=>{
    const result={revision:info.revision,policyFingerprint:info.policyFingerprint,sourceOffset:i,targetOffset:j};
    for(const [key,lines] of Object.entries(block)) result[key]=lines.slice(i,i+info.pageRows)
      .map(line=>line.split(" ").slice(j,j+info.pageColumns).join(" "));
    return result;
  });
  for(const m of a===b?[pair[0]]:pair) {
    const truth=fixtures.matrices[m.source.id][m.target.id];
    assert.deepEqual(m.cells.map(row=>row.join(" ")),truth.forward);
    cells+=m.source.entries.length*m.target.entries.length;
    if(!m.evidence) continue;
    assert.deepEqual(m.evidence.cells.map(row=>row.join(" ")),truth.evidenceForward);
    if(a!==b) crossEvidence+=m.evidence.cells.reduce((n,row)=>n+row.filter(match).length,0);
    if(a===b && a.id==="eunis2021_terrestrial_pilot") {
      for(const [request,candidates] of Object.entries(reviewed)) for(const code of candidates) {
        const status=m.get(code,request);
        assert.equal(status,m.evidence.get(code,request));
        flagged.push(status);
      }
    }
  }
}
assert.deepEqual([cells,crossEvidence,flagged.length,flagged.filter(x=>x==="D").length,
  flagged.filter(x=>x==="?").length],[707281,887,76,17,59]);
const paths={
  "/vue.js":host.resolve("vue/dist/vue.runtime.esm-browser.prod.js"),
  "/audit.js":resolve(root,"src/main/resources/META-INF/klab/webui/land-audit.js"),
  "/theme.css":resolve(dashboard,"src/styles/theme.css")
};
const browser=await chromium.launch({executablePath:process.argv[2]||undefined,headless:true});
try {
  const page=await browser.newPage({viewport:{width:1170,height:800}});
  const errors=[];
  page.on("pageerror",err=>{errors.push(err.message);console.error(err.message);});
  page.setDefaultTimeout(7500);
  await page.route("**/*",route=>{
    const url=new URL(route.request().url());
    if(url.origin!=="http://audit.invalid") return route.abort();
    if(Object.hasOwn(paths,url.pathname)) return route.fulfill({path:paths[url.pathname]});
    return route.fulfill({contentType:"text/html",body:`<!doctype html><meta charset="utf-8">
      <meta name="viewport" content="width=device-width,initial-scale=1"><link rel="stylesheet" href="/theme.css">
      <style>body{margin:12px;background:var(--klab-background)}</style>
      <script type="importmap">{"imports":{"vue":"/vue.js"}}</script><div id="app"></div>`});
  });
  async function mount(bound) {
    await page.goto("http://audit.invalid/");
    await page.evaluate(async data=>{
      const {createApp}=await import("vue"), {default:Audit}=await import("/audit.js");
      function request(path,options) {
        if(path!=="api/v1/authority/ECOSYSTEM/preview/audit" || options.method!=="POST") throw Error(path);
        const q=JSON.parse(options.body), d=data.descriptor;
        if(q.operation==="describe") return d;
        if(q.revision!==d.revision) throw Error("Unexpected revision");
        if(q.operation==="detail") {
          const sample=data.details.find(r=>["sourceCatalog","targetCatalog","sourceCode","targetCode"].every(k=>r[k]===q[k]));
          if(!sample) throw Error("Missing detail sample");
          return sample.response;
        }
        if(q.operation!=="audit") throw Error(q.operation);
        const {sourceOffset:i,targetOffset:j}=q, block=data.matrices[q.sourceCatalog][q.targetCatalog];
        const page={revision:d.revision,policyFingerprint:d.policyFingerprint,sourceOffset:i,targetOffset:j};
        for(const [k,lines] of Object.entries(block)) page[k]=lines.slice(i,i+d.pageRows)
          .map(line=>line.split(" ").slice(j,j+d.pageColumns).join(" "));
        return page;
      }
      createApp(Audit,data?{context:{api:{request}},binding:{localId:"ECOSYSTEM"}}:{}).mount("#app");
    },bound?fixtures:null);
    await page.locator(".metrics").waitFor();
  }
  mkdirSync(dir,{recursive:true});
  async function shot(name) {
    assert.equal(await page.evaluate(()=>document.documentElement.scrollWidth>window.innerWidth),false,name);
    await page.screenshot({path:resolve(dir,name+".png")});
  }
  const button=name=>page.getByRole("button",{name,exact:true});
  const tab=name=>button(name).click();
  const text=async selector=>(await page.locator(selector).innerText()).replaceAll(",","");
  const metrics=async()=>text(".metrics");
  await mount(true);
  assert.match(await metrics(),/146 \/ 146[\s\S]*135 \/ 151[\s\S]*755/);
  await shot("coverage");
  await tab("Dependencies");
  assert.match(await metrics(),/690 \/ 690[\s\S]*151 \/ 151[\s\S]*118[\s\S]*3880/);
  const pending=page.waitForEvent("download");
  await tab("Export CSV");
  const csv=await pending;
  assert.equal(csv.suggestedFilename(),"ECOSYSTEM-dependencies.csv");
  assert.equal(readFileSync(await csv.path(),"utf8").split("\r\n").length,152);
  await shot("support");
  await page.getByLabel("Filter support").selectOption("single");
  assert.equal(await page.locator(".support tbody tr").count(),33);
  await page.getByLabel("Filter support").selectOption("all");
  await page.getByLabel("Find a dependency").fill("MarineSeagrass");
  await page.locator(".support tbody tr").first().locator("button").first().click();
  assert.match(await text("aside"),/MarineSeagrass/);
  await page.locator(".decisions button").first().click();
  await page.locator("dialog details").waitFor();
  assert.match(await text("dialog"),/M1\.1/);
  await shot("evidence");
  await tab("Close");
  await tab("Changes");
  await tab("Pin current pair");
  assert.match(await text(".baseline"),/0 changed cells/);
  await tab("Clear pin");
  await tab("All catalogs");
  assert.match(await metrics(),/25 \/ 25[\s\S]*707281[\s\S]*841 \/ 841/);
  await shot("overview");
  await page.locator(".summary tbody tr").first().locator("button").nth(2).click();
  await tab("Matrix");
  await page.getByLabel("Filter classes").fill("M1.1");
  await page.getByLabel("Filter requested classes").fill("MA522");
  await page.locator(".matrix tbody tr").filter({hasText:/^M1\.1 ·/}).locator("button").click();
  await page.getByRole("dialog").getByRole("button",{name:"Compare shared requests"}).click();
  await page.locator(".claims h4").waitFor();
  assert.match(await text(".claims"),/seagrass/i);
  await shot("shared");
  await tab("Close");
  await tab("Reverse direction");
  await tab("Rule evidence");
  assert.match(await metrics(),/468/);
  await tab("All catalogs");
  await page.locator(".summary tbody tr").nth(1).locator("button").nth(1).click();
  assert.match(await metrics(),/270 \/ 270[\s\S]*72438/);
  const filter=page.getByLabel("Filter native findings");
  await filter.selectOption("unresolved");
  assert.match(await text(".pagination"),/72438/);
  await tab("Next");
  assert.match(await text(".pagination"),/41–80/);
  await filter.selectOption("review");
  assert.match(await text(".pagination"),/of 76/);
  await filter.selectOption("pendingReview");
  assert.match(await text(".pagination"),/of 59/);
  await shot("review");
  await page.getByLabel("Filter classes").fill("N18");
  await page.locator(".issues button").first().click();
  await page.locator("dialog details").waitFor();
  assert.match(await text("dialog"),/Unresolved/);
  assert.match(await text("dialog"),/Stage 14 review · Scrub cover/);
  assert.equal(await button("Edit offered rule").isVisible(),true);
  assert.equal(await button("Edit requested rule").isVisible(),true);
  await shot("unknown");
  await page.keyboard.press("Escape");
  await tab("Matrix");
  await tab("Rule evidence");
  await tab("Next columns");
  await tab("Next rows");
  assert.ok(await page.locator(".matrix tbody button").count()<=768);
  await page.getByLabel("Filter classes").fill("Q46");
  await page.getByLabel("Filter requested classes").fill("Q42");
  await page.locator(".matrix tbody button").first().click();
  await page.locator("dialog details").waitFor();
  assert.match(await text("dialog"),/Contradiction/);
  await tab("Close");
  await page.setViewportSize({width:390,height:844});
  await tab("Self-consistency");
  await filter.selectOption("review");
  await shot("review-mobile");
  await tab("Dependencies");
  await shot("support-mobile");
  await page.evaluate(()=>document.documentElement.dataset.theme="dark");
  await tab("Coverage");
  await shot("coverage-dark-mobile");
  await page.setViewportSize({width:1170,height:800});
  await mount(false);
  assert.match(await metrics(),/17 \/ 20/);
  await tab("Dependencies");
  assert.match(await metrics(),/89 \/ 92/);
  await tab("All catalogs");
  assert.match(await metrics(),/16720[\s\S]*140 \/ 140[\s\S]*23/);
  assert.deepEqual(errors,[]);
  console.log("ECOSYSTEM provider replay and frozen LAND dashboard passed.");
} finally {
  await browser.close();
}
