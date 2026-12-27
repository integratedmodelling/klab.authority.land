// Offline smoke test of the bundled explorer and RuleDraftPreviewAudit fixtures.
// node tools/test-rule-editor-ui.mjs [path-to-chromium]
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { createRequire } from "node:module";
import { resolve } from "node:path";
import { fileURLToPath } from "node:url";
import { definition } from "../src/main/webui/rule-editor.mjs";

const root=fileURLToPath(new URL("../",import.meta.url));
const dir=resolve(root,"target/stage14/editor");
const dashboard=resolve(root,process.env.KLAB_DASHBOARD_UI || "../klab-services/klab.core.services/src/main/webui");
const host=createRequire(resolve(dashboard,"package.json"));
const {chromium}=host("playwright");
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
    if(url.pathname!=="/") return route.abort();
    return route.fulfill({contentType:"text/html",body:`<!doctype html><meta charset="utf-8">
      <meta name="viewport" content="width=device-width,initial-scale=1"><link rel="stylesheet" href="/theme.css">
      <style>body{margin:12px;background:var(--klab-background)}</style>
      <script type="importmap">{"imports":{"vue":"/vue.js"}}</script><div id="app"></div>`});
  });
  const dialog=page.locator("dialog.rule-editor");
  const button=name=>dialog.getByRole("button",{name,exact:true});
  const click=name=>button(name).click();
  const note=dialog.getByLabel("Interpretation note");
  const calls=()=>page.evaluate(()=>window.mock.commands.map(q=>q.operation));
  const forbidden=async name=>assert.ok(!(await button(name).isVisible()) || await button(name).isDisabled(),name);
  async function shot(name) {
    assert.ok(await dialog.evaluate(el=>el.scrollWidth<=el.clientWidth+1 &&
      el.getBoundingClientRect().right<=innerWidth+1 && el.getBoundingClientRect().left>=-1),name);
    await page.screenshot({path:resolve(dir,name+".png")});
  }
  async function mount(authority,admin,stale=false) {
    const read=name=>JSON.parse(readFileSync(resolve(dir,authority.toLowerCase()+"-"+name+".json"),"utf8"));
    const entry=read("edit"), info=read("describe"), report=read("test");
    assert.equal(report.checked,2*info.catalogs.reduce((n,c)=>n+c.entries.length,0)-1);
    await page.goto("http://audit.invalid/");
    await page.evaluate(async ({authority,admin,stale,entry,info,report,value})=>{
      const {createApp}=await import("vue"), {default:Audit}=await import("/audit.js");
      const mock=window.mock={commands:[],drafts:[],warnings:false};
      const {revision,policyFingerprint}=info;
      function request(path,options) {
        const q=JSON.parse(options.body);
        if(options.method!=="POST") throw Error("Unexpected request method");
        if(path==="api/v1/authority/codelists") {
          mock.commands.push(q);
          if(!admin || q.authority!==authority) throw Error("Unexpected editor command");
          const snapshot={revision:8,repository:{revision:"blob",writable:true}};
          if(q.operation==="LIST") return {...snapshot,
            policies:{sample:{listId:entry.sourceCatalog,entryEditor:authority==="LAND"}},
            codelists:{sample:{entries:[{code:"PublishedAlias",value:entry.entryId}]}}};
          if(q.namespace!=="sample" || q.alias!=="PublishedAlias") throw Error("Wrong publication target");
          if(q.operation==="GET_DEFINITION") return {...snapshot,editor:{value}};
          if(q.operation==="UPDATE_DEFINITION") {
            if(stale) throw Error("409 Codelists changed. Refresh before saving.");
            return {...snapshot,revision:9};
          }
          throw Error(q.operation);
        }
        if(path!=="api/v1/authority/"+authority+"/preview/audit") throw Error(path);
        if(q.operation==="describe") return q.published ? {...info,published:true} : info;
        if(q.revision!==revision) throw Error("Unexpected audit revision");
        if(q.operation==="audit") {
          // Navigation needs only correctly dimensioned pages. Replay real editor data below.
          const count=id=>info.catalogs.find(c=>c.id===id).entries.length;
          const {sourceOffset:i,targetOffset:j}=q;
          const line=Array(Math.min(info.pageColumns,count(q.targetCatalog)-j)).fill("?").join(" ");
          const forward=Array(Math.min(info.pageRows,count(q.sourceCatalog)-i)).fill(line);
          return {revision,policyFingerprint,sourceOffset:i,targetOffset:j,forward,reverse:forward};
        }
        if(q.sourceCatalog!==entry.sourceCatalog || q.sourceCode!==entry.sourceCode) throw Error("Wrong entry");
        if(q.operation==="edit") return entry;
        if(q.operation==="test") {
          mock.drafts.push(q.draft);
          return mock.warnings?report:{...report,repositoryRevision:q.published?"blob":null,
            changes:[],issues:[],warnings:[],lostCoverage:[],lostWitnesses:[]};
        }
        throw Error(q.operation);
      }
      const context={api:{request},capabilities:{permissions:admin?["ADMINISTER"]:[]}};
      createApp(Audit,{context,binding:{localId:authority}}).mount("#app");
    },{authority,admin,stale,entry,info,report,value:definition(entry.rule)});
    await page.locator(".metrics").waitFor();
    await page.getByLabel("Offered catalog").selectOption(entry.sourceCatalog);
    await page.getByLabel("Filter classes").fill(entry.sourceCode);
    await page.getByRole("button",{name:"Edit & test rule",exact:true}).click();
    assert.equal(await note.inputValue(),entry.rule.provenance.note);
    await forbidden("Review publication");
    return {entry,report,collision:JSON.parse(read("request").draft)};
  }
  async function testDraft(warnings=false) {
    await page.evaluate(value=>window.mock.warnings=value,warnings);
    await click("Test draft");
    await dialog.getByText("Comparisons tested",{exact:true}).waitFor();
    const tested=await page.evaluate(()=>window.mock.drafts.at(-1));
    return JSON.parse(tested);
  }

  const land=await mount("LAND",true);
  await shot("land-editor");
  // Recreate the 111 → 112 collision with the visible controls before replaying its impact.
  const cover=dialog.getByLabel("What covers the site?");
  const minimum=dialog.getByLabel("Minimum",{exact:true}), maximum=dialog.getByLabel("Maximum",{exact:true});
  await cover.selectOption(land.collision.composition);
  await minimum.fill("0.3");
  await maximum.fill("0.8");
  await dialog.getByLabel("Lower bound").selectOption("inclusive");
  await dialog.getByLabel("Upper bound").selectOption("inclusive");
  assert.deepEqual(await testDraft(true),land.collision);
  assert.ok((await dialog.innerText()).includes(land.report.issues[0].issue));
  assert.equal(await dialog.locator("article").count(),land.report.changes.length);
  await forbidden("Review publication");
  await shot("land-impact");
  await click("Back to rule");
  await cover.selectOption(land.entry.rule.composition);
  await minimum.fill("0.8");
  await maximum.fill("");
  await dialog.getByLabel("Lower bound").selectOption("exclusive");
  await note.fill("Rechecked the source guideline.");
  const clean=await testDraft();
  assert.equal(clean.provenance.note,"Rechecked the source guideline.");
  assert.equal(clean.criteria.children[1].minimum,0.8);
  assert.ok(await button("Review publication").isEnabled());
  await click("Back to rule");
  await note.fill("Updated the interpretation after review.");
  await forbidden("Review publication");
  const latest=await testDraft();
  assert.equal(latest.provenance.note,"Updated the interpretation after review.");
  assert.deepEqual(await calls(),[]);
  await click("Review publication");
  assert.deepEqual(await calls(),["LIST","GET_DEFINITION"]);
  await click("Publish rule");
  await dialog.getByText("Rule published",{exact:true}).waitFor();
  const publication=await page.evaluate(()=>window.mock.commands.at(-1));
  assert.deepEqual(await calls(),["LIST","GET_DEFINITION","UPDATE_DEFINITION"]);
  assert.equal(publication.expectedRevision,8);
  assert.deepEqual(JSON.parse(publication.definition),latest);

  await mount("ECOSYSTEM",true,true);
  await note.fill("Stale revision check.");
  await testDraft();
  await click("Review publication");
  await click("Publish rule");
  await dialog.getByRole("alert").waitFor();
  await forbidden("Review publication");
  assert.deepEqual(await calls(),["LIST","GET_DEFINITION","UPDATE_DEFINITION"]);
  await shot("ecosystem-conflict");

  await page.setViewportSize({width:390,height:844});
  const eco=await mount("ECOSYSTEM",false);
  await shot("ecosystem-editor-mobile");
  // Rebuild N1A's findings on N18, keeping the shared affinity group and the original source.
  const rows=dialog.locator("fieldset > .rule-condition > .children > .rule-condition");
  const desired=eco.collision.criteria.children;
  for(let i=await rows.count()-1;i>=desired.length;i--) await rows.nth(i).locator("button.remove").click();
  for(const [i,{predicate,present}] of desired.entries()) {
    if(!predicate) continue;
    const row=rows.nth(i);
    if(await row.locator("strong").first().getAttribute("title")!==predicate) {
      await row.getByRole("button",{name:"Change",exact:true}).click();
      await row.getByLabel("Search conditions").fill(predicate);
      await row.locator(".condition-choice").filter({hasText:predicate}).first().click();
    }
    await row.getByLabel("Presence").selectOption(present?"present":"absent");
  }
  assert.deepEqual(await testDraft(true),eco.collision);
  assert.ok((await dialog.innerText()).includes(eco.report.issues[0].issue));
  assert.match(await dialog.innerText(),/Rule evidence/);
  await shot("ecosystem-impact-mobile");
  await click("Close");
  await click("Discard draft");
  await page.getByRole("button",{name:"Edit & test rule",exact:true}).click();
  await note.fill("Revised after checking the field notes.");
  const tested=await testDraft();
  await forbidden("Review publication");
  const pending=page.waitForEvent("download");
  await click("Download draft");
  const file=await pending;
  assert.deepEqual(JSON.parse(readFileSync(await file.path(),"utf8")),tested);
  await click("Close");
  await click("Discard draft");
  await dialog.waitFor({state:"detached"});
  assert.deepEqual(await calls(),[]);
  assert.deepEqual(errors,[]);
  console.log("LAND and ECOSYSTEM rule editors passed offline replay.");
} finally {
  await browser.close();
}
