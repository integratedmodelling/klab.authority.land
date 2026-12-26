import { computed, defineComponent, h, onBeforeUnmount, onMounted, ref } from "vue";

const names = {
  corine_2018_rules_v1: "CORINE Land Cover 2018 · interpretation rules",
  igbp_modis61_rules_v1: "MODIS IGBP 6.1 · interpretation rules",
  worldcover_2021_rules_v1: "ESA WorldCover 2021 · interpretation rules",
  nlcd_us_rules_v1: "US NLCD legacy legend · interpretation rules",
  land_dependencies_v1: "LAND · shared cover dependencies",
  corine_2018_draft: "CORINE Land Cover 2018 · draft legend",
  igbp_modis61_draft: "MODIS IGBP 6.1 · draft legend",
  corine_entry_hierarchy_example: "CORINE · hierarchy example",
  get21_ecosystem_pilot: "IUCN Global Ecosystem Typology 2.1 · pilot",
  eunis2012_inland_pilot: "EUNIS inland water 2012 · pilot",
  eunis2021_terrestrial_pilot: "EUNIS terrestrial 2021 · pilot",
  eunis2022_marine_pilot: "EUNIS marine 2022 · pilot",
  ecosystem_rules_pilot: "Ecosystem interpretation rules · test fixtures",
};

export default defineComponent({
  name: "LandCatalogs",
  props: ["context", "provider", "binding"],
  emits: ["search"],
  setup(props, { emit }) {
    const selection = ref("");
    const catalogNames = ref({}), error = ref("");
    let request;
    async function refreshNames() {
      if (!props.binding || document.hidden) return;
      request?.abort();
      const current = request = new AbortController();
      try {
        const result = await props.context.api.request("api/v1/authority/codelists", {
          method: "POST", signal: current.signal, headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ operation: "LIST_CATALOGS", authority: props.binding.localId }),
        });
        if (!current.signal.aborted) { catalogNames.value = result.catalogNames ?? {}; error.value = ""; }
      } catch (e) { if (!current.signal.aborted) error.value = e.message; }
    }
    onMounted(() => { void refreshNames(); document.addEventListener("visibilitychange", refreshNames); });
    onBeforeUnmount(() => { request?.abort(); document.removeEventListener("visibilitychange", refreshNames); });
    const catalogs = computed(() => props.provider?.codelists ?? []);
    const publishedName = id => catalogNames.value[id] ?? id;
    const current = computed(() => {
      if (catalogs.value.includes(selection.value)) return selection.value;
      return catalogs.value.includes("corine_2018_rules_v1") ? "corine_2018_rules_v1" : catalogs.value[0];
    });
    const field = { display: "block", maxWidth: "100%", minHeight: "44px", margin: ".35rem 0 1rem",
      padding: ".5rem .75rem", font: "inherit", color: "var(--klab-ink)", background: "var(--klab-surface)",
      border: "1px solid var(--klab-field-border)", borderRadius: "var(--klab-radius)" };
    return () => h("section", [
      h("h2", { style: { margin: "0 0 1rem", font: "600 1.5rem/1.3 var(--klab-font)", letterSpacing: "-.02em" } }, "Catalogs"),
      ...(error.value ? [h("p", {role: "alert"}, "Could not refresh published catalog names. " + error.value)] : []),
      ...(catalogs.value.length ? [
        h("p", "Choose a bundled catalog to find its classes in this worldview. Only enabled catalogs return identities."),
        h("label", ["Provider catalog", h("select", {
          value: current.value, style: field, onChange: event => { selection.value = event.target.value; },
        }, catalogs.value.map(id => h("option", { key: id, value: id },
          publishedName(id) === id ? names[id] ?? id : publishedName(id) + " · " + (names[id] ?? id))))]),
        h("p", ["Catalog ID · ", h("code", { style: { overflowWrap: "anywhere" } }, publishedName(current.value))]),
        h("button", { type: "button", style: { ...field, background: "var(--klab-action)", color: "var(--klab-action-ink)" },
          disabled: !props.binding || !props.provider?.searchable,
          onClick: () => emit("search", current.value, publishedName(current.value)) }, "Find classes"),
      ] : [h("p", "This provider advertises no catalogs.")]),
    ]);
  },
});
