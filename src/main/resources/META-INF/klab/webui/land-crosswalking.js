// Generated from LandCrosswalking.vue · SHA-256 680c1f806848abbbc6fde02a810c43863b2328d8060ffb049deeccf69986b1db
import { createElementVNode as _createElementVNode, Teleport as _Teleport, openBlock as _openBlock, createBlock as _createBlock, createElementBlock as _createElementBlock, createCommentVNode as _createCommentVNode, renderList as _renderList, Fragment as _Fragment, toDisplayString as _toDisplayString, createTextVNode as _createTextVNode, vModelSelect as _vModelSelect, withDirectives as _withDirectives, vModelCheckbox as _vModelCheckbox, vModelText as _vModelText, normalizeClass as _normalizeClass } from "vue"

const _hoisted_1 = { class: "lcw" }
const _hoisted_2 = { class: "heading" }
const _hoisted_3 = ["title", "aria-label", "aria-expanded"]
const _hoisted_4 = {
  viewBox: "0 0 24 24",
  fill: "none",
  stroke: "currentColor",
  "stroke-width": "1.8",
  "aria-hidden": "true"
}
const _hoisted_5 = ["d"]
const _hoisted_6 = {
  key: 0,
  role: "status"
}
const _hoisted_7 = { class: "catalogs" }
const _hoisted_8 = ["value", "onChange"]
const _hoisted_9 = ["value"]
const _hoisted_10 = {
  key: 0,
  role: "status"
}
const _hoisted_11 = { key: 1 }
const _hoisted_12 = { key: 2 }
const _hoisted_13 = {
  key: 3,
  class: "basis"
}
const _hoisted_14 = { value: "binding" }
const _hoisted_15 = {
  key: 0,
  value: "interpretations"
}
const _hoisted_16 = {
  key: 1,
  value: "harmonized"
}
const _hoisted_17 = { key: 0 }
const _hoisted_18 = { key: 1 }
const _hoisted_19 = { key: 4 }
const _hoisted_20 = { key: 0 }
const _hoisted_21 = ["value"]
const _hoisted_22 = {
  key: 5,
  class: "settings"
}
const _hoisted_23 = { "aria-live": "polite" }
const _hoisted_24 = { key: 0 }
const _hoisted_25 = { class: "fields" }
const _hoisted_26 = ["disabled"]
const _hoisted_27 = ["disabled"]
const _hoisted_28 = ["disabled"]
const _hoisted_29 = ["disabled"]
const _hoisted_30 = ["disabled"]
const _hoisted_31 = ["disabled"]
const _hoisted_32 = ["disabled"]
const _hoisted_33 = ["onUpdate:modelValue"]
const _hoisted_34 = ["onUpdate:modelValue"]
const _hoisted_35 = ["onUpdate:modelValue"]
const _hoisted_36 = ["onClick"]
const _hoisted_37 = { class: "policy-actions" }
const _hoisted_38 = ["disabled"]
const _hoisted_39 = ["disabled"]
const _hoisted_40 = {
  key: 1,
  role: "alert"
}
const _hoisted_41 = { class: "settings" }
const _hoisted_42 = ["value"]
const _hoisted_43 = {
  key: 6,
  class: "filters"
}
const _hoisted_44 = { class: "result-filter" }
const _hoisted_45 = {
  key: 2,
  role: "status"
}
const _hoisted_46 = {
  key: 3,
  role: "alert"
}
const _hoisted_47 = {
  key: 0,
  role: "status"
}
const _hoisted_48 = {
  key: 1,
  role: "status"
}
const _hoisted_49 = {
  key: 2,
  role: "status"
}
const _hoisted_50 = { key: 3 }
const _hoisted_51 = {
  class: "legend",
  "aria-label": "Match legend"
}
const _hoisted_52 = {
  key: 4,
  role: "status"
}
const _hoisted_53 = {
  key: 5,
  role: "status"
}
const _hoisted_54 = {
  key: 6,
  class: "grid-scroll",
  tabindex: "0",
  role: "region",
  "aria-label": "Crosswalk comparison matrix"
}
const _hoisted_55 = { scope: "row" }
const _hoisted_56 = ["title", "aria-label", "onClick"]
const _hoisted_57 = { class: "pagers" }
const _hoisted_58 = ["aria-label"]
const _hoisted_59 = ["disabled", "aria-label", "onClick"]
const _hoisted_60 = ["disabled", "aria-label", "onClick"]
const _hoisted_61 = { class: "heading" }
const _hoisted_62 = {
  key: 0,
  role: "alert"
}
const _hoisted_63 = {
  key: 1,
  role: "status"
}
const _hoisted_64 = { key: 0 }
const _hoisted_65 = { key: 0 }
const _hoisted_66 = { key: 1 }
const _hoisted_67 = { key: 2 }
const _hoisted_68 = { class: "directions" }
const _hoisted_69 = { key: 1 }
const _hoisted_70 = { key: 2 }
const _hoisted_71 = { key: 0 }
const _hoisted_72 = { key: 3 }
const _hoisted_73 = { key: 4 }
const _hoisted_74 = { class: "rule-text" }
const _hoisted_75 = { class: "rule-text" }
const _hoisted_76 = { key: 2 }
const _hoisted_77 = ["href"]

import { computed, nextTick, onActivated, onBeforeUnmount, onDeactivated, onMounted, ref, watch } from "vue";


const Crosswalking = {
  __name: 'LandCrosswalking',
  props: ["context", "provider", "binding"],
  setup(__props) {

const props = __props;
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

return (_ctx, _cache) => {
  return (_openBlock(), _createElementBlock("div", null, [
    (_openBlock(), _createBlock(_Teleport, { to: "body" }, [
      _createElementVNode("dialog", {
        ref_key: "fullDialog",
        ref: fullDialog,
        class: "lcw-full",
        "aria-label": "Full-page crosswalking",
        onClose: restored
      }, null, 544 /* NEED_HYDRATION, NEED_PATCH */)
    ])),
    (_openBlock(), _createBlock(_Teleport, {
      to: fullDialog.value || 'body',
      disabled: !full.value
    }, [
      _createElementVNode("section", _hoisted_1, [
        _createElementVNode("header", _hoisted_2, [
          _cache[16] || (_cache[16] = _createElementVNode("div", null, [
            _createElementVNode("h2", null, "Crosswalking"),
            _createElementVNode("p", null, "Compare class definitions in both directions under a local mediation policy.")
          ], -1 /* CACHED */)),
          _createElementVNode("button", {
            ref_key: "expandButton",
            ref: expandButton,
            type: "button",
            class: "icon",
            title: full.value ? 'Exit full page' : 'Expand to full page',
            "aria-label": full.value ? 'Exit full page' : 'Expand to full page',
            "aria-expanded": full.value,
            onClick: toggleFull
          }, [
            (_openBlock(), _createElementBlock("svg", _hoisted_4, [
              _createElementVNode("path", {
                d: full.value ? 'M9 3v6H3m12-6v6h6M3 15h6v6m6 0v-6h6' : 'M3 9V3h6m6 0h6v6M3 15v6h6m6 0h6v-6'
              }, null, 8 /* PROPS */, _hoisted_5)
            ]))
          ], 8 /* PROPS */, _hoisted_3)
        ]),
        (!__props.binding)
          ? (_openBlock(), _createElementBlock("p", _hoisted_6, "Choose a worldview binding to compare its catalogs."))
          : _createCommentVNode("v-if", true),
        (info.value && draft.value)
          ? (_openBlock(), _createElementBlock(_Fragment, { key: 1 }, [
              _createElementVNode("div", _hoisted_7, [
                (_openBlock(), _createElementBlock(_Fragment, null, _renderList(['source','target'], (axis) => {
                  return _createElementVNode("label", { key: axis }, [
                    _createTextVNode(_toDisplayString(axis === 'source' ? 'Source catalog · rows' : 'Target catalog · columns') + " ", 1 /* TEXT */),
                    _createElementVNode("select", {
                      value: axis === 'source' ? sourceId.value : targetId.value,
                      onChange: $event => (axis === 'source' ? sourceId.value = $event.target.value : targetId.value = $event.target.value)
                    }, [
                      (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(info.value.catalogs, (c) => {
                        return (_openBlock(), _createElementBlock("option", {
                          key: providerId(c),
                          value: providerId(c)
                        }, _toDisplayString(c.id !== providerId(c) ? c.id + ' · ' : '') + _toDisplayString(c.title) + " (" + _toDisplayString(c.count) + ")", 9 /* TEXT, PROPS */, _hoisted_9))
                      }), 128 /* KEYED_FRAGMENT */))
                    ], 40 /* PROPS, NEED_HYDRATION */, _hoisted_8)
                  ])
                }), 64 /* STABLE_FRAGMENT */))
              ]),
              (!info.value.catalogs.length)
                ? (_openBlock(), _createElementBlock("p", _hoisted_10, "This binding has no enabled catalogs."))
                : _createCommentVNode("v-if", true),
              (info.value.coverageComparison === 'COMPLETE' && basis.value !== 'harmonized' && (info.value.mode === 'RULES' || basis.value === 'interpretations'))
                ? (_openBlock(), _createElementBlock("p", _hoisted_11, " Rule coverage is treated as complete. A missing required coverage rejects that direction without proving disjointness. "))
                : _createCommentVNode("v-if", true),
              (info.value.quantitativeComparison?.advisory?.length && basis.value !== 'harmonized' && (info.value.mode === 'RULES' || basis.value === 'interpretations'))
                ? (_openBlock(), _createElementBlock("p", _hoisted_12, " The worldview marks " + _toDisplayString(info.value.quantitativeComparison.advisory.length) + " quantitative selectors advisory for comparison. The native rules still show their original requirements. ", 1 /* TEXT */))
                : _createCommentVNode("v-if", true),
              (info.value.mode !== 'RULES' || profiles.value.length)
                ? (_openBlock(), _createElementBlock("label", _hoisted_13, [
                    _cache[17] || (_cache[17] = _createTextVNode("Compare using ", -1 /* CACHED */)),
                    _withDirectives(_createElementVNode("select", {
                      "onUpdate:modelValue": _cache[0] || (_cache[0] = $event => ((basis).value = $event))
                    }, [
                      _createElementVNode("option", _hoisted_14, _toDisplayString(info.value.mode === 'RULES' ? 'Published rules' : 'Published source identities'), 1 /* TEXT */),
                      (info.value.mode !== 'RULES')
                        ? (_openBlock(), _createElementBlock("option", _hoisted_15, "Local catalog interpretations"))
                        : _createCommentVNode("v-if", true),
                      (profiles.value.length)
                        ? (_openBlock(), _createElementBlock("option", _hoisted_16, "Harmonized meaning"))
                        : _createCommentVNode("v-if", true)
                    ], 512 /* NEED_PATCH */), [
                      [_vModelSelect, basis.value]
                    ]),
                    (basis.value === 'harmonized')
                      ? (_openBlock(), _createElementBlock("small", _hoisted_17, "Harmonized meaning does not change native class membership."))
                      : (info.value.mode !== 'RULES')
                        ? (_openBlock(), _createElementBlock("small", _hoisted_18, "Source identities use explicit ancestry. Local interpretations test available definitions against this worldview."))
                        : _createCommentVNode("v-if", true)
                  ]))
                : _createCommentVNode("v-if", true),
              (basis.value === 'harmonized' && activeProfile.value)
                ? (_openBlock(), _createElementBlock("section", _hoisted_19, [
                    (profiles.value.length > 1)
                      ? (_openBlock(), _createElementBlock("label", _hoisted_20, [
                          _cache[18] || (_cache[18] = _createTextVNode("Shared comparison profile ", -1 /* CACHED */)),
                          _withDirectives(_createElementVNode("select", {
                            "onUpdate:modelValue": _cache[1] || (_cache[1] = $event => ((profileId).value = $event))
                          }, [
                            (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(profiles.value, (profile) => {
                              return (_openBlock(), _createElementBlock("option", {
                                key: profile.id,
                                value: profile.id
                              }, _toDisplayString(profile.label) + " · " + _toDisplayString(profile.revision), 9 /* TEXT, PROPS */, _hoisted_21))
                            }), 128 /* KEYED_FRAGMENT */))
                          ], 512 /* NEED_PATCH */), [
                            [_vModelSelect, profileId.value]
                          ])
                        ]))
                      : _createCommentVNode("v-if", true),
                    _createElementVNode("h4", null, _toDisplayString(activeProfile.value.label) + " · " + _toDisplayString(activeProfile.value.revision), 1 /* TEXT */),
                    _createElementVNode("ul", null, [
                      (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(activeProfile.value.preconditions, (condition) => {
                        return (_openBlock(), _createElementBlock("li", { key: condition }, _toDisplayString(condition), 1 /* TEXT */))
                      }), 128 /* KEYED_FRAGMENT */))
                    ]),
                    _createElementVNode("label", null, [
                      _withDirectives(_createElementVNode("input", {
                        "onUpdate:modelValue": _cache[2] || (_cache[2] = $event => ((assumeCommonEvidence).value = $event)),
                        type: "checkbox"
                      }, null, 512 /* NEED_PATCH */), [
                        [_vModelCheckbox, assumeCommonEvidence.value]
                      ]),
                      _cache[19] || (_cache[19] = _createTextVNode(" Illustrate the comparison assuming these conditions hold", -1 /* CACHED */))
                    ]),
                    _cache[20] || (_cache[20] = _createElementVNode("p", null, "This does not test any observations. Without the assumption, the harmonized comparison is unknown.", -1 /* CACHED */))
                  ]))
                : _createCommentVNode("v-if", true),
              (basis.value !== 'harmonized')
                ? (_openBlock(), _createElementBlock("details", _hoisted_22, [
                    _createElementVNode("summary", null, [
                      _cache[21] || (_cache[21] = _createTextVNode("Mediation parameters ", -1 /* CACHED */)),
                      _createElementVNode("small", _hoisted_23, _toDisplayString(pendingPolicy.value ? 'Applying changes…' : dirty.value ? 'Unapplied changes' : customized.value ? 'Local parameters active' : 'Worldview defaults active'), 1 /* TEXT */)
                    ]),
                    (basis.value === 'binding' && info.value.mode !== 'RULES')
                      ? (_openBlock(), _createElementBlock("p", _hoisted_24, "Select Local catalog interpretations above to assess mediation parameters."))
                      : _createCommentVNode("v-if", true),
                    _createElementVNode("div", _hoisted_25, [
                      _createElementVNode("label", null, [
                        _cache[23] || (_cache[23] = _createTextVNode("Quantitative mediation", -1 /* CACHED */)),
                        _withDirectives(_createElementVNode("select", {
                          "onUpdate:modelValue": _cache[3] || (_cache[3] = $event => ((draft.value.version) = $event))
                        }, [...(_cache[22] || (_cache[22] = [
                          _createElementVNode("option", { value: "disabled" }, "Disabled", -1 /* CACHED */),
                          _createElementVNode("option", { value: "fuzzy-ratios-1" }, "Fuzzy ratios and thresholds", -1 /* CACHED */)
                        ]))], 512 /* NEED_PATCH */), [
                          [_vModelSelect, draft.value.version]
                        ])
                      ]),
                      _createElementVNode("label", null, [
                        _cache[25] || (_cache[25] = _createTextVNode("Admission", -1 /* CACHED */)),
                        _withDirectives(_createElementVNode("select", {
                          "onUpdate:modelValue": _cache[4] || (_cache[4] = $event => ((draft.value.admission) = $event)),
                          disabled: draft.value.version === 'disabled'
                        }, [...(_cache[24] || (_cache[24] = [
                          _createElementVNode("option", { value: "PROVEN_ONLY" }, "Proven only", -1 /* CACHED */),
                          _createElementVNode("option", { value: "ALPHA_CUT" }, "Alpha cut", -1 /* CACHED */)
                        ]))], 8 /* PROPS */, _hoisted_26), [
                          [_vModelSelect, draft.value.admission]
                        ])
                      ]),
                      _createElementVNode("label", null, [
                        _cache[26] || (_cache[26] = _createTextVNode("Admission alpha", -1 /* CACHED */)),
                        _withDirectives(_createElementVNode("input", {
                          "onUpdate:modelValue": _cache[5] || (_cache[5] = $event => ((draft.value.admissionAlpha) = $event)),
                          inputmode: "decimal",
                          disabled: draft.value.version === 'disabled' || draft.value.admission !== 'ALPHA_CUT'
                        }, null, 8 /* PROPS */, _hoisted_27), [
                          [_vModelText, draft.value.admissionAlpha]
                        ])
                      ]),
                      _createElementVNode("label", null, [
                        _cache[27] || (_cache[27] = _createTextVNode("Overlap threshold", -1 /* CACHED */)),
                        _withDirectives(_createElementVNode("input", {
                          "onUpdate:modelValue": _cache[6] || (_cache[6] = $event => ((draft.value.overlapThreshold) = $event)),
                          inputmode: "decimal",
                          disabled: draft.value.version === 'disabled'
                        }, null, 8 /* PROPS */, _hoisted_28), [
                          [_vModelText, draft.value.overlapThreshold]
                        ])
                      ]),
                      _createElementVNode("label", null, [
                        _cache[29] || (_cache[29] = _createTextVNode("Spread mode", -1 /* CACHED */)),
                        _withDirectives(_createElementVNode("select", {
                          "onUpdate:modelValue": _cache[7] || (_cache[7] = $event => ((draft.value.spreadMode) = $event)),
                          disabled: draft.value.version === 'disabled'
                        }, [...(_cache[28] || (_cache[28] = [
                          _createElementVNode("option", null, "RELATIVE", -1 /* CACHED */),
                          _createElementVNode("option", null, "ABSOLUTE", -1 /* CACHED */)
                        ]))], 8 /* PROPS */, _hoisted_29), [
                          [_vModelSelect, draft.value.spreadMode]
                        ])
                      ]),
                      _createElementVNode("label", null, [
                        _cache[30] || (_cache[30] = _createTextVNode("Spread", -1 /* CACHED */)),
                        _withDirectives(_createElementVNode("input", {
                          "onUpdate:modelValue": _cache[8] || (_cache[8] = $event => ((draft.value.spread) = $event)),
                          inputmode: "decimal",
                          disabled: draft.value.version === 'disabled'
                        }, null, 8 /* PROPS */, _hoisted_30), [
                          [_vModelText, draft.value.spread]
                        ])
                      ]),
                      _createElementVNode("label", null, [
                        _cache[31] || (_cache[31] = _createTextVNode("Precision steps", -1 /* CACHED */)),
                        _withDirectives(_createElementVNode("input", {
                          "onUpdate:modelValue": _cache[9] || (_cache[9] = $event => ((draft.value.steps) = $event)),
                          inputmode: "numeric",
                          disabled: draft.value.version === 'disabled'
                        }, null, 8 /* PROPS */, _hoisted_31), [
                          [_vModelText, draft.value.steps]
                        ])
                      ])
                    ]),
                    _createElementVNode("fieldset", {
                      disabled: draft.value.version === 'disabled'
                    }, [
                      _cache[35] || (_cache[35] = _createElementVNode("legend", null, "Observable threshold tolerances", -1 /* CACHED */)),
                      (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(draft.value.thresholds, (t, i) => {
                        return (_openBlock(), _createElementBlock("div", {
                          key: i,
                          class: "tolerance"
                        }, [
                          _createElementVNode("label", null, [
                            _cache[32] || (_cache[32] = _createTextVNode("Observable", -1 /* CACHED */)),
                            _withDirectives(_createElementVNode("input", {
                              "onUpdate:modelValue": $event => ((t.observable) = $event),
                              placeholder: "land:ImperviousFraction"
                            }, null, 8 /* PROPS */, _hoisted_33), [
                              [_vModelText, t.observable]
                            ])
                          ]),
                          _createElementVNode("label", null, [
                            _cache[33] || (_cache[33] = _createTextVNode("Unit", -1 /* CACHED */)),
                            _withDirectives(_createElementVNode("input", {
                              "onUpdate:modelValue": $event => ((t.unit) = $event)
                            }, null, 8 /* PROPS */, _hoisted_34), [
                              [_vModelText, t.unit]
                            ])
                          ]),
                          _createElementVNode("label", null, [
                            _cache[34] || (_cache[34] = _createTextVNode("Half-width", -1 /* CACHED */)),
                            _withDirectives(_createElementVNode("input", {
                              "onUpdate:modelValue": $event => ((t.halfWidth) = $event),
                              inputmode: "decimal"
                            }, null, 8 /* PROPS */, _hoisted_35), [
                              [_vModelText, t.halfWidth]
                            ])
                          ]),
                          _createElementVNode("button", {
                            type: "button",
                            onClick: $event => (draft.value.thresholds.splice(i,1))
                          }, "Remove", 8 /* PROPS */, _hoisted_36)
                        ]))
                      }), 128 /* KEYED_FRAGMENT */)),
                      _createElementVNode("button", {
                        type: "button",
                        onClick: _cache[10] || (_cache[10] = $event => (draft.value.thresholds.push({observable:'',unit:'1',halfWidth:''})))
                      }, "Add tolerance")
                    ], 8 /* PROPS */, _hoisted_32),
                    _createElementVNode("details", null, [
                      _cache[37] || (_cache[37] = _createElementVNode("summary", null, "Quantity configurations", -1 /* CACHED */)),
                      _createElementVNode("label", null, [
                        _cache[36] || (_cache[36] = _createTextVNode("Configuration mappings (JSON)", -1 /* CACHED */)),
                        _withDirectives(_createElementVNode("textarea", {
                          "onUpdate:modelValue": _cache[11] || (_cache[11] = $event => ((draft.value.contexts) = $event)),
                          rows: "6",
                          spellcheck: "false"
                        }, null, 512 /* NEED_PATCH */), [
                          [_vModelText, draft.value.contexts]
                        ])
                      ])
                    ]),
                    _createElementVNode("div", _hoisted_37, [
                      _createElementVNode("button", {
                        type: "button",
                        disabled: !dirty.value || !!settings.value.error || !!pendingPolicy.value || describing.value || !sourceId.value || !targetId.value,
                        onClick: applyPolicy
                      }, "Apply and recalculate", 8 /* PROPS */, _hoisted_38),
                      _createElementVNode("button", {
                        type: "button",
                        disabled: (!dirty.value && !customized.value) || !!pendingPolicy.value || describing.value || !sourceId.value || !targetId.value,
                        onClick: resetPolicy
                      }, "Reset to worldview", 8 /* PROPS */, _hoisted_39)
                    ]),
                    (settings.value.error || policyError.value)
                      ? (_openBlock(), _createElementBlock("p", _hoisted_40, _toDisplayString(settings.value.error || policyError.value), 1 /* TEXT */))
                      : _createCommentVNode("v-if", true)
                  ]))
                : _createCommentVNode("v-if", true),
              _createElementVNode("details", _hoisted_41, [
                _cache[38] || (_cache[38] = _createElementVNode("summary", null, "Inspect local configuration", -1 /* CACHED */)),
                _createElementVNode("p", null, "These are the settings in use for " + _toDisplayString(__props.binding.localId) + " in " + _toDisplayString(info.value.worldview) + " in this browser tab.", 1 /* TEXT */),
                _createElementVNode("textarea", {
                  "aria-label": "Local comparison configuration",
                  readonly: "",
                  rows: "9",
                  value: inspected.value,
                  spellcheck: "false"
                }, null, 8 /* PROPS */, _hoisted_42)
              ]),
              (info.value.catalogs.length)
                ? (_openBlock(), _createElementBlock("div", _hoisted_43, [
                    _createElementVNode("label", null, [
                      _cache[39] || (_cache[39] = _createTextVNode("Filter source classes", -1 /* CACHED */)),
                      _withDirectives(_createElementVNode("input", {
                        "onUpdate:modelValue": _cache[12] || (_cache[12] = $event => ((sourceFilter).value = $event)),
                        type: "search",
                        maxlength: "256",
                        placeholder: "Code or class name"
                      }, null, 512 /* NEED_PATCH */), [
                        [_vModelText, sourceFilter.value]
                      ])
                    ]),
                    _createElementVNode("label", null, [
                      _cache[40] || (_cache[40] = _createTextVNode("Filter target classes", -1 /* CACHED */)),
                      _withDirectives(_createElementVNode("input", {
                        "onUpdate:modelValue": _cache[13] || (_cache[13] = $event => ((targetFilter).value = $event)),
                        type: "search",
                        maxlength: "256",
                        placeholder: "Code or class name"
                      }, null, 512 /* NEED_PATCH */), [
                        [_vModelText, targetFilter.value]
                      ])
                    ]),
                    _createElementVNode("label", _hoisted_44, [
                      _withDirectives(_createElementVNode("input", {
                        "onUpdate:modelValue": _cache[14] || (_cache[14] = $event => ((hideUnknown).value = $event)),
                        type: "checkbox"
                      }, null, 512 /* NEED_PATCH */), [
                        [_vModelCheckbox, hideUnknown.value]
                      ]),
                      _cache[41] || (_cache[41] = _createTextVNode(" Hide pairs that are unknown in both directions", -1 /* CACHED */))
                    ])
                  ]))
                : _createCommentVNode("v-if", true)
            ], 64 /* STABLE_FRAGMENT */))
          : _createCommentVNode("v-if", true),
        (describing.value || loading.value)
          ? (_openBlock(), _createElementBlock("p", _hoisted_45, _toDisplayString(describing.value ? 'Reading current class definitions…' : pendingPolicy.value ? 'Recalculating with new mediation parameters…' : 'Comparing classes…'), 1 /* TEXT */))
          : _createCommentVNode("v-if", true),
        (error.value)
          ? (_openBlock(), _createElementBlock("p", _hoisted_46, [
              _createTextVNode(_toDisplayString(error.value) + " ", 1 /* TEXT */),
              _createElementVNode("button", {
                type: "button",
                onClick: refresh
              }, "Refresh")
            ]))
          : _createCommentVNode("v-if", true),
        (matrix.value)
          ? (_openBlock(), _createElementBlock(_Fragment, { key: 4 }, [
              (summaryError.value)
                ? (_openBlock(), _createElementBlock("p", _hoisted_47, [
                    _cache[42] || (_cache[42] = _createTextVNode("Could not count comparisons. ", -1 /* CACHED */)),
                    _createElementVNode("button", {
                      type: "button",
                      onClick: loadSummary
                    }, "Retry count")
                  ]))
                : (summary.value)
                  ? (_openBlock(), _createElementBlock("p", _hoisted_48, _toDisplayString(summary.value.nonUnknownCount.toLocaleString()) + " of " + _toDisplayString(summary.value.pairCount.toLocaleString()) + " pairs with a non-UNKNOWN result across all pages.", 1 /* TEXT */))
                  : (counting.value)
                    ? (_openBlock(), _createElementBlock("p", _hoisted_49, "Counting comparisons across all pages…"))
                    : (_openBlock(), _createElementBlock("p", _hoisted_50, [
                        _createTextVNode(_toDisplayString((matrix.value.source.total * matrix.value.target.total).toLocaleString()) + " pairs across all pages. ", 1 /* TEXT */),
                        _createElementVNode("button", {
                          type: "button",
                          onClick: loadSummary
                        }, "Count results across all pages")
                      ])),
              _createElementVNode("div", _hoisted_51, [
                (_openBlock(), _createElementBlock(_Fragment, null, _renderList(symbols, ([symbol,label], key) => {
                  return _createElementVNode("span", { key: key }, [
                    _createElementVNode("b", {
                      class: _normalizeClass(key)
                    }, _toDisplayString(symbol), 3 /* TEXT, CLASS */),
                    _createTextVNode(" " + _toDisplayString(label), 1 /* TEXT */)
                  ])
                }), 64 /* STABLE_FRAGMENT */))
              ]),
              (!matrix.value.source.total || !matrix.value.target.total)
                ? (_openBlock(), _createElementBlock("p", _hoisted_52, "No classes match the selected filters."))
                : (!visibleMatrix.value.rows.length)
                  ? (_openBlock(), _createElementBlock("p", _hoisted_53, "All comparisons on this page are unknown in both directions."))
                  : (_openBlock(), _createElementBlock("div", _hoisted_54, [
                      _createElementVNode("table", null, [
                        _cache[44] || (_cache[44] = _createElementVNode("caption", { class: "sr" }, "Rows are source classes. Columns are target classes. Select a comparison for its evidence in both directions.", -1 /* CACHED */)),
                        _createElementVNode("thead", null, [
                          _createElementVNode("tr", null, [
                            _cache[43] || (_cache[43] = _createElementVNode("th", { scope: "col" }, [
                              _createTextVNode("Source ↓"),
                              _createElementVNode("br"),
                              _createTextVNode("Target →")
                            ], -1 /* CACHED */)),
                            (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(visibleMatrix.value.columns, ({ targetClass: t }) => {
                              return (_openBlock(), _createElementBlock("th", {
                                key: t.code,
                                scope: "col"
                              }, [
                                _createElementVNode("code", null, _toDisplayString(t.code), 1 /* TEXT */),
                                _createTextVNode(_toDisplayString(t.label), 1 /* TEXT */)
                              ]))
                            }), 128 /* KEYED_FRAGMENT */))
                          ])
                        ]),
                        _createElementVNode("tbody", null, [
                          (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(visibleMatrix.value.rows, ({ sourceClass: s, cells }) => {
                            return (_openBlock(), _createElementBlock("tr", {
                              key: s.code
                            }, [
                              _createElementVNode("th", _hoisted_55, [
                                _createElementVNode("code", null, _toDisplayString(s.code), 1 /* TEXT */),
                                _createTextVNode(_toDisplayString(s.label), 1 /* TEXT */)
                              ]),
                              (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(cells, ({ targetClass: t, verdict, kind, shown }) => {
                                return (_openBlock(), _createElementBlock("td", {
                                  key: t.code
                                }, [
                                  shown
                                    ? (_openBlock(), _createElementBlock("button", {
                                        key: 0,
                                        type: "button",
                                        class: _normalizeClass(["cell", kind]),
                                        title: cellLabel(s,t,verdict),
                                        "aria-label": cellLabel(s,t,verdict),
                                        onClick: $event => (inspect(s,t))
                                      }, _toDisplayString(symbols[kind][0]), 11 /* TEXT, CLASS, PROPS */, _hoisted_56))
                                    : _createCommentVNode("v-if", true)
                                ]))
                              }), 128 /* KEYED_FRAGMENT */))
                            ]))
                          }), 128 /* KEYED_FRAGMENT */))
                        ])
                      ])
                    ])),
              _createElementVNode("div", _hoisted_57, [
                (_openBlock(), _createElementBlock(_Fragment, null, _renderList(['source','target'], (axis) => {
                  return _createElementVNode("nav", {
                    key: axis,
                    "aria-label": axis + ' class pages'
                  }, [
                    _createElementVNode("span", null, _toDisplayString(axis === 'source' ? 'Rows' : 'Columns') + " " + _toDisplayString(matrix.value[axis].total ? matrix.value[axis].offset+1 : 0) + "–" + _toDisplayString(matrix.value[axis].offset+matrix.value[axis].classes.length) + " of " + _toDisplayString(matrix.value[axis].total), 1 /* TEXT */),
                    _createElementVNode("button", {
                      disabled: !matrix.value[axis].offset,
                      "aria-label": 'Previous '+axis+' classes',
                      onClick: $event => (move(axis,-1))
                    }, "‹", 8 /* PROPS */, _hoisted_59),
                    _createElementVNode("button", {
                      disabled: matrix.value[axis].offset+matrix.value[axis].limit >= matrix.value[axis].total,
                      "aria-label": 'Next '+axis+' classes',
                      onClick: $event => (move(axis,1))
                    }, "›", 8 /* PROPS */, _hoisted_60)
                  ], 8 /* PROPS */, _hoisted_58)
                }), 64 /* STABLE_FRAGMENT */))
              ])
            ], 64 /* STABLE_FRAGMENT */))
          : _createCommentVNode("v-if", true),
        _createElementVNode("dialog", {
          ref_key: "detailDialog",
          ref: detailDialog,
          class: "cell-dialog",
          "aria-label": "Match explanation",
          onClose: _cache[15] || (_cache[15] = $event => (!detailDialog.value.open && closeDetail()))
        }, [
          (selected.value)
            ? (_openBlock(), _createElementBlock(_Fragment, { key: 0 }, [
                _createElementVNode("header", _hoisted_61, [
                  _createElementVNode("h3", null, _toDisplayString(selected.value.source.label) + " / " + _toDisplayString(selected.value.target.label), 1 /* TEXT */),
                  _createElementVNode("button", {
                    type: "button",
                    autofocus: "",
                    onClick: closeDetail
                  }, "Close")
                ]),
                (detailError.value)
                  ? (_openBlock(), _createElementBlock("p", _hoisted_62, _toDisplayString(detailError.value), 1 /* TEXT */))
                  : (!detail.value)
                    ? (_openBlock(), _createElementBlock("p", _hoisted_63, "Reading comparison evidence…"))
                    : (_openBlock(), _createElementBlock(_Fragment, { key: 2 }, [
                        (detail.value.basis === 'harmonized')
                          ? (_openBlock(), _createElementBlock("section", _hoisted_64, [
                              _createElementVNode("h4", null, "Harmonized meaning · " + _toDisplayString(detail.value.harmonizedProfile?.label), 1 /* TEXT */),
                              (detail.value.harmonizedProfile)
                                ? (_openBlock(), _createElementBlock("p", _hoisted_65, "Profile " + _toDisplayString(detail.value.harmonizedProfile.id) + " · " + _toDisplayString(detail.value.harmonizedProfile.revision), 1 /* TEXT */))
                                : _createCommentVNode("v-if", true),
                              _createElementVNode("p", null, _toDisplayString(detail.value.assumeCommonEvidence ? 'Illustration with shared evidence assumed. No observations were checked.' : 'Common evidence is not established.'), 1 /* TEXT */),
                              (detail.value.nativeExact)
                                ? (_openBlock(), _createElementBlock("p", _hoisted_66, "Native exact comparison: " + _toDisplayString(detail.value.nativeExact.status) + ".", 1 /* TEXT */))
                                : _createCommentVNode("v-if", true),
                              (detail.value.sourceProjection || detail.value.targetProjection)
                                ? (_openBlock(), _createElementBlock("details", _hoisted_67, [
                                    _cache[45] || (_cache[45] = _createElementVNode("summary", null, "Projection pins and native conditions retained", -1 /* CACHED */)),
                                    (_openBlock(), _createElementBlock(_Fragment, null, _renderList(['source','target'], (axis) => {
                                      return _createElementVNode("section", { key: axis }, [
                                        (detail.value[axis+'Projection'])
                                          ? (_openBlock(), _createElementBlock(_Fragment, { key: 0 }, [
                                              _createElementVNode("h5", null, _toDisplayString(axis === 'source' ? 'Source' : 'Target'), 1 /* TEXT */),
                                              _createElementVNode("p", null, _toDisplayString(detail.value[axis+'Projection'].catalog) + " · " + _toDisplayString(detail.value[axis+'Projection'].version) + " · code " + _toDisplayString(detail.value[axis+'Projection'].code) + " · " + _toDisplayString(detail.value[axis+'Projection'].edition), 1 /* TEXT */),
                                              _createElementVNode("ul", null, [
                                                (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(detail.value[axis+'Projection'].residual, (note) => {
                                                  return (_openBlock(), _createElementBlock("li", { key: note }, _toDisplayString(note), 1 /* TEXT */))
                                                }), 128 /* KEYED_FRAGMENT */))
                                              ])
                                            ], 64 /* STABLE_FRAGMENT */))
                                          : _createCommentVNode("v-if", true)
                                      ])
                                    }), 64 /* STABLE_FRAGMENT */))
                                  ]))
                                : _createCommentVNode("v-if", true)
                            ]))
                          : _createCommentVNode("v-if", true),
                        _createElementVNode("div", _hoisted_68, [
                          (_openBlock(), _createElementBlock(_Fragment, null, _renderList(['forward','reverse'], (key) => {
                            return _createElementVNode("section", { key: key }, [
                              _createElementVNode("h4", null, _toDisplayString(key === 'forward' ? 'Source → target' : 'Target → source'), 1 /* TEXT */),
                              _createElementVNode("strong", null, [
                                _createTextVNode(_toDisplayString(verdicts[detail.value[key].status]), 1 /* TEXT */),
                                (detail.value[key].distance >= 0)
                                  ? (_openBlock(), _createElementBlock(_Fragment, { key: 0 }, [
                                      _createTextVNode(" · distance " + _toDisplayString(detail.value[key].distance), 1 /* TEXT */)
                                    ], 64 /* STABLE_FRAGMENT */))
                                  : _createCommentVNode("v-if", true)
                              ]),
                              (detail.value[key+'Unproven']?.length)
                                ? (_openBlock(), _createElementBlock(_Fragment, { key: 0 }, [
                                    _cache[46] || (_cache[46] = _createElementVNode("p", null, [
                                      _createElementVNode("b", null, "Exact requirements without proof")
                                    ], -1 /* CACHED */)),
                                    _createElementVNode("ul", null, [
                                      (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(detail.value[key+'Unproven'], (text) => {
                                        return (_openBlock(), _createElementBlock("li", {
                                          key: text,
                                          class: "requirement"
                                        }, _toDisplayString(text), 1 /* TEXT */))
                                      }), 128 /* KEYED_FRAGMENT */))
                                    ])
                                  ], 64 /* STABLE_FRAGMENT */))
                                : _createCommentVNode("v-if", true),
                              (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(directionReasons(key), (reason) => {
                                return (_openBlock(), _createElementBlock("p", { key: reason }, _toDisplayString(reason), 1 /* TEXT */))
                              }), 128 /* KEYED_FRAGMENT */)),
                              (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(detail.value.thresholds, (t) => {
                                return (_openBlock(), _createElementBlock("p", {
                                  key: t.observable
                                }, _toDisplayString(t.observable) + " · threshold fit " + _toDisplayString(bounds(key === 'forward' ? t.leftForRight : t.rightForLeft)), 1 /* TEXT */))
                              }), 128 /* KEYED_FRAGMENT */))
                            ])
                          }), 64 /* STABLE_FRAGMENT */))
                        ]),
                        (extraEvidence.value.length || detail.value.quantitativeStatus)
                          ? (_openBlock(), _createElementBlock("h4", _hoisted_69, "Comparison evidence"))
                          : _createCommentVNode("v-if", true),
                        (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(extraEvidence.value, (text) => {
                          return (_openBlock(), _createElementBlock("p", { key: text }, _toDisplayString(text), 1 /* TEXT */))
                        }), 128 /* KEYED_FRAGMENT */)),
                        (detail.value.sourceAdvisory?.length || detail.value.targetAdvisory?.length)
                          ? (_openBlock(), _createElementBlock("details", _hoisted_70, [
                              _cache[47] || (_cache[47] = _createElementVNode("summary", null, "Worldview advisory quantities", -1 /* CACHED */)),
                              (detail.value.nativeExact)
                                ? (_openBlock(), _createElementBlock("p", _hoisted_71, "Native exact comparison: " + _toDisplayString(detail.value.nativeExact.status) + ".", 1 /* TEXT */))
                                : _createCommentVNode("v-if", true),
                              _createElementVNode("ul", null, [
                                (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(detail.value.sourceAdvisory, (reason) => {
                                  return (_openBlock(), _createElementBlock("li", {
                                    key: 'source-' + reason
                                  }, "Source: " + _toDisplayString(reason), 1 /* TEXT */))
                                }), 128 /* KEYED_FRAGMENT */)),
                                (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(detail.value.targetAdvisory, (reason) => {
                                  return (_openBlock(), _createElementBlock("li", {
                                    key: 'target-' + reason
                                  }, "Target: " + _toDisplayString(reason), 1 /* TEXT */))
                                }), 128 /* KEYED_FRAGMENT */))
                              ])
                            ]))
                          : _createCommentVNode("v-if", true),
                        (detail.value.quantitativeStatus)
                          ? (_openBlock(), _createElementBlock("p", _hoisted_72, "Quantitative overlap · " + _toDisplayString(bounds(detail.value.overlap)) + " (" + _toDisplayString(detail.value.overlapDecision) + ")", 1 /* TEXT */))
                          : _createCommentVNode("v-if", true),
                        (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(detail.value.thresholds, (t) => {
                          return (_openBlock(), _createElementBlock("p", {
                            key: t.observable
                          }, _toDisplayString(t.observable) + " · half-width " + _toDisplayString(t.halfWidth) + " " + _toDisplayString(t.unit === '1' ? '(fraction)' : t.unit), 1 /* TEXT */))
                        }), 128 /* KEYED_FRAGMENT */)),
                        (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(detail.value.scopes, (s) => {
                          return (_openBlock(), _createElementBlock("p", {
                            key: s.path.join('.')
                          }, _toDisplayString(s.context.interpretation) + " · " + _toDisplayString(s.context.measure) + " · overlap " + _toDisplayString(bounds(s.overlap)), 1 /* TEXT */))
                        }), 128 /* KEYED_FRAGMENT */)),
                        (detail.value.quantitativeReasons?.length)
                          ? (_openBlock(), _createElementBlock("details", _hoisted_73, [
                              _cache[48] || (_cache[48] = _createElementVNode("summary", null, "Quantitative method", -1 /* CACHED */)),
                              _createElementVNode("ul", null, [
                                (_openBlock(true), _createElementBlock(_Fragment, null, _renderList(detail.value.quantitativeReasons, (reason) => {
                                  return (_openBlock(), _createElementBlock("li", { key: reason }, _toDisplayString(reason), 1 /* TEXT */))
                                }), 128 /* KEYED_FRAGMENT */))
                              ])
                            ]))
                          : _createCommentVNode("v-if", true),
                        (_openBlock(), _createElementBlock(_Fragment, null, _renderList(['source','target'], (axis) => {
                          return _createElementVNode("details", { key: axis }, [
                            _createElementVNode("summary", null, _toDisplayString(axis === 'source' ? 'Source definition' : 'Target definition') + " · " + _toDisplayString(detail.value[axis].code), 1 /* TEXT */),
                            _createElementVNode("p", null, _toDisplayString(detail.value[axis].label) + " · " + _toDisplayString(detail.value[axis].edition) + " · " + _toDisplayString(detail.value[axis].review), 1 /* TEXT */),
                            (detail.value[axis].composition)
                              ? (_openBlock(), _createElementBlock(_Fragment, { key: 0 }, [
                                  _cache[49] || (_cache[49] = _createElementVNode("p", { class: "rule-label" }, [
                                    _createElementVNode("strong", null, "Cover pattern")
                                  ], -1 /* CACHED */)),
                                  _createElementVNode("pre", _hoisted_74, [
                                    _createElementVNode("code", null, _toDisplayString(detail.value[axis].formattedComposition ?? detail.value[axis].composition), 1 /* TEXT */)
                                  ])
                                ], 64 /* STABLE_FRAGMENT */))
                              : _createCommentVNode("v-if", true),
                            (detail.value[axis].criteria)
                              ? (_openBlock(), _createElementBlock(_Fragment, { key: 1 }, [
                                  _cache[50] || (_cache[50] = _createElementVNode("p", { class: "rule-label" }, [
                                    _createElementVNode("strong", null, "Criteria")
                                  ], -1 /* CACHED */)),
                                  _createElementVNode("pre", _hoisted_75, [
                                    _createElementVNode("code", null, _toDisplayString(detail.value[axis].criteria), 1 /* TEXT */)
                                  ])
                                ], 64 /* STABLE_FRAGMENT */))
                              : _createCommentVNode("v-if", true),
                            (detail.value[axis].rationale)
                              ? (_openBlock(), _createElementBlock("p", _hoisted_76, [
                                  _cache[51] || (_cache[51] = _createElementVNode("strong", null, "Why this rule:", -1 /* CACHED */)),
                                  _createTextVNode(" " + _toDisplayString(detail.value[axis].rationale), 1 /* TEXT */)
                                ]))
                              : _createCommentVNode("v-if", true),
                            (link(detail.value[axis].source))
                              ? (_openBlock(), _createElementBlock("a", {
                                  key: 3,
                                  href: detail.value[axis].source,
                                  target: "_blank",
                                  rel: "noopener noreferrer"
                                }, "Catalog source", 8 /* PROPS */, _hoisted_77))
                              : _createCommentVNode("v-if", true)
                          ])
                        }), 64 /* STABLE_FRAGMENT */))
                      ], 64 /* STABLE_FRAGMENT */))
              ], 64 /* STABLE_FRAGMENT */))
            : _createCommentVNode("v-if", true)
        ], 544 /* NEED_HYDRATION, NEED_PATCH */)
      ])
    ], 8 /* PROPS */, ["to", "disabled"]))
  ]))
}
}

}
Crosswalking.__scopeId = "data-v-land-crosswalk";
const style = document.createElement('style');
style.textContent = "\n.lcw[data-v-land-crosswalk], .lcw-full[data-v-land-crosswalk], .cell-dialog[data-v-land-crosswalk] {\n  color: var(--klab-ink, #22312c);\n  background: var(--klab-surface, #fff);\n  font: inherit;\n}\n.lcw[data-v-land-crosswalk] { display: grid; gap: 1rem; min-width: 0; font: 1rem/1.5 var(--klab-font, system-ui);\n}\n.lcw[data-v-land-crosswalk] * { box-sizing: border-box;\n}\n.heading[data-v-land-crosswalk], .pagers[data-v-land-crosswalk], .legend[data-v-land-crosswalk], .pagers nav[data-v-land-crosswalk], .policy-actions[data-v-land-crosswalk] { display: flex; align-items: center; gap: .65rem;\n}\n.heading[data-v-land-crosswalk], .pagers[data-v-land-crosswalk] { justify-content: space-between;\n}\n.heading h2[data-v-land-crosswalk], .heading h3[data-v-land-crosswalk], .lcw h4[data-v-land-crosswalk], .lcw p[data-v-land-crosswalk] { margin: 0;\n}\n.heading p[data-v-land-crosswalk], .basis small[data-v-land-crosswalk], .settings summary small[data-v-land-crosswalk] { color: var(--klab-muted, #53665b);\n}\n.heading h2[data-v-land-crosswalk] { font: 600 1.5rem/1.3 var(--klab-font, system-ui); letter-spacing: -.02em;\n}\n.heading h3[data-v-land-crosswalk] { font: 600 1.2rem/1.35 var(--klab-font, system-ui);\n}\n.lcw h4[data-v-land-crosswalk] { font: 600 1rem/1.4 var(--klab-font, system-ui);\n}\n.heading p[data-v-land-crosswalk] { margin-top: .25rem;\n}\n.lcw label[data-v-land-crosswalk] { display: grid; gap: .35rem; font-size: .9rem; font-weight: 600; min-width: 0;\n}\n.lcw .result-filter[data-v-land-crosswalk] { display: flex; align-items: center; gap: .55rem; grid-column: 1 / -1; width: fit-content;\n}\n.lcw select[data-v-land-crosswalk], .lcw input[data-v-land-crosswalk], .lcw textarea[data-v-land-crosswalk], .lcw button[data-v-land-crosswalk] {\n  font: inherit; color: inherit; background: var(--klab-surface, #fff);\n  border: 1px solid var(--klab-border, #a5b4ab); border-radius: .35rem;\n}\n.lcw select[data-v-land-crosswalk], .lcw input[data-v-land-crosswalk], .lcw textarea[data-v-land-crosswalk] { width: 100%; min-width: 0; padding: .5rem; font-weight: 400;\n}\n.lcw .result-filter input[data-v-land-crosswalk] { width: auto; margin: 0;\n}\n.lcw textarea[data-v-land-crosswalk] { font: .85rem/1.5 ui-monospace, monospace; resize: vertical;\n}\n.lcw button[data-v-land-crosswalk] { cursor: pointer; padding: .4rem .7rem;\n}\n.lcw button[data-v-land-crosswalk]:disabled, .lcw[data-v-land-crosswalk] :is(input, select):disabled { opacity: .55; cursor: default;\n}\n.lcw[data-v-land-crosswalk] :is(button, input, select, summary, textarea, .grid-scroll, a):focus-visible {\n  outline: 3px solid var(--klab-action, #216e57); outline-offset: 2px;\n}\n.lcw .icon[data-v-land-crosswalk] { flex: 0 0 44px; height: 44px; display: grid; place-items: center;\n}\n.icon svg[data-v-land-crosswalk] { width: 20px; height: 20px;\n}\n.catalogs[data-v-land-crosswalk], .fields[data-v-land-crosswalk], .filters[data-v-land-crosswalk], .directions[data-v-land-crosswalk], .tolerance[data-v-land-crosswalk] { display: grid; gap: .8rem 1rem;\n}\n.catalogs[data-v-land-crosswalk], .filters[data-v-land-crosswalk], .directions[data-v-land-crosswalk] { grid-template-columns: repeat(2, minmax(0, 1fr));\n}\n.fields[data-v-land-crosswalk] { grid-template-columns: repeat(auto-fit, minmax(min(100%, 10rem), 1fr));\n}\n.lcw details[data-v-land-crosswalk] { min-width: 0;\n}\n.settings[data-v-land-crosswalk] { border-block-start: 1px solid var(--klab-border, #c8d2cc);\n}\n.lcw summary[data-v-land-crosswalk] { display: list-item; list-style: disclosure-closed inside; cursor: pointer; padding: .55rem 0; font-weight: 600;\n}\n.lcw details[open] > summary[data-v-land-crosswalk] { list-style-type: disclosure-open;\n}\n.settings summary small[data-v-land-crosswalk] { margin-inline-start: .55rem; font-weight: 400;\n}\n.settings[open][data-v-land-crosswalk] > :not(summary) { margin-top: .65rem;\n}\n.settings fieldset[data-v-land-crosswalk] { min-width: 0; padding: .75rem; border: 1px solid var(--klab-border, #c8d2cc);\n}\n.settings legend[data-v-land-crosswalk] { padding-inline: .3rem;\n}\n.tolerance[data-v-land-crosswalk] { grid-template-columns: 2fr 1fr 1fr auto; align-items: end; margin-bottom: .65rem;\n}\n.legend[data-v-land-crosswalk], .pagers[data-v-land-crosswalk], .policy-actions[data-v-land-crosswalk] { flex-wrap: wrap;\n}\n.legend[data-v-land-crosswalk] { gap: .4rem 1rem; font-size: .85rem;\n}\n.legend span[data-v-land-crosswalk] { white-space: nowrap;\n}\n.legend b[data-v-land-crosswalk] { display: inline-grid; place-items: center; min-width: 1.55rem; height: 1.55rem; border-radius: .25rem;\n}\n.grid-scroll[data-v-land-crosswalk] { overflow: auto; max-height: 65vh; min-width: 0; border: 1px solid var(--klab-border, #bdc9c1); border-radius: .35rem;\n}\n.grid-scroll table[data-v-land-crosswalk] { width: 100%; border-spacing: 0; font-size: .86rem; line-height: 1.3;\n}\n.grid-scroll[data-v-land-crosswalk] :is(th,td) { border-inline-end: 1px solid var(--klab-border, #cfdbd3); border-block-end: 1px solid var(--klab-border, #cfdbd3);\n}\n.grid-scroll th[data-v-land-crosswalk] { padding: .55rem; text-align: start; background: var(--klab-surface, #fff); overflow-wrap: anywhere;\n}\n.grid-scroll thead th[data-v-land-crosswalk] { position: sticky; top: 0; z-index: 1; min-width: 7.3rem;\n}\n.grid-scroll th[data-v-land-crosswalk]:first-child { position: sticky; left: 0; min-width: 9.5rem; max-width: 15rem; z-index: 1;\n}\n.grid-scroll thead th[data-v-land-crosswalk]:first-child { z-index: 2;\n}\n.grid-scroll code[data-v-land-crosswalk] { display: block; font-size: .8rem; font-weight: 400; color: var(--klab-muted, #53665b);\n}\n.grid-scroll td[data-v-land-crosswalk] { text-align: center; padding: 2px;\n}\n.lcw .cell[data-v-land-crosswalk] { min-height: 44px; width: 100%; border: 0; font-size: 1.2rem; font-weight: 650;\n}\n.lcw .equivalent[data-v-land-crosswalk] { background: var(--klab-success-bg, #d3ecdf); color: var(--klab-success, #155137);\n}\n.lcw .both[data-v-land-crosswalk] { background: var(--klab-success-bg, #e2eee5); color: var(--klab-success, #235d40);\n}\n.lcw[data-v-land-crosswalk] :is(.forward, .reverse) { background: var(--klab-selection, #e4eef6); color: var(--klab-action, #254f6c);\n}\n.lcw .excluded[data-v-land-crosswalk] { background: var(--klab-danger-bg, #f5e5e0); color: var(--klab-danger, #823d31);\n}\n.lcw[data-v-land-crosswalk] :is(.unknown, .unsupported) { background: var(--klab-surface, #fff); color: var(--klab-muted, #53665b);\n}\n.lcw .cell[data-v-land-crosswalk]:hover { box-shadow: inset 0 0 0 2px currentColor;\n}\n.lcw .cell[data-v-land-crosswalk]:focus-visible { outline-offset: -3px;\n}\n.pagers[data-v-land-crosswalk] { font-size: .86rem;\n}\n.pagers button[data-v-land-crosswalk] { min-width: 2rem;\n}\n.lcw-full[data-v-land-crosswalk] { position: fixed; inset: 0; margin: 0; width: 100%; height: 100%; max-height: none; max-width: none; padding: clamp(.8rem, 2vw, 2rem); border: 0; overflow: auto; box-sizing: border-box;\n}\n.lcw-full .grid-scroll[data-v-land-crosswalk] { max-height: 74vh;\n}\n.cell-dialog[data-v-land-crosswalk] { width: min(58rem, calc(100% - 2rem)); max-height: 85vh; padding: clamp(1rem, 2vw, 2rem); border: 1px solid var(--klab-border, #bdc9c1); border-radius: .65rem; overflow: auto; overflow-wrap: anywhere;\n}\n.cell-dialog[data-v-land-crosswalk]::backdrop, .lcw-full[data-v-land-crosswalk]::backdrop { background: rgb(25 40 33 / .45);\n}\n.cell-dialog .directions[data-v-land-crosswalk], .cell-dialog h4[data-v-land-crosswalk], .cell-dialog p[data-v-land-crosswalk], .cell-dialog details[data-v-land-crosswalk] { margin-top: .8rem;\n}\n.cell-dialog .directions section[data-v-land-crosswalk] { padding: .75rem;\n}\n.cell-dialog .directions section + section[data-v-land-crosswalk] { border-inline-start: 1px solid var(--klab-border, #bdc9c1);\n}\n.cell-dialog .directions h4[data-v-land-crosswalk] { margin: 0 0 .4rem;\n}\n.cell-dialog li + li[data-v-land-crosswalk] { margin-top: .3rem;\n}\n.cell-dialog ul[data-v-land-crosswalk] { padding-inline-start: 1.2rem;\n}\n.cell-dialog .rule-label[data-v-land-crosswalk] { margin-bottom: .25rem;\n}\n.rule-text[data-v-land-crosswalk] {\n  margin: 0 0 .8rem;\n  padding: .65rem .75rem;\n  background: var(--klab-surface-alt, #f3f6f4);\n  font: .9rem/1.5 ui-monospace, monospace;\n}\n.rule-text[data-v-land-crosswalk], .requirement[data-v-land-crosswalk] { white-space: pre-wrap; overflow-wrap: anywhere;\n}\n.lcw [role=alert][data-v-land-crosswalk] { color: var(--klab-danger, #9b3422);\n}\n.sr[data-v-land-crosswalk] { position: absolute; width: 1px; height: 1px; overflow: hidden; clip-path: inset(50%);\n}\n@media (max-width: 650px) {\n.catalogs[data-v-land-crosswalk], .filters[data-v-land-crosswalk], .directions[data-v-land-crosswalk], .tolerance[data-v-land-crosswalk] { grid-template-columns: 1fr;\n}\n.cell-dialog .directions section + section[data-v-land-crosswalk] {\n    border-inline-start: 0;\n    border-block-start: 1px solid var(--klab-border, #bdc9c1);\n}\n.grid-scroll th[data-v-land-crosswalk]:first-child { min-width: 7rem; max-width: 9rem;\n}\n}\n";
document.head.appendChild(style);
export default Crosswalking;
