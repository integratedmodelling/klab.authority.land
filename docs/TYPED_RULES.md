# LAND expanded rule reference, schema 2

The LAND language reference introduces the composition syntax and works through a complete expanded
rule for CORINE continuous urban fabric. This reference gives the field contracts, identity encoding
and evaluation semantics used by the land-cover and ecosystem catalogs. [LAND rule language](../README.md#pattern-language)

## Examples and codelist

The opt-in ECOSYSTEM catalog
[`ecosystem_rules_pilot`](../src/main/resources/catalogs/ecosystem_rules_pilot.yaml) contains six
complete envelopes. These **invented fixtures** illustrate distinctions found in the existing
classification assessments. They do not replace the original pilots or assert official refinements.

| Alias | Source-class inspiration | Implemented example |
| --- | --- | --- |
| `AcidBeechSoilRule` | EUNIS 2021 T17 | Soil participant; invented annual-mean pH upper bound, strictly below 5. |
| `NonAcidBeechSoilRule` | EUNIS 2021 T18 | Soil participant; invented inclusive pH interval [5,8]. |
| `ChemosyntheticAlternativesRule` | GET 2.1 M3.7 | Any of vent, seep or organic-fall settings; they are not three required co-occurring components. |
| `PyricForestRule` | GET 2.1 T2.6 | Canopy attribute, regeneration process, semantic relationship and advisory recent-fire event. A recent fire does not define a pyric regime. |
| `SeasonalMarshCycleRule` | GET 2.1 TF1.4 | Invented 3:1 phase-duration profile, temporal relation and separate invented annual six-month inundation bound. |
| `SeagrassDiagnosticsRule` | GET 2.1 M1.1 | Invented two-of-three diagnostic group with attribute, realm and role; bearer inference and role context remain explicit obligations. |

All numeric bounds, observation supports and modalities in this new catalog are experimental. In
particular, the pH split is not an adopted EUNIS definition. The duration ratio cannot establish a
calendar period. Original GET/EUNIS source provenance remains in the earlier catalogs and reference
indexes. The additional
[`ecosystem.rules.seed.kwv`](../src/main/resources/vocabularies/ecosystem.rules.seed.kwv) is an invented
typed vocabulary, not a claim of validated worldview consistency.

Select this catalog independently:

```text
identity EcosystemClass requires authority ECOSYSTEM {
    urn: "klab.authority.land",
    domain: "ECOSYSTEM",
    catalogs: ("ecosystem_rules_pilot"),
    codelists: { ecosystem_rules_pilot: "ecosystems.rules" }
};
```

In this source-entry binding an alias such as `ecosystems.rules:ChemosyntheticAlternativesRule`
identifies the pinned catalog entry. A `RULES` binding additionally requires every selected rule
to validate against the compiled worldview, including its bearer and evaluator obligations.
The [local `imod` LAND binding](landcover/README.md#connect-a-worldview) selects four source legends and the shared dependency hierarchy in `RULES` mode. The [hosted rule example](landcover/LIVE_REASONER.md) covers the original three legends.

## Representation

[`PatternRule`](../src/main/java/org/integratedmodelling/klab/authority/land/PatternRule.java) is an
immutable record. Its fields are:

| Field | Contract |
| --- | --- |
| `schemaVersion` | Exactly 2 for a rule envelope. |
| `composition` | An existing configuration/identity expression. Order and marks retain their original meaning. |
| `participants` | Local IDs, zero-based argument paths and explicit bearer concept or `null` for deferred inference. Empty path `[]` selects the root. |
| `profiles` | Configuration path, pinned interpretation identifier, quantity measure, order interpretation, support and exhaustiveness. |
| `criteria` | One typed criterion or recursively nested logical group. |
| `provenance` | Source, source code and review note; external to defining identity. |

Participants identify **occurrences** in the composition. Distinct paths can refer to the same
concept while retaining separate constraints. IDs and paths must be unique; an invalid path or
unbound criterion reference is rejected. Several criteria can refer to the same participant.
Profiles must identify unique configuration nodes. A profile's measure may be AREA, VOLUME,
DURATION, COUNT, BIOMASS or OTHER; OTHER's detailed interpretation belongs to its pinned profile.
Ordering may be DECLARED, SEQUENCE or CYCLE. The structure alone does not prove temporal causation,
recognize cycle rotations or supply a duration evaluator.

Every criterion has an explicit `kind`:

| Kind | Required meaning |
| --- | --- |
| `qualification` | Participant, declared predicate type (IDENTITY/ATTRIBUTE/REALM/ROLE), predicate reference, expected presence and support. |
| `constraint` | Participant, numeric quality observable, unit, nullable lower/upper decimal bounds, explicit inclusivity and support. At least one bound is required. |
| `durationWhere` | A numeric `condition`, outer `support`, elapsed-time `unit` (s, d or month), `windowLength`, positive `minimum` and `minimumInclusive`. The inner and outer spatial support must agree. Evidence must span the declared window, which may contain gaps. |
| `relationship` | Source and target participants, SEMANTIC/SPATIAL/TEMPORAL type, relation concept or pinned evaluator identifier and support. |
| `occurrent` | Participant, EVENT/PROCESS type, concept, expected presence and support. This is occurrence evidence, not a complete recurrence/regime model. |
| `group` | ALL, ANY or AT_LEAST; AT_LEAST alone takes `minimum` in 1..child count. |
| `typical` | An advisory criterion and explanatory note. It cannot decide membership. |

Support always states `space`, `time` and `aggregation`. These are application/profile identifiers,
not implicit defaults or automatically inferred observation extents. `typical` may stand alone or
occur under ALL. It is rejected inside ANY/AT_LEAST branches, where treating an advisory item as
true could otherwise admit a class. Duplicate logical children are rejected, including duplicates
discovered during canonicalization. No general negation-as-failure operator is provided.

An excerpt of the soil fixture illustrates explicit interval endpoints:

```yaml
criteria:
  kind: constraint
  participant: soil
  observable: "ecosystem.rules.seed:SoilPH"
  unit: "1"
  minimum: null
  minimumInclusive: false
  maximum: 5
  maximumInclusive: false
  support:
    space: habitat-patch
    time: reference-year
    aggregation: annual-mean
```

This excerpt needs its envelope and declared participant; see the catalog for full runnable fixtures.

## Validation and API

```java
PatternCatalog examples = authority.getCatalogs().get("ecosystem_rules_pilot");
PatternRule rule = examples.entries().getFirst().rule();
RuleValidation validation = authority.validateRule(configurationId, rule);
String code = PatternRuleYaml.canonical(validation.rule());
Authority.Identity identity = authority.resolveIdentity(configurationId, code);
PatternComparison comparison = authority.compareIdentities(configurationId, code, otherCode);
```

`RuleSemantics` extends the old semantic-access interface without changing existing implementations.
It adds typed reference resolution, numeric observable resolution, combined attribution, observable/
bearer/unit binding and relationship endpoint checks. `ReasonerPatternSemantics` implements these
checks through the loaded Reasoner and retains its worldview/revision guards. Required positive
attributions on a participant are checked together with its composition identity when that path
identifies an identity leaf. Configurations remain distinct from their constituents.

`RuleValidation` returns the checked rule, resolved dependency references and outstanding obligations.
Wrong types, inconsistent required attributions, invalid units/bindings and unresolved concepts fail
validation when the host reports them. Required ALL/ANY attribution combinations are checked
jointly per participant (up to 64 alternatives). An excluded deniable attribute supplies its
worldview negation for that check. A missing bearer, unevaluated cardinality/advisory attribution,
unsupported negation,
role context, occurrent contextual binding or profile/relation evaluator remains an explicit obligation.
Automatic least-generic-bearer inference, full branch satisfiability and evaluator discovery are not
implemented. An individually valid predicate is not proof that every branch is jointly satisfiable.

`ready()` means the rule has satisfied its validation and binding obligations. In a direct
authority binding, an identity description lists any outstanding obligations. A host can inspect
these through `validateRule`. Materializing expanded rule identities requires `RuleSemantics`.
Composition patterns use `PatternSemantics`.

Catalog schema 2 adds an optional inline `rule` field to entries. `expression` remains required and
must equal the envelope's composition. Schema 1 is unchanged and rejects the additional key. Catalog
IDs/aliases stay separate from canonical identity codes. Catalog schema 3, used for the four land-cover
legends, can take the composition directly from the entry's `rule`. The [shared LAND requests](landcover/DEPENDENCIES.md)
use schema 4 for explicit class parents. The expanded rule uses schema 2 in all three catalog formats.
Legacy Java entry constructors remain valid.

## Canonical identity and transport

`PatternRuleYaml` reads data-only YAML/JSON with strict duplicate-key, unknown-property and scalar-type
checks. Every record field must be supplied; deferred fields are explicitly null. Input is limited
to 128 KiB, parser nesting to 96, criteria nesting to 32, total criteria to 1024, participants/profiles
to 128 each and group arity to 128. Composition retains its existing tighter limits. Decimals have
bounded precision/scale and never pass through binary floating-point comparison.

The canonical provider code is `rule2:` followed by compact JSON. Canonicalization sorts object keys,
sorts commutative logical children, assigns participant IDs by their composition paths and orders
profiles by path. It normalizes decimal spelling and excludes source provenance and advisory note
text. It preserves composition order, branch structure, typed criteria, bounds, units, support and
profile interpretation. Full semantic equivalence is not a general canonicalization algorithm:
equivalent observable spellings or independently equivalent logical formulas may still have distinct
codes and require comparison. Changed defining constraints cannot collapse into the old composition-only
identity. Unused participant/bearer declarations also remain identity-relevant.

The normal SHA-256 concept naming and escaped Authority locator still apply. Shared
`AuthorityIdentitySyntax` now permits bounded complex codes up to 131072 characters, allowing full
rule definitions to round-trip without relying on a transient hash registry. This requires the
updated sibling API; see the [shared patch handoff](patches/README.md).

## Comparison through normal Reasoner distance

LAND implements the shared `Authority.semanticDistance(configurationId, targetId, candidateId)` hook.
Exact equivalence returns COMPATIBLE/0. A proven refinement costs one in open mode. Complete
coverage also counts hierarchy steps and additional criteria. Optional [fuzzy mediation](../README.md#fuzzy-mediation) adds relative-quantity containment
or explicitly configured alpha-cut admission. Overlap alone does not admit a candidate, and UNKNOWN
does not assert ecological disjointness. The exact APIs below remain policy-independent.

`RuleComparison` proves a limited set of implications: existing composition refinement, identical
participant/bearer declarations and profiles, same-support/unit interval containment including
open/closed endpoints, positive predicate specialization, and sound ALL/ANY implication rules.
AT_LEAST comparison currently requires identical structure. Advisory descriptions do not impose
membership obligations. Different measures/supports, arbitrary unit conversions, different profile
interpretations, mixed expression/rule identities or unsupported logic produce UNKNOWN.

When the loaded Reasoner proves a contextual predicate implication, a positive attribute, identity
or realm qualification can establish another positive qualification on the same participant and
support. This needs an explicit concrete bearer and applies only to typed rule comparison. It
does not expand alternative source branches, add observations, confer roles, alter the
composition-only matcher, or change source
catalog membership. When calculating a refinement cost, a mandatory finding already implied by
another mandatory finding on that participant is not counted twice.

The [shared distance contract](../../klab-services/docs/AUTHORITY_DISTANCE.md) describes normal matcher
dispatch for identity heads, traits and modifiers, bridge isolation, fail-closed errors and capture
restrictions. The typed shared result preserves UNKNOWN versus INCOMPATIBLE; normal integer Reasoner
matching maps both to a rejected candidate. Existing providers' UNSUPPORTED default retains hierarchy
matching. Disjoint required intervals or opposite required findings on the same root patch
can prove INCOMPATIBLE. Alternative and advisory criteria cannot supply that proof.

The worldview can calibrate required numeric bounds on the root patch through the authority's
`mediation.thresholdTolerances`. Calibrated distance compares allowed observations at an alpha cut.
Exact subsumption and the evidence evaluator use the endpoints in the effective rule. The [LAND guides](landcover/README.md) document local interpretations of shared boundaries. [Worldview calibration](../README.md#calibrating-published-thresholds) · [Mediation specification](MEDIATION.md#measured-thresholds)
Distance is uncached, and the shared matcher bypasses
aggregate distance caches while authorities are configured pending a policy-revision contract.

### Joint validation of qualifications

A rule consisting of a single advisory positive attribute on the root participant has
no required branch. LAND checks that example on its own bearer. It supplies no asserted
fact, denial, implication or membership threshold. Nested, negative and conditional
examples retain their validation obligations. The [shared LAND catalog](landcover/DEPENDENCIES.md)
uses this form to illustrate requests that require only a composition.

For a branch with several predicates the LAND adapter builds one typed observable on
the explicit bearer. Each trait and role is attached directly to that bearer. The
adapter checks satisfiability and verifies that every requested predicate is present
on the result. This matters when an expression mixes attributes with denials, or
when adding a trait could replace a previous member of the same family. All
conjuncts stay in scope for each alternative. A rejected joint assertion cannot pass
by validating its predicates in isolation.

### Material presence from a patch finding

An alternative-only target can anchor a request if every alternative identifies the
same root participant and all supports agree with the source witness. This allows
inundation to establish a material for the wet-ground request without choosing a
hydrological alternative on the source's behalf. Only a mandatory positive source
finding can establish the material through implication. The target criteria still
have to be proved independently.

When ordinary composition comparison cannot prove a direction, LAND can use the host's
`impliesAttributedPredicate` on a mandatory positive patch finding. For example,
`PaddyRiceCultivation` inherits the consequence of `ArableCultivation`. This can prove
`land:ArealCoverage(land:Cropland)` for that patch. It leaves an additional cropland
fraction test outstanding. The explanation identifies the finding, material and support.

* Both rules must use the same single concrete root `land:CoverPatch` and no profiles.
  The source must have flat unmarked arguments. The target must ask only for areal
  presence of one unmarked `land:SurfaceComponent` or descendant. A configuration
  with several materials can supply an independent patch finding.
* The finding must be required directly or through conjunction, with `patch-character`
  support. Qualifications share its full support and measurements share its space
  and time. A sole advisory measurement can specify the request window in a general
  dependency. Advisory evidence, alternatives, roles, absence and reverse implication
  cannot establish presence.
* All remaining target criteria still need proof. The result gives no amount, rank,
  continuity, arrangement, occupied parcel, component identity or child participant.
  Stripping quantity marks for fuzzy comparison cannot enable this inference.
* Ordinary composition proofs take precedence. In COMPLETE mode a successful
  implication costs one coverage step. The witnessing finding is counted once.
  A contradiction with an explicit denial invalidates a rule, including when a
  direct areal identity has no named child participant.

This is a directional comparison between validated rules. An observed attribute
in a live digital twin follows the separate consequence runtime. See the
[Stage 4 results](landcover/MEDIATION_PLAN.md#4-audit-implications-and-connect-facts-to-coverage).

### Minimum area from an included footprint

A worldview can annotate a named area fraction with `land:areaFractionSubsetOf` and the
exact URN of a second named fraction. This declares inclusion of the **numerator**
on the same reference patch. The host checks both qualities and their native unit
`1`. No inclusion follows just from a common quantity parent, an identity hierarchy,
a conversion factor or a shared unit.

A required lower bound on the smaller footprint can prove a lower-bound-only
requirement on the larger one. Both quantities must describe the same concrete root
`land:CoverPatch` with identical spatial and temporal support and `area-fraction`
aggregation. The source must entail the target endpoint, including strictness.
A contradictory required cap blocks the transfer. Optional alternatives, typical
examples, durations, annual extrema and nested participants cannot supply the bound.
All other requirements and the composition comparison still apply.

For example, the declared exposed rock footprint counts toward barren mineral ground.
A rock fraction of at least 0.9 proves a barren fraction of at least 0.6. A cap on
rock gives no cap on barren ground. The comparison explains both quantities, preserves
the source rule and supplies no missing values to the observation evaluator. This
one-step numerical proof is independent of negative closure. It gives CLC 332
to IGBP 16 cost 2 with COMPLETE comparison and the flat refinement cost 1 in open mode.

### Closed-world exclusions

The `LULC` domain with `coverageComparison: "COMPLETE"` interprets a validated rule as
an exhaustive class description. A “none of” condition is an `ALL` group of qualifications
with `present: false`. Each exclusion concerns one deniable attribute. An explicit matching
denial works in both modes. In `OPEN`, omission supplies no proof.

In `COMPLETE`, the matcher can discharge an exclusion by omission when all of the following hold.

* Both rules have passed validation, their participant paths and bearers align, and the host
  confirms a concrete bearer. A custom `RuleSemantics` implementation must opt in through
  `isConcreteBearer`. The Reasoner adapter checks the compiled concept.
* Every branch anchors the candidate participant on the requested support. A categorical
  finding needs the same space, time and aggregation. A numeric constraint can establish space
  and time even though it measures a different quantity, such as a fraction of patch area.
* No branch supplies or could supply the excluded attribute. The check covers nested alternatives,
  narrower predicates, positive worldview implications and identity slots attributed to that bearer.
  An ambiguous broader finding or a mention on different support prevents the default. A positive
  in an alternative cannot by itself prove a contradiction. A mandatory opposite finding on the
  same root patch and support can.

The matcher checks the whole candidate before using the default. Advisory descriptions supply
no mandatory evidence. Numeric bounds, required positive predicates and missing constituents
still need their own proofs. An explicit exclusion still counts when scoring extra requirements
in the reverse direction. Crosswalking and threshold calibration apply the same check and report
the omitted attribute. The comparison leaves the canonical rule and its source entry unchanged.

The default has no effect on ECOSYSTEM, source-entry comparison or field evidence. In particular,
an IGBP forest can satisfy the WorldCover tree rule by omitting mangroves in a complete catalog.
Evaluating an actual patch against that rule still requires an appropriate mangrove finding.

### Incompatibility in an exhaustive definition

The exact proof and the directional coverage test answer different questions.
An exact contradiction concerns two classes on the same support. A missing
requirement prevents an exhaustive source from supplying a requested class.
Only the first proves disjointness of the conditions themselves.

* Opposite findings can also rule out a choice. On the same explicit root,
  compare each branch with the other rule's mandatory facts. One contradiction
  defeats an ALL. Every branch of an ANY must be contradicted. For AT_LEAST
  count how many alternatives are still possible. An advisory description
  never supplies a contradiction.
* A lower bound for a declared area subset can contradict an upper bound
  for its superset on the same unit, patch and support. Permanent water is
  included in total water. At least 60% permanent water conflicts with less
  than 60% water. An inclusive 60% cap would still allow the shared endpoint.
* For two flat areal presence lists of different lengths, an absent required
  material can establish a directional miss. Each requested slot is checked
  against all offered materials, with no ranking or positional binding.
  A complete typed rule with a longer list can supply a single material
  request on the same patch and time window. Both roots must have the same
  unranked presence contract. Each direct component must be a surface
  component. Only one concrete patch binding, no slot bindings, no profiles
  and no abundance marks are allowed. A required component, subtype or
  same-patch implication supplies presence. The target's own criteria still
  apply. The projection costs one coverage step. It never grants a rank,
  fraction, arrangement, or a request for multiple components.
* A required patch characteristic can anchor a shared coverage window when
  the rule also measures something on a separate clock in the same footprint.
  All mandatory patch findings must agree on that window. This allows a
  WorldCover annual crop to be compared structurally in the reference year,
  while its sowing-to-harvest interval retains crop-cycle support. This
  does not align the measurements or extend implication to a different time.
* A required positive patch attribute marked with
  `"land:diagnosticFinding": "true"` needs evidence on the same mapped
  patch under exhaustive LAND comparison. The declaration is opt-in. If all
  routes fail, the candidate cannot deliver that request. One possible
  alternative or a support mismatch keeps the result open. This test never
  creates a negated predicate or a field finding. The revised worldview marks
  recurrent flooding, saturation, lichen cover, moss cover and sedge/forb
  dominance. See the [five-catalog evidence](landcover/PILOT_REVIEW.md).
* In COMPLETE mode a positive site use with the explicit declaration
  `"land:diagnosticUse": "true"` must be supplied when the target requires it.
  The host must confirm a deniable attribute. The same safeguards as for an
  omitted exclusion apply. An alternative that could supply a use prevents
  this shortcut. Urban green space, sport and leisure are the three declared
  cases. A grass surface alone cannot supply the dedicated use of a sports
  ground. No negative finding is written into the rule or inferred about a
  field observation.

See [the catalog review](landcover/MEDIATION_PLAN.md#5-revise-the-72-native-interpretations-in-small-batches)
for the endpoint conventions and migration checks.

## Reference observation evaluation

`RuleEvaluation.evaluate(rule, evidence)` supplies a crisp three-valued reference evaluator with
per-criterion explanations. Hosts provide composition evidence, scoped categorical findings and
numeric observations. The evaluator checks exact unit/support equality and decimal interval bounds;
it performs no hidden unit conversion, aggregation or data discovery. ALL/ANY/cardinality retain
UNKNOWN when the remaining evidence could change the outcome. Advisory results appear in explanations
without deciding membership.

A negative categorical/occurrent finding establishes absence only when its evidence explicitly
asserts complete coverage for the criterion's support. Missing or incomplete negative evidence is
UNKNOWN. A positive presence finding can disprove an exclusion without complete coverage.
Composition evidence must cover the declared arrangements/profiles; simply supplying constraint
values cannot establish an ecosystem occurrence. Callers own semantic validation and evidence
admissibility. For `durationWhere`, supply a `RuleEvaluation.TimeSeries` with elapsed coordinates in the
declared unit and measurements valid throughout sorted, nonoverlapping slices of the reference
window. The evaluator sums known qualifying time and bounds the contribution of gaps or unmatched
measurements. It returns UNKNOWN when the possible and certain durations straddle the bound.
The MODIS [snow and ice rule](landcover/IGBP.md#15--permanent-snow-and-ice) exercises this operator.
This evaluator is separate from class-definition mediation and is not yet exposed as
a k.LAB `@Library`, observation service or generated model.

Remaining extensions include reviewed observation/profile evaluators, bearer inference, contextual unit/aggregation
mediation, full logical satisfiability, cycle equivalence, coupled quantity arithmetic, richer distance
explanations in service transport and k.IM generation. The new AST records their inputs and obligations
without treating unsupported criteria as false or assigning invented compatibility scores.
