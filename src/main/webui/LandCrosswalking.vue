<script setup>
import { computed, nextTick, onActivated, onBeforeUnmount, onDeactivated, onMounted, ref, watch } from "vue";

const props = defineProps(["context", "provider", "binding"]);
const info = ref(null), draft = ref(null), matrix = ref(null), detail = ref(null), selected = ref(null);
const appliedPolicy = ref(null), pendingPolicy = ref(null), policyError = ref("");
const summary = ref(null), summaryError = ref(false), counting = ref(false);
const sourceId = ref(""), targetId = ref(""), basis = ref("binding"), profileId = ref("");
const sourceFilter = ref(""), targetFilter = ref(""), rowStart = ref(0), columnStart = ref(0);
const hideUnknown = ref(false), assumeCommonEvidence = ref(false);
const error = ref(""), detailError = ref(""), loading = ref(false), describing = ref(false);
const full = ref(false), fullDialog = ref(null), expandButton = ref(null), detailDialog = ref(null);
let sequence = 0, descriptorRequest, matrixRequest, detailRequest, timer, refreshTimer, channel, disposed = false;
let summaryRequest, summaryKey;
let active = true;
const clone = value => JSON.parse(JSON.stringify(value));
const providerId = catalog => catalog.providerId ?? catalog.id;
const catalog = id => info.value?.catalogs.find(c => providerId(c) === id);
const storageKey = () => "klab.land.crosswalk:" + JSON.stringify([document.baseURI, info.value.worldview, props.binding.localId]);

function form(policy) {
  const { thresholdTolerances, configurations, ...fields } = policy;
  return { ...fields, thresholds: Object.entries(thresholdTolerances || {}).map(([observable, t]) => ({ observable, ...t })),
    contexts: JSON.stringify(configurations || {}, null, 2) };
}
function parsePolicyForm(fieldsToParse) {
  if (!fieldsToParse) return {};
  const { thresholds, contexts, ...fields } = fieldsToParse;
  try {
    const tolerances = Object.create(null);
    for (const t of thresholds) {
      const observable = t.observable.trim();
      if (!observable || !t.unit.trim() || !String(t.halfWidth).trim()) throw Error("Complete the observable, unit and half-width for each tolerance.");
      if (Object.hasOwn(tolerances, observable)) throw Error("Each observable can have one threshold tolerance.");
      tolerances[observable] = { unit: t.unit.trim(), halfWidth: String(t.halfWidth).trim() };
    }
    if (!/^\d+$/.test(String(fields.steps)) || Number(fields.steps) < 4 || Number(fields.steps) > 40)
      throw Error("Use 4 to 40 precision steps.");
    let configurations;
    try { configurations = JSON.parse(contexts); } catch { throw Error("Enter valid JSON for the quantity configurations."); }
    if (!configurations || typeof configurations !== "object" || Array.isArray(configurations)) throw Error("Quantity configurations must be a JSON object.");
    return { policy: { ...fields, steps: Number(fields.steps), configurations, thresholdTolerances: tolerances } };
  } catch (e) { return { error: e.message }; }
}
const settings = computed(() => parsePolicyForm(draft.value));
const samePolicy = (first, second) => JSON.stringify(first) === JSON.stringify(second);
const normalizedPolicy = policy => parsePolicyForm(form(policy)).policy;
const dirty = computed(() => draft.value && (settings.value.error || !samePolicy(settings.value.policy, appliedPolicy.value)));
const customized = computed(() => info.value && !samePolicy(appliedPolicy.value, normalizedPolicy(info.value.policy)));
const availableProfiles = data => data?.harmonizedProfiles ?? (data?.harmonizedProfile ? [data.harmonizedProfile] : []);
const profiles = computed(() => availableProfiles(info.value));
const activeProfile = computed(() => profiles.value.find(profile => profile.id === profileId.value) ?? profiles.value[0]);
const inputs = computed(() => ({ revision: info.value?.revision, sourceCatalog: catalog(sourceId.value)?.id, targetCatalog: catalog(targetId.value)?.id,
  sourceOffset: rowStart.value, targetOffset: columnStart.value, sourceFilter: sourceFilter.value, targetFilter: targetFilter.value,
  basis: basis.value, assumeCommonEvidence: basis.value === "harmonized" && assumeCommonEvidence.value,
  harmonizedProfileId: basis.value === "harmonized" && info.value?.harmonizedProfiles ? activeProfile.value?.id : undefined }));
const inspected = computed(() => JSON.stringify({ authority: props.binding?.localId, worldview: info.value?.worldview,
  sourceCatalog: inputs.value.sourceCatalog, targetCatalog: inputs.value.targetCatalog, basis: basis.value,
  ...(basis.value === "harmonized" ? { harmonizedProfile: activeProfile.value, assumeCommonEvidence: assumeCommonEvidence.value } : { mediation: appliedPolicy.value }) }, null, 2));
function remember() {
  if (!info.value || !appliedPolicy.value) return;
  const { assumeCommonEvidence: _scenario, ...selection } = inputs.value;
  try { sessionStorage.setItem(storageKey(), JSON.stringify({ baseline: info.value.policy, draft: draft.value, policy: appliedPolicy.value, ...selection, selectedProfileId: profileId.value,
    sourceProviderId: sourceId.value, targetProviderId: targetId.value, hideUnknown: hideUnknown.value })); } catch {}
}
function useWorldviewPolicy(policy) {
  draft.value = form(policy);
  appliedPolicy.value = settings.value.policy;
  pendingPolicy.value = null;
  policyError.value = "";
}
function restore(data) {
  let saved;
  try { saved = JSON.parse(sessionStorage.getItem(storageKey())); } catch {}
  useWorldviewPolicy(data.policy);
  basis.value = data.mode === "RULES" ? "binding" : "interpretations";
  const choices = availableProfiles(data);
  profileId.value = choices.some(profile => profile.id === saved?.selectedProfileId)
    ? saved.selectedProfileId : (choices[0]?.id ?? "");
  if (saved?.draft && samePolicy(saved.baseline, data.policy)) {
    draft.value = saved.draft;
    const savedPolicy = saved.policy && normalizedPolicy(saved.policy);
    if (savedPolicy && !samePolicy(savedPolicy, appliedPolicy.value)) pendingPolicy.value = savedPolicy;
  }
  if (saved) {
    sourceId.value = saved.sourceProviderId ?? saved.sourceCatalog;
    targetId.value = saved.targetProviderId ?? saved.targetCatalog;
    basis.value = choices.length && saved.basis === "harmonized" ? "harmonized"
      : data.mode !== "RULES" && saved.basis === "interpretations" ? "interpretations" : "binding";
    sourceFilter.value = saved.sourceFilter || "";
    targetFilter.value = saved.targetFilter || "";
    hideUnknown.value = saved.hideUnknown === true;
    rowStart.value = saved.sourceOffset || 0;
    columnStart.value = saved.targetOffset || 0;
  }
}
function post(payload, request, refresh = false) {
  const path = "api/v1/authority/" + encodeURIComponent(props.binding.localId) + "/preview/crosswalking";
  return props.context.api.request(path + (refresh ? "?refresh=true" : ""), { method: "POST", signal: request.signal,
    includeProblemDetail: true, headers: { "Content-Type": "application/json" }, body: JSON.stringify(payload) });
}
function closeDetail() {
  detailRequest?.abort();
  if (detailDialog.value?.open) detailDialog.value.close();
  selected.value = null;
  detail.value = null;
  detailError.value = "";
}
function clearMatrix() {
  ++sequence;
  clearTimeout(timer);
  matrixRequest?.abort();
  closeDetail();
  matrix.value = null;
}
function summaryQuery(policy) {
  const { sourceOffset, targetOffset, ...selection } = inputs.value;
  return { operation: "summary", ...selection, policy };
}
function clearSummary() {
  summaryRequest?.abort();
  summaryKey = undefined;
  summary.value = null;
  counting.value = false;
  summaryError.value = false;
}
async function loadSummary() {
  const query = summaryQuery(appliedPolicy.value);
  const key = JSON.stringify(query);
  if (key === summaryKey && !summaryError.value) return;
  clearSummary();
  summaryKey = key;
  counting.value = true;
  const expectedFingerprint = matrix.value.policyFingerprint;
  const request = summaryRequest = new AbortController();
  try {
    const result = await post(query, request);
    if (request.signal.aborted || disposed) return;
    if (result.revision !== query.revision || result.policyFingerprint !== expectedFingerprint) {
      clearSummary();
      queueRefresh();
      return;
    }
    summary.value = result;
  } catch (e) {
    if (request.signal.aborted || disposed) return;
    if (String(e.message).startsWith("409")) {
      clearSummary();
      queueRefresh();
    } else summaryError.value = true;
  } finally {
    if (request === summaryRequest) counting.value = false;
  }
}
function schedule() {
  if (!active) return;
  clearMatrix();
  if (disposed || describing.value || !info.value) return;
  error.value = "";
  loading.value = false;
  if (!sourceId.value || !targetId.value || !appliedPolicy.value) return;
  const current = sequence;
  const pending = pendingPolicy.value;
  if (summaryKey && summaryKey !== JSON.stringify(summaryQuery(pending ?? appliedPolicy.value))) clearSummary();
  loading.value = true;
  timer = setTimeout(async () => {
    const request = matrixRequest = new AbortController();
    try {
      const result = await post({ operation: "matrix", ...inputs.value, policy: pending ?? appliedPolicy.value }, request);
      if (current !== sequence || disposed) return;
      if (pending) {
        appliedPolicy.value = pending;
        pendingPolicy.value = null;
      }
      matrix.value = result;
      remember();
      // Counting other pages can take longer than the matrix itself. Only do that
      // when requested. A complete single page already contains both decisions.
      const total = result.source.total * result.target.total;
      const cells = result.cells.flat();
      if (cells.length === total) {
        summaryKey = JSON.stringify(summaryQuery(appliedPolicy.value));
        summary.value = { pairCount: total, nonUnknownCount: cells.filter(cell =>
          cell.forward.status !== "UNKNOWN" || cell.reverse.status !== "UNKNOWN").length };
      }
    } catch (e) {
      if (current !== sequence || disposed) return;
      if (String(e.message).startsWith("409")) { queueRefresh(); return; }
      if (pending) {
        pendingPolicy.value = null;
        policyError.value = e.message;
        schedule();
        return;
      }
      error.value = e.message;
    } finally { if (current === sequence && !disposed) loading.value = false; }
  }, 180);
}
watch([sourceId, sourceFilter], () => { rowStart.value = 0; }, { flush: "sync" });
watch([targetId, targetFilter], () => { columnStart.value = 0; }, { flush: "sync" });
watch(basis, value => {
  assumeCommonEvidence.value = false;
  if (value === "harmonized") pendingPolicy.value = null;
}, { flush: "sync" });
watch(profileId, () => { assumeCommonEvidence.value = false; }, { flush: "sync" });
watch(inputs, schedule, { flush: "sync" });
watch(draft, () => { policyError.value = ""; }, { deep: true, flush: "sync" });
watch(hideUnknown, remember);
function applyPolicy() {
  if (!settings.value.policy) return;
  policyError.value = "";
  pendingPolicy.value = settings.value.policy;
  schedule();
}
function resetPolicy() {
  draft.value = form(info.value.policy);
  if (dirty.value) applyPolicy();
  else remember();
}
async function refresh() {
  if (disposed || !active || !props.binding) return;
  descriptorRequest?.abort();
  const request = descriptorRequest = new AbortController();
  describing.value = true;
  clearMatrix();
  loading.value = false;
  error.value = "";
  try {
    const data = await post({ operation: "describe" }, request, true);
    if (disposed || request.signal.aborted) return;
    const previous = info.value;
    info.value = data;
    if (!previous) restore(data);
    else if (!samePolicy(previous.policy, data.policy)) useWorldviewPolicy(data.policy);
    if (!catalog(sourceId.value)) sourceId.value = data.catalogs.length ? providerId(data.catalogs[0]) : "";
    if (!catalog(targetId.value)) {
      const other = data.catalogs.find(c => providerId(c) !== sourceId.value);
      targetId.value = other ? providerId(other) : sourceId.value;
    }
    const choices = availableProfiles(data);
    if (!choices.length && basis.value === "harmonized") basis.value = "binding";
    if (!choices.some(profile => profile.id === profileId.value)) profileId.value = choices[0]?.id ?? "";
    if (previous?.revision !== data.revision)
      assumeCommonEvidence.value = false;
    if (data.mode === "RULES" && basis.value === "interpretations") basis.value = "binding";
    describing.value = false;
    schedule();
  } catch (e) {
    if (!disposed && !request.signal.aborted) { error.value = e.message; describing.value = false; }
  }
}
function queueRefresh() {
  if (disposed || !active || document.hidden) return;
  describing.value = true;
  clearMatrix();
  descriptorRequest?.abort();
  clearTimeout(refreshTimer);
  refreshTimer = setTimeout(refresh, 60);
}
function changed(change) {
  if (change?.authority === props.binding?.localId && change.service === document.baseURI) queueRefresh();
}
const onChange = event => changed(event.detail);
onMounted(() => {
  void refresh();
  window.addEventListener("focus", queueRefresh);
  window.addEventListener("pageshow", queueRefresh);
  document.addEventListener("visibilitychange", queueRefresh);
  window.addEventListener("klab-authority-definitions", onChange);
  try {
    channel = new BroadcastChannel("klab-authority-definitions");
    channel.onmessage = event => changed(event.data);
  } catch { /* Reopening or focusing the page also checks for published edits. */ }
});
// KeepAlive removes the panel without unmounting it. Do not compare thousands
// of hidden pairs on every focus event while the user is in Search or Audit.
onDeactivated(() => {
  active = false;
  clearTimeout(refreshTimer);
  descriptorRequest?.abort();
  clearMatrix();
  clearSummary();
});
onActivated(() => {
  if (active) return;
  active = true;
  void refresh();
});
onBeforeUnmount(() => {
  disposed = true;
  remember();
  clearTimeout(refreshTimer);
  descriptorRequest?.abort();
  clearMatrix();
  clearSummary();
  channel?.close();
  window.removeEventListener("focus", queueRefresh);
  window.removeEventListener("pageshow", queueRefresh);
  document.removeEventListener("visibilitychange", queueRefresh);
  window.removeEventListener("klab-authority-definitions", onChange);
});

async function toggleFull() {
  if (full.value) { fullDialog.value.close(); return; }
  full.value = true;
  await nextTick();
  fullDialog.value.showModal();
  expandButton.value?.focus();
}
async function restored() { full.value = false; await nextTick(); expandButton.value?.focus(); }
const verdicts = { COMPATIBLE: "Match", INCOMPATIBLE: "Excluded", UNKNOWN: "Unknown", UNSUPPORTED: "Unsupported" };
const symbols = { equivalent: ["=", "Equivalent"], both: ["↔", "Both directions"], forward: ["→", "Source to target"],
  reverse: ["←", "Target to source"], excluded: ["×", "Excluded"], unsupported: ["!", "Unsupported"], unknown: ["?", "Unknown"] };
function kind(c) {
  const f = c.forward.status === "COMPATIBLE", r = c.reverse.status === "COMPATIBLE";
  if (f && r) return c.forward.distance === 0 && c.reverse.distance === 0 ? "equivalent" : "both";
  if (f) return "forward";
  if (r) return "reverse";
  if ([c.forward.status, c.reverse.status].includes("INCOMPATIBLE")) return "excluded";
  return [c.forward.status, c.reverse.status].includes("UNSUPPORTED") ? "unsupported" : "unknown";
}
const visibleMatrix = computed(() => {
  if (!matrix.value) return null;
  const { source, target, cells } = matrix.value;
  const kindByCell = cells.map(row => row.map(kind));
  const showCell = (i, j) => !hideUnknown.value || kindByCell[i][j] !== "unknown";
  const columns = target.classes.map((targetClass, index) => ({ targetClass, index }))
    .filter(({ index }) => !hideUnknown.value || cells.some((_, row) => showCell(row, index)));
  const rows = source.classes.map((sourceClass, row) => ({ sourceClass, cells: columns.map(({ targetClass, index }) => ({
    targetClass, verdict: cells[row][index], kind: kindByCell[row][index], shown: showCell(row, index),
  })) })).filter(row => !hideUnknown.value || row.cells.some(cell => cell.shown));
  return { columns, rows };
});
function cellLabel(s, t, cell) {
  return s.label + " / " + t.label + ". Source to target: " + verdicts[cell.forward.status] +
    ". Target to source: " + verdicts[cell.reverse.status] + ".";
}
function move(axis, sign) {
  const window = matrix.value[axis];
  const next = Math.max(0, window.offset + sign * window.limit);
  if (axis === "source") rowStart.value = next; else columnStart.value = next;
}
async function inspect(source, target) {
  const expected = matrix.value?.policyFingerprint;
  if (!expected) return;
  closeDetail();
  selected.value = { source, target };
  await nextTick();
  if (!selected.value || disposed) return;
  detailDialog.value.showModal();
  const request = detailRequest = new AbortController();
  try {
    const response = await post({ ...inputs.value, policy: appliedPolicy.value, operation: "detail", sourceCode: source.code, targetCode: target.code }, request);
    if (!request.signal.aborted && !disposed) {
      if (response.policyFingerprint !== expected || response.revision !== inputs.value.revision) { queueRefresh(); return; }
      detail.value = response;
    }
  } catch (e) {
    if (!request.signal.aborted && !disposed) {
      if (String(e.message).startsWith("409")) queueRefresh();
      else detailError.value = e.message;
    }
  }
}
const bounds = value => value ? value.lower === value.upper ? value.lower : value.lower + "–" + value.upper : "Unassessed";
function directionReasons(key) {
  const result = detail.value;
  return result[key].explanations.filter(text => !result.quantitativeReasons?.includes(text)
    && !text.startsWith("Mediation policy ") && !text.includes(" candidate-to-target fit "));
}
const extraEvidence = computed(() => detail.value?.exact.explanations.filter(text =>
  !directionReasons("forward").includes(text) && !directionReasons("reverse").includes(text)) || []);
const link = uri => /^https?:\/\//i.test(uri);
</script>

<template>
  <div>
    <Teleport to="body"><dialog ref="fullDialog" class="lcw-full" aria-label="Full-page crosswalking" @close="restored" /></Teleport>
    <Teleport :to="fullDialog || 'body'" :disabled="!full">
      <section class="lcw">
        <header class="heading"><div><h2>Crosswalking</h2><p>Compare class definitions in both directions under a local mediation policy.</p></div>
          <button ref="expandButton" type="button" class="icon" :title="full ? 'Exit full page' : 'Expand to full page'"
            :aria-label="full ? 'Exit full page' : 'Expand to full page'" :aria-expanded="full" @click="toggleFull">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
              <path :d="full ? 'M9 3v6H3m12-6v6h6M3 15h6v6m6 0v-6h6' : 'M3 9V3h6m6 0h6v6M3 15v6h6m6 0h6v-6'"/>
            </svg>
          </button>
        </header>
        <p v-if="!binding" role="status">Choose a worldview binding to compare its catalogs.</p>
        <template v-if="info && draft">
          <div class="catalogs">
            <label v-for="axis in ['source','target']" :key="axis">{{ axis === 'source' ? 'Source catalog · rows' : 'Target catalog · columns' }}
              <select :value="axis === 'source' ? sourceId : targetId" @change="axis === 'source' ? sourceId = $event.target.value : targetId = $event.target.value">
                <option v-for="c in info.catalogs" :key="providerId(c)" :value="providerId(c)">{{ c.id !== providerId(c) ? c.id + ' · ' : '' }}{{ c.title }} ({{ c.count }})</option>
              </select>
            </label>
          </div>
          <p v-if="!info.catalogs.length" role="status">This binding has no enabled catalogs.</p>
          <p v-if="info.coverageComparison === 'COMPLETE' && basis !== 'harmonized' && (info.mode === 'RULES' || basis === 'interpretations')">
            Rule coverage is treated as complete. A missing required coverage rejects that direction without proving disjointness.
          </p>
          <p v-if="info.quantitativeComparison?.advisory?.length && basis !== 'harmonized' && (info.mode === 'RULES' || basis === 'interpretations')">
            The worldview marks {{ info.quantitativeComparison.advisory.length }} quantitative selectors advisory for comparison.
            The native rules still show their original requirements.
          </p>
          <label v-if="info.mode !== 'RULES' || profiles.length" class="basis">Compare using
            <select v-model="basis">
              <option value="binding">{{ info.mode === 'RULES' ? 'Published rules' : 'Published source identities' }}</option>
              <option v-if="info.mode !== 'RULES'" value="interpretations">Local catalog interpretations</option>
              <option v-if="profiles.length" value="harmonized">Harmonized meaning</option>
            </select>
            <small v-if="basis === 'harmonized'">Harmonized meaning does not change native class membership.</small>
            <small v-else-if="info.mode !== 'RULES'">Source identities use explicit ancestry. Local interpretations test available definitions against this worldview.</small>
          </label>
          <section v-if="basis === 'harmonized' && activeProfile">
            <label v-if="profiles.length > 1">Shared comparison profile
              <select v-model="profileId">
                <option v-for="profile in profiles" :key="profile.id" :value="profile.id">{{ profile.label }} · {{ profile.revision }}</option>
              </select>
            </label>
            <h4>{{ activeProfile.label }} · {{ activeProfile.revision }}</h4>
            <ul><li v-for="condition in activeProfile.preconditions" :key="condition">{{ condition }}</li></ul>
            <label><input v-model="assumeCommonEvidence" type="checkbox"> Illustrate the comparison assuming these conditions hold</label>
            <p>This does not test any observations. Without the assumption, the harmonized comparison is unknown.</p>
          </section>
          <details v-if="basis !== 'harmonized'" class="settings"><summary>Mediation parameters <small aria-live="polite">{{ pendingPolicy ? 'Applying changes…' : dirty ? 'Unapplied changes' : customized ? 'Local parameters active' : 'Worldview defaults active' }}</small></summary>
            <p v-if="basis === 'binding' && info.mode !== 'RULES'">Select Local catalog interpretations above to assess mediation parameters.</p>
            <div class="fields">
              <label>Quantitative mediation<select v-model="draft.version"><option value="disabled">Disabled</option><option value="fuzzy-ratios-1">Fuzzy ratios and thresholds</option></select></label>
              <label>Admission<select v-model="draft.admission" :disabled="draft.version === 'disabled'"><option value="PROVEN_ONLY">Proven only</option><option value="ALPHA_CUT">Alpha cut</option></select></label>
              <label>Admission alpha<input v-model="draft.admissionAlpha" inputmode="decimal" :disabled="draft.version === 'disabled' || draft.admission !== 'ALPHA_CUT'"></label>
              <label>Overlap threshold<input v-model="draft.overlapThreshold" inputmode="decimal" :disabled="draft.version === 'disabled'"></label>
              <label>Spread mode<select v-model="draft.spreadMode" :disabled="draft.version === 'disabled'"><option>RELATIVE</option><option>ABSOLUTE</option></select></label>
              <label>Spread<input v-model="draft.spread" inputmode="decimal" :disabled="draft.version === 'disabled'"></label>
              <label>Precision steps<input v-model="draft.steps" inputmode="numeric" :disabled="draft.version === 'disabled'"></label>
            </div>
            <fieldset :disabled="draft.version === 'disabled'"><legend>Observable threshold tolerances</legend>
              <div v-for="(t,i) in draft.thresholds" :key="i" class="tolerance">
                <label>Observable<input v-model="t.observable" placeholder="land:ImperviousFraction"></label>
                <label>Unit<input v-model="t.unit"></label><label>Half-width<input v-model="t.halfWidth" inputmode="decimal"></label>
                <button type="button" @click="draft.thresholds.splice(i,1)">Remove</button>
              </div>
              <button type="button" @click="draft.thresholds.push({observable:'',unit:'1',halfWidth:''})">Add tolerance</button>
            </fieldset>
            <details><summary>Quantity configurations</summary><label>Configuration mappings (JSON)<textarea v-model="draft.contexts" rows="6" spellcheck="false"/></label></details>
            <div class="policy-actions">
              <button type="button" :disabled="!dirty || !!settings.error || !!pendingPolicy || describing || !sourceId || !targetId" @click="applyPolicy">Apply and recalculate</button>
              <button type="button" :disabled="(!dirty && !customized) || !!pendingPolicy || describing || !sourceId || !targetId" @click="resetPolicy">Reset to worldview</button>
            </div>
            <p v-if="settings.error || policyError" role="alert">{{ settings.error || policyError }}</p>
          </details>
          <details class="settings"><summary>Inspect local configuration</summary>
            <p>These are the settings in use for {{ binding.localId }} in {{ info.worldview }} in this browser tab.</p>
            <textarea aria-label="Local comparison configuration" readonly rows="9" :value="inspected" spellcheck="false"/>
          </details>
          <div v-if="info.catalogs.length" class="filters">
            <label>Filter source classes<input v-model="sourceFilter" type="search" maxlength="256" placeholder="Code or class name"></label>
            <label>Filter target classes<input v-model="targetFilter" type="search" maxlength="256" placeholder="Code or class name"></label>
            <label class="result-filter"><input v-model="hideUnknown" type="checkbox"> Hide pairs that are unknown in both directions</label>
          </div>
        </template>
        <p v-if="describing || loading" role="status">{{ describing ? 'Reading current class definitions…' : pendingPolicy ? 'Recalculating with new mediation parameters…' : 'Comparing classes…' }}</p>
        <p v-if="error" role="alert">{{ error }} <button type="button" @click="refresh">Refresh</button></p>
        <template v-if="matrix">
          <p v-if="summaryError" role="status">Could not count comparisons. <button type="button" @click="loadSummary">Retry count</button></p>
          <p v-else-if="summary" role="status">{{ summary.nonUnknownCount.toLocaleString() }} of {{ summary.pairCount.toLocaleString() }} pairs with a non-UNKNOWN result across all pages.</p>
          <p v-else-if="counting" role="status">Counting comparisons across all pages…</p>
          <p v-else>{{ (matrix.source.total * matrix.target.total).toLocaleString() }} pairs across all pages.
            <button type="button" @click="loadSummary">Count results across all pages</button>
          </p>
          <div class="legend" aria-label="Match legend"><span v-for="([symbol,label],key) in symbols" :key="key"><b :class="key">{{ symbol }}</b> {{ label }}</span></div>
          <p v-if="!matrix.source.total || !matrix.target.total" role="status">No classes match the selected filters.</p>
          <p v-else-if="!visibleMatrix.rows.length" role="status">All comparisons on this page are unknown in both directions.</p>
          <div v-else class="grid-scroll" tabindex="0" role="region" aria-label="Crosswalk comparison matrix">
            <table><caption class="sr">Rows are source classes. Columns are target classes. Select a comparison for its evidence in both directions.</caption>
              <thead><tr><th scope="col">Source ↓<br>Target →</th><th v-for="{ targetClass: t } in visibleMatrix.columns" :key="t.code" scope="col"><code>{{ t.code }}</code>{{ t.label }}</th></tr></thead>
              <tbody><tr v-for="{ sourceClass: s, cells } in visibleMatrix.rows" :key="s.code"><th scope="row"><code>{{ s.code }}</code>{{ s.label }}</th>
                <td v-for="{ targetClass: t, verdict, kind, shown } in cells" :key="t.code">
                  <button v-if="shown" type="button" class="cell" :class="kind" :title="cellLabel(s,t,verdict)"
                    :aria-label="cellLabel(s,t,verdict)" @click="inspect(s,t)">{{ symbols[kind][0] }}</button>
                </td></tr></tbody>
            </table>
          </div>
          <div class="pagers"><nav v-for="axis in ['source','target']" :key="axis" :aria-label="axis + ' class pages'">
            <span>{{ axis === 'source' ? 'Rows' : 'Columns' }} {{ matrix[axis].total ? matrix[axis].offset+1 : 0 }}–{{ matrix[axis].offset+matrix[axis].classes.length }} of {{ matrix[axis].total }}</span>
            <button :disabled="!matrix[axis].offset" :aria-label="'Previous '+axis+' classes'" @click="move(axis,-1)">‹</button>
            <button :disabled="matrix[axis].offset+matrix[axis].limit >= matrix[axis].total" :aria-label="'Next '+axis+' classes'" @click="move(axis,1)">›</button>
          </nav></div>
        </template>
        <dialog ref="detailDialog" class="cell-dialog" aria-label="Match explanation" @close="!detailDialog.open && closeDetail()">
          <template v-if="selected"><header class="heading"><h3>{{ selected.source.label }} / {{ selected.target.label }}</h3>
            <button type="button" autofocus @click="closeDetail">Close</button></header>
            <p v-if="detailError" role="alert">{{ detailError }}</p><p v-else-if="!detail" role="status">Reading comparison evidence…</p>
            <template v-else>
              <section v-if="detail.basis === 'harmonized'">
                <h4>Harmonized meaning · {{ detail.harmonizedProfile?.label }}</h4>
                <p v-if="detail.harmonizedProfile">Profile {{ detail.harmonizedProfile.id }} · {{ detail.harmonizedProfile.revision }}</p>
                <p>{{ detail.assumeCommonEvidence ? 'Illustration with shared evidence assumed. No observations were checked.' : 'Common evidence is not established.' }}</p>
                <p v-if="detail.nativeExact">Native exact comparison: {{ detail.nativeExact.status }}.</p>
                <details v-if="detail.sourceProjection || detail.targetProjection"><summary>Projection pins and native conditions retained</summary>
                  <section v-for="axis in ['source','target']" :key="axis">
                    <template v-if="detail[axis+'Projection']">
                      <h5>{{ axis === 'source' ? 'Source' : 'Target' }}</h5>
                      <p>{{ detail[axis+'Projection'].catalog }} · {{ detail[axis+'Projection'].version }} · code {{ detail[axis+'Projection'].code }} · {{ detail[axis+'Projection'].edition }}</p>
                      <ul><li v-for="note in detail[axis+'Projection'].residual" :key="note">{{ note }}</li></ul>
                    </template>
                  </section>
                </details>
              </section>
              <div class="directions"><section v-for="key in ['forward','reverse']" :key="key">
                <h4>{{ key === 'forward' ? 'Source → target' : 'Target → source' }}</h4>
                <strong>{{ verdicts[detail[key].status] }}<template v-if="detail[key].distance >= 0"> · distance {{ detail[key].distance }}</template></strong>
                <template v-if="detail[key+'Unproven']?.length"><p><b>Exact requirements without proof</b></p><ul><li v-for="text in detail[key+'Unproven']" :key="text" class="requirement">{{ text }}</li></ul></template>
                <p v-for="reason in directionReasons(key)" :key="reason">{{ reason }}</p>
                <p v-for="t in detail.thresholds" :key="t.observable">{{ t.observable }} · threshold fit {{ bounds(key === 'forward' ? t.leftForRight : t.rightForLeft) }}</p>
              </section></div>
              <h4 v-if="extraEvidence.length || detail.quantitativeStatus">Comparison evidence</h4><p v-for="text in extraEvidence" :key="text">{{ text }}</p>
              <details v-if="detail.sourceAdvisory?.length || detail.targetAdvisory?.length">
                <summary>Worldview advisory quantities</summary>
                <p v-if="detail.nativeExact">Native exact comparison: {{ detail.nativeExact.status }}.</p>
                <ul>
                  <li v-for="reason in detail.sourceAdvisory" :key="'source-' + reason">Source: {{ reason }}</li>
                  <li v-for="reason in detail.targetAdvisory" :key="'target-' + reason">Target: {{ reason }}</li>
                </ul>
              </details>
              <p v-if="detail.quantitativeStatus">Quantitative overlap · {{ bounds(detail.overlap) }} ({{ detail.overlapDecision }})</p>
              <p v-for="t in detail.thresholds" :key="t.observable">{{ t.observable }} · half-width {{ t.halfWidth }} {{ t.unit === '1' ? '(fraction)' : t.unit }}</p>
              <p v-for="s in detail.scopes" :key="s.path.join('.')">{{ s.context.interpretation }} · {{ s.context.measure }} · overlap {{ bounds(s.overlap) }}</p>
              <details v-if="detail.quantitativeReasons?.length"><summary>Quantitative method</summary><ul><li v-for="reason in detail.quantitativeReasons" :key="reason">{{ reason }}</li></ul></details>
              <details v-for="axis in ['source','target']" :key="axis"><summary>{{ axis === 'source' ? 'Source definition' : 'Target definition' }} · {{ detail[axis].code }}</summary>
                <p>{{ detail[axis].label }} · {{ detail[axis].edition }} · {{ detail[axis].review }}</p>
                <template v-if="detail[axis].composition">
                  <p class="rule-label"><strong>Cover pattern</strong></p>
                  <pre class="rule-text"><code>{{ detail[axis].formattedComposition ?? detail[axis].composition }}</code></pre>
                </template>
                <template v-if="detail[axis].criteria">
                  <p class="rule-label"><strong>Criteria</strong></p>
                  <pre class="rule-text"><code>{{ detail[axis].criteria }}</code></pre>
                </template>
                <p v-if="detail[axis].rationale"><strong>Why this rule:</strong> {{ detail[axis].rationale }}</p>
                <a v-if="link(detail[axis].source)" :href="detail[axis].source" target="_blank" rel="noopener noreferrer">Catalog source</a>
              </details>
            </template>
          </template>
        </dialog>
      </section>
    </Teleport>
  </div>
</template>

<style scoped>
.lcw, .lcw-full, .cell-dialog {
  color: var(--klab-ink, #22312c);
  background: var(--klab-surface, #fff);
  font: inherit;
}
.lcw { display: grid; gap: 1rem; min-width: 0; font: 1rem/1.5 var(--klab-font, system-ui); }
.lcw * { box-sizing: border-box; }
.heading, .pagers, .legend, .pagers nav, .policy-actions { display: flex; align-items: center; gap: .65rem; }
.heading, .pagers { justify-content: space-between; }
.heading h2, .heading h3, .lcw h4, .lcw p { margin: 0; }
.heading p, .basis small, .settings summary small { color: var(--klab-muted, #53665b); }
.heading h2 { font: 600 1.5rem/1.3 var(--klab-font, system-ui); letter-spacing: -.02em; }
.heading h3 { font: 600 1.2rem/1.35 var(--klab-font, system-ui); }
.lcw h4 { font: 600 1rem/1.4 var(--klab-font, system-ui); }
.heading p { margin-top: .25rem; }
.lcw label { display: grid; gap: .35rem; font-size: .9rem; font-weight: 600; min-width: 0; }
.lcw .result-filter { display: flex; align-items: center; gap: .55rem; grid-column: 1 / -1; width: fit-content; }
.lcw select, .lcw input, .lcw textarea, .lcw button {
  font: inherit; color: inherit; background: var(--klab-surface, #fff);
  border: 1px solid var(--klab-border, #a5b4ab); border-radius: .35rem;
}
.lcw select, .lcw input, .lcw textarea { width: 100%; min-width: 0; padding: .5rem; font-weight: 400; }
.lcw .result-filter input { width: auto; margin: 0; }
.lcw textarea { font: .85rem/1.5 ui-monospace, monospace; resize: vertical; }
.lcw button { cursor: pointer; padding: .4rem .7rem; }
.lcw button:disabled, .lcw :is(input, select):disabled { opacity: .55; cursor: default; }
.lcw :is(button, input, select, summary, textarea, .grid-scroll, a):focus-visible {
  outline: 3px solid var(--klab-action, #216e57); outline-offset: 2px;
}
.lcw .icon { flex: 0 0 44px; height: 44px; display: grid; place-items: center; }
.icon svg { width: 20px; height: 20px; }
.catalogs, .fields, .filters, .directions, .tolerance { display: grid; gap: .8rem 1rem; }
.catalogs, .filters, .directions { grid-template-columns: repeat(2, minmax(0, 1fr)); }
.fields { grid-template-columns: repeat(auto-fit, minmax(min(100%, 10rem), 1fr)); }
.lcw details { min-width: 0; }
.settings { border-block-start: 1px solid var(--klab-border, #c8d2cc); }
.lcw summary { display: list-item; list-style: disclosure-closed inside; cursor: pointer; padding: .55rem 0; font-weight: 600; }
.lcw details[open] > summary { list-style-type: disclosure-open; }
.settings summary small { margin-inline-start: .55rem; font-weight: 400; }
.settings[open] > :not(summary) { margin-top: .65rem; }
.settings fieldset { min-width: 0; padding: .75rem; border: 1px solid var(--klab-border, #c8d2cc); }
.settings legend { padding-inline: .3rem; }
.tolerance { grid-template-columns: 2fr 1fr 1fr auto; align-items: end; margin-bottom: .65rem; }
.legend, .pagers, .policy-actions { flex-wrap: wrap; }
.legend { gap: .4rem 1rem; font-size: .85rem; }
.legend span { white-space: nowrap; }
.legend b { display: inline-grid; place-items: center; min-width: 1.55rem; height: 1.55rem; border-radius: .25rem; }
.grid-scroll { overflow: auto; max-height: 65vh; min-width: 0; border: 1px solid var(--klab-border, #bdc9c1); border-radius: .35rem; }
.grid-scroll table { width: 100%; border-spacing: 0; font-size: .86rem; line-height: 1.3; }
.grid-scroll :is(th,td) { border-inline-end: 1px solid var(--klab-border, #cfdbd3); border-block-end: 1px solid var(--klab-border, #cfdbd3); }
.grid-scroll th { padding: .55rem; text-align: start; background: var(--klab-surface, #fff); overflow-wrap: anywhere; }
.grid-scroll thead th { position: sticky; top: 0; z-index: 1; min-width: 7.3rem; }
.grid-scroll th:first-child { position: sticky; left: 0; min-width: 9.5rem; max-width: 15rem; z-index: 1; }
.grid-scroll thead th:first-child { z-index: 2; }
.grid-scroll code { display: block; font-size: .8rem; font-weight: 400; color: var(--klab-muted, #53665b); }
.grid-scroll td { text-align: center; padding: 2px; }
.lcw .cell { min-height: 44px; width: 100%; border: 0; font-size: 1.2rem; font-weight: 650; }
.lcw .equivalent { background: var(--klab-success-bg, #d3ecdf); color: var(--klab-success, #155137); }
.lcw .both { background: var(--klab-success-bg, #e2eee5); color: var(--klab-success, #235d40); }
.lcw :is(.forward, .reverse) { background: var(--klab-selection, #e4eef6); color: var(--klab-action, #254f6c); }
.lcw .excluded { background: var(--klab-danger-bg, #f5e5e0); color: var(--klab-danger, #823d31); }
.lcw :is(.unknown, .unsupported) { background: var(--klab-surface, #fff); color: var(--klab-muted, #53665b); }
.lcw .cell:hover { box-shadow: inset 0 0 0 2px currentColor; }
.lcw .cell:focus-visible { outline-offset: -3px; }
.pagers { font-size: .86rem; }
.pagers button { min-width: 2rem; }
.lcw-full { position: fixed; inset: 0; margin: 0; width: 100%; height: 100%; max-height: none; max-width: none; padding: clamp(.8rem, 2vw, 2rem); border: 0; overflow: auto; box-sizing: border-box; }
.lcw-full .grid-scroll { max-height: 74vh; }
.cell-dialog { width: min(58rem, calc(100% - 2rem)); max-height: 85vh; padding: clamp(1rem, 2vw, 2rem); border: 1px solid var(--klab-border, #bdc9c1); border-radius: .65rem; overflow: auto; overflow-wrap: anywhere; }
.cell-dialog::backdrop, .lcw-full::backdrop { background: rgb(25 40 33 / .45); }
.cell-dialog .directions, .cell-dialog h4, .cell-dialog p, .cell-dialog details { margin-top: .8rem; }
.cell-dialog .directions section { padding: .75rem; }
.cell-dialog .directions section + section { border-inline-start: 1px solid var(--klab-border, #bdc9c1); }
.cell-dialog .directions h4 { margin: 0 0 .4rem; }
.cell-dialog li + li { margin-top: .3rem; }
.cell-dialog ul { padding-inline-start: 1.2rem; }
.cell-dialog .rule-label { margin-bottom: .25rem; }
.rule-text {
  margin: 0 0 .8rem;
  padding: .65rem .75rem;
  background: var(--klab-surface-alt, #f3f6f4);
  font: .9rem/1.5 ui-monospace, monospace;
}
.rule-text, .requirement { white-space: pre-wrap; overflow-wrap: anywhere; }
.lcw [role=alert] { color: var(--klab-danger, #9b3422); }
.sr { position: absolute; width: 1px; height: 1px; overflow: hidden; clip-path: inset(50%); }
@media (max-width: 650px) {
  .catalogs, .filters, .directions, .tolerance { grid-template-columns: 1fr; }
  .cell-dialog .directions section + section {
    border-inline-start: 0;
    border-block-start: 1px solid var(--klab-border, #bdc9c1);
  }
  .grid-scroll th:first-child { min-width: 7rem; max-width: 9rem; }
}
</style>
