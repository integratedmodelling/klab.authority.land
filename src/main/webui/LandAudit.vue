<script setup>
import { computed, onMounted, onActivated, onDeactivated, onBeforeUnmount, ref, shallowReactive, shallowRef, watch } from "vue";
import reference from "./land-audit-reference.json";
import RuleEditor from "./RuleEditor.vue";
import terrestrialReview from "./eunis-review.json";
import terrestrialEvidence from "./eunis-evidence.json";
import { terrain } from "./land-audit-terrain.mjs";
import { analyze, checkRevision, collect, compare, csv, dependencies, epoch, frozen,
  commonSupport, ecosystemDependencies, match, outcome, overview, pairAvailability, pairKey, score, sharedCatalog, support, tone } from "./land-audit.mjs";

const props = defineProps(["context","provider","binding"]);
defineEmits(["search"]);
const binding = computed(() => props.binding?.localId);
const editing = shallowRef(null);
const revisionChanged = ref(false);
function editRule(catalog,code) {
  if(archived.value || !binding.value || editing.value) return;
  close();
  revisionChanged.value=false;
  editing.value={authority:binding.value, basis:basis.value, info:info.value,
    catalog, code, title:title(catalog), mode:modes[basis.value],
    titles:new Map(catalogs.value.map(c=>[c.id,title(c)]))};
}
function finishEditing() {
  editing.value=null;
  if(revisionChanged.value || !data.value) refresh();
}
const modes = {
  accepted:"Accepted binding", bundled:"Bundled review", published:"Repository preview",
  reference:"Frozen Stage 6 + NLCD"
};
const tabs = {all:"All catalogs", support:"Dependencies", atlas:"Coverage", peers:"Self-consistency", matrix:"Matrix", changes:"Changes"};
const basis = ref(binding.value ? "accepted" : "reference"), tab=ref("atlas");
const archived = computed(()=>basis.value==="reference");
const info=shallowRef(null), data=shallowRef(null), pinned=shallowRef(null);
const catalogs=computed(()=>info.value?.catalogs ?? []);
const eco=computed(()=>info.value ? info.value.domain==="ECOSYSTEM"
  : binding.value==="ECOSYSTEM" || props.binding?.rootIdentity==="ecology:Ecosystem");
const domain=computed(()=>eco.value?"ECOSYSTEM":"LAND");
const shared=computed(()=>sharedCatalog(catalogs.value));
const aggregate=computed(()=>tab.value==="all" || tab.value==="support");
const available=ref(false), busy=ref(""), problem=ref("");
const progress=shallowRef(null);
const sourceId=ref(""), targetId=ref(""), otherTarget=ref("");
const find=(list,id)=>list.find(c=>c.id===id);
const source=computed(()=>find(catalogs.value,sourceId.value));
const target=computed(()=>find(catalogs.value,targetId.value));
const same=computed(()=>sourceId.value===targetId.value);
const key=()=>pairKey(source.value,target.value);
const native=computed(()=>source.value?.kind==="native" && target.value?.kind==="native");
const label=c=>title(c)+" · "+c.entries.length;
const notice=computed(()=>({
  accepted: "Reasoner’s accepted definitions. "+(info.value && !shared.value
    ? "Choose Bundled review for the shared hierarchy." : ""),
  bundled: "Packaged rules evaluated against this worldview, including review candidates. The binding is unchanged.",
  published: "Repository definitions for the selected catalogs. A named profile can pin this revision.",
  reference: "Recorded decisions from "+reference.title+". No rules are being evaluated."
})[basis.value]);

const results=computed(()=>data.value && analyze(data.value));
const reverse=shallowRef(null);
const query=ref(""), columnQuery=ref(""), filter=ref("all"), byTarget=ref(false), active=ref("");
const columnPage=ref(0), evidenceView=ref(false);
const cell=shallowRef(null), modal=ref(null), detail=shallowRef(null), detailError=ref("");
const claims=shallowRef(null), checkingClaims=ref(""), claimsError=ref("");
let request, inspection, channel, timer, stamp;
const cache=shallowReactive(new Map());
const all=shallowRef(null), coverage=shallowRef(null);
let report=null, supportReport=null;
const shortNames = {
  corine_2018_rules_v1:"CORINE", igbp_modis61_rules_v1:"MODIS (IGBP)",
  worldcover_2021_rules_v1:"WorldCover", nlcd_us_rules_v1:"NLCD", [dependencies]:"LAND dependencies",
  get21_ecosystem_pilot:"GET 2.1", eunis2021_terrestrial_pilot:"EUNIS terrestrial",
  eunis2012_inland_pilot:"EUNIS inland", eunis2022_marine_pilot:"EUNIS marine",
  [ecosystemDependencies]:"ECOSYSTEM dependencies"
};
const title=c=>Object.hasOwn(shortNames,c.id)?shortNames[c.id]:c.title;
// The accepted cache belongs to one binding revision. A status check must never
// cancel the selected comparison, re-request its pages or fetch repository data.
const population=shallowRef(null), statusUnavailable=ref(false);
const monitorVisible=ref(!document.hidden);
const cacheState=computed(()=>statusUnavailable.value?"unavailable":population.value?.state);
function availability(a,b) {
  return pairAvailability(a,b,cache,statusUnavailable.value ? null : population.value);
}
function cacheStatus(a,b,name="") {
  const {local,server,pages}=availability(a,b);
  const cached=name ? name+" cached" : "Cached";
  if(server) return {ready:true,text:cached+" on server",
    detail:local?"Available in this tab and on the Reasoner.":"The Reasoner can serve both directions without recomputing them."};
  if(local) return {ready:true,text:cached+" in this tab",detail:"Available in this tab without another request."};
  if(statusUnavailable.value || !population.value?.pairs) return null;
  return {ready:false,pages,text:pages ? pages.completed+" of "+pages.total+" pages cached" :
    name ? name+" not cached yet" : "Not cached yet",
    detail:"The Reasoner still needs to prepare some comparison pages."};
}
const selectedCache=computed(()=>{
  if(aggregate.value || basis.value!=="accepted" || !source.value || !target.value) return null;
  return cacheStatus(source.value,target.value,same.value?"Comparison":"Pair");
});
function optionLabel(c,offered) {
  const selected=offered ? source.value : target.value;
  if(basis.value!=="accepted" || c===selected) return label(c);
  const a=offered ? c : source.value, b=tab.value==="peers" ? c : offered ? target.value : c;
  return label(c)+(a && b && availability(a,b).ready ? " · Cached" : "");
}
const cacheLabels={
  queued:"Audit cache queued", warming:"Preparing audit cache", ready:"Audit cache ready",
  "on-demand":"Audit cache fills on demand", partial:"Some comparisons will load on demand",
  failed:"Background caching stopped. Comparisons will load on demand.",
  unavailable:"Cache status unavailable"
};
const cacheDetail=computed(()=>{
  const item=population.value;
  if(!item?.total || statusUnavailable.value) return "";
  const from=find(catalogs.value,item.sourceCatalog), to=find(catalogs.value,item.targetCatalog);
  const pair=from && to && item.state==="warming" ? " · "+title(from)+" → "+title(to) : "";
  return item.completed.toLocaleString()+" of "+item.total.toLocaleString()+" audit pages ready"+pair;
});
watch([info,binding,basis],([descriptor,id,mode])=>{
  statusUnavailable.value=false;
  population.value=id && mode==="accepted" ? descriptor?.cache ?? null : null;
},{flush:"sync"});
watch([info,binding,basis,monitorVisible,editing],([descriptor,id,mode,shown,editor],_,cleanup)=>{
  if(!shown || editor || mode!=="accepted" || !id || !descriptor?.cache) return;
  const revision=descriptor.revision;
  const controller=new AbortController();
  let next, delay=2000;
  const stopped=()=>controller.signal.aborted || document.hidden || !monitorVisible.value ||
    editing.value || binding.value!==id || basis.value!==mode || info.value!==descriptor;
  function schedule() {
    if(["queued","warming"].includes(population.value?.state)) next=setTimeout(check,delay);
  }
  async function check() {
    if(stopped()) return;
    try {
      const current=await props.context.api.request("api/v1/authority/"+encodeURIComponent(id)+"/preview/audit-status",{
        method:"POST",signal:controller.signal,headers:{"Content-Type":"application/json"},
        body:JSON.stringify({revision})
      });
      if(stopped()) return;
      if(current.revision!==revision) { queueRefresh(); return; }
      if(!current.cache) throw Error("Missing cache status");
      population.value=current.cache;
      statusUnavailable.value=false;
      delay=2000;
    } catch(error) {
      if(stopped()) return;
      statusUnavailable.value=true;
      if(/^409\b/.test(error.message)) { queueRefresh(); return; }
      if(/^40[0134]\b/.test(error.message)) return;
      delay=Math.min(delay*2,30000);
    }
    schedule();
  }
  cleanup(()=>{clearTimeout(next); controller.abort();});
  schedule();
});
function visibilityChanged() {
  monitorVisible.value=visible && !document.hidden;
  queueRefresh();
}
// Only completed, revision-checked pairs enter the interim grid. Keep the final
// totals and export separate until every pair has been measured.
const interim=shallowReactive(new Map()), interimCoverage=shallowRef(null);
const cacheView=ref(false);
const building=computed(()=>tab.value==="all" && !!info.value && !archived.value && !all.value);
const grid=computed(()=>catalogs.value.map(a=>({a,items:catalogs.value.map(b=>{
  const s=(all.value?.cells ?? interim).get(pairKey(a,b));
  const pending=cacheView.value || (building.value && !s);
  const status=pending && basis.value==="accepted" ? cacheStatus(a,b) : null;
  const appearance=pending ? {pending:true,ready:status?.ready}
    : !s ? "" : s.failures || s.missing ? "no"
    : s.covered===a.entries.length ? "yes" : s.covered ? "maybe" : "";
  return {b,s,pending,status,appearance,sharedRequests:s ? common(a,b) : null};
})})));
function openPair(a,b,code) {
  sourceId.value=a.id;
  targetId.value=b.id;
  otherTarget.value=a===b ? (shared.value?.id ?? b.id) : b.id;
  changeTab(a===b ? "peers" : "atlas");
  if(code!=null) {
    byTarget.value=true;
    active.value=code;
    query.value=code;
  }
}
async function measure(a,b,controller,showProgress) {
  if(controller.signal.aborted) throw Error("Cancelled");
  if(archived.value) return [historical(a,b),historical(b,a)];
  const {local,reversed}=availability(a,b);
  if(local) return [cache.get(pairKey(a,b)),cache.get(pairKey(b,a))];
  showProgress(0,a.entries.length*b.entries.length);
  const [from,to]=reversed ? [b,a] : [a,b];
  const pairs=await collect(info.value,from,to,payload=>post(payload,controller),showProgress);
  if(controller.signal.aborted) throw Error("Cancelled");
  if(reversed) pairs.reverse();
  for(const item of pairs) remember(item);
  return pairs;
}
function clearCache() {
  cache.clear();
  report=null;
  supportReport=null;
}

function post(payload, controller, refresh=false) {
  controller.signal.throwIfAborted();
  const path="api/v1/authority/"+encodeURIComponent(binding.value)+"/preview/audit";
  return props.context.api.request(path+(refresh?"?refresh=true":""),{
    method:"POST",signal:controller.signal,includeProblemDetail:true,
    headers:{"Content-Type":"application/json"},
    body:JSON.stringify({...payload,published:basis.value==="published",bundled:basis.value==="bundled"})
  });
}
function close() {
  inspection?.abort();
  if (modal.value?.open) modal.value.close();
  cell.value=detail.value=null;
  claims.value=null;
  checkingClaims.value=claimsError.value="";
  detailError.value="";
}
function invalidate() {
  request?.abort();
  close();
  data.value=reverse.value=null;
  all.value=coverage.value=interimCoverage.value=null;
  interim.clear();
  cacheView.value=false;
  problem.value="";
  busy.value="";
  progress.value=null;
}
function resetFilter() {
  filter.value="all";
  query.value="";
  columnQuery.value="";
  evidenceView.value=false;
  active.value="";
}
function defaults(descriptor, reset) {
  const list=descriptor.catalogs;
  if (!list.length) throw Error("No executable catalogs in this selection.");
  const dep=sharedCatalog(list);
  const priorities=archived.value ? ["nlcd_us_rules_v1"] :
    ["worldcover_2021_rules_v1","igbp_modis61_rules_v1","get21_ecosystem_pilot"];
  const preferred=priorities.map(id=>find(list,id)).filter(Boolean);
  const a=(!reset && find(list,sourceId.value)) || preferred[0] || list.find(c=>c!==dep) || list[0];
  const b=(!reset && find(list,targetId.value)) || dep || preferred.find(c=>c!==a) || list.find(c=>c!==a) || a;
  sourceId.value=a.id;
  targetId.value=tab.value==="peers" ? a.id : b.id;
  if (reset) otherTarget.value=b.id;
  if(tab.value==="support" && (!dep || list.length<2)) tab.value="atlas";
}
function historical(a,b) {
  if(eco.value) return null;
  const x=find(reference.catalogs,a.id), y=find(reference.catalogs,b.id);
  return x && y ? frozen(reference,x,y) : null;
}
function remember(value) {
  cache.set(pairKey(value.source,value.target),value);
  // Keep the five-catalog sweep available for drill-down, bounded for custom bindings.
  let cost=0;
  for(const item of cache.values())
    cost+=item.source.entries.length*item.target.entries.length*(item.evidence?2:1);
  while(cache.size>32 || cost>1600000) {
    const first=cache.values().next().value;
    cost-=first.source.entries.length*first.target.entries.length*(first.evidence?2:1);
    cache.delete(pairKey(first.source,first.target));
  }
}
function reportProgress(controller,caption) {
  return (done,total)=>{
    if(controller.signal.aborted) return;
    busy.value=caption+" · "+done.toLocaleString()+" / "+total.toLocaleString()+" class pairs";
    progress.value={done,total};
  };
}
async function measureSupport(controller) {
  if(supportReport) return supportReport;
  const dep=shared.value;
  if(!dep) return null;
  const matrices=[];
  for(const c of catalogs.value) {
    if(c===dep) continue;
    const [value]=await measure(c,dep,controller,reportProgress(controller,title(c)+" → "+title(dep)));
    if(!value) return null;
    matrices.push(value);
  }
  if(controller.signal.aborted) throw Error("Cancelled");
  return supportReport=support(dep,matrices);
}
async function load({describe=false, reset=false, retry=true, refresh=false}={}) {
  clearTimeout(timer);
  invalidate();
  const controller=request=new AbortController();
  const stopped=()=>controller.signal.aborted;
  if(reset) {
    info.value=null;
    resetFilter();
    byTarget.value=false;
  }
  try {
    if (describe || !info.value) {
      busy.value="Checking catalog revisions…";
      const next=archived.value ? reference : await post({operation:"describe"},controller,refresh);
      if(stopped()) return;
      if(!archived.value) available.value=next.publishedAvailable;
      const nextStamp=epoch(binding.value,basis.value,next);
      if(stamp!==nextStamp) clearCache();
      stamp=nextStamp;
      defaults(next,reset && !sourceId.value);
      info.value=next;
    }
    if(tab.value==="support") {
      busy.value="Checking shared dependencies…";
      const result=await measureSupport(controller);
      if(!stopped()) coverage.value=result;
      return;
    }
    if(tab.value==="all") {
      busy.value="Checking all catalogs…";
      const full=report ?? await overview(catalogs.value,(a,b)=>measure(a,b,controller,
        reportProgress(controller,title(a)+" → "+title(b))),historical,(_done,_total,pair,links)=>{
          controller.signal.throwIfAborted();
          for(const [key,summary] of pair) interim.set(key,summary);
          interimCoverage.value=links;
        },availability);
      if(!stopped()) {
        report=all.value=full;
        coverage.value=supportReport=full.coverage;
        interim.clear();
        interimCoverage.value=null;
      }
      return;
    }
    const a=source.value, b=target.value;
    const [f,r]=await measure(a,b,controller,reportProgress(controller,title(a)+" → "+title(b)));
    if(stopped()) return;
    reverse.value=r;
    data.value=f;
  } catch(e) {
    if(stopped()) return;
    if(retry && String(e.message).startsWith("409")) {
      clearCache();
      return load({describe:true,refresh:true,retry:false});
    }
    problem.value=e.message || "Could not read the audit.";
  } finally { if(!stopped()) busy.value=""; }
}
function refresh() { return load({describe:true,refresh:basis.value==="published"}); }
function changeCatalog(side,id) {
  if(side==="source") sourceId.value=id;
  else targetId.value=id;
  if(tab.value==="peers") targetId.value=sourceId.value;
  else otherTarget.value=targetId.value;
  byTarget.value=false;
  resetFilter();
  load();
}
function swap() {
  [sourceId.value,targetId.value]=[targetId.value,sourceId.value];
  byTarget.value=false;
  resetFilter();
  load();
}
function changeTab(next) {
  if(tab.value===next) return;
  const previous=targetId.value;
  if(next==="peers") {
    if(!same.value) otherTarget.value=targetId.value;
    targetId.value=sourceId.value;
  } else if((tab.value==="peers" || aggregate.value) && next==="atlas" && same.value && find(catalogs.value,otherTarget.value)) {
    targetId.value=otherTarget.value;
  }
  tab.value=next;
  byTarget.value=false;
  resetFilter();
  if(previous!==targetId.value || aggregate.value || !data.value) load();
}
function queueRefresh() {
  if(!visible || archived.value || document.hidden || busy.value || cell.value || editing.value) return;
  clearTimeout(timer);
  // A background revision check should not replace a usable view with a wait screen.
  timer=setTimeout(async()=>{
    if(!visible || document.hidden || editing.value || cell.value || busy.value) return;
    if(!info.value || !(data.value || all.value || coverage.value)) return refresh();
    const controller=request=new AbortController();
    try {
      const current=await post({operation:"describe"},controller,basis.value==="published");
      if(controller.signal.aborted || cell.value || editing.value) return;
      available.value=current.publishedAvailable;
      if(epoch(binding.value,basis.value,current)!==stamp) refresh();
      else if(basis.value==="accepted") info.value=current;
    } catch {
      if(!controller.signal.aborted && !cell.value && !editing.value) refresh();
    }
  },100);
}
function changed(event) {
  if(event?.authority===binding.value && event.service===document.baseURI && !archived.value) {
    clearCache();
    if(editing.value) {revisionChanged.value=true;return;}
    invalidate();
    queueRefresh();
  }
}
const notification=e=>changed(e.detail);
watch([binding,basis],([id],[old])=>{
  if(editing.value) revisionChanged.value=true;
  if(id!==old) {
    pinned.value=null;
    sourceId.value=targetId.value=otherTarget.value="";
    available.value=false;
    const initial=id?"accepted":"reference";
    if(initial!==basis.value) {basis.value=initial; return;}
  }
  load({describe:true,reset:true,refresh:basis.value==="published"});
});
let visible=true;
onActivated(()=>{
  if(visible) return;
  visible=true;
  monitorVisible.value=!document.hidden;
  if(!editing.value) refresh();
});
onDeactivated(()=>{
  visible=false;
  monitorVisible.value=false;
  clearTimeout(timer);
  invalidate();
});
onMounted(()=>{
  load({describe:true,reset:true});
  window.addEventListener("focus",queueRefresh);
  window.addEventListener("pageshow",queueRefresh);
  document.addEventListener("visibilitychange",visibilityChanged);
  window.addEventListener("klab-authority-definitions",notification);
  try {
    channel=new BroadcastChannel("klab-authority-definitions");
    channel.onmessage=e=>changed(e.data);
  } catch { /* Focus and manual refresh also check the revision. */ }
});
onBeforeUnmount(()=>{
  clearTimeout(timer);
  invalidate();
  cache.clear();
  channel?.close();
  window.removeEventListener("focus",queueRefresh);
  window.removeEventListener("pageshow",queueRefresh);
  document.removeEventListener("visibilitychange",visibilityChanged);
  window.removeEventListener("klab-authority-definitions",notification);
});

const entry=(catalog,code)=>catalog?.entries.find(e=>e.code===code);
const name=(catalog,code)=>entry(catalog,code)?.label ?? code;
const contains=(item,q)=>[item?.code,item?.label,item?.alias].some(s=>s?.toLowerCase().includes(q));
const term=computed(()=>query.value.trim().toLowerCase());
const supportRows=computed(()=>coverage.value.rows.filter(r=>contains(r.entry,term.value)
  && (filter.value==="all" || (filter.value==="multiple" && r.sources>1) ||
    (filter.value==="single" && r.sources===1) || (filter.value==="none" && !r.sources))));
function common(a,b) {
  const c=coverage.value ?? interimCoverage.value;
  if(!c) return null;
  const i=c.columns.findIndex(x=>x.catalog.id===a.id), j=c.columns.findIndex(x=>x.catalog.id===b.id);
  if(i<0 || j<0 || i===j) return null;
  return c.rows.filter(r=>r.counts[i] && r.counts[j]).length;
}
const matrixRows=computed(()=>source.value.entries.filter(e=>contains(e,term.value)));
const matrixColumns=computed(()=>target.value.entries.filter(e=>contains(e,columnQuery.value.trim().toLowerCase())));
const matrixData=computed(()=>evidenceView.value && data.value?.evidence || data.value);
const displayed=computed(()=>matrixData.value===data.value ? results.value : analyze(matrixData.value));
const rowLimit=32, columnLimit=24;
const slice=(items,index,limit)=>items.slice(index*limit,(index+1)*limit);
const lookup=(a,b)=>matrixData.value.get(a,b);
const shown=computed(()=>byTarget.value?target.value:source.value);
const counterparts=computed(()=>byTarget.value?source.value:target.value);
const atlasRows=computed(()=>{
  if(!byTarget.value) return displayed.value.rows;
  return target.value.entries.map(e=>{
    const matches=source.value.entries.filter(a=>match(lookup(a.code,e.code)));
    return {entry:e,matches,strongest:matches,missingParents:[]};
  });
});
const visibleRows=computed(()=>atlasRows.value.filter(r=>contains(r.entry,term.value)
  && (filter.value==="all" || (filter.value==="gaps" ? !r.matches.length : r.matches.length))));
const selected=computed(()=>visibleRows.value.find(r=>r.entry.code===active.value) ?? visibleRows.value[0]);
const orient=(a,b)=>byTarget.value ? [b,a] : [a,b];
const decisions=computed(()=>{
  const row=selected.value;
  if(!row) return [];
  return counterparts.value.entries.map(e=>{
    const [a,b]=orient(row.entry.code,e.code);
    const token=lookup(a,b);
    const parent=match(token) && !row.strongest.includes(e);
    const rank=match(token)?(parent?1:0):token==="?"?2:token==="X"?3:4;
    return {e,a,b,token,parent,rank};
  }).sort((x,y)=>x.rank-y.rank || Number(x.token)-Number(y.token));
});
function viewTargets(next) {
  byTarget.value=next;
  resetFilter();
}
function focusEntry(code) {
  resetFilter();
  active.value=code;
}
function viewEvidence(enabled) {
  evidenceView.value=enabled;
  filter.value="all";
}
// Pinned Stage 11 directions only. Re-evaluate the selected revision, never import its verdicts.
const reviewNote=computed(()=>cell.value && same.value && source.value?.id==="eunis2021_terrestrial_pilot"
  ? terrestrialEvidence[cell.value.a+" "+cell.value.b] : null);
const reviewed=computed(()=>source.value.id!=="eunis2021_terrestrial_pilot" ? [] :
  Object.entries(terrestrialReview).flatMap(([b,offers])=>offers.flatMap(a=>{
    const token=data.value.get(a,b);
    return token==null ? [] : [{a,b,token,issue:terrestrialEvidence[a+" "+b]?.criterion ?? "Stage 11 review"}];
  })));
const nativeGroups=computed(()=>({
  pendingReview:reviewed.value.filter(item=>item.token==="?"),
  all:results.value.failures, overlaps:results.value.overlaps,
  unresolved:results.value.unresolvedPeers, conflicts:results.value.conflicts, review:reviewed.value
}));
const peers=computed(()=>{
  const group=native.value ? nativeGroups.value[filter.value] ?? [] : results.value.failures;
  if(!term.value && (native.value || filter.value==="all")) return group;
  const found=new Set(source.value.entries.filter(e=>contains(e,term.value)).map(e=>e.code));
  return group.filter(f=>(native.value || filter.value==="all" || filter.value===f.issue)
    && (found.has(f.a) || found.has(f.b)));
});
const peerKinds=computed(()=>new Set(results.value.failures.map(f=>f.issue)));
const pinActive=computed(()=>pinned.value?.key===key());
const before=computed(()=>pinActive.value ? pinned.value.matrix : historical(source.value,target.value));
const changes=computed(()=>{
  if(!before.value) return [];
  const membership=compare(before.value,data.value);
  if(!before.value.evidence || !data.value.evidence) return membership;
  const evidence=compare(before.value.evidence,data.value.evidence)
    .map(row=>({...row,change:"Evidence · "+row.change}));
  return membership.concat(evidence);
});
const changesShown=computed(()=>changes.value.filter(c=>(filter.value==="all" || filter.value===c.change)
  && (!term.value || [entry(source.value,c.a),entry(target.value,c.b),entry(before.value.source,c.a),
    entry(before.value.target,c.b)].some(e=>contains(e,term.value)))));
const list=computed(()=>tab.value==="peers"?peers.value:changesShown.value);
const page=ref(0), limit=40;
const pageItems=computed(()=>list.value.slice(page.value*limit,(page.value+1)*limit));
watch([query,filter,tab,data,pinned],()=>page.value=0);
watch([columnQuery,tab,data],()=>columnPage.value=0);
function pin() {
  pinned.value={key:key(),matrix:data.value,mode:modes[basis.value],revision:info.value.revision,
    policy:info.value.policyFingerprint};
}
async function compareRequests() {
  const ctrl=inspection, {a,b}=cell.value;
  checkingClaims.value="Checking shared requests…";
  claimsError.value="";
  try {
    const loadSource=c=>measure(c,shared.value,ctrl,(n,total)=>{
      if(!ctrl.signal.aborted) checkingClaims.value=title(c)+" · "+n.toLocaleString()+" / "+total.toLocaleString();
    });
    const [left]=await loadSource(source.value);
    const [right]=await loadSource(target.value);
    if(!ctrl.signal.aborted) claims.value=commonSupport(left,a,right,b);
  } catch(e) {
    if(ctrl.signal.aborted) return;
    if(String(e.message).startsWith("409")) {
      clearCache();
      return refresh();
    }
    claimsError.value=e.message;
  } finally { if(!ctrl.signal.aborted) checkingClaims.value=""; }
}
async function inspect(a,b) {
  close();
  cell.value={a,b,forward:data.value.get(a,b),reverse:reverse.value?.get(b,a),
    evidenceForward:data.value.evidence?.get(a,b),evidenceReverse:reverse.value?.evidence?.get(b,a)};
  modal.value.showModal();
  if(archived.value) return;
  const ctrl=inspection=new AbortController();
  try {
    const response=await post({operation:"detail",revision:info.value.revision,
      sourceCatalog:sourceId.value,targetCatalog:targetId.value,sourceCode:a,targetCode:b},ctrl);
    if(ctrl.signal.aborted) return;
    checkRevision(info.value,response);
    if(response.source.code!==a || response.target.code!==b) throw Error("Class selection changed.");
    detail.value=response;
  } catch(e) {
    if(ctrl.signal.aborted) return;
    if(String(e.message).startsWith("409")) {
      clearCache();
      return refresh();
    }
    detailError.value=e.message;
  }
}
function download() {
  const {revision,policyFingerprint,worldview,coverageComparison}=info.value;
  if(tab.value==="support" && coverage.value) {
    const {rows,columns}=coverage.value;
    return save([["basis","worldview","revision","policy","catalog","request","label","supporting_catalogs",
      ...columns.map(c=>c.catalog.id)], ...rows.map(r=>[basis.value,worldview,revision,policyFingerprint,
      shared.value.id,r.entry.code,r.entry.label,r.sources,...r.counts])],domain.value+"-dependencies.csv");
  }
  if(all.value) {
    const rows=[["basis","worldview","revision","policy","coverage","offered_catalog","requested_catalog",
      "offered","requested","covered","served","matches","failed_checks","missing_ancestors","changed_cells",
      "common_dependencies","evidence_containments","unresolved_memberships","contradictions","cross_catalog_evidence_matches"]];
    for(const {a,items} of grid.value) for(const {b,s,sharedRequests} of items) {
      rows.push([basis.value,worldview,revision,policyFingerprint,coverageComparison,a.id,b.id,
        a.entries.length,b.entries.length,s?.covered,s?.served,s?.matches,s?.failures,s?.missing,s?.changes,
        sharedRequests,s?.overlaps,s?.unresolved,s?.contradictions,s?.evidenceMatches]);
    }
    return save(rows,domain.value+"-overview.csv");
  }
  const rows=[["basis","worldview","revision","policy","coverage","offered_catalog","offered_code","offered_label",
    "requested_catalog","requested_code","requested_label","decision","distance","reverse","reverse_distance","finding",
    "evidence_forward","evidence_reverse","stage_11_review"]];
  const issues=new Map([...results.value.failures,...results.value.closure].map(f=>[JSON.stringify([f.a,f.b]),f.issue]));
  for(const finding of results.value.overlaps) {
    const k=JSON.stringify([finding.a,finding.b]);
    issues.set(k,[issues.get(k),finding.issue].filter(Boolean).join(" / "));
  }
  const review=new Set(same.value?reviewed.value.map(f=>JSON.stringify([f.a,f.b])):[]);
  for(const a of source.value.entries) for(const b of target.value.entries) {
    const f=data.value.get(a.code,b.code), r=reverse.value?.get(b.code,a.code);
    rows.push([basis.value,worldview,revision,policyFingerprint,coverageComparison,sourceId.value,a.code,a.label,
      targetId.value,b.code,b.label,outcome(f),match(f)?f:"",outcome(r),match(r)?r:"",issues.get(JSON.stringify([a.code,b.code])),
      data.value.evidence?.get(a.code,b.code),reverse.value?.evidence?.get(b.code,a.code),
      review.has(JSON.stringify([a.code,b.code]))?"yes":""]);
  }
  save(rows,domain.value+"-"+sourceId.value+"-to-"+targetId.value+".csv");
}
function save(rows,filename) {
  const link=document.createElement("a");
  link.href=URL.createObjectURL(new Blob([csv(rows)],{type:"text/csv;charset=utf-8"}));
  link.download=filename.replace(/[^a-z0-9._-]/gi,"_");
  link.click();
  setTimeout(()=>URL.revokeObjectURL(link.href),1000);
}
</script>
<template>
  <section class="audit" :aria-label="domain+' audit'">
    <header class="line heading">
      <h2>{{ domain }} audit</h2>
      <select aria-label="Rule source" v-model="basis">
        <option v-for="(text,id) in modes" :value="id" :key="id" :hidden="id==='reference' && eco"
          :disabled="id==='reference'?eco:(!binding || (id==='published' && !available))">{{ text }}</option>
      </select>
      <button type="button" v-if="!archived" @click="refresh">Refresh</button>
      <button type="button" :disabled="!data && !all && !coverage" @click="download" title="Export the full report, including filtered rows">Export CSV</button>
    </header>
    <div class="line caption">
      <p>{{ notice }}</p>
      <div v-if="population && cacheLabels[cacheState]" class="cache-status" :title="cacheDetail">
        <svg v-if="cacheState==='ready'" width="15" height="15" viewBox="0 0 16 16" aria-hidden="true">
          <path d="M2.5 8.5 6 12 13.5 4" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
        <span role="status">{{ cacheLabels[cacheState] }}</span>
        <template v-if="cacheState==='warming' && population.total">
          <progress aria-label="Background audit cache" :aria-valuetext="cacheDetail"
            :value="population.completed" :max="population.total"></progress>
          <strong>{{ Math.floor(100*population.completed/population.total) }}%</strong>
        </template>
      </div>
      <details v-if="info">
        <summary>{{ info.worldview }} · {{ info.coverageComparison.toLowerCase() }} · {{ info.revision.slice(0,8) }}</summary>
        <div class="fine">
          <div v-if="cacheDetail">{{ cacheDetail }}</div>
          <div>Revision <code>{{ info.revision }}</code></div>
          <div>Policy <code>{{ info.policyFingerprint }}</code></div>
          <div v-for="c in catalogs" :key="c.id"><strong>{{ c.id }}</strong> · {{ c.edition }} · {{ c.version }}</div>
        </div>
      </details>
    </div>

    <template v-if="info">
      <div class="line tabs" role="group" aria-label="Audit view">
        <button type="button" v-for="(text,id) in tabs" :key="id" :aria-pressed="tab===id"
          :disabled="id==='support' && (!shared || catalogs.length<2)" @click="changeTab(id)">{{ text }}</button>
      </div>
      <div v-if="!aggregate" class="selectors">
        <label>
          <span class="line catalog-label">
            {{ tab==='peers'?'Classification':'Offered catalog' }}
            <span v-if="selectedCache" class="pair-status" role="status" :title="selectedCache.detail">
              <svg v-if="selectedCache.ready" width="15" height="15" viewBox="0 0 16 16" aria-hidden="true">
                <path d="M2.5 8.5 6 12 13.5 4" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
              {{ selectedCache.text }}
            </span>
          </span>
          <select :aria-label="tab==='peers'?'Classification':'Offered catalog'" :value="sourceId" @change="changeCatalog('source',$event.target.value)">
            <option v-for="c in catalogs" :key="c.id" :value="c.id">{{ optionLabel(c,true) }}</option>
          </select>
        </label>
        <template v-if="tab!=='peers'">
          <button type="button" @click="swap" class="swap" :disabled="same" aria-label="Reverse direction" title="Reverse direction">⇄</button>
          <label>Requested catalog
            <select :value="targetId" @change="changeCatalog('target',$event.target.value)">
              <option v-for="c in catalogs" :key="c.id" :value="c.id">{{ optionLabel(c,false) }}</option>
            </select>
          </label>
        </template>
      </div>
    </template>
    <div v-if="busy" class="empty">
      <p role="status">{{ busy }}</p>
      <progress v-if="progress" aria-label="Class pairs compared" :max="progress.total" :value="progress.done"></progress>
      <progress v-else :aria-label="busy"></progress>
    </div>
    <p v-else-if="problem" role="alert" class="empty no">{{ problem }} <button type="button" @click="refresh">Retry</button></p>
    <template v-else-if="tab==='support' && coverage">
      <div class="metrics">
        <div><b>{{coverage.covered}} / {{coverage.total}}</b>Source classes covered</div>
        <div><b>{{coverage.served}} / {{coverage.rows.length}}</b>Dependencies served</div>
        <div><b>{{coverage.multiple}}</b>Served by multiple catalogs</div>
        <div><b>{{coverage.admissions.toLocaleString()}}</b>Directed matches</div>
      </div>
      <p class="explain">Each count shows how many source classes satisfy a shared request. Select a count to inspect those classes, or a catalog heading to check its coverage.</p>
      <div class="line tools">
        <input type="search" v-model="query" placeholder="Find a dependency" aria-label="Find a dependency">
        <select v-model="filter" aria-label="Filter support">
          <option value="all">All dependencies</option>
          <option value="multiple">Multiple catalogs</option>
          <option value="single">One catalog only</option>
          <option value="none">Unserved only</option>
        </select>
        <span class="muted">{{supportRows.length}} of {{coverage.rows.length}} dependencies</span>
      </div>
      <div v-if="supportRows.length" class="scroll" tabindex="0">
        <table class="matrix summary support">
          <thead><tr><th scope="col">Shared request</th><th scope="col">Catalogs</th>
            <th scope="col" v-for="c in coverage.columns" :key="c.catalog.id">
              <button type="button" @click="openPair(c.catalog,shared)">{{title(c.catalog)}}<small>{{c.covered}} / {{c.catalog.entries.length}} covered</small></button>
            </th>
          </tr></thead>
          <tbody><tr v-for="row in supportRows" :key="row.entry.code">
            <th scope="row" :title="row.entry.meaning">{{row.entry.label}}<small v-if="row.entry.alias!==row.entry.label">{{row.entry.alias}}</small></th>
            <td :class="!row.sources?'no':''">{{row.sources}} / {{coverage.columns.length}}</td>
            <td v-for="(c,i) in coverage.columns" :key="c.catalog.id">
              <button type="button" :class="row.counts[i]?'yes':''" @click="openPair(c.catalog,shared,row.entry.code)"
                :aria-label="title(c.catalog)+' → '+row.entry.label+' · '+row.counts[i]+' matches'">{{row.counts[i]}}</button>
            </td>
          </tr></tbody>
        </table>
      </div>
      <p class="empty" v-else>No dependencies fit these filters. <button type="button" class="link" @click="resetFilter">Show all</button></p>
    </template>
    <template v-if="all || building">
      <div v-if="all" class="metrics">
        <div><b>{{all.cells.size}} / {{catalogs.length ** 2}}</b>Directions measured</div>
        <div><b>{{all.evaluated.toLocaleString()}}</b>Decisions</div>
        <div><b>{{all.diagonal}} / {{catalogs.reduce((n,c)=>n+c.entries.length,0)}}</b>Zero self-distances</div>
        <div :class="all.issues?'no':'yes'"><b>{{all.issues}}</b>{{eco?'Membership failures':'Failed checks'}}</div>
      </div>
      <div v-if="basis==='accepted' || building" class="line overview-mode">
        <div v-if="basis==='accepted'" class="line segment" role="group" aria-label="All catalogs display">
          <button type="button" :aria-pressed="!cacheView" @click="cacheView=false">Results</button>
          <button type="button" :aria-pressed="cacheView" @click="cacheView=true">Cache readiness</button>
        </div>
        <p v-if="building && !cacheView" class="explain">
          <strong>{{interim.size}} of {{catalogs.length ** 2}} directions measured.</strong>
          <template v-if="basis==='accepted'"> Other cells show cache readiness.</template>
          <span v-if="catalogs.length>2" class="scroll-hint"> Scroll sideways for more catalogs.</span>
        </p>
        <p v-else-if="cacheView" class="explain">
          <span v-if="catalogs.length>2" class="scroll-hint">Scroll sideways for more catalogs. </span>
          Select a cell to open that comparison. The diagonal opens Self-consistency.
        </p>
      </div>
      <p v-if="all && !cacheView" class="explain">Read each row from offered to requested. Each cell counts offered classes with at least one match. The diagonal checks each catalog against itself.</p>
      <p v-if="all && !cacheView && eco" class="explain">Shared requests show interoperability even when neither inventory can assign the other’s native codes. Select a diagonal cell to review unresolved directions and evidence overlaps.</p>
      <div class="scroll" :class="{'cache-scroll':cacheView || building}">
        <table class="matrix summary" :class="{readiness:cacheView,building:building && !cacheView}"
          :style="{'--columns':catalogs.length+1}"
          :aria-label="cacheView?'Catalog pair cache readiness':'Catalog comparison results'">
          <thead><tr><th scope="col">Offered&nbsp;↓ &nbsp; Requested&nbsp;→</th>
            <th scope="col" v-for="c in catalogs" :key="c.id" :title="c.title">{{title(c)}}</th>
          </tr></thead>
          <tbody><tr v-for="{a,items} in grid" :key="a.id">
            <th scope="row" :title="a.title">{{title(a)}}</th>
            <td v-for="{b,s,pending,status,appearance,sharedRequests} in items" :key="b.id">
              <button v-if="pending || s" type="button" @click="openPair(a,b)"
                :class="appearance"
                :title="pending ? status?.detail : a.title+' → '+b.title">
                <span class="sr">{{title(a)}} to {{title(b)}} · </span>
                <template v-if="pending">
                  <span class="cache-label">{{status?.text ?? (basis==='accepted'?'Cache unknown':'Waiting for results')}}</span>
                  <progress v-if="status?.pages" aria-hidden="true" :value="status.pages.completed" :max="status.pages.total"></progress>
                </template>
                <template v-else>
                  <strong v-if="a===b">{{s.failures?s.failures+' failed':s.overlaps?'Review evidence':'Passed'}}</strong>
                  <template v-else><strong>{{s.covered}} / {{a.entries.length}}</strong>
                    <span v-if="s.evidenceMatches!=null">{{s.evidenceMatches}} evidence {{s.evidenceMatches===1?'match':'matches'}}</span>
                    <span v-else>{{s.matches}} {{s.matches===1?'match':'matches'}}</span>
                  </template>
                  <span v-if="s.unresolved!=null">{{s.unresolved.toLocaleString()}} unresolved</span>
                  <span v-if="s.overlaps!=null" :class="s.overlaps?'no':''">{{s.overlaps}} {{s.overlaps===1?'containment':'containments'}}</span>
                  <span v-if="sharedRequests!=null">{{sharedRequests}} shared {{sharedRequests===1?'request':'requests'}}</span>
                  <span v-if="s.missing">{{s.missing}} missing {{s.missing===1?'ancestor':'ancestors'}}</span>
                  <span v-if="s.changes">{{s.changes}} changed</span>
                  <span v-if="!eco && s.changes===null">No baseline</span>
                </template>
              </button>
              <span v-else class="muted">Unmeasured</span>
            </td>
          </tr></tbody>
        </table>
      </div>
      <p v-if="all && !cacheView && !archived && !eco" class="explain">{{all.changed}} changed cells across {{all.compared}} directions with a frozen baseline. Select a cell to explore its classes or failed checks.</p>
    </template>
    <p v-else-if="info && !data && !busy && !problem && !coverage" class="empty">{{archived?'This pair was never measured in the frozen reference.':'No shared comparison is available for this selection.'}}
      <button type="button" v-if="binding" @click="basis='bundled'">Evaluate bundled rules</button>
    </p>
    <template v-if="data">
      <div v-if="tab==='peers'" class="metrics">
        <div><b>{{ results.diagonal }} / {{ source.entries.length }}</b>Zero self-distances</div>
        <div><b>{{ results.hierarchy?results.strict:results.admitted }}</b>{{results.hierarchy?'Strict inclusions':'Admitted peers'}}</div>
        <div><b>{{ results.unresolved.toLocaleString() }}</b>Unresolved directions</div>
        <div :class="results.failures.length?'no':'yes'"><b>{{ results.failures.length }}</b>{{ native?'Membership failures':'Failed checks' }}</div>
      </div>
      <div v-if="data.evidence && (tab==='atlas' || tab==='matrix')" class="line segment interpretation" role="group" aria-label="Comparison basis">
        <button type="button" :aria-pressed="!evidenceView" @click="viewEvidence(false)">Class membership</button>
        <button type="button" :aria-pressed="evidenceView" @click="viewEvidence(true)">Rule evidence</button>
      </div>
      <div v-if="tab==='atlas' || tab==='matrix'" class="metrics">
        <div><b>{{ displayed.covered }} / {{ source.entries.length }}</b>Offered classes covered</div>
        <div :class="displayed.covered===source.entries.length?'yes':target.kind==='native'?'maybe':'no'"><b>{{ source.entries.length-displayed.covered }}</b>Uncovered classes</div>
        <div><b>{{ displayed.served.size }} / {{ target.entries.length }}</b>Requested classes served</div>
        <div><b>{{ displayed.rows.reduce((sum,r)=>sum+r.matches.length,0).toLocaleString() }}</b>{{evidenceView?'Evidence matches':'Directed matches'}}</div>
      </div>
      <p v-if="evidenceView" class="explain">These counts measure whether the offered findings satisfy the modeled diagnosis. A match here cannot establish native membership. Select a decision to compare both.</p>
      <p v-if="same && tab==='atlas'">Each class can satisfy itself. <button type="button" class="link" @click="changeTab('peers')">Check self-distances and peers</button></p>
      <p v-if="!same && !evidenceView && target.kind==='native' && tab!=='changes'" class="explain">A native code requires its own identity or declared lineage. Shared findings alone leave membership unresolved.
        <button v-if="shared" type="button" class="link" @click="changeTab('support')">Compare shared requests</button>
      </p>
      <p v-if="results.closure.length" class="no">
        {{ results.closure.length }} missing ancestor matches
        <button type="button" class="link" v-for="item in results.closure" :key="item.a+' '+item.b" @click="inspect(item.a,item.b)">{{ item.a }} → {{ item.b }}</button>
      </p>
      <p v-if="tab==='peers' && native" class="explain">
        {{results.contradictions}} directions have an explicit contradiction. {{results.overlaps.length}} unrelated directions meet the other class’s entire modeled diagnosis.
        Unresolved membership prevents substitution and leaves disjointness open. Use the filter to inspect these directions.
      </p>
      <p v-else-if="tab==='peers'" class="explain">
        {{results.hierarchy
          ? "Each class must match itself at zero and admit every declared ancestor at positive distance. Other admissions fail. Unresolved unrelated pairs are allowed."
          : "Each class must match itself at zero. Every other direction must be refused. Both admissions and unresolved peers count as failures."}}
        {{ results.contradictions }} contradictions among different classes.
      </p>
      <div v-if="tab==='changes'" class="baseline">
        <div class="line">
          <strong>{{pinActive?'Pinned comparison':eco?'Compare revisions':'Frozen Stage 6 + NLCD'}}</strong>
          <button type="button" v-if="!archived" @click="pin">{{pinned?'Replace pin':'Pin current pair'}}</button>
          <button type="button" v-if="pinned" @click="pinned=null">Clear pin</button>
        </div>
        <p v-if="pinned"><span v-if="!pinActive">Pin for another pair · </span>{{pinned.matrix.source.title}} → {{pinned.matrix.target.title}}
          · {{pinned.mode}} · {{pinned.revision.slice(0,12)}} · {{pinned.policy===info.policyFingerprint?'Same policy':'Different policy fingerprint'}}</p>
        <p v-if="archived && !pinActive">Select a current rule source to compare it with this reference.</p>
        <p v-else-if="!before">No historical comparison for this pair. Pin a measurement to compare across refreshes while this page stays open.</p>
        <p v-else>{{changes.length}} changed {{native?'decisions':'cells'}}. Comparisons align by catalog ID and code. Rule, worldview or policy changes can all affect decisions.</p>
      </div>

      <div class="line tools" v-if="tab!=='changes' || (before && (!archived || pinActive))">
        <div v-if="tab==='atlas'" class="line segment" role="group" aria-label="Browse classes">
          <button type="button" :aria-pressed="!byTarget" @click="viewTargets(false)">Offered</button>
          <button type="button" :aria-pressed="byTarget" @click="viewTargets(true)">Requested</button>
        </div>
        <input type="search" v-model="query" :placeholder="tab==='matrix'?'Find an offered class':'Find a class or code'" aria-label="Filter classes">
        <input v-if="tab==='matrix'" type="search" v-model="columnQuery" placeholder="Find a requested class" aria-label="Filter requested classes">
        <select v-if="tab==='atlas'" v-model="filter" aria-label="Filter coverage">
          <option value="all">All classes</option><option value="gaps">{{byTarget?'Unserved only':'Uncovered only'}}</option>
          <option value="matches">With matches</option>
        </select>
        <select v-else-if="tab==='peers' && native" v-model="filter" aria-label="Filter native findings">
          <option value="all">Membership failures ({{results.failures.length}})</option>
          <option value="overlaps">Evidence containments ({{results.overlaps.length}})</option>
          <option value="unresolved">Unresolved memberships ({{results.unresolvedPeers.length.toLocaleString()}})</option>
          <option value="conflicts">Contradictions ({{results.conflicts.length}})</option>
          <option v-if="reviewed.length" value="review">Stage 11 review ({{reviewed.length}})</option>
          <option v-if="reviewed.length" value="pendingReview">Still unresolved in review ({{nativeGroups.pendingReview.length}})</option>
        </select>
        <select v-else-if="tab==='peers'" v-model="filter" aria-label="Filter failed checks">
          <option value="all">All failed checks</option>
          <option v-for="kind in peerKinds" :key="kind">{{kind}}</option>
        </select>
        <select v-else-if="tab==='changes'" v-model="filter" aria-label="Filter changes">
          <option value="all">All changes</option>
          <option v-for="kind in new Set(changes.map(c=>c.change))" :key="kind">{{kind}}</option>
        </select>
        <span v-if="tab==='atlas'" class="muted">{{visibleRows.length}} of {{shown.entries.length}} classes</span>
      </div>

      <template v-if="tab==='atlas'">
        <div v-if="selected" class="workspace" :class="{habitats:eco}">
          <div v-if="eco" class="habitat-list">
            <button type="button" v-for="r in visibleRows" :key="r.entry.code" :aria-pressed="selected===r" @click="active=r.entry.code">
              <code v-if="shown.kind!=='shared'">{{r.entry.code}}</code>
              <span>{{r.entry.label}}</span>
              <span class="badge" :class="r.matches.length?'yes':target.kind==='native'?'maybe':'no'">
                {{r.matches.length}} <span class="sr">matches</span>
              </span>
            </button>
          </div>
          <div v-else class="tiles">
            <button type="button" v-for="r in visibleRows" :key="r.entry.code" class="tile"
              :aria-pressed="selected===r" :class="{gap:!r.matches.length}"
              @click="active=r.entry.code">
              <span class="line upper">
                <code :title="r.entry.code">{{ r.entry.code }}</code>
                <span class="badge" :class="r.matches.length?'yes':'no'">{{ r.matches.length || 'Gap' }}<span v-if="r.matches.length" class="sr">{{r.matches.length===1?' match':' matches'}}</span></span>
              </span>
              <!-- Only locally drawn SVG from a fixed scene palette. No catalog markup or labels. -->
              <span class="art" v-html="terrain(shown.id,r.entry.code)"></span>
              <strong>{{ r.entry.label }}</strong>
            </button>
          </div>
          <aside>
            <div class="line"><code>{{selected.entry.code}}</code>
              <span class="badge" :class="selected.matches.length?'yes':'no'">{{ selected.matches.length ? selected.matches.length+(selected.matches.length===1?' match':' matches') : byTarget?'Unserved':'Uncovered' }}</span>
            </div>
            <h3>{{ selected.entry.label }}</h3>
            <button type="button" class="edit-rule" v-if="!archived" @click="editRule(shown,selected.entry.code)">Edit &amp; test rule</button>
            <code v-if="eco && selected.entry.alias!==selected.entry.code">{{selected.entry.alias}}</code>
            <p v-if="selected.entry.meaning">{{selected.entry.meaning}}</p>
            <p v-if="selected.entry.parents.length">Parents
              <button type="button" v-for="p in selected.entry.parents" :key="p" class="link" @click="focusEntry(p)">{{name(shown,p)}}</button>
            </p>
            <p v-if="!selected.matches.length" class="warning">No {{byTarget?'offered class satisfies this request':'request is satisfied by this class'}}. Inspect the decisions below.</p>
            <h4>{{ byTarget ? 'Offered classes' : 'Requested classes' }}</h4>
            <div class="decisions">
              <button type="button" v-for="d in decisions" :key="d.e.code" @click="inspect(d.a,d.b)">
                <span><code v-if="eco && counterparts.kind==='native'">{{d.e.code}} · </code>{{d.e.label}} <small v-if="d.parent">Ancestor</small></span>
                <span class="badge" :class="tone(d.token)">{{score(d.token)}}</span>
              </button>
            </div>
          </aside>
        </div>
        <p class="empty" v-else>No classes fit these filters. <button type="button" @click="resetFilter">Show all</button></p>
      </template>
      <template v-else-if="tab==='matrix'">
        <div class="line legend"><span class="yes">Number · distance</span><span class="maybe">? · unresolved</span>
          <span>D · contradiction</span><span>X · No match</span><span>I · incompatible</span></div>
        <div class="line pagination" v-if="matrixRows.length>rowLimit || matrixColumns.length>columnLimit">
          <span>Rows {{matrixRows.length?page*rowLimit+1:0}}–{{Math.min((page+1)*rowLimit,matrixRows.length)}} of {{matrixRows.length}}</span>
          <button type="button" :disabled="!page" @click="page--">Previous rows</button>
          <button type="button" :disabled="(page+1)*rowLimit>=matrixRows.length" @click="page++">Next rows</button>
          <span>Columns {{matrixColumns.length?columnPage*columnLimit+1:0}}–{{Math.min((columnPage+1)*columnLimit,matrixColumns.length)}} of {{matrixColumns.length}}</span>
          <button type="button" :disabled="!columnPage" @click="columnPage--">Previous columns</button>
          <button type="button" :disabled="(columnPage+1)*columnLimit>=matrixColumns.length" @click="columnPage++">Next columns</button>
        </div>
        <p class="empty" v-if="!matrixRows.length || !matrixColumns.length">No classes fit these filters. <button type="button" class="link" @click="resetFilter">Show all</button></p>
        <div v-else class="scroll" tabindex="0" :key="page+'-'+columnPage">
          <table class="matrix">
            <thead><tr><th scope="col">Offered ↓ &nbsp; Requested →</th>
              <th scope="col" v-for="b in slice(matrixColumns,columnPage,columnLimit)" :key="b.code" :title="b.label">{{b.code}}</th>
            </tr></thead>
            <tbody><tr v-for="a in slice(matrixRows,page,rowLimit)" :key="a.code">
              <th scope="row">{{a.code}} · {{a.label}}</th>
              <td v-for="b in slice(matrixColumns,columnPage,columnLimit)" :key="b.code">
                <button type="button" :title="a.label+' → '+b.label+' · '+score(lookup(a.code,b.code))"
                  :aria-label="a.label+' → '+b.label+' · '+score(lookup(a.code,b.code))"
                  :class="match(lookup(a.code,b.code))?'yes':lookup(a.code,b.code)==='?'?'maybe':''"
                  @click="inspect(a.code,b.code)">{{lookup(a.code,b.code)}}</button>
              </td>
            </tr></tbody>
          </table>
        </div>
      </template>
      <template v-else-if="tab==='peers' || (before && (!archived || pinActive))">
        <p class="empty" v-if="!list.length">{{filter!=='all'||term?'No results fit these filters.':tab!=='peers'?'All recorded cells agree.':native?'All self-distances and source inclusions are correct. No unrelated class was admitted.':'All self-consistency checks passed.'}}</p>
        <template v-else>
          <div class="scroll" :key="page">
            <table class="issues">
              <thead><tr><th>Offered</th><th>Requested</th><th>{{tab==='peers'?'Finding':'Change'}}</th><th>Decision</th></tr></thead>
              <tbody><tr v-for="item in pageItems" :key="JSON.stringify([item.a,item.b,item.change])">
                <td>{{item.a}} · {{entry(source,item.a)?.label ?? name(before.source,item.a)}}</td>
                <td>{{item.b}} · {{entry(target,item.b)?.label ?? name(before.target,item.b)}}</td>
                <td>{{item.issue ?? item.change}}
                  <small v-if="tab==='peers' && data.evidence">Evidence · {{score(data.evidence.get(item.a,item.b))}}</small>
                </td>
                <td><span v-if="item.change">{{score(item.from)}} → </span>
                  <button type="button" class="link" v-if="item.token ?? item.to" @click="inspect(item.a,item.b)">{{score(item.token ?? item.to)}}</button>
                  <span v-else>Removed</span>
                </td>
              </tr></tbody>
            </table>
          </div>
          <div class="line pagination">
            <span>{{page*limit+1}}–{{page*limit+pageItems.length}} of {{list.length}}</span>
            <button type="button" v-if="page" @click="page--">Previous</button>
            <button type="button" v-if="(page+1)*limit<list.length" @click="page++">Next</button>
          </div>
        </template>
      </template>
    </template>
    <dialog ref="modal" aria-labelledby="audit-title" @cancel.prevent="close" @click.self="close">
      <article v-if="cell">
        <div class="line"><h3 id="audit-title">Pair evidence</h3><button type="button" autofocus @click="close">Close</button></div>
        <div v-if="reviewNote" class="claims">
          <strong>Stage 14 review · {{reviewNote.criterion}}</strong>
          <p>{{reviewNote.reason}}</p>
          <small>{{reviewNote.source}}</small>
        </div>
        <div class="pair">
          <section v-for="(value,i) in [cell.forward,cell.reverse]" :key="i">
            <h4>{{i?'Reverse':'Offered → requested'}}</h4>
            <p>{{i?name(target,cell.b):name(source,cell.a)}} → {{i?name(source,cell.a):name(target,cell.b)}}</p>
            <span class="badge" :class="tone(value)">{{score(value)}}</span>
            <p v-if="cell.evidenceForward">Rule evidence · {{score(i?cell.evidenceReverse:cell.evidenceForward)}}</p>
            <ul v-if="detail">
              <li v-for="(text,j) in detail[i?'reverse':'forward'].explanations" :key="j">{{text}}</li>
            </ul>
            <template v-if="detail?.[i?'reverseUnproven':'forwardUnproven']?.length">
              <strong>Unproven requirements</strong>
              <ul><li v-for="(text,j) in detail[i?'reverseUnproven':'forwardUnproven']" :key="j">{{text}}</li></ul>
            </template>
          </section>
        </div>
        <p v-if="archived">This reference records outcomes only. Use Bundled review to inspect the current rules and reasoning.</p>
        <p v-else-if="detailError" role="alert">{{detailError}}</p>
        <p v-else-if="!detail" role="status">Reading rule evidence…</p>
        <template v-else>
          <div class="claims" v-if="native && shared">
            <button type="button" v-if="!claims" :disabled="!!checkingClaims" @click="compareRequests">Compare shared requests</button>
            <span v-if="checkingClaims" role="status">{{checkingClaims}}</span>
            <p v-if="claimsError" role="alert">{{claimsError}}</p>
            <template v-if="claims">
              <h4>{{ claims.count }} shared {{claims.count===1?'request':'requests'}} in common</h4>
              <p class="muted">Most specific requests in each group</p>
              <p v-for="(group,i) in claims.groups" :key="i">
                <strong>{{i===0?'Both classes':i===1?cell.a+' only':cell.b+' only'}}</strong>
                {{group.map(e=>e.label).join(' · ') || 'None'}}
              </p>
            </template>
          </div>
          <details><summary>{{native?'Evidence comparison':'Exact comparison'}} · {{detail.exact.status}}</summary>
            <ul><li v-for="(text,j) in detail.exact.explanations" :key="j">{{text}}</li></ul>
          </details>
          <div class="pair">
            <section v-for="(item,i) in [detail.source,detail.target]" :key="i">
              <h4>{{i?target.title:source.title}}</h4>
              <code>{{item.code}} · {{item.alias}}</code>
              <button type="button" class="edit-rule" @click="editRule(i?target:source,i?cell.b:cell.a)">Edit {{i?'requested':'offered'}} rule</button>
              <p>{{item.criteria}}</p>
              <p v-if="item.rationale">{{item.rationale}}</p>
              <pre>{{item.formattedComposition || item.composition}}</pre>
            </section>
          </div>
        </template>
      </article>
    </dialog>
    <RuleEditor v-if="editing" :session="editing" :context="context" :stale="revisionChanged" @close="finishEditing"/>
  </section>
</template>
<style scoped>
.audit{container-type:inline-size;font:14px/1.45 var(--klab-font);color:var(--klab-ink);min-width:0;max-width:100%;padding-block:6px 24px;overflow-wrap:anywhere;font-variant-numeric:tabular-nums}
.audit *{box-sizing:border-box}
.line{display:flex;align-items:center;gap:8px;flex-wrap:wrap}
.edit-rule{color:var(--klab-action);justify-self:start}
h2,h3,h4,p,pre{margin:0}
h2,h3{letter-spacing:-.025em;line-height:1.2}
h2{font-size:23px;margin-right:auto}
h3{font-size:19px}
h4,label{font-weight:600;font-size:13px}
code,pre{font:12px/1.45 var(--klab-mono)}
pre{white-space:pre-wrap;background:var(--klab-surface-alt);padding:10px}
button,input,select{font:inherit;line-height:1.35;color:inherit;border:1px solid var(--klab-field-border);border-radius:var(--klab-radius);padding:7px 10px;background:var(--klab-surface);max-width:100%;min-width:0}
button,summary,select{cursor:pointer}
button{font-weight:600}
button:disabled,select:disabled{opacity:.55;cursor:default}
button:not(:disabled):hover{background:var(--klab-selection);color:var(--klab-action)}
button:focus-visible,select:focus-visible,input:focus-visible,summary:focus-visible,.scroll:focus-visible{outline:2px solid var(--klab-action);outline-offset:2px}
.link{border:0;padding:2px;background:none;color:var(--klab-action);text-decoration:underline;text-underline-offset:2px}
.caption,.muted,.explain,small,.baseline p{font-size:13px;color:var(--klab-muted)}
.caption{margin:10px 0 16px;justify-content:space-between}
.cache-status{display:flex;align-items:center;gap:7px;min-width:0;color:var(--klab-ink);margin-inline-end:auto;margin-inline-start:10px}
.cache-status progress{width:96px;min-width:32px;height:7px;accent-color:var(--klab-action)}
.catalog-label{justify-content:space-between;row-gap:2px}
.pair-status{display:inline-flex;align-items:center;gap:4px;font-weight:400;color:var(--klab-muted);font-variant-numeric:tabular-nums}
.pair-status svg,.cache-status svg{color:var(--klab-success,var(--klab-ink))}
.caption details{max-width:100%}
.caption details[open]{width:100%}
.fine{display:grid;gap:4px;padding-block:10px}
.tabs{gap:4px;border-bottom:1px solid var(--klab-border)}
.tabs button{border:0;border-bottom:3px solid transparent;border-radius:0;background:none;color:var(--klab-muted);padding:10px 14px}
.tabs button[aria-pressed=true]{border-bottom-color:var(--klab-action);color:var(--klab-action)}
.selectors{display:grid;grid-template-columns:minmax(0,1fr) auto minmax(0,1fr);align-items:end;gap:12px;margin:16px 0}
.selectors label:only-child{grid-column:1/-1}
.selectors select{display:block;width:100%;margin-top:5px;font:15px var(--klab-font);text-overflow:ellipsis}
.swap{font:20px/1 var(--klab-font);border-color:transparent;background:none}
.metrics{display:grid;grid-template-columns:repeat(4,1fr);gap:1px;border:1px solid var(--klab-border);background:var(--klab-border);border-radius:6px;overflow:hidden;margin-bottom:16px}
.metrics div{display:grid;gap:1px;padding:12px 16px;background:var(--klab-surface);font-size:13px;color:var(--klab-muted)}
.metrics b{font-variant-numeric:tabular-nums;font-size:23px;font-weight:600;letter-spacing:-.03em;color:var(--klab-ink)}
.metrics .no b,.metrics .yes b{color:inherit}
.empty,.baseline{padding:18px;background:var(--klab-surface-alt);border-radius:var(--klab-radius);margin:14px 0}
.empty progress{display:block;width:100%;height:8px;margin-top:8px;accent-color:var(--klab-action)}
.baseline strong{margin-right:auto}
.baseline p,.baseline div+p{margin-top:6px}
.tools{margin:16px 0}
.tools input{flex:1;min-width:min(100%,160px);max-width:300px}
.tools .muted,.pagination span{margin-right:auto}
.segment{gap:0;flex-wrap:nowrap}
.segment button:first-child{border-radius:var(--klab-radius) 0 0 var(--klab-radius)}
.segment button:last-child{border-radius:0 var(--klab-radius) var(--klab-radius) 0;margin-left:-1px}
.segment [aria-pressed=true]{color:var(--klab-action-ink);background:var(--klab-action);border-color:var(--klab-action)}
.interpretation,.claims{margin-bottom:14px}
.claims{padding:12px;background:var(--klab-surface-alt);font-size:13px}
.claims p,.claims span{margin-top:5px}
.claims strong,.claims span{margin-inline-end:8px}
.tabs+.metrics{margin-top:16px}
.workspace{display:grid;grid-template-columns:minmax(0,1fr) clamp(284px,32%,380px);gap:18px;align-items:start}
.habitats{grid-template-columns:minmax(0,1.15fr) minmax(0,1fr)}
.habitat-list{max-height:68vh;overflow:auto;background:var(--klab-surface)}
.habitat-list button{display:flex;width:100%;align-items:center;text-align:left;border:0;border-bottom:1px solid var(--klab-border);border-radius:0;padding:11px 12px;gap:12px;font-weight:400}
.habitat-list code{flex:0 0 52px;font-weight:600}
.habitat-list .badge{margin-left:auto;min-width:30px;text-align:center}
.habitat-list button[aria-pressed=true]{background:var(--klab-selection);color:var(--klab-action);font-weight:600}
.habitat-list button:focus-visible{outline-offset:-2px}
.tiles{display:grid;grid-template-columns:repeat(auto-fill,minmax(min(100%,148px),1fr));gap:10px}
.tile{border:1px solid var(--klab-border);padding:10px;display:grid;grid-template-rows:auto auto 1fr;gap:3px;align-items:start;text-align:left;border-radius:7px}
.tile.gap{border-color:var(--klab-danger);background:var(--klab-danger-bg)}
.tile[aria-pressed=true]{border-color:var(--klab-action);box-shadow:inset 0 0 0 1px var(--klab-action);background:var(--klab-selection)}
.tile strong{font-size:14px;line-height:1.25;font-weight:600}
.upper,aside .line,article>.line{justify-content:space-between}
.upper code{white-space:nowrap;overflow:hidden;text-overflow:ellipsis;min-width:0;flex:1}
.art{display:block;width:100%;max-width:180px;justify-self:center}
.art :deep(svg){display:block;width:100%;height:auto}
.badge,.legend span{display:inline-block;font-size:12px;font-weight:600;line-height:1.5;padding:2px 7px;border-radius:var(--klab-radius);font-variant-numeric:tabular-nums}
.upper .badge{min-width:24px;text-align:center;border-radius:20px}
aside{background:var(--klab-surface);border:1px solid var(--klab-border);padding:16px;display:grid;gap:10px;border-radius:7px;position:sticky;top:10px;min-width:0;max-height:calc(100vh - 28px);overflow:auto}
aside p{font-size:13px}
.warning{color:var(--klab-danger)}
aside h4{margin-top:8px}
.decisions{overflow:auto;max-height:55vh}
.decisions button{display:flex;width:100%;gap:8px;align-items:center;justify-content:space-between;padding:10px 1px;text-align:left;border:0;border-top:1px solid var(--klab-border);font-weight:400;border-radius:0;font-size:13px}
.decisions button:focus-visible{outline-offset:-2px}
.decisions small{display:block;font-size:12px}
.decisions .badge{flex-shrink:0;max-width:50%}
.scroll{overflow:auto;max-height:68vh}
table{width:100%;border-spacing:0;isolation:isolate;text-align:left;font-size:13px}
td,th{background:var(--klab-surface);padding:8px;border-bottom:1px solid var(--klab-border)}
th{font-weight:600;background:var(--klab-surface-alt)}
thead th{position:sticky;top:0;z-index:2}
.matrix th:first-child{position:sticky;left:0;min-width:165px;max-width:200px;border-right:1px solid var(--klab-border);z-index:1}
.matrix thead th:first-child{z-index:3}
.matrix th:not(:first-child){max-width:124px;min-width:36px;font:12px var(--klab-mono);text-align:center}
.matrix td{padding:1px}
.matrix button{border:0;border-radius:0;width:100%;min-height:34px;padding:4px;font:13px var(--klab-mono);color:var(--klab-muted)}
.matrix button:focus-visible{outline-offset:-2px}
.summary{margin:12px 0;min-width:540px}
.summary th:not(:first-child){font:600 13px var(--klab-font);min-width:100px}
.summary td{text-align:center}
.summary button{position:relative;font:13px var(--klab-font);min-height:74px;padding:8px}
.summary strong,.summary span{display:block}
.summary strong{font-size:16px}
.overview-mode{margin-bottom:8px;gap:6px 14px}
/* Stable columns keep results aligned and scrolled cells clear of the sticky heading. */
.cache-scroll{--cell-width:154px;scroll-padding-inline-start:var(--cell-width);scroll-snap-type:x proximity}
.cache-scroll .summary{table-layout:fixed;min-width:calc(var(--columns) * var(--cell-width))}
.cache-scroll th:not(:first-child){scroll-snap-align:none start}
@container(max-width:480px){.cache-scroll{--cell-width:50cqi}}
.cache-scroll th:first-child{min-width:0}
.scroll-hint{display:none}
@container(max-width:615px){.scroll-hint{display:inline}}
.readiness button{min-height:56px}
.cache-scroll button{font-variant-numeric:tabular-nums}
.building button{min-height:78px}
.cache-scroll button.ready{background:var(--klab-selection);color:var(--klab-action);font-weight:600}
.cache-scroll button.pending:hover{text-decoration:underline;text-underline-offset:2px}
.cache-scroll progress{display:block;width:90%;height:6px;margin:4px auto 0;accent-color:var(--klab-action)}
.support th:first-child{min-width:180px;max-width:275px}
.support th button{background:transparent;color:var(--klab-action);font-weight:600}
.support button{min-height:44px}
.support td button{font-size:15px}
.support small,.issues small{display:block;font-weight:400;font-size:12px}
.support th:first-child small{font-family:var(--klab-mono)}
.support tbody tr:hover th{background:var(--klab-selection)}
.legend{margin:12px 0}
.issues{min-width:550px}
.pagination{margin-block:10px}
dialog{border:none;border-radius:8px;padding:0;width:min(820px,94vw);max-width:94vw;max-height:90vh;background:var(--klab-surface);color:var(--klab-ink);box-shadow:var(--klab-shadow)}
dialog::backdrop{background:var(--klab-overlay)}
article{padding:22px}
article>.line{padding-bottom:10px}
.pair{display:grid;gap:20px;grid-template-columns:1fr 1fr;margin-block:14px}
.pair section{min-width:0;display:grid;gap:8px;align-content:start;border-top:1px solid var(--klab-border);padding-top:12px}
.pair .badge{justify-self:start}
ul{padding-left:18px;margin:4px 0}
.audit .yes{color:var(--klab-success);background:var(--klab-success-bg)}
.audit .maybe{color:var(--klab-warning);background:var(--klab-warning-bg)}
.audit .no{color:var(--klab-danger);background:var(--klab-danger-bg)}
.sr{position:absolute;height:1px;width:1px;overflow:hidden;clip-path:inset(50%)}
@container(max-width:720px){
  .workspace{grid-template-columns:1fr}
  .habitat-list{max-height:38vh}
  aside{position:static;max-height:none}
  .tiles{max-height:46vh;overflow:auto;padding:2px;grid-template-columns:repeat(auto-fill,minmax(min(100%,134px),1fr))}
  .heading h2{flex-basis:100%}
  .cache-status{order:1;width:100%;margin-inline:0}
  .cache-status progress{flex:1}
  .tabs button{padding:9px 7px}
  .metrics div{padding:10px}
  .metrics b{font-size:20px}
}
@container(max-width:540px){
  .selectors{grid-template-columns:1fr auto;gap:6px}
  .swap{grid-row:1/3;grid-column:2;align-self:center}
  .metrics{grid-template-columns:1fr 1fr}
  .tools input{max-width:none}
  .tabs{display:grid;grid-template-columns:repeat(auto-fit,minmax(104px,1fr))}
  .matrix th:first-child{min-width:110px}
  .issues{min-width:0}
  .issues thead{position:absolute;clip-path:inset(50%);width:1px;height:1px;overflow:hidden}
  .issues tr{display:grid;grid-template-columns:1fr 1fr}
  .issues td:first-child,.issues td:nth-child(2){grid-column:1/-1;border-bottom:0}
  .issues td:first-child:before,.issues td:nth-child(2):before{display:block;color:var(--klab-muted);font-weight:600}
  .issues td:first-child:before{content:"Offered"}
  .issues td:nth-child(2):before{content:"Requested"}
  .issues td:last-child{text-align:right}
  .support th:first-child{max-width:145px}
  .support th:nth-child(2){min-width:70px}
}
@media(max-width:620px){.pair{grid-template-columns:1fr}article{padding:14px}}
</style>
