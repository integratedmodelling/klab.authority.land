# ECOSYSTEM dependency catalog

Open [Authorities → ECOSYSTEM → Audit](AUDIT.md) in the Reasoner dashboard. **Dependencies** shows support across inventories. **Self-consistency** separates unknown membership, explicit conflicts and unintended evidence containment.

Use a shared identity to ask for a habitat property that several inventories can establish. Keep the specific classification on each source observation. For example, a model requiring `ecosystems.dependencies:MarineSeagrass` can accept GET M1.1 and EUNIS MA522, MA623 and MB522. A model that also accepts remnant bed structures can ask for `ecosystems.dependencies:SeagrassHabitat`. That request also admits MB252.

These are draft semantic interpretations. The authority tests what a classification can supply to a model. It has no evidence to reclassify a site, infer species from imagery or determine membership of a local native type from a few matching attributes.

## Scope of the release

| Source | Entries | Covered | Distinct dependencies | Directed admissions |
| --- | ---: | ---: | ---: | ---: |
| [GET 2.1](GET.md) | 146 | 146 | 135 | 755 |
| [EUNIS terrestrial 2021_1](EUNIS_INLAND_TERRESTRIAL.md) | 270 | 270 | 96 | 1,661 |
| [EUNIS marine 2022](EUNIS_MARINE.md) | 253 | 253 | 29 | 1,364 |
| [Legacy EUNIS inland waters](EUNIS_INLAND_TERRESTRIAL.md) | 21 | 21 | 28 | 100 |
| Total | 690 | 690 | 151 | 3,880 |

The inventories include 650 level 3 records. GET also has 11 realms (including six interfaces), 25 biomes and no lower atmospheric group. Marine EUNIS retains four audited level 4 examples. The EUNIS figure covers the specified inventories and editions. It excludes other EUNIS branches and finer classes outside those examples.

There are 122 immediate edges and 186 strict ancestor pairs among the 151 [dependencies](../../src/main/resources/ecosystems/dependencies.tsv). A class can have several parents. For example, `MarineSeagrass` satisfies both `MarineBenthic` and `Seagrass`. There is no catch-all dependency. Every dependency has native witnesses and 118 have witnesses from multiple catalogs. Each record below the GET realm level and each EUNIS record supplies at least two dependencies. Meeting a broad request says nothing about the evidence needed for a narrower one.

## Direction and identity

* `ENTRY_ONLY` keeps the four original pilot inventories and 69 existing aliases. Selecting this mode does not load their extended native rules.
* With `domain: "ECOSYSTEM"` and `mode: "RULES"`, select the four existing catalog IDs plus `ecosystem_dependencies_v1`. Existing source aliases keep their exact entry keys. New ones use a source prefix and code, for example `GetF2_6` or `EunisQ45`. Shared aliases use descriptive names. Search, exact selectors and codelists expose the pinned entry. The interpretations are ordinary version 2 rules.
* A **shared request** tests the validated findings of the candidate. A native class can provide the evidence in full even if other aspects of its definition have no representation. A zero distance in this direction describes the fit to this request. It does not merge the two entries.
* A **native request** accepts its own entry or explicit source descendants in that same edition. A contradiction between required findings can rule out a peer. Other pairs remain unknown. Positive evidence alone cannot license the reverse assignment. The materialized variants never substitute one pilot for another by name, code prefix or projection equality.
* Comparing the bare `rule2:` definitions explicitly asks about the evidence. Keep the `entry1:` source key when reasoning about class membership. A country-specific class should carry its own pinned edition and declare only findings that its source supports. Evaluate its projections against the shared hierarchy before accepting any native inclusion.

The [terrestrial review](EUNIS_REVIEW_QUEUE.md) traces the original 76 remaining containments to their source evidence. No unrelated native entry now supplies the whole modeled diagnosis of a peer in the same edition. This check is separate from the public identity route and includes inherited criteria and disjunctions.

Across 158,666 within-inventory directions, the provider accepts 690 self-pairs and 249 explicit ancestor directions. There are 60 explicitly incompatible directions, including C3.2 and C3.3 in inland waters. All remaining directions are unknown. Six of the 76 previously flagged directions have a direct contradiction. For the other 70, one or more diagnostic observations are missing. Neither the source policy nor the lexical families imply that all of these habitats are mutually exclusive.

The 16 existing [review cases](../data/ecosystem-comparison-cases.json) give 29 GET and EUNIS pairs. All 29 have some common evidence. Even the deliberate scope mismatches share properties. EC14 shares a muddy bed and EC15 a pelagic environment. Neither common property justifies an official crosswalk.

## Reusing the worldview

Each observation concerns one `ecology:HabitatPatch` over its characteristic regime. A geographic projection can represent a canopy, a seabed, a water column or a cave. `earth:ArealCoverage(earth:FootprintComponent)` states only that a constituent is present in that projection. The original LAND names specialize these concepts. They retain their material argument contract, existing surface meaning and public identifiers.

The compiler uses LAND configurations on 227 native entries, including `land:DominantCover(land:Tree)`, more specific canopy identities, `land:ArealCoverage(land:Herb)`, shrubs, crops, built structures and surface water. A shrub component alone lacks evidence of a shrub community. A submerged substrate cannot by itself establish exposed mineral ground. Evidence about soil saturation for part of a regime falls short of LAND's annual waterlogging test. The LAND and ECOSYSTEM authorities remain separate.

The typed [finding index](../../src/main/resources/ecosystems/findings.tsv) names 380 independently addressable observations. Five use existing Earth realms. Ecological attributes distinguish habitat formation, geographic affinity, substrate, climate, seasonal regime, disturbance and management. The authority references both namespaces without an ontology import from ecology back to land through agriculture. The distinctions include the following.

* Inland water includes saline lakes. GET F2.6 and EUNIS C1.5 support `SalineStillWater`. Neither supplies `Freshwater`.
* GET MT1 and EUNIS marine shores can have `CoastalLittoral` evidence. A Baltic exposure cycle alone does not establish a tidal driver. The existing `earth:Littoral` describes a lake.
* Q45 supplies `Fen` without requiring peat accumulation. Q22 and TF1.7 both provide `PeatFen`.
* Regional affinities in ecology allow outlying occurrences. An Atlantic or Baltic habitat is a union. Country and administrative membership are independent. Use UN M49 only when a source actually imposes a corresponding territorial boundary.
* A fire-maintained forest requires evidence about disturbance. Tree canopy traits do not supply a fire regime, floristic diagnosis or a species inventory.

## Lexical roots for classifiers

The IMOD declaration groups 106 findings under 35 abstract attributes. For example, the possible values of `ecology:TrophicState` include `Oligotrophic`, `Mesotrophic` and `Eutrophic`. The classifier can use the common root as an axis. A rule for moderate or high nutrient levels uses `Mesotrophic|Eutrophic`. The observations on one branch can still pair either choice with moisture and management. The abstract category itself cannot serve as a concrete diagnostic observation.

k.LAB accepts one predicate from a lexical family on the same expression. An annual layer and a perennial layer, or multiple characteristic tree species, can coexist. Those findings retain independent roots. A mixed woody canopy has a separate value under `FoliagePersistence`. Floristic elevation affinity and measured elevation are independent. Named alder species, Siberian pine and juniper specialize their respective concrete formation predicates. Family membership alone never constitutes an explicit denial.

## Editing and testing

The four source tables share six columns. Codes and class parents are edition-specific. Enter GET parents before children. Levels 3 and 4 obtain labels from the pinned [reference inventories](../../src/main/resources/reference/). The notes record diagnostic choices and losses. Use space-separated mandatory findings, `|` between atomic alternatives, and `!` for explicit denials of deniable attributes. An unmentioned finding is unknown. Implications of one alternative stay inside its branch. A union does not supply either particular alternative. The `entails` column of the finding index expands unconditional positive implications transitively during compilation.

The shared table declares its own mandatory findings and direct parents. Its parents do not supply missing criteria. Binding checks each ancestor by rule. The audit compares the complete positive evidence against every declared and undeclared relation among dependencies. It also checks native projection overlaps separately from native class identity. The Java loader and surface selection rules are in [EcosystemCatalogs](../../src/main/java/org/integratedmodelling/klab/authority/land/EcosystemCatalogs.java).

See the [Reasoner validation measurements](VALIDATION.md) for admission costs and fallback behavior. Run the fast fixture tests or point them at an IMOD checkout. The complete comparison is selected explicitly.

```powershell
mvn "-Dtest=EcosystemCatalogTest,EcosystemRulesTest" test
$aliases = Join-Path $configuration "authorities/klab.authority.land/imod/ECOSYSTEM/codelists.json"
mvn "-Dland.worldview=$imod" "-Decosystem.codelists=$aliases" "-Dtest=EcosystemRulesTest,EcosystemMediationAudit" test
mvn "-Dland.ontology=$imod/src/land.kwv" "-Dland.worldview=$imod" "-Dtest=LandMembershipAudit" test
python tools/check-ecosystem-dependencies.py
```

Set `$imod` to the IMOD project root and `$configuration` to a checkout of [klab.configuration.v1](https://github.com/integratedmodelling/klab.configuration.v1). Use revision `3480a333672a324d13f47c7ac7f9bc608ba26043` to reproduce the activation or the current revision to check subsequent changes. Omitting both Maven properties uses the declaration extracts and skips the external alias check. A deployed Reasoner must also validate the typed rules and their joint attributions in the owning worldview.

The [k.IM fixture](../../src/test/resources/ecosystem-membership.kim) observes a general ecosystem value and filters it through a lookup. The membership audit uses the k.IM parser, language adapter and compiled value mapping, with a scope adapter delegating concept tests to the configured authority. Six requests check all 690 source entries against explicit expected code sets. The 23 admissions include three living EUNIS seagrass classes and a separate broader request that admits MB252 as well. This is a value-filter test. No remote ecosystem model is required.

Open `target/ecosystem-mediation/ecosystem-review.html` for an offline review of dependencies, source codes, overlaps and the 29 pairs. The report embeds the measured results. Rerun the comparison and Python command after an edit.

Other outputs in `target/ecosystem-mediation` include all admissions and distances in `matches.tsv`, unresolved native evidence containments in `containments.tsv`, counts by inventory in `support.tsv`, the most specific dependencies for each entry in `specific.tsv`, and the common and one-sided evidence for review pairs in `cases.tsv`. An empty result for a pair is not proof of disjoint habitats.

## Activation and further levels

The IMOD `ecology:Ecosystem` binding selects `RULES` for the four source inventories and exposes `ecosystem_dependencies_v1` as `ecosystems.dependencies`. The [published configuration](https://github.com/integratedmodelling/klab.configuration.v1/blob/3480a333672a324d13f47c7ac7f9bc608ba26043/authorities/klab.authority.land/imod/ECOSYSTEM/codelists.json) contains 690 source aliases and 151 shared aliases. It preserves all 69 original keys and the empty `ecosystems.working` list.

Deploy the matching authority component and IMOD vocabulary together. GitHub supplies the aliases. The provider supplies the executable rules for their `entry1:` keys. Check that the Reasoner admits both authorities after refreshing the repository. For example, `ecosystems.dependencies:MarineSeagrass` should accept GET M1.1 and exclude EUNIS MB252, while `ecosystems.dependencies:SeagrassHabitat` should accept both.

To select the original pilots again, set `mode` to `ENTRY_ONLY` in the ECOSYSTEM binding and remove `ecosystem_dependencies_v1` from both the catalog selection and the codelist mapping. Keep the four source mappings and the working list. The original source keys remain available in the published file.

The [GET source audit](GET.md) records edition conflicts and the missing evidence for levels 4–6. Treat a finer inventory as its own release. Identify geographic scope, diagnostic differences, allowed variability, evidence quality and any explicit parent relationship before importing it. Assess habitat overlap independently from the distribution of an assessment polygon.
