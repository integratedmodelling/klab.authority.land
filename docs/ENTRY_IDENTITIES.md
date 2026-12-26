# Stable catalog-entry annotation identities

A catalog entry identifies a source classification record. Its optional LAND pattern or typed rule
is a separate interpretation of that record. Two source entries remain distinct even when a draft
translation loses the distinction between them. In particular IGBP source codes `"6"` (Closed
shrublands) and `"7"` (Open shrublands) no longer collapse into one authority identity.

## Identity and near-final notation

The identity key is the exact four-string tuple:

```text
[catalog ID, pinned catalog revision, source edition, exact source-code string]
```

Catalog revision is `PatternCatalog.version`; source edition is `Metadata.sourceVersion`. No numeric
conversion, trimming, case folding or Unicode normalization changes a key. `"006"` and `"6"` are
different codes. Source URI, label, aliases, notes, verification state and the optional interpretation
are provenance/metadata, not replacements for the key. Catalog IDs remain immutable within a provider
instance; loading a new revision requires a new provider lifecycle or a separately versioned catalog
ID under the existing selection contract. The bridge admits only its selected exact catalog revision.

Use the existing k.LAB authority and codelist syntax. For example, the following binding shape is
illustrative; the host must already supply the real worldview and validated identity root:

```text
identity CoverIdentity requires authority LAND {
    urn: "klab.authority.land",
    domain: "LULC",
    catalogs: ("igbp_modis61_draft"),
    codelists: { igbp_modis61_draft: "land.igbp" }
};

land.igbp:ClosedShrubland
land.igbp:OpenShrubland
```

Codelist values are now opaque `entry1:` envelopes. `CatalogEntryId` encodes the tuple as a compact
JSON array in unpadded base64url, with strict canonical decoding and bounded input. For the synthetic
key `["legend","r1","edition-1","006"]`, the normal authority locator is:

```text
LAND:[entry1:WyJsZWdlbmQiLCJyMSIsImVkaXRpb24tMSIsIjAwNiJd]
```

Applications should use the returned locator or `AuthorityIdentitySyntax.encode`, not assemble an
envelope themselves. Unknown envelope versions, extra fields, numeric source codes and noncanonical
encodings are rejected. An envelope is an identifier, not a signature or an assertion of provenance.

The legacy direct-definition route remains separate:

```text
LAND:[physical:HorizontalArrangement(land:Tree)]
```

This denotes the standalone validated pattern, not any catalog class that happens to use it as a
proposal. Typed direct definitions retain their existing `rule2:` envelope. No grammar or host wiring
change is introduced here; automatic provider binding and worldview ingestion remain outside scope.

## Verification and interpretation review

Catalog schema 3 adds explicit independent entry fields:

```yaml
schemaVersion: 3
id: legend
domain: LULC
version: r1
sourceVersion: edition-1
source: https://example.org/edition-1
title: Illustrative annotations
tentative: true
acceptsProposals: false
notes: []
entries:
  - code: "006"
    alias: ClosedShrubland
    label: Closed shrubland
    entryVerification: UNVERIFIED
    definitionReview: ABSENT
    aliases: ["Curated exact name"]
    notes: []
```

- `entryVerification`: `UNVERIFIED` or `VERIFIED`, recording curator verification of the source entry.
  This metadata is not a remote attestation and does not change the annotation key.
- `definitionReview`: `ABSENT`, `DRAFT`, or `REVIEWED`. Absent definitions omit `expression` and `rule`.
  Draft expressions may be incomplete or unparseable; they never participate in entry matching.
  Reviewed definitions must pass syntax and worldview validation during bridge configuration; reviewed
  typed rules additionally require RuleSemantics and completed validation obligations.
- Optional `expression` and/or `rule` carry interpretation data. `Entry.definitionCode()` exposes that
  data for explicit inspection; `catalog.identityCode(entry)` supplies the annotation identity.
- `aliases` are curated exact names for this same source entry. They are not cross-entry mappings.

Schemas 1/2 keep their previous syntax checks and load entries as `UNVERIFIED` with `DRAFT`
interpretations. The three-argument Java `Entry(alias, label, expression)` convenience constructor
is for synthetic local catalogs and uses the supplied alias as its declared local code. Real source
catalogs should supply the explicit exact source code instead. Annotation-only and draft catalogs require the configured identity root, not the
proposed vocabulary of every optional definition. Direct pattern/rule resolution still performs its
original semantic validation. Entry descriptions expose both statuses without marking an admitted
annotation as a failed identity merely because its interpretation is absent or provisional.

## Matching, search and reconciliation

In the default and `ENTRY_ONLY` bindings, the same admitted entry has distance zero.
Different entries return `UNKNOWN` unless the selected exact catalogue explicitly declares class inclusion.
Equal definitions, labels or aliases never establish source inclusion. Entry-to-direct-definition
comparisons are also `UNKNOWN`. Direct `compareIdentities` inspection retains those source semantics
in every binding.

In `RULES`, Git aliases can still resolve to pinned entries. Once the binding passes worldview
validation, `semanticDistance`, `subsumption` and `mediate` evaluate each selected entry through
its effective rule. The other operand may be another entry or a direct rule. Repository overrides
and restored snapshots use the same path. A stale edition cannot borrow the current definition.
Policy-based admission affects distance and mediation only. Strict subsumption requires a native
proof. Two interpretations can have distance zero while both original entry IDs remain available
for source inspection, editing and explanation.

In source-entry bindings, search retains each matching source-entry ID, with its own label/provenance, and returns up to the
existing 100-result limit. Exact reconciliation accepts one selector (`alias`, `name`, or `code`),
optionally constrained by `catalog`, `revision`, and `sourceEdition`. Names include the exact source
label and curated aliases. An exact name referring to multiple entries is rejected, even if all those
entries share one proposed pattern. There is no first-match, approximate-name or pattern-deduplication
admission. `expression` alone selects the direct-definition route; `entry` alone selects an envelope.

`auditCatalog` remains an explicitly requested diagnostic comparison of optional definitions. An
equivalent draft definition is a review finding, never entry equivalence or a mediation permission.
Missing or invalid definitions yield an UNKNOWN audit result.

## Migration and integration boundary

Old codelist values were direct pattern/rule identities. The default codelist values identify source entries.
The [explicit RULES binding](landcover/README.md) publishes the validated rule as an alias value
when a host requests executable interpretations. A pinned source-entry envelope always denotes its source.
Existing saved direct definitions remain valid on their separate route. They cannot be automatically
migrated to a source entry because multiple source records may have collapsed into the old code.
Pin a reviewed source catalog/revision/code when migrating annotations. The provider cache-policy
revision changes to `catalog-entry-identities-2`; no existing host cache or capture is rewritten.

This patch does not import draft catalogs or proposed vocabulary into a worldview, implement a
classifier, add a remote protocol, register/configure a running provider, or extend host snapshot
support. `LandIdentity` exports only explicitly declared source-class parent edges, never pattern-derived parents,
and uses the actual configured identity root. Existing host binding, authorization and component-version checks remain required.


## Executable LAND hierarchies

The [dependency catalog](landcover/DEPENDENCIES.md) also uses schema 4. In a validated
`LULC` / `RULES` selection, parent metadata alone cannot admit a rule. The provider
checks strict native refinement against **every** declared ancestor on the effective
definitions, including repository replacements, editor changes and restored bindings.
An unresolved edge, an equivalent endpoint or a duplicate canonical definition within
the hierarchy prevents activation. A pending bridge defers that proof until semantic
validation. Numeric distances come from the rules. The explicit source-only convention
below continues to apply to `ENTRY_ONLY`.

## Explicit entry-only class hierarchy (schema 4)

Entry-only classifications may declare `classParents` as a list of **exact source-code strings in
this same catalogue, pinned revision and source edition**. Multiple parents are permitted. Roots omit
the list or use `[]`. These are curator assertions of class inclusion, not navigational broader links,
code-prefix inference, observed membership, patterns, geometry or cross-scheme equivalence.

```yaml
# Within an otherwise complete schemaVersion: 4 catalogue
entries:
  - code: "31"
    alias: Forest
    label: Forest
    entryVerification: VERIFIED
    definitionReview: ABSENT
    classParents: []
    notes: []
  - code: "311"
    alias: BroadLeavedForest
    label: Broad-leaved forest
    entryVerification: VERIFIED
    definitionReview: ABSENT
    classParents: ["31"]
    notes: []
```

Unknown parents, self-links, duplicates and cycles are rejected when the catalogue loads. Parent
locators retain the complete versioned entry key. Snapshot formats `land.catalog-entries.v2` and
`land.catalog-entries.v3` preserve the explicit DAG. Version 3 also preserves original definitions
for bindings with repository overrides. Version 1 lacks the hierarchy required for replay.

For source-entry bindings, `semanticDistance(configuration, target, candidate)` returns zero for the same admitted term and
**1 for a proven strict refinement**, including transitive ancestors. This reuses LAND's existing
strict-refinement convention; it is not path length or a new weighted metric. Reverse, unrelated,
cross-catalogue and unadmitted-edition requests are `UNKNOWN`, not provably incompatible. Explicit
`INCOMPATIBLE` remains distinct in the authority API. Strict `Authority.subsumption` is separate from policy-admitted `semanticDistance`: fuzzy acceptance
does not prove inclusion. The reasoner delegates strict proof before using exported OWL ancestry;
`UNKNOWN` cannot authorize a relation by fallback. Cached bridges and frozen configured snapshots
forward both operations using their owned bridge IDs; uncaptured legacy responses never cause live
configuration during noninteractive candidate compilation. Eligibility/admission still precede
ranking. Fuzzy `mediate` does not acquire a new entry-to-entry mapping route.

The bundled `corine_entry_hierarchy_example`, revision `illustrative-1`, is a **local demonstration**
over eight CORINE source codes/labels, not an official CORINE semantic hierarchy or a complete
classification. The [source nomenclature](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index.html)
is provenance for names/codes and displayed grouping, not evidence authorizing these illustrative
class-inclusion edges. Parent assertions are locally authored mechanism examples (2026-10-21);
the owner's team will supply its curated hierarchy separately. No edges are inferred from code
prefixes. This catalogue supplies no pattern or classifier. CORINE Broad-leaved forest includes
deciduous and evergreen vegetation; the synthetic DeciduousForest test is not a CORINE alias.
