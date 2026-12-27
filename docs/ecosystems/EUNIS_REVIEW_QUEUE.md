# EUNIS terrestrial evidence review

## Stage 14 follow-up

The [source notes for the 70 open directions](../../src/main/webui/eunis-evidence.json) give the diagnostic question, source location and decision rationale for each pair. The key is offered code followed by requested code. The explorer reads the actual result from the selected revision. The source accounts are the [June 2021 factsheets](https://files.ibot.cas.cz/cevs/downloads/floraveg/Habitat-factsheets-EUNIS-habitats-2021-06-01.pdf) and the [June EUNIS expert system](https://zenodo.org/records/4812736). ESy references identify lines of the plot key. The EEA release determines the class inventory and edition.

| Pass | New explicit conflicts in the review | Remaining unknown | Contradictory directions among all 270 classes |
| --- | --- | ---: | ---: |
| Stage 13 baseline | Six recorded at Stage 11 | 70 | 58 |
| Rock and scree | U22 → U23, U26 → U27, U36 → U37 | 67 | 136 |
| Region, structure and substrate | T23 → T22, V42 → V63 | 65 | 176 |
| Principal woody species | T1G → T12, T3G → T3F, T33, T37, T38 and T3A → T3D | 59 | 188 |
| Species and family implications | No further change in the queue | 59 | 192 |

Regional belts avoid a fixed altitude threshold. T22 excludes actual Macaronesian occurrence. V63 describes a tree row as distinct from a hedge, without assuming that every clipped hedge is low. U25 now requires boreal or Arctic conditions and S71 records thin soils. Both positive refinements leave the ambiguous comparisons open.

Italian alder and Scots pine dominance share a lexical root. Scots pine dominance also establishes a pine formation and a leading species in the pine family. A leading species can coexist with other trees. Dark taiga can include Siberian pine and subordinate Scots pine. A cedar forest can include junipers. No rule uses family cover to break a tie.

All four passes retained 3,880 source-to-dependency matches, 151 served requests, 118 served by several inventories, 887 cross-inventory evidence matches and zero unrelated native admissions or within-inventory evidence containments. The five LAND catalogs retained the same 19,600 decisions and coverage table. Each new decision changed from unknown to explicit contradiction. The 59 open cases are a selected subset of 72,438 unresolved terrestrial directions.

For the next review, R55 and R56 have opposite diagnostic group comparisons in the plot key. R34 and R37 contrast rooting-soil fertility. Each pair already uses positive members of one classifier axis. Adding a denied sibling in the same attribution conflicts with the single-value axis check. Preserve the underlying measurements and compare them at a common scale before using these distinctions. Regional affinity alone cannot prove geographic exclusion, and co-occurring species do not establish which dominates a plot.

## Stage 11 record

The first projection of the 270 EUNIS terrestrial classes produced 114 directed containments. Stage 10 reduced these to 76 across 37 target classes. Stage 11 revised 53 definitions in the [terrestrial table](../../src/main/resources/ecosystems/eunis2021.tsv). Each of the 76 original signals appears below. The first column identifies the class being requested. The second identifies the classes whose recorded evidence used to satisfy that request.

At Stage 11 six of those 76 comparisons had a direct conflict. R41 excludes the dwarf willow dominance required by S21. S27 excludes the mountain pine dominance of S26. Q25 rules out the calcareous conditions of Q44. Q42 excludes the carbonate deposition of Q46. U33 excludes the high mountain setting of U32. V53 excludes vineyards such as V54. In the other 70 cases the candidate lacked a necessary diagnosis. Missing evidence leaves native membership unknown, even when both classes have the same shared dependencies.

The broadest rule revisions had two effects outside these comparisons.

* R1B supplies seasonal drought, R1S low stature, T22 humid conditions and T3D rocky substrate. The seasonal drought request now has evidence in both GET and EUNIS.
* R56 no longer establishes mountain terrain because Arctic lowlands qualify. T22 includes thickets and retains the forest-or-thicket request. Its four forest-only matches, including the broadleaved, evergreen and terrestrial specializations, were unsupported.

## Scope of interpretation

The [pinned inventory](../../src/main/resources/reference/eunis2021-terrestrial-level3.json) supplies source codes, labels, levels and workbook rows. The [November 2021 workbook](https://sdi.eea.europa.eu/datashare/s/mqtf8t3acx9RECQ/download) returned HTTP 503 during this review. Page references below refer to the June accounts and ESy references use the [June text file](https://zenodo.org/records/4812736/files/EUNIS-ESy-2021-06-01.txt). The ESy vegetation plot key can clarify floristic intent. A habitat observation on a landscape patch may lack the cover measurements or geographic coordinates required to run that key. The rules preserve these distinctions as qualitative evidence when supported. Review Q13, U2A and V61 against the full release text when available.

## Grasslands and shrublands

The [EEA release](https://doi.org/10.2909/bfe4c237-e378-4a83-ab21-b3807f96c2e2) controls codes and names through the pinned terrestrial inventory. The workbook row in parentheses belongs to sheet R or S. This pass used the [June 2021 factsheets](https://files.ibot.cas.cz/cevs/downloads/floraveg/Habitat-factsheets-EUNIS-habitats-2021-06-01.pdf) by PDF page and the [expert system for plots](https://zenodo.org/records/4812736) by one-based line in EUNIS-ESy-2021-06-01.txt. The full November workbook text was unavailable. These are local interpretations. Plot keys refine the broad habitat descriptions, but plot cover thresholds and numeric coordinate windows do not transfer to arbitrary landscape units.

| Broader code (row) | Peer(s) | Evidence and limits |
| --- | --- | --- |
| R14 (14) | R18 | pp. 138, 153, lines 42567, 42579. The Italian Peninsula and Sicily share a regional flora. Rocky limestone alone extends into western Europe. Use biogeographic affinity, preserving the peninsula and island scope of the account. The plot key uses Italy as a country filter. |
| R16 (16) | R14, R18 | pp. 138, 146, 153, lines 42567, 42573, 42579. Thin, infertile soil over either calcareous or siliceous rock in central or southeastern Europe. R18 shares thin, infertile soil but describes a western flora. The geographic affinities can overlap. |
| R1B (90) | R1C | pp. 163, 166, lines 42588, 42591, 42594. Prolonged summer drought is explicit for R1B. Both have drought-adapted vegetation. R1C describes a very dry transition to semi-desert without establishing the timing of the deficit. Keep the rocky and sodic variants of R1B. The plot system also compares different diagnostic floras. |
| R1R (302) | R17, R19, R1B–R1H, R1J, R1K, R1N, R1P, R1T, V34 | pp. 149, 160, 175, 194, 197, 202, 208, line 42657. Small annuals and poor soils characterize R1R. The release includes neutral soils and the account reaches continental localities. Keep annual presence distinct from annual dominance. Represent poor soils also in R17, R1A, R1P and R1T. R1P has variable annual abundance. Western Iberian R1N requires thin soil over siliceous or ultramafic bedrock. |
| R1S (310) | R17 | pp. 149, 205, line 42660. Low swards with a western or central European affinity distinguish this account. Metal-rich ground includes both natural sites and spoil. The Balkan account extends to Euboea and Cyprus. |
| R34 (384) | R31–R33, R35–R37 | pp. 229, 232, 235, line 42693. Moderate or high fertility also applies to R35 and R36. R34 has a submediterranean setting. Avoid requiring a single management or flood regime. |
| R41 (409) | S21 | pp. 240, 293, lines 42705, 42708, 42783. Both branches of R41 explicitly reject the same dwarf willow dominance test used by S21. Preserve herbs or cryptogams as alternatives in R41. A few willows or mosses may occur in either community. |
| R44 (515) | R1A, R45 | pp. 160, 249, 252, lines 42723, 42726. Preserve Arctic or high mountain alternatives. The account documents upper mountain belts and the release name retains the Arctic branch. R45 includes lower secondary pasture. R44 and R45 use distinct specialist groups, so overlap at altitude remains plausible. |
| R55 (605) | R31, R56 | pp. 223, 265, 267, lines 42753, 42756. The key compares cover of lowland and mountain floras in opposite directions. The lowland flora extends upslope on nutrient-rich ground. R56 has fertile sites including Arctic lowlands, so use montane or Arctic sites and allow moderate or high fertility. Avoid mandatory floodplains, forest edges or artificial elevation cutoffs. |
| R72 (767) | R71, R73 | pp. 283–285. The release includes hemiboreal as well as boreal mosaics. Management and tree composition vary. No plot-level definition establishes a universal canopy threshold. |
| S27 (138) | S26 | pp. 307, 310, lines 42798, 42801. Both occur on mineral soils. S26 tests mountain pine dominance. S27 excludes that dominance while permitting Scots pine or Norway spruce. The plot system has no S27 rule for this growth form. Incidental mountain pine does not trigger the exclusion. |
| S31 (140) | S23 | pp. 299, 311, lines 42789, 42804. Retain nutrient-poor temperate or submediterranean common juniper scrub. Both accounts include mountain settings, with finer taxonomic distinctions in the key. |
| S43 (324) | S76 | pp. 339–340, 390, lines 23374, 25951, 42834, 42894. Thin soil is explicit in the island heath account. The key uses low heath species versus summit specialists. Tenerife and La Palma have their own Canarian affinity. No uniform elevation, absolute volcanic exclusion or single ericoid species follows. |
| S52 (488) | S71 | pp. 343, 374, lines 23639, 25913, 26222, 42840. Thin rocky ground is shared. The account describes mixed foliage in the submediterranean zone. The maquis branch accepts woody associates from the deciduous shrub or thermophilous woodland groups. The key has a separate common box dominance route. Retain that alternative without requiring both foliage types to predominate. |
| S67 (617) | S68 | pp. 368, 371, lines 42873, 42876. Both have Aralo-Caspian affinity. The zonal scrub grows on loam including sandy loam. Dune scrub includes drifting and stabilized sands. The key also compares specialist groups. |
| S82 (747) | S81 | pp. 392, 395, lines 42897, 42900. Madeira has arid lowland scrub. Canarian scrub also reaches moister foothills. The plot key compares regional species groups, so use the two island affinities independently of aridity. |

The two explicit negatives operate at the level of dominance. Other differences indicate missing evidence for a directed projection. They cannot establish universal ecological disjointness.

Adding poor soils to related dry swards in isolation created four new R1N comparisons. The Iberian affinity, shallow soil and alternative substrate evidence on page 194 resolve them. Mere presence of mountain pine or dwarf willow does not establish dominance.

## Dunes and peatlands

| Broader row | Compared with | Decision and evidence |
| --- | --- | --- |
| N1A | N18, N19 | Pages 39, 41 and 43 and ESy 42443–42450 distinguish substantial scrub cover from heath dominance. ESy assesses more than 25% cover from its shrubs group, with additional tree limits. The groups at lines 20369, 20378 and 25197 intersect. ScrubLayer records the structural evidence without excluding heath species, setting a minimum height or limiting the site to dry sand. |
| Q13 | Q11, Q12 | The pinned wetland row 77 specifies percolation through the peat. Keep this process separate from rain supply and from raised or blanket morphology. The June account has no Q13 section. |
| Q24 | Q22 | Pages 90 and 96 distinguish diffuse spring seepage from general acid groundwater supply. Q22 also occurs near springs. The Q24 rule needs the mode of delivery without requiring a distinct spring outlet at the patch. |
| Q25 | Q44 | Pages 98 and 113 and wetland row 153 distinguish a non-calcareous quaking mat from a carbonate-rich site. Deny Calcareous explicitly. Nearby acid water leaves the detailed chemistry of the rooting medium open. |
| Q42 | Q41, Q43, Q46 | Pages 104, 107, 110 and 118 distinguish active carbonate deposition from base supply. Q42 explicitly lacks precipitation of carbonate. Q46 has active travertine deposition. Q41 often shows deposition and Q43 leaves this open. Moss assemblages support the distinction at ESy 42527–42528. Species richness alone is insufficient. |

## Woodland

| Broader row | Compared with | Decision and evidence |
| --- | --- | --- |
| T12 | T1G | Pages 410 and 452 and ESy 42917–42918 identify black or grey alder, with ash-rich variants. Italian alder has its own account. Use alternative canopy constituents to include upland and riparian sites. |
| T19 | T1A | Pages 430 and 433 distinguish the temperate and submediterranean transition from the Mediterranean category. Winter cold helps diagnose the transition. A single temperature or elevation threshold would miss local variants. |
| T22 | T23 | Pages 463 and 466 and ESy 42980–42981 distinguish European relict laurel stands from Macaronesian laurisilva. Iberian, Sardinian, southern Italian and Sicilian refugia include very humid oceanic situations. Retain the explicitly supported thicket alternative. Mainland in this source also covers Mediterranean islands. |
| T36 | T37, T39 | Pages 499, 503 and 509 support temperate or submediterranean affinity. T37 can share both dominant pines. The climatic transition carries information independent of species identity. |
| T3D | T33, T37, T38, T3A | Page 521 and ESy 43043–43044 distinguish the cypress family across forests and tall scrub. The account explicitly describes dry rocky sites. Canopy openness and base richness vary. |
| T3F | T3G | Pages 526 and 529 and ESy 20363–20367, 43049–43053 distinguish spruce, fir and Siberian pine from Scots pine dominance. Scots pine can occur in T3F. Do not require canopy closure, a fixed herb layer or a pine exclusion. |

## Screes and rock faces

| Broader row | Compared with | Decision and evidence |
| --- | --- | --- |
| U23, U27 | U22, U26 respectively | Pages 553, 555, 562 and 564 and ESy 43106–43107 and 43118–43119 support the relative lower elevation belts. Warm slopes and foothills qualify. No universal altitude or rock chemistry threshold is appropriate. |
| U33, U37 | U32, U36 respectively | Pages 574, 576, 583 and 586 distinguish the same lower belts on cliff faces. Only U33 explicitly excludes high mountain faces in its text. Apply this denial there. |
| U2A | U25–U29 | Row 104, the page 571 heading and first sentence, and ESy 43127–43128 agree on Crimean base-rich scree. The plot query combines scree groups and a regional extent. The following cliff text contradicts the assignment to U2 and is set aside. CrimeanAffinity is peninsular biogeography. No administrative boundary, coastal-only or cliff criterion follows. |

## Managed and disturbed ground

| Broader row | Compared with | Decision and evidence |
| --- | --- | --- |
| V37 | V32, V34, V35 | Pages 632, 637, 639, 642 and ESy 43202–43218 give separate groups for annual ruderal vegetation, enriched Mediterranean grassland and trampled stands. The V37 formula uses the annual herb assemblage group beginning at 35155. The older internal group numbers differ from the release codes. Require a characteristic ruderal flora. Site use, recent disturbance, trampling and enrichment alone cannot identify the class. |
| V52 | V51 | Page 653 identifies leaf or shoot harvest. An osier bed and a tea plantation share this use of selected plant organs. Whole shrub harvesting is separately classified. |
| V53 | V51, V52, V54 | Page 654 and row 69 support fruit production or ornamental cultivation with explicit exclusion of vineyards. Keep dwarf trees, espaliers and climbers eligible. |
| V61 | V62 | Pages 656–657 and release rows 76 and 82 support a deciduous versus evergreen distinction. The release governs fruit and nut scope while the June V61 text also mentions flowers. ESy lacks V6 plot definitions. Recheck the orchard boundary when the workbook is accessible. |
| V63 | V42 | Pages 649 and 658 require species capable of reaching five metres and exclude regular cutting below that height. V42 is clipped but its height threshold remains unknown. The tree row need not presently have canopy closure, dominance or trees already five metres tall. |

## Rechecking future revisions

Run the [full ECOSYSTEM comparison](README.md#editing-and-testing). It tests evidence in both directions for every native peer pair outside its source ancestry. Keep explicit contradictions distinct from insufficient evidence. Inspect changed admissions and distances for every shared dependency and compare the LAND audit tables independently. Recheck neighboring definitions whenever an added diagnosis can be equally characteristic of other classes.

<details>
<summary>Earlier Stage 10 decisions that removed 38 containments</summary>

| Code and row | Narrower evidence | Cause | Stage 10 decision |
| --- | --- | --- | --- |
| Q21 (79) | T16, T3J, T3K, Q11, Q12, Q13, Q22, Q24, Q25, Q31, Q44 | Omission | Add `Oceanic`. The defining hydrology is landscape drainage into a valley. Confirm runoff supply separately. Complexes are common, so a universal mosaic or groundwater supply would be too strong. |
| R1F (206) | R1D, R1E, R1G, R1H, R1J, R1K | Omission | Add `Annual` for the characteristic annual flora. Perennials can coexist. Neither a short water regime nor universally base-rich soil follows. |
| U21 (25) | U22, U23, U24 | Region | Use `Boreal\|Arctic` as alternatives. Also check `LowCover` against the workbook. The account includes gravel and block fields with sparse vegetation. Freeze-thaw is only one possible disturbance. |
| U31 (106) | U32, U33, U34 | Region | Use `Boreal\|Arctic`. The account lacks archive plots but names the northern regions. Retain the distinction from wet faces and marine spray sites. |
| U35 (143) | U36, U37, U38 | Region | Use `Boreal\|Arctic` from the label. The account emphasizes boreal sites. Avoid extrapolating one northern climate or obligatory ferns. |
| R24 (372) | R21, R36 | Region | Add `IberianAffinity`. Western Iberian summer grazing can coexist with mowing. Do not prescribe flooding or hay cutting. |
| S63 (548) | S61, S62 | Region | Add `EasternMediterraneanAffinity`. Add the corresponding western affinity to S61 and S62 in the same trial. Acid and base status vary in the east. |
| T14 (92) | T11, T13 | Region | Use `Mediterranean\|Macaronesian`. Plane, willow and poplar stands are among several possible riparian communities. |
| R13 (8) | R12 | Omission | Use `Calcareous\|Ultramafic` from the release label. Check secondary substrates in quarries and walls. Siliceous and ultramafic need independent geological evaluation. |
| R42 (432) | R43 | Region | Use `Boreal\|Arctic` from the named northern belt. A preference for acidic sites does not specify a measured soil pH. |
| R51 (598) | R53 | Omission | Add `NonAcidic`. The account allows neutral as well as base-rich ground. Warm fringe flora can occur outside a forest edge. |
| T3J (1355) | T3K | Omission | Use `PineFormation\|LarchFormation`. Pine and larch mire woods have different leaf habits. Incidental spruce need not be excluded. |
| U62 (267) | U61 | Region | Use `Mediterranean\|Macaronesian\|Temperate`. The pinned label retains temperate volcanic fields although the account concentrates on southern sites. |
| V39 (57) | V38 | Omission | Use `Mesic\|Moist` to cover the slightly wet end in the account. The separate dry class is V38. No obligatory abandonment history follows. |

The same geographic review applied to S61 and S62. The T3D account allowed tall scrub, so its interpretation changed to `ForestOrThicket` at that stage.

</details>
