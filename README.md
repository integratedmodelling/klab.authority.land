# Earth cover authority

LAND describes land-cover and ecosystem classes with ordered patterns of worldview concepts. A map legend can refer to a class by its codelist name, such as `land.corine.rules:ContinuousUrbanFabric`. Its definition supplies the evidence LAND uses when comparing it with a class from another legend.

LAND defines two standard forms of a rule. A **composition pattern** describes what occurs and how it is arranged. An **expanded rule** uses the same pattern and adds conditions on particular participants, such as a minimum fraction of impervious ground. Both forms resolve through the LAND authority. A worldview chooses how much uncertainty to accept when mediating between definitions.

For a model that can use more than one map legend, the [shared LAND catalog](docs/landcover/DEPENDENCIES.md) provides 48 optional requests such as `land.dependencies:DominantTrees`. Its coverage guide identifies the supplying classes, counterexamples and exact binding.

Open **Authorities → LAND → Audit** or **Authorities → ECOSYSTEM → Audit** in the Reasoner dashboard. The [LAND explorer](docs/landcover/AUDIT.md) and [ECOSYSTEM explorer](docs/ecosystems/AUDIT.md) show which inventories can satisfy shared dependencies. Compare catalogs in either direction, inspect gaps and export decisions. For GET and EUNIS you can also compare the evidence for two habitats independently of native membership.

Select **Edit & test rule** in Coverage to [try a change](docs/RULE_EDITING.md) against every selected catalog before publishing. The same controls are available for both sides of a comparison. The [terrestrial review](docs/ecosystems/EUNIS_REVIEW_QUEUE.md) documents which EUNIS distinctions have enough evidence for an explicit exclusion.

The local `imod` configuration selects all five rule catalogs. The [legacy US NLCD pilot](docs/landcover/NLCD.md) has 20 entries under `land.nlcd.us`. The [five-catalog review](docs/landcover/PILOT_REVIEW.md) covers all 92 source entries and resolves all 23 NLCD peer gaps. The original measurements remain in the frozen view. The common requests use `land.dependencies`. Both namespaces require the matching repository codelists for alias resolution.

## Pattern language

Read the outer name as an arrangement and its arguments as the components occupying it. For example, the composition used for CORINE continuous urban fabric is

```text
land:ContinuousCoverage(land:ImperviousSurface)
```

This says that impervious surface forms a connected cover matrix. A pattern can nest another arrangement or mark relative quantities. In this illustrative forest pattern, broadleaved trees have three marks for every one on conifers.

```text
land:ArealCoverage(+++land:BroadleavedTree,+land:ConiferTree)
```

Marks compare siblings **within their immediate enclosing arrangement**. Their measure comes from the worldview. In a horizontal arrangement it can be area or volume. In an ordered succession it can be phase duration. Each nested arrangement starts its own comparison. An unmarked argument has unspecified quantity. A single marked child supplies no ratio, and a marked root has no enclosing measure. Write a measured percentage as a constraint in an expanded rule.

Order can carry meaning even without marks. In the CORINE agroforestry composition, `land:OverstoreyAbove(land:ForestryTree,land:AgriculturalLand)` places the trees above the agricultural use. Either argument can itself be a configuration when the legend describes a more detailed arrangement.

```ebnf
pattern       = configuration, EOF ;
configuration = marks, reference, "(", node, { ",", node }, ")" ;
node          = configuration | marks, reference ;
marks         = { "+" } ;
reference     = qualified-reference | authority-name, ":[", escaped-payload, "]" ;
```

The root and every nested functor resolve as worldview configurations. Each leaf resolves as an identity. Argument order is significant even in horizontal patterns. A namespace starts with an ASCII letter and admits letters, digits, underscores and dots. An unbracketed local ID starts with a letter, digit or underscore and can also contain dots, colons and hyphens. An uppercase authority can quote an opaque code, as in `TAXA:[external code]`. Within brackets, `\\` escapes a backslash and `\]` escapes a closing bracket. Whitespace between tokens is ignored. The parser accepts up to 65,536 characters, 64 levels, 2,048 nodes and 128 arguments per configuration.

## Expanded rules

Use a schema-2 rule when the source definition depends on more than composition. CORINE 111 adds two requirements to the pattern above. The patch has residential fabric, and more than 80% of its ground area is impervious. The open lower endpoint records the wording of the published definition. [Copernicus nomenclature for class 111](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-111.html)

```yaml
schemaVersion: 2
composition: "land:ContinuousCoverage(land:ImperviousSurface)"
participants:
  - {id: patch, path: [], bearer: "land:CoverPatch"}
profiles: []
criteria:
  kind: group
  operator: ALL
  minimum: 0
  children:
    - kind: qualification
      participant: patch
      type: ATTRIBUTE
      predicate: "land:ResidentialFabric"
      present: true
      support: {space: reference-patch, time: reference-year, aggregation: patch-character}
    - kind: constraint
      participant: patch
      observable: "land:ImperviousFraction"
      unit: "1"
      minimum: 0.80
      minimumInclusive: false
      maximum: null
      maximumInclusive: false
      support: {space: reference-patch, time: reference-year, aggregation: area-fraction}
provenance:
  source: "https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-111.html"
  sourceCode: "111"
  note: "Sealing is measured on the ground, including beneath street trees."
```

A schema-2 rule supplies all six fields shown above. A participant has a unique `id`, a unique zero-based `path` and a `bearer`. The empty path selects the patch, `[0]` selects its first argument, and `[0, 1]` selects that argument’s second child. A bearer specifies what can carry the measurement or predicate. A null bearer records an unresolved inference obligation.

Use an empty `profiles` list when the composition needs no extra interpretation. Each profile supplies a configuration `path`, a pinned `interpretation`, a `measure` (`AREA`, `VOLUME`, `DURATION`, `COUNT`, `BIOMASS` or `OTHER`), an `order` (`DECLARED`, `SEQUENCE` or `CYCLE`), a `support` and a boolean `exhaustive`. Each support declares `space`, `time` and `aggregation`. These fields distinguish, for example, an annual mean cover fraction from a fraction measured on a single date.

| Criterion `kind` | Fields in addition to `kind` | Meaning |
| --- | --- | --- |
| `qualification` | `participant`, `type`, `predicate`, `present`, `support` | Presence or explicit absence of an `IDENTITY`, `ATTRIBUTE`, `REALM` or `ROLE`. |
| `constraint` | `participant`, `observable`, `unit`, `minimum`, `minimumInclusive`, `maximum`, `maximumInclusive`, `support` | A measured interval. Supply at least one endpoint. An unbounded end is `null` with its inclusivity flag set to `false`. |
| `durationWhere` | `condition`, `unit`, `windowLength`, `minimum`, `minimumInclusive`, `support` | Accumulated time for which a nested `constraint` holds on the same spatial support. Window and minimum use `s`, `d` or `month`. Qualifying periods can be separate. |
| `relationship` | `source`, `target`, `type`, `relation`, `support` | A `SEMANTIC`, `SPATIAL` or `TEMPORAL` relation between two participant IDs. A semantic relation names a worldview concept. Other relations name an evaluator. |
| `occurrent` | `participant`, `type`, `concept`, `present`, `support` | Presence or absence of an `EVENT` or `PROCESS`. |
| `group` | `operator`, `minimum`, `children` | `ALL` requires every child and `ANY` requires one. For both, write `minimum: 0`. `AT_LEAST` takes a minimum from 1 to the number of children. |
| `typical` | `criterion`, `note` | An advisory characteristic. It may stand alone or appear under `ALL`. |

Canonical codes use `rule2:` followed by normalized JSON. Composition order, measurements, supports and required criteria contribute to identity. Source provenance and explanatory note text are retained in the catalog. Direct evaluation gives `TRUE`, `FALSE` or `UNKNOWN` against evidence. Missing measurements and incomplete evidence of absence can leave membership unknown. [Field contracts and evidence evaluation](docs/TYPED_RULES.md)

To publish this definition in a catalog, place the mapping under the entry’s `rule` field. The three land-cover catalogs use catalog schema 3 and rule schema 2. The catalog version describes the entry and its review metadata. The rule version describes the executable definition.

### Catalog definitions

On the Reasoner dashboard, open **Authorities**, choose the worldview's LAND binding, and open **Catalogs**.
Choose a bundled catalog and select **Find classes** to search for its identities under that binding.
The inventory comes from the installed provider. Search results reflect the catalogs enabled in the
worldview. **Codelists** shows the published namespaces and lets administrators edit entries and review proposals.

On a writable Git-backed binding, **Rename codelist** changes the namespace used in k.IM.
**Rename catalog** assigns a new catalog name in this binding and updates every codelist
that uses it. Crosswalking shows the published name and retains the selected source and
target across renames. Source editions, class codes and saved interpretations keep their
provider identity. The Reasoner offers the same rename controls for other authorities.

### Comparing catalogs in Crosswalking

Open **Authorities → your LAND binding → Crosswalking**. Choose the source catalog for the rows and the target catalog for the columns. Filter either axis by class name or code, or page through the full catalogs. The expand icon gives the table the full browser window. Escape returns to the dashboard.

The Reasoner discovers **Catalogs** and **Crosswalking** from the LAND component selected for the accepted worldview. Every binding to `klab.authority.land` uses that declaration, including bindings with another local name. To diagnose a missing tab, open `public/ui/config` relative to the Reasoner's service URL. Its `authorityPages` should list `catalogs` and `crosswalking` for `klab.authority.land`. Each corresponding URL in `modules` should return JavaScript. For a provider supplied by Resources, the URL includes the SHA-256 of the accepted component archive. The packaged component must contain both `land-catalogs.js` and `land-crosswalking.js` under `META-INF/klab/webui/`.

Each cell answers two questions. The right arrow means the source class can satisfy the target definition. The left arrow means the target can satisfy the source. A double arrow means both directions were admitted, and an equals sign means proven equivalence. A cross indicates an established exclusion. A question mark means the engine has insufficient evidence. Select any cell to inspect both verdicts, the class definitions, unmet exact requirements, and the quantitative evidence available for that pair.

**Mediation parameters** starts with the worldview policy. Changes rebuild the matrix, including changes to admission, spread, precision, quantity configurations and per-observable threshold tolerances. **Inspect local configuration** shows the effective JSON, and **Reset to worldview** restores the binding's settings. The browser keeps the choices for that binding in the current tab. Trying a policy here writes nothing to the worldview or its codelists.

With a `RULES` binding the table evaluates the class rules. For source-entry bindings the page initially tests the available catalog interpretations against the accepted worldview. Choose **Published source identities** to inspect the binding's explicit identity and ancestry relationships. An absent interpretation or a missing worldview concept yields an unknown result with an explanation.

In a comparison cell, expand **Source definition** or **Target definition** to see
**Why this rule** for the three rule-based land-cover catalogues. These notes
are [catalogue documentation](src/main/resources/catalogs/land-rule-rationales.json),
not executable clauses. Each note is pinned to the provider version, source
edition, class code, and canonical native rule digest. A changed definition
does not display the old note. When revising a bundled rule, review its note
and renew the digest together.

Worldviews can opt into [persistent inland open water](docs/HARMONIZED_INLAND_WATER.md)
alongside [persistent land snow or glacier ice](docs/HARMONIZED_COMPARISON.md).
Harmonized meaning illustrates a common interpretation under explicitly
assumed conditions; it does not change native membership or test observations.

Saving a definition in **Codelists** invalidates open comparisons for that binding. Returning to Crosswalking or bringing the browser tab back into focus reads the current published definitions, including edits made by another client, and recalculates both directions using the local parameters. A revision check keeps the matrix and its cell explanations on the same definitions. Unsaved editor text becomes available to the comparison when the edit is saved.

The three land-cover rule catalogs contain 72 executable interpretations. Every class guide gives the source description, rule and rationale. The entries record `VERIFIED` for their source and `DRAFT` for their interpretation pending review. [Catalog configuration and worldview vocabulary](docs/landcover/README.md)

| Classification | Coverage | Class guide |
| --- | --- | --- |
| CORINE Land Cover 2018 | 44 level-3 classes | [CORINE](docs/landcover/CORINE.md) |
| MODIS MCD12Q1 Collection 6.1 | 17 IGBP LC_Type1 classes | [IGBP](docs/landcover/IGBP.md) |
| ESA WorldCover 2021 v200 | 11 Map classes | [WorldCover](docs/landcover/WORLDCOVER.md) |

Use the `RULES` binding to expose these rules through codelist aliases. Use `ENTRY_ONLY` to identify a pinned source entry and its explicit catalog hierarchy. The GET and EUNIS ecosystem catalogs include composition patterns and a separate catalog of six illustrative expanded rules. [Entry identities](docs/ENTRY_IDENTITIES.md) · [Entry-only hosting](docs/ENTRY_ONLY_HOSTING.md) · [Seed catalogs and maintenance](docs/SEED_CATALOGS.md) · [Ecosystem catalog assessment](docs/ECOSYSTEM_INTEROPERABILITY.md)

## Semantic validation and host integration

Every functor must resolve to a satisfiable `CONFIGURATION`; every leaf must resolve to a
satisfiable `IDENTITY` in the configured worldview. References may resolve through that worldview's
ontologies, authority bindings or codelists. Identity bearers and full observable inherency are
intentionally not required: validating the components is distinct from constructing a semantically
well-formed observation model.

`WorldviewBoundAuthority` connects the installed LAND provider to the Reasoner. With `mode: "RULES"`,
the provider supplies stable catalog names during ontology compilation. Once the declarations have
been installed, the Reasoner passes its own semantic actor to LAND for validation. A restored
candidate repeats validation against its own ontology before it can serve requests. The
[land-cover guide](docs/landcover/README.md) includes the binding and live integration test.

Git codelists may publish a stable `entry1:` source ID and store its definition separately.
In a validated `RULES` binding, semantic distance, strict subsumption and mediation use the
selected rule for that ID, including any repository edit. This also works when the other
operand is a direct `rule2:` code. Mediation results retain the supplied entry IDs.
Use `compareIdentities` to inspect source equality and ancestry directly. The default binding
and `ENTRY_ONLY` continue to compare source entries without executing annotations.

For direct API use, `PatternSemantics` validates references and supplies concept equivalence and
subsumption. A manually constructed `ReasonerPatternSemantics` checks the published worldview name,
instance, consistency and revision on each use. The embedding application supplies its loaded Reasoner.

```java
var authority = new LandAuthority();
authority.bindWorldview(new ReasonerPatternSemantics(reasoner));
String bridge = authority.configure(new Authority.ConfigurationRequest(
    worldviewUrn, "LAND", "land:LandCover",
    Map.of("urn", LandAuthority.URN, "domain", "LULC")));
var pattern = authority.validatePattern(bridge, expression);
```

`reasoner`, `worldviewUrn` and `expression` above are supplied by the host. The reasoner's stable
worldview URN must match the request. Configuration fails without semantic access; the component
never treats syntax-only acceptance as semantic validation. Replacing a context requires
`unbindWorldview(worldview)`, which also releases its bridges. Individual bridges can be released
with `releaseConfiguration(id)`. A manual embedding manages these lifecycle calls on reload or unload.
Cross-authority cycles and remote authorization belong to the host Reasoner, not the parser.

## Authority and catalog API

The annotated provider implements `api.services.Authority` with URN `klab.authority.land`.
Configuration parameters currently accepted are:

| Parameter | Meaning |
| --- | --- |
| `urn` | Required, `klab.authority.land` |
| `domain` | Required, `LULC` or `ECOSYSTEM` |
| `catalogs` | Optional list of registered catalog IDs, empty by default |
| `mode` | Omit for the standard source-entry binding. Choose `RULES` for validated rule-valued aliases or `ENTRY_ONLY` for offline source entries. |
| `coverageComparison` | `OPEN` (default) requires explicit evidence for exclusions. Select `COMPLETE` for exhaustive ordered coverage and, in LAND, [closed-world categorical exclusions](docs/TYPED_RULES.md#closed-world-exclusions). |
| `quantitativeComparison` | Optional binding policy for quantitative statements that remain documented but are advisory in mediation. Omit to keep native requirements. |
| `semanticBoundaries` | Accepts an empty mapping |

The Reasoner retains the standard reserved `codelists` namespace mapping and removes it before
provider configuration. Unknown provider parameters are rejected. The optional `mediation` parameter supplies the immutable policy for this binding.

With `COMPLETE`, a missing required coverage in an aligned comparison rejects that direction. This
does not establish disjointness: a broad class can overlap a class whose required coverage it does
not supply. The mode applies to validated typed rules on comparable support; it does not change OWL,
source-entry comparisons or evaluation against incomplete evidence. Unaligned argument contracts,
unresolved definitions and unsupported quantitative structures can still be unknown. Exact compatible
refinements count asserted hierarchy steps and additional required criteria; an inferred refinement
with no asserted path has unit cost. Equivalence stays zero and fuzzy tolerance cannot override a
closed coverage miss. In an `ENTRY_ONLY` binding this setting applies only when comparing catalog
interpretations in Crosswalking, not when resolving source identities.

In validated LAND rules under `COMPLETE`, a candidate can also satisfy an excluded attribute
by omission. For example, IGBP forests 1–4 meet WorldCover 10's tree requirement and omit
`land:MangroveStand`. The match explanation records that assumption. A possible mangrove
finding in any branch blocks the default. Observations still need evidence of absence.


### Worldview policy for native quantities

By default, every required native comparison clause still applies. The existing `mediation`
settings can give an aligned required interval a tolerance. A separate, immutable accepted
binding parameter can make named measurements advisory for **comparison only**:

```text
quantitativeComparison: {
    version: "advisory-criteria-1",
    advisory: (
        {
            observable: "land:PerennialSnowIceFraction",
            unit: "1",
            support: {
                space: "reference-patch",
                time: "reference-year",
                aggregation: "annual-minimum-area-fraction"
            }
        }
    )
}
```

This example removes the selected fraction from the mediation decision, not the perennial
finding or the snow/ice coverage requirement. Selectors match exact observable text, unit,
space, time and aggregation on the validated root participant. Both rules must declare
the same spatial and temporal root support before relaxing either one. To select a whole
`durationWhere` statement, use the inner measurement fields and also give
`duration: { unit, windowLength, support }` matching the outer duration. A plain interval
selector never makes a duration advisory. These selectors apply to required clauses reached
only through `ALL`; `ANY` and `AT_LEAST` alternatives are untouched. Avoid making a
source's only persistence evidence advisory before a shared persistence profile supplies
a replacement. The policy does not supply a cross-catalogue interpretation or align
incompatible composition operators.

Native rule validation and membership, rule/source identities, and native subsumption stay
unchanged. Crosswalking details show advisory statements and the native exact comparison,
and preview requests keep a fingerprint of both comparison policies. Browser-local fuzzy
settings cannot replace the worldview's advisory list. When a selector matches, its clause
is advisory even if a numerical tolerance is also configured. A selector with no matching
statement makes no change.

`registerCatalog(PatternCatalog)` accepts immutable legend translations with a provider-local ID,
domain, pinned version, source URI and entries containing an alias, label and pattern expression.
Optional catalog metadata records title, source edition, tentative status, notes and proposal policy;
entries can retain the original source code, per-class source URI and omitted-criteria notes.
Registration checks source keys and unique primary aliases. Bridge configuration validates the
identity root and explicitly reviewed interpretations, and rejects a catalog from the other domain.
Draft or absent interpretations do not block source-entry annotations. Catalog IDs are immutable
within a provider instance; revisions should use new IDs, such as `corine_2018_translation_v1`.
Sources identify provenance; this API does not attest that a submitted translation is official.
The provider registers the land-cover catalogs, the original entry pilots, the separate typed
fixtures and the shared ECOSYSTEM dependencies. In ECOSYSTEM `RULES` mode the four pilot IDs
select full typed inventories. `getEcosystemRuleCatalogs()` returns this view. The
[ECOSYSTEM dependency guide](docs/ecosystems/README.md) covers scope, source identity,
the evidence required for each direction and the audit commands.
`PatternCatalogYaml` loads schema-versioned YAML from a stream or the classpath and rejects unknown
fields, duplicate keys/codes/primary aliases and malformed types. Schemas 1/2 retain expression syntax
checks; schema 3 permits annotation-only entries and unparsed draft definitions. Loading is bounded
at 1 MiB. Reviewed definitions undergo semantic validation at bridge configuration.
`getCatalogs()` exposes immutable data and provenance for inspection. Catalogs load from registered data and packaged resources.

```java
authority.registerCatalog(new PatternCatalog(
    "illustrative_v1", PatternCatalog.Domain.LULC, "draft-1",
    URI.create("https://example.org/reviewed-legend"),
    List.of(new PatternCatalog.Entry("BeechDominatedCover", "Illustrative beech cover",
        "physical:HorizontalCover(+++taxonomy.species:FagusSylvatica,+taxonomy.species:Pinus)"))));
```

This example is synthetic, not a translation of an official class. Select its ID through `catalogs`
and bind its namespace through the worldview, with the following declaration.

```text
identity CoverIdentity requires authority LAND {
    urn: "klab.authority.land",
    domain: "LULC",
    catalogs: ("illustrative_v1"),
    codelists: { illustrative_v1: "land.cover" }
};
```

The namespace then exposes `land.cover:BeechDominatedCover`. Configure a separate bridge with
`domain: "ECOSYSTEM"` and another root identity for ecosystem types. These are independent bindings,
not search-filter sub-authorities.

`resolveIdentity` accepts a selected source-entry envelope or, separately, a direct pattern/rule.
Both return a full SHA-256-based concept name, a standard authority locator and the configured
identity root. Nested patterns never become superclass edges. Entry descriptions expose source
verification and interpretation-review status; unreviewed definitions cannot authorize mediation.
Malformed or unselected identities return error notifications and no concept name/base/locator.
Unknown or released configuration handles throw. Caches remain disabled.

`search` retains distinct source entries, including entries sharing one draft pattern. `reconcile`
accepts an exact alias/name/code with optional catalog/revision/sourceEdition qualifiers, or one direct
`expression` / opaque `entry` selector. Ambiguous exact names are rejected. In source-entry bindings, aliases resolve to catalog-entry envelopes. In `RULES` bindings, provider aliases return validated rules and Git entry aliases mediate through the same rules. See the [entry contract](docs/ENTRY_IDENTITIES.md).
Provider catalogs reject proposals by default; YAML metadata explicitly records the policy. The
worldview may separately bind community lists under the standard codelist contract. Provider seeds
are read-only in the existing Reasoner UI, even when proposals are allowed. Editable managed copies
must be created in a separate working list; they do not write back to bundled YAML. See the
[maintenance workflow](docs/SEED_CATALOGS.md#maintaining-the-drafts). No semantic boundaries or deferred ancestry are advertised.
Descriptions are inline Markdown; retrievable documentation resources are not advertised yet.

## Comparison and audit

`comparePatterns(bridge, left, right)` validates both expressions and returns a `PatternComparison`.
It reports policy-independent structural evidence.

| Result | Evidence |
| --- | --- |
| `EQUIVALENT` | Same ordered tree, proven equivalent concepts, identical local marks |
| `LEFT_REFINES_RIGHT` | Proven leaf specialization in an unweighted context, or added abundance constraints where all corresponding right siblings are unmarked |
| `RIGHT_REFINES_LEFT` | Reverse of the preceding relation |
| `UNKNOWN` | Structure, semantic relationships, or abundance interpretation need further evidence |

Refinement assumes ordered positive-presence requirements. Configuration functors must be equivalent
or have a proven specialization in the [unary areal-coverage family](docs/landcover/README.md#worldview-configurations).
Substitution of a species for its genus
does not transport relative abundance constraints. Different marked ratios, including proportional
counts such as 3:1 versus 6:2, remain unresolved by this policy-independent helper. Neither
unknown semantic relationships nor disjoint taxa establish incompatible covers: different bearers
can coexist. This helper does not claim quantitative incompatibility.

`auditCatalog` compares optional definitions diagnostically (quadratic cost). Equivalent definitions
are proposals worth reviewing, not equivalent source entries; strict refinement can flag potential overlap for review.
`UNKNOWN` is not evidence of inconsistency, ambiguity or compatibility. The audit evaluates pairs of declarations. Cross-catalog pairs can be submitted through
`comparePatterns` for compositions or `mediate` for policy-aware comparison of definitions.
The standard Authority name-reconciliation API is separate from pattern comparison. Configured
pattern distance delegates through the shared Authority hook and normal Reasoner matching routes.

## Fuzzy mediation

Configure `mediation` on a worldview's authority binding to compare quantitative definitions. Each binding has its own policy. Without a policy, LAND uses exact comparison and `mediate()` reports `DISABLED`. A policy can interpret the `+` marks on sibling components, calibrate named numeric thresholds, or do both.

### Calibrating published thresholds

Suppose a second legend defines the same continuous residential fabric as CORINE 111 but admits patches from **75%** impervious cover. The CORINE rule requires **more than 80%**. The stricter rule fits the broader class exactly. In the other direction the worldview can choose how much of the five-percentage-point difference to accept.

The following `mediation` field belongs inside a `RULES` authority declaration. Both definitions measure `land:ImperviousFraction` in unit `"1"` on the same patch, time window and area aggregation. The 75% definition and the settings here illustrate calibration.

```kwv
mediation: {
    version: "fuzzy-ratios-1",
    admission: "ALPHA_CUT",
    admissionAlpha: 0.5,
    thresholdTolerances: {
        "land:ImperviousFraction": { unit: "1", halfWidth: 0.10 }
    }
}
```

The nominal interval has full membership. Its linear shoulder has half-width `w` in the declared unit. At alpha `a`, the target accepts endpoints up to `w × (1 − a)` outside the nominal interval. Here the half-width is **ten percentage points**. At alpha 0.5 the allowance is five points. At alpha 0.75 it is 2.5 points.

| Policy for the 80% target | Candidate requiring at least 75% |
| --- | --- |
| Exact comparison or `PROVEN_ONLY` | No directional admission. A patch at 75% satisfies only the candidate. |
| `ALPHA_CUT`, alpha 0.5 | Admitted. The entire candidate interval fits the target cut, including its 75% edge. |
| `ALPHA_CUT`, alpha 0.75 | Unadmitted. The target cut starts at 77.5%. |

The two intervals share values above 80%, so their symmetric overlap is 1. Their candidate-to-target threshold fit is 0.5. LAND reports both values, and uses the directional fit to rank a tolerance-based match. The published endpoint and its inclusivity still decide observation membership, exact subsumption and canonical rule identity.

Tolerance applies to a required `constraint` on the bound root patch, either alone or within `ALL`. The two rules must validate and must each have one such constraint for the same observable, unit and support. Other required conditions, such as residential use, still have to match in the requested direction. Bounds under alternatives, cardinality, advisory clauses and `durationWhere` retain their exact semantics. Each additional observable needs its own explicit width. Omitting `thresholdTolerances` gives every absolute threshold its published precision. [Alpha cuts, endpoint treatment and scoring](docs/MEDIATION.md#measured-thresholds)

### Configure a bridge

For a spatial cover interpretation, extend an existing worldview authority declaration as follows:

```text
identity CoverClass requires authority LAND {
    urn: "klab.authority.land",
    domain: "LULC",
    catalogs: ("corine_2018_draft"),
    codelists: { corine_2018_draft: "land.cover" },
    mediation: {
        version: "fuzzy-ratios-1",
        spreadMode: "RELATIVE",
        spread: 0.25,
        steps: 24,
        overlapThreshold: 0.5,
        admission: "PROVEN_ONLY",
        admissionAlpha: 0.5,
        configurations: {
            "physical:HorizontalArrangement": {
                interpretation: "urn:land:profiles:horizontal-area:1",
                measure: "AREA",
                support: {
                    space: "habitat-patch",
                    time: "reference-window",
                    aggregation: "total-area"
                },
                independentArguments: true
            }
        }
    }
};
```

The same mapping can be passed as `parameters.get("mediation")` in a Java
`Authority.ConfigurationRequest`. Host semantic access must already be bound, as described above.
The context is a reviewed definition of how to compare quantities, not a data resource or an
automatic spatial/temporal alignment operation. Missing context yields `UNKNOWN`, not an area default.
Complete standalone policy mappings are bundled as
[`fuzzy-area-example.yaml`](src/main/resources/mediation/fuzzy-area-example.yaml) and
[`fuzzy-duration-example.yaml`](src/main/resources/mediation/fuzzy-duration-example.yaml).
Load a mapping with the host YAML tooling and pass it as `mediation`; these files are not selected
automatically. Both are exercised by the numerical tests.

| Field | Default / required value | Meaning and validation |
| --- | --- | --- |
| `version` | Required: `fuzzy-ratios-1` | Pins this numerical and decision specification. Unknown versions fail configuration. |
| `spreadMode` | `RELATIVE` | `RELATIVE` uses half-width `spread*n`; `ABSOLUTE` uses half-width `spread`. |
| `spread` | `0.25` | Decimal in [0,1). Zero gives crisp ratios. The upper bound guarantees positive denominators even for one plus. |
| `steps` | `24` | Integral value 4..40. Possibility enclosure width is at most `2^-steps`; 24 gives approximately 0.0000000596. |
| `overlapThreshold` | `0.5` | Decimal in (0,1], inclusive. Tests the quantitative possibility exactly, including threshold boundaries. |
| `admission` | `PROVEN_ONLY` | `PROVEN_ONLY` requires candidate containment at every alpha. `ALPHA_CUT` opts into directional operational admission at one alpha. |
| `admissionAlpha` | `0.5` | Decimal in (0,1], used only by `ALPHA_CUT`. It is separate from the overlap threshold. |
| `configurations` | Empty mapping | Up to 64 worldview configurations for interpreting relative marks. |
| `thresholdTolerances` | Empty mapping | Up to 64 numeric observables, each with a literal criterion `unit` and positive decimal `halfWidth` in that unit. An omitted observable uses exact bounds. |
| Binding `interpretation` | Required | Pinned identifier for the quantity interpretation. Typed-rule profiles must match it exactly. |
| Binding `measure` | Required | `AREA`, `VOLUME`, `DURATION`, `COUNT`, `BIOMASS` or `OTHER`. OTHER must be explained by the pinned interpretation. |
| Binding `support` | Required | Nonblank `space`, `time`, `aggregation` identifiers. These identify comparison support, not observed coordinates or inferred units. |
| Binding `independentArguments` | Required: `true` | Explicit review assertion that local quantity variables have no additional coupling/aggregation constraints for this solver. False is unsupported and rejected. |

Numeric parameters accept decimal numbers or decimal strings; strings avoid loss of precision in
clients. `steps` must have an integral value. Decimal precision/scale are bounded; NaN, infinity,
unknown fields, incomplete contexts, duplicate canonical functors and malformed types are rejected.
Each context is immutable. Configure a new bridge to change policy; one bridge cannot change another's
tolerance. The policy snapshot and SHA-256 fingerprint are available in every mediation result and
through `getMediationPolicy(configurationId)`.

The binding's measure/support/interpretation are bridge semantics, while spread and admission settings
are comparison policy. Changing a measure requires a distinct or reconfigured bridge interpretation;
it cannot make area and duration interchangeable. Changing uncertainty does not rewrite canonical
identity codes. Normal shared matching isolates independently configured bridges, and distance caches
remain disabled. `Capabilities.isFuzzy()` retains its existing identifier/alias-search meaning; numerical
mediation is controlled by this policy and advertised through the semantic-distance capability.

### Use the API and interpret the result

```java
String left = "physical:HorizontalArrangement(+++landcover.seed:Crop,+landcover.seed:NaturalVegetation)";
String right = "physical:HorizontalArrangement(++++landcover.seed:Crop,+landcover.seed:NaturalVegetation)";
MediationResult result = authority.mediate(configurationId, left, right);

result.status();                  // DEFINED, UNKNOWN or DISABLED
result.overlap();                 // certified [lower, upper] possibility enclosure, or null
result.overlapDecision();         // SUFFICIENT, LOW or UNASSESSED
result.leftEntailsRight();        // proof under the full configured fuzzy model
result.rightEntailsLeft();
result.rightAdmittedForLeft();    // candidate=right, target=left; includes the configured admission policy
result.scopes();                  // configuration paths, context, marked positions and local results
result.thresholds();              // measured interval overlap and candidate fit in each direction
result.policyFingerprint();       // immutable policy provenance

Authority.SemanticDistance distance = authority.semanticDistance(configurationId, left, right);
```

The first expression uses an illustrative 3:1 dominance ratio for CORINE 243. The second uses 4:1. With the policy above, their quantitative
possibility is approximately **0.7128129211**, above 0.5. Neither entails the other, so normal
Reasoner matching still returns `UNKNOWN/-1`. Overlap can motivate community review without
authorizing a replacement classification. A low score is not an ecological disjointness proof.

`RELATIVE` spread makes proportional counts such as 3:1 and 6:2 fuzzy-equivalent: common scaling
does not change uncertainty. `ABSOLUTE` spread makes 6:2 more precise than 3:1, so it can supply the
broader 3:1 target while the reverse is unproven. The original `comparePatterns`/`compareIdentities`
methods and `auditCatalog` retain their exact, policy-independent results; use `mediate` for fuzzy
evidence. Inputs must be expressions or canonical `rule2:` identity codes; resolve catalog aliases
through reconciliation/codelists first.

For an explicitly tolerant operational classifier, use e.g. `spreadMode: "ABSOLUTE"`, `spread: 0.75`,
`admission: "ALPHA_CUT"`, `admissionAlpha: 0.5`. A 7:2 candidate's 0.5-cut is contained in a 3:1
target's 0.5-cut. Their possibility is approximately 0.8974358974; at overlap threshold 0.5, normal
distance is **11**. This is a configured alpha-cut admission, not full fuzzy entailment. Raising the
overlap threshold to 0.95 rejects it. Increasing admission alpha need not monotonically tighten
containment: both candidate and target cuts change, so calibrate these two controls separately.

The hook preserves existing exact equivalence/refinement (distance 0/1). Otherwise, full-model fuzzy
equivalence returns 0, and an admitted candidate receives
`max(1, ceil(100*(1-fit)))`, bounded at 100. Here `fit` is the minimum of the lower overlap bound and the lower directional fits for all calibrated thresholds. For marks alone it equals the lower overlap bound.
Unsupported comparisons return `UNKNOWN/-1`. A proven contradiction between required patch criteria
returns `INCOMPATIBLE/-1`. Explanations identify the proof or the policy and numeric enclosure. No new shared distance API or
LAND-specific HTTP route is required.

### Duration and nested scopes

The existing `SeasonalMarshCycleRule` fixture supplies a DURATION profile. To compare its invented
3:1 phase ratio with a 4:1 variant, bind `ecosystem.seed:HydroperiodCycle` to:

```yaml
interpretation: "urn:land:profiles:hydroperiod-duration:1"
measure: DURATION
support:
  space: habitat-patch
  time: one-unanchored-cycle
  aggregation: total-phase-occupancy
independentArguments: true
```

The complete support must match the rule profile. It measures relative time spans within a cycle,
not nine versus three calendar months. The fixture's separate six-month annual interval remains a
crisp defining constraint. Spatial child quantities use their own AREA binding and reference support;
they are not combined with a duration ratio. Nested independent quantitative possibilities aggregate
by minimum. Written phase order is retained; this engine does not discover temporal causality,
align cyclic rotations, align extents, infer bearers or evaluate occurrence observations.

### Arithmetic and supported boundary

For plus count `n`, let `d=spread*n` (RELATIVE) or `d=spread` (ABSOLUTE). Its triangular weight has
center `n`, support `[n-d,n+d]`, and alpha-cut `[n-d*(1-alpha),n+d*(1-alpha)]`. A configuration is a
**projective box**: its marked quantities may take those weights up to one common positive scale.
It is not automatically normalized into cover percentages. Unmarked arguments impose no ratio;
a single marked argument also imposes no relative constraint. An unmarked vector is unrestricted,
so adding marks refines it rather than treating it as equal shares.

At a fixed alpha, the two aligned vectors overlap only if **one scale** satisfies every marked
component. The solver intersects `[left.lower/right.upper, left.upper/right.lower]` over all marked
positions. This retains shared-variable dependence. Possibility is the highest feasible alpha;
bisection returns an enclosure, while threshold feasibility is tested directly with exact rational
arithmetic. Full fuzzy containment is proved over **all** alpha values using exact quadratic maxima,
not inferred from a finite sampling grid. No external fuzzy-controller library is required.

The solver needs a proven structural/semantic direction after removing marks, identical
marked-position sets when both sides specify ratios, and equivalent quantified participants. It
rejects repeated equivalent quantities and known species/genus coupling. Unknown taxonomic overlap
is not proof of independence: the explicit context assertion must be reviewed. A changed inner
definition of an already quantified component requires aggregation semantics and yields UNKNOWN.
One side may be wholly unquantified. Root marks remain unscoped and cannot receive a fuzzy score.

Typed rules retain their participant bindings, profiles and required findings during comparison. The overlap score concerns the aligned numeric measurements and marked scopes. An unsupported semantic direction or missing comparison context gives `UNKNOWN` with a null score. LAND evaluates each documented quantity on its declared support. Unit conversion, cross-support aggregation and solving coupled absolute and relative measurements require an explicit model.

## Classification sources and design references

The component uses the worldview's arrangements and identities to implement the descriptive-legend approach. The source editions and interpretation choices are recorded in the catalog guides. FAO's Land Cover Classification System supplies background on describing classes through combinations of classifiers. [FAO LCCS manual](https://www.fao.org/4/y7220e/y7220e05.htm) · [Classification sources and maintenance](docs/SEED_CATALOGS.md)

The host supplies authority resolution, named codelists and worldview lifecycle management. LAND supplies the parser, rule validation, mediation and reference evidence evaluator. Observation discovery and automatic k.IM model generation are outside the current provider API. [Authority contract](../klab-services/docs/AUTHORITIES.md) · [Codelist contract](../klab-services/docs/AUTHORITY_CODELISTS.md)

## Build and verification

The authored Crosswalking page lives in [LandCrosswalking.vue](src/main/webui/LandCrosswalking.vue). After editing it, run `node tools/build-crosswalking.mjs` with the sibling Reasoner dashboard's frontend dependencies installed. An optional first argument selects a different dashboard frontend directory. Maven packages the generated ES module with the component.

Use JDK 21 and matching k.LAB snapshots. The dashboard contribution requires
`WebUiConfiguration.Builder.authorityPage` in `klab.core.services` and the read-only `Authority.preview` API in the Reasoner and `klab.core.api`.

```shell
mvn test
mvn package
```

The PF4J entry point is `KlabLandComponent`. Packaging produces
`target/klab.authority.land-component-1.0.0-SNAPSHOT.jar` for installation in Resources or the Reasoner.
The host provides its runtime dependencies. Development builds can use a sibling API directly.

```powershell
mvn "-Dklab.api.jar=C:/path/to/klab-services/klab.core.api/target/klab.core.api-1.0.0-SNAPSHOT.jar" package
```

An annotation requiring legacy `name` or missing `urn`, `version` and `embeddable` indicates an older
resolved API. Refresh matching snapshots or use the development override. The parent and other host
modules must still be API-compatible. The development profile uses a local system dependency and
is not a release configuration.

The tests cover parser bounds, validation against the proposed vocabulary, source-code identities, all 72 rule-valued aliases, threshold endpoints, policy isolation and directional mediation. The live runner loads the packaged component into a Reasoner, checks its dashboard contribution, and exercises catalog search, resolution and distance over HTTP. [Live verification and replay instructions](docs/landcover/LIVE_REASONER.md)

The legacy ecosystem fixtures check complete source inventories (110 GET, 270 revised-terrestrial EUNIS,
249 marine EUNIS and 21 legacy inland-water level-3 records), all 69 selected ecosystem aliases,
separate editions, declared source levels, the 16 review-case references and temporal order/marks.
The [typed ecosystem tests](docs/ecosystems/README.md) also check 690 native entries,
151 shared dependencies, explicit native hierarchy links and the directional evidence matrix.
The exploratory team workbook was read-only; its digest and selected review leads are documented
in the [WEED assessment](docs/ECOSYSTEM_INTEROPERABILITY.md).

Source-entry identity verification: the full offline test suite now includes 19 new entry-envelope,
collision, source-code, edition/revision, annotation-only, review-gate and ambiguity tests against the
shared API build from services `df9c92af`. The [live integration run](docs/landcover/LIVE_REASONER.md)
covers the subsequently added worldview-bound rule catalogs.
The exact build/test command and dependency hashes are retained in the separate review packet.

Earlier illustrative baseline, before source-entry separation: `mvn -o package` passed 80 tests and
generated the component archive. The JAR includes seven YAML catalogs, three proposed vocabularies,
the typed rule API and separate source-reference indexes. The shared distance patch passed 43 focused
tests; broader shared-suite limitations are recorded in the [handoff notes](docs/patches/README.md).
Earlier in the implementation, the sibling archetype's
`mvn -o verify` also passed both full and minimal generation/compilation checks after correcting its
Authority starter, provided dependency scope and server artifact coordinates.


Entry-only source hierarchies now use explicit schema-4 `classParents` and snapshot v2.
See [entry identities](docs/ENTRY_IDENTITIES.md#explicit-entry-only-class-hierarchy-schema-4) for validation, direction and distance conventions.

The opt-in `corine_entry_hierarchy_example` is a local eight-entry mechanism demonstration,
not an official CORINE hierarchy. It has no patterns; parent links are illustrative and explicitly configured.
