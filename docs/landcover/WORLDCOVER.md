# ESA WorldCover 2021 v200 land-cover rules

This catalog contains 11 class interpretations. The native 2021 product maps 10 m cells. The expressions can be tested on a common patch when the caller can supply evidence at that support. Code 95 is mangroves. The other codes run by tens from 10 through 100. [ESA WorldCover product user manual, Table 3](https://worldcover2021.esa.int/data/docs/WorldCover_PUM_V2.0.pdf#page=15)

Each block gives the exact ordered composition followed by its typed criteria. Short criterion names belong to `land:` and refer to the root `patch` (`land:CoverPatch`). Brackets include the endpoint and parentheses exclude it. The unit `1` denotes a fraction. The name after `@` is the aggregation and an optional suffix changes the time support from `reference-year`. Attributes use `patch-character`. The proposed configurations, measurement conventions and activation example are in the [prototype guide](README.md). [Runtime catalog](../../src/main/resources/catalogs/worldcover_2021_rules_v1.yaml)

## 10 · Tree cover

Tree-led cover with crowns over at least 10% of the patch, including tree plantations and freshwater-flooded stands.

```text
land:DominantCover(land:Tree)
ALL(TreeFraction ∈ [0.1, +∞) 1 @area-fraction, ABSENT MangroveStand)
```

Dominance refers to the upper tree layer even where the understory covers more ground. A separate negative mangrove finding implements the routing to code 95.

## 20 · Shrubland

Natural woody shrubs below 5 m occupy at least 10%. Scattered trees cover less than 10%.

```text
land:DominantCover(land:NaturalShrub)
ALL(NaturalShrubFraction ∈ [0.1, +∞) 1 @area-fraction, ShrubHeight ∈ (−∞, 5) m @shrub-stratum-height, TreeFraction ∈ (−∞, 0.1) 1 @area-fraction)
```

Herbs may occupy any fraction below the shrubs. NaturalShrub denotes multi-stemmed woody perennials in this legend. The strict tree bound is independent of shrub cover.

## 30 · Grassland

Natural herbaceous vegetation occupies at least 10% and woody vegetation occupies less than 10%.

```text
land:DominantCover(land:NaturalHerb)
ALL(NaturalHerbFraction ∈ [0.1, +∞) 1 @area-fraction, WoodyFraction ∈ (−∞, 0.1) 1 @area-fraction, ABSENT RegularlyFlooded, ABSENT PermanentlyInundated)
```

WoodyFraction measures the combined footprint of trees and shrubs. Pasture use is admissible. Unharvested fallow can qualify when the herb-cover conditions are met.

Reserve natural herb cover with permanent or regularly recurring inundation for class 90. This local priority allows isolated flooding and does not treat soil saturation alone as inundation.

## 40 · Cropland

Annual herbaceous crops can be harvested within twelve months of sowing or planting.

Annual crop occupation suffices for the cover component. The product specifies no parcel boundaries or minimum patch fraction. Retain the crop-cycle limit and greenhouse exclusion.

```text
land:ArealCoverage(land:AnnualCrop)
ALL(TimeToHarvestability ∈ (−∞, 12] month @planting-to-harvestability/crop-cycle, ABSENT GreenhouseCultivation)
```

Use the crop cycle even when it crosses New Year. A harvest need not have taken place. Woody plantations and greenhouses follow other WorldCover classes.

## 50 · Built-up

Buildings, roads, railways and similar structures cover the ground.

```text
land:DominantCover(land:BuiltStructure)
ALL(ABSENT UrbanGreenSpace, ABSENT WasteDisposal, ABSENT MineralExtraction)
```

The prototype tests the principal exclusions for green space, dumps and workings. Structures include greenhouse roofs. The manual gives no numeric sealing threshold.

## 60 · Bare / sparse vegetation

Soil, sand or rock is exposed and vegetation never exceeds 10% during the reference year.

```text
land:DominantCover(land:ExposedMineral)
VegetationFraction ∈ (−∞, 0.1] 1 @annual-maximum-area-fraction
```

An annual maximum makes even a short green season relevant. A single dry-season measurement cannot establish the class.

## 70 · Snow and ice

Persistent snow cover or glacier ice occupies the area.

```text
land:DominantCover(land:SnowOrIce)
Perennial
```

Persistence needs evidence across the melt season. The source gives no fraction or duration in months. This leaves room for a narrower CORINE mixed-rock rule.

## 80 · Permanent water bodies

A lake, reservoir or river occupies the area for more than nine months in the year. Frozen conditions may last less than nine months.

```text
land:ArealCoverage(land:SurfaceWater)
ALL(WaterBodyDuration ∈ (9, +∞) month @total-water-body-time, FrozenWaterDuration ∈ (−∞, 9) month @total-ice-covered-water-time)
```

Fresh and saline inland waters qualify. The water-body clock can continue while the surface is frozen. Both endpoints at nine months are strict.

## 90 · Herbaceous wetland

Natural herbs cover at least 10% of a wetland subject to persistent or recurrent flooding.

```text
land:DominantCover(land:NaturalHerb)
ALL(NaturalHerbFraction ∈ [0.1, +∞) 1 @area-fraction, ANY(PermanentlyInundated, RegularlyFlooded), ABSENT MangroveStand)
```

Either hydrological regime suffices. Herb-layer dominance rules out swamp forest as the defining layer, and the explicit exclusion routes mangrove stands to 95.

## 95 · Mangroves

A salt-tolerant mangrove community occupies a sheltered tropical intertidal shore or estuary.

The two ground phases describe the substrate. TidalInundation identifies the driver separately from the community and its sheltered tropical setting.

```text
land:RecurringAlternation(land:InundatedGround,land:ExposedGround)
ALL(MangroveStand, ShelteredTropicalCoast, TidalInundation)
```

The tidal arrangement concerns the substrate. Mangroves can contain numerous unrelated taxa, so rooting the definition in a single tree genus would be misleading.

## 100 · Moss and lichen

Mosses, lichens or both form the surface cover.

```text
land:DominantCover(land:Cryptogam)
ANY(MossCover, LichenCover)
```

The alternatives allow either component to establish cover with the composition. The source assigns no numeric cutoff and does not require moss and lichen to occur together.
