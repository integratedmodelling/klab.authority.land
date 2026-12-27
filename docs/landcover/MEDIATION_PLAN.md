# LAND mediation work plan

**26 December 2026 · Stages 1 and 2 verified locally · [Stage 3 first three families](#stage-3-local-results), [parcel and vegetation review](#parcel-and-vegetation-review), [substrates through change](#substrates-wetlands-snow-and-change) and [Stage 4 implications](#4-audit-implications-and-connect-facts-to-coverage) · [Stage 5 rule revisions](#5-revise-the-72-native-interpretations-in-small-batches) · [Stage 6 shared dependencies](DEPENDENCIES.md) / [NLCD independent transfer](NLCD.md)**

A model should be able to request a meaningful cover class and receive a defensible answer from several legends. Start by ensuring model aliases reach the rules, then close categorical exclusions on exhaustive definitions. The largest design task is to give models suitably broad, executable targets. A coarse class may satisfy a parent while leaving every detailed child undecided.

## Stage 0 baseline

The [LAND codelists at the examined Git revision](https://github.com/integratedmodelling/klab.configuration.v1/blob/2929e0bac2159dde7fdab48b8cabd322d6f8b721/authorities/klab.authority.land/imod/LAND/codelists.json) carry **72 definitions**. All 44 CORINE (CLC), 17 MODIS IGBP and 11 ESA WorldCover (WC) aliases match the provider entry IDs. All 72 definitions match the bundled YAML after LAND canonicalization. This compares executable meaning and ignores provenance, participant spelling and logical child order. The source entries are verified and the interpretations are drafts.

The provider registers the catalogs, [applies the published definitions](../../src/main/java/org/integratedmodelling/klab/authority/land/CatalogRuleEditor.java#L40) by pinned source identity, and exposes canonical rule identities through its own codelist. A change to a bundled rule alone can therefore have **no effect** on a repository-backed binding. The separate eight-entry CORINE hierarchy in Git is outside the three selected rule catalogs. ECOSYSTEM shares the provider, has [its own document](https://github.com/integratedmodelling/klab.configuration.v1/blob/2929e0bac2159dde7fdab48b8cabd322d6f8b721/authorities/klab.authority.land/imod/ECOSYSTEM/codelists.json) and uses `ENTRY_ONLY`.

### How the original binding reached the rule

The configured aliases and the executable rules take different paths. In a private Reasoner replay **all 2,838 cross-legend alias directions returned `UNKNOWN`**. All 72 aliases resolved, with zero self-distance. Those checks alone would have missed the issue.

On the same Reasoner, CORINE 111 → IGBP 13 returned `UNKNOWN` for the published aliases because there was no reviewed mapping between source entries. Submitting their executable rules returned `COMPATIBLE` at distance 3. This changes the order of work. Even a perfect rule comparison cannot help a model that only reaches the source-entry comparison.

1. The repository's `entries` map publishes `entry1:` source codes. The `definitions` map attaches interpretations to those same stable keys. In [AuthorityCodelists.resolve](https://github.com/integratedmodelling/klab-services/blob/c2b24d443173f5d7e33babbf20d09f92e1ac343c/klab.services.reasoner/src/main/java/org/integratedmodelling/klab/services/reasoner/internal/AuthorityCodelists.java#L214-L220), a frozen Git list returns the published code.
2. [LandAuthority.compareIdentities](../../src/main/java/org/integratedmodelling/klab/authority/land/LandAuthority.java#L413) checks source equality and ancestry when either operand is an entry. It does not evaluate that entry's rule. This protects [source identity](../ENTRY_IDENTITIES.md).
3. The provider's own `RULES` codelist emits `rule2:` codes. [Crosswalking](../../src/main/java/org/integratedmodelling/klab/authority/land/CrosswalkPreview.java#L248) can also use validated interpretations. The rule matrix below explains what is available through that path.

### What the current native rules can supply

Read each row as candidate → requested target on the same reference footprint. The [audit](../../src/test/java/org/integratedmodelling/klab/authority/land/LandMediationAudit.java) uses the component's `semanticDistance(target, candidate)`, `RULES`, `COMPLETE` and native thresholds. It parses the actual `imod/src/land.kwv` with the prototype declaration reader. It excludes fuzzy admission, harmonized projections, OWL inference and runtime implications. All 72 rule self-distances are zero.

The private actor independently evaluated all 2,838 directions twice, through published aliases and directly through the canonical rules. Its decisions matched the component audit in every cell on each path. The table shows the rule decisions. Missing coverage and exact disjointness come from the component's explanation of those decisions.

| Direction | Pairs | Compatible | Unknown | Incompatible | Missing required coverage | Exact disjointness |
|---|---:|---:|---:|---:|---:|---:|
| CLC → IGBP | 748 | 2 | 38 | 708 | 706 | 8 |
| IGBP → CLC | 748 | 0 | 51 | 697 | 695 | 8 |
| CLC → WC | 484 | 1 | 48 | 435 | 435 | 3 |
| WC → CLC | 484 | 0 | 52 | 432 | 432 | 3 |
| IGBP → WC | 187 | 0 | 23 | 164 | 164 | 7 |
| WC → IGBP | 187 | 0 | 21 | 166 | 166 | 7 |
| **Total** | **2,838** | **3** | **233** | **2,602** | **2,598** | **36** |

The last two columns overlap in 32 directions. `COMPLETE` can refuse a candidate for missing required structure even when the exact comparison is unknown. Only 18 unordered pairs have a proven conflict. Most cross-products compare different kinds of cover. Use this matrix to catch changes, never as a percentage to maximize.

* **Preserve** CLC 111 and 112 → IGBP 13, and CLC 335 → WC 70. None proves the reverse. WC 70, for instance, supplies no seasonal minimum fraction.
* **Separate the causes.** Of 2,835 failed directions, 2,782 have both composition and criterion gaps, 51 have only criterion gaps, and two have only composition gaps. The latter are CLC 321 → IGBP 10 and WC 95 → CLC 521. Neither warrants a forced match. Natural herbaceous vegetation need not be annual, and mangroves do not establish a barrier-enclosed lagoon.
* **Isolate exclusions.** Six mandatory negative attribute checks occur in WC 10, 40, 50 and 90. Of the 244 cross-catalog directions into those four classes, only IGBP 1–4 → WC 10 are missing just an exclusion. The [controlled test](../../src/test/java/org/integratedmodelling/klab/authority/land/LandCoverPrototypeTest.java) adds an explicit absence of `MangroveStand` in memory. All four then refine WC 10. CLC 311/312 still have a plantation branch without a cover minimum, and IGBP 8/9 still lack dominance. This bounds the immediate gain from closing exclusions to four directions on this baseline.
* **Inventory the vocabulary.** The accompanying `imod/review/bootstrap/ontology--land/MEDIATION_CONCEPTS.tsv` links all 164 explicit references to class codes. There are 20 configurations, 51 argument identities, 53 qualifying predicates, 39 measurements and one bearer. Of these, 137 occur in only one catalog and 103 in only one class. The six common names are `CoverPatch`, `ArealCoverage`, `DominantCover`, `TreeFraction`, `VegetationFraction` and `SnowOrIce`. A shared name does not guarantee shared measurement support.

### A first dependency hierarchy

The audit builds three temporary rules over `DominantCover(Tree)` and evaluates all 72 source classes against each. Both adjacent child → parent proofs succeed and both reversals fail. These are experimental targets with no published names.

| Dependency | Extra requirements | Admitted source classes |
|---|---|---|
| Dominant trees | No required numeric criterion | CLC 311, 312 · IGBP 1–4 · WC 10 |
| Dominant trees with at least 10% cover | WC 10 tree fraction, without its mangrove exclusion | IGBP 1–4 · WC 10 |
| Dense, tall trees | Cover above 60% and canopy above 2 m | IGBP 1–4 |

The first parent uses an advisory `typical` threshold because schema 2 requires a criterion. It contributes no proof. Before publishing, decide whether to support a first-class composition-only typed parent. IGBP 5 and CLC 313 are important omissions. Both encode mixtures with two ordered components. A reviewed rule for recognizing the common tree stratum must preserve the separate shares and their denominators. Do not assign dominance to an arbitrary constituent.

This experiment also illustrates a policy choice. IGBP forest descriptions can omit mangroves even where mangroves occur. The shared parent avoids making a geographical claim. A closed-world match to WC 10 should explicitly report the catalog assumption that made that narrower answer possible.

## Sequence and acceptance tests

### 1. Make executable mediation reachable from model aliases

The local [LAND implementation](../../src/main/java/org/integratedmodelling/klab/authority/land/LandAuthority.java#L469) resolves each `entry1:` operand to the selected binding's validated rule for semantic operations in `RULES`. The ID pins the source catalogue, revision, edition and code. The effective rule incorporates Git edits and survives snapshot replay. Strict subsumption uses native proofs. Distance and mediation also apply the binding's quantitative and fuzzy policy. Pending validation grants no proof.

The default and `ENTRY_ONLY` bindings retain source semantics. Explicit `compareIdentities` checks source equality and ancestry in every binding. Even if two interpretations coincide, both entry IDs remain available for reconciliation, explanations and editing. [Regression tests](../../src/test/java/org/integratedmodelling/klab/authority/land/PublishedRuleMediationTest.java) cover both operand positions, stale and unselected IDs, policy admission, a changed interpretation, duplicate meanings, actor validation and snapshot restoration. [Prototype tests](../../src/test/java/org/integratedmodelling/klab/authority/land/LandCoverPrototypeTest.java) check the dashboard's binding view and calibrated distances.

#### Candidate replay and resolver boundary

The private replay loaded the new component, captured LAND and ECOSYSTEM again, then restored the verified catalog against the same frozen Git definitions and worldview. All 120 checks passed. All 72 LAND entry and rule URN pairs and all 69 ECOSYSTEM aliases with their self-distances matched the original component. The private actor reported a valid, consistent worldview with zero unsatisfiable named classes.

LAND's published aliases now reproduce the original typed rule status and distance in every direction. Across legends that gives **3 compatible, 233 unknown and 2,602 incompatible**. CLC 111 and 112 satisfy IGBP 13 at distance 3. CLC 335 satisfies WC 70 at distance 1. The reverse directions fail. CLC 131 → WC 50 remains incompatible. The tree experiment now exercises both aliases and direct rules.

Distinguish classification of a value from selection of a model. Let `C` denote `land.corine.rules:ContinuousUrbanFabric` and `I` denote `land.modis.rules:UrbanAndBuiltUp`.

| Private actor call | Result | Reverse |
|---|---|---|
| `authoritySemanticDistance(I, C)` | Compatible, 3 | Incompatible, −1 |
| `is(C, I)` | True | False |
| `assertedDistance(C, I)` | 3 | −1 |
| `resolves(C, I, null)` | True | False |
| `resolves(type of C of earth:Location, type of I of earth:Location, null)` | True | False |
| `resolves(C earth:Location, I earth:Location, null)` | False | False |

The last two rows stand for parsed observables. [Reasoner.resolves](https://github.com/integratedmodelling/klab-services/blob/c2b24d443173f5d7e33babbf20d09f92e1ac343c/klab.services.reasoner/src/main/java/org/integratedmodelling/klab/services/reasoner/ReasonerService.java#L2720-L2749) accepts the request first and passes the model first to the general matcher. A model for the broader predicate can therefore resolve the more specific request in the tested `type of` expression. A CLC 111 **value** satisfying IGBP 13 does not establish that a CLC 111 **model** can supply an IGBP 13 request. The actor also rejected both directions when the identity qualified the bearer of another observable. Revisit this behavior in Services before relying on such dependencies. Keep the provider's target and candidate order intact.

The 20 synthetic k.IM declarations passed standalone syntax parsing. The probes compared their dependencies through the private actor. They did not execute data models or change the serving generation. See `imod/review/evidence/ontology--land/mediation-20261226/stage1.json` for the individual probes and `stage1-distances.tsv` for the complete 72 × 72 matrix. The regular Maven suite passed 176 tests, or 177 including the published audit in regression mode.

#### Within-classification consistency

For each of the three flat legends, require exact equivalence and zero distance to self. Require `INCOMPATIBLE` with distance −1 for every other class, checking both directions independently. All 72 self checks passed and no distinct peers matched. **The strict test still fails on 106 directions** involving 62 unordered pairs. In 18 pairs only one direction remains unknown.

| Legend | Self at zero | Distinct directions | Incompatible | Unknown | Exact disjointness |
|---|---:|---:|---:|---:|---:|
| CLC | 44 | 1,892 | 1,830 | 62 | 16 |
| IGBP | 17 | 272 | 248 | 24 | 24 |
| WorldCover | 11 | 110 | 90 | 20 | 6 |
| **Total** | **72** | **2,274** | **2,168** | **106** | **46** |

The final column counts directions with a proof of contradiction. The other 2,122 incompatible directions fail on missing mandatory coverage alone. The exact comparator proves disjointness for just 23 unordered pairs. A negative numeric distance by itself cannot distinguish these causes from `UNKNOWN`.

IGBP 8 and 9 both accept 30% tree fraction at 2.1 m canopy height in the current evidence tests. IGBP 6 and 7 exclude one another at their shrub boundary. Different codes alone cannot decide which of these cases applies. Recheck boundaries, alternative branches, support and missing composition contracts in stages 2–5. Keep the flat-legend test separate from the future hierarchy, whose children must satisfy their parents.

### 2. Close negative qualifications in exhaustive LAND rules

[RuleComparison](../../src/main/java/org/integratedmodelling/klab/authority/land/RuleComparison.java) first tries the ordinary exact proof. For validated `LULC` rules on a `COMPLETE` bridge, [RuleExclusions](../../src/main/java/org/integratedmodelling/klab/authority/land/RuleExclusions.java) can then satisfy an omitted negative attribute. The catalog language represents “none of” as an `ALL` of `present: false` qualifications. The existing `imod` binding already selects this behavior. `OPEN`, ECOSYSTEM and three-valued [observation evaluation](../../src/main/java/org/integratedmodelling/klab/authority/land/RuleEvaluation.java#L131) retain their previous semantics.

| Candidate evidence for a forbidden predicate | Expected result for the exclusion |
|---|---|
| Explicit absence on the same participant, bearer and support | Satisfied in both modes |
| No mention in any relevant branch of a complete definition | Satisfied by closure in that direction, with an explanation |
| Required positive, subtype or proven same-bearer implication | Refuse the match. Report a contradiction only if mandatory on the same patch and support |
| Possible positive in a viable alternative, unresolved bearer or mismatched support | No closure proof. Keep uncertainty visible |
| Missing field observation or missing numeric interval | Preserve unknown. Never infer zero or a measured bound |

The comparison checks the **whole candidate** for relevant positives. This prevents an unrelated sibling from hiding a mandatory or possible finding. The [Services attribution contract](https://github.com/integratedmodelling/klab-services/blob/c2b24d443173f5d7e33babbf20d09f92e1ac343c/klab.core.api/src/main/java/org/integratedmodelling/klab/api/services/Reasoner.java#L601-L608) supplies directional positive implications on a bearer. [ReasonerService](https://github.com/integratedmodelling/klab-services/blob/c2b24d443173f5d7e33babbf20d09f92e1ac343c/klab.services.reasoner/src/main/java/org/integratedmodelling/klab/services/reasoner/ReasonerService.java#L3064-L3158) follows applicable inherited and transitive implications. LAND separately tests equality and ancestry and owns the decision to close an exhaustive description.

[Rule tests](../../src/test/java/org/integratedmodelling/klab/authority/land/RuleExclusionsTest.java) check nested alternatives, cardinality, advisory clauses, deniability, participant paths, support, implications and reverse costs. [Binding tests](../../src/test/java/org/integratedmodelling/klab/authority/land/ClosedLandMediationTest.java) exercise distance, strict subsumption, Crosswalking and threshold calibration. Direct evidence still requires a finding. An IGBP broadleaf forest description can omit mangroves even where they occur.

#### Stage 2 results

The compiled actor and the provider agreed on the four new admissions. **IGBP 1, 2, 3 and 4 → WorldCover 10** each changed from unknown to compatible at distance **4**. Two steps connect the specific tree identity to `Tree`. The higher cover minimum and the canopy height requirement add one each. The alias and typed rule paths both explain that the complete candidate omits `land:MangroveStand`. The reverse directions remain incompatible. All three previous matches retain their distances.

| Set | Directions | Compatible | Unknown | Incompatible | Changed since Stage 1 |
|---|---:|---:|---:|---:|---:|
| Across legends | 2,838 | 7 | 229 | 2,602 | 4 |
| Within flat legends, excluding self | 2,274 | 0 | 106 | 2,168 | 0 |
| Self | 72 | 72 at zero | 0 | 0 | 0 |

WC 95 → WC 10 and CLC 131, 132 and 141 → WC 50 stayed incompatible. CLC 311 and 312 still lack proof of the required tree fraction on the plantation branch. With the composition fixed, an explicit mangrove finding blocked the match. A possible mangrove finding in an alternative or on a different support left the answer unknown. An explicit denial succeeded in both modes.

The isolated replay passed 172 checks, including unchanged LAND identities and ECOSYSTEM aliases. The 106 unresolved peer directions remain a strict-test failure. No new peer matches or gaps appeared. The Stage 2 record and matrix are in `imod/review/evidence/ontology--land/mediation-20261226/stage2.json` and `stage2-distances.tsv`. The offline vocabulary now counts the shortest declared hierarchy path for refinement costs. The compiled actor remains the check for implications and other inferred relationships.

### 3. Establish independent dimensions and repair structural comparisons

Use the companion `MEDIATION_DIMENSIONS.md` in the same `imod` review directory. Review every inventory row plus its ancestors, bearer and downstream uses. Assign a primary dimension, owning domain, possible replacement, source evidence and a pair of examples that vary independently. Keep specialist distinctions when removing them changes an answer. Document every deliberate simplification in the entry's notes and rule provenance.

Start with tree, built cover and water, then extend to cropland and mosaics, herbaceous and shrub cover, exposed substrates, wetlands, snow and change. For each family, change one dimension at a time and rerun the matrix.

* Test unary `DominantCover` → `ArealCoverage` for all 23 uses. Keep its converse, any percentage and arbitrary multi-argument projection unproved. [PatternComparison](../../src/main/java/org/integratedmodelling/klab/authority/land/PatternComparison.java#L131) requires compatible unary contracts in addition to a parent relation. Preserve relative quantities, order, layered overlap and temporal support.
* Separate parcel layout from management, transport geometry from use, and surface form from excavation or deposition history. Keep common spatial abstractions in `physical` and patch-specific guarantees in `land`. Check the current import graph before moving predicates. Agriculture already sits upstream of land.
* Compare the prototype fixture with `imod` before synchronizing it. The fixture supplies extra natural-vegetation parents and lacks the shared channel contract. A fixture-only success is insufficient evidence for a migration.

**Exit test.** Every change has an owner, old-to-new reference mapping and an executable positive and counterexample. No import cycles, unexplained lost answers, invalid bearer restrictions or silent namespace changes. Update dependency-ordered worldview proposals with exact base and candidate bytes for each edited domain.

#### Stage 3 local results

The candidate changes five executable definitions. The published Git document is unchanged. The two sets of definitions have separate regression checks. Source entry identifiers, aliases, source editions and the water and snow harmonization pins stay fixed. A cached `rule2:` string for a revised definition still denotes the old rule. Resolve the entry again to use the candidate definition.

Every step compared 72 self-distances, 2,274 directed pairs of distinct peers and 2,838 cross-legend directions through both source entries and typed rules. Self-distances were zero and no distinct peers matched at any step.

| Cumulative step | Incompatible peers | Unknown peers | Cross-legend matches | Cross-legend unknown | Cross-legend incompatible |
|---|---:|---:|---:|---:|---:|
| Stage 2 | 2,168 | 106 | 7 | 229 | 2,602 |
| Unary coverage, original repository definitions | 2,168 | 106 | 7 | 237 | 2,594 |
| Mixed tree layers | 2,190 | 84 | 8 | 216 | 2,614 |
| Surface form and working character | 2,190 | 84 | 8 | 216 | 2,614 |
| Water and tidal influence | 2,189 | 85 | 8 | 216 | 2,614 |

* **Trees.** All original 23 and candidate 25 unary uses of `DominantCover` entail the corresponding areal rule at cost 1 with all conditions retained. The converse fails. [CLC 313](CORINE.md#313--mixed-forest) and [IGBP 5](IGBP.md#5--mixed-forests) now use `DominantCover(Tree)`. Both of their positive crown-share constraints remain mandatory. Leaf form and seasonal habit are independent. The former pair of named slots is no longer available for positional bindings. No published participant used one. IGBP 5 now supplies WC 10 at distance 4. WC 10 supplies neither the tall closed canopy nor the measured mixture. CLC 313 has a plantation route using stem density that cannot supply a patch fraction. The three experimental tree dependencies now admit 9, 6 and 5 classes respectively.
* **Built surfaces.** A constructed footprint may be permeable. Corridor layout, facility type, use and sealed fraction remain distinct. CLC 131 and 132 use `SurfaceCut(EarthMaterial)` and `SurfaceAccumulation(DiscardedMaterial)` with the original required site attributes. Neither working proves built cover. The old heads remain readable. Their legacy argument meanings have no automatic unary conversion. CLC 111 and 112 still supply IGBP 13 at distance 3. Destination implications remain for Stage 4.
* **Water.** CLC 522 now uses the same `LinearChannel(FlowingWater)` as 511 with both `RiverMouth` and `TidalInfluence`. Width and tidal setting vary independently. Marine location supplies surface water, with salinity tested separately. The barrier in 521 and containment in 422 are distinct from coastal setting and salt production. The fixture shares the real channel contract and no longer infers natural origin from wet habitat.
* **Scope.** These qualifications describe the same `CoverPatch` on the reference support. General spatial form stays in `physical`. A transport facility, flow process or water body as an individual would require a different bearer. No additional import is needed.

**The strict peer test remains red.** Of 85 unresolved directions in 58 unordered pairs, 47 are CORINE, 18 IGBP and 20 WorldCover. Only 46 directions have exact disjointness proofs. Another 2,143 fail on missing coverage. The earlier guard caught 14 newly unresolved directions. Eight dominant covers now supply the generic component in CLC 142 but lack evidence of sport or leisure. CLC 313 supplies vegetation without the urban use required by 141. IGBP 1–4 lack the shares required by 5. CLC 511 lacks the two attributes required by 522. Conversely, 35 previous unknowns now lack required coverage. These changes do not license a peer match. The [candidate list](../../src/test/resources/land-peer-unknown.tsv) and [original-definition list](../../src/test/resources/land-published-peer-unknown.tsv) allow only the reviewed unknowns at distance -1. A previously unresolved direction that becomes compatible still fails.

The [audit](../../src/test/java/org/integratedmodelling/klab/authority/land/LandMediationAudit.java) verifies the five pairs of reviewed digests in the [rationale file](../../src/main/resources/catalogs/land-rule-rationales.json). Crosswalking keeps the reviewed explanation for either digest. An arbitrary edit does not inherit it. The corresponding `imod` review records the detailed mapping, source checks, per-step changes and matrix in `review/bootstrap/ontology--land/STAGE3.md` and `review/evidence/ontology--land/mediation-20261226/`.

**Validation.** The Stage 3 component run passed 196 tests including the candidate audit. The original repository audit also passed. Private Resources and Reasoner checks passed on bootstrap (96) and full restore (145). The actor, source aliases and typed paths agree across the complete matrix. All 148 model-resolution probes agreed with admission, including all 135 directions whose decision or cost changed. All 69 ECOSYSTEM aliases retained their `ENTRY_ONLY` behavior. No live model or external data source was run. The separate strict run reported precisely the 85 gaps above.

#### Parcel and vegetation review

Revision 2 builds on the verified first candidate. The original source entries, all eight admissions and every admitted distance are unchanged. The table counts directed comparisons. All 72 self-distances are zero and there are no matches between different classes of one legend.

| Cumulative step | Incompatible peers | Exact contradictions among them | Unknown peers | Cross-legend matches | Cross-legend unknown | Cross-legend incompatible |
|---|---:|---:|---:|---:|---:|---:|
| Revision 1 | 2,189 | 46 | 85 | 8 | 216 | 2,614 |
| Cultivated parcels and mosaics | 2,198 | 48 | 76 | 8 | 222 | 2,608 |
| Herbaceous and shrub cover | 2,196 | 48 | 78 | 8 | 224 | 2,606 |

**Cultivation.** CLC 211, 212 and 221–223 use the same unary `ParcelCoverage` head. Arable land may be fallow. Established perennial crops carry the planting distinction. WC 40 tests annual crop occupation, harvestability within a crop cycle and the greenhouse exclusion. Its definition no longer presumes a mapped parcel boundary. CLC 211 requires the principal rainfed case and excludes regular irrigation. An idle channel or an occasional sprinkler is insufficient evidence of regular supply. CLC 212 still needs fixed works as well as regular delivery. The irrigation exclusion establishes two exact contradictions. Comparing crop components closes another twelve directions between arable land and permanent plantations.

**Mixtures.** CLC 241 requires both uses within a parcel. CLC 242, 243 and IGBP 14 describe adjacent units. An experiment making both relations specializations of area coverage produced 139 unresolved peer directions. We discarded it. Both remain distinct horizontal configurations. The `FruitParcelFraction` numerator excludes vineyards and olive groves. This prevents a broad ICC fruit concept from supplying orchard evidence for a vineyard. IGBP 14 supplies the agricultural and natural slots in CLC 243, but neither a patch fraction for natural cover nor a maximum parcel area follows from the cropped fraction and fine grain.

**Grass and scrub.** CLC 231 now supplies a dominant graminoid layer, with `PersistentSward` and the existing alternatives of grazing, forage mowing or strong disturbance. Natural herb and shrub components also refine natural vegetation in the worldview. Annuality, wet habitat, low stature and hard leaves do not establish origin. CLC 322 admits maintained lowland heath alongside climax scrub. CLC 322 and 323 explicitly exclude conversion by young forest planting. Regrowth alone does not establish that conversion. Positive and negative evidence in the [field tests](../../src/test/java/org/integratedmodelling/klab/authority/land/LandCoverPrototypeTest.java) stays three-valued.

**Interoperability.** The new `cover-dependencies.tsv` probes test all 72 source aliases and all 72 canonical definitions per target. Seven classes supply general cropland, six herbaceous cover and five shrub cover. Each of these targets draws from all three legends. A mixed agricultural and natural mosaic accepts both CLC 243 and IGBP 14. None of the probes registers a new catalog. The [audit](../../src/test/java/org/integratedmodelling/klab/authority/land/LandMediationAudit.java) pins the full admitted sets.

**Strict gaps.** All seven new unresolved peer directions were reviewed. Five parcel classes and CLC 231 can establish surface presence for CLC 142 but lack its recreational use. CLC 231 also lacks the urban setting and use for CLC 141. The strict run still finds 40 CORINE, 18 IGBP and 20 WorldCover unresolved directions. These touch 58 unordered pairs, the same count as before. Cross-legend uncertainty increases by eight directions without losing an answer. The five CORINE parcel classes lack the 60% cropland guarantee in IGBP 12. WC 40 lacks the use evidence for CLC 142. CLC 231 and WC 40 retain distinct year and crop-cycle supports. The guarded matcher does not conflate these clocks.

**Revision 2 verification.** The 200-test candidate run and a separate pinned Git audit passed. Both proposal schemas and the base and candidate binding passed. The private actor passed 96 bootstrap and 285 restored checks. All 72 synthetic k.IM dependencies resolved. All 118 focused comparisons agreed with authority admission, including all 29 changed directions and their reverses. All 69 ECOSYSTEM aliases retained their prior behavior. The strict regression option still reports the 78 unresolved peer directions.

The revised inventory, per-step changes, comparison matrix and compiled replay record are in the `imod` review, starting at `review/bootstrap/ontology--land/STAGE3B.md`.

#### Substrates, wetlands, snow and change

Revision 3 changes CLC 213, 324, 333, 334 and 423 and WC 95. The snapshot now has 20 revisions against the pinned Git definitions. CLC 332 and IGBP 16 retain their rule IDs. Their [new directional proof](../TYPED_RULES.md#minimum-area-from-an-included-footprint) works on the original definitions as well. No stored source entry changed.

| Cumulative step | Exact conflicts within legends | Missing coverage only | Unknown peers | Cross-legend admissions | Unknown across legends |
|---|---:|---:|---:|---:|---:|
| Revision 2 | 48 | 2,148 | 78 | 8 | 224 |
| Exposed substrates | 48 | 2,148 | 78 | 9 | 223 |
| Wetlands | 50 | 2,146 | 78 | 9 | 223 |
| Snow | 50 | 2,146 | 78 | 9 | 223 |
| Change | 52 | 2,146 | 76 | 9 | 225 |

All 72 self-comparisons gave zero in each step. No distinct peers matched. The sole new admission, CLC 332 to IGBP 16 at cost 2, preserves all eight earlier admissions and costs. The strict test still fails on 38 CORINE, 18 IGBP and 20 WorldCover directions, involving 57 unordered pairs.

* **Exposed ground.** The rock minimum proves the smaller barren-ground minimum on the same footprint. The independent strict vegetation cap also holds. This does not satisfy WC 60's annual maximum. CLC 333 excludes young afforestation even if live vegetation is sparse.
* **Wetlands.** A broad flooded and exposed phase dependency accepts CLC 213, CLC 423 and WC 95. The first experiment left the rice and flat rules unresolved. The open shore interpretation now excludes managed arable production and a diagnostic mangrove stand. It permits scattered halophytes. Both conflicts are explicit. A field subject to tidal flooding can still be managed for rice. CLC 213 and WC 95 are unresolved in both directions.
* **Snow.** CLC 335, IGBP 15 and WC 70 all supply snow or ice presence. Only CLC 335 supplies WC 70. All native thresholds, clocks and harmonization pins are unchanged.
* **Change.** CLC 324 and 334 share a woody trajectory and conflict over a diagnostic fresh scar. The new mandatory observation in CLC 324 also exposes its reference-year support. This differs from WC 40's crop cycle, so both comparisons become unresolved. No additional cross-legend matches follow.

**Compiled validation.** The text form of a branch with two positive attributes and denials could attach one modifier to another. LAND now uses [typed joint validation](../TYPED_RULES.md#joint-validation-of-qualifications) and checks that every modifier survives. This caught a dropped finding on CLC 211 and a dropped exclusion on WC 50. Regular irrigation and waste disposal now have separate lexical roots with explicit inheritance from their existing parents. The original CLC 211 and WC 50 rule identities and all matrix decisions were preserved.

**Checks.** All 214 tests including the staged audit passed. The independent Git audit passed. On that input CLC 332 to IGBP 16 raised admissions from seven to eight. All 99 unresolved peer directions on the published definitions stayed unchanged. The isolated compiled comparison agreed with all 5,112 exact proofs from the offline audit.

See `imod/review/bootstrap/ontology--land/STAGE3C.md` for the source audit, the per-step changes, verification results and remaining gaps.

### 4. Audit implications and connect facts to coverage

**Local candidate, 26 December 2026.** A required finding on the patch can supply one material in a general areal request. The [coverage proof](../TYPED_RULES.md#material-presence-from-a-patch-finding) uses the Reasoner's directional predicate contract. It preserves the rule's original participants, composition, quantities and identity. The [regression cases](../../src/test/java/org/integratedmodelling/klab/authority/land/ImpliedCoverageTest.java) check positive and negative directions.

* **Built surfaces.** Only residential fabric with a sealing footprint retains the implication to impervious surface. Service, industrial and transport uses can cover unsealed ground. This also removes the inherited claim for their children. See the [CLC 121 examples](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-121.html). CLC 111 and 112 still supply their own fractions. WC 50 cannot supply the IGBP 13 threshold.
* **Other patch findings.** Arable cultivation supplies cropland, including through paddy rice. Urban green space supplies vegetation, persistent sward supplies graminoids and perennial snow or ice supplies frozen cover. Moss and lichen each supply cryptogams. Mangrove stands supply salt-tolerant vegetation. Permanent inundation supplies surface water. Regular flooding implies flood susceptibility, a qualification that supplies no material.
* **Interoperability.** Three more answers across 14 general cover probes. CLC 213 supplies cropland, WC 95 supplies salt-tolerant vegetation and IGBP 11 supplies surface water. No detailed class is gained or lost. CLC 213 → IGBP 12 and WC 95 → CLC 421 become unresolved. They still lack the required fraction and sea flood exposure respectively. IGBP 11 still lacks the permanent water area required by IGBP 17.
* **Consistency.** All 72 self-distances stayed zero. All 2,274 distinct peer decisions and all nine cross-legend admissions with their costs were preserved at each step. The strict test still reports 76 unresolved peer directions. Missing coverage alone accounts for 2,146 further peer directions. Only 52 directions have an exact contradiction.

See `imod/review/bootstrap/ontology--land/STAGE4.md` for the whole-worldview inventory, separate checks against the published definitions, compiled replay and the remaining post-observation limitation. The 20 changes to published definitions remain the Stage 3 overlay. Stage 4 changes no canonical definition.

### 5. Revise the 72 native interpretations in small batches

**Local candidate, 26 December 2026.** Thirteen further rule revisions close the remaining peer gaps together with [the comparison changes](../TYPED_RULES.md#incompatibility-in-an-exhaustive-definition). The [audit](../../src/test/java/org/integratedmodelling/klab/authority/land/LandMediationAudit.java) replays each group against the pinned Git entries. The matcher never reads the batch labels. Every row below retains 72 zero self-distances and all nine cross-legend matches. No distinct peers matched.

| Rules and comparison in use | Unresolved peer directions | Exact peer contradictions | Cross-legend unknowns |
|---|---:|---:|---:|
| Stage 4 | 76 | 52 | 227 |
| Stage 5 comparison and ontology, Stage 4 rules | 13 | 52 | 61 |
| Add CORINE 123, 141, 311, 312 and 511 | 9 | 58 | 61 |
| Add IGBP 1–4, 9, 11 and 14 | 2 | 72 | 61 |
| Add WorldCover 30 | 0 | 76 | 61 |

* **CORINE.** Use the defining site function to separate ports from airports and parks from sports facilities. A channel can be tidal or at a river mouth, but a tidal mouth falls under 522. The stem-density branch no longer requires a plantation for 311 and 312. The plantation limitation stays in 313. The Stage 3B parcel and managed heath corrections remain in 242 and 322. [CORINE decisions](CORINE.md)
* **IGBP.** Give the mixed class its inclusive 40–60% seasonal crown-share band. Requiring over 60% of the corresponding habit in codes 1–4 increases their WC 10 cost from 4 to 5. Assign exactly 30% tree cover to 8, and exactly 60% cropland to 12. Cap wetland below 60% total water. Water class 17 still requires at least 60% permanent water. A site at the total-water endpoint can therefore remain unclassified. These are local interpretations. [IGBP decisions](IGBP.md)
* **WorldCover.** Grassland excludes both permanent and regular inundation. Wetland can qualify through either. The annual crop rule keeps its independent harvestability clock. [WorldCover decisions](WORLDCOVER.md)

The strict check now requires `INCOMPATIBLE` at −1 for all 2,274 distinct peer directions without exceptions on the current seeds. Of those, 2,198 depend on missing coverage and 76 have exact contradictions. Of the 2,838 cross-legend directions, 9 match, 61 remain unresolved and 2,768 refuse. The 166 new refusals all concern missing coverage. The 14 general cover probes and three tree probes keep their previous answers.

Use `-Dland.stage5=true` to apply the full 33-definition overlay to the pinned Git file. Use `-Dland.steps=true` to run the intermediate matrices as well. The final proposed codelists are written to `target/land-stage5-codelists.json`. The unmodified published definitions are a separate audit. Only historical inputs can use the historical unresolved-pair lists. See `imod/review/bootstrap/ontology--land/STAGE5.md` for the migration and verification evidence. No Git publication is implied.

### 6. Build the hierarchical dependency catalog

Extend the tree experiment to sealed cover, open water, cropland, herbaceous cover, shrubs, snow, bare substrate and wetlands. Select useful parents from actual model questions. Put numerical or use-specific refinements in children. Keep compound dependencies composable across dimensions. Provide a plain-language meaning and a rejecting case for every node.

Register a separate opt-in catalog and namespace in a candidate binding. Schema 4 `classParents` describes entry ancestry. [RULES aliases](../../src/main/java/org/integratedmodelling/klab/authority/land/LandAuthority.java#L233) require executable definitions, so test each direct and transitive child → parent proof, detect cycles and accidental canonical duplicates, and check reverse and sibling counterexamples. Exercise a k.IM dependency against sources from each legend. A WC 10 input should resolve a shared tree parent while leaving CLC 311 versus 312 undecided.

**Exit test.** Report by dependency which legends supply at least one class, which classes qualify, rejected controls, unresolved causes and required extra observations. Aim for every core parent to have support in all three legends where defensible. Report genuine gaps. A parent matching everything fails the negative controls.

#### Stage 6 local results

The [catalog and reproduction guide](DEPENDENCIES.md) covers the new opt-in namespace `land.dependencies`.
The [executable seed](../../src/main/resources/catalogs/land_dependencies_v1.yaml) uses existing IMOD declarations. The active worldview continues to select the original three lists. The test emits a separate binding and matching codelists for private validation.

| Independent selection | Nodes | Directional admissions | Source codes covered | Requests served by all legends | Unresolved flat peers |
|---|---:|---:|---:|---:|---:|
| Core cover and wetness | 14 | 107 | 54 | 11 | 0 |
| Add refinements | 32 | 165 | 54 | 14 | 0 |
| Add arrangements and uses | 48 | 187 | 72 | 14 | 0 |

All 31 direct and 22 transitive parent inclusions hold on the rules themselves. The only internal matches are these and the 48 zero-distance self comparisons. Fourteen requests have at least one contributor from every legend, thirteen from two, and twenty-one from one. The 48 negative controls all hold. Full source coverage does not guarantee that each model can use every classification.

The 72 native rules and nine cross-legend matches retain their definitions and costs. Of the 61 previously unresolved directions one now fails on missing coverage. IGBP 11 supplies a surface component for CLC 142 through permanent inundation but lacks both defining leisure and sport uses. WC 95 supplies the same generic component through its mangrove finding and still fails the use requirement. The three flat classifications remain fully separated. The Stage 5 endpoint decision for IGBP 11 and 17 was accepted for this run.

**Independent transfer test.** Freeze the Stage 6 requests and compare a separately interpreted US NLCD edition with the [flat-legend transfer audit](DEPENDENCIES.md#testing-an-independent-classification). Decide edition, spatial scope and inclusion of regional classes before interpretation. Save the first result before changing any requests. Check that the best matches preserve meaningful distinctions, as well as counting classes with a match.

### 7. Verify integration, then assess transfer to ECOSYSTEM

**LAND instrumentation.** The [Reasoner audit tab](AUDIT.md) separates accepted rules, repository preview, isolated bundled review and the frozen comparisons. It covers the five executable catalogs and records the six additional direct comparisons involving NLCD. The original three NLCD coverage gaps and 23 peer failures remain in the frozen view. The [five-catalog review](PILOT_REVIEW.md) resolves them in the executable rules. Class-level evidence and observation-level integration have separate acceptance criteria.

**First integration question.** The Stage 6 actor confirmed all 187 shared-class admissions for native values. For each of those same pairs, `resolves(nativeRequest, sharedModel)` passed and `resolves(sharedRequest, nativeModel)` failed. This follows the [resolver order](#candidate-replay-and-resolver-boundary). Verify an actual classified observation in a dependent model. Distinguish discovering a model of the classification from admitting a particular observed code, and test that a mapped value alone cannot fabricate a more specific observation. Preserve directionality in LAND.

At each stage run the existing component suite, the pinned audit and the model probes. Before integration, rebuild a private Resources and Reasoner candidate from the complete worldview, matching ODO and frozen provider bytes. Check logical consistency, unsatisfiable classes, diagnostics, alias and snapshot roundtrips, UI explanations and actual model resolution. Compare `imp.data.land.eu`'s CORINE accounting model with its own classifier and test the isolated `imod/tests/land-entry-authority` example under its separate binding. Preserve ECOSYSTEM identities and equivalences. Reuse only independently validated mechanisms when planning its later rule catalog.

## Reproduction and limits

Run from the authority checkout with JDK 21, Maven and matching k.LAB snapshots. Use a local checkout of the [configuration repository](https://github.com/integratedmodelling/klab.configuration.v1/tree/2929e0bac2159dde7fdab48b8cabd322d6f8b721) at the pinned revision. The following PowerShell example uses the standard local worldview path and assumes a sibling configuration checkout.

```powershell
$ontology = "$HOME/.klab/services/resources/workspaces/imod/src/land.kwv"
$lists = "../klab.configuration.v1/authorities/klab.authority.land/imod/LAND/codelists.json"
mvn test
mvn "-Dtest=LandMediationAudit" "-Dland.ontology=$ontology" "-Dland.codelists=$lists" test
mvn "-Dtest=LandMediationAudit" "-Dland.ontology=$ontology" "-Dland.codelists=$lists" "-Dland.stage5=true" "-Dland.requireDisjoint=true" test
```

The first audit uses the repository definitions as supplied. The second requires the 33 original hashes, replaces only those definitions in memory and writes a local `target/land-stage5-codelists.json` for isolated replay. It leaves the input repository alone. Both audits use the current local ontology and write `target/land-audit/`. The `directions.tsv` file records both routes, exact status, missing coverage and unmet rule requirements. `within-catalog.tsv` reports every ordered pair of distinct peers. `rules.tsv` contains canonical codes. `concepts.tsv` gives the reference inventory. `trees.tsv` and `cover-dependencies.tsv` give the three tree and fourteen other cover probes. The test expects the three pinned catalogs and a definition for each entry.

The second audit enforces strict peer incompatibility and saves the staged catalog. The regular regression suite checks the current seeds against the bundled vocabulary with the same strict requirement. It writes `target/bundled-within-catalog.tsv`. The two historical lists of unresolved directions apply only when replaying earlier inputs. Add `"-Dland.steps=true"` to that audit to also save the comparison-only, CORINE and IGBP matrices in `target/land-step-0`, `target/land-step-1` and `target/land-step-2` respectively.

### Stage 0 integration inputs

The isolated integration check was a separate run. A private copy of `imod/tests/cycle-quantities/CycleWorldCheck.java` used the current persistent capture reader in place of its historical adapter. It loaded the current sources with the project's `M49CompositionSourceLoader`, injected service instantiators, pinned TAXA's `latest` to the captured release 317069, and ran `AuthorityRepositories.freeze` against the local Git mirror with its head fixed at the examined commit. A first replay without the release pin correctly rejected TAXA. No integrity check was disabled. The Resources and Reasoner lifecycle was isolated from the installed services.

The private build admitted 26 ontologies, two strategies and seven authority bindings. Bean and logical validation returned `VALID`, with no reported diagnostics or unsatisfiable named classes. In this build `ResidentialFabric` implied `ImperviousSurface` on `CoverPatch` and the reverse failed. All 100 replay checks passed. The two k.IM model files passed standalone syntax parsing. The checks did not execute external data models, query the serving Reasoner's accepted generation or establish that a deployed service uses these revisions.

The private replay results, source hashes and a compact rule distance matrix are in `imod/review/evidence/ontology--land/mediation-20261226/`. The matrix stores provider distances, before any HTTP matcher scaling. The Stage 0 component run including the opt-in audit passed 172 tests.

| Input | Revision or SHA-256 |
|---|---|
| Authority before this audit | `babb8fa5efe2d81cc3e0cedc6b2d9384052f404c` |
| Worldview `imod` 1.0.0 | `a2306af3ee7fa7db28030f8a9dfd58497194d362` |
| Services checkout, develop | `c2b24d443173f5d7e33babbf20d09f92e1ac343c` with pre-existing local changes. Replay used the existing Resources test classpath and installed snapshots |
| Git configuration | `2929e0bac2159dde7fdab48b8cabd322d6f8b721` |
| LAND Git blob | `497fee2378ae55c1cf59c7d852bb39d002fec0a1` |
| `land.kwv` | `569c077e04ae4081b990dd4c15538e54d81d8efce50ae2a059ec5df227a6547d` |
| `ecology.kwv` | `68511774557ab0ef7cc0710c7f9880a1431d0f7892bd61ccf9851ccfb2f620ac` |
| ODO 0.2.2 | `008d603a91eb345c4c4e69e8a90267c0f74d39f56a24373e5e9cc5ba251ea549` |
| Local authority capture | `c7bfee7ce68366fb62f0c42c53e7312c796ba82927b46be2d9ab595d99d3420d` |
| Captured LAND component | `6ad8522ddb4b50e05a61775f4992ac1318b6db079c4afcd656677d82a20fcc50` |

This is a first audit of executable definitions. The WorldCover exclusions were checked against [Table 3 of the 2021 product manual](https://esa-worldcover.s3.eu-central-1.amazonaws.com/v200/2021/docs/WorldCover_PUM_V2.0.pdf#page=15). For MODIS, the audit uses the repository's [IGBP interpretations](IGBP.md). The linked Collection 6.1 guide was inaccessible during this review. A full source-by-source revalidation remains in stage 5.
