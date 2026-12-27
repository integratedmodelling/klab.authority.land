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
const warming=(completed,total,sourceCatalog,targetCatalog)=>({state:"warming",completed,total,sourceCatalog,targetCatalog});
const get="get21_ecosystem_pilot", ecoShared="ecosystem_dependencies_v1";
const pages=(sourceCatalog,targetCatalog,completed,total)=>({sourceCatalog,targetCatalog,completed,total});
fixtures.descriptor.cache={...warming(0,833,get,ecoShared),pairs:[]};
// Replay the LAND selection against recorded directions without needing a running Reasoner.
const {matrices:recorded,...land}=JSON.parse(readFileSync(resolve(root,"src/main/webui/land-audit-reference.json"),"utf8"));
const wc="worldcover_2021_rules_v1", modis="igbp_modis61_rules_v1", shared="land_dependencies_v1";
const landFixtures={
  descriptor:{...land,pageRows:12,pageColumns:48,cache:{...warming(1,39,modis,shared),pairs:[pages(wc,shared,1,1)]}},
  matrices:Object.fromEntries([wc,modis,"corine_2018_rules_v1","nlcd_us_rules_v1"].map(id=>[id,{[shared]:{
    forward:recorded[id][shared],
    reverse:recorded[id][shared].map((_,row)=>recorded[shared][id].map(line=>line.split(" ")[row]).join(" "))
  }}]))
};
// Check every reconstructed cell, including the triangles supplied by reverse decisions.
const info=fixtures.descriptor;
let cells=0, crossEvidence=0;
const reviewed=JSON.parse(readFileSync(resolve(root,"src/main/webui/eunis-review.json"),"utf8"));
const flagged=[], readyPairs=[];
for(const [i,a] of info.catalogs.entries()) for(const b of info.catalogs.slice(i)) {
  const block=fixtures.matrices[a.id][b.id];
  let count=0;
  const pair=await collect(info,a,b,({sourceOffset:i,targetOffset:j})=>{
    count++;
    const result={revision:info.revision,policyFingerprint:info.policyFingerprint,sourceOffset:i,targetOffset:j};
    for(const [key,lines] of Object.entries(block)) result[key]=lines.slice(i,i+info.pageRows)
      .map(line=>line.split(" ").slice(j,j+info.pageColumns).join(" "));
    return result;
  });
  readyPairs.push(pages(a.id,b.id,count,count));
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
assert.equal(readyPairs.reduce((sum,p)=>sum+p.total,0),833);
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
  async function mount(data,checkProgress=false) {
    await page.goto("http://audit.invalid/");
    await page.evaluate(async ({data,checkProgress})=>{
      const {createApp}=await import("vue"), {default:Audit}=await import("/audit.js");
      const localId=data?.descriptor.domain==="ECOSYSTEM"?"ECOSYSTEM":"LAND";
      const route="api/v1/authority/"+localId+"/preview/audit";
      window.auditWindows=window.cacheChecks=window.descriptions=0;
      function request(path,options) {
        if(options.method!=="POST") throw Error(path);
        const q=JSON.parse(options.body), d=data.descriptor;
        if(path===route+"-status") {
          if(q.revision!==d.revision || Object.keys(q).length!==1) throw Error("Unexpected cache status payload");
          window.cacheChecks++;
          return new Promise((resolve,reject)=>{
            window.finishCacheCheck=state=>{
              delete window.finishCacheCheck;
              if(state==="error") return reject(Error("Status temporarily unavailable"));
              d.cache=state;
              resolve({revision:d.revision,cache:d.cache});
            };
          });
        }
        if(path!==route) throw Error(path);
        if(q.operation==="describe") {
          window.descriptions++;
          if(window.holdRevisionCheck) return new Promise(resolve=>{
            window.finishRevisionCheck=()=>resolve(d);
          });
          return {...d};
        }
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
        window.firstWindow??=[q.sourceCatalog,q.targetCatalog];
        window.auditWindows++;
        if(window.holdWindow || window.holdSource===q.sourceCatalog || (checkProgress && window.auditWindows<=2)) return new Promise(resolve=>{
          window.holdWindow=false;
          window.holdSource=null;
          window.heldPair=[q.sourceCatalog,q.targetCatalog];
          window.releaseWindow=()=>{
            delete window.releaseWindow;
            resolve(page);
          };
        });
        return page;
      }
      createApp(Audit,data?{context:{api:{request}},binding:{localId}}:{}).mount("#app");
    },{data,checkProgress});
    if(checkProgress) {
      const {pageRows,pageColumns}=fixtures.descriptor;
      for(const [offset,done] of [0,pageRows*pageColumns].entries()) {
        await page.waitForFunction(count=>window.auditWindows===count,offset+1);
        assert.match(await text('.empty [role="status"]'),/GET 2.1 .* ECOSYSTEM dependencies/);
        assert.deepEqual(await foreground.evaluate(el=>[el.value,el.max]),[done,146*151]);
        if(offset===0) {
          assert.equal(await text(".pair-status"),"Pair not cached yet");
          await page.waitForFunction(()=>!!window.finishCacheCheck);
          await page.evaluate(status=>window.finishCacheCheck(status),{
            ...warming(12,833,get,ecoShared),pairs:[pages(get,ecoShared,12,52)]
          });
          await page.locator(".pair-status").filter({hasText:"12 of 52 pages cached"}).waitFor();
          await shot("pair-partial");
          await page.waitForFunction(()=>!!window.finishCacheCheck);
          await page.evaluate(status=>window.finishCacheCheck(status),{
            ...warming(119,833,"eunis2021_terrestrial_pilot",ecoShared),
            pairs:[pages(get,ecoShared,52,52),pages("eunis2021_terrestrial_pilot",ecoShared,67,92)]
          });
          await page.locator(".pair-status").filter({hasText:"Pair cached on server"}).waitFor();
        }
        assert.equal(await text(".pair-status"),"Pair cached on server");
        assert.deepEqual(await background.evaluate(el=>[el.value,el.max]),[119,833]);
        assert.equal(await button("Export CSV").isDisabled(),true);
        await page.evaluate(()=>window.releaseWindow());
      }
    }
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
  const foreground=page.getByRole("progressbar",{name:"Class pairs compared"});
  const background=page.getByRole("progressbar",{name:"Background audit cache"});
  const readiness=page.getByRole("table",{name:"Catalog pair cache readiness"});
  const resultsGrid=page.getByRole("table",{name:"Catalog comparison results"});
  const pairCell=(a,b)=>resultsGrid.getByRole("button",{name:a+" to "+b+" "});
  const cacheLabel=cell=>cell.locator(".cache-label").innerText();
  async function releaseUntil(source) {
    await page.evaluate(id=>{
      window.holdSource=id;
      window.releaseWindow();
    },source);
    await page.waitForFunction(()=>!!window.releaseWindow);
    assert.equal(await button("Export CSV").isDisabled(),true);
    return page.evaluate(()=>window.heldPair);
  }
  async function pauseOverview(directions=2) {
    await page.evaluate(()=>window.holdWindow=true);
    await tab("All catalogs");
    await page.waitForFunction(()=>!!window.releaseWindow);
    assert.equal(await resultsGrid.getByRole("button").count(),25);
    assert.ok((await text(".overview-mode")).includes(directions+" of 25 directions measured"));
    assert.equal(await foreground.isVisible(),true);
    assert.equal(await button("Export CSV").isDisabled(),true);
    assert.equal(await page.locator(".metrics").count(),0);
  }
  async function resumeCancelled() {
    const count=await page.evaluate(()=>window.auditWindows);
    await page.evaluate(()=>{
      window.releaseWindow();
      return new Promise(resolve=>requestAnimationFrame(()=>resolve()));
    });
    assert.equal(await page.evaluate(()=>window.auditWindows),count);
    assert.equal(await readiness.count(),0);
    assert.equal(await resultsGrid.count(),0);
    assert.equal(await page.getByRole("alert").count(),0);
  }
  await mount(fixtures,true);
  assert.equal(await foreground.count(),0);
  const firstReport=await metrics();
  assert.match(await page.locator(".cache-status").innerText(),/14(?:[.,]\d+)?\s*%/);
  assert.equal(await text(".pair-status"),"Pair cached on server");
  assert.doesNotMatch(await page.getByLabel("Offered catalog")
    .locator('option[value="eunis2021_terrestrial_pilot"]').textContent(),/Cached/);
  await shot("cache-warming");
  await page.waitForFunction(()=>!!window.finishCacheCheck);
  await page.evaluate(pairs=>window.finishCacheCheck({state:"ready",completed:833,total:833,pairs}),readyPairs);
  await page.locator(".cache-status").filter({hasText:"Audit cache ready"}).waitFor();
  assert.equal(await metrics(),firstReport);
  assert.match(await page.getByLabel("Offered catalog")
    .locator('option[value="eunis2021_terrestrial_pilot"]').textContent(),/Cached/);
  assert.deepEqual(await page.evaluate(()=>[window.descriptions,window.auditWindows,window.cacheChecks]),[1,52,3]);
  await page.evaluate(()=>{
    window.holdRevisionCheck=true;
    window.dispatchEvent(new Event("focus"));
  });
  await page.waitForFunction(()=>!!window.finishRevisionCheck);
  assert.equal(await metrics(),firstReport,"Keep the current report visible while checking for changes");
  await page.evaluate(()=>{
    window.holdRevisionCheck=false;
    window.finishRevisionCheck();
  });
  assert.match(await metrics(),/146 \/ 146[\s\S]*135 \/ 151[\s\S]*755/);
  await shot("coverage");
  await tab("Dependencies");
  assert.match(await metrics(),/690 \/ 690[\s\S]*151 \/ 151[\s\S]*118[\s\S]*3880/);
  const pending=page.waitForEvent("download");
  await tab("Export CSV");
  const csv=await pending;
  assert.equal(csv.suggestedFilename(),"ECOSYSTEM-dependencies.csv");
  assert.equal(readFileSync(await csv.path(),"utf8").split("\r\n").length,152);
  assert.equal(await page.locator(".pair-status").count(),0);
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
  const sweepWindows=await page.evaluate(()=>window.auditWindows);
  await tab("Cache readiness");
  assert.equal(await readiness.locator("button.ready").count(),25);
  assert.equal(await button("Export CSV").isEnabled(),true);
  await shot("overview-ready");
  const overviewExport=page.waitForEvent("download");
  await tab("Export CSV");
  const downloaded=await overviewExport;
  assert.equal(downloaded.suggestedFilename(),"ECOSYSTEM-overview.csv");
  const rows=readFileSync(await downloaded.path(),"utf8").split("\r\n");
  assert.equal(rows.length,26);
  assert.ok(rows[2].endsWith(',"84","","","","1"'),"GET to terrestrial includes shared requests and evidence");
  await tab("Results");
  assert.equal(await page.evaluate(()=>window.auditWindows),sweepWindows);
  await page.locator(".summary tbody tr").first().locator("button").nth(2).click();
  await tab("Matrix");
  assert.match(await text(".legend"),/X · No match/);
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
  assert.equal(await text(".pair-status"),"Comparison cached on server");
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
  await mount(landFixtures);
  assert.equal(await page.getByLabel("Offered catalog").inputValue(),wc);
  assert.equal(await page.getByLabel("Requested catalog").inputValue(),shared);
  assert.deepEqual(await background.evaluate(el=>[el.value,el.max]),[1,39]);
  assert.match(await metrics(),/11 \/ 11/);
  assert.equal(await text(".pair-status"),"Pair cached on server");
  const option=id=>page.getByLabel("Offered catalog").locator('option[value="'+id+'"]').textContent();
  assert.doesNotMatch(await option(modis),/Cached/);
  await shot("cache-warming-mobile");
  await pauseOverview();
  const worldCover=pairCell("WorldCover","LAND dependencies");
  assert.equal(await worldCover.locator("strong").innerText(),"11 / 11");
  assert.equal(await cacheLabel(pairCell("CORINE","NLCD")),"Not cached yet");
  assert.equal(await page.locator(".scroll-hint").isVisible(),true);
  await worldCover.evaluate(el=>el.scrollIntoView({block:"nearest",inline:"start"}));
  assert.ok(await worldCover.evaluate(el=>{
    const row=el.closest("tr"), viewport=el.closest(".scroll").getBoundingClientRect();
    const box=el.getBoundingClientRect();
    return box.left>=row.querySelector("th").getBoundingClientRect().right && box.right<=viewport.right;
  }),"A scrolled pair must be visible beside the sticky row heading");
  await shot("overview-land-mobile");
  await page.waitForFunction(()=>!!window.finishCacheCheck);
  await page.evaluate(()=>{
    window.finishCacheCheck("error");
    return new Promise(resolve=>requestAnimationFrame(()=>resolve()));
  });
  assert.equal(await worldCover.locator("strong").innerText(),"11 / 11");
  assert.equal(await cacheLabel(pairCell("CORINE","NLCD")),"Cache unknown");
  await tab("Cache readiness");
  assert.equal(await readiness.locator("button.ready").count(),2);
  await tab("Results");
  await worldCover.click();
  assert.match(await metrics(),/11 \/ 11/);
  await resumeCancelled();
  assert.deepEqual(await page.evaluate(()=>[window.descriptions,window.auditWindows]),[1,2]);
  assert.equal(await text(".pair-status"),"Pair cached in this tab");
  await page.getByLabel("Offered catalog").selectOption(modis);
  await page.locator(".metrics").filter({hasText:"17 / 17"}).waitFor();
  assert.equal(await button("Export CSV").isEnabled(),true);
  await page.setViewportSize({width:1170,height:800});
  assert.match(await option(wc),/Cached/);
  assert.equal(await text(".pair-status"),"Pair cached in this tab");
  // A slow first dependency must not hide readiness for unrelated pairs.
  const terrestrial="eunis2021_terrestrial_pilot";
  await mount({...fixtures,descriptor:{...info,cache:{...warming(119,833,terrestrial,ecoShared),
    pairs:[pages(get,ecoShared,52,52),pages(terrestrial,ecoShared,67,92)]}}});
  // An inventory pair can be available before both shared comparisons.
  await page.getByLabel("Requested catalog").selectOption(terrestrial);
  await page.locator(".metrics").waitFor();
  const beforeSweep=await page.evaluate(()=>window.auditWindows);
  await pauseOverview(4);
  const inventories=pairCell("GET 2.1","EUNIS terrestrial");
  assert.match(await inventories.innerText(),/1 evidence match\b/);
  assert.doesNotMatch(await inventories.innerText(),/shared requests/);
  const partial=pairCell("EUNIS terrestrial","ECOSYSTEM dependencies");
  assert.equal(await pairCell("GET 2.1","ECOSYSTEM dependencies").locator("strong").innerText(),"146 / 146");
  assert.equal(await pairCell("ECOSYSTEM dependencies","GET 2.1").locator("strong").innerText(),"0 / 151");
  assert.equal(await cacheLabel(partial),"67 of 92 pages cached");
  assert.equal(await cacheLabel(pairCell("ECOSYSTEM dependencies","EUNIS terrestrial")),"67 of 92 pages cached");
  assert.equal(await cacheLabel(pairCell("GET 2.1","GET 2.1")),"Not cached yet");
  assert.deepEqual(await partial.locator("progress").evaluate(el=>[el.value,el.max]),[67,92]);
  const columns=()=>resultsGrid.locator("thead th").evaluateAll(items=>items.map(th=>th.offsetLeft));
  const before=await columns();
  await shot("overview-warming");
  await page.waitForFunction(()=>!!window.finishCacheCheck);
  await page.evaluate(state=>window.finishCacheCheck(state),{
    ...warming(181,833,"eunis2022_marine_pilot",ecoShared),
    pairs:[pages(get,ecoShared,52,52),pages(terrestrial,ecoShared,92,92),pages(get,get,37,37)]
  });
  await partial.filter({hasText:"Cached on server"}).waitFor();
  assert.equal(await resultsGrid.locator("button.ready").count(),3);
  assert.deepEqual(await columns(),before);
  assert.equal(await page.evaluate(()=>window.auditWindows),beforeSweep+1);
  // A status notification alone cannot fabricate results for a held page.
  await tab("Cache readiness");
  assert.equal(await readiness.locator("button.ready").count(),7);
  await tab("Results");
  assert.equal(await cacheLabel(partial),"Cached on server");
  assert.deepEqual(await releaseUntil(get),[get,get]);
  assert.equal(await partial.locator("strong").innerText(),"270 / 270");
  assert.equal(await pairCell("ECOSYSTEM dependencies","EUNIS terrestrial").locator("strong").innerText(),"0 / 151");
  assert.match(await text(".overview-mode"),/6 of 25 directions measured/);
  assert.match(await inventories.innerText(),/84 shared requests/);
  assert.equal(await cacheLabel(pairCell("GET 2.1","GET 2.1")),"Cached on server");
  const marine="eunis2022_marine_pilot";
  assert.deepEqual(await releaseUntil(marine),[marine,ecoShared]);
  assert.equal(await pairCell("GET 2.1","GET 2.1").locator("strong").innerText(),"Passed");
  assert.match(await text(".overview-mode"),/7 of 25 directions measured/);
  assert.deepEqual(await columns(),before);
  await page.evaluate(()=>document.documentElement.dataset.theme="dark");
  await shot("overview-updated-dark");
  await pairCell("GET 2.1","GET 2.1").click();
  await page.locator(".metrics").waitFor();
  assert.equal(await button("Self-consistency").getAttribute("aria-pressed"),"true");
  await resumeCancelled();
  // Only the opposite window layout is ready. The displayed reading must still be GET to shared.
  await mount({...fixtures,descriptor:{...info,cache:{state:"on-demand",completed:0,total:0,
    pairs:[pages(ecoShared,get,52,52),pages("eunis2012_inland_pilot",ecoShared,8,8)]}}});
  assert.deepEqual(await page.evaluate(()=>window.firstWindow),[ecoShared,get]);
  assert.equal(await text(".pair-status"),"Pair cached on server");
  assert.match(await option("eunis2012_inland_pilot"),/Cached/);
  assert.doesNotMatch(await option("eunis2021_terrestrial_pilot"),/Cached/);
  assert.match(await metrics(),/146 \/ 146[\s\S]*135 \/ 151[\s\S]*755/);
  await tab("Reverse direction");
  await page.locator(".metrics").waitFor();
  // Shared requests do not offer GET identities. The reverse decision is independent.
  assert.match(await metrics(),/0 \/ 151[\s\S]*0 \/ 146/);
  assert.equal(await page.evaluate(()=>window.auditWindows),52);
  await mount(null);
  assert.equal(await page.locator(".pair-status").count(),0);
  assert.equal(await page.locator(".cache-status").count(),0);
  assert.match(await metrics(),/17 \/ 20/);
  await tab("Dependencies");
  assert.match(await metrics(),/89 \/ 92/);
  await tab("All catalogs");
  assert.match(await metrics(),/16720[\s\S]*140 \/ 140[\s\S]*23/);
  assert.equal(await button("Cache readiness").count(),0);
  assert.deepEqual(errors,[]);
  console.log("ECOSYSTEM and LAND progressive results, pair readiness, cache progress, provider replay and frozen dashboard passed.");
} finally {
  await browser.close();
}
