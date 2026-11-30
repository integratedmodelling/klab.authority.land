# CORINE Land Cover 2018 land-cover rules

This catalog contains 44 class interpretations. CLC polygons use a 25 ha minimum mapping unit and a 100 m minimum width for linear features. The expressions describe a patch supplied by the caller. Production generalization and the regional exceptions mentioned below require additional evidence. [Copernicus illustrated nomenclature guidelines](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/docs/pdf/CLC2018_Nomenclature_illustrated_guide_20190510.pdf)

Each block gives the exact ordered composition followed by its typed criteria. Short criterion names belong to `landcover:` and refer to the root `patch` (`landcover:CoverPatch`). Brackets include the endpoint and parentheses exclude it. The unit `1` denotes a fraction. The name after `@` is the aggregation and an optional suffix changes the time support from `reference-year`. Attributes use `patch-character`. The proposed configurations, measurement conventions and activation example are in the [prototype guide](README.md). [Runtime catalog](../../src/main/resources/catalogs/corine_2018_rules_v1.yaml)

The ordinary forest rules follow the guide’s strict crown-cover bound above 30% and its planted-density alternative. Some applicability lists also use inclusive wording at 30%. Regional low-cover forests, short plantations and mapping exceptions are identified in the relevant class notes.

## 111 · Continuous urban fabric

Joined-up residential fabric with a sealed ground fraction above 80%.

```text
landcover:ContinuousCoverage(landcover:ImperviousSurface)
ALL(ResidentialFabric, ImperviousFraction ∈ (0.8, +∞) 1 @area-fraction)
```

Use the headline strict boundary at 80%. Sealing is measured beneath street trees. Residential use distinguishes a settlement from a paved industrial complex. [CLC 111](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-111.html)

## 112 · Discontinuous urban fabric

Residential fabric broken up by gardens, other vegetation or open ground, with 30–80% sealed ground.

```text
landcover:DiscontinuousCoverage(landcover:ImperviousSurface)
ALL(ResidentialFabric, ImperviousFraction ∈ [0.3, 0.8] 1 @area-fraction)
```

The gaps are structural. They can contain bare soil, so vegetation is not a compulsory second component. The shared boundary at 80% belongs here in this prototype. [CLC 112](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-112.html)

## 121 · Industrial or commercial units and public facilities

A developed unit used for industry, commerce or public services.

```text
landcover:DominantCover(landcover:ArtificialSurface)
ANY(IndustrialUse, CommercialUse, PublicServiceUse)
```

Function separates three admissible uses from housing. The surfaces can include stabilized yards, so no minimum sealed fraction is imposed. [CLC 121](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-121.html)

## 122 · Road and rail networks and associated land

Road or rail corridors with associated land, mapped at a minimum width of 100 m.

```text
landcover:LinearNetwork(landcover:TransportInfrastructure)
ALL(ANY(RoadTransport, RailTransport), MappedCorridorWidth ∈ [100, +∞) m @mapped-corridor-width)
```

The bound is on the delineated corridor including ancillary strips. The guide allows width exaggeration in production, so a measured carriageway width cannot substitute. [CLC 122](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-122.html)

## 123 · Port areas

Harbour infrastructure serving vessels, including working ports and marinas.

```text
landcover:ArealCoverage(landcover:TransportInfrastructure)
WaterTransport
```

Water transport identifies the facility. A dockyard within a port can qualify without open water inside the individual patch. [CLC 123](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-123.html)

## 124 · Airports

Ground installations for air transport, with runways and associated airport land.

```text
landcover:ArealCoverage(landcover:TransportInfrastructure)
AirTransport
```

Operational purpose also covers recognizable retained installations. The prototype leaves the special routing of unsealed sports airstrips to the mapper. [CLC 124](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-124.html)

## 131 · Mineral extraction sites

Surface workings for quarrying or open-pit mining, including workings that have flooded.

```text
landcover:ExcavatedCoverage(landcover:EarthMaterial)
MineralExtraction
```

The excavated form and extraction use distinguish a quarry from a natural exposure. Water can obscure the cut. Deep workings without a surface pit need separate evidence. [CLC 131](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-131.html)

## 132 · Dump sites

Land where municipal, industrial or mining waste has been deposited.

```text
landcover:DepositedCoverage(landcover:DiscardedMaterial)
WasteDisposal
```

An accumulation with disposal use can include mine spoil. No individual waste substance is required, and reclaimed sites require evidence of the current use. [CLC 132](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-132.html)

## 133 · Construction sites

Ground being converted through construction, excavation or earthworks.

```text
landcover:ChangingCoverage(landcover:ArtificialSurface)
UnderConstruction
```

The argument identifies the developing artificial surface. The change is observed during the reference period, before it is necessary to know the eventual use. [CLC 133](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-133.html)

## 141 · Green urban areas

Vegetated open space within or partly enclosed by settlement.

```text
landcover:DominantCover(landcover:Vegetation)
UrbanGreenSpace
```

Urban enclosure and green-space use distinguish a park from agriculture. The rule accepts sites with restricted access. [CLC 141](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-141.html)

## 142 · Sport and leisure facilities

Land devoted to sport or recreation, including grounds with grass, buildings or bare surfaces.

```text
landcover:ArealCoverage(landcover:SurfaceComponent)
ANY(SportUse, LeisureUse)
```

The broad material slot is intentional. The bounds of a golf course or campsite follow its use, so a grass-only test would drop valid sites. [CLC 142](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-142.html)

## 211 · Non-irrigated arable land

Arable parcels under principally rainfed cultivation, including rotational fallow.

```text
landcover:ManagedParcels(landcover:ArableLand)
RainfedCultivation
```

The arable land identity persists during fallow. Occasional portable sprinklers are compatible with the rainfed regime. Greenhouse exceptions need local review. [CLC 211](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-211.html)

## 212 · Permanently irrigated arable land

Arable land regularly supplied with irrigation through permanent works.

```text
landcover:ManagedParcels(landcover:ArableLand)
ALL(RegularIrrigation, FixedIrrigationWorks)
```

A water application and maintained infrastructure are separate requirements. The rule covers the principal case and leaves detailed delivery-method exceptions to the guide. [CLC 212](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-212.html)

## 213 · Rice fields

Rice paddies prepared for cultivation with recurring flooded and exposed phases.

```text
landcover:SeasonalAlternation(landcover:InundatedGround,landcover:ExposedGround)
PaddyRiceCultivation
```

The cycle applies to the managed field across growing seasons. A wet image alone is insufficient. The prototype covers active rotations, with historical evidence needed during fallow. [CLC 213](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-213.html)

## 221 · Vineyards

Managed land in which vineyard parcels occupy the majority of the area.

```text
landcover:PlantedStand(landcover:Grapevine)
VineParcelFraction ∈ (0.5, +∞) 1 @area-fraction
```

The denominator is parcel area including the inter-row space. The guide also uses inclusive wording for mosaics at 50%. Here the headline strict bound is used. [CLC 221](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-221.html)

## 222 · Fruit tree and berry plantations

Orchards and berry plantations for harvest, including nut orchards.

```text
landcover:PlantedStand(landcover:FruitCrop)
ALL(FruitProduction, FruitParcelFraction ∈ [0.5, +∞) 1 @area-fraction)
```

Parcel share handles the mosaic case. FruitCrop covers the orchard and berry group in this legend. Grapevines and olives have their own management classes. [CLC 222](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-222.html)

## 223 · Olive groves

Cultivated olive groves, including mixed planting where olives occupy a majority.

```text
landcover:PlantedStand(landcover:CultivatedOlive)
OliveParcelFraction ∈ (0.5, +∞) 1 @area-fraction
```

The share refers to occupied cultivation area, including spacing between trees. The management context excludes wild olive stands. [CLC 223](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-223.html)

## 231 · Pastures, meadows and other permanent grasslands under agricultural use

Long-lived grass swards used for grazing or mowing, and grasslands shaped by strong human disturbance.

```text
landcover:PersistentCoverage(landcover:Graminoid)
ANY(GrazingUse, ForageMowing, StrongHumanDisturbance)
```

Alternative use evidence distinguishes hay meadows from grazing land. Some abandoned and reclaimed areas require local interpretation. [CLC 231](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-231.html)

## 241 · Annual crops associated with permanent crops

Annual crops occupy a majority of a parcel that also carries permanent crops.

```text
landcover:WithinParcelMixture(landcover:AnnualCrop,landcover:PerennialCrop)
AnnualCropFraction ∈ (0.5, +∞) 1 @area-fraction
```

The two uses coexist in the same parcel. Separate neighbouring fields belong to the mosaic case. Their proportions need not be equal. [CLC 241](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-241.html)

## 242 · Complex cultivation patterns

A fine-grained patchwork of cultivated parcels with different agricultural uses.

```text
landcover:ParcelMosaic(landcover:AgriculturalLand)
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
landcover:ParcelMosaic(landcover:AgriculturalLand,landcover:NaturalCover)
ALL(NaturalPatchFraction ∈ (0.25, 0.75) 1 @area-fraction, LargestComponentParcelArea ∈ (−∞, 25) ha @maximum-parcel-area)
```

NaturalCover includes woodland, wetland, water and rock. Its share lies strictly between 25% and 75% in the principal mosaic case. A fixed agricultural-to-natural ratio would lose this range. [CLC 243](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-243.html)

## 244 · Agro-forestry areas

Forestry trees over cultivated ground or pasture managed as agroforestry.

```text
landcover:OverstoreyAbove(landcover:ForestryTree,landcover:AgriculturalLand)
ALL(AgroforestryManagement, ANY(ArableCultivation, GrazingUse), TreeFraction ∈ (−∞, 0.3] 1 @area-fraction)
```

Joint management distinguishes a dehesa from a meadow with incidental trees. CORINE sends tree cover above 30% to forest. Its typical 10% lower value for dehesas supplies no minimum. Mixed forestry and orchard stands require local interpretation. [CLC 244](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-244.html)

## 311 · Broad-leaved forest

Forest in which broadleaved trees account for over three quarters of the tree canopy.

```text
landcover:DominantCover(landcover:BroadleavedTree)
ALL(ALL(ANY(TreeFraction ∈ (0.3, +∞) 1 @area-fraction, ALL(Plantation, TreeStemDensity ∈ [500, +∞) ha^-1 @stems-per-area)), CanopyHeight ∈ [5, +∞) m @tree-stratum-height), BroadleafCrownShare ∈ (0.75, +∞) 1 @share-of-tree-canopy)
```

Use stand height and the crown-cover or planted-density route. The share is within the canopy. Leaf persistence is independent. The sparse boreal exception is outside this rule. [CLC 311](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-311.html)

## 312 · Coniferous forest

Forest in which conifers account for over three quarters of the tree canopy.

```text
landcover:DominantCover(landcover:ConiferTree)
ALL(ALL(ANY(TreeFraction ∈ (0.3, +∞) 1 @area-fraction, ALL(Plantation, TreeStemDensity ∈ [500, +∞) ha^-1 @stems-per-area)), CanopyHeight ∈ [5, +∞) m @tree-stratum-height), ConiferCrownShare ∈ (0.75, +∞) 1 @share-of-tree-canopy)
```

Deciduous conifers qualify. This prototype models the ordinary stand and plantation density criteria. It omits the short Christmas-tree and sparse boreal exceptions. [CLC 312](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-312.html)

## 313 · Mixed forest

Forest with appreciable broadleaved and coniferous components and neither group exceeding three quarters of the canopy.

```text
landcover:ArealCoverage(landcover:BroadleavedTree,landcover:ConiferTree)
ALL(ALL(ANY(TreeFraction ∈ (0.3, +∞) 1 @area-fraction, ALL(Plantation, TreeStemDensity ∈ [500, +∞) ha^-1 @stems-per-area)), CanopyHeight ∈ [5, +∞) m @tree-stratum-height), BroadleafCrownShare ∈ [0.25, 0.75] 1 @share-of-tree-canopy, ConiferCrownShare ∈ [0.25, 0.75] 1 @share-of-tree-canopy)
```

The inclusive shares follow the applicability list. Mixing can occur within stands or in small adjacent stands. The pair of shares describes leaf form, independent of leaf persistence. [CLC 313](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-313.html)

## 321 · Natural grassland

Low-productivity, largely natural grassland with herbs covering at least half the area and at most 1.5 m tall.

```text
landcover:DominantCover(landcover:NaturalHerb)
ALL(HerbFraction ∈ [0.5, +∞) 1 @area-fraction, HerbHeight ∈ (−∞, 1.5] m @herb-stratum-height, LowHumanInfluence, LowProductivity)
```

The management and productivity criteria distinguish this case from improved pasture. Local exceptions for wet or extensively grazed meadows require contextual evidence. [CLC 321](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-321.html)

## 322 · Moors and heathland

Low, closed heath or moor vegetation maintained as a mature shrub formation.

```text
landcover:ContinuousCoverage(landcover:DwarfShrub)
ClimaxScrub
```

The continuous low stratum and mature state represent the main heath case. Icelandic moss pioneers and tundra variants need further branches. [CLC 322](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-322.html)

## 323 · Sclerophyllous vegetation

Mature scrub with hard-leaved woody plants, including maquis and garrigue.

```text
landcover:DominantCover(landcover:SclerophyllousShrub)
ClimaxScrub
```

The functional leaf trait identifies this vegetation across species. Openness varies between forms, so the arrangement allows both open and dense scrub. [CLC 323](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-323.html)

## 324 · Transitional woodland/shrub

Shrubby or herbaceous ground in transition to or from woodland.

```text
landcover:ChangingCoverage(landcover:WoodyVegetation)
ANY(WoodlandRecovery, WoodlandDegradation)
```

A time series or stand history distinguishes development from stable scrub. Both recovery and degradation qualify, with no assumed time to canopy closure. [CLC 324](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-324.html)

## 331 · Beaches, dunes, and sand plains

Beaches, dunes and flats of sand or gravel with at most one tenth vegetation.

```text
landcover:ArealCoverage(landcover:LooseMineral)
ALL(VegetationFraction ∈ (−∞, 0.1] 1 @area-fraction, NaturalSedimentLandform)
```

The landform qualifier includes inland sediment fields and torrential channel beds. No sea adjacency is required. [CLC 331](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-331.html)

## 332 · Bare rock

Predominantly exposed rock with little or no vegetation.

```text
landcover:ArealCoverage(landcover:Rock)
ALL(RockFraction ∈ [0.9, +∞) 1 @area-fraction, VegetationFraction ∈ (−∞, 0.1) 1 @area-fraction)
```

The ordinary rock-outcrop and scree case uses both source bounds. Salt pans and volcanic ash in the broader guide need their own substrate interpretations. [CLC 332](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-332.html)

## 333 · Sparsely vegetated areas

Open ground with scattered vegetation covering 10–50% of the surface.

```text
landcover:DiscontinuousCoverage(landcover:Vegetation)
ALL(VegetationFraction ∈ [0.1, 0.5] 1 @area-fraction, NaturallyExposedGround)
```

The rest of the patch is naturally bare. Use growing-season evidence for ephemeral vegetation. Exactly 10% can also satisfy a substrate-specific class. [CLC 333](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-333.html)

## 334 · Burnt areas

Recently burned natural woody cover with a recognizable burn scar.

```text
landcover:ChangingCoverage(landcover:WoodyVegetation)
ALL(VisibleBurnScar, TimeSinceFire ∈ (−∞, 1] year @time-since-last-fire)
```

The prior woody cover and visible fire effect distinguish burns from dark soil. The one-year window follows the guide. Later regeneration requires reassessment. [CLC 334](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-334.html)

## 335 · Glaciers and perpetual snow

Perennial snowfields and glaciers, delineated around their seasonal minimum.

```text
landcover:DominantCover(landcover:SnowOrIce)
ALL(Perennial, PerennialSnowIceFraction ∈ [0.5, +∞) 1 @annual-minimum-area-fraction)
```

The half-area tie is assigned to snow or ice for the illustrated mixed-rock case. The threshold is a prototype extension of that delineation case. Debris-covered glaciers need geomorphological evidence. [CLC 335](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-335.html)

## 411 · Inland marshes

Herbaceous inland marsh in low ground subject to flooding and prolonged saturation.

```text
landcover:DominantCover(landcover:WetlandHerb)
ALL(InlandSetting, Waterlogged, FloodProne)
```

The hydrological regime and inland setting distinguish marsh from dry grassland. No single salinity value is forced because inland saline marshes are included. [CLC 411](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-411.html)

## 412 · Peatbogs

Wetland in which peat has accumulated, including bogs affected by peat cutting.

```text
landcover:ArealCoverage(landcover:Peat)
MireOrigin
```

Mire origin distinguishes peat in place from deposited peat products. Active peat-forming vegetation and a fixed thickness would exclude some exploited sites. [CLC 412](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-412.html)

## 421 · Coastal salt marshes

Low coastal vegetation adapted to salt and liable to inundation by seawater.

```text
landcover:ArealCoverage(landcover:SaltTolerantVegetation)
ALL(CoastalSetting, SeaFloodProne)
```

Susceptibility to marine flooding distinguishes this from inland saline marsh. The guide allows sites above the usual high tide. [CLC 421](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-421.html)

## 422 · Salines

Embanked pans used, or still recognizably arranged, for evaporative salt production.

```text
landcover:ImpoundedBasins(landcover:SalineWater)
SaltEvaporationUse
```

The impoundment and use distinguish a saltworks from natural salt marsh. Later abandonment followed by vegetation recovery changes the interpretation. [CLC 422](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-422.html)

## 423 · Intertidal flats

A shore flat exposed at low water and covered again by the tide.

```text
landcover:TidalAlternation(landcover:InundatedGround,landcover:ExposedGround)
IntertidalFlat
```

The tide supplies evidence of recurrence. The substrate can be mud, sand or rock. Site-specific tide periods are left open. [CLC 423](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-423.html)

## 511 · Water courses

River or canal occupying a mapped drainage corridor at least 100 m wide.

```text
landcover:LinearChannel(landcover:FlowingWater)
MappedCorridorWidth ∈ [100, +∞) m @mapped-corridor-width
```

The width can include the seasonal channel bed. The prototype omits detailed rules for dry channels and generalization. [CLC 511](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-511.html)

## 512 · Water bodies

Inland standing water present through most of the year in a lake, pond or reservoir.

```text
landcover:ArealCoverage(landcover:StandingWater)
ALL(InlandSetting, WaterPresentMostOfYear)
```

Standing water and inland setting carry the distinction. The source gives no nine-month cut-off here. Salt lakes and artificial impoundments can qualify. [CLC 512](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-512.html)

## 521 · Coastal lagoons

Coastal brackish or saline water held behind a barrier with restricted sea exchange.

```text
landcover:BarrierEnclosedWater(landcover:SalineWater)
CoastalSetting
```

The configuration records the barrier and restricted exchange even when an inlet opens only seasonally. No fixed salinity is inferred. [CLC 521](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-521.html)

## 522 · Estuaries

River-mouth water within the reach of the rising and falling tide.

```text
landcover:TidalChannel(landcover:FlowingWater)
RiverMouth
```

River discharge and tidal influence are defining. A prescribed salinity would exclude parts of the tidal reach. [CLC 522](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-522.html)

## 523 · Sea and ocean

Marine surface seaward of the low-tide limit, including coastal inlets open to the sea.

```text
landcover:ArealCoverage(landcover:MarineWater)
SeawardOfLowWater
```

The tidal datum separates the sea from exposed intertidal shore. Local delineation of estuary mouths remains a mapping decision. [CLC 523](https://land.copernicus.eu/content/corine-land-cover-nomenclature-guidelines/html/index-clc-523.html)
