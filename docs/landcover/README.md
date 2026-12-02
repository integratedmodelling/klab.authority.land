# Land-cover rule catalogs

The three opt-in catalogs supply 72 executable class interpretations. Each class guide gives the source meaning, the composition, the required criteria and the decisions that narrow or generalize the source. All entries retain their source code and edition. `VERIFIED` records a checked source entry. `DRAFT` records the status of its interpretation.

| Classification | Covered classes | Class guide | Primary source |
| --- | ---: | --- | --- |
| CORINE Land Cover 2018 | All 44 level-3 classes | [CORINE](CORINE.md) | [Copernicus illustrated nomenclature](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/docs/pdf/CLC2018_Nomenclature_illustrated_guide_20190510.pdf) |
| MODIS MCD12Q1 Collection 6.1 | All 17 IGBP LC_Type1 classes | [IGBP](IGBP.md) | [Product guide, Table 3](https://lpdaac.usgs.gov/documents/1409/MCD12_User_Guide_V61.pdf#page=9) |
| ESA WorldCover 2021 v200 | All 11 Map classes | [WorldCover](WORLDCOVER.md) | [Product manual, Table 3](https://worldcover2021.esa.int/data/docs/WorldCover_PUM_V2.0.pdf#page=15) |

## Run the catalogs

The [live Reasoner run](LIVE_REASONER.md) gives the test worldview, build commands, HTTP distances
and LAND explanations for five cross-classification comparisons.

From the component checkout, run `mvn -Dtest=LandCoverPrototypeTest test` with Java 21 and the k.LAB Maven dependencies. The test parses the proposed worldview file, binds an offline vocabulary fixture, obtains each alias through LAND and exercises the same comparison, mediation and evaluation code used by a hosted bridge. Native map pixels or GIS data are unnecessary for this run.

| Target | Candidate or evidence | Expected result on the same reference patch |
| --- | --- | --- |
| IGBP 13 urban | CORINE 111 continuous urban fabric | Compatible, distance 1. Residential continuous fabric with over 80% impervious ground meets the 30% requirement. The reverse direction is unknown. |
| WorldCover 70 snow and ice | CORINE 335 glaciers and perpetual snow | The mixed-rock prototype entails perennial snow or ice and adds an extent test. |
| IGBP 6 closed shrubland | IGBP 7 open shrubland | Incompatible, with overlap zero. The same 1–2 m shrub stratum cannot have both cover above 60% and cover at most 60%. |
| WorldCover 50 built-up | CORINE 131 mineral extraction sites | Incompatible under the prototype rules. WorldCover explicitly routes extraction sites to bare land. |
| IGBP 8 and 9 savannas | Trees cover exactly 30% and exceed 2 m | Both rules accept the observation. Neither class contains the other. |
| CORINE 242 complex cultivation and 243 agriculture with natural cover | The mapped natural patches cover exactly 25% | 242 accepts this share if its parcel criteria hold. 243 requires strictly more than 25%. |
| CORINE 313 mixed forest | IGBP 5 mixed forests | Unknown. Leaf form and seasonal leaf habit use different canopy shares. |
| IGBP 15 permanent snow and ice | A patch reaches 60% snow or ice for 6.5 months and again for 3.5 months | The measured condition holds for ten months. A six-month observation followed by a gap leaves membership unknown. |

### Connect a worldview

Add the [proposed landcover ontology](../../src/main/resources/vocabularies/landcover.kwv) to the test worldview. It contains the complete declarations and definitions for the configurations, component identities, patch characteristics and measurement qualities. Merge or map these concepts when promoting the vocabulary into the main worldview. Replace the file’s plain `CoverType` declaration with the binding below in the installed copy.

```kwv
identity CoverType requires authority LAND {
    urn: "klab.authority.land",
    domain: "LULC",
    mode: "RULES",
    catalogs: ("corine_2018_rules_v1", "igbp_modis61_rules_v1", "worldcover_2021_rules_v1"),
    codelists: {
        corine_2018_rules_v1: "landcover.corine",
        igbp_modis61_rules_v1: "landcover.igbp",
        worldcover_2021_rules_v1: "landcover.worldcover"
    },
    mediation: { version: "fuzzy-ratios-1", admission: "PROVEN_ONLY" }
};
```

The Reasoner supplies its own actor through `WorldviewBoundAuthority`. During compilation LAND publishes the selected catalog names so ontology declarations can reference them. After staging, it checks their complete definitions against the loaded OWL ontology and native measurement units. An admitted bridge retains the resulting rule proofs. The host releases a failed bridge. Use distinct binding names and codelist namespaces for a separate annotation bridge.

The producer exports the selected catalogs and exact binding parameters in a `land.catalog-rules.v1` snapshot. Bindings with repository rule overrides use `land.catalog-rules.v2` to preserve the original interpretations alongside the accepted overrides. The accepted Reasoner restores the snapshot from the verified component archive and repeats validation against its own ontology. Numeric qualities in the proposed knowledge-domain vocabulary explicitly `describe` the measured cover patch. The laboratory fixture supplies core aliases and keeps its authority declaration in a separate ontology. [Test worldview](../../tools/landcover-live/landtest.kwv)

In `RULES` mode codelists, catalog search and alias/code reconciliation return canonical `rule2:` identities for the selected interpretations. Configuration checks every selected rule against its worldview and reports unresolved obligations before publishing the bridge. Source labels, codes, edition links and limitations remain available in the identity description and the catalog. To address the original source record explicitly, use its pinned `CatalogEntryId`; it retains its source hierarchy and annotation semantics. Use the default binding or `ENTRY_ONLY` for source-valued codelists and use `ENTRY_ONLY` for offline source snapshots.

The following calls use aliases from the configured provider.

```java
var lists = authority.getCodelists(bridge);
String target = (String) lists.get("igbp_modis61_rules_v1").value("UrbanAndBuiltUp");
String candidate = (String) lists.get("corine_2018_rules_v1").value("ContinuousUrbanFabric");
var match = authority.semanticDistance(bridge, target, candidate); // COMPATIBLE, distance 1
var comparison = authority.mediate(bridge, target, candidate);     // rightAdmittedForLeft() == true
var rule = PatternRuleYaml.decode(candidate);
var membership = RuleEvaluation.evaluate(rule, evidence);         // evidence for this patch
```

### Reference patch and quantities

All descriptions bind `patch` at path `[]` to `landcover:CoverPatch`. A comparison asks what two class definitions imply **if applied to the same ground footprint and reference period**. The caller must first align a CORINE polygon, a MODIS pixel or a WorldCover cell to that footprint when using observations. No numerical score measures geographic agreement between the products. Evidence includes the arrangement of the patch as well as its qualities. Observations on another unit, aggregation or support yield `UNKNOWN`.

* `area-fraction` is the projected footprint of the named component divided by the entire patch. A fraction of 0.6 means 60%. Crown and herb footprints may overlap. Impervious cover measures the sealed surface at ground level.
* `share-of-tree-canopy` divides by the **tree-covered** area. It is used for the form or leaf habit of trees. `tree-stratum-height`, `shrub-stratum-height` and `herb-stratum-height` refer to the locally characteristic stratum above the ground. The guides retain source height limits and disclose exceptions.
* `annual-maximum-area-fraction` and `annual-minimum-area-fraction` require evidence across the annual cycle. `reference-year` supplies the classification period. `crop-cycle` begins at planting and can span New Year. `patch-character` is a scoped categorical finding about the site, its use or regime, which may require historical evidence.
* Each required interval has open or closed endpoints, an explicit unit and an aggregation. Every time rule documents its clock. For MODIS 15, `durationWhere` sums the durations of intervals whose measured snow/ice fraction reaches 0.60, in a window of twelve calendar months. Missing intervals contribute only to the possible duration. A series with a different window length or support yields `UNKNOWN`.
* The manuals supply absolute bounds and qualitative dominance. These rules use typed intervals and unmarked arguments throughout. The observation evaluator uses the published endpoints. A worldview may name an observable, unit and tolerance for comparing class definitions. [Threshold calibration](../../README.md#calibrating-published-thresholds)

## Worldview configurations

All names below belong to the proposed `landcover:` namespace except the imported `imod:Configuration`. The local horizontal and vertical parents allow the file to be tried independently of the arrangement names in a particular worldview release. In a worldview that supplies `physical:HorizontalArrangement` and `physical:VerticalArrangement`, those provide natural parents for the corresponding declarations.

| Configuration | Parent | Argument contract |
| --- | --- | --- |
| `HorizontalArrangement` | `imod:Configuration` | Locates surface components in plan view on one ground footprint. |
| `VerticalArrangement` | `imod:Configuration` | Orders components by their position above the same footprint. |
| `TemporalArrangement` | `imod:Configuration` | Relates cover states through time on one footprint. |
| `ArealCoverage` | `HorizontalArrangement` | Each argument occurs somewhere on the classified footprint. Multiple materials can overlap in projection. Argument positions are stable and carry no ranking. |
| `ContinuousCoverage` | `ArealCoverage` | One material forms a connected cover matrix at the mapping grain. Minor holes are admissible. Density is measured separately. |
| `DiscontinuousCoverage` | `ArealCoverage` | One material occurs in separated patches with intervening ground of another cover. Spacing and density are unspecified. |
| `DominantCover` | `HorizontalArrangement` | The argument is the diagnostic, prevailing cover or upper life-form stratum. For trees the understory may occupy more area. No universal majority threshold is implied. |
| `LinearNetwork` | `HorizontalArrangement` | A connected network of elongated transport corridors with their associated margins. |
| `LinearChannel` | `HorizontalArrangement` | A channel conveys the water argument along its axis. The channel can be engineered or natural. |
| `TidalChannel` | `LinearChannel` | Channel flow and stage at a river mouth respond to the tide. |
| `ManagedParcels` | `HorizontalArrangement` | The argument is the land or crop under management within cultivated parcels, including a temporary fallow phase. |
| `PlantedStand` | `ManagedParcels` | The argument is the deliberately planted perennial component. Inter-row ground remains part of its parcel. Uniform spacing is optional. |
| `WithinParcelMixture` | `HorizontalArrangement` | All listed agricultural uses occur on the same parcel, side by side or along its boundaries. |
| `ParcelMosaic` | `HorizontalArrangement` | Multiple neighbouring parcels or small patches form a mosaic. Arguments identify kinds of components. In the unary form the criteria specify the mixture within that kind. |
| `ExcavatedCoverage` | `HorizontalArrangement` | The argument is material cut or removed to form a surface working. Flooding can obscure the excavated face. |
| `DepositedCoverage` | `HorizontalArrangement` | The argument accumulates in a surface deposit. |
| `ImpoundedBasins` | `HorizontalArrangement` | Embankments or partitions contain the water argument in managed basins. |
| `BarrierEnclosedWater` | `HorizontalArrangement` | A coastal barrier bounds the water argument and limits exchange with the open sea, which can be intermittent. |
| `OverstoreyAbove` | `VerticalArrangement` | The first argument forms an upper layer over the second on the same land. Their projected areas can overlap. |
| `PersistentCoverage` | `TemporalArrangement` | The cover component persists across successive seasons of its management or ecological regime. Momentary visibility alone is insufficient. |
| `ChangingCoverage` | `TemporalArrangement` | The argument is developing, recovering or being lost. The typed criteria give the direction or disturbance. |
| `SeasonalAlternation` | `TemporalArrangement` | The two phase states recur in sequence over the management or growing cycle. Duration, equal spacing and causal direction are unspecified. |
| `TidalAlternation` | `TemporalArrangement` | The two substrate states recur with tidal inundation and exposure. The starting phase and duration vary by site. |

The **unary** continuous, discontinuous and general areal forms declare `land:unaryArgumentContract` metadata with the value `urn:land:arguments:areal-material:1`. This promises that specialization preserves the one material slot in plan view. LAND requires matching contracts on both functors and a separate subsumption proof from the worldview. Preserve the metadata when moving these declarations into `physical:`. Other functors keep their own argument meanings.

### Components, attributes and observables

When merging the vocabulary, preserve the `has children` blocks. All surface-component identities share the lexical root `SurfaceComponent`. For example, `DeciduousNeedleleafTree` sits under `ConiferTree` and explicitly declares `is landcover:DeciduousTree` to capture leaf persistence. The other six identities with two parents follow the same convention. `CoverType` is the separate root for the authority binding. Each patch attribute heads its own predicate family and can be combined with the others when a class requires several characteristics.

A species returned by TAXA could supply evidence for a functional group after the worldview establishes its traits. The catalog requires no external authority lookups. Peat, salinity, crops, and site management use the material or functional concepts listed in the proposal. A peat substrate alone does not identify a WRB reference soil group.

Deniable attributes support explicit exclusions such as WorldCover’s separate mangrove class. LAND checks the worldview negation together with the required patch attributes. An evaluator needs a complete negative finding to establish an exclusion. Each positive alternative in `ANY` is checked with its surrounding conjunction. Cardinality in CORINE 242 applies to separately measured parcel types. Both the mixed-cultivation and permanent-crop alternatives require two types and share the parcel-size and land-cover bounds.

Crop cycle, stand height, parcel size and hydroperiod require local observation protocols. The ontology defines the numerator or characteristic of each quality and declares its native unit in `odo:unit` metadata. The YAML pins the bearer, measurement unit and aggregation. The candidate vocabulary and these protocols require worldview review before operational map classification. The class guides identify the generalizations, endpoint choices and exceptional cases to revisit.
