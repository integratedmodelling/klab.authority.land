# MODIS IGBP (MCD12Q1 LC_Type1) land-cover rules

This catalog contains 17 class interpretations. The product assigns an annual class to a nominal 500 m pixel. Code 17 denotes water. Fill value 255 records missing input and has no class rule. Ranges written with a dash are closed at both ends. This preserves the published overlap at 30% tree cover. [MODIS Collection 6.1 guide, Table 3](https://lpdaac.usgs.gov/documents/1409/MCD12_User_Guide_V61.pdf#page=9)

Each block gives the exact ordered composition followed by its typed criteria. Short criterion names belong to `landcover:` and refer to the root `patch` (`landcover:CoverPatch`). Brackets include the endpoint and parentheses exclude it. The unit `1` denotes a fraction. The name after `@` is the aggregation and an optional suffix changes the time support from `reference-year`. Attributes use `patch-character`. The proposed configurations, measurement conventions and activation example are in the [prototype guide](README.md). [Runtime catalog](../../src/main/resources/catalogs/igbp_modis61_rules_v1.yaml)

## 1 · Evergreen needleleaf forests

Forest led by evergreen conifers, with trees above 2 m and over 60% tree cover.

```text
landcover:DominantCover(landcover:EvergreenNeedleleafTree)
ALL(TreeFraction ∈ (0.6, +∞) 1 @area-fraction, CanopyHeight ∈ (2, +∞) m @tree-stratum-height)
```

The two numerical tests describe the tree stratum as a whole. Dominance of the evergreen needleleaf group has no separate numeric threshold in Table 3.

## 2 · Evergreen broadleaf forests

Evergreen broadleaved or palmate trees dominate a canopy above 2 m covering over 60% of the patch.

```text
landcover:DominantCover(landcover:EvergreenBroadleafTree)
ALL(TreeFraction ∈ (0.6, +∞) 1 @area-fraction, CanopyHeight ∈ (2, +∞) m @tree-stratum-height)
```

The broadleaf functional group includes evergreen palms here. The rule measures total tree cover separately from leaf traits.

## 3 · Deciduous needleleaf forests

Deciduous needleleaf trees, typically larch, dominate a forest above the height and cover thresholds.

```text
landcover:DominantCover(landcover:DeciduousNeedleleafTree)
ALL(TreeFraction ∈ (0.6, +∞) 1 @area-fraction, CanopyHeight ∈ (2, +∞) m @tree-stratum-height)
```

Both leaf habit and leaf form matter. Treating all conifers as evergreen would erase this class.

## 4 · Deciduous broadleaf forests

Deciduous broadleaved trees form the dominant group in a canopy over 2 m tall with tree cover above 60%.

```text
landcover:DominantCover(landcover:DeciduousBroadleafTree)
ALL(TreeFraction ∈ (0.6, +∞) 1 @area-fraction, CanopyHeight ∈ (2, +∞) m @tree-stratum-height)
```

Use a functional group rather than requiring a particular genus. The strict height and cover bounds are shared across the four forest classes.

## 5 · Mixed forests

Closed forest with evergreen and deciduous trees each accounting for 40–60% of the tree layer.

```text
landcover:ArealCoverage(landcover:EvergreenTree,landcover:DeciduousTree)
ALL(ALL(TreeFraction ∈ (0.6, +∞) 1 @area-fraction, CanopyHeight ∈ (2, +∞) m @tree-stratum-height), EvergreenCrownShare ∈ [0.4, 0.6] 1 @share-of-tree-canopy, DeciduousCrownShare ∈ [0.4, 0.6] 1 @share-of-tree-canopy)
```

The denominator for habit is the canopy. Total tree cover has its own bound. A 1:1 ratio would discard valid mixtures and confuse this class with CORINE’s leaf-form mixture.

## 6 · Closed shrublands

Woody perennials 1–2 m tall cover over 60% of the patch.

```text
landcover:DominantCover(landcover:Shrub)
ALL(ShrubFraction ∈ (0.6, +∞) 1 @area-fraction, ShrubHeight ∈ [1, 2] m @shrub-stratum-height)
```

The strict lower cover bound distinguishes closed shrubland at the same shrub height. The source gives no regular-spacing requirement.

## 7 · Open shrublands

The shrub layer is 1–2 m tall and covers 10–60% of the patch.

```text
landcover:DominantCover(landcover:Shrub)
ALL(ShrubFraction ∈ [0.1, 0.6] 1 @area-fraction, ShrubHeight ∈ [1, 2] m @shrub-stratum-height)
```

The printed range includes 60% in this prototype. A shrub-presence pattern alone would collapse this class into closed shrubland.

## 8 · Woody savannas

Woody savanna with 30–60% tree cover and canopy height above 2 m.

```text
landcover:ArealCoverage(landcover:Tree)
ALL(TreeFraction ∈ [0.3, 0.6] 1 @area-fraction, CanopyHeight ∈ (2, +∞) m @tree-stratum-height)
```

Table 3 supplies a tree criterion. An obligatory grass abundance or understory ratio would add a condition. The printed boundary at 30% is shared with code 9.

## 9 · Savannas

Savanna with 10–30% tree cover and canopy height above 2 m.

```text
landcover:ArealCoverage(landcover:Tree)
ALL(TreeFraction ∈ [0.1, 0.3] 1 @area-fraction, CanopyHeight ∈ (2, +∞) m @tree-stratum-height)
```

At 30% the printed ranges for codes 8 and 9 touch. The prototype preserves this ambiguity so that a measurement can satisfy both.

## 10 · Grasslands

Annual herbaceous plants dominate and stay below 2 m.

```text
landcover:DominantCover(landcover:AnnualHerb)
HerbHeight ∈ (−∞, 2) m @herb-stratum-height
```

The guide specifies annual life history and height. Naturalness, grazing and a fixed grass percentage would each narrow this product class.

## 11 · Permanent wetlands

Persistent inundation with 30–60% water cover and more than 10% vegetation.

```text
landcover:ArealCoverage(landcover:SurfaceWater,landcover:Vegetation)
ALL(PermanentlyInundated, WaterFraction ∈ [0.3, 0.6] 1 @area-fraction, VegetationFraction ∈ (0.1, +∞) 1 @area-fraction)
```

Water and vegetation can overlap in plan view. Their independent bounds are neither a two-component partition nor a duration ratio.

## 12 · Croplands

Cultivated cropland occupies at least three fifths of the patch.

```text
landcover:ArealCoverage(landcover:Cropland)
CroplandFraction ∈ [0.6, +∞) 1 @area-fraction
```

The denominator is the whole patch. No annual-only restriction is given here, unlike the WorldCover crop rule.

## 13 · Urban and built-up lands

Impervious artificial surfaces occupy at least 30% of the patch.

```text
landcover:ArealCoverage(landcover:ImperviousSurface)
ImperviousFraction ∈ [0.3, +∞) 1 @area-fraction
```

A built surface fraction suffices for this prototype. Settlement use and continuity are additional criteria in CORINE urban fabric. Apply comparisons on the same ground footprint.

## 14 · Cropland/natural vegetation mosaics

Small cultivated plots account for 40–60% of a mosaic with natural tree, shrub or herb cover.

```text
landcover:ParcelMosaic(landcover:Cropland,landcover:NaturalVegetation)
ALL(CroplandFraction ∈ [0.4, 0.6] 1 @area-fraction, FineGrainedCultivation)
```

Only the cultivated share has numerical bounds. The natural component can have several growth forms. No mandatory equal mixture is implied.

## 15 · Permanent snow and ice

Snow or ice covers at least 60% of the area for a total of at least ten months in the reference year.

```text
landcover:ArealCoverage(landcover:SnowOrIce)
DURATION WHERE (SnowIceFraction ∈ [0.6, +∞) 1 @area-fraction/observation-interval) ≥ 10 month @total-elapsed-time IN 12 month
```

Duration is accumulated only while the area threshold holds. Separate tests for maximum extent and months with any snow would admit the wrong patches.

## 16 · Barren

At least 60% is bare sand, soil or rock and less than 10% carries vegetation.

```text
landcover:ArealCoverage(landcover:ExposedMineral)
ALL(BarrenFraction ∈ [0.6, +∞) 1 @area-fraction, VegetationFraction ∈ (−∞, 0.1) 1 @area-fraction)
```

Both patch-level tests are necessary. The vegetated share excludes exactly 10%. The additional area requirement distinguishes this from WorldCover’s annual vegetation maximum.

## 17 · Water bodies

Permanent water bodies occupy at least 60% of the area.

```text
landcover:ArealCoverage(landcover:SurfaceWater)
PermanentWaterFraction ∈ [0.6, +∞) 1 @area-fraction
```

Measure the footprint of persistent water bodies. A large flood in one observation is insufficient. Code 17 follows this product’s LC_Type1 numbering.
