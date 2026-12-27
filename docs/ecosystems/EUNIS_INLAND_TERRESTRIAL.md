# EUNIS terrestrial and inland habitat audit

The [terrestrial rules](../../src/main/resources/ecosystems/eunis2021.tsv) cover all 270 level 3 entries of the [2021_1 inventory](../../src/main/resources/reference/eunis2021-terrestrial-level3.json). The [inland rules](../../src/main/resources/ecosystems/eunis2012.tsv) cover all 21 level 3 entries of [branch C](../../src/main/resources/reference/eunis2012-inland-level3.json). Each row projects a source class onto findings a model can request. The source retains additional diagnostic conditions. A shared finding can support a dependency even if a more specific native class cannot be inferred.

## Editions and evidence

The European Environment Agency maintains the [two releases in parallel](https://www.eea.europa.eu/en/datahub/datahubitem-view/638330ea-90e6-4e41-81ea-e70f25ae7117/). The [terrestrial review](https://doi.org/10.2909/bfe4c237-e378-4a83-ab21-b3807f96c2e2) was published in November 2021. Its [metadata](https://sdi.eea.europa.eu/catalogue/datahub/api/records/bfe4c237-e378-4a83-ab21-b3807f96c2e2/formatters/xsl-view?approved=true&language=eng&output=pdf#page=2) credits EEA under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). The [inland release](https://doi.org/10.2909/566bf5a0-e41a-48e3-912a-3ec0767da310) uses the 2007 structure with descriptions revised in 2012 and amended in 2019. The rules and review notes are local interpretations.

The [source manifest](../../src/main/resources/reference/ecosystem-source-manifest.json) records archive digests. The EEA download service returned HTTP 503 during the review. The inventories therefore control edition, membership, codes, labels and workbook row references. The full workbook descriptions and crosswalks still require comparison when the archives are available.

For terrestrial ecology the review used the [June 2021 habitat factsheets](https://files.ibot.cas.cz/cevs/downloads/floraveg/Habitat-factsheets-EUNIS-habitats-2021-06-01.pdf), the [corresponding expert system](https://zenodo.org/records/4812736) and [Chytrý et al. on the method](https://doi.org/10.1111/avsc.12519). The vegetation accounts describe communities and give examples of typical species. A typical species or frequent management practice alone cannot justify an unconditional finding.

- **263** inventory codes have individual factsheet headings. Some sheets explicitly lack a vegetation definition or plot data. For those rows only the habitat description or the release label supports the findings. U51 uses the release's exposed summit wording.
- **Q31** has a description within Q3. The vegetation system pooled palsa and polygon mires. The frozen peat mounds support local permafrost for Q31, also described in the [EU habitat manual, habitat 7320](https://cdr.eionet.europa.eu/help/natura2000/Documents/Int_Manual_EU28.pdf#page=92). Q32 and coastal N23 and N24 are outside this inventory.
- **Six** codes rely on the release labels without a matching June account. Q13 describes a precipitation-fed percolation mire. Q61–Q63 describe recurring colonization of exposed sediment. U71–U72 describe gravel bars with at most sparse cover. The latter have no asserted stream order, discharge, or hydroperiod.

The inland interpretation also used the antecedent [Davies, Moss and Hill key, pp. 34–38](https://inpn.mnhn.fr/docs/ref_habitats/Davies_%26_Moss_2004_EUNIS_habitat_classification.pdf#page=37). The explanatory note at c16 has inconsistent trailing code references. The later inventory places pioneers in C3.5, soft or mobile shores in C3.6 and stable shores in C3.7.

## Habitat decisions

| Branch | Rows | Interpretation |
| --- | ---: | --- |
| N | 25 | Coasts include marine margins, dry terrestrial dune vegetation and wet slacks. Coastal proximity alone leaves tidal inundation and salinity open. |
| Q | 22 | Water supply, peat, nutrient status and base chemistry vary independently. High base content can coincide with few available nutrients. |
| R | 58 | Grasslands, forest margins, salt communities and wooded mosaics require different structure. R71–R73 include mowing as well as grazing. |
| S | 44 | Shrubs can form tundra, heath, dry scrub or wet riparian communities. A shared woody taxon can also occur in another growth form. |
| T | 54 | Stand composition, leaf habit, rooting medium, development and planting history remain separate. Coppice and recently felled areas do not guarantee current tree cover. |
| U | 36 | Caves and underground works belong to subterranean settings. Cliffs, screes, ice, volcanic fields and gravel bars require positive evidence about their substrates. |
| V | 31 | Present cultivation, abandoned land, trampled vegetation, hedges and planted woods have distinct management histories. Gardens or lawns alone cannot prove urban land use. |
| C1 | 7 | Permanent freshwater is separated by trophic character. C1.5 includes brackish and saline waters. C1.6 covers temporary water during the wet phase. C1.7 describes persistent lake ice. |
| C2 | 6 | Spring discharge, fast and smooth permanent currents, tidal reaches, intermittent flow and films over rock are distinguished. Current alone cannot establish stream size or altitude. |
| C3 | 8 | Wet margins, exposed sediment and spray zones are distinguished from open water. Recurrent early colonization can be a stable long-term habitat regime. |

### Checks for dependencies

- **Bog and fen.** Q11 and Q12 share a bog dependency. Raised and blanket peat retain different landforms. Q22 is a groundwater-fed, acidic, peat-forming fen. Q41 supports a base-rich fen dependency without a guaranteed peat extent. In Q45 cold turbulent water and freeze-thaw can prevent peat accumulation. A global implication from fen to peatland would be unsound.
- **Fresh versus saline.** C1.1–C1.4 support permanent standing freshwater. Their labels span multiple basin sizes. C1.5 and Q54 share evidence for brackish or saline water despite different vegetation and flow conditions. C2.4 can experience tides above an estuary. Inland R63 demonstrates why a salt marsh alone cannot imply a marine shore.
- **Emergent vegetation.** Q51 and C3.2 both support a tall emergent bed. C3.2 also has a species-poor assemblage and excludes canes. Q51 can include slightly brackish sites. Neither implies a permanently flooded freshwater marsh. C3.5 and Q61–Q63 share an exposed shore with recurring early vegetation.
- **Tree communities.** T17 and T18 share a deciduous beech forest dependency while differing in soil acidity. T11 and T13 share temperate riparian forest. T11 specifies willows or poplars in the active floodplain. T12 includes [upland as well as riparian alder sites](https://floraveg.eu/habitat/nomenclature/T12). T1C can occur in eastern lowlands. T34 spans both larch and pine, so either fixed leaf habit would exclude valid examples.
- **Management.** T1H and T1K share a planted deciduous forest dependency. T1J is spontaneous despite its introduced trees. V11 describes a single intensive crop and leaves the crop cycle open. V14 permits flood-prone fields growing crops other than rice. V15 covers several current states of arable land.
- **Contradictory wording.** R1L has a dry grassland label, but the June account describes consistently moist rock ledges in Madeira. The rule retains its mountain and substrate evidence and omits the disputed moisture regime.

## Residual distinctions

The 21 inland rules have distinct evidence sets. C3.2 requires the explicit denial of cane formation and C3.3 requires the corresponding positive finding. The two definitions conflict even though both describe tall emergent vegetation. C3.6 accepts soft **or** mobile substrates. C3.7 requires a stable substrate. Neither definition is sufficient for the other. Soft material can be stable, so this second pair remains unresolved.

The initial structural interpretation produced 260 distinct sets for 270 terrestrial entries. The following nine groups now also require regional evidence. All 270 expanded rules have distinct signatures.

| Codes | Shared feature |
| --- | --- |
| N11, N12 | Sandy beaches |
| N13, N14 | Moving coastal dunes |
| N15, N16 | Grassland on fixed coastal dunes |
| N21, N22 | Shingle beaches |
| N31, N32 | Rocky coastal cliffs |
| N34, N35 | Erodible coastal cliffs |
| R1G, R1J | Siliceous Mediterranean mountain grassland |
| S73, S74, S75 | Mediterranean mountain cushion heaths |
| U28, U29 | Base-rich Mediterranean scree |

A coastal union such as Atlantic **or** Baltic can admit either affinity. Administrative boundaries are independent and outlying occurrences are possible. The applicability criterion is biogeographic affinity, including Mediterranean assemblages in outlying Atlantic localities. Stage 10 reduced the initial 114 evidence containments to 76. The [Stage 11 review](EUNIS_REVIEW_QUEUE.md) records the source evidence, residual ambiguities and dependency changes for each group of comparisons. It separates the absence of a full diagnosis from an explicit contradiction.

For each revision, check exact membership and level against the inventories, compare unordered sets of direct findings within each branch, then repeat mediation checks after entailment expansion. Keep remaining ambiguous native assignments visible alongside the [cross-classification review cases](../data/ecosystem-comparison-cases.json). The source data support an audit of shared model dependencies. They have no authority to establish an official GET mapping.
