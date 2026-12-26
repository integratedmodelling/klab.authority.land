# US NLCD against the frozen LAND dependencies

**First independent transfer · 26 December 2026**

The [flat NLCD catalog](../../src/main/resources/catalogs/nlcd_us_rules_v1.yaml) has 20 executable interpretations. The frozen hierarchy subsumes 17 at one or more levels. **The draft fails strict classification self-consistency.** A known result in the [regression table](../../src/test/resources/nlcd-transfer.tsv) is an observation, never a crosswalk or permission to serve a peer.

## Current binding

The local [`imod` LAND binding](README.md#connect-a-worldview) now selects `nlcd_us_rules_v1` under `land.nlcd.us`, alongside CORINE, IGBP, WorldCover and the shared `land.dependencies` hierarchy. For example, code 11 (`land.nlcd.us:OpenWater`) satisfied `land.dependencies:SurfaceWater` at distance 1 in the transfer study. It supplied no proof of persistent water. Repository-backed model aliases require the corresponding published codelists.

After Reasoner accepts the binding, open [Authorities → LAND → Audit](AUDIT.md) and choose **Accepted binding**. Offer NLCD and request LAND dependencies to check current coverage. Use **Self-consistency** for peer failures. The results below preserve the first independent interpretation and the frozen Stage 6 requests, before NLCD joined the binding.

## Scope and method

This is the US **legacy** reference legend, using the [MRLC class descriptions](https://www.mrlc.gov/data/legends/national-land-cover-database-class-legend-and-description) and [companion definition sheet](https://www.mrlc.gov/sites/default/files/NLCDclasses.pdf) as read on 26 December 2026. The 16 shared codes and four Alaska additions follow the [USGS product comparison, page 4](https://pubs.usgs.gov/fs/2025/3001/fs20253001.pdf#page=4). The source version identifies a legend. It does not assert that every code occurs in every raster. Select a geographic subset before use. The 1992 classification, Annual NLCD, separate island and territorial products, change, confidence, canopy and imperviousness layers are outside this review.

A separate author received the source legend, existing vocabulary and measurement support names, with instructions to avoid the target hierarchy, other classifications and trial comparisons. A separate reader checked the source distinctions. The first file was pinned before inspecting results. No response to a failed test was fed back into a definition. All entries retain a distinct source identity, a verified code, a draft interpretation and local notes. No numeric code, geography or classification-specific discriminator participates in semantic comparison.

The reference was [Stage 6](DEPENDENCIES.md) with its proposed `imod` binding. The original harness registered NLCD on a private authority alongside the 48 requests. It used `LAND`, `LULC`, `RULES` and `COMPLETE` with the native measurement policy. Here and below a direction goes from the offered **class value** to the requested class. The call is `semanticDistance(binding, requested, candidate)`. This tests values, without inferring model selection or raster accuracy.

## Results

| Source subset | Covered | Accepted directions | Incompatible | Unresolved | Requests served |
|---|---:|---:|---:|---:|---:|
| CONUS | 13/16 | 32 | 685 | 51 | 14/48 |
| Alaska additions alone | 4/4 | 9 | 174 | 9 | 5/48 |
| Full legend | 17/20 | 41 | 859 | 60 | 16/48 |

All 960 forward decisions include the full ancestor chain where applicable. There are 40 strict refinements and one equivalence. The latter is 12 and `PerennialSnowOrIce`. The usual extent of ice or snow is advisory, so a zero semantic cost does not merge these source identities. Of 960 reverse decisions only that equivalence succeeds, 926 are incompatible and 33 remain unresolved. The 41 forward admissions comprise 34 core and seven refinement matches. No specialized third-batch request is supplied. The 32 unserved requests include requirements outside the scope of this legend.

Four source codes reach a leaf, meaning a request without children. These are 12 for PerennialSnowOrIce, 95 for WetHerbaceousCover, and 73 and 74 for Cryptogams. The other 13 covered codes reach broader requests only. A leaf need not represent a narrow ecological class. The hierarchy has 31 leaves and NLCD serves three of them.

### What the rules actually represent

Each row lists the most specific proved requests. The [observed results](../../src/test/resources/nlcd-transfer.tsv) include their ancestors and distances. A dash means no admission. The last column describes the translation and its limitations. The YAML records participant, unit, reference window and source evidence for each rule.

| Code | Source interpretation | Strongest requests | Translation and limit |
|---|---|---|---|
| 11 | Open water | SurfaceWater | Dominant water. A usual limit on vegetation and soil is only partly testable. No permanence, salinity or flow. |
| 12 | Persistent ice or snow | PerennialSnowOrIce | Persistence is required. An extent above a quarter of the patch is advisory. |
| 21 | Developed open space | — | Construction and grass, below 20% sealed. Neither grass predominance nor recreation is inferred from area alone. |
| 22 | Low development | — | Construction and vegetation, 20–49% sealed. |
| 23 | Medium development | — | Same two materials, 50–79% sealed. |
| 24 | High development | SealedSurface | Dominant sealing, 80–100%. The population or workplace density remains untested. |
| 31 | Barren | ExposedMineral | Dominant exposed material, including extraction sites. Below 15% vegetation is typical. |
| 41 | Deciduous forest | DominantTrees | Deciduous presence is necessary. A crown share cannot measure the proportion of species or synchrony of leaf fall. |
| 42 | Evergreen forest | DominantTrees | Evergreen presence is necessary. No species census or year-round foliage test. |
| 43 | Mixed forest | DominantTrees | Each of the two shares of tree cover is at most 75%. Exactly 75% qualifies. |
| 52 | Scrub | WoodyCover | Dominant woody cover with shrub or tree height below 5 m. Young or stunted trees qualify. In a mixture the measured layer may differ from the dominant one. |
| 71 | Grassland or herb layer | HerbaceousCover | Herb dominance. Grazing appears only as a nonbinding example. Intensive tillage cannot be excluded precisely. |
| 81 | Planted forage, hay or seed | HerbaceousCover | Herb cover and agricultural use. Purpose, planting history and usual perennial cycle are unresolved. |
| 82 | Cultivated crops | Cropland | Agricultural use and crop allocation admit woody crops and freshly tilled fields, but also rotational fallow. No parcel inference. |
| 90 | Woody wetland | WoodyCover, WetGround | Woody presence and a wet regime. The vegetation-relative 20% test is unavailable. |
| 95 | Emergent wetland | WetHerbaceousCover | Wetland herbs and a wet regime. The life cycle and vegetation-relative 80% test are unresolved. |
| 51 · AK | Dwarf scrub | Shrubs | Dominant dwarf shrubs strictly below 0.20 m. |
| 72 · AK | Sedges and forbs | HerbaceousCover | Herb dominance and positive herb area. The combined functional group is unavailable. The rule cannot establish wet ground. |
| 73 · AK | Lichens | Cryptogams | Dominant cryptogams with diagnostic lichen cover. Growth form and within-group dominance remain untested. |
| 74 · AK | Moss | Cryptogams | Dominant cryptogams with diagnostic moss cover. The same within-group limitation applies. |

**Measurement controls.** Use the pixel footprint for impervious area. The four bands partition every whole percent from 0 to 100. At 49.5% and 79.5% the printed intervals leave gaps. No rounding convention was assumed. The forest height of 5 m is typical. The forest species threshold above 75% in 41/42 differs from the canopy denominator in 43. None of these definitions supports a switch from leaf retention to leaf form. Shares of vegetation in the forest, scrub, grass, crop, cryptogam and wetland descriptions do not establish corresponding shares of total patch area.

**Hydrology.** The current rules recognize recurrent flooding or waterlogging. A site with intermittent saturation alone can meet the source wording without meeting either available test. Thus the wetland admissions apply to the represented subset. A native label alone need not warrant the stronger hydrologic interpretation. Conversely, woody or herb presence alone is too weak to establish a native wetland class. These are limitations in applying these rules to observations.

### Missing and potentially misleading matches

The three unsupported codes all require two unranked surface components. [Complete coverage](../../src/main/java/org/integratedmodelling/klab/authority/land/PatternComparison.java) can reject a missing component across different list sizes. It leaves a present component unproved when the target has a different number of slots. Consequently **21–23 to ArtificialSurface and Vegetation** are all unresolved. The same applies to 21 for HerbaceousCover and Graminoids. This accounts for eight clear missed component matches. Keeping just the artificial component would discard source evidence.

Two further cases have a different cause. For 22 and 23 the lower bounds guarantee some sealing, yet the declared component is the broader ArtificialSurface. The frozen comparison reports a missing ImperviousSurface for SealedSurface. For 21 a ceiling alone establishes no positive minimum. Do not infer buildings, residential use, or a particular purpose from these bands. A future general fix should test single-material presence in a flat unranked list separately from implications of strictly positive measured area. It must preserve ordered, nested, ranked and participant-bound structures.

The 41 admissions were reviewed at the level of the translated rules. Salient controls hold. No forest supplies crown density, broadleaf form or conifers. Open water does not establish a persistent water body. Barren does not establish at most 10% vegetation. Pasture does not establish cropland. The main risks of overstatement are the hydrology proxies, the crop-allocation shortcut and the inability to identify species or diagnostic groups. The results are **not** a pixel-level accuracy estimate.

## Strict self-consistency

All 20 diagonal distances are zero. Among the 380 ordered distinct pairs there are 357 refusals at −1, 21 unresolved cases and two admissions. Of the 357 refusals, only 12 prove a contradiction, all between developed bands. The remaining 345 rely on missing required coverage. An unresolved score can also carry −1, so status must be tested. For the 16 CONUS codes alone, 224 of 240 directions are incompatible and 16 unresolved. There are no CONUS peer admissions.

| Peer outcome | Offered → requested | Interpretation |
|---|---|---|
| Accepted at 3 | 51 → 52 | The narrower height bound meets the broader test. The description of 52 supplies no 20 cm floor. |
| Accepted at 1 | 72 → 71 | The sedge and forb proxy proves herb dominance. Management and floristic distinctions are absent. |
| Unresolved, 6 | All ordered distinct pairs among 41, 42, 43 | Species shares and crown shares cannot substitute for each other. Both species groups can be present. |
| Unresolved, 3 | 41, 42, 43 → 52 | Typical tree height cannot refute a mandatory low-height finding. |
| Unresolved, 5 | 41, 42, 43, 51, 52 → 90 | A woody layer leaves the wet regime open. |
| Unresolved, 4 | 21, 71, 72, 95 → 81 | Grass or herb evidence cannot settle agricultural purpose. |
| Unresolved, 1 | 71 → 72 | Dominance alone leaves the separate positive area test unproved. |
| Unresolved, 2 | 73 ↔ 74 | Both diagnostic components may occur in one patch. |

These 23 directions remain open for review. Models that require mutually exclusive class assignments need further evidence. A missing quantitative observation, a new herb subgroup or a source allocation convention needs its own justification. A code-based veto would conceal the overlap.

Two evidence controls illustrate the risk. Given the required composition, a 50/50 mixed canopy meets the executable tests of 41, 42 and 43 simultaneously. A cryptogam patch where both diagnostic findings are true satisfies both 73 and 74. These examples expose missing criteria even where neither code entails the other.

## Reproduce

Set `$imod` to the worldview project root. The [replay](../../src/test/java/org/integratedmodelling/klab/authority/land/NlcdTransferAudit.java) checks the digest of the archived Stage 6 `candidate.kwv`. The current five-catalog ontology has a different binding, and the bundled prototype vocabulary lacks the live agricultural-use hierarchy. A normal test run includes [source and measurement controls](../../src/test/java/org/integratedmodelling/klab/authority/land/NlcdTest.java). The replay also checks all admissions, known peer gaps, distances, source IDs versus typed rules and ancestor closure.

```powershell
$binding = Join-Path $imod 'review/proposals/ontology--land/20261226T143103Z--codex--land-dependency-binding-r1/candidate.kwv'
$legend = 'src/main/resources/catalogs/nlcd_us_rules_v1.yaml'
mvn "-Dtest=NlcdTest,NlcdTransferAudit" "-Dland.ontology=$binding" test
mvn "-Dtest=LandTransferAudit" "-Dland.ontology=$binding" "-Dland.holdout=$legend" test
```

The local verification used an isolated offline Maven cache because timestamped snapshot metadata in the shared cache selected a missing k.LAB POM. On this workstation, while the cache is retained, add `-o "-Dmaven.repo.local=$PWD/target/nlcd/m2"` to both Maven commands. The private cache is build output and is not required on machines with the matching k.LAB dependencies installed.

The first command checks reproducibility and writes `target/nlcd-transfer/`. The second runs the [strict gate](../../src/test/java/org/integratedmodelling/klab/authority/land/LandTransferAudit.java). It **fails** on the 23 peer gaps and three uncovered codes after writing `target/land-transfer/nlcd_us_rules_v1/`. Review both status and distance. The original transfer experiment left published codelists, provider registration, the active ontology and production models unchanged.
