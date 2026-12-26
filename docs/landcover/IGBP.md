# MODIS IGBP (MCD12Q1 LC_Type1) land-cover rules

This catalog contains 17 class interpretations. The product assigns an annual class to a nominal 500 m pixel. Code 17 denotes water. Fill value 255 records missing input and has no class rule. The notes identify local decisions at shared boundaries and explain how the mixed-forest interval constrains the other forest classes. [MODIS Collection 6.1 guide, Table 3](https://lpdaac.usgs.gov/documents/1409/MCD12_User_Guide_V61.pdf#page=9)

Each block gives the exact ordered composition followed by its typed criteria. Short criterion names belong to `land:` and refer to the root `patch` (`land:CoverPatch`). Brackets include the endpoint and parentheses exclude it. The unit `1` denotes a fraction. The name after `@` is the aggregation and an optional suffix changes the time support from `reference-year`. Attributes use `patch-character`. The proposed configurations, measurement conventions and activation example are in the [prototype guide](README.md). [Runtime catalog](../../src/main/resources/catalogs/igbp_modis61_rules_v1.yaml)

## 1 · Evergreen needleleaf forests

Forest led by evergreen conifers, with trees above 2 m and over 60% tree cover.

Table 3 gives a 40–60% range for each leaf habit in mixed forest. To keep this class distinct from code 5, LAND requires evergreen crowns to occupy more than 60% of the tree canopy.

```text
land:DominantCover(land:EvergreenNeedleleafTree)
ALL(TreeFraction ∈ (0.6, +∞) 1 @area-fraction, CanopyHeight ∈ (2, +∞) m @tree-stratum-height, EvergreenCrownShare ∈ (0.6, +∞) 1 @share-of-tree-canopy)
```

Tree cover and canopy height describe the whole tree stratum. Table 3 gives no separate numeric threshold for needleleaf dominance.

## 2 · Evergreen broadleaf forests

Evergreen broadleaved or palmate trees dominate a canopy above 2 m covering over 60% of the patch.

Table 3 gives a 40–60% range for each leaf habit in mixed forest. To keep this class distinct from code 5, LAND requires evergreen crowns to occupy more than 60% of the tree canopy.

```text
land:DominantCover(land:EvergreenBroadleafTree)
ALL(TreeFraction ∈ (0.6, +∞) 1 @area-fraction, CanopyHeight ∈ (2, +∞) m @tree-stratum-height, EvergreenCrownShare ∈ (0.6, +∞) 1 @share-of-tree-canopy)
```

The broadleaf functional group includes evergreen palms here. The rule measures total tree cover separately from leaf traits.

## 3 · Deciduous needleleaf forests

Deciduous needleleaf trees, typically larch, dominate a forest above the height and cover thresholds.

Table 3 gives a 40–60% range for each leaf habit in mixed forest. To keep this class distinct from code 5, LAND requires deciduous crowns to occupy more than 60% of the tree canopy.

```text
land:DominantCover(land:DeciduousNeedleleafTree)
ALL(TreeFraction ∈ (0.6, +∞) 1 @area-fraction, CanopyHeight ∈ (2, +∞) m @tree-stratum-height, DeciduousCrownShare ∈ (0.6, +∞) 1 @share-of-tree-canopy)
```

Both leaf habit and leaf form matter. Treating all conifers as evergreen would erase this class.

## 4 · Deciduous broadleaf forests

Deciduous broadleaved trees form the dominant group in a canopy over 2 m tall with tree cover above 60%.

Table 3 gives a 40–60% range for each leaf habit in mixed forest. To keep this class distinct from code 5, LAND requires deciduous crowns to occupy more than 60% of the tree canopy.

```text
land:DominantCover(land:DeciduousBroadleafTree)
ALL(TreeFraction ∈ (0.6, +∞) 1 @area-fraction, CanopyHeight ∈ (2, +∞) m @tree-stratum-height, DeciduousCrownShare ∈ (0.6, +∞) 1 @share-of-tree-canopy)
```

The broadleaf group spans many genera. The four single-habit classes share the same tree cover and height thresholds.

## 5 · Mixed forests

Closed forest with evergreen and deciduous trees each accounting for 40–60% of the tree layer.

The tree layer is diagnostic. The two positive crown shares retain evergreen and deciduous components without assigning dominance to either one.

```text
land:DominantCover(land:Tree)
ALL(ALL(TreeFraction ∈ (0.6, +∞) 1 @area-fraction, CanopyHeight ∈ (2, +∞) m @tree-stratum-height), EvergreenCrownShare ∈ [0.4, 0.6] 1 @share-of-tree-canopy, DeciduousCrownShare ∈ [0.4, 0.6] 1 @share-of-tree-canopy)
```

The denominator for habit is the canopy. Total tree cover has its own bound. A 1:1 ratio would discard valid mixtures and confuse this class with CORINE’s leaf-form mixture.

## 6 · Closed shrublands

Woody perennials 1–2 m tall cover over 60% of the patch.

```text
land:DominantCover(land:Shrub)
ALL(ShrubFraction ∈ (0.6, +∞) 1 @area-fraction, ShrubHeight ∈ [1, 2] m @shrub-stratum-height)
```

The strict lower cover bound distinguishes closed shrubland at the same shrub height. The source gives no regular-spacing requirement.

## 7 · Open shrublands

The shrub layer is 1–2 m tall and covers 10–60% of the patch.

```text
land:DominantCover(land:Shrub)
ALL(ShrubFraction ∈ [0.1, 0.6] 1 @area-fraction, ShrubHeight ∈ [1, 2] m @shrub-stratum-height)
```

The printed range includes 60% in this prototype. A shrub-presence pattern alone would collapse this class into closed shrubland.

## 8 · Woody savannas

Woody savanna with 30–60% tree cover and canopy height above 2 m.

```text
land:ArealCoverage(land:Tree)
ALL(TreeFraction ∈ [0.3, 0.6] 1 @area-fraction, CanopyHeight ∈ (2, +∞) m @tree-stratum-height)
```

Table 3 supplies a tree criterion. An obligatory grass abundance or understory ratio would add a condition. The local rule assigns the shared 30% tree cover boundary to code 8.

## 9 · Savannas

Savanna with canopy height above 2 m in the lower tree-cover band starting at 10%.

Table 3 gives 30% tree cover as an endpoint for both savanna classes. LAND assigns exactly 30% to woody savanna (code 8) so the two classes cannot both match.

```text
land:ArealCoverage(land:Tree)
ALL(TreeFraction ∈ [0.1, 0.3) 1 @area-fraction, CanopyHeight ∈ (2, +∞) m @tree-stratum-height)
```

The canopy height test is shared with woody savanna.

## 10 · Grasslands

Annual herbaceous plants dominate and stay below 2 m.

```text
land:DominantCover(land:AnnualHerb)
HerbHeight ∈ (−∞, 2) m @herb-stratum-height
```

The guide specifies annual life history and height. Naturalness, grazing and a fixed grass percentage would each narrow this product class.

## 11 · Permanent wetlands

Persistent inundation with water cover starting at 30% and more than 10% vegetation.

LAND excludes the 60% water endpoint of the Table 3 wetland range to avoid overlap with code 17. Code 17 still requires evidence that permanent water bodies cover at least 60% of the patch.

```text
land:ArealCoverage(land:SurfaceWater,land:Vegetation)
ALL(PermanentlyInundated, WaterFraction ∈ [0.3, 0.6) 1 @area-fraction, VegetationFraction ∈ (0.1, +∞) 1 @area-fraction)
```

Water and vegetation can overlap in plan view. Each fraction uses the whole patch as its denominator.

## 12 · Croplands

Cultivated cropland occupies at least three fifths of the patch.

```text
land:ArealCoverage(land:Cropland)
CroplandFraction ∈ [0.6, +∞) 1 @area-fraction
```

The denominator is the whole patch. No annual-only restriction is given here, unlike the WorldCover crop rule.

## 13 · Urban and built-up lands

Impervious artificial surfaces occupy at least 30% of the patch.

```text
land:ArealCoverage(land:ImperviousSurface)
ImperviousFraction ∈ [0.3, +∞) 1 @area-fraction
```

A built surface fraction suffices for this prototype. Settlement use and continuity are additional criteria in CORINE urban fabric. Apply comparisons on the same ground footprint.

## 14 · Cropland/natural vegetation mosaics

Small cultivated plots occupy at least 40% of a mosaic with natural tree, shrub or herb cover.

LAND excludes the 60% cropland endpoint of the Table 3 mosaic range because code 12 explicitly includes patches with at least 60% cropland.

```text
land:ParcelMosaic(land:Cropland,land:NaturalVegetation)
ALL(CroplandFraction ∈ [0.4, 0.6) 1 @area-fraction, FineGrainedCultivation)
```

Only the cultivated share has numerical bounds. The natural component can have several growth forms. No mandatory equal mixture is implied.

## 15 · Permanent snow and ice

Snow or ice covers at least 60% of the area for a total of at least ten months in the reference year.

```text
land:ArealCoverage(land:SnowOrIce)
DURATION WHERE (SnowIceFraction ∈ [0.6, +∞) 1 @area-fraction/observation-interval) ≥ 10 month @total-elapsed-time IN 12 month
```

Duration is accumulated only while the area threshold holds. Separate tests for maximum extent and months with any snow would admit the wrong patches.

## 16 · Barren

At least 60% is bare sand, soil or rock and less than 10% carries vegetation.

```text
land:ArealCoverage(land:ExposedMineral)
ALL(BarrenFraction ∈ [0.6, +∞) 1 @area-fraction, VegetationFraction ∈ (−∞, 0.1) 1 @area-fraction)
```

Both patch-level tests are necessary. The vegetated share excludes exactly 10%. The additional area requirement distinguishes this from WorldCover’s annual vegetation maximum.

## 17 · Water bodies

Permanent water bodies occupy at least 60% of the area.

```text
land:ArealCoverage(land:SurfaceWater)
PermanentWaterFraction ∈ [0.6, +∞) 1 @area-fraction
```

Measure the footprint of persistent water bodies. A large flood in one observation is insufficient. Code 17 follows this product’s LC_Type1 numbering.
