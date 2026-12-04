# Harmonized meaning: persistent land snow or glacier ice

LAND Crosswalking can show a separate **Harmonized meaning** comparison when
an administrator adds a reviewed profile to the worldview's LAND binding. It
does not replace the published source identities, the native rules or their
mediation policies. It does not evaluate actual rasters or observations.

The pilot compares CLC 335, MODIS IGBP 15 and ESA WorldCover 70 on the common
phenomenon of persistent land snow or glacier ice. Each reviewed projection
pins the catalogue ID, provider version, source edition, code and SHA-256 of
the **canonical native rule**. It also retains the source-specific conditions
that are not shared. A changed native definition needs a new reviewed pin;
it does not silently inherit the old projection.

The preview returns **Unknown** if either projection is absent, any pin does
not match, the active Reasoner cannot validate the source or common rule, or
common evidence is not established. The comparison offers an explicit,
session-local illustration assuming the preconditions below. Only in that
scenario do two valid projections to the same profile have distance zero in
both directions. The response and UI label the assumption; they do not
attest observation membership. Native criteria and the native exact
comparison remain separate in the detail view. There is no global
equivalence between the DominantCover and ArealCoverage configurations.

To enable snow and ice alongside [persistent inland open water](HARMONIZED_INLAND_WATER.md),
supply both reviewed maps as a tuple under one binding parameter. A single
map still works; Crosswalking shows a selector if more than one profile is
configured. Evidence assumed for one profile is not carried into the other.

## Use the opt-in profile

After reviewing the conditions and pins against the chosen editions, insert
this parameter into the existing `requires authority LAND { ... }` binding
for these catalogues. It is not enabled by LAND by default. Change the
profile revision when revising the shared contract or its projections.

```kwv
harmonizedComparison: {
    id: "persistent-land-snow-ice",
    revision: "1",
    label: "Persistent land snow or glacier ice",
    composition: "land:PersistentCoverage(land:SnowOrIce)",
    bearer: "land:CoverPatch",
    persistenceAttribute: "land:Perennial",
    support: {
        space: "reference-patch",
        time: "reference-year",
        aggregation: "patch-character"
    },
    preconditions: (
        "Use the same land footprint and explicitly aligned reference period.",
        "Establish snow or glacier ice occurrence and persistence on that support using stable annual-minimum or season-spanning evidence, or an applicable glacier inventory.",
        "A native label, moving seasonal snow, or threshold duration by itself does not establish the common finding."
    ),
    projections: (
        {
            residual: (
                "Retain seasonal-minimum delineation and the mixed-rock half-area prototype threshold.",
                "Orthoimagery alone may miss debris-covered glacier ice; an applicable inventory can supply evidence."
            ),
            nativeRuleSha256: "716210ad4e4b4b37458fbdc91b7fa8ffb73ec5b13e727555efeb3a6f73f604ab",
            code: "335",
            version: "prototype-1",
            edition: "CLC 1990–2018 nomenclature, illustrated guidelines v10 (2019)",
            catalog: "corine_2018_rules_v1"
        },
        {
            residual: (
                "Retain the coupled 60% cover / ten months condition on the native grid; verify the processing convention for fragmented intervals.",
                "Threshold duration alone does not establish common persistence."
            ),
            nativeRuleSha256: "e321dc9cb426ee1770dbaebdd74829bc46ce44ee418b1326070e80f6b5728174",
            code: "15",
            version: "prototype-1",
            edition: "MCD12Q1 Collection 6.1, LC_Type1, Table 3",
            catalog: "igbp_modis61_rules_v1"
        },
        {
            residual: (
                "Retain the published persistence requirement; do not invent a numeric fraction or month threshold."
            ),
            nativeRuleSha256: "0e32a035538615732ce5846406ed2fe192c06afb3cd80b735fe80943dbb6d819",
            code: "70",
            version: "prototype-1",
            edition: "WorldCover 2021 v200, Product User Manual v2.0, Table 3",
            catalog: "worldcover_2021_rules_v1"
        }
    )
}
```

The existing `crosswalking` preview operations `matrix`, `summary` and
`detail` accept `basis: "harmonized"`. Only `assumeCommonEvidence: true`
runs the hypothetical same-evidence illustration. The flag is not an
observation, not a classifier input and not saved in the authority snapshot.
Saved snapshots retain the immutable worldview profile and its pins, not a
particular preview's assumption.
