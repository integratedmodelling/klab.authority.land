<script setup>
import { computed, onMounted, onActivated, onDeactivated, onBeforeUnmount, ref, shallowRef, watch } from "vue";
import reference from "./land-audit-reference.json";
import { terrain } from "./land-audit-terrain.mjs";
import { analyze, checkRevision, collect, compare, csv, dependencies, epoch, frozen,
  match, outcome, overview, pairKey, score, tone } from "./land-audit.mjs";

const props = defineProps(["context","provider","binding"]);
defineEmits(["search"]);
const binding = computed(() => props.binding?.localId);
const modes = {
  accepted:"Accepted binding", bundled:"Bundled review", published:"Repository preview",
  reference:"Frozen Stage 6 + NLCD"
};
const tabs = {all:"All catalogs", atlas:"Coverage", peers:"Self-consistency", matrix:"Matrix", changes:"Changes"};
const basis = ref(binding.value ? "accepted" : "reference"), tab=ref("atlas");
const archived = computed(()=>basis.value==="reference");
const info=shallowRef(null), data=shallowRef(null), pinned=shallowRef(null);
const catalogs=computed(()=>info.value?.catalogs ?? []);
const available=ref(false), busy=ref(""), problem=ref("");
const sourceId=ref(""), targetId=ref(""), otherTarget=ref("");
const find=(list,id)=>list.find(c=>c.id===id);
const source=computed(()=>find(catalogs.value,sourceId.value));
const target=computed(()=>find(catalogs.value,targetId.value));
const same=computed(()=>sourceId.value===targetId.value);
const label=c=>title(c)+" · "+c.entries.length;
const notice=computed(()=>({
  accepted: "Reasoner’s accepted definitions. "+(!find(catalogs.value,dependencies)
    ? "For the shared hierarchy and NLCD, choose Bundled review." : ""),
  bundled: "Packaged rules evaluated against this worldview, including review candidates. The binding is unchanged.",
  published: "Repository definitions for the selected catalogs. A named profile can pin this revision.",
  reference: "Recorded decisions from "+reference.title+". No rules are being evaluated."
})[basis.value]);

const results=computed(()=>data.value && analyze(data.value));
const reverse=shallowRef(null);
const query=ref(""), filter=ref("all"), byTarget=ref(false), active=ref("");
const cell=shallowRef(null), modal=ref(null), detail=shallowRef(null), detailError=ref("");
let request, inspection, channel, timer, stamp;
const cache=new Map();
const all=shallowRef(null);
let report=null;
const shortNames = {
  corine_2018_rules_v1:"CORINE", igbp_modis61_rules_v1:"IGBP",
  worldcover_2021_rules_v1:"WorldCover", nlcd_us_rules_v1:"NLCD", [dependencies]:"LAND dependencies"
};
const title=c=>Object.hasOwn(shortNames,c.id)?shortNames[c.id]:c.title;
const summary=(a,b)=>all.value.cells.get(pairKey(a,b));
const grid=computed(()=>catalogs.value.map(a=>({a,items:catalogs.value.map(b=>({b,s:summary(a,b)}))})));
function openPair(a,b) {
  sourceId.value=a.id;
  targetId.value=b.id;
  otherTarget.value=a===b ? (find(catalogs.value,dependencies)?.id ?? b.id) : b.id;
  changeTab(a===b ? "peers" : "atlas");
}
async function measure(a,b,controller,showProgress) {
  if(controller.signal.aborted) throw Error("Cancelled");
  if(archived.value) return [historical(a,b),historical(b,a)];
  if(cache.has(pairKey(a,b)) && cache.has(pairKey(b,a)))
    return [cache.get(pairKey(a,b)),cache.get(pairKey(b,a))];
  const pairs=await collect(info.value,a,b,payload=>post(payload,controller),showProgress);
  if(controller.signal.aborted) throw Error("Cancelled");
  for(const item of pairs) remember(item);
  return pairs;
}
function clearCache() {
  cache.clear();
  report=null;
}

function post(payload, controller, refresh=false) {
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
  detailError.value="";
}
function invalidate() {
  request?.abort();
  close();
  data.value=reverse.value=null;
  all.value=null;
  problem.value="";
  busy.value="";
}
function resetFilter() {
  filter.value="all";
  query.value="";
  active.value="";
}
function defaults(descriptor, reset) {
  const list=descriptor.catalogs;
  if (!list.length) throw Error("No executable LAND catalogs in this selection.");
  const a=(!reset && find(list,sourceId.value)) || find(list,"nlcd_us_rules_v1") || list[0];
  const b=(!reset && find(list,targetId.value)) || find(list,dependencies)
    || find(list,"worldcover_2021_rules_v1") || list.find(c=>c!==a) || a;
  sourceId.value=a.id;
  targetId.value=tab.value==="peers" ? a.id : b.id;
  if (reset) otherTarget.value=b.id;
}
function historical(a,b) {
  const x=find(reference.catalogs,a.id), y=find(reference.catalogs,b.id);
  return x && y ? frozen(reference,x,y) : null;
}
function remember(value) {
  cache.set(pairKey(value.source,value.target),value);
  if(cache.size>8) cache.delete(cache.keys().next().value);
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
    if(tab.value==="all") {
      busy.value="Checking all catalogs…";
      const full=report ?? await overview(catalogs.value,(a,b)=>measure(a,b,controller),historical,(done,total)=>{
        if(!stopped()) busy.value="Checked "+done+" of "+total+" catalog pairs…";
      });
      if(!stopped()) report=all.value=full;
      return;
    }
    const a=source.value, b=target.value;
    busy.value="Comparing "+a.entries.length+" × "+b.entries.length+" classes…";
    const [f,r]=await measure(a,b,controller,(done,total)=>{
      if(!stopped()) busy.value="Compared "+done+" of "+total+" pairs…";
    });
    if(stopped()) return;
    reverse.value=r;
    data.value=f;
  } catch(e) {
    if(stopped()) return;
    if(retry && String(e.message).startsWith("409")) {
      clearCache();
      return load({describe:true,refresh:true,retry:false});
    }
    problem.value=e.message || "Could not read the LAND audit.";
  } finally { if(!stopped()) busy.value=""; }
}
function refresh() { return load({describe:true,refresh:true}); }
function changeCatalog(side,id) {
  if(side==="source") sourceId.value=id;
  else targetId.value=id;
  if(tab.value==="peers") targetId.value=sourceId.value;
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
  if(tab.value!=="all" && next==="peers") {
    otherTarget.value=targetId.value;
    targetId.value=sourceId.value;
  } else if(tab.value==="peers" && next==="atlas" && find(catalogs.value,otherTarget.value)) {
    targetId.value=otherTarget.value;
  }
  tab.value=next;
  byTarget.value=false;
  resetFilter();
  if(previous!==targetId.value || next==="all" || !data.value) load();
}
function queueRefresh() {
  if(!visible || archived.value || document.hidden) return;
  clearTimeout(timer);
  timer=setTimeout(refresh,100);
}
function changed(event) {
  if(event?.authority===binding.value && event.service===document.baseURI && !archived.value) {
    clearCache();
    invalidate();
    queueRefresh();
  }
}
const notification=e=>changed(e.detail);
watch([binding,basis],([id],[old])=>{
  if(id!==old) {
    pinned.value=null;
    sourceId.value=targetId.value=otherTarget.value="";
    available.value=false;
    const initial=id?"accepted":"reference";
    if(initial!==basis.value) {basis.value=initial; return;}
  }
  load({describe:true,reset:true,refresh:true});
});
let visible=true;
onActivated(()=>{
  if(visible) return;
  visible=true;
  refresh();
});
onDeactivated(()=>{
  visible=false;
  clearTimeout(timer);
  invalidate();
});
onMounted(()=>{
  load({describe:true,reset:true,refresh:true});
  window.addEventListener("focus",queueRefresh);
  window.addEventListener("pageshow",queueRefresh);
  document.addEventListener("visibilitychange",queueRefresh);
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
  document.removeEventListener("visibilitychange",queueRefresh);
  window.removeEventListener("klab-authority-definitions",notification);
});

const entry=(catalog,code)=>catalog?.entries.find(e=>e.code===code);
const name=(catalog,code)=>entry(catalog,code)?.label ?? code;
const contains=(item,q)=>[item?.code,item?.label,item?.alias].some(s=>s?.toLowerCase().includes(q));
const term=computed(()=>query.value.trim().toLowerCase());
const shown=computed(()=>byTarget.value?target.value:source.value);
const counterparts=computed(()=>byTarget.value?source.value:target.value);
const atlasRows=computed(()=>{
  if(!byTarget.value) return results.value.rows;
  return target.value.entries.map(e=>{
    const matches=source.value.entries.filter(a=>match(data.value.get(a.code,e.code)));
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
    const token=data.value.get(a,b);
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
const peers=computed(()=>results.value.failures.filter(f=>(filter.value==="all" || filter.value===f.issue)
  && (!term.value || contains(entry(source.value,f.a),term.value) || contains(entry(target.value,f.b),term.value))));
const peerKinds=computed(()=>new Set(results.value.failures.map(f=>f.issue)));
const pinActive=computed(()=>pinned.value?.key===key());
const before=computed(()=>pinActive.value ? pinned.value.matrix : historical(source.value,target.value));
const changes=computed(()=>before.value ? compare(before.value,data.value) : []);
const changesShown=computed(()=>changes.value.filter(c=>(filter.value==="all" || filter.value===c.change)
  && (!term.value || [entry(source.value,c.a),entry(target.value,c.b),entry(before.value.source,c.a),
    entry(before.value.target,c.b)].some(e=>contains(e,term.value)))));
const list=computed(()=>tab.value==="peers"?peers.value:changesShown.value);
const page=ref(0), limit=40;
const pageItems=computed(()=>list.value.slice(page.value*limit,(page.value+1)*limit));
watch([query,filter,tab,data,pinned],()=>page.value=0);
function pin() {
  pinned.value={key:key(),matrix:data.value,mode:modes[basis.value],revision:info.value.revision,
    policy:info.value.policyFingerprint};
}
async function inspect(a,b) {
  close();
  cell.value={a,b,forward:data.value.get(a,b),reverse:reverse.value?.get(b,a)};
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
  if(all.value) {
    const rows=[["basis","worldview","revision","policy","coverage","offered_catalog","requested_catalog",
      "offered","requested","covered","served","matches","failed_checks","missing_ancestors","changed_cells"]];
    for(const {a,items} of grid.value) for(const {b,s} of items) {
      rows.push([basis.value,worldview,revision,policyFingerprint,coverageComparison,a.id,b.id,
        a.entries.length,b.entries.length,s?.covered,s?.served,s?.matches,s?.failures,s?.missing,s?.changes]);
    }
    return save(rows,"LAND-overview.csv");
  }
  const rows=[["basis","worldview","revision","policy","coverage","offered_catalog","offered_code","offered_label",
    "requested_catalog","requested_code","requested_label","decision","distance","reverse","reverse_distance","finding"]];
  const issues=new Map([...results.value.failures,...results.value.closure].map(f=>[JSON.stringify([f.a,f.b]),f.issue]));
  for(const a of source.value.entries) for(const b of target.value.entries) {
    const f=data.value.get(a.code,b.code), r=reverse.value?.get(b.code,a.code);
    rows.push([basis.value,worldview,revision,policyFingerprint,coverageComparison,sourceId.value,a.code,a.label,
      targetId.value,b.code,b.label,outcome(f),match(f)?f:"",outcome(r),match(r)?r:"",issues.get(JSON.stringify([a.code,b.code]))]);
  }
  save(rows,"LAND-"+sourceId.value+"-to-"+targetId.value+".csv");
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
  <section class="audit" aria-label="LAND audit">
    <header class="line heading">
      <h2>LAND audit</h2>
      <select aria-label="Rule source" v-model="basis">
        <option v-for="(text,id) in modes" :value="id" :key="id"
          :disabled="id!=='reference' && (!binding || (id==='published' && !available))">{{ text }}</option>
      </select>
      <button type="button" v-if="!archived" @click="refresh">Refresh</button>
      <button type="button" :disabled="!data && !all" @click="download" title="Export the overview or every decision for the selected pair">Export CSV</button>
    </header>
    <div class="line caption">
      <p>{{ notice }}</p>
      <details v-if="info">
        <summary>{{ info.worldview }} · {{ info.coverageComparison.toLowerCase() }} · {{ info.revision.slice(0,8) }}</summary>
        <div class="fine">
          <div>Revision <code>{{ info.revision }}</code></div>
          <div>Policy <code>{{ info.policyFingerprint }}</code></div>
          <div v-for="c in catalogs" :key="c.id"><strong>{{ c.id }}</strong> · {{ c.edition }} · {{ c.version }}</div>
        </div>
      </details>
    </div>

    <template v-if="info">
      <div class="line tabs" role="group" aria-label="Audit view">
        <button type="button" v-for="(text,id) in tabs" :key="id" :aria-pressed="tab===id" @click="changeTab(id)">{{ text }}</button>
      </div>
      <div v-if="tab!=='all'" class="selectors">
        <label>{{ tab==='peers'?'Classification':'Offered catalog' }}
          <select :value="sourceId" @change="changeCatalog('source',$event.target.value)">
            <option v-for="c in catalogs" :key="c.id" :value="c.id">{{ label(c) }}</option>
          </select>
        </label>
        <template v-if="tab!=='peers'">
          <button type="button" @click="swap" class="swap" :disabled="same" aria-label="Reverse direction" title="Reverse direction">⇄</button>
          <label>Requested catalog
            <select :value="targetId" @change="changeCatalog('target',$event.target.value)">
              <option v-for="c in catalogs" :key="c.id" :value="c.id">{{ label(c) }}</option>
            </select>
          </label>
        </template>
      </div>
    </template>
    <p v-if="busy" role="status" class="empty">{{ busy }}</p>
    <p v-else-if="problem" role="alert" class="empty no">{{ problem }} <button type="button" @click="refresh">Retry</button></p>
    <template v-else-if="all">
      <div class="metrics">
        <div><b>{{all.cells.size}} / {{catalogs.length ** 2}}</b>Directions measured</div>
        <div><b>{{all.evaluated.toLocaleString()}}</b>Decisions</div>
        <div><b>{{all.diagonal}} / {{catalogs.reduce((n,c)=>n+c.entries.length,0)}}</b>Zero self-distances</div>
        <div :class="all.issues?'no':'yes'"><b>{{all.issues}}</b>Failed checks</div>
      </div>
      <p class="explain">Read each row from offered to requested. Each cell counts offered classes with at least one match. The diagonal checks each catalog against itself.</p>
      <div class="scroll">
        <table class="matrix summary">
          <thead><tr><th scope="col">Offered ↓ &nbsp; Requested →</th>
            <th scope="col" v-for="c in catalogs" :key="c.id" :title="c.title">{{title(c)}}</th>
          </tr></thead>
          <tbody><tr v-for="{a,items} in grid" :key="a.id">
            <th scope="row" :title="a.title">{{title(a)}}</th>
            <td v-for="{b,s} in items" :key="b.id">
              <button type="button" v-if="s" :class="s.failures||s.missing?'no':s.covered===a.entries.length?'yes':s.covered?'maybe':''"
                :title="a.title+' → '+b.title" @click="openPair(a,b)">
                <strong v-if="a===b">{{s.failures?s.failures+' failed':'Passed'}}</strong>
                <template v-else><strong>{{s.covered}} / {{a.entries.length}}</strong>
                  <span>{{s.matches}} {{s.matches===1?'match':'matches'}}</span>
                </template>
                <span v-if="s.missing">{{s.missing}} missing ancestors</span>
                <span v-if="s.changes">{{s.changes}} changed</span>
                <span v-if="s.changes===null">No baseline</span>
              </button>
              <span v-else class="muted">Unmeasured</span>
            </td>
          </tr></tbody>
        </table>
      </div>
      <p v-if="!archived" class="explain">{{all.changed}} changed cells across {{all.compared}} directions with a frozen baseline. Select a cell to explore its classes or failed checks.</p>
    </template>
    <p v-else-if="info && !data" class="empty">This pair was never measured in the frozen reference.
      <button type="button" v-if="binding" @click="basis='bundled'">Evaluate bundled rules</button>
    </p>
    <template v-if="data">
      <div v-if="tab==='peers'" class="metrics">
        <div><b>{{ results.diagonal }} / {{ source.entries.length }}</b>Zero self-distances</div>
        <div><b>{{ results.hierarchy?results.strict:results.admitted }}</b>{{results.hierarchy?'Strict inclusions':'Admitted peers'}}</div>
        <div><b>{{ results.unresolved }}</b>Unresolved directions</div>
        <div :class="results.failures.length?'no':'yes'"><b>{{ results.failures.length }}</b>Failed checks</div>
      </div>
      <div v-else-if="tab!=='changes'" class="metrics">
        <div><b>{{ results.covered }} / {{ source.entries.length }}</b>Offered classes covered</div>
        <div :class="results.covered===source.entries.length?'yes':'no'"><b>{{ source.entries.length-results.covered }}</b>Uncovered classes</div>
        <div><b>{{ results.served.size }} / {{ target.entries.length }}</b>Requested classes served</div>
        <div><b>{{ results.rows.reduce((sum,r)=>sum+r.matches.length,0) }}</b>Directed matches</div>
      </div>
      <p v-if="same && tab==='atlas'">Each class can satisfy itself. <button type="button" class="link" @click="changeTab('peers')">Check self-distances and peers</button></p>
      <p v-if="results.closure.length" class="no">
        {{ results.closure.length }} missing ancestor matches
        <button type="button" class="link" v-for="item in results.closure" :key="item.a+' '+item.b" @click="inspect(item.a,item.b)">{{ item.a }} → {{ item.b }}</button>
      </p>
      <p v-if="tab==='peers'" class="explain">
        {{results.hierarchy
          ? "Each class must match itself at zero and admit every declared ancestor at positive distance. Other admissions fail. Unresolved unrelated pairs are allowed."
          : "Each class must match itself at zero. Every other direction must be refused. Both admissions and unresolved peers count as failures."}}
        {{ results.contradictions }} contradictions among different classes.
      </p>
      <div v-if="tab==='changes'" class="baseline">
        <div class="line">
          <strong>{{pinActive?'Pinned comparison':'Frozen Stage 6 + NLCD'}}</strong>
          <button type="button" v-if="!archived" @click="pin">{{pinned?'Replace pin':'Pin current pair'}}</button>
          <button type="button" v-if="pinned" @click="pinned=null">Clear pin</button>
        </div>
        <p v-if="pinned"><span v-if="!pinActive">Pin for another pair · </span>{{pinned.matrix.source.title}} → {{pinned.matrix.target.title}}
          · {{pinned.mode}} · {{pinned.revision.slice(0,12)}} · {{pinned.policy===info.policyFingerprint?'Same policy':'Different policy fingerprint'}}</p>
        <p v-if="archived && !pinActive">Select a current rule source to compare it with this reference.</p>
        <p v-else-if="!before">No historical comparison for this pair. Pin a measurement to compare across refreshes while this page stays open.</p>
        <p v-else>{{changes.length}} changed cells. Comparisons align by catalog ID and code. Rule, worldview or policy changes can all affect decisions.</p>
      </div>

      <div class="line tools" v-if="tab!=='changes' || (before && (!archived || pinActive))">
        <div v-if="tab==='atlas'" class="line segment" role="group" aria-label="Browse classes">
          <button type="button" :aria-pressed="!byTarget" @click="viewTargets(false)">Offered</button>
          <button type="button" :aria-pressed="byTarget" @click="viewTargets(true)">Requested</button>
        </div>
        <input type="search" v-model="query" :placeholder="tab==='matrix'?'Find an offered class':'Find a class or code'" aria-label="Filter classes">
        <select v-if="tab==='atlas'" v-model="filter" aria-label="Filter coverage">
          <option value="all">All classes</option><option value="gaps">{{byTarget?'Unserved only':'Uncovered only'}}</option>
          <option value="matches">With matches</option>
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
        <div v-if="selected" class="workspace">
          <div class="tiles">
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
            <p v-if="selected.entry.meaning">{{selected.entry.meaning}}</p>
            <p v-if="selected.entry.parents.length">Parents
              <button type="button" v-for="p in selected.entry.parents" :key="p" class="link" @click="focusEntry(p)">{{name(shown,p)}}</button>
            </p>
            <p v-if="!selected.matches.length" class="warning">No {{byTarget?'offered class satisfies this request':'request is satisfied by this class'}}. Inspect the decisions below.</p>
            <h4>{{ byTarget ? 'Offered classes' : 'Requested classes' }}</h4>
            <div class="decisions">
              <button type="button" v-for="d in decisions" :key="d.e.code" @click="inspect(d.a,d.b)">
                <span>{{d.e.label}} <small v-if="d.parent">Ancestor</small></span>
                <span class="badge" :class="tone(d.token)">{{score(d.token)}}</span>
              </button>
            </div>
          </aside>
        </div>
        <p class="empty" v-else>No classes fit these filters. <button type="button" @click="resetFilter">Show all</button></p>
      </template>
      <template v-else-if="tab==='matrix'">
        <div class="line legend"><span class="yes">Number · distance</span><span class="maybe">? · unresolved</span>
          <span>D · contradiction</span><span>X · missing coverage</span><span>I · incompatible</span></div>
        <div class="scroll" tabindex="0">
          <table class="matrix">
            <thead><tr><th scope="col">Offered ↓ &nbsp; Requested →</th>
              <th scope="col" v-for="b in target.entries" :key="b.code" :title="b.label">{{b.code}}</th>
            </tr></thead>
            <tbody><tr v-for="r in results.rows.filter(r=>contains(r.entry,term))" :key="r.entry.code">
              <th scope="row">{{r.entry.code}} · {{r.entry.label}}</th>
              <td v-for="b in target.entries" :key="b.code">
                <button type="button" :title="r.entry.label+' → '+b.label+' · '+score(data.get(r.entry.code,b.code))"
                  :aria-label="r.entry.label+' → '+b.label+' · '+score(data.get(r.entry.code,b.code))"
                  :class="match(data.get(r.entry.code,b.code))?'yes':data.get(r.entry.code,b.code)==='?'?'maybe':''"
                  @click="inspect(r.entry.code,b.code)">{{data.get(r.entry.code,b.code)}}</button>
              </td>
            </tr></tbody>
          </table>
        </div>
      </template>
      <template v-else-if="tab==='peers' || (before && (!archived || pinActive))">
        <p class="empty" v-if="!list.length">{{filter!=='all'||term?'No results fit these filters.':tab==='peers'?'All self-consistency checks passed.':'All recorded cells agree.'}}</p>
        <template v-else>
          <div class="scroll">
            <table class="issues">
              <thead><tr><th>Offered</th><th>Requested</th><th>{{tab==='peers'?'Finding':'Change'}}</th><th>Decision</th></tr></thead>
              <tbody><tr v-for="item in pageItems" :key="JSON.stringify([item.a,item.b])">
                <td>{{item.a}} · {{entry(source,item.a)?.label ?? name(before.source,item.a)}}</td>
                <td>{{item.b}} · {{entry(target,item.b)?.label ?? name(before.target,item.b)}}</td>
                <td>{{item.issue ?? item.change}}</td>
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
        <div class="pair">
          <section v-for="(value,i) in [cell.forward,cell.reverse]" :key="i">
            <h4>{{i?'Reverse':'Offered → requested'}}</h4>
            <p>{{i?name(target,cell.b):name(source,cell.a)}} → {{i?name(source,cell.a):name(target,cell.b)}}</p>
            <span class="badge" :class="tone(value)">{{score(value)}}</span>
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
          <details><summary>Exact comparison · {{detail.exact.status}}</summary>
            <ul><li v-for="(text,j) in detail.exact.explanations" :key="j">{{text}}</li></ul>
          </details>
          <div class="pair">
            <section v-for="(item,i) in [detail.source,detail.target]" :key="i">
              <h4>{{i?target.title:source.title}}</h4>
              <code>{{item.code}} · {{item.alias}}</code>
              <p>{{item.criteria}}</p>
              <p v-if="item.rationale">{{item.rationale}}</p>
              <pre>{{item.formattedComposition || item.composition}}</pre>
            </section>
          </div>
        </template>
      </article>
    </dialog>
  </section>
</template>
<style scoped>
.audit{container-type:inline-size;font:14px/1.45 var(--klab-font);color:var(--klab-ink);min-width:0;max-width:100%;padding-block:6px 24px;overflow-wrap:anywhere}
.audit *{box-sizing:border-box}
.line{display:flex;align-items:center;gap:8px;flex-wrap:wrap}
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
.baseline strong{margin-right:auto}
.baseline p,.baseline div+p{margin-top:6px}
.tools{margin:16px 0}
.tools input{flex:1;min-width:min(100%,160px);max-width:300px}
.tools .muted,.pagination span{margin-right:auto}
.segment{gap:0;flex-wrap:nowrap}
.segment button:first-child{border-radius:var(--klab-radius) 0 0 var(--klab-radius)}
.segment button:last-child{border-radius:0 var(--klab-radius) var(--klab-radius) 0;margin-left:-1px}
.segment [aria-pressed=true]{color:var(--klab-action-ink);background:var(--klab-action);border-color:var(--klab-action)}
.workspace{display:grid;grid-template-columns:minmax(0,1fr) clamp(284px,32%,380px);gap:18px;align-items:start}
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
.summary button{font:13px var(--klab-font);min-height:74px;padding:8px}
.summary strong,.summary span{display:block}
.summary strong{font-size:16px}
.legend{margin:12px 0}
.issues{min-width:550px}
.pagination{margin-top:10px}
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
  aside{position:static;max-height:none}
  .tiles{max-height:46vh;overflow:auto;padding:2px;grid-template-columns:repeat(auto-fill,minmax(min(100%,134px),1fr))}
  .heading h2{flex-basis:100%}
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
}
@media(max-width:620px){.pair{grid-template-columns:1fr}article{padding:14px}}
</style>
