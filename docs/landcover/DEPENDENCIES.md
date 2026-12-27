# Shared LAND dependencies

A model can request `land.dependencies:DominantTrees` without choosing a map legend. Nine classes supplied it in Stage 6. The independent [US NLCD transfer](NLCD.md) added three more qualifying forest classes, 41–43. A model needing at least 10% tree canopy can independently request `TreesAtLeast10`, which also accepts the two open IGBP savanna classes. Requiring both dominance and a dense, tall canopy narrows the request to `DenseTallTrees`.

The [catalog](../../src/main/resources/catalogs/land_dependencies_v1.yaml) defines 48 model requests in the local `imod` LAND binding. Its only inputs are executable LAND patterns and the existing worldview vocabulary. A request can have several parents. The legend codes in this guide are measured outcomes for one aligned patch, time window and edition. The provider never consults these tables to admit a class.

The [current five-catalog review](PILOT_REVIEW.md) recorded 239 matches and zero unresolved native peer directions. The original measurements below are historical. The revised matcher also admits IGBP 11 for Vegetation. The updated US legend adds ten matches across 21, 22 and 23.

## Choosing the question

```mermaid
graph BT
    DenseTallTrees --> DominantTrees
    DenseTallTrees --> TreesAtLeast10
    BroadleavedTrees --> DominantTrees
    ConiferTrees --> DominantTrees
    DominantTrees --> Trees
    TreesAtLeast10 --> Trees
    Trees --> WoodyCover
    Shrubs --> WoodyCover
    WoodyCover --> Vegetation
    HerbaceousCover --> Vegetation
    WetHerbaceousCover --> HerbaceousCover
    WetHerbaceousCover --> WetGround
    PermanentInundation --> WetGround
    PermanentInundation --> SurfaceWater
    PersistentWaterBody --> SurfaceWater
```

Arrows run from a stronger request to one it satisfies. The diagram shows selected branches. All 31 direct edges and their 22 additional transitive inclusions have executable proofs. The other requests can address an independent dimension. A drainage channel, a tidal exposure cycle and a farm mosaic should remain usable without requiring an area percentage.

* **Tree cover.** CORINE 311–313 qualify for dominance. Their stem-density alternative gives no lower bound on crown area. IGBP 8 and 9 establish tree cover without dominance. WorldCover 10 establishes both features and supplies neither leaf-form branch. The two separate requests also avoid making a second copy of WC 10 by omitting its mangrove exclusion under closed-world comparison.
* **Built land.** Start with `ArtificialSurface` when either a structure or a sealed surface suffices. WC 50 supplies `Structures` but leaves permeability open. IGBP 13 supplies `SealedSurface` but gives no residential use. No common minimum of sealed area is assumed.
* **Water.** `PersistentWaterBody` accepts a predominantly year-round standing-water finding, a permanent water footprint of at least 60%, or over nine months of water-body presence. These are three sufficient routes. The patch measurements and clocks remain independent. A linear channel, lagoon or basin has its own arrangement. LAND does not discard that arrangement to obtain a flat presence rule.
* **Wet ground.** The broad screen accepts waterlogging, recurrent flooding or permanent inundation. Managed paddy and tidally flooded mangrove can qualify. For a wet herb layer require `WetHerbaceousCover`. Neither peat nor mere flood susceptibility establishes a current wet regime. IGBP 11 includes vegetation but does not identify its growth form. No ecosystem type is inferred.
* **Crops and mixtures.** `Cropland` does not require parcels, so WC 40 can supply it. The model must request `CropParcels` when it depends on delineation. Keep a mixture within a parcel, a farm mosaic and a tree overstorey as separate questions. The two mosaic arities retain different component bindings.
* **Bare ground and snow.** `LowVegetationMineral` accepts at most 10% vegetation under either the ordinary area measurement or the WorldCover annual maximum. No conversion between these statistics is performed. A duration within a single year falls short of a perennial-snow finding.
* **Change.** Woody recovery and loss both supply `WoodyChange`. Evidence of a transition cannot supply a current woody layer on its own.

## Binding and use

The local [five-catalog binding](README.md#connect-a-worldview) selects `land_dependencies_v1` alongside the four source legends, retaining the `land:LandCover` identity, `LULC` domain, `RULES` mode and `COMPLETE` coverage. The selection below includes the later NLCD addition. The historical Stage 6 generator stops at `land_dependencies_v1`.

```text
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
```

The Stage 9 Services candidate can find a general LAND producer for a shared dependency and select matching source identities. To use `imp.data.land.eu`'s CORINE accounting model, keep the same unqualified form as the source.

```kim
observing type of land.dependencies:DominantTrees named cover
```

This accepts CLC 311, 312 and 313. The result retains each original CLC identity and has no data at other cells. A request can have no matching pixels in the study area or no supplier at all in the selected legend. The [Stage 8 discovery check](PILOT_REVIEW.md#model-discovery-has-a-separate-constraint) describes the earlier behavior and a fallback for older services.

If the source explicitly declares the bearer, use the matching qualified form.

```kim
observing type of land.dependencies:DominantTrees of earth:Location named cover
```

A model declaration and a class value have different roles. For a value test, LAND uses `semanticDistance(binding, requested, candidate)`. A matching class can contribute to more than one request, including every proved ancestor. Do not sum those overlapping memberships or interpret the hierarchy as a raster legend.

**Direct semantic comparison is directional.** The current [resolver contract](MEDIATION_PLAN.md#candidate-replay-and-resolver-boundary) calls `semanticDistance(model, request)` inside `Reasoner.resolves(request, model, context)`. A general model can be eligible for a more specific request. A WorldCover 10 value meeting the tree request does not, by itself, make a WC 10 model eligible to produce a generic tree observation. Check the actual classified values through LAND. Reversing the rule comparison would corrupt the parent relation.

For the 187 forward value matches in the original three-legend Stage 6 study, the direct matcher accepted a model for the shared class for the native request in each case. The test did not require prior discovery by the model index. The opposite model order failed in all 187 cases. A different pair did work in that order. A model for WC 10 can resolve a request for `DenseTallTrees`, even though a WC 10 value alone does not establish density and height. The independent NLCD study tested class values only. Do not rely on model selection to filter values.

Repository-backed aliases require the same stable entry IDs. A missing definition uses the installed rule. See [repository compatibility](PILOT_REVIEW.md#repository-compatibility) before adding explicit overrides.

## Coverage by request

The three native columns preserve the original Stage 6 results. A dash means no class qualifies. The final column names one tested non-match. The [executable seed](../../src/main/resources/catalogs/land_dependencies_v1.yaml) explains the meaning, evidence and counterexample for each row. The [regression table](../../src/test/resources/land-dependencies.tsv) checks every admission and every omitted code. The [NLCD results](#independent-nlcd-results) follow separately so later changes can be compared with the first transfer.

### Core cover and wetness

| Request | Direct parents | CORINE | IGBP | WC | Control |
|---|---|---|---|---|---|
| `Vegetation` | - | 141, 231, 311, 312, 313, 321, 322, 323, 333, 411, 421 | 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 | 10, 20, 30, 90, 95, 100 | CLC-334 |
| `WoodyCover` | Vegetation | 311, 312, 313, 322, 323 | 1, 2, 3, 4, 5, 6, 7, 8, 9 | 10, 20 | CLC-324 |
| `Trees` | WoodyCover | 311, 312, 313 | 1, 2, 3, 4, 5, 8, 9 | 10 | WC-20 |
| `Shrubs` | WoodyCover | 322, 323 | 6, 7 | 20 | WC-10 |
| `HerbaceousCover` | Vegetation | 231, 321, 411 | 10 | 30, 90 | WC-40 |
| `NaturalVegetation` | Vegetation | 321 | - | 20, 30, 90 | IGBP-10 |
| `ArtificialSurface` | - | 111, 112, 121, 123, 124 | 13 | 50 | CLC-133 |
| `Structures` | ArtificialSurface | 123, 124 | - | 50 | IGBP-13 |
| `SealedSurface` | ArtificialSurface | 111, 112 | 13 | - | WC-50 |
| `Cropland` | - | 211, 212, 213, 221, 222, 223 | 12 | 40 | CLC-231 |
| `ExposedMineral` | - | 331, 332 | 16 | 60 | CLC-412 |
| `SnowOrIce` | - | 335 | 15 | 70 | WC-80 |
| `SurfaceWater` | - | 512, 523 | 11, 17 | 80 | WC-90 |
| `WetGround` | - | 213, 411 | 11 | 90, 95 | CLC-421 |

### Refinements

| Request | Direct parents | CORINE | IGBP | WC | Control |
|---|---|---|---|---|---|
| `DominantTrees` | Trees | 311, 312, 313 | 1, 2, 3, 4, 5 | 10 | IGBP-8 |
| `TreesAtLeast10` | Trees | - | 1, 2, 3, 4, 5, 8, 9 | 10 | CLC-311 |
| `DenseTallTrees` | DominantTrees, TreesAtLeast10 | - | 1, 2, 3, 4, 5 | - | WC-10 |
| `BroadleavedTrees` | DominantTrees | 311 | 2, 4 | - | WC-10 |
| `ConiferTrees` | DominantTrees | 312 | 1, 3 | - | WC-10 |
| `NaturalShrubs` | NaturalVegetation, Shrubs | - | - | 20 | IGBP-6 |
| `NaturalHerbs` | NaturalVegetation, HerbaceousCover | 321 | - | 30, 90 | CLC-411 |
| `Graminoids` | HerbaceousCover | 231 | - | - | WC-30 |
| `Cryptogams` | Vegetation | - | - | 100 | CLC-333 |
| `SaltTolerantVegetation` | Vegetation | 421 | - | 95 | CLC-423 |
| `ResidentialSealing` | SealedSurface | 111, 112 | - | - | IGBP-13 |
| `CropParcels` | Cropland | 211, 212, 221, 222, 223 | - | - | WC-40 |
| `PerennialCropParcels` | CropParcels | 221, 222, 223 | - | - | CLC-211 |
| `LowVegetationMineral` | ExposedMineral | 331, 332 | 16 | 60 | CLC-333 |
| `PerennialSnowOrIce` | SnowOrIce | 335 | - | 70 | IGBP-15 |
| `PersistentWaterBody` | SurfaceWater | 512 | 17 | 80 | IGBP-11 |
| `WetHerbaceousCover` | WetGround, HerbaceousCover | 411 | - | 90 | WC-30 |
| `PermanentInundation` | SurfaceWater, WetGround | - | 11 | - | WC-90 |

### Arrangements and uses

| Request | Direct parents | CORINE | IGBP | WC | Control |
|---|---|---|---|---|---|
| `TransportNetwork` | - | 122 | - | - | CLC-124 |
| `MaterialCut` | - | 131 | - | - | CLC-332 |
| `WasteAccumulation` | - | 132 | - | - | CLC-131 |
| `ArtificialChange` | - | 133 | - | - | WC-50 |
| `WoodyChange` | - | 324, 334 | - | - | WC-10 |
| `RecreationSite` | - | 142 | - | - | CLC-141 |
| `MixedCropParcel` | - | 241 | - | - | CLC-242 |
| `AgriculturalMosaic` | - | 242 | - | - | CLC-211 |
| `FarmAndNaturalMosaic` | - | 243 | 14 | - | CLC-242 |
| `TreesAboveFarms` | - | 244 | - | - | CLC-222 |
| `Peat` | - | 412 | - | - | CLC-411 |
| `ImpoundedWater` | - | 422 | - | - | CLC-512 |
| `WaterChannel` | - | 511, 522 | - | - | WC-80 |
| `BarrierEnclosedWater` | - | 521 | - | - | CLC-523 |
| `FloodExposureCycle` | - | 213, 423 | - | 95 | IGBP-11 |
| `TidalExposureCycle` | FloodExposureCycle | 423 | - | 95 | CLC-213 |

### Independent NLCD results

The [frozen transfer](NLCD.md) found 41 matches across 16 requests. The other 32 requests had no NLCD matches. These rows include all proved ancestors. See the [transfer table](../../src/test/resources/nlcd-transfer.tsv) for distances and the [Reasoner audit](AUDIT.md) for results under the current binding.

| Request | US legacy NLCD codes |
|---|---|
| `Vegetation` | 41, 42, 43, 51, 52, 71, 72, 73, 74, 81, 90, 95 |
| `WoodyCover` | 41, 42, 43, 51, 52, 90 |
| `Trees`, `DominantTrees` | 41, 42, 43 |
| `Shrubs` | 51 |
| `HerbaceousCover` | 71, 72, 81, 95 |
| `Cryptogams` | 73, 74 |
| `ArtificialSurface`, `SealedSurface` | 24 |
| `Cropland` | 82 |
| `ExposedMineral` | 31 |
| `SnowOrIce`, `PerennialSnowOrIce` | 12 |
| `SurfaceWater` | 11 |
| `WetGround` | 90, 95 |
| `WetHerbaceousCover` | 95 |

## Reproduce the checks

Use JDK 21, the matching k.LAB snapshots and the [pinned input checkout](MEDIATION_PLAN.md#reproduction-and-limits). Run from the provider directory. The Stage 6 generator inserts the hierarchy into a three-legend ontology, so supply the archived `base.kwv` from before that change.

```powershell
$ontology = "$HOME/.klab/services/resources/workspaces/imod/review/proposals/ontology--land/20261226T143103Z--codex--land-dependency-binding-r1/base.kwv"
$lists = "../klab.configuration.v1/authorities/klab.authority.land/imod/LAND/codelists.json"
mvn "-Dtest=LandDependencyTest" "-Dland.ontology=$ontology" "-Dland.codelists=$lists" "-Dland.stage6=true" "-Dland.steps=true" test
mvn "-Dtest=*Test,LandMediationAudit" "-Dland.ontology=$ontology" "-Dland.codelists=$lists" "-Dland.stage5=true" "-Dland.stage6=true" "-Dland.requireDisjoint=true" test
```

The [test](../../src/test/java/org/integratedmodelling/klab/authority/land/LandDependencyTest.java) checks the schema-4 seed with the bundled vocabulary on an ordinary test run. The first command additionally rebuilds the Stage 5 candidate from the pinned input and exercises three independently configured selections. The second runs the suite and the native audit. The 33 reviewed replacements retain the original edition keys. Pass the original Git file as input, never a previously expanded output.

* `target/land-stage6.kwv` adds the selection and namespace to a copy of the input ontology.
* `target/land-stage6-codelists.json` adds the new list and executable definitions to the Stage 5 overlay.
* `target/land-dependency-audit/` contains `rules.tsv`, `coverage.tsv`, `reverse.tsv`, `hierarchy.tsv`, `within-catalog.tsv` and `unmet.tsv`. The latter records missing materials and exact conditions which would need further evidence. A failed transfer does not imply a failed field observation. The staged command also saves `step-1/` and `step-2/`.
* `target/land-audit/` contains the separate comparisons between native classes. The three flat classifications require distance zero to self and incompatibility for every distinct peer. The shared catalog requires positive matches to precisely its strict ancestors, plus self at zero. Incomparable requests can overlap on real patches. Unresolved directions are recorded separately.

## Testing an independent classification

Freeze the dependency YAML and the worldview before interpreting a new legend. Write the new flat catalog from its own edition and source definitions. Do the first comparison without adapting either the requests or the matcher. The [transfer audit](../../src/test/java/org/integratedmodelling/klab/authority/land/LandTransferAudit.java) accepts a local YAML catalog without adding it to the shipped seeds. Here is a smoke test with WorldCover.

```powershell
$legend = "src/main/resources/catalogs/worldcover_2021_rules_v1.yaml"
mvn "-Dtest=LandTransferAudit" "-Dland.ontology=$ontology" "-Dland.holdout=$legend" test
```

Inspect `target/land-transfer/<catalog-id>/` for the digests, unsupported source codes, peer matrix and all directed class-to-request decisions. The test checks both alias paths, upward closure and strict flat-legend separation. A source with no admitted request fails the test after the tables are written. Also examine how specific the strongest supported request is. A generic vegetation match does little to distinguish forest from scrub. Report the first result and each later revision separately. The WorldCover run only verifies the audit procedure. The [first independent US NLCD comparison](NLCD.md) covered 17 of 20 codes and identified two admitted peer directions and 21 unresolved ones. NLCD joined the local binding after that study.
