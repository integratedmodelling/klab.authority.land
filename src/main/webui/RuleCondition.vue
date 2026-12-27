<script setup>
import {computed, nextTick, ref} from "vue";

const props = defineProps({
  clause: {type: Object, required: true},
  participants: {type: Array, required: true},
  vocabulary: {type: Array, required: true},
  depth: {type: Number, default: 0},
  removable: Boolean,
  allowTypical: {type: Boolean, default: true}
});
const emit = defineEmits(["replace"]);
const patch = fields => emit("replace", {...props.clause, ...fields});
const isGroup = computed(() => props.clause.kind === "group");
const duration = computed(() => props.clause.kind === "durationWhere");
const item = computed(() => duration.value ? props.clause.condition : props.clause);
const patchItem = fields => duration.value ? patch({condition: {...item.value, ...fields}}) : patch(fields);
const name = value => String(value ?? "").split(":").pop().replace(/([a-z0-9])([A-Z])/g, "$1 $2").replace(/[-_]/g, " ");
const subject = p => name(p.id) + (p.bearer ? " (" + name(p.bearer) + ")" : "");
const reference = c => c.condition?.observable || c.predicate || c.observable || c.concept || c.relation;
const kinds = {qualification:"Characteristic", constraint:"Measurement", durationWhere:"Duration",
  occurrent:"Event or process", relationship:"Relationship"};
const units = {"1":"unitless", ha:"hectares", m:"metres", "ha^-1":"per hectare", month:"months", year:"years", d:"days", s:"seconds"};
const title = c => c.kind === "group" ? "group" : c.kind === "typical" ? "description" : name(reference(c));
const hasTypical = c => c.kind === "typical" || c.children?.some(hasTypical);
const containsTypical = computed(() => hasTypical(props.clause));
const canAdd = computed(() => props.depth < 31 && (!isGroup.value || props.clause.children.length < 128));
const matching = computed(() => props.vocabulary.find(v => v.kind === props.clause.kind &&
  v.reference === reference(props.clause) && (v.type === item.value.type || !item.value.type)));

// Only cardinality is an integer. Measurements stay decimal strings until the host serializes the draft.
// Expand BigDecimal's exponent notation for display without rounding the significant digits.
function decimal(value) {
  const parts = /^(-?)(\d+)(?:\.(\d+))?E([+-]?\d{1,3})$/.exec(value);
  if (!parts) return value ?? "";
  const [,sign,whole,fraction = "",exponent] = parts;
  const digits = whole + fraction, point = whole.length + Number(exponent);
  return sign + (point <= 0 ? "0." + "0".repeat(-point) + digits :
    point >= digits.length ? digits.padEnd(point, "0") : digits.slice(0,point) + "." + digits.slice(point));
}
function bound(key, text) {
  const value = text.trim();
  patchItem({[key]: value || null, ...(!value ? {[key + "Inclusive"]: false} : {})});
}
// Keep area, time and summary together. Even with the same unit, a share of
// tree species and a share of the whole patch measure different things.
const contextLabel = support => [support.space,support.time,support.aggregation].map(name).join(" · ");
const contexts = computed(() => {
  if (!item.value.support) return [];
  return (duration.value ? [item.value, props.clause] : [item.value]).map(current => {
    const options = new Map([[contextLabel(current.support),current.support]]);
    for (const {template} of props.vocabulary) {
      const sample = current.kind === "constraint" && template?.condition ? template.condition : template;
      if (sample?.kind !== current.kind || sample.unit !== current.unit || !sample.support) continue;
      if (reference(sample) !== reference(current) || sample.type !== current.type) continue;
      if (duration.value && sample.support.space !== current.support.space) continue;
      options.set(contextLabel(sample.support),sample.support);
    }
    return {selected:contextLabel(current.support), options};
  });
});
function changeContext(index, key) {
  const update = index === 0 ? patchItem : patch;
  update({support:contexts.value[index].options.get(key)});
}
function setOperator(operator) {
  patch({operator, minimum: operator === "AT_LEAST" ? 1 : 0});
}
function setChild(index, replacement) {
  const children = [...props.clause.children];
  if (replacement) children[index] = replacement;
  else children.splice(index, 1);
  patch({children, minimum: Math.min(props.clause.minimum, children.length)});
}
const picker = ref(""), search = ref(null), query = ref(""), opener = ref(null);
function openPicker(mode, event) {
  opener.value = event.currentTarget;
  picker.value = mode;
  query.value = "";
  nextTick(() => search.value?.focus());
}
function closePicker() {
  picker.value = "";
  nextTick(() => opener.value?.focus());
}
const choices = computed(() => {
  const words = query.value.toLowerCase().trim().split(/\s+/);
  return props.vocabulary.filter(v => {
    if (!v.template || !kinds[v.kind]) return false;
    const text = [v.label, v.reference, v.type, kinds[v.kind], v.unit].join(" ").toLowerCase();
    return words.every(word => text.includes(word));
  }).sort((a,b) => a.label.localeCompare(b.label));
});
function choose(choice) {
  const addition = JSON.parse(JSON.stringify(choice.template));
  const leaf = addition.condition || addition;
  const ids = props.participants.map(p => p.id);
  const existing = picker.value === "change" ? item.value : {};
  const bind = (id, fallback = ids[0]) => ids.includes(id) ? id : fallback;
  if (leaf.kind === "relationship") {
    leaf.source = bind(existing.source ?? leaf.source);
    leaf.target = bind(existing.target ?? leaf.target, ids.find(id => id !== leaf.source) ?? ids[0]);
  } else {
    leaf.participant = bind(existing.participant ?? leaf.participant);
  }
  if (existing.kind === leaf.kind && "present" in existing && (choice.deniable || leaf.kind==="occurrent"))
    leaf.present = existing.present;
  const next = picker.value === "group"
    ? {kind:"group", operator:"ANY", minimum:0, children:[addition]} : addition;
  if (picker.value === "change") emit("replace", next);
  else if (isGroup.value) patch({children:[...props.clause.children, next]});
  else emit("replace", {kind:"group", operator:"ALL", minimum:0, children:[props.clause, next]});
  closePicker();
}
</script>

<template>
  <div class="rule-condition" :data-kind="clause.kind" role="group"
    :aria-label="isGroup ? 'Condition group' : (matching?.label || title(clause))">
    <template v-if="isGroup">
      <div class="row heading">
        <label>Match
          <select aria-label="Match conditions" :value="clause.operator" @change="setOperator($event.target.value)">
            <option value="ALL">All conditions</option>
            <option value="ANY" :disabled="containsTypical">Any condition</option>
            <option value="AT_LEAST" :disabled="containsTypical">At least</option>
          </select>
        </label>
        <label v-if="clause.operator === 'AT_LEAST'">
          <select aria-label="Minimum count" :value="clause.minimum" @change="patch({minimum: Number($event.target.value)})">
            <option v-for="count in clause.children.length" :key="count" :value="count">{{ count }}</option>
          </select>
          of {{clause.children.length}}
        </label>
        <button type="button" class="link remove" v-if="removable" @click="emit('replace', null)">Remove group</button>
      </div>
      <small v-if="containsTypical">Only required conditions count. Keep descriptions outside groups of alternatives.</small>
      <div class="children" :class="{nested:depth > 0 && depth < 5}">
        <RuleCondition v-for="(child,index) in clause.children" :key="index + ':' + title(child)"
          :clause="child" :depth="depth+1" :participants="participants" :vocabulary="vocabulary"
          :removable="clause.children.length > 1" :allow-typical="allowTypical && clause.operator === 'ALL'"
          @replace="setChild(index, $event)" />
      </div>
    </template>
    <template v-else-if="clause.kind === 'typical'">
      <div class="row">
        <strong>Typical description</strong>
        <button type="button" class="link" @click="emit('replace', clause.criterion)">Make required</button>
        <button type="button" v-if="removable" class="link remove" @click="emit('replace', null)">Remove description</button>
      </div>
      <label class="note">Why is this typical?
        <input type="text" :value="clause.note" maxlength="8192" required @input="patch({note:$event.target.value})">
      </label>
      <RuleCondition :clause="clause.criterion" :participants="participants" :vocabulary="vocabulary"
        :depth="depth+1" :allow-typical="false" @replace="patch({criterion:$event})" />
    </template>
    <template v-else>
      <div class="row">
        <strong :title="reference(clause)">{{matching?.label || title(clause)}}</strong>
        <select v-if="item.kind === 'qualification' || item.kind === 'occurrent'" aria-label="Presence"
          :value="item.present ? 'present' : 'absent'" @change="patch({present:$event.target.value === 'present'})">
          <option value="present">Must be present</option>
          <option v-if="item.kind==='occurrent' || matching?.deniable || !item.present" value="absent">Must be absent</option>
        </select>
        <button type="button" class="link" @click="openPicker('change', $event)">Change</button>
        <button type="button" class="link remove" v-if="removable" :aria-label="'Remove ' + title(clause)"
          @click="emit('replace', null)">Remove</button>
      </div>
      <div class="row" v-if="item.kind === 'relationship'">
        <label v-for="key in ['source','target']" :key="key">{{key === 'source' ? 'From' : 'To'}}
          <select :value="item[key]" @change="patch({[key]:$event.target.value})">
            <option v-for="p in participants" :key="p.id" :value="p.id">{{subject(p)}}</option>
          </select>
        </label>
      </div>
      <label v-else-if="participants.length > 1 || item.participant !== participants[0]?.id">Applies to
        <select :value="item.participant" @change="patchItem({participant:$event.target.value})">
          <option v-for="p in participants" :key="p.id" :value="p.id">{{subject(p)}}</option>
        </select>
      </label>
      <template v-if="item.kind === 'constraint'">
        <div class="row limits">
          <div class="bound" v-for="key in ['minimum','maximum']" :key="key">
            <select :aria-label="key === 'minimum' ? 'Lower bound' : 'Upper bound'"
              :value="item[key + 'Inclusive'] ? 'inclusive' : 'exclusive'" :disabled="item[key] == null"
              @change="patchItem({[key + 'Inclusive']:$event.target.value === 'inclusive'})">
              <option value="inclusive">{{key === 'minimum' ? 'At least' : 'At most'}}</option>
              <option value="exclusive">{{key === 'minimum' ? 'More than' : 'Less than'}}</option>
            </select>
            <input type="text" inputmode="decimal" :aria-label="key === 'minimum' ? 'Minimum' : 'Maximum'"
              :value="decimal(item[key])" placeholder="No limit" @input="bound(key, $event.target.value)">
          </div>
        </div>
        <small v-if="item.minimum == null && item.maximum == null" class="warning" role="alert">Enter at least one limit.</small>
        <small v-else-if="item.unit === '1' && item.observable.includes('Fraction')">Use a fraction from 0 to 1. For example, 0.8 means 80%.</small>
        <small v-else>{{item.unit === '1' ? 'Unitless value' : 'Measured in ' + (units[item.unit] || item.unit)}}. Leave a limit blank to remove it.</small>
      </template>
      <div class="row" v-if="duration">
        <div class="bound">
          <select aria-label="Duration bound" :value="clause.minimumInclusive ? 'inclusive' : 'exclusive'"
            @change="patch({minimumInclusive:$event.target.value === 'inclusive'})">
            <option value="inclusive">For at least</option>
            <option value="exclusive">For over</option>
          </select>
          <input type="text" inputmode="decimal" aria-label="Minimum duration" :value="decimal(clause.minimum)"
            @input="patch({minimum:$event.target.value.trim()})">
        </div>
        <label>within
          <input type="text" inputmode="decimal" aria-label="Window length" :value="decimal(clause.windowLength)"
            @input="patch({windowLength:$event.target.value.trim()})">
        </label>
        <select aria-label="Time unit" :value="clause.unit" @change="patch({unit:$event.target.value})">
          <option value="s">seconds</option><option value="d">days</option><option value="month">months</option>
        </select>
      </div>
      <details>
        <summary>Context and use</summary>
        <small>{{kinds[clause.kind]}} · {{reference(clause)}}</small>
        <label class="context" v-for="(context,index) in contexts" :key="index">
          <strong>{{duration ? (index ? 'Duration' : 'Measurement') : 'Where and when'}}</strong>
          <select v-if="context.options.size > 1" :value="context.selected" @change="changeContext(index, $event.target.value)">
            <option v-for="key in Array.from(context.options.keys())" :key="key" :value="key">{{key}}</option>
          </select>
          <span v-else>{{context.selected}}</span>
        </label>
        <small v-if="item.kind === 'qualification' && !item.present && !matching?.deniable">
          The vocabulary gives no explicit opposite. Check the effect of this exclusion when testing.
        </small>
        <button type="button" v-if="allowTypical && depth < 31" class="link"
          @click="emit('replace',{kind:'typical',criterion:clause,note:''})">Make descriptive only</button>
      </details>
    </template>
    <div v-if="picker" class="picker" @keydown.esc.stop.prevent="closePicker">
      <div class="row">
        <strong>{{picker === 'group' ? 'Choose the first condition in this group' : picker === 'change' ? 'Replace this condition' : 'Choose a condition'}}</strong>
        <button type="button" class="link cancel" @click="closePicker">Cancel</button>
      </div>
      <input ref="search" type="search" v-model="query" aria-label="Search conditions" placeholder="Search by name or measurement"
        @keydown.enter.prevent="choices.length === 1 && choose(choices[0])">
      <small role="status">{{choices.length ? choices.length + ' choices' : 'No matches. Try a shorter name.'}}</small>
      <div class="results">
        <button type="button" class="condition-choice" v-for="v in choices" :key="[v.kind,v.type,v.reference,v.unit].join('|')" @click="choose(v)">
          {{v.label}} <small>{{kinds[v.kind]}} · {{v.reference}}{{v.unit ? ' · ' + v.unit : ''}}</small>
        </button>
      </div>
    </div>
    <div v-else-if="(isGroup || depth === 0) && canAdd" class="row actions">
      <button type="button" @click="openPicker('add', $event)">Add condition</button>
      <button v-if="depth < 30" type="button" @click="openPicker('group', $event)">Add group</button>
    </div>
  </div>
</template>

<style scoped>
.rule-condition{container-type:inline-size;display:grid;grid-template-columns:minmax(0,1fr);gap:7px;min-width:0;color:var(--klab-ink);overflow-wrap:anywhere;font-variant-numeric:tabular-nums}
.children>.rule-condition{border-top:1px solid var(--klab-border);padding-block:11px}
.row,label,.bound{display:flex;align-items:center;gap:6px 10px;flex-wrap:wrap;min-width:0}
.heading{font-weight:600}
.nested{margin-inline-start:16px;padding-inline-start:12px;border-inline-start:1px solid var(--klab-border)}
.row strong{min-width:0}
button,select,input{font:inherit;line-height:1.35;color:inherit;background:var(--klab-surface);border:1px solid var(--klab-field-border);border-radius:var(--klab-radius);padding:7px 9px;min-width:0;max-width:100%;box-sizing:border-box}
button,summary,select{cursor:pointer}
button:hover{background:var(--klab-selection);color:var(--klab-action)}
select:disabled{cursor:default;color:var(--klab-muted);background:var(--klab-surface-alt)}
button:focus-visible,summary:focus-visible,input:focus-visible,select:focus-visible{outline:2px solid var(--klab-action);outline-offset:2px}
.link{background:none;border:0;text-decoration:underline;text-underline-offset:3px;padding-inline:3px;color:var(--klab-action)}
.remove,.cancel{margin-inline-start:auto}
.remove:hover,.warning{color:var(--klab-danger)}
.bound{flex-wrap:nowrap;gap:5px}
.bound input,.row input[inputmode]{width:8em}
.limits .bound{flex:1 1 225px}
.limits input{flex:1}
.context select,.note input,.picker input{width:100%}
.context{margin-block:6px}
summary,small{font-size:13px;color:var(--klab-muted)}
summary{width:fit-content;padding-block:4px}
.picker{background:var(--klab-surface-alt);padding:12px;display:grid;gap:6px;grid-template-columns:minmax(0,1fr)}
.results{max-height:min(34vh,275px);overflow:auto;overscroll-behavior:contain}
.condition-choice{display:flex;width:100%;justify-content:space-between;align-items:baseline;gap:4px 12px;flex-wrap:wrap;text-align:left;border:none;border-bottom:1px solid var(--klab-border);border-radius:0}
.condition-choice:focus-visible{outline-offset:-2px}
@container (max-width:480px){
  .nested{margin-inline-start:0;padding-inline-start:7px}
  .row strong{flex-basis:100%}
  .bound select{max-width:64%}
  button,input,select,summary{min-height:44px}
  summary{box-sizing:border-box;padding-block:10px}
  .picker{padding:7px}
}
</style>
