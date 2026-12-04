# Harmonized meaning: persistent inland open water

This opt-in LAND crosswalk compares [CLC 512](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-512.html),
[MODIS IGBP 17](https://lpdaac.usgs.gov/documents/1409/MCD12_User_Guide_V61.pdf#page=9)
and [ESA WorldCover 80](https://esa-worldcover.s3.eu-central-1.amazonaws.com/v200/2021/docs/WorldCover_PUM_V2.0.pdf#page=15)
on a **shared inland standing-water finding**, not as interchangeable classes.
The profile is a separate comparison. Native source IDs, classifications,
criteria, policy and comparison results are unchanged. The profile does not
evaluate observations, rasters or seasonal time series.

## Common evidence and source conditions

On the same `land:CoverPatch` and explicitly aligned reference year, establish
`land:ArealCoverage(land:StandingWater)` with both `land:WaterPresentMostOfYear`
and `land:InlandSetting`. Use a consistent reference footprint and valid
observation support, with season-spanning evidence adequate to establish the
persistence claim. A lake or reservoir inventory can help identify the water
body and its setting but does not automatically establish its state and
persistence for the comparison year. A native label, one large flood, or a
dry-looking image from the ice season is insufficient. Report important gaps as
unknown, not as dry months. The profile does not specify a common numeric
cover fraction, month threshold, or allowable freezing duration.

“Open water” here means standing water as cover, not water that is ice-free
throughout the year. Ice on a continuing water body can be evidence for
its ongoing presence if the underlying body is independently established.
The water-body footprint and its fraction, water-body duration, and
frozen-water duration are different measurements. Retain the native support
and apply the native rules separately:

| Native entry | Conditions that must not be erased |
| --- | --- |
| CLC 512 | Natural and artificial inland standing-water bodies present through most of the year. Inland saline lakes and reservoirs can qualify. Keep CLC delineation and generalization; its definition does not impose a nine-month cutoff. |
| MODIS IGBP 17 | Permanent water bodies cover **at least 60% of the native support area**. This is a spatial fraction, not 60% of the year, and not a measurement of one flood image. Native `SurfaceWater` alone does not establish an inland standing-water finding. |
| ESA WorldCover 80 | Water bodies are present **more than nine months** and may be frozen for **less than nine months**, with separate strict bounds; both exclude equality. The source also covers rivers, which do not project based on an IGBP or WorldCover label alone. |

CLC 511 watercourses, CLC 521 coastal lagoons and CLC 522 estuaries are
not mapped by this pilot. Neither inundated wetlands nor persistent snow or
glacier ice are treated as standing water. A connected reservoir may qualify
on its own inland standing-water footprint; its adjoining river does not
qualify merely because both are wet. There is no global equivalence between
`SurfaceWater` and `StandingWater`.

## Opt in

The profile is not active by default. Review the [standalone test sample](../src/test/resources/harmonized/persistent-inland-open-water-v1.json)
and choose the three catalogues and source editions before adding the parameter
to the existing `requires authority LAND { ... }` binding. The legacy
single-profile form is:

```kwv
harmonizedComparison: {
    id: "persistent-inland-open-water",
    revision: "1",
    label: "Persistent inland open water",
    composition: "land:ArealCoverage(land:StandingWater)",
    bearer: "land:CoverPatch",
    persistenceAttribute: "land:WaterPresentMostOfYear",
    additionalAttributes: (
        "land:InlandSetting"
    ),
    support: {
        space: "reference-patch",
        time: "reference-year",
        aggregation: "patch-character"
    },
    preconditions: (
        "Use the same reference patch and explicitly align the reference year and valid observation support.",
        "Establish inland standing surface water as a characteristic areal cover for most of that year, with enough season-spanning evidence to distinguish persistent water from episodic inundation.",
        "Distinguish seasonal ice on a continuing water body from absence of water; do not infer standing water or persistence from a source label, a single inundation event or missing observations."
    ),
    projections: (
        {
            residual: (
                "Retain the CLC inland standing-water criterion, including eligible reservoirs and inland saline water, and apply CLC mapping and generalization on its own support.",
                "The CLC most-of-year criterion does not prescribe a nine-month threshold."
            ),
            nativeRuleSha256: "c345485e7630795e0dca5bb4faca823a7d42ffd2f5079ae58cd8d236920a12f4",
            code: "512",
            version: "prototype-1",
            edition: "CLC 1990–2018 nomenclature, illustrated guidelines v10 (2019)",
            catalog: "corine_2018_rules_v1"
        },
        {
            residual: (
                "Retain the native areal fraction of permanent water bodies of at least 60%; the threshold is not a duration.",
                "Prove the inland, standing-water part independently. The broader name and native composition do not establish it."
            ),
            nativeRuleSha256: "716fdaac35926247968536580dc6008ec5bd50dfd2922e8c85472ac8ebf93781",
            code: "17",
            version: "prototype-1",
            edition: "MCD12Q1 Collection 6.1, LC_Type1, Table 3",
            catalog: "igbp_modis61_rules_v1"
        },
        {
            residual: (
                "Keep the native water-body duration longer than nine months and frozen-water duration shorter than nine months as separate, strict bounds.",
                "WorldCover also includes rivers. Only the inland standing-water part projects; seasonal surface ice is not automatically absence of the water body."
            ),
            nativeRuleSha256: "919da947238bd24fb975101a92decd5f4a4713214342ae09963dd0734022e524",
            code: "80",
            version: "prototype-1",
            edition: "WorldCover 2021 v200, Product User Manual v2.0, Table 3",
            catalog: "worldcover_2021_rules_v1"
        }
    )
}
```

To use this together with the [snow and glacier ice profile](HARMONIZED_COMPARISON.md),
keep a **single** `harmonizedComparison` key, place an opening parenthesis after
the colon, paste the complete water map and the complete snow map (each from
its opening to closing brace) separated by a comma, and close the parenthesis.
K.WV uses parentheses for this tuple of profile maps, not square brackets.
Keep the profile IDs and revisions distinct and do not duplicate the parameter
key. The original form with one map remains valid.

Each reviewed projection pins the catalogue, provider version, source edition,
code and SHA-256 of the **canonical native rule**. If the deployed rule differs,
re-review it, update the affected pin, and publish a new profile revision.
Changing or omitting evidence does not justify changing a pin.

In LAND Crosswalking use **Harmonized meaning** and select **Persistent inland
open water** (preview `basis: "harmonized"` and
`harmonizedProfileId: "persistent-inland-open-water"`). The session-local
**assume common evidence** option (`assumeCommonEvidence: true`) allows
distance zero in both directions for two
validated, correctly pinned projections to the same profile. The assumption
asserts a hypothetical shared finding, not actual membership in any native
class. The preview returns **Unknown** if common evidence is not assumed, a
projection is missing, a rule pin is stale, or the active Reasoner cannot
validate the relevant rules. An observation trace, class-label transfer or
model-resolution decision cannot be justified by the flag alone.

## Controls to use on the same reference patch and year

| Evidence on aligned support | What to check |
| --- | --- |
| Inland lake with season-spanning observations and a persistent footprint; e.g., still a water body all year, covering 75% of a corresponding native IGBP cell, with four months of surface ice | Positive control for the shared finding; all three retained tests can be met if their own native delineation and support are satisfied. Do not treat the ice season as no water. |
| A persistent lake covers 59% of its native IGBP cell | Shared standing-water evidence can be adequate while the IGBP areal criterion fails; distance zero in the illustration does not make the cell IGBP 17. Check the 60% endpoint separately. |
| Water body present exactly nine months, or present all year but frozen exactly nine months | Each respective strict WorldCover bound fails independently. Neither boundary changes CLC or IGBP policy. |
| One flood, missing low-water-season observations, or a river or lagoon label without an independently delineated inland standing-water patch | Do not assume common evidence. A row outside the pinned codes is not projected, even with the hypothesis flag. |
