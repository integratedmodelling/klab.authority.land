<script setup>
import {computed, nextTick, onActivated, onBeforeUnmount, onDeactivated, onMounted, ref, shallowRef} from "vue";
import RuleCondition from "./RuleCondition.vue";
import {checkRevision, score, match} from "./land-audit.mjs";
import {definition, notifyChange, publicationTarget} from "./rule-editor.mjs";

const props=defineProps(["context","session","stale"]);
const emit=defineEmits(["close"]);
const {authority,basis,catalog,code,info}=props.session;
const dialog=ref(null), pane=ref(null);
const entry=shallowRef(null), rule=shallowRef(null), result=shallowRef(null), approval=shallowRef(null);
const busy=ref(""), error=ref(""), published=ref(false), outdated=ref(false);
const discarding=ref(false), onlyMatches=ref(false), limit=ref(25);
const admin=computed(()=>props.context.capabilities?.permissions?.includes("ADMINISTER")===true);
const stale=computed(()=>props.stale || outdated.value);
const draft=computed(()=>{
  if(!rule.value) return "";
  try {return definition(rule.value);} catch {return null;}
});
const original=computed(()=>entry.value && definition(entry.value.rule));
const dirty=computed(()=>!!rule.value && draft.value!==original.value && !published.value);
const configurations=computed(()=>entry.value.vocabulary.filter(v=>v.kind==="composition")
  .sort((a,b)=>a.label.localeCompare(b.label)));
const safeSource=computed(()=>/^https?:\/\//i.test(entry.value.source) ? entry.value.source : null);
const changes=computed(()=>result.value.changes.filter(x=>!onlyMatches.value || match(x.before)!==match(x.after)));
const labels=new Map(info.catalogs.flatMap(c=>c.entries.map(e=>[c.id+"\0"+e.code,
  props.session.titles.get(c.id)+" · "+e.code+" · "+e.label])));
const name=(id,key)=>labels.get(id+"\0"+key) ?? id+" · "+key;
const guidance={
  "Admitted peer":"Two distinct classes would match.",
  "Evidence containment":"One class would satisfy the full description of another.",
  "Unresolved peer":"The rule would no longer distinguish these classes.",
  "Missing ancestor":"A class would match a specific request without matching its parent.",
  "Lost explicit exclusion":"The rule would no longer rule out this class.",
  "Undeclared inclusion":"A class would match outside its declared hierarchy."
};
const ready=computed(()=>result.value?.valid && !result.value.warnings.length &&
  !result.value.issues.length && !result.value.lostCoverage.length && !result.value.lostWitnesses.length &&
  result.value.checked===2*info.catalogs.reduce((n,c)=>n+c.entries.length,0)-1);
const controller=new AbortController();
const path="api/v1/authority/"+encodeURIComponent(authority)+"/preview/audit";
const request=(url,payload)=>props.context.api.request(url,{
  method:"POST",includeProblemDetail:true,signal:controller.signal,
  headers:{"Content-Type":"application/json"},body:JSON.stringify(payload)
});
const command=(operation,values={})=>request("api/v1/authority/codelists",
  {operation,authority,expectedRevision:0,...values});
async function preview(operation,fields={},view=info) {
  const response=await request(path,{operation,revision:view.revision,sourceCatalog:catalog.id,sourceCode:code,
    published:view.published,bundled:view.bundled,...fields});
  checkRevision(view,response);
  if(response.sourceCatalog!==catalog.id || response.sourceCode!==code ||
    (entry.value && response.entryId!==entry.value.entryId)) throw Error("The returned class changed. Reopen this rule.");
  return response;
}
async function run(label,action) {
  if(busy.value) return;
  busy.value=label;
  error.value="";
  try {await action();}
  catch(e) {
    if(String(e.message).startsWith("409")) outdated.value=true;
    else error.value=e.message || "The request failed. Your draft is still here.";
  } finally {busy.value="";}
}
function top() {
  nextTick(()=>{pane.value?.scrollTo(0,0);pane.value?.focus();});
}
function back() {
  approval.value=null;
  result.value=null;
  error.value="";
  top();
}
function chooseComposition(reference) {
  const choice=configurations.value.find(c=>c.reference===reference);
  // Retain original participant names and profile when reverting the composition.
  const source=reference===entry.value.rule.composition ? entry.value.rule : choice.template;
  const {composition,participants,profiles}=source;
  rule.value={...rule.value,composition,participants,profiles};
}
function test() {
  if(stale.value || !draft.value) return;
  run("Testing every affected comparison…",async()=>{
    result.value=await preview("test",{draft:draft.value});
    onlyMatches.value=false;
    limit.value=25;
    top();
  });
}
function review() {
  if(!ready.value || !dirty.value || !admin.value || stale.value) return;
  run("Checking the published rule…",async()=>{
    const {repositoryRevision,...target}=await publicationTarget(command,entry.value);
    let checked=result.value;
    if(basis==="accepted") {
      // Other classes may already have published changes outside the accepted view.
      const current=await request(path,{operation:"describe",published:true});
      if(!current.published || current.policyFingerprint!==info.policyFingerprint)
        throw Error("409 The repository comparison changed.");
      checked=await preview("test",{draft:draft.value},current);
    }
    if(!repositoryRevision || checked.repositoryRevision!==repositoryRevision)
      throw Error("409 The repository changed.");
    if(!checked.valid || checked.warnings.length || checked.checked!==result.value.checked ||
       definition(checked.changes)!==definition(result.value.changes))
      throw Error("Published rules give a different result. Download the draft and test it in Repository preview before publishing.");
    approval.value=target;
    top();
  });
}
function publish() {
  if(!approval.value || stale.value || !ready.value || !admin.value) return;
  const target=approval.value;
  approval.value=null;
  run("Publishing rule…",async()=>{
    await command("UPDATE_DEFINITION",{...target,definition:draft.value});
    published.value=true;
    notifyChange(authority);
    top();
  });
}
function download() {
  const link=document.createElement("a");
  link.download=(authority+"-"+code).replace(/[^a-zA-Z0-9._-]/g,"_")+".json";
  link.href=URL.createObjectURL(new Blob([draft.value],{type:"application/json"}));
  link.click();
  setTimeout(()=>URL.revokeObjectURL(link.href),1000);
}
function close() {
  if(busy.value==="Publishing rule…") return;
  if(discarding.value) discarding.value=false;
  else if(dirty.value) discarding.value=true;
  else emit("close");
}
function show() {if(dialog.value && !dialog.value.open) dialog.value.showModal();}
onMounted(()=>{
  show();
  run("Opening the rule…",async()=>{
    const data=await preview("edit");
    if(!data.rule) throw Error("This class only has an identity. There is no executable rule to edit.");
    entry.value=data;
    rule.value=data.rule;
  });
});
onDeactivated(()=>dialog.value?.close());
onActivated(show);
onBeforeUnmount(()=>{controller.abort();dialog.value?.close();});
</script>

<template>
  <dialog ref="dialog" class="rule-editor" aria-labelledby="editor-heading" @cancel.prevent="close">
    <header>
      <div>
        <p>{{session.title}} · {{code}} · {{session.mode}}</p>
        <h2 id="editor-heading">{{entry?.label || "Edit rule"}}</h2>
      </div>
      <button type="button" @click="close" :disabled="busy==='Publishing rule…'">Close</button>
    </header>

    <section v-if="discarding" class="confirm">
      <h3>Discard your changes?</h3>
      <p>The draft has not been published.</p>
      <div class="row">
        <button type="button" @click="discarding=false">Keep editing</button>
        <button type="button" class="danger" @click="emit('close')">Discard draft</button>
      </div>
    </section>
    <template v-else>
      <div tabindex="-1" class="pane" ref="pane">
        <template v-if="published">
          <h3>Rule published</h3>
          <p>Repository preview shows the new rule. Models use it once Reasoner accepts the updated definitions.</p>
        </template>
        <template v-else-if="approval">
          <h3>Publish {{approval.alias}} to {{authority}}?</h3>
          <p>This updates the shared repository for <strong>{{approval.namespace}}</strong>. Existing models keep using the accepted rules until the authority is refreshed.</p>
          <p>{{result.changes.length}} comparisons changed in {{session.mode}}. The source class and alias stay the same.</p>
          <p>{{rule.provenance.note}}</p>
        </template>
        <template v-else-if="result">
          <h3>{{result.valid ? ready ? "Checks passed" : "Review the changes" : "This rule needs correction"}}</h3>
          <p class="totals"><span>Comparisons tested</span> <strong>{{result.checked.toLocaleString()}}</strong>
            <span>Changed <strong>{{result.changes.length.toLocaleString()}}</strong></span></p>
          <p v-for="(message,i) in result.errors" :key="'e'+i" class="danger">{{message}}</p>
          <template v-if="ready">
            <p class="good">No new classification issues. Every previously covered class still has a match and every previously served request still has support.</p>
          </template>
          <template v-else>
            <p class="danger" v-for="(warning,i) in result.warnings" :key="'w'+i">{{warning}}</p>
            <ul v-if="result.issues.length || result.lostCoverage.length || result.lostWitnesses.length">
              <li v-for="(item,i) in result.issues" :key="'i'+i"><strong>{{item.issue}}</strong> · {{guidance[item.issue]}}
                {{name(item.sourceCatalog,item.sourceCode)}} → {{name(item.targetCatalog,item.targetCode)}}
                ({{score(item.before)}} → {{score(item.after)}})</li>
              <li v-for="c in result.lostCoverage" :key="'c'+c.catalog+c.code">No shared match for {{name(c.catalog,c.code)}}</li>
              <li v-for="c in result.lostWitnesses" :key="'w'+c.catalog+c.code">No class left for {{name(c.catalog,c.code)}}</li>
            </ul>
            <p>Return to the rule to address these findings before publishing here.</p>
          </template>
          <template v-if="result.changes.length">
            <div class="row result-filter"><h4>Before and after</h4>
              <label><input type="checkbox" v-model="onlyMatches" @change="limit=25"> Only gains and losses of matches</label>
            </div>
            <p v-if="!changes.length">No matches gained or lost.</p>
            <article v-for="(change,i) in changes.slice(0,limit)" :key="i">
              <div>{{name(change.sourceCatalog,change.sourceCode)}} → {{name(change.targetCatalog,change.targetCode)}}</div>
              <strong v-if="change.before!==change.after">{{score(change.before)}} → {{score(change.after)}}</strong>
              <span v-if="change.beforeEvidence!==change.afterEvidence">Rule evidence · {{score(change.beforeEvidence)}} → {{score(change.afterEvidence)}}</span>
            </article>
            <button type="button" v-if="changes.length>limit" @click="limit+=25">Show more ({{changes.length-limit}} left)</button>
          </template>
        </template>
        <fieldset v-else-if="rule" :disabled="!!busy">
          <legend>Rule for this class</legend>
          <label class="cover">What covers the site?
            <select :value="rule.composition" @change="chooseComposition($event.target.value)">
              <option v-for="v in configurations" :key="v.reference" :value="v.reference">{{v.label}}</option>
            </select>
          </label>
          <p v-if="entry.rule.composition!==rule.composition" class="hint">Check that each condition still refers to the right part of this pattern.</p>
          <RuleCondition :clause="rule.criteria" :vocabulary="entry.vocabulary" :participants="rule.participants"
            @replace="rule={...rule,criteria:$event}"/>
          <label class="note">Why does this rule fit the class?
            <textarea rows="3" aria-label="Interpretation note" :value="rule.provenance.note"
              @input="rule={...rule,provenance:{...rule.provenance,note:$event.target.value}}"></textarea>
          </label>
          <details>
            <summary>Source and original interpretation</summary>
            <p><a v-if="safeSource" :href="safeSource" target="_blank" rel="noopener noreferrer">{{entry.alias}}</a>
              <span v-else>{{entry.alias}} · {{entry.source}}</span> · {{entry.rule.provenance.sourceCode}}</p>
            <p v-for="(note,i) in new Set([...entry.notes,entry.rule.provenance.note])" :key="i">{{note}}</p>
          </details>
        </fieldset>
      </div>
      <footer v-if="!published">
        <p role="alert" v-if="error" class="danger">{{error}}</p>
        <p role="alert" v-if="stale" class="danger">The definitions changed. Download your draft, then reopen the class to test against the latest rules.</p>
        <p role="status" v-else-if="busy">{{busy}}</p>
        <p role="alert" class="danger" v-else-if="draft===null">Check the measurement limits. Enter decimal numbers or leave optional limits empty.</p>
        <p class="hint" v-else-if="!approval && rule">{{!admin ? "You can test and download drafts. Publishing requires an administrator." :
          basis==="bundled" ? "Bundled review is for testing only. Open a bound catalog to publish." :
          "Testing does not change any catalog."}}</p>
        <div v-if="rule" class="row">
          <button type="button" v-if="approval" :disabled="!!busy" @click="approval=null">Cancel</button>
          <button type="button" v-else :disabled="!draft" @click="download">Download draft</button>
          <span class="space"></span>
          <button type="button" v-if="approval" class="primary" :disabled="!!busy || stale" @click="publish">Publish rule</button>
          <template v-else-if="result">
            <button type="button" :disabled="!!busy" @click="back">Back to rule</button>
            <button type="button" v-if="admin && ready && dirty && basis!=='bundled'" :disabled="!!busy || stale" class="primary" @click="review">Review publication</button>
          </template>
          <button type="button" v-else class="primary" :disabled="!!busy || stale || !draft" @click="test">Test draft</button>
        </div>
      </footer>
    </template>
  </dialog>
</template>

<style scoped>
.rule-editor{width:min(840px,96vw);max-width:96vw;max-height:92dvh;border:0;padding:0;border-radius:8px;
  background:var(--klab-surface);color:var(--klab-ink);box-shadow:var(--klab-shadow);overflow-wrap:anywhere;font:14px/1.45 var(--klab-font)}
.rule-editor[open]{display:flex;flex-direction:column}
.rule-editor::backdrop{background:var(--klab-overlay)}
h2,h3,h4,p{margin:0}
h2,h3{font-size:19px;letter-spacing:-.02em;line-height:1.25}
header,.row,.totals{display:flex;align-items:center;gap:8px}
header{justify-content:space-between;border-bottom:1px solid var(--klab-border)}
header,footer{flex-shrink:0}
header button{flex:none}
header div{min-width:0}
header,footer,.pane,.confirm{padding:16px 24px}
header p,.hint,details,footer p{font-size:13px;color:var(--klab-muted)}
header p{margin-bottom:4px}
.row{flex-wrap:wrap}
.space{flex:1}
.pane,.confirm{overflow:auto;overscroll-behavior:contain}
.pane:focus{outline:none}
.pane>p,.confirm p,details p{margin-block:10px}
fieldset{border:0;min-width:0;padding:0;margin:0}
legend{position:absolute;clip-path:inset(100%);height:1px;width:1px;overflow:hidden}
.cover,.note{display:grid;grid-template-columns:minmax(0,1fr);gap:6px;font-weight:600;margin-bottom:16px}
.note{border-top:1px solid var(--klab-border);padding-top:16px;margin-top:16px}
select,textarea,button{box-sizing:border-box;min-width:0;max-width:100%;font:inherit;font-weight:400;background:var(--klab-surface);color:inherit;
  border:1px solid var(--klab-field-border);border-radius:var(--klab-radius);padding:7px 10px}
textarea{resize:vertical;min-height:74px}
summary,select,button{cursor:pointer}
a,summary{color:var(--klab-action)}
button{font-weight:600}
button.primary{color:var(--klab-action-ink);background:var(--klab-action);border-color:transparent}
button:not(:disabled):hover{background:var(--klab-selection);color:var(--klab-action)}
button:disabled{opacity:.55;cursor:default}
button:focus-visible,select:focus-visible,textarea:focus-visible,summary:focus-visible{outline:2px solid var(--klab-action);outline-offset:2px}
footer{border-top:1px solid var(--klab-border);max-height:40dvh;overflow:auto}
footer p+.row{margin-top:10px}
.totals{gap:12px;flex-wrap:wrap}
.good{color:var(--klab-success)}
.danger{color:var(--klab-danger)}
.result-filter{margin-top:18px;justify-content:space-between}
article{border-top:1px solid var(--klab-border);padding-block:10px;display:grid;gap:3px}
article:first-of-type{margin-top:10px}
article span{color:var(--klab-muted)}
ul{padding-left:20px}
li+li{margin-top:6px}
@media(max-width:600px){
  header,footer,.pane,.confirm{padding:12px}
  button,select{min-height:44px}
  h2{font-size:16px}
  .row{gap:6px}
  .space{display:none}
  .row button{flex:auto}
}
</style>
