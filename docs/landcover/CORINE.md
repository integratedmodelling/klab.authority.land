# CORINE Land Cover 2018 land-cover rules

This catalog contains 44 class interpretations. CLC polygons use a 25 ha minimum mapping unit and a 100 m minimum width for linear features. The expressions describe a patch supplied by the caller. Production generalization and the regional exceptions mentioned below require additional evidence. [Copernicus illustrated nomenclature guidelines](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/docs/pdf/CLC2018_Nomenclature_illustrated_guide_20190510.pdf)

Each block gives the exact ordered composition followed by its typed criteria. Short criterion names belong to `land:` and refer to the root `patch` (`land:CoverPatch`). Brackets include the endpoint and parentheses exclude it. The unit `1` denotes a fraction. The name after `@` is the aggregation and an optional suffix changes the time support from `reference-year`. Attributes use `patch-character`. The proposed configurations, measurement conventions and activation example are in the [prototype guide](README.md). [Runtime catalog](../../src/main/resources/catalogs/corine_2018_rules_v1.yaml)

The ordinary forest rules allow crown cover above 30% or a density of at least 500 stems per hectare. Only mixed forest requires plantation structure for the density alternative. Some applicability lists also use inclusive wording at 30%. Regional low-cover forests, short plantations and mapping exceptions are identified in the relevant class notes.

## 111 · Continuous urban fabric

Joined-up residential fabric with a sealed ground fraction above 80%.

```text
land:ContinuousCoverage(land:ImperviousSurface)
ALL(ResidentialFabric, ImperviousFraction ∈ (0.8, +∞) 1 @area-fraction)
```

Use the headline strict boundary at 80%. Sealing is measured beneath street trees. Residential use distinguishes a settlement from a paved industrial complex. [CLC 111](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-111.html)

## 112 · Discontinuous urban fabric

Residential fabric broken up by gardens, other vegetation or open ground, with 30–80% sealed ground.

```text
land:DiscontinuousCoverage(land:ImperviousSurface)
ALL(ResidentialFabric, ImperviousFraction ∈ [0.3, 0.8] 1 @area-fraction)
```

The gaps are structural. They can contain bare soil, so vegetation is not a compulsory second component. The shared boundary at 80% belongs here in this prototype. [CLC 112](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-112.html)

## 121 · Industrial or commercial units and public facilities

A developed unit used for industry, commerce or public services.

```text
land:DominantCover(land:ArtificialSurface)
ANY(IndustrialUse, CommercialUse, PublicServiceUse)
```

Function separates three admissible uses from housing. The surfaces can include stabilized yards, so no minimum sealed fraction is imposed. [CLC 121](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-121.html)

## 122 · Road and rail networks and associated land

Road or rail corridors with associated land, mapped at a minimum width of 100 m.

```text
land:LinearNetwork(land:TransportInfrastructure)
ALL(ANY(RoadTransport, RailTransport), MappedCorridorWidth ∈ [100, +∞) m @mapped-corridor-width)
```

The bound is on the delineated corridor including ancillary strips. The guide allows width exaggeration in production, so a measured carriageway width cannot substitute. [CLC 122](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-122.html)

## 123 · Port areas

Harbour infrastructure serving vessels, including working ports and marinas.

Use the principal designation of the mapped facility. Where both port and airfield functions define one unit, this interpretation gives the airfield priority under 124. Incidental air traffic does not change a port designation.

```text
land:ArealCoverage(land:TransportInfrastructure)
ALL(WaterTransport, ABSENT AirTransport)
```

Water transport identifies the facility. A dockyard within a port can qualify without open water inside the individual patch. [CLC 123](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-123.html)

## 124 · Airports

Ground installations for air transport, with runways and associated airport land.

```text
land:ArealCoverage(land:TransportInfrastructure)
AirTransport
```

Operational purpose also covers recognizable retained installations. The prototype leaves the special routing of unsealed sports airstrips to the mapper. [CLC 124](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-124.html)

## 131 · Mineral extraction sites

Surface workings for quarrying or open-pit mining, including workings that have flooded.

Use the cut profile for shape and MineralExtraction for the working, including a flooded pit. Neither exposed ground nor current operation is required.

```text
land:SurfaceCut(land:EarthMaterial)
MineralExtraction
```

The excavated form and extraction use distinguish a quarry from a natural exposure. Water can obscure the cut. Deep workings without a surface pit need separate evidence. [CLC 131](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-131.html)

## 132 · Dump sites

Land where municipal, industrial or mining waste has been deposited.

Separate the accumulated surface material from WasteDisposal, which identifies the site even when disposal has ceased.

```text
land:SurfaceAccumulation(land:DiscardedMaterial)
WasteDisposal
```

An accumulation with disposal use can include mine spoil. No individual waste substance is required, and reclaimed sites require evidence of the current use. [CLC 132](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-132.html)

## 133 · Construction sites

Ground being converted through construction, excavation or earthworks.

```text
land:ChangingCoverage(land:ArtificialSurface)
UnderConstruction
```

The argument identifies the developing artificial surface. The change is observed during the reference period, before it is necessary to know the eventual use. [CLC 133](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-133.html)

## 141 · Green urban areas

Vegetated open space within or partly enclosed by settlement.

Reserve 142 for units mapped as sport or leisure facilities. A park can host recreation and include sports grounds below 25 ha while remaining urban green space. The exclusion concerns the function of the whole mapped unit.

```text
land:DominantCover(land:Vegetation)
ALL(UrbanGreenSpace, ABSENT RecreationAndSportUse)
```

Urban enclosure and green-space use distinguish a park from agriculture. The rule accepts sites with restricted access. [CLC 141](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-141.html)

## 142 · Sport and leisure facilities

Land devoted to sport or recreation, including grounds with grass, buildings or bare surfaces.

```text
land:ArealCoverage(land:SurfaceComponent)
ANY(SportUse, LeisureUse)
```

The broad material slot is intentional. The bounds of a golf course or campsite follow its use, so a grass-only test would drop valid sites. [CLC 142](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-142.html)

## 211 · Non-irrigated arable land

Arable parcels under principally rainfed cultivation, including rotational fallow.

Parcel layout and the water regime are independent. This principal rainfed case excludes regular irrigation. Occasional watering and idle infrastructure remain possible. Delivery-method exceptions need local evidence.

```text
land:ParcelCoverage(land:ArableLand)
ALL(RainfedCultivation, ABSENT RegularIrrigation)
```

The arable land identity persists during fallow. Occasional portable sprinklers are compatible with the rainfed regime. Greenhouse exceptions need local review. [CLC 211](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-211.html)

## 212 · Permanently irrigated arable land

Arable land regularly supplied with irrigation through permanent works.

Parcel layout and arable occupation are shared with 211. Regular supply and fixed works must each be established.

```text
land:ParcelCoverage(land:ArableLand)
ALL(RegularIrrigation, FixedIrrigationWorks)
```

A water application and maintained infrastructure are separate requirements. The rule covers the principal case and leaves detailed delivery-method exceptions to the guide. [CLC 212](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-212.html)

## 213 · Rice fields

Rice paddies prepared for cultivation with recurring flooded and exposed phases.

The two ground phases are shared with other inundated sites. SeasonalInundation supplies the seasonal cycle and PaddyRiceCultivation retains the managed use. Neither follows from the sequence alone.

```text
land:RecurringAlternation(land:InundatedGround,land:ExposedGround)
ALL(PaddyRiceCultivation, SeasonalInundation)
```

The cycle applies to the managed field across growing seasons. A wet image alone is insufficient. The prototype covers active rotations, with historical evidence needed during fallow. [CLC 213](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-213.html)

## 221 · Vineyards

Managed land in which vineyard parcels occupy the majority of the area.

The cultivated component establishes vineyard use. Assign inter-row ground to the vineyard footprint once and exclude it from the orchard and olive shares.

```text
land:ParcelCoverage(land:Grapevine)
VineParcelFraction ∈ (0.5, +∞) 1 @area-fraction
```

The denominator is mapped patch area. Inter-row space belongs to the vineyard numerator. The guide also uses inclusive wording for mosaics at 50%. Here the headline strict bound is used. [CLC 221](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-221.html)

## 222 · Fruit tree and berry plantations

Orchards and berry plantations for harvest, including nut orchards.

Count the planted orchard footprint once. The wider fruit group includes grapes, so it cannot substitute for this share after vineyards and olive groves are excluded.

```text
land:ParcelCoverage(land:FruitCrop)
ALL(FruitProduction, FruitParcelFraction ∈ [0.5, +∞) 1 @area-fraction)
```

Parcel share handles the mosaic case. FruitCrop covers the orchard and berry group in this legend. Grapevines and olives have their own management classes. [CLC 222](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-222.html)

## 223 · Olive groves

Cultivated olive groves, including mixed planting where olives occupy a majority.

The cultivated olive component establishes planting. Count the occupied ground once, separately from vineyards and other orchards.

```text
land:ParcelCoverage(land:CultivatedOlive)
OliveParcelFraction ∈ (0.5, +∞) 1 @area-fraction
```

The share refers to occupied cultivation area, including spacing between trees. The management context excludes wild olive stands. [CLC 223](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-223.html)

## 231 · Pastures, meadows and other permanent grasslands under agricultural use

Long-lived grass swards used for grazing or mowing, and grasslands shaped by strong human disturbance.

The graminoid layer prevails. PersistentSward distinguishes lasting grassland from a temporary rotational ley. Grazing, forage mowing and strong disturbance remain alternative findings.

```text
land:DominantCover(land:Graminoid)
ALL(PersistentSward, ANY(GrazingUse, ForageMowing, StrongHumanDisturbance))
```

Alternative use evidence distinguishes hay meadows from grazing land. Some abandoned and reclaimed areas require local interpretation. [CLC 231](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-231.html)

## 241 · Annual crops associated with permanent crops

Annual crops occupy a majority of a parcel that also carries permanent crops.

```text
land:WithinParcelMixture(land:AnnualCrop,land:PerennialCrop)
AnnualCropFraction ∈ (0.5, +∞) 1 @area-fraction
```

The two uses coexist in the same parcel. Separate neighbouring fields belong to the mosaic case. Their proportions need not be equal. [CLC 241](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-241.html)

## 242 · Complex cultivation patterns

A fine-grained patchwork of cultivated parcels with different agricultural uses.

```text
land:ParcelMosaic(land:AgriculturalLand)
ALL(
  ANY(
    ALL(
      AT_LEAST 2(
        ArableParcelFraction ∈ (0, +∞) 1 @area-fraction,
        PastureParcelFraction ∈ (0, +∞) 1 @area-fraction,
        PermanentCropParcelFraction ∈ (0, +∞) 1 @area-fraction),
      LargestCultivationTypeFraction ∈ (−∞, 0.75] 1 @area-fraction),
    ALL(
      ArableParcelFraction ∈ [0, 0] 1 @area-fraction,
      PastureParcelFraction ∈ [0, 0] 1 @area-fraction,
      AT_LEAST 2(
        VineParcelFraction ∈ (0, +∞) 1 @area-fraction,
        FruitParcelFraction ∈ (0, +∞) 1 @area-fraction,
        OliveParcelFraction ∈ (0, +∞) 1 @area-fraction))),
  NaturalPatchFraction ∈ (−∞, 0.25] 1 @area-fraction,
  HouseAndHutFraction ∈ (−∞, 0.3) 1 @area-fraction,
  VineParcelFraction ∈ (−∞, 0.5] 1 @area-fraction,
  FruitParcelFraction ∈ (−∞, 0.5) 1 @area-fraction,
  OliveParcelFraction ∈ (−∞, 0.5] 1 @area-fraction,
  LargestComponentParcelArea ∈ (−∞, 25) ha @maximum-parcel-area)
```

A mosaic can contain two broad cultivation types or several permanent crop types. Natural patches can occupy up to 25%, including rock and water. The prototype assigns exactly 50% fruit to 222 and accepts 50% vine or olive in a mosaic. Household gardens, market gardens and nurseries require separate use evidence. [CLC 242](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-242.html)

## 243 · Land principally occupied by agriculture, with significant areas of natural vegetation

Agricultural parcels intermixed with substantial natural or seminatural patches.

```text
land:ParcelMosaic(land:AgriculturalLand,land:NaturalCover)
ALL(NaturalPatchFraction ∈ (0.25, 0.75) 1 @area-fraction, LargestComponentParcelArea ∈ (−∞, 25) ha @maximum-parcel-area)
```

NaturalCover includes woodland, wetland, water and rock. Its share lies strictly between 25% and 75% in the principal mosaic case. A fixed agricultural-to-natural ratio would lose this range. [CLC 243](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-243.html)

## 244 · Agro-forestry areas

Forestry trees over cultivated ground or pasture managed as agroforestry.

```text
land:OverstoreyAbove(land:ForestryTree,land:AgriculturalLand)
ALL(AgroforestryManagement, ANY(ArableCultivation, GrazingUse), TreeFraction ∈ (−∞, 0.3] 1 @area-fraction)
```

Joint management distinguishes a dehesa from a meadow with incidental trees. CORINE sends tree cover above 30% to forest. Its typical 10% lower value for dehesas supplies no minimum. Mixed forestry and orchard stands require local interpretation. [CLC 244](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-244.html)

## 311 · Broad-leaved forest

Forest in which broadleaved trees account for over three quarters of the tree canopy.

Follow the clarification allowing at least 500 stems per hectare as an alternative to crown cover above 30%, including naturally established stands. The 5 m minimum height and broadleaf share above 75% apply to both routes.

```text
land:DominantCover(land:BroadleavedTree)
ALL(ALL(ANY(TreeFraction ∈ (0.3, +∞) 1 @area-fraction, TreeStemDensity ∈ [500, +∞) ha^-1 @stems-per-area), CanopyHeight ∈ [5, +∞) m @tree-stratum-height), BroadleafCrownShare ∈ (0.75, +∞) 1 @share-of-tree-canopy)
```

The broadleaf share is measured within the canopy. Leaf persistence is independent. The sparse boreal exception is outside this rule. [CLC 311](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-311.html)

## 312 · Coniferous forest

Forest in which conifers account for over three quarters of the tree canopy.

Apply the same alternative to naturally established and planted conifer stands. Either crown cover exceeds 30% or density reaches 500 stems per hectare. Both routes require at least 5 m height and a conifer share above 75%.

```text
land:DominantCover(land:ConiferTree)
ALL(ALL(ANY(TreeFraction ∈ (0.3, +∞) 1 @area-fraction, TreeStemDensity ∈ [500, +∞) ha^-1 @stems-per-area), CanopyHeight ∈ [5, +∞) m @tree-stratum-height), ConiferCrownShare ∈ (0.75, +∞) 1 @share-of-tree-canopy)
```

Deciduous conifers qualify. This prototype omits the short Christmas-tree and sparse boreal exceptions. [CLC 312](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-312.html)

## 313 · Mixed forest

Forest with appreciable broadleaved and coniferous components and neither group exceeding three quarters of the canopy.

The tree layer is diagnostic. Both positive crown shares retain the broadleaf and conifer components, even in adjacent stands. Neither component alone must dominate.

```text
land:DominantCover(land:Tree)
ALL(ALL(ANY(TreeFraction ∈ (0.3, +∞) 1 @area-fraction, ALL(Plantation, TreeStemDensity ∈ [500, +∞) ha^-1 @stems-per-area)), CanopyHeight ∈ [5, +∞) m @tree-stratum-height), BroadleafCrownShare ∈ [0.25, 0.75] 1 @share-of-tree-canopy, ConiferCrownShare ∈ [0.25, 0.75] 1 @share-of-tree-canopy)
```

The inclusive shares follow the applicability list. Mixing can occur within stands or in small adjacent stands. The pair of shares describes leaf form, independent of leaf persistence. [CLC 313](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-313.html)

## 321 · Natural grassland

Low-productivity, largely natural grassland with herbs covering at least half the area and at most 1.5 m tall.

```text
land:DominantCover(land:NaturalHerb)
ALL(HerbFraction ∈ [0.5, +∞) 1 @area-fraction, HerbHeight ∈ (−∞, 1.5] m @herb-stratum-height, LowHumanInfluence, LowProductivity)
```

The management and productivity criteria distinguish this case from improved pasture. Local exceptions for wet or extensively grazed meadows require contextual evidence. [CLC 321](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-321.html)

## 322 · Moors and heathland

Low, closed heath or moor vegetation dominated by dwarf shrubs.

A low closed heath can be mature or maintained by grazing or cutting, as in the managed Drenthe example. Conversion to forest with young planted trees is excluded even while heath dominates.

```text
land:ContinuousCoverage(land:DwarfShrub)
ALL(ANY(ClimaxScrub, HeathMaintenance), ABSENT YoungAfforestation)
```

The continuous low stratum and mature state represent the main heath case. Icelandic moss pioneers and tundra variants need further branches. [CLC 322](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-322.html)

## 323 · Sclerophyllous vegetation

Mature scrub with hard-leaved woody plants, including maquis and garrigue.

Keep the mature scrub requirement and exclude conversion by young forest planting. Natural recovery after fire alone does not establish afforestation.

```text
land:DominantCover(land:SclerophyllousShrub)
ALL(ClimaxScrub, ABSENT YoungAfforestation)
```

The functional leaf trait identifies this vegetation across species. Openness varies between forms, so the arrangement allows both open and dense scrub. [CLC 323](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-323.html)

## 324 · Transitional woodland/shrub

Shrubby or herbaceous ground in transition to or from woodland.

Exclude a fresh scar that still characterizes the patch. Residual damage after a fire can remain visible during recovery or degradation. The trajectory needs independent evidence.

```text
land:ChangingCoverage(land:WoodyVegetation)
ALL(ANY(WoodlandRecovery, WoodlandDegradation), ABSENT VisibleBurnScar)
```

A time series or stand history distinguishes development from stable scrub. Both recovery and degradation qualify, with no assumed time to canopy closure. [CLC 324](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-324.html)

## 331 · Beaches, dunes, and sand plains

Beaches, dunes and flats of sand or gravel with at most one tenth vegetation.

```text
land:ArealCoverage(land:LooseMineral)
ALL(VegetationFraction ∈ (−∞, 0.1] 1 @area-fraction, NaturalSedimentLandform)
```

The landform qualifier includes inland sediment fields and torrential channel beds. No sea adjacency is required. [CLC 331](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-331.html)

## 332 · Bare rock

Predominantly exposed rock with little or no vegetation.

```text
land:ArealCoverage(land:Rock)
ALL(RockFraction ∈ [0.9, +∞) 1 @area-fraction, VegetationFraction ∈ (−∞, 0.1) 1 @area-fraction)
```

The ordinary rock-outcrop and scree case uses both source bounds. Count only exposed, unvegetated rock in the numerator, so that its area is included in the barren mineral footprint on the same patch. Salt pans and volcanic ash in the broader guide need their own substrate interpretations. [CLC 332](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-332.html)

## 333 · Sparsely vegetated areas

Open ground with scattered vegetation covering 10–50% of the surface.

Exclude conversion by young forest planting even where the previous ground cover is still sparse. This does not classify natural regrowth or clear cuts from vegetation fraction alone.

```text
land:DiscontinuousCoverage(land:Vegetation)
ALL(VegetationFraction ∈ [0.1, 0.5] 1 @area-fraction, NaturallyExposedGround, ABSENT YoungAfforestation)
```

The rest of the patch is naturally bare. Use growing-season evidence for ephemeral vegetation. Exactly 10% can also satisfy a substrate-specific class. [CLC 333](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-333.html)

## 334 · Burnt areas

Recently burned natural woody cover with a recognizable burn scar.

Require the prior natural or seminatural woody cover, a diagnostic fresh scar and at most one year since the fire. Exclude patches with regrowth on more than half the area. A residual trace alone cannot route a recovering patch here.

```text
land:ChangingCoverage(land:WoodyVegetation)
ALL(PriorNaturalVegetation, VisibleBurnScar, TimeSinceFire ∈ [0, 1] year @time-since-last-fire, PostFireRecoveryFraction ∈ [0, 0.5] 1 @area-fraction)
```

The prior woody cover and visible fire effect distinguish burns from dark soil. The one-year window follows the guide. Later regeneration requires reassessment. [CLC 334](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-334.html)

## 335 · Glaciers and perpetual snow

Perennial snowfields and glaciers, delineated around their seasonal minimum.

```text
land:DominantCover(land:SnowOrIce)
ALL(Perennial, PerennialSnowIceFraction ∈ [0.5, +∞) 1 @annual-minimum-area-fraction)
```

The half-area tie is assigned to snow or ice for the illustrated mixed-rock case. The threshold is a prototype extension of that delineation case. Debris-covered glaciers need geomorphological evidence. [CLC 335](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-335.html)

## 411 · Inland marshes

Herbaceous inland marsh in low ground subject to flooding and prolonged saturation.

```text
land:DominantCover(land:WetlandHerb)
ALL(InlandSetting, Waterlogged, FloodProne)
```

The hydrological regime and inland setting distinguish marsh from dry grassland. No single salinity value is forced because inland saline marshes are included. [CLC 411](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-411.html)

## 412 · Peatbogs

Wetland in which peat has accumulated, including bogs affected by peat cutting.

```text
land:ArealCoverage(land:Peat)
MireOrigin
```

Mire origin distinguishes peat in place from deposited peat products. Active peat-forming vegetation and a fixed thickness would exclude some exploited sites. [CLC 412](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-412.html)

## 421 · Coastal salt marshes

Low coastal vegetation adapted to salt and liable to inundation by seawater.

```text
land:ArealCoverage(land:SaltTolerantVegetation)
ALL(CoastalSetting, SeaFloodProne)
```

Susceptibility to marine flooding distinguishes this from inland saline marsh. The guide allows sites above the usual high tide. [CLC 421](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-421.html)

## 422 · Salines

Embanked pans used, or still recognizably arranged, for evaporative salt production.

```text
land:ImpoundedBasins(land:SalineWater)
SaltEvaporationUse
```

The impoundment and use distinguish a saltworks from natural salt marsh. Later abandonment followed by vegetation recovery changes the interpretation. [CLC 422](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-422.html)

## 423 · Intertidal flats

A shore flat exposed at low water and covered again by the tide.

Interpret an open, predominantly bare shore as excluding both managed arable production and a mangrove stand on the mapped patch. This allows seaweed and scattered halophytes. Tidal influence alone does not exclude farming.

```text
land:RecurringAlternation(land:InundatedGround,land:ExposedGround)
ALL(IntertidalFlat, TidalInundation, ABSENT MangroveStand, ABSENT ArableCultivation)
```

The tide supplies evidence of recurrence. The substrate can be mud, sand or rock. Site-specific tide periods are left open. [CLC 423](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-423.html)

## 511 · Water courses

River or canal occupying a mapped drainage corridor at least 100 m wide.

A river mouth subject to tides belongs to 522. A non-tidal outlet or a tidal channel away from a river mouth can qualify here if the channel meets the width requirement.

```text
land:LinearChannel(land:FlowingWater)
ALL(MappedCorridorWidth ∈ [100, +∞) m @mapped-corridor-width, ANY(ABSENT RiverMouth, ABSENT TidalInfluence))
```

The width can include the seasonal channel bed. The prototype omits detailed rules for dry channels and generalization. [CLC 511](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-511.html)

## 512 · Water bodies

Inland standing water present through most of the year in a lake, pond or reservoir.

```text
land:ArealCoverage(land:StandingWater)
ALL(InlandSetting, WaterPresentMostOfYear)
```

Standing water and inland setting carry the distinction. The source gives no nine-month cut-off here. Salt lakes and artificial impoundments can qualify. [CLC 512](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-512.html)

## 521 · Coastal lagoons

Coastal brackish or saline water held behind a barrier with restricted sea exchange.

```text
land:BarrierEnclosedWater(land:SalineWater)
CoastalSetting
```

The configuration records the barrier and restricted exchange even when an inlet opens only seasonally. No fixed salinity is inferred. [CLC 521](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-521.html)

## 522 · Estuaries

River-mouth water within the reach of the rising and falling tide.

Use channel geometry with two required patch attributes. RiverMouth states where the reach lies and TidalInfluence states how water level or flow responds. Neither supplies the other.

```text
land:LinearChannel(land:FlowingWater)
ALL(RiverMouth, TidalInfluence)
```

River discharge and tidal influence are defining. A prescribed salinity would exclude parts of the tidal reach. [CLC 522](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-522.html)

## 523 · Sea and ocean

Marine surface seaward of the low-tide limit, including coastal inlets open to the sea.

```text
land:ArealCoverage(land:MarineWater)
SeawardOfLowWater
```

The tidal datum separates the sea from exposed intertidal shore. Local delineation of estuary mouths remains a mapping decision. [CLC 523](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-523.html)
