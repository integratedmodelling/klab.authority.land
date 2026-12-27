# Land-cover rule catalogs

The local `imod` LAND binding selects **four source legends with 92 classes** and **one hierarchy of 48 model requests**. Each class guide gives the source meaning, the composition, the required criteria and the decisions that narrow or generalize the source. All entries retain their source code and edition. `VERIFIED` records a checked source entry. `DRAFT` records the status of its interpretation.

| Classification | Covered classes | Class guide | Primary source |
| --- | ---: | --- | --- |
| CORINE Land Cover 2018 | All 44 level-3 classes | [CORINE](CORINE.md) | [Copernicus illustrated nomenclature](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/docs/pdf/CLC2018_Nomenclature_illustrated_guide_20190510.pdf) |
| MODIS MCD12Q1 Collection 6.1 | All 17 IGBP LC_Type1 classes | [IGBP](IGBP.md) | [Product guide, Table 3](https://lpdaac.usgs.gov/documents/1409/MCD12_User_Guide_V61.pdf#page=9) |
| ESA WorldCover 2021 v200 | All 11 Map classes | [WorldCover](WORLDCOVER.md) | [Product manual, Table 3](https://worldcover2021.esa.int/data/docs/WorldCover_PUM_V2.0.pdf#page=15) |
| US legacy National Land Cover Database | 16 conterminous US classes and 4 Alaska additions | [NLCD](NLCD.md) | [MRLC class descriptions](https://www.mrlc.gov/data/legends/national-land-cover-database-class-legend-and-description) |

The [shared dependency catalog](DEPENDENCIES.md) supplies `land.dependencies` for models that can accept values from different legends. The original Stage 6 study covered all 72 CORINE, IGBP and WorldCover classes. The [independent NLCD transfer](NLCD.md) then tested the frozen requests against the 20 classes in `land.nlcd.us`. Seventeen classes satisfied at least one request. Developed classes 21–23 remained uncovered, and 23 directed peer checks failed. The [revised pilot](PILOT_REVIEW.md) resolves all 23 peer failures and covers all 20 NLCD entries without changing the shared requests.

In the Reasoner [LAND audit explorer](AUDIT.md), choose **Accepted binding** to see the rules in the loaded worldview. After Reasoner accepts the five-catalog binding, this includes all 140 entries. **Bundled review** evaluates the component's own rules without repository overrides. **Frozen Stage 6 + NLCD** preserves the original measurements.

## Run the catalogs

The [LAND mediation plan](MEDIATION_PLAN.md) traces the comparison of published aliases and executable rules from the original three-catalog binding through the independent NLCD transfer. It includes a reproducible offline audit, within-classification checks and a three-level tree-cover experiment.

The table below uses the open prototype binding. The `imod` LAND binding selects
`coverageComparison: "COMPLETE"`. In that binding IGBP forests 1–4 satisfy WorldCover 10
through [closed-world exclusions](../TYPED_RULES.md#closed-world-exclusions). Their descriptions
omit mangroves. An explicit mangrove finding prevents this match.

The [live Reasoner run](LIVE_REASONER.md) gives the test worldview, build commands, HTTP distances
and LAND explanations for five cross-classification comparisons.

From the component checkout, run `mvn -Dtest=LandCoverPrototypeTest test` with Java 21 and the k.LAB Maven dependencies. The test parses an offline `land` vocabulary fixture, obtains each alias through LAND and exercises the same comparison, mediation and evaluation code used by a hosted bridge. Native map pixels or GIS data are unnecessary for this run.

| Target | Candidate or evidence | Expected result on the same reference patch |
| --- | --- | --- |
| IGBP 13 urban | CORINE 111 continuous urban fabric | Compatible, distance 1. Residential continuous fabric with over 80% impervious ground meets the 30% requirement. The reverse direction is unknown. |
| WorldCover 70 snow and ice | CORINE 335 glaciers and perpetual snow | The mixed-rock prototype entails perennial snow or ice and adds an extent test. |
| IGBP 6 closed shrubland | IGBP 7 open shrubland | Incompatible, with overlap zero. The same 1–2 m shrub stratum cannot have both cover above 60% and cover at most 60%. |
| WorldCover 50 built-up | CORINE 131 mineral extraction sites | Incompatible under the prototype rules. WorldCover explicitly routes extraction sites to bare land. |
| IGBP 8 and 9 savannas | Trees cover exactly 30% and exceed 2 m | Code 8 accepts the observation. Code 9 stops below 30% under the local boundary convention. |
| CORINE 242 complex cultivation and 243 agriculture with natural cover | The mapped natural patches cover exactly 25% | 242 accepts this share if its parcel criteria hold. 243 requires strictly more than 25%. |
| CORINE 313 mixed forest | IGBP 5 mixed forests | Unknown. Leaf form and seasonal leaf habit use different canopy shares. |
| IGBP 15 permanent snow and ice | A patch reaches 60% snow or ice for 6.5 months and again for 3.5 months | The measured condition holds for ten months. A six-month observation followed by a gap leaves membership unknown. |

### Connect a worldview

The `land` ontology in `imod` declares the rule vocabulary and LAND binding. This example shows the same catalog selection and coverage policy for a local binding. The repository and named comparison profiles are configured separately in `imod`. The [offline vocabulary fixture](../../src/main/resources/vocabularies/landcover.kwv) supports the original prototype tests. Use the full worldview for the NLCD transfer.

```kwv
identity LandCover
    applies to earth:Location
    requires authority LAND {
    urn: "klab.authority.land",
    domain: "LULC",
    mode: "RULES",
    coverageComparison: "COMPLETE",
    catalogs: (
        "corine_2018_rules_v1",
        "igbp_modis61_rules_v1",
        "worldcover_2021_rules_v1",
        "land_dependencies_v1",
        "nlcd_us_rules_v1"
    ),
    codelists: {
        corine_2018_rules_v1: "land.corine.rules",
        igbp_modis61_rules_v1: "land.modis.rules",
        worldcover_2021_rules_v1: "land.worldcover.rules",
        land_dependencies_v1: "land.dependencies",
        nlcd_us_rules_v1: "land.nlcd.us"
    }
};
```

In a repository-backed binding, Reasoner resolves aliases from the captured codelists. The local selection makes the rules available for comparison. Using aliases such as `land.nlcd.us:OpenWater` and `land.dependencies:SurfaceWater` in models also requires the matching namespace and entry mappings in that capture. Editing the ontology or installing the component alone does not publish them.

The Reasoner supplies its own actor through `WorldviewBoundAuthority`. During compilation LAND publishes the selected catalog names so ontology declarations can reference them. After staging, it checks their complete definitions against the loaded OWL ontology and native measurement units. An admitted bridge retains the resulting rule proofs. The host releases a failed bridge. Use distinct binding names and codelist namespaces for a separate annotation bridge.

The producer exports the selected catalogs and exact binding parameters in a `land.catalog-rules.v1` snapshot. Bindings with repository rule overrides use `land.catalog-rules.v2` to preserve the original interpretations alongside the accepted overrides. The accepted Reasoner restores the snapshot from the verified component archive and repeats validation against its own ontology. Numeric qualities in `land` explicitly `describe` the measured cover patch. The laboratory fixture supplies core aliases and keeps its authority declaration in a separate ontology. [Test worldview](../../tools/landcover-live/landtest.kwv)

In `RULES` mode the provider's codelists, catalog search and alias/code reconciliation return canonical `rule2:` identities. Git codelists can publish the pinned `entry1:` code instead. Once the worldview validates the selected rules, both forms mediate through the same interpretation, including repository edits. Strict subsumption uses native proofs. Distance and mediation also apply the configured policy.

Source labels, codes, edition links and limitations remain available in the identity description and the catalog. Use the pinned `CatalogEntryId` for source lookup and `compareIdentities` for source ancestry. The default binding and `ENTRY_ONLY` preserve source-entry comparison. ECOSYSTEM remains on `ENTRY_ONLY`.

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

All descriptions bind `patch` at path `[]` to `land:CoverPatch`. A comparison asks what two class definitions imply **if applied to the same ground footprint and reference period**. Align each CORINE polygon, MODIS pixel, WorldCover cell or NLCD pixel to that footprint before comparing observations. No numerical score measures geographic agreement between the products. Evidence includes the arrangement of the patch as well as its qualities. Observations on another unit, aggregation or support yield `UNKNOWN`.

* `area-fraction` is the projected footprint of the named component divided by the entire patch. A fraction of 0.6 means 60%. Crown and herb footprints may overlap. Impervious cover measures the sealed surface at ground level.
* Delineate vineyard, orchard and olive areas once per parcel role. Include the inter-row ground in the numerator and use the whole mapped patch as the denominator. The broad ICC fruit group includes grapes and cannot stand in for the orchard-only numerator. A provider with overlapping or unallocated ground must resolve the split or report missing evidence. The evaluator receives fractions and cannot recover parcel provenance.
* `share-of-tree-canopy` divides by the **tree-covered** area. It is used for the form or leaf habit of trees. `tree-stratum-height`, `shrub-stratum-height` and `herb-stratum-height` refer to the locally characteristic stratum above the ground. The guides retain source height limits and disclose exceptions.
* `annual-maximum-area-fraction` and `annual-minimum-area-fraction` require evidence across the annual cycle. `reference-year` supplies the classification period. `crop-cycle` begins at planting and can span New Year. `patch-character` is a scoped categorical finding about the site, its use or regime, which may require historical evidence.
* Each required interval has open or closed endpoints, an explicit unit and an aggregation. Every time rule documents its clock. For MODIS 15, `durationWhere` sums the durations of intervals whose measured snow/ice fraction reaches 0.60, in a window of twelve calendar months. Missing intervals contribute only to the possible duration. A series with a different window length or support yields `UNKNOWN`.
* The manuals supply absolute bounds and qualitative dominance. These rules use typed intervals and unmarked arguments throughout. The observation evaluator uses each rule's exact endpoints, including the local boundary choices documented in the class notes. A worldview may name an observable, unit and tolerance for comparing class definitions. [Threshold calibration](../../README.md#calibrating-published-thresholds)

## Worldview configurations

The configurations below belong to the `land` namespace. The canonical ontology declares horizontal, vertical and temporal arrangement families.

| Configuration | Parent | Argument contract |
| --- | --- | --- |
| `HorizontalArrangement` | `imod:Configuration` | Locates surface components in plan view on one ground footprint. |
| `VerticalArrangement` | `imod:Configuration` | Orders components by their position above the same footprint. |
| `TemporalArrangement` | `imod:Configuration` | Relates cover states through time on one footprint. |
| `ArealCoverage` | `HorizontalArrangement` | Each argument occurs somewhere on the classified footprint. Multiple materials can overlap in projection. Argument positions are stable and carry no ranking. |
| `ContinuousCoverage` | `ArealCoverage` | One material forms a connected cover matrix at the mapping grain. Minor holes are admissible. Density is measured separately. |
| `DiscontinuousCoverage` | `ArealCoverage` | One material occurs in separated patches with intervening ground of another cover. Spacing and density are unspecified. |
| `DominantCover` | `ArealCoverage` | The prevailing cover or diagnostic upper stratum is present. Understory can cover more area. No universal area threshold follows. |
| `LinearNetwork` | `HorizontalArrangement` | The argument occupies connected, elongated corridors with their margins. Material and purpose are separate. |
| `LinearChannel` | `HorizontalArrangement` | A channel conveys the water argument along its axis. The channel can be engineered or natural. |
| `TidalChannel` | `LinearChannel` | Legacy specialization of a water channel whose stage or flow responds to tides. CLC 522 now states the tidal response on the patch. |
| `ParcelCoverage` | `ArealCoverage` | The component occupies one or more delineated parcels. Management, purpose, regular spacing and occupied fraction are separate findings. |
| `ManagedParcels` | `ParcelCoverage` | The argument is the land or crop under management within cultivated parcels, including a temporary fallow phase. |
| `PlantedStand` | `ManagedParcels` | The argument is the deliberately planted perennial component. Inter-row ground remains part of its parcel. Uniform spacing is optional. |
| `WithinParcelMixture` | `HorizontalArrangement` | All listed components occur together on the same parcel, including its margins. |
| `ParcelMosaic` | `HorizontalArrangement` | Multiple neighbouring parcels or small patches form a mosaic. Arguments identify kinds of components. In the unary form the criteria specify the mixture within that kind. |
| `SurfaceCut` | `HorizontalArrangement` | Material forms the faces or bed of a cut or hollow, possibly under water. |
| `SurfaceAccumulation` | `HorizontalArrangement` | Material forms a surface layer or heap, independent of how it arrived. |
| `ExcavatedCoverage` | `SurfaceCut` | Legacy surface working produced by cutting or removing material. |
| `DepositedCoverage` | `SurfaceAccumulation` | Legacy surface accumulation resulting from deposition. |
| `ImpoundedBasins` | `HorizontalArrangement` | Water is contained by embankments or partitions. Operation and use are separate. |
| `BarrierEnclosedWater` | `HorizontalArrangement` | A barrier limits exchange with adjacent water, possibly with intermittent openings. The site can be qualified as coastal. |
| `OverstoreyAbove` | `VerticalArrangement` | The first argument forms an upper layer over the second on the same land. Their projected areas can overlap. |
| `PersistentCoverage` | `TemporalArrangement` | The cover component persists across successive seasons of its management or ecological regime. Momentary visibility alone is insufficient. |
| `ChangingCoverage` | `TemporalArrangement` | The argument is developing, recovering or being lost. The typed criteria give the direction or disturbance. |
| `RecurringAlternation` | `TemporalArrangement` | Two phases recur on the same footprint. These rules place inundated ground first and exposed ground second. The sequence has no prescribed calendar start or driver. |
| `SeasonalAlternation` | `RecurringAlternation` | The two phase states recur in sequence over the management or growing cycle. Duration, equal spacing and causal direction are unspecified. |
| `TidalAlternation` | `RecurringAlternation` | The two substrate states recur with tidal inundation and exposure. The starting phase and duration vary by site. |

The **unary** dominant, continuous, discontinuous, parcel and general areal forms share the `land:unaryArgumentContract` value `urn:land:arguments:areal-material:1`. LAND also requires a worldview specialization and one direct unmarked identity in each root configuration. A prevailing material therefore satisfies a presence requirement. Presence alone does not establish dominance, continuity or any percentage. An unranked list cannot be projected onto a dominant component. The separate `urn:land:arguments:channel-water:1` contract preserves the water argument through channel specialization. A channel can include a seasonally exposed bed.

The [first Stage 3 migration](MEDIATION_PLAN.md#stage-3-local-results) changes five interpretations. The [parcel and vegetation review](MEDIATION_PLAN.md#parcel-and-vegetation-review) changes another nine. The [substrate, wetland, snow and change review](MEDIATION_PLAN.md#substrates-wetlands-snow-and-change) revises six more. The older `ManagedParcels` and `PlantedStand` heads retain the occupied-area contract. The two mixture heads encode different relations and have no such contract. Published repository overrides take precedence. Existing identifiers for source entries and legacy configurations remain valid. Each new executable definition has its own canonical rule ID. The rationale file pins both reviewed definitions during this transition.

The published seasonal and tidal heads remain available. The new rules share `RecurringAlternation` and specify the flooding regime, agricultural use and community in separate qualifications. A binary configuration requires its ordered arguments. The unary projection contract does not apply here.

Exposed rock contributes to the barren mineral footprint through a [declared area inclusion](../TYPED_RULES.md#minimum-area-from-an-included-footprint). The vegetation limit remains independent. Persistence through the melt minimum, the minimum fraction and the duration above a fraction have distinct meanings. For a changing woody component, distinguish prior vegetation, a diagnostic fresh scar, fire age and the fraction of the whole patch already regenerating. A temporal relation by itself cannot supply present-day area.

The [Stage 5 audit](MEDIATION_PLAN.md#5-revise-the-72-native-interpretations-in-small-batches) added 13 further changes. All 2,274 distinct peer directions in the revised CORINE, IGBP and WorldCover catalogs refused mediation under COMPLETE coverage. [NLCD peer results](NLCD.md#strict-self-consistency) are reported separately. The strict result covers class descriptions. Individual observations can still be unresolved. In particular a grassland observation needs evidence about flooding, and the seasonal habit share in IGBP 1 through 4 is independent of total tree cover.

### Components, attributes and observables

All surface-component identities share the root `land:SurfaceComponent`. For example, `land:DeciduousNeedleleafTree` sits under `land:ConiferTree`. Both the worldview and the test vocabulary also place it under `land:DeciduousTree`. Crown shares distinguish leaf form from persistence, while total tree fraction uses the patch as denominator. `land:LandCover` is the root for the authority binding. Rules can combine patch attributes when a class requires several characteristics.

A required patch finding can also establish [general material presence](../TYPED_RULES.md#material-presence-from-a-patch-finding) on the same support. Paddy rice supplies cropland through arable cultivation. Permanent inundation supplies surface water. Residential fabric with a sealing footprint supplies impervious surface. These consequences leave the percentage and distribution open. A use such as transportation alone gives no sealing guarantee.

A species returned by TAXA could supply evidence for a functional group after the worldview establishes its traits. The catalog requires no external authority lookups. Peat, salinity, crops, and site management use the material or functional concepts listed in the proposal. A peat substrate alone does not identify a WRB reference soil group.

Deniable attributes support explicit exclusions such as WorldCover’s separate mangrove class. LAND checks the worldview negation together with the required patch attributes. An evaluator needs a complete negative finding to establish an exclusion. Each positive alternative in `ANY` is checked with its surrounding conjunction. Cardinality in CORINE 242 applies to separately measured parcel types. Both the mixed-cultivation and permanent-crop alternatives require two types and share the parcel-size and land-cover bounds.

Crop cycle, stand height, parcel size and hydroperiod require local observation protocols. The ontology defines the numerator or characteristic of each quality and declares its native unit in `odo:unit` metadata. The YAML pins the bearer, measurement unit and aggregation. The candidate vocabulary and these protocols require worldview review before operational map classification. The class guides identify the generalizations, endpoint choices and exceptional cases to revisit.
