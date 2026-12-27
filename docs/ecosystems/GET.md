# IUCN Global Ecosystem Typology 2.1

The [GET table](../../src/main/resources/ecosystems/get21.tsv) covers all 146 distinct
units at levels 1–3. Each row gives the source parent, the **additional** positive
findings specific to that row and a local interpretation note. Follow the parent
chain for the full requirements. A model asking for a biome can also accept a
functional group within it. A model asking for a particular functional group
needs the additional evidence.

## Source and edition

The source is [IUCN Global Ecosystem Typology](https://global-ecosystems.org/),
version 2.1, described by [Keith et al. (2022), *A function-based typology for
Earth's ecosystems*, Nature 610, 513–518](https://doi.org/10.1038/s41586-022-05318-4).
The [maintained profile export](https://github.com/Ecosystem-Indicators-Workflows/IUCN-GET-vocabulary/blob/cadcd1c0e323e23751b660ce37431a133ce33bf5/Files/IUCN-GET-profiles-exported-2026-04-01.xlsx)
identifies the June 2022 edition, minor updates through September 2025 and
an export date of 1 April 2026. Its bytes matched the SHA-256 recorded in the
[source manifest](../../src/main/resources/reference/ecosystem-source-manifest.json).
The findings and notes are independent k.LAB interpretations. The source profiles
remain with their authors. A distribution map or a linked-data release needs
its own version and provenance.

The [2020 edition](https://portals.iucn.org/library/sites/library/files/documents/2020-037-En.pdf#page=11)
reports 108 groups. Its [tables](https://portals.iucn.org/library/sites/library/files/documents/2020-037-En.pdf#page=55)
lack the two additional groups for coralline algal beds (`M1.10`) and large
coastal animal colonies (`MT2.2`). There is also a code collision in the
[2020 summary on p. 34](https://portals.iucn.org/library/sites/library/files/documents/2020-037-En.pdf#page=54).
It prints `SM3.1` for both anchialine and sea caves. The
[sea cave profile on p. 93](https://portals.iucn.org/library/sites/library/files/documents/2020-037-En.pdf#page=113)
uses `SM1.3`. The 2.1 export separates `SM1.1`, `SM1.2` and `SM1.3` consistently.
An unversioned `SM3.1` therefore has no safe automatic alias.

## Reconstructing the hierarchy

The export's About sheet counts 75 biome records and 330 group records. Each
code occurs in English, French and Spanish. Selecting English leaves **25
biomes and 110 ecosystem functional groups**. The previously selected 29
groups in the [pilot review](../GET_DRAFT.md) were a sample.

| Realm code | Biomes | Groups |
|---|---:|---:|
| T | 7 | 34 |
| F | 3 | 22 |
| M | 4 | 24 |
| S | 2 | 3 |
| A | 0 | 0 |
| TF | 1 | 7 |
| MT | 3 | 7 |
| MFT | 1 | 3 |
| FM | 1 | 3 |
| SM | 1 | 3 |
| SF | 2 | 4 |

Use the codes and labels on **Level 1 Realms**, then columns A–C on **Level 2
Biomes** (language in F). Strip the leading code and separator from the biome
display label. Join column A of **Level 3 Ecosystem Functional Groups** (language
in G) to columns A–B of **Level 3 Short descriptions** for the biome. All 110
English profile codes, labels, row numbers, biomes and realms agree with the
[local index](../../src/main/resources/reference/get21-level3.json), which
supplies level 3 labels. Keep codes as strings throughout. Numeric parsing
would collapse `M1.10` into `M1.1` and `F2.10` into `F2.1`.

The atmospheric realm has neither a detailed profile nor children here.
It supports only realm-level requests. The six transitional realms retain
their particular combinations of influences. They do not inherit all the
requirements of either adjacent realm.

## Interpretation decisions

Use the full ecological properties and drivers alongside the short descriptions.
An example species, typical substrate, region of present occurrence or mapping
proxy alone cannot establish a universal requirement. The following cases
affect interoperability.

| Branch | Consequence for dependency matching |
|---|---|
| F, F1–F3 | Inland water includes salt lakes F2.6 and F2.7. Require explicit low salinity evidence for `Freshwater`. Natural origin separates channels and basins from constructed F3 systems. A subsequently regulated river can retain natural origin. F2 also covers springs and geothermal pools, so only some children establish `Lake`. |
| F1.2, F1.7 | The longer accounts specify discharge below and above 10,000 m³/s respectively. The shorter F1.2 account appears inclusive. Keep qualitative classes pending resolution of the exact endpoint and averaging period. Seasonal discharge in F1.4 or F1.5 need not imply a dry bed. |
| F2.1, F2.2, FM1.3 | Separate large and small basins qualitatively. A general area convention of 100 km² needs a water extent definition and reference date before becoming a numeric predicate. A lagoon entrance can close while water persists. |
| T1–T3 | A tropical dry thicket can fall below forest stature. T2 includes open woodland and mixed foliage. T2.2 has a deciduous broadleaf majority, with evergreen admixture possible. T3 includes rocky sites dominated by cryptogams, so the parent uses low stature and limited nutrients. Those two conditions alone provide weak field identification. |
| T4–T7 | Grass layers can coexist with trees. A fire-maintained system requires evidence of the disturbance regime. T5.2 allows either thorny or succulent forms. T6.3 includes both tundra and polar desert. T7.5 admits low-input secondary vegetation, so current intensive management cannot be inherited throughout T7. |
| F1.6, F3.3, FM1.3, T2.4 | Desert flood pulses establish intermittent flow, rice management includes a standing-water phase, shallow lagoons may close intermittently and evergreen foliage characterizes the humid laurel forests. These findings do not establish numerical thresholds. |
| TF1 | TF1.1 includes non-peat forests, and TF1.2 extends to thickets. Permanent marsh and seasonal floodplain marsh differ in hydroperiod. TF1.6 permits water inputs in addition to rainfall. Mineral-bearing inflows distinguish TF1.7, with variable nutrient status. |
| M1, M2 | M1.9 upwelling prevents assigning every shelf group to the seabed. M1.1 allows littoral occurrences. Distinguish living seagrass from a residual bed structure as in the [marine review](EUNIS_MARINE.md). M2.5 admits ice, so only the four water layers require the water column. |
| M3, M4 | Deep benthic relief, biogenic structure and the source of primary production are distinct properties. A chemosynthetic community can occupy a slope. A man-made substrate or aquafarm can occur in several depth zones. |
| MFT, MT | A delta is a composite system. A mangrove can be a shrub stand. Reedbeds prevent treating all MFT1.3 as a narrow salt-marsh class. Shore exposure in other seas can occur independently of tides, whereas MT1 requires tidal evidence. |
| S, SM, SF | Separate air spaces, saturated rock and inundated chambers. A surface pool can depend on subterranean marine exchange. A flooded mine differs from an air-filled artificial cavity even though both were excavated. |

For a reproducible check, take the union of each row's findings with all
ancestors. Compare the resulting sets for every ordered pair, including the
diagonal. In the 21,316 comparisons of this table, containment holds for
146 self-pairs and exactly 245 proper ancestor requests (25 biome-to-realm,
110 group-to-biome and 110 group-to-realm). No other row satisfies the
complete explicit requirements of another. This is a check on the encoded
evidence. It does **not** prove that real ecosystems are mutually exclusive,
or that a sparse new record satisfying a few broad traits identifies a unique
GET unit. Full authority mediation and shared-catalog coverage require their
own tests.

## Finer levels

The [IUCN 2025 cross-referencing guidance, pp. 6–10](https://portals.iucn.org/library/sites/library/files/documents/2025-026-En.pdf#page=15)
describes two pathways. Regional ecosystem subgroups (level 4) subdivide a
functional group geographically, using location as a proxy for composition.
Global ecosystem types (level 5) aggregate compositionally related units
from national or local typologies (level 6). A national hierarchy can itself
have several levels. A single chain from 3 through 4, 5 and 6 would imply
relationships the source does not establish.

Before adding a finer catalog, preserve the native edition, code, geographic
scope and classification level. Record whether each proposed relationship
rests on composition, environmental setting, ecological processes or only a
distribution overlap. Retain multiple candidates with reasons where necessary.
For example, a regional cave class needs evidence of water and marine exchange
before choosing S, SM or SF. An EUNIS level 4 seagrass class retains its own
parent even where its evidence also supports a GET group. The pinned workbook
supplies no authoritative level 4–6 inventory to import.
