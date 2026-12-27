# EUNIS 2022 marine habitat audit

The [marine rules](../../src/main/resources/ecosystems/eunis2022.tsv) cover all 249 level 3 entries in the [pinned inventory](../../src/main/resources/reference/eunis2022-marine-level3.json) plus the four level 4 examples retained from the seagrass pilot. Names at both levels come from the inventory. Level 4 rules name their parents and add only the defining evidence. The inventory preserves the workbook member, sheet, row and original sea field for each record.

The European Environment Agency published [version 1 of the marine review](https://www.eea.europa.eu/en/datahub/datahubitem-view/638330ea-90e6-4e41-81ea-e70f25ae7117/) on 28 March 2022, [DOI 10.2909/8a5eccda-e6ea-4018-a373-5c76a8eeec78](https://doi.org/10.2909/8a5eccda-e6ea-4018-a373-5c76a8eeec78). Source data © EEA, [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). The facts, notes and interoperability decisions are local interpretations. The [release metadata](https://sdi.eea.europa.eu/catalogue/datahub/api/records/8a5eccda-e6ea-4018-a373-5c76a8eeec78/formatters/xsl-view?approved=true&language=eng&output=pdf#page=1) confirms three independent branches and regional subdivisions. An EEA service disruption prevented a fresh workbook download. This review used the pinned labels and provenance, with selected external checks. Full descriptions, species lists and deeper descendants beyond the pilot remain outside its scope.

## Evidence by branch

All three branches support `Marine`. The table records the level 3 breakdown. A zone identifies the ecological setting. No fixed depths, salinity thresholds, grain sizes, residence times or percentages are inferred.

| Family | Entries | Necessary evidence |
| --- | ---: | --- |
| MA | 30 | Benthic shore, littoral and coastal. Six Baltic entries also name the hydrolittoral. |
| MB, MC, MD | 90 | Benthic shelf. Infralittoral, circalittoral and offshore circalittoral occupy separate bands. |
| ME, MF, MG | 72 | Deep marine bed. Upper bathyal, lower bathyal and abyssal occupy separate bands. The inventory has no Baltic member in these families. |
| MH | 50 | Five surface communities and 45 water column classes across the five seas. |
| MJ | 7 | Habitats associated with marine ice, distinguished by ice origin or position. |

The six benthic substrate classes are rock, biogenic structure, coarse sediment, mixed sediment, sand and mud. A biogenic bed does not identify a reef or its builder. `Shelf` means a broad ecological band in this interpretation. MA alone cannot establish shelf membership or a tidal cause of exposure. [HELCOM's Baltic mudflat account](https://helcom.fi/wp-content/uploads/2019/08/HELCOM-Red-List-Biotope-Information-Sheets-BIS.pdf#page=142) describes wind-driven water level changes. This matters when comparing MA with GET intertidal habitats.

MH1 supports `Neuston` without characterizing the water column. MH2 and MH3 identify complete mixing. MH4 alone specifies partial mixing with medium **or** long residence. MH5 and MH8 explicitly lack stratification, which leaves complete mixing unresolved. MH6 and MH9 have vertical layers. MH7 and MHA identify fronts. Reduced salinity alone establishes neither an estuary nor a freshwater habitat.

MJ1 identifies sea ice. MJ2 identifies freshwater ice in a marine setting. MJ3 and MJ4 identify brine channels and under-ice habitats respectively. A dependency requiring ice formed from seawater needs `SeaIce`. `MarineIce` alone also covers the other settings.

## Regional evidence and exceptions

The regional facts represent European marine biogeography. They supply no administrative boundaries, local salinity or climate. After review, the level 3 counts are Arctic 56, northeast Atlantic 52, Baltic 37, Black Sea 52 and Mediterranean 52.

- **MJ42** has a Baltic label but an Arctic sea field in row 25 of the ice sheet. The rule provisionally follows the label and the paired MJ41, MJ12 and MJ32 records. Confirm against a fresh workbook before using it as definitive regional evidence. A final digit of 2 alone cannot distinguish the Baltic ice branch from Atlantic beds.
- **MC13** retains the spelling `ciralittoral` in row 1046. The MC family identifies the circalittoral band. Extra spacing in MH35 has no semantic effect.

## Seagrass and directional tests

| Child | Parent | Inherited bed and zone | Additional evidence |
| --- | --- | --- | --- |
| MA522 | MA52 | Atlantic littoral sand | Living seagrass bed |
| MA623 | MA62 | Atlantic littoral mud | Living seagrass bed |
| MB522 | MB52 | Atlantic infralittoral sand | Living seagrass bed |
| MB252 | MB25 | Mediterranean infralittoral biogenic bed | Seagrass habitat including persistent structures |

`SeagrassHabitat` accepts all four. `Seagrass` requires living vegetation. The MB252 family includes dead *Posidonia* mattes under MB2523 in [Annex II, page 56](https://eur-lex.europa.eu/legal-content/EN/TXT/PDF/?uri=OJ%3AL_202401991#page=56). Its label retains the taxon. A stronger condition on live shoots needs separate evidence.

The [JNCC UK assessment of GET M1.1](https://data.jncc.gov.uk/data/7b922dfc-708b-4c8c-9e6a-e2040447fb39/ukbdi-2025-rle-assessment-m-1-1.pdf#page=2) cites MA522 and MB522. [IUCN's M1.1 profile](https://portals.iucn.org/library/sites/library/files/documents/2020-037-En.pdf#page=152) allows intertidal occurrences. A shared living seagrass dependency can therefore span shore and shelf. Requiring every fact inherited from a particular GET biome can lose littoral examples.

The review reconstructed every level 3 label from its family and region, allowing case, spacing and the documented spelling exception. Expanding the four parent links yielded 253 distinct sets of facts. Of 63,756 ordered comparisons between different entries, only the four child-to-parent relationships above showed strict containment. This checks directional entailment within this inventory. It makes no claim that real habitats cannot physically overlap.
