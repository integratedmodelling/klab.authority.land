# Shared LAND dependencies after the NLCD pilot

On 26 December 2026 the five-catalog test covered all 92 source entries with the original 48 requests. **239 directed matches** include broader ancestors. Every request has at least one source. The [first independent transfer](NLCD.md) and the frozen explorer view preserve the pre-revision result.

| Offered legend | Entries served | Matches before | Matches now | Distinct ordered peers refused |
| --- | ---: | ---: | ---: | ---: |
| CORINE | 44 / 44 | 89 | 89 | 1,892 / 1,892 |
| IGBP | 17 / 17 | 62 | 63 | 272 / 272 |
| WorldCover | 11 / 11 | 36 | 36 | 110 / 110 |
| US legacy NLCD | 20 / 20 | 41 | 51 | 380 / 380 |

## What a model can request

Use `type of land:LandCover` for the classification itself. Choose a shared request for the value the model needs, and keep the original classification and source identity on the data. A generic model head alone supplies no evidence about the presence of a specific class at any location. For instance, a request for `land.dependencies:SealedSurface` accepts NLCD 22 and 23. Neither value establishes a residential use, a building or a particular settlement arrangement.

| Offered value | Shared requests satisfied by that rule |
| --- | --- |
| 21, developed open space | ArtificialSurface, Vegetation, HerbaceousCover, Graminoids |
| 22, low intensity | ArtificialSurface, Vegetation, SealedSurface |
| 23, medium intensity | ArtificialSurface, Vegetation, SealedSurface |

In COMPLETE mode a flat list of co-occurring materials can supply a single material on the same patch and time window. The proof requires direct, unmarked surface components and an unbound slot. It conveys no order, rank, amount, additional layer or land use. Independent criteria still have to pass. Water and vegetation in IGBP 11 now supply Vegetation as well. A synthetic [country catalog test](../../src/test/java/org/integratedmodelling/klab/authority/land/ArealProjectionTest.java) adds a local reed specialization outside the existing catalogs. Two disjoint water-fraction bands each satisfy SurfaceWater, Graminoids, HerbaceousCover and Vegetation. Neither supplies wetland hydrology or permanence.

The [MRLC legacy legend](https://www.mrlc.gov/data/legends/national-land-cover-database-class-legend-and-description) and [class sheet](https://www.mrlc.gov/sites/default/files/NLCDclasses.pdf) give 22 and 23 positive sealed-area minima. Their compositions name ImperviousSurface, a specialization of ArtificialSurface. Class 21 permits zero sealing. The original whole-percent bands and the gaps between their endpoints remain unchanged. Of these three rules only 23 proves IGBP 13's 30% minimum.

## How peer decisions changed

The [Audit explorer](AUDIT.md) evaluates each direction independently. Every step checked all 19,600 cells across 25 ordered pairs of catalogs. All 140 self-distances stayed at zero. The dependency hierarchy retained 53 strict ancestor links, including transitive links, with no other admissions or missing ancestors. Each row accumulates the preceding changes.

| Step | Source entries served | Shared matches | Unresolved or compatible NLCD peers |
| --- | ---: | ---: | ---: |
| First rules and original matcher | 89 | 228 | 23 |
| Single-component projection | 92 | 237 | 23 |
| Sealed material on 22 and 23 | 92 | 239 | 23 |
| Required diagnostic findings | 92 | 239 | 16 |
| Planted herbaceous cover | 92 | 239 | 12 |
| Tree species versus canopy | 92 | 239 | 6 |
| Scrub form and dwarf dominance | 92 | 239 | 2 |
| Sedge and forb dominance | 92 | 239 | 0 |

Twenty-two of the 380 NLCD directions have contradictory required findings or intervals. In the other 358 directions a necessary material, configuration or diagnostic is missing from an exhaustive map definition. These are explicit directional refusals. Two maps can still describe the same physical patch, and an unobserved field measurement stays unknown.

* **Wet sites and cryptogams.** The worldview marks a small set of required patch findings with `land:diagnosticFinding`. The two wet-regime alternatives cannot be supplied by woody cover alone. A possible positive branch prevents a default absence. Lichen and moss remain independent findings. Neither entails the other, and they may coexist. No dry-site or absence observation is generated.
* **Pasture and hay.** 81 requires deliberately planted herbaceous cover and agricultural use. Lawn grass, grazing, a wet herb layer or a broad herb class cannot prove planting. Legume or grass purpose and share of the vegetation remain incompletely represented.
* **Forest.** 41 and 42 require a strict species majority above 75% and presence in the corresponding crowns. Each species is counted once in a common census and assigned to at most one retention group. The opposite share must therefore be below 25%. Unassigned species remain in the denominator. The two 75% crown caps on 43 are retained. The joint legend also reserves decisive species majorities for 41 or 42. A stand with four deciduous species out of five and half of crown area deciduous illustrates this local convention. Without a species census the crown measurement cannot decide the allocation.
* **Scrub.** Shrubs are one form of scrub vegetation. Young or environmentally stunted trees of scrub form are possible too. A short understory in a tall forest cannot supply the dominant scrub component. The regional dwarf-shrub formation takes precedence over general scrub in the joint legend. The 20 cm bound applies to 51. Class 52 has no invented 20 cm floor.
* **Herbaceous cover.** The joint legend similarly reserves sedge and forb dominance for 72. Incidental sedges or forbs remain possible in 71. Grazing is optional. No wet regime follows. Both regional priority conventions narrow general classes when used outside a 20-code legend. Scope 51, 72, 73 and 74 to Alaska. Separate regional editions can remove the allocation exclusions where the specific competitors do not exist.

## Interoperability trade-offs

All previously satisfied shared requests survive. Seven directed IGBP forest admissions to NLCD disappear. IGBP 1 and 2 no longer supply 42, 3 and 4 no longer supply 41, and 5 no longer supplies any of 41–43. Canopy evidence alone cannot prove species counts. CLC 321 no longer supplies 72 without a sedge and forb finding. The broad tree and herb requests continue to work across these classifications. No admission among the first three native legends was lost.

## Run the checks

Set `$imod` to the worldview root. Set `$lists` to a captured LAND codelists file with all five namespaces. Omit the repository property to measure only bundled rules.

```powershell
mvn "-Dtest=LandPilotAudit,LandMembershipAudit,LandTransferAudit,NlcdTransferAudit,NlcdTest,ArealProjectionTest" `
    "-Dland.ontology=$imod/src/land.kwv" "-Dland.pilot.strict=true" `
    "-Dland.holdout=src/main/resources/catalogs/nlcd_us_rules_v1.yaml" `
    "-Dland.pilot.repository=$lists" test
```

[LandPilotAudit](../../src/test/java/org/integratedmodelling/klab/authority/land/LandPilotAudit.java) uses the Audit API and exports the decision grid, missing ancestors, peer issues and coverage to `target/land-pilot/classpath`. Strict mode fails on uncovered sources, unused requests, peer issues or inconsistent hierarchy decisions. For experiments without repository overrides, `-Dland.pilot.steps=classpath,dir1,dir2` accepts independent folders containing replacement NLCD or dependency YAML with their ordinary filenames. Variant catalog IDs stay local to the test. For a new national legend use [LandTransferAudit](../../src/test/java/org/integratedmodelling/klab/authority/land/LandTransferAudit.java) with its YAML as `land.holdout` before including that legend in the binding.

### Model discovery has a separate constraint

**Stage 9 update.** The new Services candidate supports [direct shared requests](DEPENDENCIES.md#binding-and-use) against a general classification with a final value mapping. The following measurements and explicit lookup example refer to the Stage 8 service build.

For a producer such as CORINE accounting, keep both sides of the model lookup on the same form of the classification observable. The tested producer uses the following form.

```kim
as type of land:LandCover named corine_accounting
```

A consumer that asks for that classification can declare the following dependency.

```kim
observing type of land:LandCover named cover
```

Apply the shared request to each offered class value through LAND. In the provider API the order is `semanticDistance(binding, requested, candidate)`. A matching class satisfies a request at a nonnegative distance. A negative result can be incompatible or unknown. Check the returned status. For example, the CORINE 311 value supplies Trees at distance 5 and DominantTrees at distance 4. A single cell can meet both requests.

The [example model](../../src/test/resources/land-membership.kim) performs a one-row lookup after retrieving the broad classification. The first column tests class membership. The result is a separate shared classification. Keep the original layer for source codes and provenance.

```kim
private model type of land.dependencies:Trees named shared_cover
    observing type of land:LandCover named cover
    lookup (cover, ?) into
    ===
        land.dependencies:Trees | land.dependencies:Trees
    ===;
```

A matching value produces Trees. Unmatched and missing values have no output. This supports a positive mask. Never infer absence from a failed lookup. Use independent lookups when several overlapping requests matter. A single first-match table would lose valid memberships.

[LandMembershipAudit](../../src/test/java/org/integratedmodelling/klab/authority/land/LandMembershipAudit.java) parses and adapts this model for each shared request, then runs the compiled Runtime table with a test service that forwards concept membership to the LAND provider. All 4,416 source/request pairs agreed with the distance grid, including 239 positive results. This checks the table and its call order. It does not execute the derived model on a running Runtime.

At the tested Services revision two separate checks matter.

1. **Finding a model.** The index looks up the core of the requested observable and its resolution heads before comparing a candidate's semantic distance. For a `type of` expression it keeps the classified identity in the lookup key. The unqualified root expression was neither abstract nor generic in the resulting observable metadata. The 154 root, native and shared forms resolved to 154 distinct keys. Within that set each key retrieved only itself. A bare and a location-qualified expression also had different keys.
2. **Matching that model.** A generic classification model passed the direct semantic matcher for all 140 specialized requests with the same location context. The reverse passed zero times. Of the 239 positive native-to-shared class memberships, a shared model passed for the native request in all 239 cases. A native model passed for the shared request in only one of those cases, NLCD 12 and PerennialSnowOrIce. The model matcher asks whether the model's declared type can accommodate the requested class. For example, `Reasoner.is(311, Trees)` succeeds for values. A model offering Trees can match a 311 request after bypassing the index, while a model offering 311 fails the Trees request.

The isolated Reasoner also loaded 181 k.IM models without warnings or errors. Across 702 producer/dependency comparisons, the mapped observables gave the same decisions as the corresponding direct probes. Against the actual CORINE model 13 of 26 requests passed semantic matching alone. Only the bare `type of land:LandCover` request also passed the index check. The 12 bare specializations passed semantic matching alone. Adding `of earth:Location` to just the request made all 13 location-qualified versions fail. These probes test the lookup keys used by Resources and the Reasoner matcher separately. They do not execute a database query against a running Resources service.

Widening index selection alone would therefore be insufficient. For now, keep both declarations of the general observable aligned, and filter values explicitly. Use a specialized observable directly when a producer publishes that same specialization.

The relevant code in `klab-services` is `ReasonerService.computeResolving`, `ObservableKbox.getTypeIds`, `DocumentObservableKbox.getTypeIds` and `ModelKbox.observableQuery`. The two indexes both use `Reasoner.resolving(core)`. A host change should test a shared candidate key for classifications rooted at the same authority, retain explicit context and generation constraints, and check individual values before accepting them. A broad source map cannot guarantee every pixel meets the requested class.

### CORINE accounting integration

The `imp.data.land.eu` project supplies the model `data.land.eu.corine` / `corine_accounting`. It combines the 2000, 2006, 2012 and 2018 accounting layers and classifies them through the current `imod.corine.latest` mapping on `im.resources-main`. Its standard `imp.data.land.eu.testsuite` uses a small Lyon window in 2018 and checks context creation, observation viability, at least 95% resolved coverage and context membership. The installed Runtime passed all four assertions. Its histogram-based `+data` inspection did not establish the presence of categorical values. A resolved footprint alone does not establish a correct code at any given pixel.

For an independent data check, run the following command after the strict audit with a captured repository document. The [resource check](../../tools/check-corine-accounting.py) requires a JDK, Python with `javaproperties`, the installed worldview reader and an authorized engine certificate. Specify `--reader` for another installation of the k.LAB reader.

```powershell
python tools/check-corine-accounting.py /path/to/imp.data.land.eu $lists
```

The check reads the real annotation, validates the legend root, verifies both the official codes and the 44 alternative grid keys, and checks legend freshness again after downloading small WCS subsets. All 13,499 sampled cells across the four layers had mapped keys with at least one shared match. In 2018, 487 of the 2,914 cells were class 111. Its accepted requests were ArtificialSurface, SealedSurface and ResidentialSealing. These are overlapping descriptions of the same pixels.

The 2006 coverage uses EPSG:3035 and the smallest enclosing metre-aligned box of the four transformed corners. The other three use EPSG:4326. Do not compare counts as equal areas. The 2006 resource's advertised time boundaries are January 2005 and January 2008. The 2000 layer ends in January 2006 and the next layer starts in January 2012. Verify temporal selection around the overlap and gap before using intervening years. No remote resource was changed.

## Repository compatibility

The [LAND codelists](https://github.com/integratedmodelling/klab.configuration.v1/blob/main/authorities/klab.authority.land/imod/LAND/codelists.json) carry source identities. An optional definition overrides the installed provider's rule. In the [published compatibility revision](https://github.com/integratedmodelling/klab.configuration.v1/commit/7f0bc9e76457e2f8e3eb3a48e0d9a9b8dcba8941) the two new lists supply aliases only. Old three-catalog selections reject explicit override maps for unselected catalogs. Thirty-three obsolete copies of earlier provider defaults are omitted so each installed provider can supply its own rule. The 39 unchanged overrides, existing aliases, example list and harmonized profile documents are preserved. Future repository edits should check older active selections before adding new override maps.

The revised results require the matching LAND component and `imod` vocabulary. A repository update alone cannot install either or change an already accepted Reasoner generation. Check the accepted catalog list and compare the accepted and repository views after revalidation.
