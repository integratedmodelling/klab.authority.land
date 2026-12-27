// Generated from LandAudit.vue and its local modules with tools/build-audit.mjs
import { Fragment, computed, createBlock, createCommentVNode, createElementBlock, createElementVNode, createTextVNode, createVNode, nextTick, normalizeClass, normalizeStyle, onActivated, onBeforeUnmount, onDeactivated, onMounted, openBlock, ref, renderList, resolveComponent, shallowReactive, shallowRef, toDisplayString, unref, vModelCheckbox, vModelSelect, vModelText, watch, withDirectives, withKeys, withModifiers } from "vue";

//#region src/main/webui/land-audit-reference.json
var land_audit_reference_default = {
	title: "Stage 6 + NLCD · 2026-12-26",
	revision: "83b99b98970ba67ede3b4e4e40e69d3e83ddc551b8c0efb2f308f84e3ac00450",
	policyFingerprint: "reference:06a1b395372b48d514c81d5edcecbfb3bc30cfab17e01ad50154b1ad0ed5de33",
	domain: "LULC",
	mode: "RULES",
	worldview: "imod",
	coverageComparison: "COMPLETE",
	catalogs: [
		{
			"id": "corine_2018_rules_v1",
			"title": "CORINE Land Cover 2018",
			"edition": "CLC 1990–2018 nomenclature, illustrated guidelines v10 (2019)",
			"version": "prototype-1",
			"entries": [
				{
					"code": "111",
					"label": "Continuous urban fabric",
					"alias": "ContinuousUrbanFabric",
					"parents": []
				},
				{
					"code": "112",
					"label": "Discontinuous urban fabric",
					"alias": "DiscontinuousUrbanFabric",
					"parents": []
				},
				{
					"code": "121",
					"label": "Industrial or commercial units and public facilities",
					"alias": "IndustrialOrCommercialUnits",
					"parents": []
				},
				{
					"code": "122",
					"label": "Road and rail networks and associated land",
					"alias": "RoadAndRailNetworks",
					"parents": []
				},
				{
					"code": "123",
					"label": "Port areas",
					"alias": "PortAreas",
					"parents": []
				},
				{
					"code": "124",
					"label": "Airports",
					"alias": "Airports",
					"parents": []
				},
				{
					"code": "131",
					"label": "Mineral extraction sites",
					"alias": "MineralExtractionSites",
					"parents": []
				},
				{
					"code": "132",
					"label": "Dump sites",
					"alias": "DumpSites",
					"parents": []
				},
				{
					"code": "133",
					"label": "Construction sites",
					"alias": "ConstructionSites",
					"parents": []
				},
				{
					"code": "141",
					"label": "Green urban areas",
					"alias": "GreenUrbanAreas",
					"parents": []
				},
				{
					"code": "142",
					"label": "Sport and leisure facilities",
					"alias": "SportAndLeisureFacilities",
					"parents": []
				},
				{
					"code": "211",
					"label": "Non-irrigated arable land",
					"alias": "NonIrrigatedArableLand",
					"parents": []
				},
				{
					"code": "212",
					"label": "Permanently irrigated arable land",
					"alias": "PermanentlyIrrigatedLand",
					"parents": []
				},
				{
					"code": "213",
					"label": "Rice fields",
					"alias": "RiceFields",
					"parents": []
				},
				{
					"code": "221",
					"label": "Vineyards",
					"alias": "Vineyards",
					"parents": []
				},
				{
					"code": "222",
					"label": "Fruit tree and berry plantations",
					"alias": "FruitTreesAndBerryPlantations",
					"parents": []
				},
				{
					"code": "223",
					"label": "Olive groves",
					"alias": "OliveGroves",
					"parents": []
				},
				{
					"code": "231",
					"label": "Pastures, meadows and other permanent grasslands under agricultural use",
					"alias": "Pastures",
					"parents": []
				},
				{
					"code": "241",
					"label": "Annual crops associated with permanent crops",
					"alias": "AnnualCropsWithPermanentCrops",
					"parents": []
				},
				{
					"code": "242",
					"label": "Complex cultivation patterns",
					"alias": "ComplexCultivationPatterns",
					"parents": []
				},
				{
					"code": "243",
					"label": "Land principally occupied by agriculture, with significant areas of natural vegetation",
					"alias": "AgricultureWithNaturalVegetation",
					"parents": []
				},
				{
					"code": "244",
					"label": "Agro-forestry areas",
					"alias": "AgroForestryAreas",
					"parents": []
				},
				{
					"code": "311",
					"label": "Broad-leaved forest",
					"alias": "BroadLeavedForest",
					"parents": []
				},
				{
					"code": "312",
					"label": "Coniferous forest",
					"alias": "ConiferousForest",
					"parents": []
				},
				{
					"code": "313",
					"label": "Mixed forest",
					"alias": "MixedForest",
					"parents": []
				},
				{
					"code": "321",
					"label": "Natural grassland",
					"alias": "NaturalGrassland",
					"parents": []
				},
				{
					"code": "322",
					"label": "Moors and heathland",
					"alias": "MoorsAndHeathland",
					"parents": []
				},
				{
					"code": "323",
					"label": "Sclerophyllous vegetation",
					"alias": "SclerophyllousVegetation",
					"parents": []
				},
				{
					"code": "324",
					"label": "Transitional woodland/shrub",
					"alias": "TransitionalWoodlandShrub",
					"parents": []
				},
				{
					"code": "331",
					"label": "Beaches, dunes, and sand plains",
					"alias": "BeachesDunesSands",
					"parents": []
				},
				{
					"code": "332",
					"label": "Bare rock",
					"alias": "BareRock",
					"parents": []
				},
				{
					"code": "333",
					"label": "Sparsely vegetated areas",
					"alias": "SparselyVegetatedAreas",
					"parents": []
				},
				{
					"code": "334",
					"label": "Burnt areas",
					"alias": "BurntAreas",
					"parents": []
				},
				{
					"code": "335",
					"label": "Glaciers and perpetual snow",
					"alias": "GlaciersAndPerpetualSnow",
					"parents": []
				},
				{
					"code": "411",
					"label": "Inland marshes",
					"alias": "InlandMarshes",
					"parents": []
				},
				{
					"code": "412",
					"label": "Peatbogs",
					"alias": "Peatbogs",
					"parents": []
				},
				{
					"code": "421",
					"label": "Coastal salt marshes",
					"alias": "SaltMarshes",
					"parents": []
				},
				{
					"code": "422",
					"label": "Salines",
					"alias": "Salines",
					"parents": []
				},
				{
					"code": "423",
					"label": "Intertidal flats",
					"alias": "IntertidalFlats",
					"parents": []
				},
				{
					"code": "511",
					"label": "Water courses",
					"alias": "WaterCourses",
					"parents": []
				},
				{
					"code": "512",
					"label": "Water bodies",
					"alias": "InlandWaterBodies",
					"parents": []
				},
				{
					"code": "521",
					"label": "Coastal lagoons",
					"alias": "CoastalLagoons",
					"parents": []
				},
				{
					"code": "522",
					"label": "Estuaries",
					"alias": "Estuaries",
					"parents": []
				},
				{
					"code": "523",
					"label": "Sea and ocean",
					"alias": "SeaAndOcean",
					"parents": []
				}
			]
		},
		{
			"id": "igbp_modis61_rules_v1",
			"title": "MODIS IGBP 6.1",
			"edition": "MCD12Q1 Collection 6.1, LC_Type1, Table 3",
			"version": "prototype-1",
			"entries": [
				{
					"code": "1",
					"label": "Evergreen needleleaf forests",
					"alias": "EvergreenNeedleleafForest",
					"parents": []
				},
				{
					"code": "2",
					"label": "Evergreen broadleaf forests",
					"alias": "EvergreenBroadleafForest",
					"parents": []
				},
				{
					"code": "3",
					"label": "Deciduous needleleaf forests",
					"alias": "DeciduousNeedleleafForest",
					"parents": []
				},
				{
					"code": "4",
					"label": "Deciduous broadleaf forests",
					"alias": "DeciduousBroadleafForest",
					"parents": []
				},
				{
					"code": "5",
					"label": "Mixed forests",
					"alias": "MixedForest",
					"parents": []
				},
				{
					"code": "6",
					"label": "Closed shrublands",
					"alias": "ClosedShrubland",
					"parents": []
				},
				{
					"code": "7",
					"label": "Open shrublands",
					"alias": "OpenShrubland",
					"parents": []
				},
				{
					"code": "8",
					"label": "Woody savannas",
					"alias": "WoodySavanna",
					"parents": []
				},
				{
					"code": "9",
					"label": "Savannas",
					"alias": "Savanna",
					"parents": []
				},
				{
					"code": "10",
					"label": "Grasslands",
					"alias": "Grassland",
					"parents": []
				},
				{
					"code": "11",
					"label": "Permanent wetlands",
					"alias": "PermanentWetland",
					"parents": []
				},
				{
					"code": "12",
					"label": "Croplands",
					"alias": "Cropland",
					"parents": []
				},
				{
					"code": "13",
					"label": "Urban and built-up lands",
					"alias": "UrbanAndBuiltUp",
					"parents": []
				},
				{
					"code": "14",
					"label": "Cropland/natural vegetation mosaics",
					"alias": "CroplandNaturalVegetationMosaic",
					"parents": []
				},
				{
					"code": "15",
					"label": "Permanent snow and ice",
					"alias": "PermanentSnowAndIce",
					"parents": []
				},
				{
					"code": "16",
					"label": "Barren",
					"alias": "Barren",
					"parents": []
				},
				{
					"code": "17",
					"label": "Water bodies",
					"alias": "WaterBodies",
					"parents": []
				}
			]
		},
		{
			"id": "worldcover_2021_rules_v1",
			"title": "ESA WorldCover 2021",
			"edition": "WorldCover 2021 v200, Product User Manual v2.0, Table 3",
			"version": "prototype-1",
			"entries": [
				{
					"code": "10",
					"label": "Tree cover",
					"alias": "TreeCover",
					"parents": []
				},
				{
					"code": "20",
					"label": "Shrubland",
					"alias": "Shrubland",
					"parents": []
				},
				{
					"code": "30",
					"label": "Grassland",
					"alias": "Grassland",
					"parents": []
				},
				{
					"code": "40",
					"label": "Cropland",
					"alias": "Cropland",
					"parents": []
				},
				{
					"code": "50",
					"label": "Built-up",
					"alias": "BuiltUp",
					"parents": []
				},
				{
					"code": "60",
					"label": "Bare / sparse vegetation",
					"alias": "BareSparseVegetation",
					"parents": []
				},
				{
					"code": "70",
					"label": "Snow and ice",
					"alias": "SnowAndIce",
					"parents": []
				},
				{
					"code": "80",
					"label": "Permanent water bodies",
					"alias": "PermanentWaterBodies",
					"parents": []
				},
				{
					"code": "90",
					"label": "Herbaceous wetland",
					"alias": "HerbaceousWetland",
					"parents": []
				},
				{
					"code": "95",
					"label": "Mangroves",
					"alias": "Mangroves",
					"parents": []
				},
				{
					"code": "100",
					"label": "Moss and lichen",
					"alias": "MossAndLichen",
					"parents": []
				}
			]
		},
		{
			"id": "land_dependencies_v1",
			"title": "LAND shared cover dependencies",
			"edition": "LAND shared dependencies 1",
			"version": "draft-1",
			"entries": [
				{
					"code": "Vegetation",
					"label": "Vegetation",
					"alias": "Vegetation",
					"parents": [],
					"meaning": "Living vegetation occurs on the patch. No cover minimum or management status is required."
				},
				{
					"code": "WoodyCover",
					"label": "Woody Cover",
					"alias": "WoodyCover",
					"parents": ["Vegetation"],
					"meaning": "Woody vegetation occurs, including shrubs or trees."
				},
				{
					"code": "Trees",
					"label": "Trees",
					"alias": "Trees",
					"parents": ["WoodyCover"],
					"meaning": "Trees occur, including trees in open stands. No dominance is required."
				},
				{
					"code": "Shrubs",
					"label": "Shrubs",
					"alias": "Shrubs",
					"parents": ["WoodyCover"],
					"meaning": "Shrubs occur, including dwarf and sclerophyllous shrubs."
				},
				{
					"code": "HerbaceousCover",
					"label": "Herbaceous Cover",
					"alias": "HerbaceousCover",
					"parents": ["Vegetation"],
					"meaning": "Herbs occur, including grass-like plants and wetland herbs."
				},
				{
					"code": "NaturalVegetation",
					"label": "Natural Vegetation",
					"alias": "NaturalVegetation",
					"parents": ["Vegetation"],
					"meaning": "Vegetation of natural or seminatural origin occurs."
				},
				{
					"code": "ArtificialSurface",
					"label": "Artificial Surface",
					"alias": "ArtificialSurface",
					"parents": [],
					"meaning": "Construction, paving or other artificial surface occurs. Permeability is unrestricted."
				},
				{
					"code": "Structures",
					"label": "Structures",
					"alias": "Structures",
					"parents": ["ArtificialSurface"],
					"meaning": "A building, constructed way or other structure occurs."
				},
				{
					"code": "SealedSurface",
					"label": "Sealed Surface",
					"alias": "SealedSurface",
					"parents": ["ArtificialSurface"],
					"meaning": "Some ground is sealed. A particular impervious fraction needs separate evidence."
				},
				{
					"code": "Cropland",
					"label": "Cropland",
					"alias": "Cropland",
					"parents": [],
					"meaning": "Land allocated to crops occurs, including rotation fallow. No delineated parcels are required."
				},
				{
					"code": "ExposedMineral",
					"label": "Exposed Mineral",
					"alias": "ExposedMineral",
					"parents": [],
					"meaning": "Exposed mineral material occurs, including loose sediment or rock."
				},
				{
					"code": "SnowOrIce",
					"label": "Snow Or Ice",
					"alias": "SnowOrIce",
					"parents": [],
					"meaning": "Snow or ice occurs as land cover, without a persistence threshold."
				},
				{
					"code": "SurfaceWater",
					"label": "Surface Water",
					"alias": "SurfaceWater",
					"parents": [],
					"meaning": "Surface water occurs in a water body or on inundated ground. A channel or basin arrangement is a separate request."
				},
				{
					"code": "WetGround",
					"label": "Wet Ground",
					"alias": "WetGround",
					"parents": [],
					"meaning": "Ground is waterlogged, recurrently flooded or permanently inundated. This hydrological screen includes managed flooding. It does not delimit a wetland ecosystem."
				},
				{
					"code": "DominantTrees",
					"label": "Dominant Trees",
					"alias": "DominantTrees",
					"parents": ["Trees"],
					"meaning": "Trees form the prevailing or diagnostic upper layer. No minimum crown fraction is asserted."
				},
				{
					"code": "TreesAtLeast10",
					"label": "Trees At Least 10",
					"alias": "TreesAtLeast10",
					"parents": ["Trees"],
					"meaning": "Tree crowns cover at least 10% of the patch. Dominance is independent."
				},
				{
					"code": "DenseTallTrees",
					"label": "Dense Tall Trees",
					"alias": "DenseTallTrees",
					"parents": ["DominantTrees", "TreesAtLeast10"],
					"meaning": "The tree layer leads, exceeds 60% cover and is taller than 2 m. Leaf habit is unrestricted."
				},
				{
					"code": "BroadleavedTrees",
					"label": "Broadleaved Trees",
					"alias": "BroadleavedTrees",
					"parents": ["DominantTrees"],
					"meaning": "The prevailing tree layer is broadleaved. No evergreen or deciduous habit is required."
				},
				{
					"code": "ConiferTrees",
					"label": "Conifer Trees",
					"alias": "ConiferTrees",
					"parents": ["DominantTrees"],
					"meaning": "Conifers lead the tree layer regardless of leaf retention."
				},
				{
					"code": "NaturalShrubs",
					"label": "Natural Shrubs",
					"alias": "NaturalShrubs",
					"parents": ["NaturalVegetation", "Shrubs"],
					"meaning": "Shrubs of natural or seminatural origin occur."
				},
				{
					"code": "NaturalHerbs",
					"label": "Natural Herbs",
					"alias": "NaturalHerbs",
					"parents": ["NaturalVegetation", "HerbaceousCover"],
					"meaning": "Natural or seminatural herbaceous cover occurs."
				},
				{
					"code": "Graminoids",
					"label": "Graminoids",
					"alias": "Graminoids",
					"parents": ["HerbaceousCover"],
					"meaning": "Grasses or grass-like plants occur."
				},
				{
					"code": "Cryptogams",
					"label": "Cryptogams",
					"alias": "Cryptogams",
					"parents": ["Vegetation"],
					"meaning": "Moss, lichen or other mapped cryptogamic cover occurs."
				},
				{
					"code": "SaltTolerantVegetation",
					"label": "Salt Tolerant Vegetation",
					"alias": "SaltTolerantVegetation",
					"parents": ["Vegetation"],
					"meaning": "A salt-tolerant vegetation group occurs. No specific tidal regime is required."
				},
				{
					"code": "ResidentialSealing",
					"label": "Residential Sealing",
					"alias": "ResidentialSealing",
					"parents": ["SealedSurface"],
					"meaning": "A sealed surface is associated with residential fabric."
				},
				{
					"code": "CropParcels",
					"label": "Crop Parcels",
					"alias": "CropParcels",
					"parents": ["Cropland"],
					"meaning": "Crop cover occupies one or more delineated parcels."
				},
				{
					"code": "PerennialCropParcels",
					"label": "Perennial Crop Parcels",
					"alias": "PerennialCropParcels",
					"parents": ["CropParcels"],
					"meaning": "A perennial crop occupies delineated parcels."
				},
				{
					"code": "LowVegetationMineral",
					"label": "Low Vegetation Mineral",
					"alias": "LowVegetationMineral",
					"parents": ["ExposedMineral"],
					"meaning": "Mineral ground is exposed and vegetation covers at most 10% of the patch. Accept a patch fraction or an annual maximum on the same patch. Neither statistic is converted to the other."
				},
				{
					"code": "PerennialSnowOrIce",
					"label": "Perennial Snow Or Ice",
					"alias": "PerennialSnowOrIce",
					"parents": ["SnowOrIce"],
					"meaning": "Snow or ice persists across years. Presence alone and annual duration alone are insufficient."
				},
				{
					"code": "PersistentWaterBody",
					"label": "Persistent Water Body",
					"alias": "PersistentWaterBody",
					"parents": ["SurfaceWater"],
					"meaning": "A water body lasts through most of the year, occupies at least 60% as permanent water or is recorded for over nine months. These are alternative sufficient tests, with no universal area or ice limit."
				},
				{
					"code": "WetHerbaceousCover",
					"label": "Wet Herbaceous Cover",
					"alias": "WetHerbaceousCover",
					"parents": ["WetGround", "HerbaceousCover"],
					"meaning": "Herbs occur on waterlogged, recurrently flooded or permanently inundated ground."
				},
				{
					"code": "PermanentInundation",
					"label": "Permanent Inundation",
					"alias": "PermanentInundation",
					"parents": ["SurfaceWater", "WetGround"],
					"meaning": "Inundation persists through the annual cycle."
				},
				{
					"code": "TransportNetwork",
					"label": "Transport Network",
					"alias": "TransportNetwork",
					"parents": [],
					"meaning": "Constructed transport corridors form a network. Mode and mapped width are unrestricted."
				},
				{
					"code": "MaterialCut",
					"label": "Material Cut",
					"alias": "MaterialCut",
					"parents": [],
					"meaning": "Earth material forms the surface of a cut or hollow. Its origin is unrestricted."
				},
				{
					"code": "WasteAccumulation",
					"label": "Waste Accumulation",
					"alias": "WasteAccumulation",
					"parents": [],
					"meaning": "Discarded material forms a surface layer or heap."
				},
				{
					"code": "ArtificialChange",
					"label": "Artificial Change",
					"alias": "ArtificialChange",
					"parents": [],
					"meaning": "Artificial surface is developing or being lost. The direction is unspecified."
				},
				{
					"code": "WoodyChange",
					"label": "Woody Change",
					"alias": "WoodyChange",
					"parents": [],
					"meaning": "Woody vegetation is developing, recovering or being lost."
				},
				{
					"code": "RecreationSite",
					"label": "Recreation Site",
					"alias": "RecreationSite",
					"parents": [],
					"meaning": "A recreation or sport function characterizes the mapped unit. No specific surface material is required."
				},
				{
					"code": "MixedCropParcel",
					"label": "Mixed Crop Parcel",
					"alias": "MixedCropParcel",
					"parents": [],
					"meaning": "Annual and perennial crops occur together within a parcel."
				},
				{
					"code": "AgriculturalMosaic",
					"label": "Agricultural Mosaic",
					"alias": "AgriculturalMosaic",
					"parents": [],
					"meaning": "A mosaic of agricultural parcels or patches occurs. Other components are unspecified."
				},
				{
					"code": "FarmAndNaturalMosaic",
					"label": "Farm And Natural Mosaic",
					"alias": "FarmAndNaturalMosaic",
					"parents": [],
					"meaning": "Agricultural and natural cover occur as distinct parts of a parcel mosaic, without a shared minimum share."
				},
				{
					"code": "TreesAboveFarms",
					"label": "Trees Above Farms",
					"alias": "TreesAboveFarms",
					"parents": [],
					"meaning": "Trees form an upper layer above agricultural land."
				},
				{
					"code": "Peat",
					"label": "Peat",
					"alias": "Peat",
					"parents": [],
					"meaning": "A peat surface occurs. Neither active accumulation nor present waterlogging follows."
				},
				{
					"code": "ImpoundedWater",
					"label": "Impounded Water",
					"alias": "ImpoundedWater",
					"parents": [],
					"meaning": "Surface water occupies embanked or partitioned basins, independent of salinity or use."
				},
				{
					"code": "WaterChannel",
					"label": "Water Channel",
					"alias": "WaterChannel",
					"parents": [],
					"meaning": "Surface water follows a channel. Neither tidal influence nor a minimum width is required."
				},
				{
					"code": "BarrierEnclosedWater",
					"label": "Barrier Enclosed Water",
					"alias": "BarrierEnclosedWater",
					"parents": [],
					"meaning": "A barrier limits exchange between the water body and adjacent waters."
				},
				{
					"code": "FloodExposureCycle",
					"label": "Flood Exposure Cycle",
					"alias": "FloodExposureCycle",
					"parents": [],
					"meaning": "Inundation and exposure recur in alternation. Neither use nor driver is specified."
				},
				{
					"code": "TidalExposureCycle",
					"label": "Tidal Exposure Cycle",
					"alias": "TidalExposureCycle",
					"parents": ["FloodExposureCycle"],
					"meaning": "Tides repeatedly inundate ground that is also exposed."
				}
			]
		},
		{
			"id": "nlcd_us_rules_v1",
			"title": "US NLCD · legacy legend",
			"edition": "MRLC legacy NLCD class legend, 20 codes, accessed 2026-12-26",
			"version": "1.0.0",
			"entries": [
				{
					"code": "11",
					"label": "Open Water",
					"alias": "OpenWater",
					"parents": []
				},
				{
					"code": "12",
					"label": "Perennial Ice/Snow",
					"alias": "PerennialIceSnow",
					"parents": []
				},
				{
					"code": "21",
					"label": "Developed, Open Space",
					"alias": "DevelopedOpenSpace",
					"parents": []
				},
				{
					"code": "22",
					"label": "Developed, Low Intensity",
					"alias": "DevelopedLowIntensity",
					"parents": []
				},
				{
					"code": "23",
					"label": "Developed, Medium Intensity",
					"alias": "DevelopedMediumIntensity",
					"parents": []
				},
				{
					"code": "24",
					"label": "Developed High Intensity",
					"alias": "DevelopedHighIntensity",
					"parents": []
				},
				{
					"code": "31",
					"label": "Barren Land (Rock/Sand/Clay)",
					"alias": "BarrenLand",
					"parents": []
				},
				{
					"code": "41",
					"label": "Deciduous Forest",
					"alias": "DeciduousForest",
					"parents": []
				},
				{
					"code": "42",
					"label": "Evergreen Forest",
					"alias": "EvergreenForest",
					"parents": []
				},
				{
					"code": "43",
					"label": "Mixed Forest",
					"alias": "MixedForest",
					"parents": []
				},
				{
					"code": "51",
					"label": "Dwarf Scrub",
					"alias": "DwarfScrub",
					"parents": []
				},
				{
					"code": "52",
					"label": "Shrub/Scrub",
					"alias": "ShrubScrub",
					"parents": []
				},
				{
					"code": "71",
					"label": "Grassland/Herbaceous",
					"alias": "GrasslandHerbaceous",
					"parents": []
				},
				{
					"code": "72",
					"label": "Sedge/Herbaceous",
					"alias": "SedgeHerbaceous",
					"parents": []
				},
				{
					"code": "73",
					"label": "Lichens",
					"alias": "Lichens",
					"parents": []
				},
				{
					"code": "74",
					"label": "Moss",
					"alias": "Moss",
					"parents": []
				},
				{
					"code": "81",
					"label": "Pasture/Hay",
					"alias": "PastureHay",
					"parents": []
				},
				{
					"code": "82",
					"label": "Cultivated Crops",
					"alias": "CultivatedCrops",
					"parents": []
				},
				{
					"code": "90",
					"label": "Woody Wetlands",
					"alias": "WoodyWetlands",
					"parents": []
				},
				{
					"code": "95",
					"label": "Emergent Herbaceous Wetlands",
					"alias": "EmergentHerbaceousWetlands",
					"parents": []
				}
			]
		}
	],
	matrices: {
		"corine_2018_rules_v1": {
			"corine_2018_rules_v1": [
				"0 D X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"D 0 X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X 0 X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X 0 X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X 0 D X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X D 0 X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X 0 X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X 0 X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X 0 X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X 0 D X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X D 0 X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X 0 D X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X D 0 X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X 0 X X X X X X X X X X X X X X X X X X X X X X X X D X X X X X",
				"X X X X X X X X X X X X X X 0 X X X X D X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X 0 X X X D X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X 0 X X D X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X 0 X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X 0 X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X D D D X X 0 D X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X D 0 X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X 0 X D X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X 0 D X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X D D 0 X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X D X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 D X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X D 0 X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X D X X X 0 X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X",
				"X X X X X X X X X X X X X D X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X D X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X D X X 0 X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0"
			],
			"igbp_modis61_rules_v1": [
				"X X X X X X X X X X X X 3 X X X X",
				"X X X X X X X X X X X X 3 X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X ? X X X X X",
				"X X X X X X X X X X X ? X X X X X",
				"X X X X X X X X X X X ? X X X X X",
				"X X X X X X X X X X X ? X X X X X",
				"X X X X X X X X X X X ? X X X X X",
				"X X X X X X X X X X X ? X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X ? X X X",
				"X X X X X X X X X X X X X X X X X",
				"D D D D D X X X X X X X X X X X X",
				"X X X X ? X X ? ? X X X X X X X X",
				"X X X X ? X X ? ? X X X X X X X X",
				"X X X X ? X X ? ? X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X ? ? X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X D X X X X ? X",
				"X X X X X X X X X X D X X X X 2 X",
				"X X X X X X X X X X X X X X X D X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X ? X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X ?",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X ?"
			],
			"worldcover_2021_rules_v1": [
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X D X X X X X X",
				"X X X X D X X X X X X",
				"X X X X X X X X X X X",
				"X X X X D X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X D X X X X X X ? X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"? X X X X X X X X X X",
				"? X X X X X X X X X X",
				"? X X X X X X X X X X",
				"X X ? X X X X X ? X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X 1 X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X D X X X X X X D X",
				"X X X X X X X X X X X",
				"X X X X X X X ? X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X ? X X X"
			],
			"land_dependencies_v1": [
				"X X X X X X 4 X 3 X X X X ? X X X X X X X X X X 2 X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X 4 X 3 X X X X ? X X X X X X X X X X 2 X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X 2 X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 2 X X X X X X X X X X X X X X X",
				"X X X X X X 4 3 X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X 3 2 X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 1 X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 1 X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 1 X X X X X X X X X X X X",
				"3 X X X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X D X X X X X X X X X X",
				"X X X X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X 1 X X X X X X X X X X",
				"X X X X X X X X X 4 X X X ? X X X X X X X X X X X 3 X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X 4 X X X ? X X X X X X X X X X X 3 X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X 2 X X X 2 X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X 2 ?",
				"X X X X X X X X X 4 X X X ? X X X X X X X X X X X 3 2 X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X 5 X X X ? X X X X X X X X X X X 4 3 X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X 4 X X X ? X X X X X X X X X X X 3 2 X X X X X X X X X X ? X X X X X X X X X X",
				"5 X X X 4 X X X X X X X X ? X X X X X X X 3 X X X X X X X X ? X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 1 X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 7 ? X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X ? 2 X X X X X X X",
				"X X X X X X X X X X X X X X X X D X X X X X X X X X X X X X X X X X X X X X X X X 4 X X X X X X",
				"7 6 5 X X X X X X X X X X ? 4 ? ? 3 X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"7 6 5 X X X X X X X X X X ? 4 ? ? X 3 X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"7 6 5 X X X X X X X X X X ? 4 ? ? X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"7 X X X 6 6 X X X X X X X ? X X X X X X 5 X X X X X X X X X ? X X X X X X ? X X X X X X X X X X",
				"6 5 X 4 X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"6 5 X 4 X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 2 X X X X X X X X X X X",
				"X X X X X X X X X X 3 X X ? X X X X X X X X X X X X X 3 X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X 3 X X ? X X X X X X X X X X X X X 3 X X X X X X X X X ? X X X X X X X X X X",
				"4 X X X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 4 X X X X X X X X X X X",
				"X X X X X X X X X X X 3 X ? X X X X X X X X X X X X X X 2 X X X X X X X X ? X X X X X X X X X X",
				"6 X X X 5 X X X X X X X X 7 X X X X X X X X X X X X X X X X 5 X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X 1 X X X X X",
				"3 X X X X X X X X X X X X ? X X X X X X X X X 2 X X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 2 X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 4 3",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 3 X X X",
				"X X X X X X X X X X X X 3 ? X X X X X X X X X X X X X X X 3 X ? X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 2 X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 3 X X X",
				"X X X X X X X X X X X X 2 ? X X X X X X X X X X X X X X X ? X ? X X X X X ? X X X X X X X X X X"
			]
		},
		"igbp_modis61_rules_v1": {
			"corine_2018_rules_v1": [
				"X X X X X X X X X X X X X X X X X X X X X D X ? ? X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X D ? X ? X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X D X ? ? X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X D ? X ? X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X D X X ? X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X D D X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X ? ? X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X D X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X"
			],
			"igbp_modis61_rules_v1": [
				"0 X X X D X X D D X X X X X X X X",
				"X 0 X X D X X D D X X X X X X X X",
				"X X 0 X D X X D D X X X X X X X X",
				"X X X 0 D X X D D X X X X X X X X",
				"D D D D 0 X X D D X X X X X X X X",
				"X X X X X 0 D X X X X X X X X X X",
				"X X X X X D 0 X X X X X X X X X X",
				"D D D D D X X 0 D X X X X X X X X",
				"D D D D D X X D 0 X X X X X X X X",
				"X X X X X X X X X 0 X X X X X X X",
				"X X X X X X X X X X 0 X X X X D D",
				"X X X X X X X X X X X 0 X D X X X",
				"X X X X X X X X X X X X 0 X X X X",
				"X X X X X X X X X X X D X 0 X X X",
				"X X X X X X X X X X X X X X 0 X X",
				"X X X X X X X X X X D X X X X 0 X",
				"X X X X X X X X X X D X X X X X 0"
			],
			"worldcover_2021_rules_v1": [
				"5 D X X X X X X X X X",
				"5 D X X X X X X X X X",
				"5 D X X X X X X X X X",
				"5 D X X X X X X X X X",
				"4 D X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X D X X X X X X X X X",
				"X D X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X D X X X X ? X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X ? X X X"
			],
			"land_dependencies_v1": [
				"8 7 6 X X X X X X X X X X ? 5 6 3 X 4 X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"8 7 6 X X X X X X X X X X ? 5 6 3 4 X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"8 7 6 X X X X X X X X X X ? 5 6 3 X 4 X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"8 7 6 X X X X X X X X X X ? 5 6 3 4 X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"7 6 5 X X X X X X X X X X ? 4 5 2 X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"5 4 X 3 X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"5 4 X 3 X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"4 3 2 X X X X X X X X X X ? X 2 D X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"4 3 2 X X X X X X X X X X ? X 2 D X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"4 X X X 3 X X X X X X X X ? X X X X X X X X X X X X X X X X ? X X X X X X ? X X X X X X X X X X",
				"? X X X X X X X X X X X 3 3 X X X X X X X X X X X X X X X ? X 3 X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X 1 X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X 2 X 1 X X X X ? X X X X X X X X X X ? X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X ? 4 X X X X X X X",
				"X X X X X X X X X X X 1 X ? X X X X X X X X X X X X X X ? X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X 2 X X ? X X X X X X X X X X X X X 2 X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X 1 ? X X X X X X X X X X X X X X X 1 X ? X X X X X ? X X X X X X X X X X"
			]
		},
		"worldcover_2021_rules_v1": {
			"corine_2018_rules_v1": [
				"X X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X D X X X X X X X X X X X ? X X X X X X X X X X X X D X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X ? X X X D D X D X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X ? X D X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X"
			],
			"igbp_modis61_rules_v1": [
				"X X X X ? X X ? ? X X X X X X X X",
				"D D D D D ? ? D D X X X X X X X X",
				"X X X X X X X X X X D X X X X X X",
				"X X X X X X X X X X X ? X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X ? X",
				"X X X X X X X X X X X X X X ? X X",
				"X X X X X X X X X X X X X X X X ?",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X"
			],
			"worldcover_2021_rules_v1": [
				"0 D X X X X X X X D X",
				"D 0 X X X X X X X X X",
				"X X 0 X X X X X D D X",
				"X X X 0 X X X X X X X",
				"X X X X 0 X X X X X X",
				"X X X X X 0 X X X X X",
				"X X X X X X 0 X X X X",
				"X X X X X X X 0 X X X",
				"X X D X X X X X 0 D X",
				"D X D X X X X X D 0 X",
				"X X X X X X X X X X 0"
			],
			"land_dependencies_v1": [
				"5 4 3 X X X X X X X X X X ? 2 2 ? X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"6 6 X 5 X 5 X X X X X X X ? X D D X X 4 X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"7 X X X 6 6 X X X X X X X ? X X X X X X 5 X X X X X X X X X ? D X X X X X ? X X X X X X X X X D",
				"X X X X X X X X X 3 X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X 5 4 X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X 2 X X ? X X X X X X X X X X X X X 2 X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X 2 X ? X X X X X X X X X X X X X X 1 X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X 2 ? X X X X X X X X X X X X X X X 2 X ? X X X X X ? X X X X X X X X X X",
				"6 X X X 5 5 X X X X X X X 7 X X X X X X 4 X X X X X X X X X 5 X X X X X X ? X X X X X X X X X X",
				"3 X X X X X X X X X X X X 3 X X X X X X X X X 3 X X X X X X X X X X X X X ? X X X X X X X X 3 2",
				"3 X X X X X X X X X X X X ? X X X X X X X X 2 X X X X X X X X X X X X X X ? X X X X X X X X X X"
			]
		},
		"land_dependencies_v1": {
			"corine_2018_rules_v1": [
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X ? ? X X X X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X D X X ? X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X ? ? X X X X X X X X X X X ? X ? X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X ? ? X X X X X X X X X X X X ? ? X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X ? X X X ? X X X X X X X X X X X",
				"X X X X X X X X X D ? X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X ? ? X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X ? ? X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X",
				"X X X X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X"
			],
			"igbp_modis61_rules_v1": [
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X ? ? X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X ? X X X X",
				"X X X X X X X X X X X ? X X X X X",
				"X X X X X X X X X X X X X X X ? X",
				"X X X X X X X X X X X X X X ? X X",
				"X X X X X X X X X X X X X X X X ?",
				"X X X X X X X X X X X X X X X X X",
				"X X X X ? X X ? ? X X X X X X X X",
				"X X X X X X X ? ? X X X X X X X X",
				"X X X X ? X X D D X X X X X X X X",
				"X X X X ? X X ? ? X X X X X X X X",
				"X X X X ? X X ? ? X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X ? X X X X",
				"X X X X X X X X X X X ? X X X X X",
				"X X X X X X X X X X X ? X X X X X",
				"X X X X X X X X X X X X X X X ? X",
				"X X X X X X X X X X X X X X ? X X",
				"X X X X X X X X X X X X X X X X ?",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X ?",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X ? X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X"
			],
			"worldcover_2021_rules_v1": [
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X ? X X X",
				"X X X X X X X X X X X",
				"? X X X X X X X X X X",
				"X D X X X X X X X X X",
				"2 D X X X X X X X X X",
				"? X X X X X X X X X X",
				"? X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X ? X X X",
				"X X X X X X X X X X X",
				"X X D X X X X ? X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X X X",
				"X X X X X X X X X ? X",
				"X X D X X X X X X ? X"
			],
			"land_dependencies_v1": [
				"0 X X X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"1 0 X X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"2 1 0 X X X X X X X X X X ? X ? X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"2 1 X 0 X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"1 X X X 0 X X X X X X X X ? X X X X X X X X X X X X X X X X ? X X X X X X ? X X X X X X X X X X",
				"1 X X X X 0 X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X 0 X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X 1 0 X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X 1 X 0 X X X X ? X X X X X X X X X X ? X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X 0 X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X 0 X X ? X X X X X X X X X X X X X ? X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X 0 X ? X X X X X X X X X X X X X X ? X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X 0 ? X X X X X X X X X X X X X X X ? X ? X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X X 0 X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"3 2 1 X X X X X X X X X X ? 0 ? ? X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"3 2 1 X X X X X X X X X X ? X 0 X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"5 4 3 X X X X X X X X X X ? 2 3 0 X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"4 3 2 X X X X X X X X X X ? 1 ? ? 0 X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"4 3 2 X X X X X X X X X X ? 1 ? ? X 0 X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"2 2 X 1 X 1 X X X X X X X ? X X X X X 0 X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"2 X X X 1 1 X X X X X X X ? X X X X X X 0 X X X X X X X X X ? X X X X X X ? X X X X X X X X X X",
				"2 X X X 1 X X X X X X X X ? X X X X X X X 0 X X X X X X X X ? X X X X X X ? X X X X X X X X X X",
				"1 X X X X X X X X X X X X ? X X X X X X X X 0 X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"1 X X X X X X X X X X X X ? X X X X X X X X X 0 X X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X 2 X 1 X X X X ? X X X X X X X X X X 0 X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X 1 X X X ? X X X X X X X X X X X 0 X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X 2 X X X ? X X X X X X X X X X X 1 0 X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X 1 X X ? X X X X X X X X X X X X X 0 X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X 1 X ? X X X X X X X X X X X X X X 0 X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X 1 ? X X X X X X X X X X X X X X X 0 X ? X X X X X ? X X X X X X X X X X",
				"2 X X X 1 X X X X X X X X 2 X X X X X X X X X X X X X X X X 0 X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X 1 2 X X X X X X X X X X X X X X X ? X 0 X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X X X X X X",
				"X X X X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 ? X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X ? 0 X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X X X",
				"X X X X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X 0 X X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 X X",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 0 ?",
				"X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X X 1 0"
			],
			"nlcd_us_rules_v1": [
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X ? X",
				"X X X X X X X X X X X X X X X X X X ? X",
				"X X X X X X X X X X X X X X X X X X ? X",
				"X X X X X X X X X X X X X X X X ? X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X ? X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X ? X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X ? ? ? X ? X X X X X X ? X",
				"X X X X X X X X X X X X X X X X X X ? X",
				"X X X X X X X ? ? ? X ? X X X X X X ? X",
				"X X X X X X X ? ? ? X ? X X X X X X ? X",
				"X X X X X X X ? ? ? X ? X X X X X X ? X",
				"X X X X X X X X X X X X X X X X X X ? X",
				"X X X X X X X X X X X X X X X X ? X X X",
				"X X X X X X X X X X X X X X X X ? X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X ? X X",
				"X X X X X X X X X X X X X X X X X ? X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X 0 X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X ? X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X",
				"X X X X X X X X X X X X X X X X X X X X"
			]
		},
		"nlcd_us_rules_v1": {
			"land_dependencies_v1": [
				"X X X X X X X X X X X X 1 ? X X X X X X X X X X X X X X X ? X ? X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X X 1 X ? X X X X X X X X X X X X X X 0 X X X X X X X X ? X X X X X X X X X X",
				"? X X X ? X ? X X X X X X ? X X X X X X X ? X X X X X X X X ? X X X X X X ? X X X X X X X X X X",
				"? X X X X X ? X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"? X X X X X ? X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X 3 X 2 X X X X ? X X X X X X X X X X ? X X X X X X X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X X 1 X X ? X X X X X X X X X X X X X ? X X X X X X X X X ? X X X X X X X X X X",
				"4 3 2 X X X X X X X X X X ? 1 ? ? X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"4 3 2 X X X X X X X X X X ? 1 ? ? X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"5 4 3 X X X X X X X X X X ? 2 ? ? X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"5 4 X 3 X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"3 2 X X X X X X X X X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"2 X X X 1 X X X X X X X X ? X X X X X X X X X X X X X X X X ? X X X X X X ? X X X X X X X X X X",
				"3 X X X 2 X X X X X X X X ? X X X X X X X X X X X X X X X X ? X X X X X X ? X X X X X X X X X X",
				"3 X X X X X X X X X X X X ? X X X X X X X X 2 X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"3 X X X X X X X X X X X X ? X X X X X X X X 2 X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"2 X X X 1 X X X X X X X X ? X X X X X X X X X X X X X X X X ? X X X X X X ? X X X X X X X X X X",
				"X X X X X X X X X 1 X X X ? X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"2 1 X X X X X X X X X X X 3 X X X X X X X X X X X X X X X X X X X X X X X ? X X X X X X X X X X",
				"3 X X X 2 X X X X X X X X 4 X X X X X X X X X X X X X X X X 2 X X X X X X ? X X X X X X X X X X"
			],
			"nlcd_us_rules_v1": [
				"0 X X X X X X X X X X X X X X X X X X X",
				"X 0 X X X X X X X X X X X X X X X X X X",
				"X X 0 D D D X X X X X X X X X X ? X X X",
				"X X D 0 D D X X X X X X X X X X X X X X",
				"X X D D 0 D X X X X X X X X X X X X X X",
				"X X D D D 0 X X X X X X X X X X X X X X",
				"X X X X X X 0 X X X X X X X X X X X X X",
				"X X X X X X X 0 ? ? X ? X X X X X X ? X",
				"X X X X X X X ? 0 ? X ? X X X X X X ? X",
				"X X X X X X X ? ? 0 X ? X X X X X X ? X",
				"X X X X X X X X X X 0 3 X X X X X X ? X",
				"X X X X X X X X X X X 0 X X X X X X ? X",
				"X X X X X X X X X X X X 0 ? X X ? X X X",
				"X X X X X X X X X X X X 1 0 X X ? X X X",
				"X X X X X X X X X X X X X X 0 ? X X X X",
				"X X X X X X X X X X X X X X ? 0 X X X X",
				"X X X X X X X X X X X X X X X X 0 X X X",
				"X X X X X X X X X X X X X X X X X 0 X X",
				"X X X X X X X X X X X X X X X X X X 0 X",
				"X X X X X X X X X X X X X X X X ? X X 0"
			]
		}
	},
	stage6RecordSHA256: "d15d7fe6f2df659511c661e310d356571849c96da157c22f83f2a164a0602956"
};

//#endregion
//#region src/main/webui/RuleCondition.vue
const _hoisted_1$2 = ["data-kind", "aria-label"];
const _hoisted_2$2 = { class: "row heading" };
const _hoisted_3$2 = ["value"];
const _hoisted_4$2 = ["disabled"];
const _hoisted_5$2 = ["disabled"];
const _hoisted_6$2 = { key: 0 };
const _hoisted_7$2 = ["value"];
const _hoisted_8$2 = ["value"];
const _hoisted_9$2 = { key: 0 };
const _hoisted_10$2 = { class: "row" };
const _hoisted_11$2 = { class: "note" };
const _hoisted_12$2 = ["value"];
const _hoisted_13$2 = { class: "row" };
const _hoisted_14$2 = ["title"];
const _hoisted_15$2 = ["value"];
const _hoisted_16$2 = {
	key: 0,
	value: "absent"
};
const _hoisted_17$2 = ["aria-label"];
const _hoisted_18$2 = {
	key: 0,
	class: "row"
};
const _hoisted_19$2 = ["value", "onChange"];
const _hoisted_20$2 = ["value"];
const _hoisted_21$2 = { key: 1 };
const _hoisted_22$2 = ["value"];
const _hoisted_23$2 = ["value"];
const _hoisted_24$2 = { class: "row limits" };
const _hoisted_25$2 = [
	"aria-label",
	"value",
	"disabled",
	"onChange"
];
const _hoisted_26$2 = { value: "inclusive" };
const _hoisted_27$2 = { value: "exclusive" };
const _hoisted_28$2 = [
	"aria-label",
	"value",
	"onInput"
];
const _hoisted_29$2 = {
	key: 0,
	class: "warning",
	role: "alert"
};
const _hoisted_30$2 = { key: 1 };
const _hoisted_31$2 = { key: 2 };
const _hoisted_32$2 = {
	key: 3,
	class: "row"
};
const _hoisted_33$2 = { class: "bound" };
const _hoisted_34$1 = ["value"];
const _hoisted_35$1 = ["value"];
const _hoisted_36$1 = ["value"];
const _hoisted_37$1 = ["value"];
const _hoisted_38$1 = ["value", "onChange"];
const _hoisted_39$1 = ["value"];
const _hoisted_40$1 = { key: 1 };
const _hoisted_41$1 = { key: 0 };
const _hoisted_42$1 = ["onKeydown"];
const _hoisted_43$1 = { class: "row" };
const _hoisted_44$1 = { role: "status" };
const _hoisted_45$1 = { class: "results" };
const _hoisted_46$1 = ["onClick"];
const _hoisted_47$1 = {
	key: 4,
	class: "row actions"
};
const Audit$2 = {
	__name: "RuleCondition",
	props: {
		clause: {
			type: Object,
			required: true
		},
		participants: {
			type: Array,
			required: true
		},
		vocabulary: {
			type: Array,
			required: true
		},
		depth: {
			type: Number,
			default: 0
		},
		removable: Boolean,
		allowTypical: {
			type: Boolean,
			default: true
		}
	},
	emits: ["replace"],
	setup(__props, { emit: __emit }) {
		const props = __props;
		const emit = __emit;
		const patch = (fields) => emit("replace", {
			...props.clause,
			...fields
		});
		const isGroup = computed(() => props.clause.kind === "group");
		const duration = computed(() => props.clause.kind === "durationWhere");
		const item = computed(() => duration.value ? props.clause.condition : props.clause);
		const patchItem = (fields) => duration.value ? patch({ condition: {
			...item.value,
			...fields
		} }) : patch(fields);
		const name = (value) => String(value ?? "").split(":").pop().replace(/([a-z0-9])([A-Z])/g, "$1 $2").replace(/[-_]/g, " ");
		const subject = (p) => name(p.id) + (p.bearer ? " (" + name(p.bearer) + ")" : "");
		const reference = (c) => c.condition?.observable || c.predicate || c.observable || c.concept || c.relation;
		const kinds = {
			qualification: "Characteristic",
			constraint: "Measurement",
			durationWhere: "Duration",
			occurrent: "Event or process",
			relationship: "Relationship"
		};
		const units = {
			"1": "unitless",
			ha: "hectares",
			m: "metres",
			"ha^-1": "per hectare",
			month: "months",
			year: "years",
			d: "days",
			s: "seconds"
		};
		const title = (c) => c.kind === "group" ? "group" : c.kind === "typical" ? "description" : name(reference(c));
		const hasTypical = (c) => c.kind === "typical" || c.children?.some(hasTypical);
		const containsTypical = computed(() => hasTypical(props.clause));
		const canAdd = computed(() => props.depth < 31 && (!isGroup.value || props.clause.children.length < 128));
		const matching = computed(() => props.vocabulary.find((v) => v.kind === props.clause.kind && v.reference === reference(props.clause) && (v.type === item.value.type || !item.value.type)));
		function decimal(value) {
			const parts = /^(-?)(\d+)(?:\.(\d+))?E([+-]?\d{1,3})$/.exec(value);
			if (!parts) return value ?? "";
			const [, sign, whole, fraction = "", exponent] = parts;
			const digits = whole + fraction, point = whole.length + Number(exponent);
			return sign + (point <= 0 ? "0." + "0".repeat(-point) + digits : point >= digits.length ? digits.padEnd(point, "0") : digits.slice(0, point) + "." + digits.slice(point));
		}
		function bound(key, text) {
			const value = text.trim();
			patchItem({
				[key]: value || null,
				...!value ? { [key + "Inclusive"]: false } : {}
			});
		}
		const contextLabel = (support) => [
			support.space,
			support.time,
			support.aggregation
		].map(name).join(" · ");
		const contexts = computed(() => {
			if (!item.value.support) return [];
			return (duration.value ? [item.value, props.clause] : [item.value]).map((current) => {
				const options = /* @__PURE__ */ new Map([[contextLabel(current.support), current.support]]);
				for (const { template } of props.vocabulary) {
					const sample = current.kind === "constraint" && template?.condition ? template.condition : template;
					if (sample?.kind !== current.kind || sample.unit !== current.unit || !sample.support) continue;
					if (reference(sample) !== reference(current) || sample.type !== current.type) continue;
					if (duration.value && sample.support.space !== current.support.space) continue;
					options.set(contextLabel(sample.support), sample.support);
				}
				return {
					selected: contextLabel(current.support),
					options
				};
			});
		});
		function changeContext(index, key) {
			(index === 0 ? patchItem : patch)({ support: contexts.value[index].options.get(key) });
		}
		function setOperator(operator) {
			patch({
				operator,
				minimum: operator === "AT_LEAST" ? 1 : 0
			});
		}
		function setChild(index, replacement) {
			const children = [...props.clause.children];
			if (replacement) children[index] = replacement;
			else children.splice(index, 1);
			patch({
				children,
				minimum: Math.min(props.clause.minimum, children.length)
			});
		}
		const picker = ref(""), search = ref(null), query = ref(""), opener = ref(null);
		function openPicker(mode, event) {
			opener.value = event.currentTarget;
			picker.value = mode;
			query.value = "";
			nextTick(() => search.value?.focus());
		}
		function closePicker() {
			picker.value = "";
			nextTick(() => opener.value?.focus());
		}
		const choices = computed(() => {
			const words = query.value.toLowerCase().trim().split(/\s+/);
			return props.vocabulary.filter((v) => {
				if (!v.template || !kinds[v.kind]) return false;
				const text = [
					v.label,
					v.reference,
					v.type,
					kinds[v.kind],
					v.unit
				].join(" ").toLowerCase();
				return words.every((word) => text.includes(word));
			}).sort((a, b) => a.label.localeCompare(b.label));
		});
		function choose(choice) {
			const addition = JSON.parse(JSON.stringify(choice.template));
			const leaf = addition.condition || addition;
			const ids = props.participants.map((p) => p.id);
			const existing = picker.value === "change" ? item.value : {};
			const bind = (id, fallback = ids[0]) => ids.includes(id) ? id : fallback;
			if (leaf.kind === "relationship") {
				leaf.source = bind(existing.source ?? leaf.source);
				leaf.target = bind(existing.target ?? leaf.target, ids.find((id) => id !== leaf.source) ?? ids[0]);
			} else leaf.participant = bind(existing.participant ?? leaf.participant);
			if (existing.kind === leaf.kind && "present" in existing && (choice.deniable || leaf.kind === "occurrent")) leaf.present = existing.present;
			const next = picker.value === "group" ? {
				kind: "group",
				operator: "ANY",
				minimum: 0,
				children: [addition]
			} : addition;
			if (picker.value === "change") emit("replace", next);
			else if (isGroup.value) patch({ children: [...props.clause.children, next] });
			else emit("replace", {
				kind: "group",
				operator: "ALL",
				minimum: 0,
				children: [props.clause, next]
			});
			closePicker();
		}
		return (_ctx, _cache) => {
			const _component_RuleCondition = resolveComponent("RuleCondition", true);
			return openBlock(), createElementBlock("div", {
				class: "rule-condition",
				"data-kind": __props.clause.kind,
				role: "group",
				"aria-label": isGroup.value ? "Condition group" : matching.value?.label || title(__props.clause)
			}, [isGroup.value ? (openBlock(), createElementBlock(Fragment, { key: 0 }, [
				createElementVNode("div", _hoisted_2$2, [
					createElementVNode("label", null, [_cache[21] || (_cache[21] = createTextVNode("Match ", -1)), createElementVNode("select", {
						"aria-label": "Match conditions",
						value: __props.clause.operator,
						onChange: _cache[0] || (_cache[0] = ($event) => setOperator($event.target.value))
					}, [
						_cache[20] || (_cache[20] = createElementVNode("option", { value: "ALL" }, "All conditions", -1)),
						createElementVNode("option", {
							value: "ANY",
							disabled: containsTypical.value
						}, "Any condition", 8, _hoisted_4$2),
						createElementVNode("option", {
							value: "AT_LEAST",
							disabled: containsTypical.value
						}, "At least", 8, _hoisted_5$2)
					], 40, _hoisted_3$2)]),
					__props.clause.operator === "AT_LEAST" ? (openBlock(), createElementBlock("label", _hoisted_6$2, [createElementVNode("select", {
						"aria-label": "Minimum count",
						value: __props.clause.minimum,
						onChange: _cache[1] || (_cache[1] = ($event) => patch({ minimum: Number($event.target.value) }))
					}, [(openBlock(true), createElementBlock(Fragment, null, renderList(__props.clause.children.length, (count) => {
						return openBlock(), createElementBlock("option", {
							key: count,
							value: count
						}, toDisplayString(count), 9, _hoisted_8$2);
					}), 128))], 40, _hoisted_7$2), createTextVNode(" of " + toDisplayString(__props.clause.children.length), 1)])) : createCommentVNode("v-if", true),
					__props.removable ? (openBlock(), createElementBlock("button", {
						key: 1,
						type: "button",
						class: "link remove",
						onClick: _cache[2] || (_cache[2] = ($event) => emit("replace", null))
					}, "Remove group")) : createCommentVNode("v-if", true)
				]),
				containsTypical.value ? (openBlock(), createElementBlock("small", _hoisted_9$2, "Only required conditions count. Keep descriptions outside groups of alternatives.")) : createCommentVNode("v-if", true),
				createElementVNode("div", { class: normalizeClass(["children", { nested: __props.depth > 0 && __props.depth < 5 }]) }, [(openBlock(true), createElementBlock(Fragment, null, renderList(__props.clause.children, (child, index) => {
					return openBlock(), createBlock(_component_RuleCondition, {
						key: index + ":" + title(child),
						clause: child,
						depth: __props.depth + 1,
						participants: __props.participants,
						vocabulary: __props.vocabulary,
						removable: __props.clause.children.length > 1,
						"allow-typical": __props.allowTypical && __props.clause.operator === "ALL",
						onReplace: ($event) => setChild(index, $event)
					}, null, 8, [
						"clause",
						"depth",
						"participants",
						"vocabulary",
						"removable",
						"allow-typical",
						"onReplace"
					]);
				}), 128))], 2)
			], 64)) : __props.clause.kind === "typical" ? (openBlock(), createElementBlock(Fragment, { key: 1 }, [
				createElementVNode("div", _hoisted_10$2, [
					_cache[22] || (_cache[22] = createElementVNode("strong", null, "Typical description", -1)),
					createElementVNode("button", {
						type: "button",
						class: "link",
						onClick: _cache[3] || (_cache[3] = ($event) => emit("replace", __props.clause.criterion))
					}, "Make required"),
					__props.removable ? (openBlock(), createElementBlock("button", {
						key: 0,
						type: "button",
						class: "link remove",
						onClick: _cache[4] || (_cache[4] = ($event) => emit("replace", null))
					}, "Remove description")) : createCommentVNode("v-if", true)
				]),
				createElementVNode("label", _hoisted_11$2, [_cache[23] || (_cache[23] = createTextVNode("Why is this typical? ", -1)), createElementVNode("input", {
					type: "text",
					value: __props.clause.note,
					maxlength: "8192",
					required: "",
					onInput: _cache[5] || (_cache[5] = ($event) => patch({ note: $event.target.value }))
				}, null, 40, _hoisted_12$2)]),
				createVNode(_component_RuleCondition, {
					clause: __props.clause.criterion,
					participants: __props.participants,
					vocabulary: __props.vocabulary,
					depth: __props.depth + 1,
					"allow-typical": false,
					onReplace: _cache[6] || (_cache[6] = ($event) => patch({ criterion: $event }))
				}, null, 8, [
					"clause",
					"participants",
					"vocabulary",
					"depth"
				])
			], 64)) : (openBlock(), createElementBlock(Fragment, { key: 2 }, [
				createElementVNode("div", _hoisted_13$2, [
					createElementVNode("strong", { title: reference(__props.clause) }, toDisplayString(matching.value?.label || title(__props.clause)), 9, _hoisted_14$2),
					item.value.kind === "qualification" || item.value.kind === "occurrent" ? (openBlock(), createElementBlock("select", {
						key: 0,
						"aria-label": "Presence",
						value: item.value.present ? "present" : "absent",
						onChange: _cache[7] || (_cache[7] = ($event) => patch({ present: $event.target.value === "present" }))
					}, [_cache[24] || (_cache[24] = createElementVNode("option", { value: "present" }, "Must be present", -1)), item.value.kind === "occurrent" || matching.value?.deniable || !item.value.present ? (openBlock(), createElementBlock("option", _hoisted_16$2, "Must be absent")) : createCommentVNode("v-if", true)], 40, _hoisted_15$2)) : createCommentVNode("v-if", true),
					createElementVNode("button", {
						type: "button",
						class: "link",
						onClick: _cache[8] || (_cache[8] = ($event) => openPicker("change", $event))
					}, "Change"),
					__props.removable ? (openBlock(), createElementBlock("button", {
						key: 1,
						type: "button",
						class: "link remove",
						"aria-label": "Remove " + title(__props.clause),
						onClick: _cache[9] || (_cache[9] = ($event) => emit("replace", null))
					}, "Remove", 8, _hoisted_17$2)) : createCommentVNode("v-if", true)
				]),
				item.value.kind === "relationship" ? (openBlock(), createElementBlock("div", _hoisted_18$2, [(openBlock(), createElementBlock(Fragment, null, renderList(["source", "target"], (key) => {
					return createElementVNode("label", { key }, [createTextVNode(toDisplayString(key === "source" ? "From" : "To") + " ", 1), createElementVNode("select", {
						value: item.value[key],
						onChange: ($event) => patch({ [key]: $event.target.value })
					}, [(openBlock(true), createElementBlock(Fragment, null, renderList(__props.participants, (p) => {
						return openBlock(), createElementBlock("option", {
							key: p.id,
							value: p.id
						}, toDisplayString(subject(p)), 9, _hoisted_20$2);
					}), 128))], 40, _hoisted_19$2)]);
				}), 64))])) : __props.participants.length > 1 || item.value.participant !== __props.participants[0]?.id ? (openBlock(), createElementBlock("label", _hoisted_21$2, [_cache[25] || (_cache[25] = createTextVNode("Applies to ", -1)), createElementVNode("select", {
					value: item.value.participant,
					onChange: _cache[10] || (_cache[10] = ($event) => patchItem({ participant: $event.target.value }))
				}, [(openBlock(true), createElementBlock(Fragment, null, renderList(__props.participants, (p) => {
					return openBlock(), createElementBlock("option", {
						key: p.id,
						value: p.id
					}, toDisplayString(subject(p)), 9, _hoisted_23$2);
				}), 128))], 40, _hoisted_22$2)])) : createCommentVNode("v-if", true),
				item.value.kind === "constraint" ? (openBlock(), createElementBlock(Fragment, { key: 2 }, [createElementVNode("div", _hoisted_24$2, [(openBlock(), createElementBlock(Fragment, null, renderList(["minimum", "maximum"], (key) => {
					return createElementVNode("div", {
						class: "bound",
						key
					}, [createElementVNode("select", {
						"aria-label": key === "minimum" ? "Lower bound" : "Upper bound",
						value: item.value[key + "Inclusive"] ? "inclusive" : "exclusive",
						disabled: item.value[key] == null,
						onChange: ($event) => patchItem({ [key + "Inclusive"]: $event.target.value === "inclusive" })
					}, [createElementVNode("option", _hoisted_26$2, toDisplayString(key === "minimum" ? "At least" : "At most"), 1), createElementVNode("option", _hoisted_27$2, toDisplayString(key === "minimum" ? "More than" : "Less than"), 1)], 40, _hoisted_25$2), createElementVNode("input", {
						type: "text",
						inputmode: "decimal",
						"aria-label": key === "minimum" ? "Minimum" : "Maximum",
						value: decimal(item.value[key]),
						placeholder: "No limit",
						onInput: ($event) => bound(key, $event.target.value)
					}, null, 40, _hoisted_28$2)]);
				}), 64))]), item.value.minimum == null && item.value.maximum == null ? (openBlock(), createElementBlock("small", _hoisted_29$2, "Enter at least one limit.")) : item.value.unit === "1" && item.value.observable.includes("Fraction") ? (openBlock(), createElementBlock("small", _hoisted_30$2, "Use a fraction from 0 to 1. For example, 0.8 means 80%.")) : (openBlock(), createElementBlock("small", _hoisted_31$2, toDisplayString(item.value.unit === "1" ? "Unitless value" : "Measured in " + (units[item.value.unit] || item.value.unit)) + ". Leave a limit blank to remove it.", 1))], 64)) : createCommentVNode("v-if", true),
				duration.value ? (openBlock(), createElementBlock("div", _hoisted_32$2, [
					createElementVNode("div", _hoisted_33$2, [createElementVNode("select", {
						"aria-label": "Duration bound",
						value: __props.clause.minimumInclusive ? "inclusive" : "exclusive",
						onChange: _cache[11] || (_cache[11] = ($event) => patch({ minimumInclusive: $event.target.value === "inclusive" }))
					}, [..._cache[26] || (_cache[26] = [createElementVNode("option", { value: "inclusive" }, "For at least", -1), createElementVNode("option", { value: "exclusive" }, "For over", -1)])], 40, _hoisted_34$1), createElementVNode("input", {
						type: "text",
						inputmode: "decimal",
						"aria-label": "Minimum duration",
						value: decimal(__props.clause.minimum),
						onInput: _cache[12] || (_cache[12] = ($event) => patch({ minimum: $event.target.value.trim() }))
					}, null, 40, _hoisted_35$1)]),
					createElementVNode("label", null, [_cache[27] || (_cache[27] = createTextVNode("within ", -1)), createElementVNode("input", {
						type: "text",
						inputmode: "decimal",
						"aria-label": "Window length",
						value: decimal(__props.clause.windowLength),
						onInput: _cache[13] || (_cache[13] = ($event) => patch({ windowLength: $event.target.value.trim() }))
					}, null, 40, _hoisted_36$1)]),
					createElementVNode("select", {
						"aria-label": "Time unit",
						value: __props.clause.unit,
						onChange: _cache[14] || (_cache[14] = ($event) => patch({ unit: $event.target.value }))
					}, [..._cache[28] || (_cache[28] = [
						createElementVNode("option", { value: "s" }, "seconds", -1),
						createElementVNode("option", { value: "d" }, "days", -1),
						createElementVNode("option", { value: "month" }, "months", -1)
					])], 40, _hoisted_37$1)
				])) : createCommentVNode("v-if", true),
				createElementVNode("details", null, [
					_cache[29] || (_cache[29] = createElementVNode("summary", null, "Context and use", -1)),
					createElementVNode("small", null, toDisplayString(kinds[__props.clause.kind]) + " · " + toDisplayString(reference(__props.clause)), 1),
					(openBlock(true), createElementBlock(Fragment, null, renderList(contexts.value, (context, index) => {
						return openBlock(), createElementBlock("label", {
							class: "context",
							key: index
						}, [createElementVNode("strong", null, toDisplayString(duration.value ? index ? "Duration" : "Measurement" : "Where and when"), 1), context.options.size > 1 ? (openBlock(), createElementBlock("select", {
							key: 0,
							value: context.selected,
							onChange: ($event) => changeContext(index, $event.target.value)
						}, [(openBlock(true), createElementBlock(Fragment, null, renderList(Array.from(context.options.keys()), (key) => {
							return openBlock(), createElementBlock("option", {
								key,
								value: key
							}, toDisplayString(key), 9, _hoisted_39$1);
						}), 128))], 40, _hoisted_38$1)) : (openBlock(), createElementBlock("span", _hoisted_40$1, toDisplayString(context.selected), 1))]);
					}), 128)),
					item.value.kind === "qualification" && !item.value.present && !matching.value?.deniable ? (openBlock(), createElementBlock("small", _hoisted_41$1, " The vocabulary gives no explicit opposite. Check the effect of this exclusion when testing. ")) : createCommentVNode("v-if", true),
					__props.allowTypical && __props.depth < 31 ? (openBlock(), createElementBlock("button", {
						key: 1,
						type: "button",
						class: "link",
						onClick: _cache[15] || (_cache[15] = ($event) => emit("replace", {
							kind: "typical",
							criterion: __props.clause,
							note: ""
						}))
					}, "Make descriptive only")) : createCommentVNode("v-if", true)
				])
			], 64)), picker.value ? (openBlock(), createElementBlock("div", {
				key: 3,
				class: "picker",
				onKeydown: withKeys(withModifiers(closePicker, ["stop", "prevent"]), ["esc"])
			}, [
				createElementVNode("div", _hoisted_43$1, [createElementVNode("strong", null, toDisplayString(picker.value === "group" ? "Choose the first condition in this group" : picker.value === "change" ? "Replace this condition" : "Choose a condition"), 1), createElementVNode("button", {
					type: "button",
					class: "link cancel",
					onClick: closePicker
				}, "Cancel")]),
				withDirectives(createElementVNode("input", {
					ref_key: "search",
					ref: search,
					type: "search",
					"onUpdate:modelValue": _cache[16] || (_cache[16] = ($event) => query.value = $event),
					"aria-label": "Search conditions",
					placeholder: "Search by name or measurement",
					onKeydown: _cache[17] || (_cache[17] = withKeys(withModifiers(($event) => choices.value.length === 1 && choose(choices.value[0]), ["prevent"]), ["enter"]))
				}, null, 544), [[vModelText, query.value]]),
				createElementVNode("small", _hoisted_44$1, toDisplayString(choices.value.length ? choices.value.length + " choices" : "No matches. Try a shorter name."), 1),
				createElementVNode("div", _hoisted_45$1, [(openBlock(true), createElementBlock(Fragment, null, renderList(choices.value, (v) => {
					return openBlock(), createElementBlock("button", {
						type: "button",
						class: "condition-choice",
						key: [
							v.kind,
							v.type,
							v.reference,
							v.unit
						].join("|"),
						onClick: ($event) => choose(v)
					}, [createTextVNode(toDisplayString(v.label) + " ", 1), createElementVNode("small", null, toDisplayString(kinds[v.kind]) + " · " + toDisplayString(v.reference) + toDisplayString(v.unit ? " · " + v.unit : ""), 1)], 8, _hoisted_46$1);
				}), 128))])
			], 40, _hoisted_42$1)) : (isGroup.value || __props.depth === 0) && canAdd.value ? (openBlock(), createElementBlock("div", _hoisted_47$1, [createElementVNode("button", {
				type: "button",
				onClick: _cache[18] || (_cache[18] = ($event) => openPicker("add", $event))
			}, "Add condition"), __props.depth < 30 ? (openBlock(), createElementBlock("button", {
				key: 0,
				type: "button",
				onClick: _cache[19] || (_cache[19] = ($event) => openPicker("group", $event))
			}, "Add group")) : createCommentVNode("v-if", true)])) : createCommentVNode("v-if", true)], 8, _hoisted_1$2);
		};
	}
};
Audit$2.__scopeId = "data-v-rule-condition";
const style$2 = document.createElement("style");
style$2.textContent = "\n.rule-condition[data-v-rule-condition]{container-type:inline-size;display:grid;grid-template-columns:minmax(0,1fr);gap:7px;min-width:0;color:var(--klab-ink);overflow-wrap:anywhere;font-variant-numeric:tabular-nums}\n.children>.rule-condition[data-v-rule-condition]{border-top:1px solid var(--klab-border);padding-block:11px}\n.row[data-v-rule-condition],label[data-v-rule-condition],.bound[data-v-rule-condition]{display:flex;align-items:center;gap:6px 10px;flex-wrap:wrap;min-width:0}\n.heading[data-v-rule-condition]{font-weight:600}\n.nested[data-v-rule-condition]{margin-inline-start:16px;padding-inline-start:12px;border-inline-start:1px solid var(--klab-border)}\n.row strong[data-v-rule-condition]{min-width:0}\nbutton[data-v-rule-condition],select[data-v-rule-condition],input[data-v-rule-condition]{font:inherit;line-height:1.35;color:inherit;background:var(--klab-surface);border:1px solid var(--klab-field-border);border-radius:var(--klab-radius);padding:7px 9px;min-width:0;max-width:100%;box-sizing:border-box}\nbutton[data-v-rule-condition],summary[data-v-rule-condition],select[data-v-rule-condition]{cursor:pointer}\nbutton[data-v-rule-condition]:hover{background:var(--klab-selection);color:var(--klab-action)}\nselect[data-v-rule-condition]:disabled{cursor:default;color:var(--klab-muted);background:var(--klab-surface-alt)}\nbutton[data-v-rule-condition]:focus-visible,summary[data-v-rule-condition]:focus-visible,input[data-v-rule-condition]:focus-visible,select[data-v-rule-condition]:focus-visible{outline:2px solid var(--klab-action);outline-offset:2px}\n.link[data-v-rule-condition]{background:none;border:0;text-decoration:underline;text-underline-offset:3px;padding-inline:3px;color:var(--klab-action)}\n.remove[data-v-rule-condition],.cancel[data-v-rule-condition]{margin-inline-start:auto}\n.remove[data-v-rule-condition]:hover,.warning[data-v-rule-condition]{color:var(--klab-danger)}\n.bound[data-v-rule-condition]{flex-wrap:nowrap;gap:5px}\n.bound input[data-v-rule-condition],.row input[inputmode][data-v-rule-condition]{width:8em}\n.limits .bound[data-v-rule-condition]{flex:1 1 225px}\n.limits input[data-v-rule-condition]{flex:1}\n.context select[data-v-rule-condition],.note input[data-v-rule-condition],.picker input[data-v-rule-condition]{width:100%}\n.context[data-v-rule-condition]{margin-block:6px}\nsummary[data-v-rule-condition],small[data-v-rule-condition]{font-size:13px;color:var(--klab-muted)}\nsummary[data-v-rule-condition]{width:fit-content;padding-block:4px}\n.picker[data-v-rule-condition]{background:var(--klab-surface-alt);padding:12px;display:grid;gap:6px;grid-template-columns:minmax(0,1fr)}\n.results[data-v-rule-condition]{max-height:min(34vh,275px);overflow:auto;overscroll-behavior:contain}\n.condition-choice[data-v-rule-condition]{display:flex;width:100%;justify-content:space-between;align-items:baseline;gap:4px 12px;flex-wrap:wrap;text-align:left;border:none;border-bottom:1px solid var(--klab-border);border-radius:0}\n.condition-choice[data-v-rule-condition]:focus-visible{outline-offset:-2px}\n@container (max-width:480px){\n.nested[data-v-rule-condition]{margin-inline-start:0;padding-inline-start:7px}\n.row strong[data-v-rule-condition]{flex-basis:100%}\n.bound select[data-v-rule-condition]{max-width:64%}\nbutton[data-v-rule-condition],input[data-v-rule-condition],select[data-v-rule-condition],summary[data-v-rule-condition]{min-height:44px}\nsummary[data-v-rule-condition]{box-sizing:border-box;padding-block:10px}\n.picker[data-v-rule-condition]{padding:7px}\n}\n";
document.head.appendChild(style$2);

//#endregion
//#region src/main/webui/land-audit.mjs
const dependencies = "land_dependencies_v1";
const ecosystemDependencies = "ecosystem_dependencies_v1";
const sharedCatalog = (catalogs) => catalogs.find((c) => c.kind === "shared") ?? catalogs.find((c) => ["land_dependencies_v1", "ecosystem_dependencies_v1"].includes(c.id));
const match = (token) => typeof token === "string" && /^\d+$/.test(token);
const refusal = (token) => [
	"D",
	"X",
	"I"
].includes(token);
const outcome = (token) => ({
	D: "Contradiction",
	X: "No match",
	I: "Incompatible",
	"?": "Unresolved",
	"0": "Exact fit"
})[token] ?? (match(token) ? "Match" : "Unmeasured");
const score = (token) => match(token) ? outcome(token) + " · " + token : outcome(token);
const tone = (token) => match(token) ? "yes" : token === "?" ? "maybe" : "no";
const pairKey = (a, b) => JSON.stringify([a.id, b.id]);
function pairAvailability(a, b, cache, population) {
	const local = cache.has(pairKey(a, b)) && cache.has(pairKey(b, a));
	const pairs = population?.pairs;
	const find = (x, y) => pairs?.find((p) => p.sourceCatalog === x.id && p.targetCatalog === y.id);
	const direct = find(a, b), inverse = a.id !== b.id ? find(b, a) : null;
	const complete = (p) => p?.total > 0 && p.completed === p.total;
	const reversed = !!inverse && (!direct || !complete(direct) && complete(inverse));
	const pages = reversed ? inverse : direct;
	const server = complete(pages);
	return {
		local,
		server,
		reversed,
		ready: local || server,
		pages
	};
}
const epoch = (binding, basis, info) => JSON.stringify([
	binding,
	basis,
	info.worldview,
	info.domain,
	info.revision,
	info.policyFingerprint,
	info.coverageComparison,
	info.catalogs
]);
function checkRevision(info, data) {
	if (data.revision !== info.revision || data.policyFingerprint !== info.policyFingerprint) throw Error("409 The audit changed during evaluation.");
}
function parse(lines, rows, columns) {
	if (!Array.isArray(lines) || lines.length !== rows) throw Error("Incomplete audit rows.");
	return lines.map((line) => {
		const cells = columns ? line.split(" ") : [];
		if (cells.length !== columns || cells.some((x) => !match(x) && !refusal(x) && x !== "?")) throw Error("Invalid or incomplete audit cells.");
		return cells;
	});
}
function matrix(source, target, cells) {
	const row = new Map(source.entries.map((e, i) => [e.code, i]));
	const col = new Map(target.entries.map((e, i) => [e.code, i]));
	if (row.size !== source.entries.length || col.size !== target.entries.length) throw Error("Duplicate source codes in one edition.");
	return {
		source,
		target,
		cells,
		get: (a, b) => cells[row.get(a)]?.[col.get(b)]
	};
}
function frozen(info, source, target) {
	const lines = info.matrices[source.id]?.[target.id];
	return lines ? matrix(source, target, parse(lines, source.entries.length, target.entries.length)) : null;
}
async function collect(info, source, target, post, progress = () => {}) {
	const { pageRows, pageColumns } = info;
	if (![pageRows, pageColumns].every((n) => Number.isSafeInteger(n) && n > 0)) throw Error("Missing provider page dimensions.");
	const m = source.entries.length, n = target.entries.length;
	const forward = Array.from({ length: m }, () => []);
	const reverse = Array.from({ length: n }, () => []);
	const native = source.kind === "native" && target.kind === "native";
	const proofF = native && Array.from({ length: m }, () => []);
	const proofR = native && Array.from({ length: n }, () => []);
	const same = source.id === target.id;
	let total = 0;
	for (let i = 0; i < m; i += pageRows) for (let j = 0; j < n; j += pageColumns) {
		if (same && pageColumns % pageRows === 0 && i >= j + pageColumns) continue;
		const result = await post({
			operation: "audit",
			revision: info.revision,
			sourceCatalog: source.id,
			targetCatalog: target.id,
			sourceOffset: i,
			targetOffset: j
		});
		checkRevision(info, result);
		if (result.sourceOffset !== i || result.targetOffset !== j) throw Error("Unexpected audit window.");
		const height = Math.min(m - i, pageRows), width = Math.min(n - j, pageColumns);
		const f = parse(result.forward, height, width), r = parse(result.reverse, height, width);
		const ef = native && parse(result.evidenceForward, height, width);
		const er = native && parse(result.evidenceReverse, height, width);
		for (let x = 0; x < height; x++) for (let y = 0; y < width; y++) {
			const a = i + x, b = j + y;
			forward[a][b] = f[x][y];
			reverse[b][a] = r[x][y];
			if (native) {
				proofF[a][b] = ef[x][y];
				proofR[b][a] = er[x][y];
			}
			if (same && pageColumns % pageRows === 0 && b >= Math.floor(a / pageColumns) * pageColumns + pageColumns) {
				forward[b][a] = r[x][y];
				reverse[a][b] = f[x][y];
				if (native) {
					proofF[b][a] = er[x][y];
					proofR[a][b] = ef[x][y];
				}
				total++;
			}
		}
		total += height * width;
		progress(total, m * n);
	}
	if (same && forward.some((row, i) => row.some((v, j) => v !== reverse[i][j] || native && proofF[i][j] !== proofR[i][j]))) throw Error("Forward and reverse decisions disagree within the same edition.");
	const a = matrix(source, target, forward), b = matrix(target, source, reverse);
	if (native) {
		a.evidence = matrix(source, target, proofF);
		b.evidence = matrix(target, source, proofR);
	}
	return [a, b];
}
function ancestors(catalog) {
	const entries = new Map(catalog.entries.map((e) => [e.code, e]));
	const all = /* @__PURE__ */ new Map();
	function visit(code, path = /* @__PURE__ */ new Set()) {
		if (all.has(code)) return all.get(code);
		if (!entries.has(code) || path.has(code)) throw Error("Invalid class ancestry at " + code);
		path.add(code);
		const parents = /* @__PURE__ */ new Set();
		for (const parent of entries.get(code).parents) {
			parents.add(parent);
			for (const ancestor of visit(parent, path)) parents.add(ancestor);
		}
		path.delete(code);
		all.set(code, parents);
		return parents;
	}
	for (const code of entries.keys()) visit(code);
	return all;
}
function analyze(data) {
	const { source, target, get } = data;
	const same = source.id === target.id;
	const paths = ancestors(target);
	const hierarchy = [...paths.values()].some((p) => p.size);
	const served = /* @__PURE__ */ new Set(), failures = [], closure = [];
	const unresolvedPeers = [], overlaps = [], conflicts = [];
	let diagonal = 0, contradictions = 0, admitted = 0, unresolved = 0, strict = 0;
	const rows = source.entries.map((entry) => {
		const a = entry.code;
		const matches = [], unknown = [], missingParents = /* @__PURE__ */ new Set();
		for (const requested of target.entries) {
			const b = requested.code, token = get(a, b);
			const self = same && a === b;
			if (match(token)) {
				matches.push(requested);
				served.add(b);
				if (!self) admitted++;
				if (!same) {
					for (const parent of paths.get(b)) if (!match(get(a, parent))) missingParents.add(parent);
				}
			}
			if (token === "?") {
				unknown.push(requested);
				if (!self) unresolved++;
			}
			if (token === "D" && !self) contradictions++;
			if (same) {
				const ancestor = paths.get(a).has(b);
				const native = source.kind === "native";
				if (self && token === "0") diagonal++;
				if (ancestor && match(token) && token !== "0") strict++;
				if (native && !self && !ancestor) {
					const evidence = data.evidence?.get(a, b);
					if (token === "?") unresolvedPeers.push({
						a,
						b,
						token,
						issue: "Unresolved membership"
					});
					if (token === "D") conflicts.push({
						a,
						b,
						token,
						issue: "Contradiction"
					});
					if (match(evidence)) overlaps.push({
						a,
						b,
						token,
						issue: "Evidence containment"
					});
				}
				const issue = self ? token !== "0" && "Self-distance must be zero" : !hierarchy && !native ? !refusal(token) && (match(token) ? "Admitted peer" : "Unresolved peer") : ancestor ? (!match(token) || token === "0") && "Missing strict inclusion" : match(token) && "Undeclared inclusion";
				if (issue) failures.push({
					a,
					b,
					token,
					issue
				});
			}
		}
		for (const b of missingParents) closure.push({
			a,
			b,
			token: get(a, b),
			issue: "Missing ancestor"
		});
		const implied = new Set(matches.flatMap((e) => [...paths.get(e.code)]));
		return {
			entry,
			matches,
			unknown,
			strongest: matches.filter((e) => !implied.has(e.code)),
			missingParents: [...missingParents]
		};
	});
	failures.sort((a, b) => Number(a.token === "?") - Number(b.token === "?"));
	return {
		rows,
		served,
		admitted,
		unresolved,
		contradictions,
		diagonal,
		strict,
		failures,
		closure,
		hierarchy,
		unresolvedPeers,
		overlaps,
		conflicts,
		covered: rows.filter((r) => r.matches.length).length
	};
}
function compare(before, after) {
	if (pairKey(before.source, before.target) !== pairKey(after.source, after.target)) throw Error("Different catalogs cannot be treated as revisions.");
	const changes = [];
	const union = (a, b) => new Set([...a.entries, ...b.entries].map((e) => e.code));
	const targets = union(before.target, after.target);
	for (const a of union(before.source, after.source)) for (const b of targets) {
		const from = before.get(a, b), to = after.get(a, b);
		if (from === to) continue;
		const change = from == null ? "Added cell" : to == null ? "Removed cell" : match(from) && match(to) ? "Distance" : match(to) ? "New match" : match(from) ? "Lost match" : "Decision";
		changes.push({
			a,
			b,
			from,
			to,
			change
		});
	}
	return changes;
}
function nextPair(pending, availability) {
	let ready = -1;
	for (let i = 0; i < pending.length; i++) {
		const { local, server } = availability(...pending[i]);
		if (local) return i;
		if (server && ready < 0) ready = i;
	}
	return ready < 0 ? 0 : ready;
}
async function overview(catalogs, measure, historical, progress = () => {}, availability) {
	const cells = /* @__PURE__ */ new Map(), columns = /* @__PURE__ */ new Map();
	const dep = sharedCatalog(catalogs), inventories = catalogs.filter((c) => c !== dep);
	const pending = dep ? inventories.map((c) => [c, dep]) : [];
	for (const [i, a] of catalogs.entries()) for (const b of catalogs.slice(i)) {
		if (a !== b && (a === dep || b === dep)) continue;
		pending.push([a, b]);
	}
	let evaluated = 0, changed = 0, compared = 0, done = 0;
	let diagonal = 0, issues = 0, links = null;
	const total = pending.length;
	while (pending.length) {
		const index = availability ? nextPair(pending, availability) : 0;
		const [[from, to]] = pending.splice(index, 1);
		const both = await measure(from, to);
		const pair = [];
		for (const value of both.slice(0, from === to ? 1 : 2)) {
			if (!value) continue;
			const { source: a, target: b } = value;
			const result = analyze(value);
			const count = a.entries.length * b.entries.length;
			evaluated += count;
			diagonal += result.diagonal;
			issues += result.failures.length;
			const prior = historical(a, b);
			const changes = prior ? compare(prior, value).length : null;
			if (prior) {
				changed += changes;
				compared++;
			}
			if (b.id === dep?.id && a.id !== b.id) {
				columns.set(a.id, supportColumn(a, result));
				links = combineSupport(dep, inventories.map((c) => columns.get(c.id)).filter(Boolean));
			}
			pair.push([pairKey(a, b), {
				...value.evidence && a.id !== b.id ? { evidenceMatches: value.evidence.cells.reduce((sum, row) => sum + row.filter(match).length, 0) } : {},
				...a.kind === "native" && a.id === b.id ? {
					overlaps: result.overlaps.length,
					unresolved: result.unresolvedPeers.length,
					contradictions: result.contradictions
				} : {},
				covered: result.covered,
				served: result.served.size,
				matches: result.rows.reduce((n, r) => n + r.matches.length, 0),
				failures: result.failures.length,
				missing: result.closure.length,
				changes
			}]);
		}
		for (const [key, summary] of pair) cells.set(key, summary);
		progress(++done, total, pair, links);
	}
	return {
		evaluated,
		changed,
		compared,
		diagonal,
		issues,
		cells,
		coverage: columns.size === inventories.length ? links : null
	};
}
function supportColumn(catalog, report) {
	const counts = /* @__PURE__ */ new Map();
	for (const row of report.rows) for (const entry of row.matches) counts.set(entry.code, (counts.get(entry.code) ?? 0) + 1);
	return {
		catalog,
		counts,
		covered: report.covered,
		served: counts.size,
		admissions: [...counts.values()].reduce((a, b) => a + b, 0),
		missing: report.closure.length
	};
}
function combineSupport(shared, parts) {
	const rows = shared.entries.map((entry) => ({
		entry,
		counts: [],
		sources: 0
	}));
	const columns = parts.map(({ counts, ...column }) => {
		for (const row of rows) {
			const n = counts.get(row.entry.code) ?? 0;
			row.counts.push(n);
			if (n) row.sources++;
		}
		return column;
	});
	return {
		rows,
		columns,
		covered: columns.reduce((n, c) => n + c.covered, 0),
		total: columns.reduce((n, c) => n + c.catalog.entries.length, 0),
		admissions: columns.reduce((n, c) => n + c.admissions, 0),
		served: rows.filter((r) => r.sources).length,
		multiple: rows.filter((r) => r.sources > 1).length
	};
}
function support(shared, matrices) {
	return combineSupport(shared, matrices.map((data) => {
		if (data.target.id !== shared.id || data.source.id === shared.id) throw Error("Expected source → shared decisions.");
		return supportColumn(data.source, analyze(data));
	}));
}
function commonSupport(left, a, right, b) {
	const shared = left.target;
	if (right.target.id !== shared.id) throw Error("Different shared catalogs.");
	const paths = ancestors(shared);
	const both = [], leftOnly = [], rightOnly = [];
	for (const entry of shared.entries) {
		const x = left.get(a, entry.code), y = right.get(b, entry.code);
		if (x == null || y == null) throw Error("Incomplete shared decisions.");
		if (match(x) && match(y)) both.push(entry);
		else if (match(x)) leftOnly.push(entry);
		else if (match(y)) rightOnly.push(entry);
	}
	function specific(items) {
		const broader = new Set(items.flatMap((e) => [...paths.get(e.code)]));
		return items.filter((e) => !broader.has(e.code));
	}
	return {
		count: both.length,
		groups: [
			both,
			leftOnly,
			rightOnly
		].map(specific)
	};
}
function csv(rows) {
	return "﻿" + rows.map((row) => row.map((value) => {
		let text = String(value ?? "");
		if (/^\s*[=+\-@＝＋－＠]|^[\t\r\n]/u.test(text)) text = "'" + text;
		return "\"" + text.replaceAll("\"", "\"\"") + "\"";
	}).join(",")).join("\r\n");
}

//#endregion
//#region src/main/webui/rule-editor.mjs
const decimal = (object, key) => (object.kind === "constraint" || object.kind === "durationWhere") && [
	"minimum",
	"maximum",
	"windowLength"
].includes(key);
function normalized(value) {
	const parts = /^(-?)(\d+)(?:\.(\d+))?(?:[eE]([+-]?\d+))?$/.exec(String(value));
	const digits = (parts[2] + (parts[3] || "")).replace(/^0+/, "");
	if (!digits) return "0";
	const significant = digits.replace(/0+$/, "");
	return parts[1] + significant + "e" + (BigInt(parts[4] || 0) + BigInt(digits.length - significant.length - (parts[3]?.length || 0)));
}
function definition(value, compare = false) {
	if (Array.isArray(value)) return "[" + value.map((item) => definition(item, compare)).join(",") + "]";
	if (value && typeof value === "object") return "{" + Object.keys(value).sort().map((key) => {
		const v = value[key], prefix = JSON.stringify(key) + ":";
		if (!decimal(value, key) || v === null) return prefix + definition(v, compare);
		if (!/^-?(0|[1-9]\d*)(\.\d+)?([eE][+-]?\d+)?$/.test(String(v))) throw Error("Enter a number for each measurement, using a decimal point. Clear an optional limit to leave it open.");
		return prefix + (compare ? normalized(v) : v);
	}).join(",") + "}";
	return JSON.stringify(value);
}
function repositoryDefinition(text) {
	return definition(JSON.parse(text, function(key, v, context) {
		if (typeof v !== "number" || !decimal(this, key)) return v;
		if (!context?.source) throw Error("Use a browser with exact JSON number support to publish a measurement.");
		return context.source;
	}), true);
}
async function publicationTarget(command, entry) {
	const snapshot = await command("LIST");
	if (!snapshot.repository?.writable) throw Error("This repository is read-only. You can still download the rule.");
	const found = [];
	for (const [namespace, list] of Object.entries(snapshot.codelists)) {
		const policy = snapshot.policies?.[namespace];
		const listId = snapshot.catalogNames?.[entry.sourceCatalog] ?? entry.sourceCatalog;
		if (policy?.listId !== listId) continue;
		for (const row of list.entries) if (row.value === entry.entryId) found.push({
			namespace,
			alias: row.code
		});
	}
	if (found.length !== 1) throw Error("This rule needs one editable repository entry for its source class. Check the Codelists tab.");
	const target = {
		...found[0],
		expectedRevision: snapshot.revision
	};
	const current = await command("GET_DEFINITION", target);
	if (current.revision !== snapshot.revision || !Number.isSafeInteger(current.revision) || !current.editor || repositoryDefinition(current.editor.value) !== definition(entry.rule, true)) throw Error("The repository rule differs from the one you tested. Download your draft and reopen the class in Repository preview.");
	return {
		...target,
		repositoryRevision: snapshot.repository.revision
	};
}
function notifyChange(authority) {
	const detail = {
		authority,
		service: document.baseURI
	};
	window.dispatchEvent(new CustomEvent("klab-authority-definitions", { detail }));
	try {
		const channel = new BroadcastChannel("klab-authority-definitions");
		channel.postMessage(detail);
		channel.close();
	} catch {}
}

//#endregion
//#region src/main/webui/RuleEditor.vue
const _hoisted_1$1 = { id: "editor-heading" };
const _hoisted_2$1 = ["disabled"];
const _hoisted_3$1 = {
	key: 0,
	class: "confirm"
};
const _hoisted_4$1 = { class: "row" };
const _hoisted_5$1 = { class: "totals" };
const _hoisted_6$1 = {
	key: 0,
	class: "good"
};
const _hoisted_7$1 = { key: 0 };
const _hoisted_8$1 = { class: "row result-filter" };
const _hoisted_9$1 = { key: 0 };
const _hoisted_10$1 = { key: 0 };
const _hoisted_11$1 = { key: 1 };
const _hoisted_12$1 = ["disabled"];
const _hoisted_13$1 = { class: "cover" };
const _hoisted_14$1 = ["value"];
const _hoisted_15$1 = ["value"];
const _hoisted_16$1 = {
	key: 0,
	class: "hint"
};
const _hoisted_17$1 = { class: "note" };
const _hoisted_18$1 = ["value"];
const _hoisted_19$1 = ["href"];
const _hoisted_20$1 = { key: 1 };
const _hoisted_21$1 = { key: 0 };
const _hoisted_22$1 = {
	key: 0,
	role: "alert",
	class: "danger"
};
const _hoisted_23$1 = {
	key: 1,
	role: "alert",
	class: "danger"
};
const _hoisted_24$1 = {
	key: 2,
	role: "status"
};
const _hoisted_25$1 = {
	key: 3,
	role: "alert",
	class: "danger"
};
const _hoisted_26$1 = {
	key: 4,
	class: "hint"
};
const _hoisted_27$1 = {
	key: 5,
	class: "row"
};
const _hoisted_28$1 = ["disabled"];
const _hoisted_29$1 = ["disabled"];
const _hoisted_30$1 = ["disabled"];
const _hoisted_31$1 = ["disabled"];
const _hoisted_32$1 = ["disabled"];
const _hoisted_33$1 = ["disabled"];
const Audit$1 = {
	__name: "RuleEditor",
	props: [
		"context",
		"session",
		"stale"
	],
	emits: ["close"],
	setup(__props, { emit: __emit }) {
		const props = __props;
		const emit = __emit;
		const { authority, basis, catalog, code, info } = props.session;
		const dialog = ref(null), pane = ref(null);
		const entry = shallowRef(null), rule = shallowRef(null), result = shallowRef(null), approval = shallowRef(null);
		const busy = ref(""), error = ref(""), published = ref(false), outdated = ref(false);
		const discarding = ref(false), onlyMatches = ref(false), limit = ref(25);
		const admin = computed(() => props.context.capabilities?.permissions?.includes("ADMINISTER") === true);
		const stale = computed(() => props.stale || outdated.value);
		const draft = computed(() => {
			if (!rule.value) return "";
			try {
				return definition(rule.value);
			} catch {
				return null;
			}
		});
		const original = computed(() => entry.value && definition(entry.value.rule));
		const dirty = computed(() => !!rule.value && draft.value !== original.value && !published.value);
		const configurations = computed(() => entry.value.vocabulary.filter((v) => v.kind === "composition").sort((a, b) => a.label.localeCompare(b.label)));
		const safeSource = computed(() => /^https?:\/\//i.test(entry.value.source) ? entry.value.source : null);
		const changes = computed(() => result.value.changes.filter((x) => !onlyMatches.value || match(x.before) !== match(x.after)));
		const labels = new Map(info.catalogs.flatMap((c) => c.entries.map((e) => [c.id + "\0" + e.code, props.session.titles.get(c.id) + " · " + e.code + " · " + e.label])));
		const name = (id, key) => labels.get(id + "\0" + key) ?? id + " · " + key;
		const guidance = {
			"Admitted peer": "Two distinct classes would match.",
			"Evidence containment": "One class would satisfy the full description of another.",
			"Unresolved peer": "The rule would no longer distinguish these classes.",
			"Missing ancestor": "A class would match a specific request without matching its parent.",
			"Lost explicit exclusion": "The rule would no longer rule out this class.",
			"Undeclared inclusion": "A class would match outside its declared hierarchy."
		};
		const ready = computed(() => result.value?.valid && !result.value.warnings.length && !result.value.issues.length && !result.value.lostCoverage.length && !result.value.lostWitnesses.length && result.value.checked === 2 * info.catalogs.reduce((n, c) => n + c.entries.length, 0) - 1);
		const controller = new AbortController();
		const path = "api/v1/authority/" + encodeURIComponent(authority) + "/preview/audit";
		const request = (url, payload) => props.context.api.request(url, {
			method: "POST",
			includeProblemDetail: true,
			signal: controller.signal,
			headers: { "Content-Type": "application/json" },
			body: JSON.stringify(payload)
		});
		const command = (operation, values = {}) => request("api/v1/authority/codelists", {
			operation,
			authority,
			expectedRevision: 0,
			...values
		});
		async function preview(operation, fields = {}, view = info) {
			const response = await request(path, {
				operation,
				revision: view.revision,
				sourceCatalog: catalog.id,
				sourceCode: code,
				published: view.published,
				bundled: view.bundled,
				...fields
			});
			checkRevision(view, response);
			if (response.sourceCatalog !== catalog.id || response.sourceCode !== code || entry.value && response.entryId !== entry.value.entryId) throw Error("The returned class changed. Reopen this rule.");
			return response;
		}
		async function run(label, action) {
			if (busy.value) return;
			busy.value = label;
			error.value = "";
			try {
				await action();
			} catch (e) {
				if (String(e.message).startsWith("409")) outdated.value = true;
				else error.value = e.message || "The request failed. Your draft is still here.";
			} finally {
				busy.value = "";
			}
		}
		function top() {
			nextTick(() => {
				pane.value?.scrollTo(0, 0);
				pane.value?.focus();
			});
		}
		function back() {
			approval.value = null;
			result.value = null;
			error.value = "";
			top();
		}
		function chooseComposition(reference) {
			const choice = configurations.value.find((c) => c.reference === reference);
			const { composition, participants, profiles } = reference === entry.value.rule.composition ? entry.value.rule : choice.template;
			rule.value = {
				...rule.value,
				composition,
				participants,
				profiles
			};
		}
		function test() {
			if (stale.value || !draft.value) return;
			run("Testing every affected comparison…", async () => {
				result.value = await preview("test", { draft: draft.value });
				onlyMatches.value = false;
				limit.value = 25;
				top();
			});
		}
		function review() {
			if (!ready.value || !dirty.value || !admin.value || stale.value) return;
			run("Checking the published rule…", async () => {
				const { repositoryRevision, ...target } = await publicationTarget(command, entry.value);
				let checked = result.value;
				if (basis === "accepted") {
					const current = await request(path, {
						operation: "describe",
						published: true
					});
					if (!current.published || current.policyFingerprint !== info.policyFingerprint) throw Error("409 The repository comparison changed.");
					checked = await preview("test", { draft: draft.value }, current);
				}
				if (!repositoryRevision || checked.repositoryRevision !== repositoryRevision) throw Error("409 The repository changed.");
				if (!checked.valid || checked.warnings.length || checked.checked !== result.value.checked || definition(checked.changes) !== definition(result.value.changes)) throw Error("Published rules give a different result. Download the draft and test it in Repository preview before publishing.");
				approval.value = target;
				top();
			});
		}
		function publish() {
			if (!approval.value || stale.value || !ready.value || !admin.value) return;
			const target = approval.value;
			approval.value = null;
			run("Publishing rule…", async () => {
				await command("UPDATE_DEFINITION", {
					...target,
					definition: draft.value
				});
				published.value = true;
				notifyChange(authority);
				top();
			});
		}
		function download() {
			const link = document.createElement("a");
			link.download = (authority + "-" + code).replace(/[^a-zA-Z0-9._-]/g, "_") + ".json";
			link.href = URL.createObjectURL(new Blob([draft.value], { type: "application/json" }));
			link.click();
			setTimeout(() => URL.revokeObjectURL(link.href), 1e3);
		}
		function close() {
			if (busy.value === "Publishing rule…") return;
			if (discarding.value) discarding.value = false;
			else if (dirty.value) discarding.value = true;
			else emit("close");
		}
		function show() {
			if (dialog.value && !dialog.value.open) dialog.value.showModal();
		}
		onMounted(() => {
			show();
			run("Opening the rule…", async () => {
				const data = await preview("edit");
				if (!data.rule) throw Error("This class only has an identity. There is no executable rule to edit.");
				entry.value = data;
				rule.value = data.rule;
			});
		});
		onDeactivated(() => dialog.value?.close());
		onActivated(show);
		onBeforeUnmount(() => {
			controller.abort();
			dialog.value?.close();
		});
		return (_ctx, _cache) => {
			return openBlock(), createElementBlock("dialog", {
				ref_key: "dialog",
				ref: dialog,
				class: "rule-editor",
				"aria-labelledby": "editor-heading",
				onCancel: withModifiers(close, ["prevent"])
			}, [createElementVNode("header", null, [createElementVNode("div", null, [createElementVNode("p", null, toDisplayString(__props.session.title) + " · " + toDisplayString(unref(code)) + " · " + toDisplayString(__props.session.mode), 1), createElementVNode("h2", _hoisted_1$1, toDisplayString(entry.value?.label || "Edit rule"), 1)]), createElementVNode("button", {
				type: "button",
				onClick: close,
				disabled: busy.value === "Publishing rule…"
			}, "Close", 8, _hoisted_2$1)]), discarding.value ? (openBlock(), createElementBlock("section", _hoisted_3$1, [
				_cache[9] || (_cache[9] = createElementVNode("h3", null, "Discard your changes?", -1)),
				_cache[10] || (_cache[10] = createElementVNode("p", null, "The draft has not been published.", -1)),
				createElementVNode("div", _hoisted_4$1, [createElementVNode("button", {
					type: "button",
					onClick: _cache[0] || (_cache[0] = ($event) => discarding.value = false)
				}, "Keep editing"), createElementVNode("button", {
					type: "button",
					class: "danger",
					onClick: _cache[1] || (_cache[1] = ($event) => emit("close"))
				}, "Discard draft")])
			])) : (openBlock(), createElementBlock(Fragment, { key: 1 }, [createElementVNode("div", {
				tabindex: "-1",
				class: "pane",
				ref_key: "pane",
				ref: pane
			}, [published.value ? (openBlock(), createElementBlock(Fragment, { key: 0 }, [_cache[11] || (_cache[11] = createElementVNode("h3", null, "Rule published", -1)), _cache[12] || (_cache[12] = createElementVNode("p", null, "Repository preview shows the new rule. Models use it once Reasoner accepts the updated definitions.", -1))], 64)) : approval.value ? (openBlock(), createElementBlock(Fragment, { key: 1 }, [
				createElementVNode("h3", null, "Publish " + toDisplayString(approval.value.alias) + " to " + toDisplayString(unref(authority)) + "?", 1),
				createElementVNode("p", null, [
					_cache[13] || (_cache[13] = createTextVNode("This updates the shared repository for ", -1)),
					createElementVNode("strong", null, toDisplayString(approval.value.namespace), 1),
					_cache[14] || (_cache[14] = createTextVNode(". Existing models keep using the accepted rules until the authority is refreshed.", -1))
				]),
				createElementVNode("p", null, toDisplayString(result.value.changes.length) + " comparisons changed in " + toDisplayString(__props.session.mode) + ". The source class and alias stay the same.", 1),
				createElementVNode("p", null, toDisplayString(rule.value.provenance.note), 1)
			], 64)) : result.value ? (openBlock(), createElementBlock(Fragment, { key: 2 }, [
				createElementVNode("h3", null, toDisplayString(result.value.valid ? ready.value ? "Checks passed" : "Review the changes" : "This rule needs correction"), 1),
				createElementVNode("p", _hoisted_5$1, [
					_cache[16] || (_cache[16] = createElementVNode("span", null, "Comparisons tested", -1)),
					_cache[17] || (_cache[17] = createTextVNode()),
					createElementVNode("strong", null, toDisplayString(result.value.checked.toLocaleString()), 1),
					createElementVNode("span", null, [_cache[15] || (_cache[15] = createTextVNode("Changed ", -1)), createElementVNode("strong", null, toDisplayString(result.value.changes.length.toLocaleString()), 1)])
				]),
				(openBlock(true), createElementBlock(Fragment, null, renderList(result.value.errors, (message, i) => {
					return openBlock(), createElementBlock("p", {
						key: "e" + i,
						class: "danger"
					}, toDisplayString(message), 1);
				}), 128)),
				ready.value ? (openBlock(), createElementBlock("p", _hoisted_6$1, "No new classification issues. Every previously covered class still has a match and every previously served request still has support.")) : (openBlock(), createElementBlock(Fragment, { key: 1 }, [
					(openBlock(true), createElementBlock(Fragment, null, renderList(result.value.warnings, (warning, i) => {
						return openBlock(), createElementBlock("p", {
							class: "danger",
							key: "w" + i
						}, toDisplayString(warning), 1);
					}), 128)),
					result.value.issues.length || result.value.lostCoverage.length || result.value.lostWitnesses.length ? (openBlock(), createElementBlock("ul", _hoisted_7$1, [
						(openBlock(true), createElementBlock(Fragment, null, renderList(result.value.issues, (item, i) => {
							return openBlock(), createElementBlock("li", { key: "i" + i }, [createElementVNode("strong", null, toDisplayString(item.issue), 1), createTextVNode(" · " + toDisplayString(guidance[item.issue]) + " " + toDisplayString(name(item.sourceCatalog, item.sourceCode)) + " → " + toDisplayString(name(item.targetCatalog, item.targetCode)) + " (" + toDisplayString(unref(score)(item.before)) + " → " + toDisplayString(unref(score)(item.after)) + ")", 1)]);
						}), 128)),
						(openBlock(true), createElementBlock(Fragment, null, renderList(result.value.lostCoverage, (c) => {
							return openBlock(), createElementBlock("li", { key: "c" + c.catalog + c.code }, "No shared match for " + toDisplayString(name(c.catalog, c.code)), 1);
						}), 128)),
						(openBlock(true), createElementBlock(Fragment, null, renderList(result.value.lostWitnesses, (c) => {
							return openBlock(), createElementBlock("li", { key: "w" + c.catalog + c.code }, "No class left for " + toDisplayString(name(c.catalog, c.code)), 1);
						}), 128))
					])) : createCommentVNode("v-if", true),
					_cache[18] || (_cache[18] = createElementVNode("p", null, "Return to the rule to address these findings before publishing here.", -1))
				], 64)),
				result.value.changes.length ? (openBlock(), createElementBlock(Fragment, { key: 2 }, [
					createElementVNode("div", _hoisted_8$1, [_cache[20] || (_cache[20] = createElementVNode("h4", null, "Before and after", -1)), createElementVNode("label", null, [withDirectives(createElementVNode("input", {
						type: "checkbox",
						"onUpdate:modelValue": _cache[2] || (_cache[2] = ($event) => onlyMatches.value = $event),
						onChange: _cache[3] || (_cache[3] = ($event) => limit.value = 25)
					}, null, 544), [[vModelCheckbox, onlyMatches.value]]), _cache[19] || (_cache[19] = createTextVNode(" Only gains and losses of matches", -1))])]),
					!changes.value.length ? (openBlock(), createElementBlock("p", _hoisted_9$1, "No matches gained or lost.")) : createCommentVNode("v-if", true),
					(openBlock(true), createElementBlock(Fragment, null, renderList(changes.value.slice(0, limit.value), (change, i) => {
						return openBlock(), createElementBlock("article", { key: i }, [
							createElementVNode("div", null, toDisplayString(name(change.sourceCatalog, change.sourceCode)) + " → " + toDisplayString(name(change.targetCatalog, change.targetCode)), 1),
							change.before !== change.after ? (openBlock(), createElementBlock("strong", _hoisted_10$1, toDisplayString(unref(score)(change.before)) + " → " + toDisplayString(unref(score)(change.after)), 1)) : createCommentVNode("v-if", true),
							change.beforeEvidence !== change.afterEvidence ? (openBlock(), createElementBlock("span", _hoisted_11$1, "Rule evidence · " + toDisplayString(unref(score)(change.beforeEvidence)) + " → " + toDisplayString(unref(score)(change.afterEvidence)), 1)) : createCommentVNode("v-if", true)
						]);
					}), 128)),
					changes.value.length > limit.value ? (openBlock(), createElementBlock("button", {
						key: 1,
						type: "button",
						onClick: _cache[4] || (_cache[4] = ($event) => limit.value += 25)
					}, "Show more (" + toDisplayString(changes.value.length - limit.value) + " left)", 1)) : createCommentVNode("v-if", true)
				], 64)) : createCommentVNode("v-if", true)
			], 64)) : rule.value ? (openBlock(), createElementBlock("fieldset", {
				key: 3,
				disabled: !!busy.value
			}, [
				_cache[24] || (_cache[24] = createElementVNode("legend", null, "Rule for this class", -1)),
				createElementVNode("label", _hoisted_13$1, [_cache[21] || (_cache[21] = createTextVNode("What covers the site? ", -1)), createElementVNode("select", {
					value: rule.value.composition,
					onChange: _cache[5] || (_cache[5] = ($event) => chooseComposition($event.target.value))
				}, [(openBlock(true), createElementBlock(Fragment, null, renderList(configurations.value, (v) => {
					return openBlock(), createElementBlock("option", {
						key: v.reference,
						value: v.reference
					}, toDisplayString(v.label), 9, _hoisted_15$1);
				}), 128))], 40, _hoisted_14$1)]),
				entry.value.rule.composition !== rule.value.composition ? (openBlock(), createElementBlock("p", _hoisted_16$1, "Check that each condition still refers to the right part of this pattern.")) : createCommentVNode("v-if", true),
				createVNode(Audit$2, {
					clause: rule.value.criteria,
					vocabulary: entry.value.vocabulary,
					participants: rule.value.participants,
					onReplace: _cache[6] || (_cache[6] = ($event) => rule.value = {
						...rule.value,
						criteria: $event
					})
				}, null, 8, [
					"clause",
					"vocabulary",
					"participants"
				]),
				createElementVNode("label", _hoisted_17$1, [_cache[22] || (_cache[22] = createTextVNode("Why does this rule fit the class? ", -1)), createElementVNode("textarea", {
					rows: "3",
					"aria-label": "Interpretation note",
					value: rule.value.provenance.note,
					onInput: _cache[7] || (_cache[7] = ($event) => rule.value = {
						...rule.value,
						provenance: {
							...rule.value.provenance,
							note: $event.target.value
						}
					})
				}, null, 40, _hoisted_18$1)]),
				createElementVNode("details", null, [
					_cache[23] || (_cache[23] = createElementVNode("summary", null, "Source and original interpretation", -1)),
					createElementVNode("p", null, [safeSource.value ? (openBlock(), createElementBlock("a", {
						key: 0,
						href: safeSource.value,
						target: "_blank",
						rel: "noopener noreferrer"
					}, toDisplayString(entry.value.alias), 9, _hoisted_19$1)) : (openBlock(), createElementBlock("span", _hoisted_20$1, toDisplayString(entry.value.alias) + " · " + toDisplayString(entry.value.source), 1)), createTextVNode(" · " + toDisplayString(entry.value.rule.provenance.sourceCode), 1)]),
					(openBlock(true), createElementBlock(Fragment, null, renderList(/* @__PURE__ */ new Set([...entry.value.notes, entry.value.rule.provenance.note]), (note, i) => {
						return openBlock(), createElementBlock("p", { key: i }, toDisplayString(note), 1);
					}), 128))
				])
			], 8, _hoisted_12$1)) : createCommentVNode("v-if", true)], 512), !published.value ? (openBlock(), createElementBlock("footer", _hoisted_21$1, [
				error.value ? (openBlock(), createElementBlock("p", _hoisted_22$1, toDisplayString(error.value), 1)) : createCommentVNode("v-if", true),
				stale.value ? (openBlock(), createElementBlock("p", _hoisted_23$1, "The definitions changed. Download your draft, then reopen the class to test against the latest rules.")) : busy.value ? (openBlock(), createElementBlock("p", _hoisted_24$1, toDisplayString(busy.value), 1)) : draft.value === null ? (openBlock(), createElementBlock("p", _hoisted_25$1, "Check the measurement limits. Enter decimal numbers or leave optional limits empty.")) : !approval.value && rule.value ? (openBlock(), createElementBlock("p", _hoisted_26$1, toDisplayString(!admin.value ? "You can test and download drafts. Publishing requires an administrator." : unref(basis) === "bundled" ? "Bundled review is for testing only. Open a bound catalog to publish." : "Testing does not change any catalog."), 1)) : createCommentVNode("v-if", true),
				rule.value ? (openBlock(), createElementBlock("div", _hoisted_27$1, [
					approval.value ? (openBlock(), createElementBlock("button", {
						key: 0,
						type: "button",
						disabled: !!busy.value,
						onClick: _cache[8] || (_cache[8] = ($event) => approval.value = null)
					}, "Cancel", 8, _hoisted_28$1)) : (openBlock(), createElementBlock("button", {
						key: 1,
						type: "button",
						disabled: !draft.value,
						onClick: download
					}, "Download draft", 8, _hoisted_29$1)),
					_cache[25] || (_cache[25] = createElementVNode("span", { class: "space" }, null, -1)),
					approval.value ? (openBlock(), createElementBlock("button", {
						key: 2,
						type: "button",
						class: "primary",
						disabled: !!busy.value || stale.value,
						onClick: publish
					}, "Publish rule", 8, _hoisted_30$1)) : result.value ? (openBlock(), createElementBlock(Fragment, { key: 3 }, [createElementVNode("button", {
						type: "button",
						disabled: !!busy.value,
						onClick: back
					}, "Back to rule", 8, _hoisted_31$1), admin.value && ready.value && dirty.value && unref(basis) !== "bundled" ? (openBlock(), createElementBlock("button", {
						key: 0,
						type: "button",
						disabled: !!busy.value || stale.value,
						class: "primary",
						onClick: review
					}, "Review publication", 8, _hoisted_32$1)) : createCommentVNode("v-if", true)], 64)) : (openBlock(), createElementBlock("button", {
						key: 4,
						type: "button",
						class: "primary",
						disabled: !!busy.value || stale.value || !draft.value,
						onClick: test
					}, "Test draft", 8, _hoisted_33$1))
				])) : createCommentVNode("v-if", true)
			])) : createCommentVNode("v-if", true)], 64))], 544);
		};
	}
};
Audit$1.__scopeId = "data-v-rule-editor";
const style$1 = document.createElement("style");
style$1.textContent = "\n.rule-editor[data-v-rule-editor]{width:min(840px,96vw);max-width:96vw;max-height:92dvh;border:0;padding:0;border-radius:8px;\n  background:var(--klab-surface);color:var(--klab-ink);box-shadow:var(--klab-shadow);overflow-wrap:anywhere;font:14px/1.45 var(--klab-font)}\n.rule-editor[open][data-v-rule-editor]{display:flex;flex-direction:column}\n.rule-editor[data-v-rule-editor]::backdrop{background:var(--klab-overlay)}\nh2[data-v-rule-editor],h3[data-v-rule-editor],h4[data-v-rule-editor],p[data-v-rule-editor]{margin:0}\nh2[data-v-rule-editor],h3[data-v-rule-editor]{font-size:19px;letter-spacing:-.02em;line-height:1.25}\nheader[data-v-rule-editor],.row[data-v-rule-editor],.totals[data-v-rule-editor]{display:flex;align-items:center;gap:8px}\nheader[data-v-rule-editor]{justify-content:space-between;border-bottom:1px solid var(--klab-border)}\nheader[data-v-rule-editor],footer[data-v-rule-editor]{flex-shrink:0}\nheader button[data-v-rule-editor]{flex:none}\nheader div[data-v-rule-editor]{min-width:0}\nheader[data-v-rule-editor],footer[data-v-rule-editor],.pane[data-v-rule-editor],.confirm[data-v-rule-editor]{padding:16px 24px}\nheader p[data-v-rule-editor],.hint[data-v-rule-editor],details[data-v-rule-editor],footer p[data-v-rule-editor]{font-size:13px;color:var(--klab-muted)}\nheader p[data-v-rule-editor]{margin-bottom:4px}\n.row[data-v-rule-editor]{flex-wrap:wrap}\n.space[data-v-rule-editor]{flex:1}\n.pane[data-v-rule-editor],.confirm[data-v-rule-editor]{overflow:auto;overscroll-behavior:contain}\n.pane[data-v-rule-editor]:focus{outline:none}\n.pane>p[data-v-rule-editor],.confirm p[data-v-rule-editor],details p[data-v-rule-editor]{margin-block:10px}\nfieldset[data-v-rule-editor]{border:0;min-width:0;padding:0;margin:0}\nlegend[data-v-rule-editor]{position:absolute;clip-path:inset(100%);height:1px;width:1px;overflow:hidden}\n.cover[data-v-rule-editor],.note[data-v-rule-editor]{display:grid;grid-template-columns:minmax(0,1fr);gap:6px;font-weight:600;margin-bottom:16px}\n.note[data-v-rule-editor]{border-top:1px solid var(--klab-border);padding-top:16px;margin-top:16px}\nselect[data-v-rule-editor],textarea[data-v-rule-editor],button[data-v-rule-editor]{box-sizing:border-box;min-width:0;max-width:100%;font:inherit;font-weight:400;background:var(--klab-surface);color:inherit;\n  border:1px solid var(--klab-field-border);border-radius:var(--klab-radius);padding:7px 10px}\ntextarea[data-v-rule-editor]{resize:vertical;min-height:74px}\nsummary[data-v-rule-editor],select[data-v-rule-editor],button[data-v-rule-editor]{cursor:pointer}\na[data-v-rule-editor],summary[data-v-rule-editor]{color:var(--klab-action)}\nbutton[data-v-rule-editor]{font-weight:600}\nbutton.primary[data-v-rule-editor]{color:var(--klab-action-ink);background:var(--klab-action);border-color:transparent}\nbutton[data-v-rule-editor]:not(:disabled):hover{background:var(--klab-selection);color:var(--klab-action)}\nbutton[data-v-rule-editor]:disabled{opacity:.55;cursor:default}\nbutton[data-v-rule-editor]:focus-visible,select[data-v-rule-editor]:focus-visible,textarea[data-v-rule-editor]:focus-visible,summary[data-v-rule-editor]:focus-visible{outline:2px solid var(--klab-action);outline-offset:2px}\nfooter[data-v-rule-editor]{border-top:1px solid var(--klab-border);max-height:40dvh;overflow:auto}\nfooter p+.row[data-v-rule-editor]{margin-top:10px}\n.totals[data-v-rule-editor]{gap:12px;flex-wrap:wrap}\n.good[data-v-rule-editor]{color:var(--klab-success)}\n.danger[data-v-rule-editor]{color:var(--klab-danger)}\n.result-filter[data-v-rule-editor]{margin-top:18px;justify-content:space-between}\narticle[data-v-rule-editor]{border-top:1px solid var(--klab-border);padding-block:10px;display:grid;gap:3px}\narticle[data-v-rule-editor]:first-of-type{margin-top:10px}\narticle span[data-v-rule-editor]{color:var(--klab-muted)}\nul[data-v-rule-editor]{padding-left:20px}\nli+li[data-v-rule-editor]{margin-top:6px}\n@media(max-width:600px){\nheader[data-v-rule-editor],footer[data-v-rule-editor],.pane[data-v-rule-editor],.confirm[data-v-rule-editor]{padding:12px}\nbutton[data-v-rule-editor],select[data-v-rule-editor]{min-height:44px}\nh2[data-v-rule-editor]{font-size:16px}\n.row[data-v-rule-editor]{gap:6px}\n.space[data-v-rule-editor]{display:none}\n.row button[data-v-rule-editor]{flex:auto}\n}\n";
document.head.appendChild(style$1);

//#endregion
//#region src/main/webui/eunis-review.json
var eunis_review_default = {
	N1A: ["N18", "N19"],
	Q13: ["Q11", "Q12"],
	Q24: ["Q22"],
	Q25: ["Q44"],
	Q42: [
		"Q41",
		"Q43",
		"Q46"
	],
	R14: ["R18"],
	R16: ["R14", "R18"],
	R1B: ["R1C"],
	R1R: [
		"R17",
		"R19",
		"R1B",
		"R1C",
		"R1D",
		"R1E",
		"R1F",
		"R1G",
		"R1H",
		"R1J",
		"R1K",
		"R1N",
		"R1P",
		"R1T",
		"V34"
	],
	R1S: ["R17"],
	R34: [
		"R31",
		"R32",
		"R33",
		"R35",
		"R36",
		"R37"
	],
	R41: ["S21"],
	R44: ["R1A", "R45"],
	R55: ["R31", "R56"],
	R72: ["R71", "R73"],
	S27: ["S26"],
	S31: ["S23"],
	S43: ["S76"],
	S52: ["S71"],
	S67: ["S68"],
	S82: ["S81"],
	T12: ["T1G"],
	T19: ["T1A"],
	T22: ["T23"],
	T36: ["T37", "T39"],
	T3D: [
		"T33",
		"T37",
		"T38",
		"T3A"
	],
	T3F: ["T3G"],
	U23: ["U22"],
	U27: ["U26"],
	U2A: [
		"U25",
		"U26",
		"U27",
		"U28",
		"U29"
	],
	U33: ["U32"],
	U37: ["U36"],
	V37: [
		"V32",
		"V34",
		"V35"
	],
	V52: ["V51"],
	V53: [
		"V51",
		"V52",
		"V54"
	],
	V61: ["V62"],
	V63: ["V42"]
};

//#endregion
//#region src/main/webui/eunis-evidence.json
var eunis_evidence_default = {
	"N18 N1A": {
		"criterion": "Scrub cover",
		"source": "June 2021 factsheets 43, 39, ESy 42450, 42444",
		"reason": "Crowberry dominance in a heath does not preclude the shrub cover required for dune scrub. The cover groups overlap."
	},
	"N19 N1A": {
		"criterion": "Scrub cover",
		"source": "June 2021 factsheets 43, 41, ESy 42450, 42447",
		"reason": "Calluna and Ulex heath can contain a scrub layer. The crowberry ceiling distinguishes the two heaths, not all scrub."
	},
	"Q11 Q13": {
		"criterion": "Peat throughflow",
		"source": "EEA Wetland row 77, June 2021 factsheets 82, ESy 42501",
		"reason": "Raised bog describes a dome. Surface relief cannot exclude movement of rainwater through the peat. Q13 has no matching June plot key."
	},
	"Q12 Q13": {
		"criterion": "Peat throughflow",
		"source": "EEA Wetland row 77, June 2021 factsheets 85, ESy 42504",
		"reason": "Blanket bog describes peat extending over the landscape. Extent does not determine throughflow. Q13 has no matching June plot key."
	},
	"Q22 Q24": {
		"criterion": "Seepage regime",
		"source": "June 2021 factsheets 96, 90, ESy 42516, 42510",
		"reason": "Acidic groundwater feeding a poor fen can seep diffusely. Contrasting +09 plant groups cannot exclude all acidic water."
	},
	"Q41 Q42": {
		"criterion": "Carbonate precipitation",
		"source": "June 2021 factsheets 107, 104, ESy 42528, 42525",
		"reason": "Calcareous springs can deposit carbonate but the Q41 account does not require active precipitation in every stand."
	},
	"Q43 Q42": {
		"criterion": "Carbonate precipitation",
		"source": "June 2021 factsheets 107, 110, ESy 42528, 42531",
		"reason": "Tall sedges in a base-rich fen do not establish active carbonate deposition. The +10 floristic test is separate."
	},
	"R18 R14": {
		"criterion": "Regional flora",
		"source": "June 2021 factsheets 138, 153, ESy 42567, 42579",
		"reason": "The western longitude window reaches 9 degrees east, including part of Italy. Italian and western affinities need not conflict."
	},
	"R14 R16": {
		"criterion": "Regional flora and rooting medium",
		"source": "June 2021 factsheets 146, 138, ESy 42573, 42567",
		"reason": "The continental geographic filter overlaps Italy. Rocky grassland on the peninsula need not lack shallow, nutrient-poor substrate."
	},
	"R18 R16": {
		"criterion": "Regional flora",
		"source": "June 2021 factsheets 146, 153, ESy 42573, 42579",
		"reason": "The geographic filters overlap between 5 and 9 degrees east. The western flora is not geographically excluded."
	},
	"R1C R1B": {
		"criterion": "Seasonal drought",
		"source": "June 2021 factsheets 163, 166, ESy 42588, 42594",
		"reason": "Desert steppe aridity does not establish absence of seasonal drought. Use steppe composition before inferring timing."
	},
	"R17 R1R": {
		"criterion": "Annual component",
		"source": "June 2021 factsheets 202, 149, ESy 42657, 42576",
		"reason": "Metal tolerance and annual life history can coincide in the same community. Compare diagnostic species groups."
	},
	"R19 R1R": {
		"criterion": "Annual component and fertility",
		"source": "June 2021 factsheets 202, 156, ESy 42657, 42582",
		"reason": "Dry steppic pasture can contain annual plants in nutrient-poor gaps. Grazing cannot exclude either feature."
	},
	"R1B R1R": {
		"criterion": "Annual component and fertility",
		"source": "June 2021 factsheets 202, 163, ESy 42657, 42588",
		"reason": "Continental steppe can include annual associates. Its drought regime gives no categorical fertility bound."
	},
	"R1C R1R": {
		"criterion": "Annual component and fertility",
		"source": "June 2021 factsheets 202, 166, ESy 42657, 42594",
		"reason": "Xerophytic steppe can include ephemeral annuals and poor substrates. Composition is the remaining discriminator."
	},
	"R1D R1R": {
		"criterion": "Annual component and fertility",
		"source": "June 2021 factsheets 202, 170, ESy 42657, 42597",
		"reason": "Close grazing can maintain open annual-rich patches. Grazing pressure does not establish the fertility of every plot."
	},
	"R1E R1R": {
		"criterion": "Annual component and fertility",
		"source": "June 2021 factsheets 202, 173, ESy 42657, 42600",
		"reason": "Tall perennial dominance allows an annual understory. Annual presence is weaker than dominance by a diagnostic group."
	},
	"R1F R1R": {
		"criterion": "Fertility and diagnostic cover",
		"source": "June 2021 factsheets 202, 175, ESy 42657, 42606",
		"reason": "R1R limits the cover of a Mediterranean diagnostic group. Annual richness alone does not imply exceeding that cover or rule out poor soils."
	},
	"R1G R1R": {
		"criterion": "Annual component and fertility",
		"source": "June 2021 factsheets 202, 178, ESy 42657, 42609",
		"reason": "High Iberian siliceous substrates can be nutrient-poor. Mountain location alone does not exclude annuals."
	},
	"R1H R1R": {
		"criterion": "Annual component and fertility",
		"source": "June 2021 factsheets 202, 180, ESy 42657, 42615",
		"reason": "A base-rich Iberian mountain site can have low nutrient availability. Base status is distinct from fertility and life history."
	},
	"R1J R1R": {
		"criterion": "Annual component and fertility",
		"source": "June 2021 factsheets 202, 183, ESy 42657, 42621",
		"reason": "Corsican and Sardinian mountain grasslands can contain annuals on poor siliceous ground. Compare the diagnostic flora."
	},
	"R1K R1R": {
		"criterion": "Annual component and fertility",
		"source": "June 2021 factsheets 202, 186, ESy 42657, 42627",
		"reason": "Balkan and Anatolian mountain setting does not by itself exclude an annual component or poor soils."
	},
	"R1N R1R": {
		"criterion": "Annual component",
		"source": "June 2021 factsheets 202, 194, ESy 42657, 42642",
		"reason": "Openness of Iberian upland grassland permits annuals. The diagnostic species groups would better resolve the distinction."
	},
	"R1P R1R": {
		"criterion": "Annual component",
		"source": "June 2021 factsheets 202, 197, ESy 42657, 42648",
		"reason": "Inland sandy grassland can support annual associates. No blanket absence follows from its subcontinental range."
	},
	"R1T R1R": {
		"criterion": "Annual component",
		"source": "June 2021 factsheets 202, 208, ESy 42657, 42663",
		"reason": "The Azorean habitat shares the acid to neutral substrate and can contain annuals. Its island affinity does not exclude Atlantic vegetation."
	},
	"V34 R1R": {
		"criterion": "Fertility",
		"source": "June 2021 factsheets 202, 637, ESy 42657, 43212",
		"reason": "Trampling favours xeric annual vegetation but cannot establish enrichment at every site. Avoid excluding nutrient-poor trampled patches."
	},
	"R17 R1S": {
		"criterion": "Regional flora and height",
		"source": "June 2021 factsheets 205, 149, ESy 42660, 42576",
		"reason": "Metal-tolerant Balkan communities need not lack a low layer. Use comparative metallophyte flora rather than mutually exclusive regional labels."
	},
	"R31 R34": {
		"criterion": "Regional climate and fertility",
		"source": "June 2021 factsheets 229, 223, ESy 42693, 42684",
		"reason": "Mediterranean tall wet grassland can border the submediterranean belt. Tall growth is compatible with fertile moist soil."
	},
	"R32 R34": {
		"criterion": "Regional climate and fertility",
		"source": "June 2021 factsheets 229, 225, ESy 42693, 42687",
		"reason": "Short Mediterranean swards on moist clay can also have mesotrophic soils. Neither height nor clay excludes the transition belt."
	},
	"R33 R34": {
		"criterion": "Regional climate and fertility",
		"source": "June 2021 factsheets 229, 227, ESy 42693, 42690",
		"reason": "The predominantly lower-elevation distribution of R34 does not exclude higher mountain sites. Distinguish the regional floras."
	},
	"R35 R34": {
		"criterion": "Regional climate",
		"source": "June 2021 factsheets 229, 232, ESy 42693, 42696",
		"reason": "Mown mesotrophic to eutrophic meadow and the submediterranean transition can coincide. Management alone cannot distinguish the two."
	},
	"R36 R34": {
		"criterion": "Regional climate",
		"source": "June 2021 factsheets 229, 235, ESy 42693, 42699",
		"reason": "Grazing is compatible with moist meadows in the submediterranean belt. The climate boundary needs separate evidence."
	},
	"R37 R34": {
		"criterion": "Rooting soil fertility",
		"source": "June 2021 factsheets 229, 237, ESy 42693, 42702",
		"reason": "R34 specifies mesotrophic to eutrophic rooting soils. R37 explicitly requires oligotrophic conditions at that same scale. Do not combine a positive nutrient class with a denied sibling in one classifier axis. An explicit opposite needs a validated comparison of nutrient regimes at the same rooting depth."
	},
	"R1A R44": {
		"criterion": "Elevation and climate",
		"source": "June 2021 factsheets 249, 160, ESy 42723, 42585",
		"reason": "Calcareous semi-dry meadow steppe does not specify a strict upper altitude limit. Its typical location cannot exclude mountain examples."
	},
	"R45 R44": {
		"criterion": "Elevation and climate",
		"source": "June 2021 factsheets 249, 252, ESy 42723, 42726",
		"reason": "Southern alpine and subalpine calcareous grassland can itself be high mountain. Its geographical affinity cannot refute elevation."
	},
	"R31 R55": {
		"criterion": "Predominant diagnostic flora",
		"source": "June 2021 factsheets 265, 223, ESy 42753, 42684",
		"reason": "The plot key compares the same diagnostic groups in opposite directions. The positive indicators are present in both rules. Adding a denied sibling to the same lexical axis would fail joint attribution. Use measured group scores before deciding a tie."
	},
	"R56 R55": {
		"criterion": "Predominant diagnostic flora",
		"source": "June 2021 factsheets 265, 267, ESy 42753, 42756",
		"reason": "The plot key compares the same diagnostic groups in opposite directions. The positive indicators are present in both rules. Adding a denied sibling to the same lexical axis would fail joint attribution. Use measured group scores before deciding a tie."
	},
	"R71 R72": {
		"criterion": "Regional mosaic",
		"source": "June 2021 factsheets 284, 283",
		"reason": "Temperate and hemiboreal zones grade into one another. The factsheets explicitly omit a plot key for these landscape mosaics."
	},
	"R73 R72": {
		"criterion": "Regional mosaic",
		"source": "June 2021 factsheets 284, 285",
		"reason": "The characteristic Mediterranean and northern settings differ, but broad affinity is weaker than an exclusive zonal location. These mosaics lack a plot key."
	},
	"S23 S31": {
		"criterion": "Juniper identity",
		"source": "June 2021 factsheets 311, 299, ESy 42804, 42789",
		"reason": "Nominotypical common juniper and dwarf alpine junipers need taxon-level dominance evidence. Both can occur in montane scrub."
	},
	"S76 S43": {
		"criterion": "Soil depth",
		"source": "June 2021 factsheets 339, 390, ESy 42834, 42894",
		"reason": "Canarian summit volcanic debris need not support a deep soil. Summit location cannot exclude a thin rooting layer."
	},
	"S71 S52": {
		"criterion": "S71 ShallowSoil",
		"source": "June 2021 factsheets 343, 374, ESy 42840, 42879",
		"reason": "The S71 account specifies thin soils. Use this positive finding without denying mixed foliage, box or a transitional climate. Cushion form is qualified."
	},
	"S68 S67": {
		"criterion": "Substrate and specialist richness",
		"source": "June 2021 factsheets 368, 371, ESy 42873, 42876",
		"reason": "The key compares counts of two specialist groups in opposite directions. Dunes may stabilise and sandy and loamy textures can grade together."
	},
	"S81 S82": {
		"criterion": "Regional flora",
		"source": "June 2021 factsheets 395, 392, ESy 42900, 42897",
		"reason": "Both key alternatives can accept a cover tie north of 30 degrees. Regional floristic affinity is not proof of exclusive island location."
	},
	"T1G T12": {
		"criterion": "Italian alder dominance",
		"source": "June 2021 factsheets 410, 452",
		"reason": "Italian alder dominance in T1G is narrower than AlderFormation. Non-riparian occurrence is possible in T12 and ash can be present in mixed stands."
	},
	"T1A T19": {
		"criterion": "Climate versus regional affinity",
		"source": "June 2021 factsheets 430, 433",
		"reason": "The warm-temperate and Mediterranean oak accounts share trees and transitional sites. Mediterranean affinity cannot rule out every temperate setting."
	},
	"T23 T22": {
		"criterion": "Actual Macaronesian occurrence",
		"source": "June 2021 factsheets 463, 466. ESy 42980-81",
		"reason": "T22 includes continental Europe and Mediterranean islands. T23 requires actual Macaronesian occurrence. Restrict the denial to that island region."
	},
	"T37 T36": {
		"criterion": "Montane pine assemblage",
		"source": "June 2021 factsheets 499, 503",
		"reason": "Scots and black pine overlap. A Mediterranean mountain location alone cannot rule out temperate conditions or the submediterranean transition."
	},
	"T39 T36": {
		"criterion": "Bosnian or Macedonian pine dominance",
		"source": "June 2021 factsheets 499, 509",
		"reason": "A pine formation near the Balkan timberline is insufficient to identify the dominant trees. T36 typically has Scots or black pine."
	},
	"T33 T3D": {
		"criterion": "Family of the defining woody species",
		"source": "June 2021 factsheets 490, 521",
		"reason": "The defining species of T33 belongs to the pine family. In T3D the principal species is a cypress, juniper or Tetraclinis. Associates and total family cover do not decide this test."
	},
	"T37 T3D": {
		"criterion": "Family of the defining woody species",
		"source": "June 2021 factsheets 503, 521",
		"reason": "The defining species of T37 belongs to the pine family. In T3D the principal species is a cypress, juniper or Tetraclinis. Associates and total family cover do not decide this test."
	},
	"T38 T3D": {
		"criterion": "Family of the defining woody species",
		"source": "June 2021 factsheets 505, 521",
		"reason": "The defining species of T38 belongs to the pine family. In T3D the principal species is a cypress, juniper or Tetraclinis. Associates and total family cover do not decide this test."
	},
	"T3A T3D": {
		"criterion": "Family of the defining woody species",
		"source": "June 2021 factsheets 513, 521",
		"reason": "The defining species of T3A belongs to the pine family. In T3D the principal species is a cypress, juniper or Tetraclinis. Associates and total family cover do not decide this test."
	},
	"T3G T3F": {
		"criterion": "Scots pine dominance",
		"source": "June 2021 factsheets 526, 529. ESy 43049-53",
		"reason": "Dark taiga may be dominated by Siberian pine with some Scots pine. Light taiga requires Scots pine dominance. A denial of PineFormation would remove genuine dark taiga."
	},
	"U22 U23": {
		"criterion": "Regional high mountain belt",
		"source": "June 2021 factsheets 553, 555",
		"reason": "The lower siliceous belt lies below the regional high mountain zone of U22. Use the existing belt distinction without a fixed elevation."
	},
	"U26 U27": {
		"criterion": "Regional high mountain belt",
		"source": "June 2021 factsheets 562, 564",
		"reason": "The lower base-rich scree belt is distinct from the high mountain belt represented by U26."
	},
	"U25 U2A": {
		"criterion": "Crimean affinity versus northern occurrence",
		"source": "June 2021 factsheets 559, 571. Release row 104",
		"reason": "U25 now requires boreal or Arctic conditions. Limestone occurs in U2A and CrimeanAffinity allows outliers. The inconsistent cliff text cannot justify exclusions."
	},
	"U26 U2A": {
		"criterion": "Regional affinity versus high altitude",
		"source": "June 2021 factsheets 562, 571. Release row 104",
		"reason": "Crimean affinity permits outliers. The U2A scree description does not specify a ceiling or exclude temperate mountain sites."
	},
	"U27 U2A": {
		"criterion": "Regional affinity versus lower belts",
		"source": "June 2021 factsheets 564, 571. Release row 104",
		"reason": "The U2A scree account gives no lower elevation limit and Crimean affinity does not exclude temperate settings."
	},
	"U28 U2A": {
		"criterion": "Crimean and western Mediterranean affinities",
		"source": "June 2021 factsheets 566, 571. Release row 104",
		"reason": "Both affinities permit outliers. Shared geology offers no exclusion and the U2A cliff paragraph is inconsistent with its scree title."
	},
	"U29 U2A": {
		"criterion": "Crimean and eastern Mediterranean affinities",
		"source": "June 2021 factsheets 568, 571. Release row 104",
		"reason": "Affinity is not an administrative boundary. The reliable U2A scree statement supplies no floristic exclusion against the eastern Mediterranean assemblage."
	},
	"U36 U37": {
		"criterion": "Regional high mountain belt",
		"source": "June 2021 factsheets 583, 586",
		"reason": "The lower base-rich cliff belt lies below the regional high mountain zone required by U36."
	},
	"V32 V37": {
		"criterion": "Pioneer versus ruderal flora",
		"source": "June 2021 factsheets 632, 642",
		"reason": "Annual nitrate-enriched pioneer stands may develop on disturbed ground. No incompatible floristic criterion follows from nitrogen enrichment."
	},
	"V34 V37": {
		"criterion": "Trampling versus ruderal flora",
		"source": "June 2021 factsheets 637, 642",
		"reason": "Trampling and dry conditions can coexist with ruderal annuals along transport networks or on reclaimed sites."
	},
	"V35 V37": {
		"criterion": "Trampling versus ruderal flora",
		"source": "June 2021 factsheets 639, 642",
		"reason": "Mesic trampled sites can carry annual ruderal vegetation. Distinguishing assemblages requires positive evidence."
	},
	"V51 V52": {
		"criterion": "Primary harvested product",
		"source": "June 2021 factsheets 652-53",
		"reason": "Tea leaves and osier shoots contrast with entire nursery plants. A prohibition on every whole-plant harvest would overstate the evidence for mixed management."
	},
	"V51 V53": {
		"criterion": "Product versus harvest method",
		"source": "June 2021 factsheets 652, 654",
		"reason": "A nursery can produce fruit or ornamental shrubs for sale as entire plants. Whole-plant harvesting alone does not exclude those purposes."
	},
	"V52 V53": {
		"criterion": "Product versus harvest method",
		"source": "June 2021 factsheets 653-54",
		"reason": "Leaf or shoot harvesting alone does not preclude ornamental use or fruit production. No primary-purpose test is supplied."
	},
	"V62 V61": {
		"criterion": "Leaf persistence of the dominant crop",
		"source": "June 2021 factsheets 656-57. Release rows 76, 82",
		"reason": "The accounts contrast deciduous and evergreen crops. Evergreen here permits substantial mixed foliage. A canopy-level denial of deciduous cover would require a dominant crop test."
	},
	"V42 V63": {
		"criterion": "Hedge or row of trees",
		"source": "June 2021 factsheets 649, 658",
		"reason": "V63 expressly distinguishes the line of trees from V4 hedges. Exclude hedge identity of the classified feature. Regular clipping in V42 alone gives no height threshold."
	}
};

//#endregion
//#region src/main/webui/land-audit-terrain.mjs
const terrainImages = (() => {
	const corine = {
		111: "city",
		112: "suburb",
		121: "industry",
		122: "roads",
		123: "port",
		124: "airport",
		131: "quarry",
		132: "waste",
		133: "construction",
		141: "park",
		142: "sport",
		211: "crops",
		212: "irrigated",
		213: "rice",
		221: "vineyard",
		222: "orchard",
		223: "olive",
		231: "pasture",
		241: "mixedCrops",
		242: "mosaic",
		243: "farmWood",
		244: "agroforestry",
		311: "broadleaf",
		312: "conifer",
		313: "mixedForest",
		321: "grass",
		322: "heath",
		323: "shrubs",
		324: "regrowth",
		331: "sand",
		332: "rock",
		333: "sparse",
		334: "burn",
		335: "ice",
		411: "marsh",
		412: "peat",
		421: "saltMarsh",
		422: "salines",
		423: "mudflat",
		511: "river",
		512: "lake",
		521: "lagoon",
		522: "estuary",
		523: "sea"
	};
	const igbp = {
		1: "conifer",
		2: "broadleaf",
		3: "larch",
		4: "deciduous",
		5: "mixedForest",
		6: "shrubs",
		7: "openShrubs",
		8: "woodySavanna",
		9: "savanna",
		10: "grass",
		11: "marsh",
		12: "crops",
		13: "city",
		14: "farmWood",
		15: "ice",
		16: "barren",
		17: "lake"
	};
	const wc = {
		10: "mixedForest",
		20: "shrubs",
		30: "grass",
		40: "crops",
		50: "city",
		60: "sparse",
		70: "ice",
		80: "water",
		90: "marsh",
		95: "mangrove",
		100: "cryptogams"
	};
	const nlcd = {
		11: "water",
		12: "ice",
		21: "openSpace",
		22: "suburb",
		23: "residential",
		24: "city",
		31: "barren",
		41: "deciduous",
		42: "conifer",
		43: "mixedForest",
		51: "dwarf",
		52: "shrubs",
		71: "grass",
		72: "sedge",
		73: "lichen",
		74: "moss",
		81: "pasture",
		82: "crops",
		90: "wetWood",
		95: "marsh"
	};
	const requests = {
		Vegetation: "regrowth",
		WoodyCover: "woodySavanna",
		Trees: "broadleaf",
		Shrubs: "shrubs",
		HerbaceousCover: "sedge",
		NaturalVegetation: "savanna",
		ArtificialSurface: "city",
		Structures: "industry",
		SealedSurface: "roads",
		Cropland: "crops",
		ExposedMineral: "barren",
		SnowOrIce: "ice",
		SurfaceWater: "water",
		WetGround: "marsh",
		DominantTrees: "mixedForest",
		TreesAtLeast10: "woodySavanna",
		DenseTallTrees: "conifer",
		BroadleavedTrees: "broadleaf",
		ConiferTrees: "conifer",
		NaturalShrubs: "openShrubs",
		NaturalHerbs: "grass",
		Graminoids: "sedge",
		Cryptogams: "cryptogams",
		SaltTolerantVegetation: "saltMarsh",
		ResidentialSealing: "residential",
		CropParcels: "mosaic",
		PerennialCropParcels: "orchard",
		LowVegetationMineral: "sparse",
		PerennialSnowOrIce: "ice",
		PersistentWaterBody: "lake",
		WetHerbaceousCover: "marsh",
		PermanentInundation: "wetWood",
		TransportNetwork: "roads",
		MaterialCut: "quarry",
		WasteAccumulation: "waste",
		ArtificialChange: "construction",
		WoodyChange: "regrowth",
		RecreationSite: "sport",
		MixedCropParcel: "mixedCrops",
		AgriculturalMosaic: "mosaic",
		FarmAndNaturalMosaic: "farmWood",
		TreesAboveFarms: "agroforestry",
		Peat: "peat",
		ImpoundedWater: "salines",
		WaterChannel: "river",
		BarrierEnclosedWater: "lagoon",
		FloodExposureCycle: "saltMarsh",
		TidalExposureCycle: "mudflat"
	};
	const keys = /* @__PURE__ */ new Map([
		["corine_2018_rules_v1", corine],
		["corine_2018_draft", corine],
		["corine_entry_hierarchy_example", {
			...corine,
			1: "city",
			11: "residential",
			3: "savanna",
			31: "mixedForest"
		}],
		["igbp_modis61_rules_v1", igbp],
		["igbp_modis61_draft", igbp],
		["worldcover_2021_rules_v1", wc],
		["nlcd_us_rules_v1", nlcd],
		["land_dependencies_v1", requests],
		["CLC", corine],
		["IGBP", igbp],
		["WC", wc],
		["NLCD", nlcd],
		["DEP", requests]
	]);
	const poly = (pts, c) => "<polygon points=\"" + pts + "\" fill=\"" + c + "\"/>";
	const stroke = (d, c, w = 1) => "<path d=\"" + d + "\" stroke=\"" + c + "\" stroke-width=\"" + w + "\" stroke-linecap=\"round\" fill=\"none\"/>";
	const ellipse = (x, y, w, h, c) => "<ellipse cx=\"" + x + "\" cy=\"" + y + "\" rx=\"" + w + "\" ry=\"" + h + "\" fill=\"" + c + "\"/>";
	const disk = (x, y, r, c) => ellipse(x, y, r, r, c);
	const rect = (x, y, w, h, c) => "<rect x=\"" + x + "\" y=\"" + y + "\" width=\"" + w + "\" height=\"" + h + "\" fill=\"" + c + "\"/>";
	const shade = (r) => ellipse(3, 1, r * 1.1, r * .48, "#142d2852");
	const green = [
		[
			"#31593b",
			"#50834c",
			"#83aa55"
		],
		[
			"#355b37",
			"#6e9c41",
			"#a5bf54"
		],
		[
			"#226553",
			"#448859",
			"#79a95d"
		]
	];
	const amber = [
		[
			"#984e24",
			"#d78732",
			"#efb644"
		],
		[
			"#96512b",
			"#b75927",
			"#df8138"
		],
		[
			"#946d26",
			"#cba02d",
			"#f0c644"
		]
	];
	const pine = [[
		"#19483b",
		"#327458",
		"#60a66a"
	], [
		"#163b38",
		"#226155",
		"#54906c"
	]];
	const sand = [
		"#b67653",
		"#f0cb8b",
		"#965b43"
	];
	const grey = [
		"#8c867d",
		"#c7c1ae",
		"#6e6862"
	];
	function face(a, b, c, d, base) {
		return poly("10,71 110,119 110,135 10,87", a) + poly("110,119 210,71 210,87 110,135", b) + poly("10,71 110,119 110,125 10,77", c) + poly("110,119 210,71 210,77 110,125", d) + poly("10,71 110,23 210,71 110,119", base);
	}
	function tree(h, colors, needle = false, bush = false) {
		const [a, b, c] = colors, r = h * (needle ? .26 : bush ? .91 : .405), cy = bush ? -h * .42 : -h * .69;
		let t = shade(r) + rect(-1.6, -h * .5, 3.2, h * .54, "#584730");
		if (needle) for (let j = 0; j < 3; j++) {
			const w = r * (1 - j * .19), base = -h * (.12 + j * .21), top = base - w * 2.35;
			t += poly(-w + "," + base + " 0," + top + " " + w + "," + base + " 0," + (base + 3), a) + poly(-w + "," + base + " 0," + top + " 0," + (base + 3), b) + poly(-w + "," + base + " 0," + top + " " + -w * .54 + "," + (base - 1), c);
		}
		else t += ellipse(0, cy, r, r * .93, a) + ellipse(-.13 * r, cy - r * .2, r * .91, r * .81, b) + ellipse(-r * .36, cy - r * .46, r * .58, r * .49, c) + disk(r * .46, cy - r * .47, r * .37, b) + disk(-r * .58, cy - r * .16, r * .33, c);
		return t;
	}
	function rock(size, pal) {
		return "<g transform=\"scale(" + size + ")\">" + shade(10) + poly("-10,-3 -5,-11 3,-14 10,-4 3,2 -7,0", pal[0]) + poly("-10,-3 -5,-11 3,-14 -1,-4", pal[1]) + poly("-1,-4 3,-14 10,-4 3,2", pal[2]) + "</g>";
	}
	function block(w, h, ridge = false, roof = "#bf623a") {
		const hh = w * .48, a = ridge ? "#ffebc9" : "#d0dbd9", b = ridge ? "#d0ac84" : "#829795";
		let g = shade(w * 1.16) + poly(-w + ",0 0," + hh + " 0," + (hh - h) + " " + -w + "," + -h, a) + poly("0," + hh + " " + w + ",0 " + w + "," + -h + " 0," + (hh - h), b);
		for (let y = 4; y < h - 2; y += 6) {
			let windows = "";
			for (let x = 3; x < w - 2; x += 6) for (const side of [-1, 1]) windows += "M" + x * side + " " + (hh - y - x * .48) + "l" + 3 * side + " -1.4v-3.5l" + -3 * side + " 1.4Z";
			if (windows) g += "<path d=\"" + windows + "\" fill=\"#355760\"/>";
		}
		if (ridge) {
			const apex = hh * .5 - h - w * .39;
			g += poly("0," + (hh - h) + " " + w + "," + -h + " " + w * .5 + "," + apex, b) + poly(-w - 1 + "," + -h + " " + w * .5 + "," + apex + " 0," + (hh - h) + " " + -w * .5 + "," + (apex - hh), roof) + poly(-w * .5 + "," + (apex - hh) + " " + w * .5 + "," + apex + " " + (w + 1) + "," + -h + " 0," + (-h - hh), "#964631") + rect(-w * .54, hh * .46 - 8, 4, 8, "#614937");
		} else g += poly(-w + "," + -h + " 0," + (-h - hh) + " " + w + "," + -h + " 0," + (hh - h), "#f2edda") + poly(-w * .6 + "," + -h + " 0," + (-h - hh * .6) + " " + w * .6 + "," + -h + " 0," + (hh * .6 - h), "#bec8c2");
		return g;
	}
	function draw(scene) {
		let seed = 5591;
		for (const c of scene) seed = seed * 31 % 2147483647 + c.charCodeAt(0);
		const rand = () => (seed = seed * 16807 % 2147483647) / 2147483647;
		const pick = (arr) => arr[Math.floor(rand() * arr.length)];
		const spot = () => 7 + rand() * 86;
		const is = (...scenes) => scenes.includes(scene);
		let color = "#9eb86c", ground = "";
		const objects = [];
		const place = (u, v, svg) => {
			const x = 110 + u - v, y = 23 + .48 * (u + v);
			objects.push({
				z: u + v,
				svg: "<g transform=\"translate(" + x + " " + y + ")\">" + svg + "</g>"
			});
		};
		function tufts(count, palette, accept = () => true) {
			const strokes = palette.map(() => "");
			for (let i = 0; i < count; i++) {
				const u = spot(), v = spot();
				if (!accept(u, v)) continue;
				const x = 110 + u - v, y = 23 + .48 * (u + v), h = 6 + rand() * 8;
				for (let a = -1; a <= 1; a++) {
					const tint = Math.floor(rand() * palette.length);
					strokes[tint] += "M" + x + " " + y + "q" + a * .9 + " -3 " + a * h * .4 + " " + -h * (.6 + rand() * .45);
				}
			}
			objects.push({
				z: 0,
				svg: strokes.map((line, i) => stroke(line, palette[i], 2.2)).join("")
			});
		}
		const water = is("water", "sea", "lake", "lagoon", "estuary", "port", "mangrove");
		if (water) {
			color = is("sea", "port") ? "#337eaa" : is("mangrove", "lagoon") ? "#4c9fa6" : "#539bbe";
			for (let y = 3; y < 98; y += 6) ground += stroke("M2 " + y + "q20 -4 40 0t56 0", pick(["#ffffff32", "#11496b14"]), 2.8);
			for (let i = 0; i < 38; i++) {
				const u = spot(), v = spot();
				ground += stroke("M" + u + " " + (v + 2) + "l5 -5", pick([
					"#bde6df",
					"#82baca",
					"#4d8faf",
					"#3585ac"
				]), 1.7);
			}
			if (is("lake", "lagoon", "estuary")) {
				const bank = is("lake") ? "#8fac73" : "#e0ca9a";
				ground += poly("0,0 100,0 100,7 69,10 38,5 12,25 5,57 0,62", bank);
				if (is("lagoon")) ground += stroke("M12 95 Q24 55 64 68 T96 54", bank, 8);
				if (is("estuary")) ground += poly("100,0 100,68 77,51 35,41 2,42 2,30 69,30 87,22 100,15", "#8bbe82");
			}
			if (is("mangrove")) for (let i = 0; i < 20; i++) place(spot(), spot(), stroke("M-7 0L0 -9 6 1", "#6b5030", 2) + tree(17 + rand() * 9, pick(green)));
		}
		if (is("ice")) {
			color = "#dfeff0";
			for (const [u, v, k] of [
				[
					45,
					23,
					.81
				],
				[
					32,
					58,
					.93
				],
				[
					60,
					47,
					1.26
				],
				[
					79,
					52,
					.78
				],
				[
					54,
					79,
					.62
				]
			]) place(u, v, "<g transform=\"scale(" + k + ")\">" + poly("-39,3 -4,-38 33,3 -2,12", "#85aebb") + poly("-39,3 -4,-38 -7,-8 -2,12", "#bdd8e0") + poly("-39,3 -4,-38 6,-26 -13,-10 -15,-13", "#fffefa") + poly("-4,-38 6,-26 18,-15 7,-19 1,-14", "#d9ecee") + poly("-2,12 16,-1 33,3 10,8", "#7399ab") + "</g>");
		}
		if (is("river", "wetWood", "marsh", "peat", "saltMarsh", "mudflat")) {
			color = is("peat") ? "#906948" : is("mudflat") ? "#baa784" : is("saltMarsh") ? "#b8b969" : "#91ac66";
			const width = is("river") ? 33 : is("peat") ? 11 : 23;
			ground += "<g stroke-linecap=\"butt\"><path stroke=\"#488b95\" fill=\"none\" stroke-width=\"" + width + "\" d=\"M14 0C14 26 75 29 54 52S66 74 84 100\"/><path stroke=\"#8ac4c6\" fill=\"none\" stroke-width=\"" + (width - 6) + "\" d=\"M14 0C14 26 75 29 54 52S66 74 84 100\"/></g>";
			if (is("mudflat", "saltMarsh")) ground += rect(0, 79, 100, 21, "#78b6bc");
			if (!is("river", "mudflat")) tufts(95, [
				"#356d4e",
				"#91a841",
				"#c3cb6a"
			], (u, v) => Math.abs(u - v) > 25);
			if (is("wetWood")) for (const [x, y] of [
				[12, 43],
				[10, 70],
				[36, 86],
				[23, 68],
				[80, 30],
				[88, 21],
				[70, 48],
				[55, 15],
				[86, 59]
			]) place(x, y, tree(23 + rand() * 10, pick(green)));
		}
		const built = is("city", "industry", "construction", "roads", "airport", "residential", "suburb");
		if (is("openSpace", "park")) {
			const route = "M4 86 C 72 106 40 17 96 15";
			ground += stroke("M17 2Q-3 50 61 47T86 98", "#dfe1ab", 4) + stroke(route, "#e7dfbc", 12) + stroke(route, "#8e9a8d", 9) + stroke(route, "#fff4c4");
			if (is("openSpace")) place(31, 35, block(20, 12, true));
			else ground += ellipse(31, 34, 14, 20, "#5eabc4");
			for (const [u, v] of [
				[6, 32],
				[17, 56],
				[81, 75],
				[89, 45],
				[93, 64],
				[56, 13],
				[25, 70],
				[80, 91],
				[68, 80]
			]) place(u, v, tree(15 + rand() * 9, pick(green)));
		}
		if (is("sport")) {
			ground += rect(8, 12, 84, 76, "#b36b43") + rect(14, 18, 72, 64, "#ebeed3") + rect(16, 20, 68, 60, "#72ad68") + stroke("M50 20V80", "#ebeed3", 2) + "<circle cx=\"50\" cy=\"50\" r=\"13\" fill=\"none\" stroke=\"#ebeed3\" stroke-width=\"2\"/>";
			for (const x of [
				18,
				43,
				68
			]) place(x, 7, block(11, 10));
		}
		if (is("suburb", "residential", "city", "industry", "roads")) {
			const size = is("suburb") ? 13 : 18;
			color = is("city", "industry") ? "#adb5b1" : "#9aba71";
			for (const p of ["M50 0V100", "M0 50H100"]) for (const [w, c] of [
				[size + 5, "#e1ddc2"],
				[size, "#747f7c"],
				[1.2, "#d7d0ac"]
			]) ground += "<path d=\"" + p + "\" stroke=\"" + c + "\" stroke-width=\"" + w + "\"/>";
			for (const y of [20, 80]) for (const x of [20, 80]) {
				if (is("roads")) continue;
				ground += rect(x - 18, y - 18, 36, 36, is("city", "industry") ? "#dadcd2" : "#bdd483");
				if (is("suburb")) {
					if (x !== 80 || y !== 80) place(x, y, block(22, 13, true));
					for (let i = 0; i < 3; i++) place(x + pick([-14, 14]), y + (i - 1) * 14, tree(rand() * 6 + 14, pick(green)));
				} else if (is("residential")) {
					for (const z of [-8, 8]) place(x + z, y, block(15.7, 15 + rand() * 6, true, pick([
						"#bf623a",
						"#b8583b",
						"#cc7147"
					])));
					place(x - 11, y + 17, tree(14, pick(green)));
				} else if (is("industry")) place(x, y, block(28, 11));
				else {
					place(x - 6, y - 3, block(23, x === y ? 30 : 49));
					place(x + 11, y + 7, block(14, 17 + rand() * 14));
				}
			}
		}
		if (is("airport")) {
			ground += rect(0, 40, 100, 23, "#586365") + rect(36, 5, 12, 90, "#606c6c") + rect(0, 70, 100, 7, "#879489");
			for (let x = 2; x < 100; x += 10) ground += rect(x, 50, 5, 2, "#fffbd9");
			place(19, 22, block(18, 9));
			place(9, 83, block(9, 22));
		}
		if (is("port")) {
			ground += rect(0, 0, 45, 100, "#b7b7aa");
			for (const y of [
				18,
				50,
				82
			]) {
				ground += rect(38, y - 4, 46, 9, "#b49a7c");
				place(18, y, block(19, 11));
			}
		}
		if (is("construction")) {
			color = "#c8ad89";
			ground += rect(15, 9, 65, 57, "#bfc1b6") + rect(19, 14, 56, 48, "#a59575");
			place(50, 44, block(34, 8));
			place(33, 50, stroke("M0 0V-45M-12 -40H55L0 -45Z M43 -40V-22", "#ba671a", 3));
		}
		if (is("pasture")) {
			for (let x = 0; x < 100; x += 10) ground += rect(x, 0, 6, 100, "#d2da84");
			ground += rect(0, 43, 100, 6, "#e0c775");
			for (const [x, y] of [
				[12, 30],
				[34, 30],
				[76, 77],
				[83, 29],
				[46, 68]
			]) place(x, y, shade(11) + poly("-9,-9 3,-14 9,-3 -3,1", "#c08539") + ellipse(4, -8, 6, 7, "#f3d87a") + disk(4, -8, 3.7, "#e7ae4c"));
		}
		if (is("rice", "salines")) {
			color = is("salines") ? "#f5edd6" : "#b0a65e";
			for (const x of [3, 52]) for (const y of [3, 52]) {
				ground += rect(x, y, 45, 45, is("rice") ? "#81af9f" : pick([
					"#b9d9cf",
					"#d99c99",
					"#94baca"
				]));
				if (is("rice")) for (let i = 3; i < 44; i += 6) ground += rect(x + i, y, 3, 45, "#739b42");
			}
		}
		if (is("crops", "irrigated", "mixedCrops", "mosaic", "farmWood", "agroforestry", "vineyard", "orchard", "olive")) {
			color = is("vineyard", "olive") ? "#c5b064" : "#b59654";
			const colors = [
				"#739443",
				"#cb8c49",
				"#94b757",
				"#d7bb65"
			];
			if (is("mosaic", "farmWood")) {
				for (let i = 0; i < 6; i++) {
					const x = i % 3 * 33, y = i < 3 ? 0 : 51;
					ground += rect(x, y, 31, 49, colors[i % 4]);
					for (let offset = 4; offset < 30; offset += 5) ground += i % 2 === 0 ? rect(x + offset, y, 2, 49, "#344a2a57") : rect(x, y + offset * 1.6, 31, 3, "#344a2a57");
				}
				if (is("farmWood")) {
					ground += rect(65, 0, 35, 100, "#829954");
					for (let i = 0; i < 10; i++) place(69 + rand() * 22, spot(), tree(18 + rand() * 8, pick(green)));
				}
			} else {
				for (let i = 0; i < 4; i++) {
					const x = i * 25;
					if (!is("vineyard", "olive", "orchard") && (!is("mixedCrops") || i < 2)) ground += rect(x, 0, 24, 100, colors[i]);
					for (let d = 1; d < 24; d += 6) ground += rect(x + d, 0, 2.4, 100, "#344a2a57");
				}
				ground += rect(0, 60, 100, 5, is("irrigated") ? "#5eaacf" : "#e3c182");
				if (is("irrigated")) for (const x of [
					0,
					24,
					48,
					72,
					96
				]) ground += rect(x, 0, 4, 100, "#8bd2d5");
				if (is("vineyard", "orchard", "mixedCrops", "olive", "agroforestry")) {
					const rows = is("agroforestry") ? [14, 76] : is("mixedCrops") ? [62, 87] : [
						13,
						38,
						63,
						88
					];
					for (const x of rows) for (const y of [
						10,
						33,
						54,
						76,
						94
					]) if (is("vineyard")) place(x, y, tree(10, green[0], false, true) + disk(-4, -6, 2, "#763977"));
					else {
						const crown = tree(is("agroforestry") ? 25 : 20, is("olive") ? [
							"#626d4e",
							"#8d9f71",
							"#b4c894"
						] : pick(green));
						const fruit = disk(-4, -11, 2, "#e47833") + disk(3, -16, 2, "#cf4721");
						place(x, y, crown + (is("olive", "agroforestry") ? "" : fruit));
					}
				}
			}
		}
		if (is("conifer", "broadleaf", "larch", "mixedForest", "deciduous")) for (let i = 0; i < 5; i++) for (let j = 0; j < 5; j++) {
			const needle = is("conifer", "larch") || is("mixedForest") && rand() < .52;
			const palette = is("larch") ? amber : is("broadleaf") ? green : needle ? pine : [...amber, ...green];
			place(9 + i * 20 + rand() * 7, 7 + j * 20 + rand() * 7, tree(21 + rand() * 13, pick(palette), needle));
		}
		if (is("savanna", "woodySavanna", "grass", "sedge", "regrowth")) {
			color = is("sedge", "regrowth") ? "#aebf65" : "#ddc370";
			tufts(60, is("sedge", "regrowth") ? [
				"#7c9031",
				"#84a845",
				"#f7de8a"
			] : [
				"#a77328",
				"#b99b37",
				"#f5e4a6"
			]);
			if (is("sedge")) for (let i = 0; i < 20; i++) place(spot(), spot(), disk(0, -8, 1.9, "#fff8d2"));
			if (is("savanna", "woodySavanna")) {
				const trees = is("woodySavanna") ? 11 : 4;
				for (let i = 0; i < trees; i++) place(spot(), spot(), tree(22 + rand() * 8, pick(green)));
			}
			if (is("regrowth")) {
				for (let i = 0; i < 24; i++) place(spot(), spot(), tree(7 + rand() * 8, pick(green), false, true));
				for (let i = 0; i < 5; i++) place(spot(), spot(), tree(16 + rand() * 9, pick(pine), true));
			}
		}
		if (is("dwarf", "heath", "shrubs", "openShrubs", "lichen", "moss", "cryptogams")) {
			color = is("moss") ? "#6f9e53" : is("lichen", "cryptogams") ? "#b6b396" : "#b0ac65";
			const count = is("openShrubs") ? 13 : 32;
			for (let i = 0; i < count; i++) {
				const u = spot(), v = spot();
				if (is("lichen") || is("cryptogams") && i % 2 === 0) place(u, v, rock(.48 + rand() * .84, pick([[
					"#8f9179",
					"#e4dfb2",
					"#727361"
				], [
					"#858578",
					"#c1cc9a",
					"#989e62"
				]])));
				else {
					const colors = is("heath") && i % 2 === 0 ? [
						"#67384e",
						"#915177",
						"#d4a0b9"
					] : is("moss", "cryptogams") ? [
						"#4a712b",
						"#79a63b",
						"#a5c958"
					] : pick(is("dwarf") ? [...green, ...amber] : green);
					place(u, v, tree(is("shrubs", "openShrubs") ? 10 + rand() * 9 : is("dwarf") ? 5 + rand() * 5 : 6 + rand() * 8, colors, false, true));
				}
			}
		}
		const mineral = is("barren", "rock", "sparse", "sand", "waste", "quarry", "burn");
		if (mineral) {
			color = is("rock", "waste") ? "#b4a792" : is("sand") ? "#e7d29e" : is("burn") ? "#725743" : "#deb586";
			if (is("sand")) for (let y = 5; y < 99; y += 9) ground += stroke("M2 " + y + "q24 -7 48 0t48 0", "#fff0bc", 3);
			else if (is("quarry")) for (let i = 0; i < 4; i++) ground += ellipse(50, 50, 45 - i * 10, 41 - i * 9, [
				"#af7452",
				"#ca9460",
				"#9c654b",
				"#855b4b"
			][i]);
			else if (is("burn")) for (let i = 0; i < 18; i++) place(spot(), spot(), stroke("M0 0V-21M0 -9L-6 -15M0 -13L5 -18", "#302f29", 2.4));
			else {
				for (let i = 0; i < 27; i++) {
					const palette = is("barren", "sparse") ? sand : is("waste") ? pick([
						grey,
						sand,
						green[0]
					]) : grey;
					const size = is("sparse") ? .35 + rand() * .44 : .5 + rand() ** 3 * 1.8;
					place(spot(), spot(), rock(size, palette));
				}
				if (is("sparse")) for (let i = 0; i < 5; i++) place(spot(), spot(), tree(7, pick(green), false, true));
			}
		}
		if (is("unknown")) {
			color = "#d5dad6";
			for (let x = 25; x < 100; x += 25) ground += rect(x, 0, 1.5, 100, "#a5b2ab") + rect(0, x, 100, 1.5, "#a5b2ab");
		}
		const base = water ? face("#327699", "#205e7b", "#4a89aa", "#337199", color) : is("ice") ? face("#98ceda", "#5590ad", "#b4dde4", "#88b8cc", color) : built || is("unknown") ? face("#92918b", "#61706d", "#7c8a83", "#606f6b", color) : face("#b18a5c", "#856645", mineral ? "#d49a62" : "#869351", mineral ? "#ac7552" : "#546d3d", color);
		const surface = "<g transform=\"matrix(1 .48 -1 .48 110 23)\">" + ground + "</g>";
		const overlay = objects.sort((a, b) => a.z - b.z).map((x) => x.svg).join("");
		return "<svg class=\"tileart\" viewBox=\"0 0 220 140\" aria-hidden=\"true\" focusable=\"false\">" + (base + surface + overlay).replace(/(\d+\.\d)\d+/g, "$1") + "</svg>";
	}
	const images = /* @__PURE__ */ new Map();
	return (catalogId, code) => {
		const entries = keys.get(catalogId);
		const scene = entries && (typeof code === "string" || Number.isInteger(code)) && Object.hasOwn(entries, code) ? entries[code] : "unknown";
		if (!images.has(scene)) images.set(scene, draw(scene));
		return images.get(scene);
	};
})();
function terrain(catalogId, code) {
	return terrainImages(catalogId, code);
}

//#endregion
//#region src/main/webui/LandAudit.vue
const _hoisted_1 = ["aria-label"];
const _hoisted_2 = { class: "line heading" };
const _hoisted_3 = [
	"value",
	"hidden",
	"disabled"
];
const _hoisted_4 = ["disabled"];
const _hoisted_5 = { class: "line caption" };
const _hoisted_6 = ["title"];
const _hoisted_7 = {
	key: 0,
	width: "15",
	height: "15",
	viewBox: "0 0 16 16",
	"aria-hidden": "true"
};
const _hoisted_8 = { role: "status" };
const _hoisted_9 = [
	"aria-valuetext",
	"value",
	"max"
];
const _hoisted_10 = { key: 1 };
const _hoisted_11 = { class: "fine" };
const _hoisted_12 = { key: 0 };
const _hoisted_13 = {
	class: "line tabs",
	role: "group",
	"aria-label": "Audit view"
};
const _hoisted_14 = [
	"aria-pressed",
	"disabled",
	"onClick"
];
const _hoisted_15 = {
	key: 0,
	class: "selectors"
};
const _hoisted_16 = { class: "line catalog-label" };
const _hoisted_17 = ["title"];
const _hoisted_18 = {
	key: 0,
	width: "15",
	height: "15",
	viewBox: "0 0 16 16",
	"aria-hidden": "true"
};
const _hoisted_19 = ["aria-label", "value"];
const _hoisted_20 = ["value"];
const _hoisted_21 = ["disabled"];
const _hoisted_22 = ["value"];
const _hoisted_23 = ["value"];
const _hoisted_24 = {
	key: 1,
	class: "empty"
};
const _hoisted_25 = { role: "status" };
const _hoisted_26 = ["max", "value"];
const _hoisted_27 = ["aria-label"];
const _hoisted_28 = {
	key: 2,
	role: "alert",
	class: "empty no"
};
const _hoisted_29 = { class: "metrics" };
const _hoisted_30 = { class: "line tools" };
const _hoisted_31 = { class: "muted" };
const _hoisted_32 = {
	key: 0,
	class: "scroll",
	tabindex: "0"
};
const _hoisted_33 = { class: "matrix summary support" };
const _hoisted_34 = ["onClick"];
const _hoisted_35 = ["title"];
const _hoisted_36 = { key: 0 };
const _hoisted_37 = ["onClick", "aria-label"];
const _hoisted_38 = {
	key: 1,
	class: "empty"
};
const _hoisted_39 = {
	key: 0,
	class: "metrics"
};
const _hoisted_40 = {
	key: 1,
	class: "line overview-mode"
};
const _hoisted_41 = {
	key: 0,
	class: "line segment",
	role: "group",
	"aria-label": "All catalogs display"
};
const _hoisted_42 = ["aria-pressed"];
const _hoisted_43 = ["aria-pressed"];
const _hoisted_44 = {
	key: 1,
	class: "explain"
};
const _hoisted_45 = {
	key: 1,
	class: "scroll-hint"
};
const _hoisted_46 = {
	key: 2,
	class: "explain"
};
const _hoisted_47 = {
	key: 0,
	class: "scroll-hint"
};
const _hoisted_48 = {
	key: 2,
	class: "explain"
};
const _hoisted_49 = {
	key: 3,
	class: "explain"
};
const _hoisted_50 = ["aria-label"];
const _hoisted_51 = ["title"];
const _hoisted_52 = ["title"];
const _hoisted_53 = ["onClick", "title"];
const _hoisted_54 = { class: "sr" };
const _hoisted_55 = { class: "cache-label" };
const _hoisted_56 = ["value", "max"];
const _hoisted_57 = { key: 0 };
const _hoisted_58 = { key: 0 };
const _hoisted_59 = { key: 1 };
const _hoisted_60 = { key: 2 };
const _hoisted_61 = { key: 4 };
const _hoisted_62 = { key: 5 };
const _hoisted_63 = { key: 6 };
const _hoisted_64 = { key: 7 };
const _hoisted_65 = {
	key: 1,
	class: "muted"
};
const _hoisted_66 = {
	key: 4,
	class: "explain"
};
const _hoisted_67 = {
	key: 5,
	class: "empty"
};
const _hoisted_68 = {
	key: 0,
	class: "metrics"
};
const _hoisted_69 = {
	key: 1,
	class: "line segment interpretation",
	role: "group",
	"aria-label": "Comparison basis"
};
const _hoisted_70 = ["aria-pressed"];
const _hoisted_71 = ["aria-pressed"];
const _hoisted_72 = {
	key: 2,
	class: "metrics"
};
const _hoisted_73 = {
	key: 3,
	class: "explain"
};
const _hoisted_74 = { key: 4 };
const _hoisted_75 = {
	key: 5,
	class: "explain"
};
const _hoisted_76 = {
	key: 6,
	class: "no"
};
const _hoisted_77 = ["onClick"];
const _hoisted_78 = {
	key: 7,
	class: "explain"
};
const _hoisted_79 = {
	key: 8,
	class: "explain"
};
const _hoisted_80 = {
	key: 9,
	class: "baseline"
};
const _hoisted_81 = { class: "line" };
const _hoisted_82 = { key: 0 };
const _hoisted_83 = { key: 0 };
const _hoisted_84 = { key: 1 };
const _hoisted_85 = { key: 2 };
const _hoisted_86 = { key: 3 };
const _hoisted_87 = {
	key: 10,
	class: "line tools"
};
const _hoisted_88 = {
	key: 0,
	class: "line segment",
	role: "group",
	"aria-label": "Browse classes"
};
const _hoisted_89 = ["aria-pressed"];
const _hoisted_90 = ["aria-pressed"];
const _hoisted_91 = ["placeholder"];
const _hoisted_92 = { value: "gaps" };
const _hoisted_93 = { value: "all" };
const _hoisted_94 = { value: "overlaps" };
const _hoisted_95 = { value: "unresolved" };
const _hoisted_96 = { value: "conflicts" };
const _hoisted_97 = {
	key: 0,
	value: "review"
};
const _hoisted_98 = {
	key: 1,
	value: "pendingReview"
};
const _hoisted_99 = {
	key: 6,
	class: "muted"
};
const _hoisted_100 = {
	key: 0,
	class: "habitat-list"
};
const _hoisted_101 = ["aria-pressed", "onClick"];
const _hoisted_102 = { key: 0 };
const _hoisted_103 = {
	key: 1,
	class: "tiles"
};
const _hoisted_104 = ["aria-pressed", "onClick"];
const _hoisted_105 = { class: "line upper" };
const _hoisted_106 = ["title"];
const _hoisted_107 = {
	key: 0,
	class: "sr"
};
const _hoisted_108 = ["innerHTML"];
const _hoisted_109 = { class: "line" };
const _hoisted_110 = { key: 1 };
const _hoisted_111 = { key: 2 };
const _hoisted_112 = { key: 3 };
const _hoisted_113 = ["onClick"];
const _hoisted_114 = {
	key: 4,
	class: "warning"
};
const _hoisted_115 = { class: "decisions" };
const _hoisted_116 = ["onClick"];
const _hoisted_117 = { key: 0 };
const _hoisted_118 = { key: 1 };
const _hoisted_119 = {
	key: 1,
	class: "empty"
};
const _hoisted_120 = {
	key: 0,
	class: "line pagination"
};
const _hoisted_121 = ["disabled"];
const _hoisted_122 = ["disabled"];
const _hoisted_123 = ["disabled"];
const _hoisted_124 = ["disabled"];
const _hoisted_125 = {
	key: 1,
	class: "empty"
};
const _hoisted_126 = { class: "matrix" };
const _hoisted_127 = ["title"];
const _hoisted_128 = { scope: "row" };
const _hoisted_129 = [
	"title",
	"aria-label",
	"onClick"
];
const _hoisted_130 = {
	key: 0,
	class: "empty"
};
const _hoisted_131 = { class: "issues" };
const _hoisted_132 = { key: 0 };
const _hoisted_133 = { key: 0 };
const _hoisted_134 = ["onClick"];
const _hoisted_135 = { key: 2 };
const _hoisted_136 = { class: "line pagination" };
const _hoisted_137 = { key: 0 };
const _hoisted_138 = {
	key: 0,
	class: "claims"
};
const _hoisted_139 = { class: "pair" };
const _hoisted_140 = { key: 0 };
const _hoisted_141 = { key: 1 };
const _hoisted_142 = { key: 1 };
const _hoisted_143 = {
	key: 2,
	role: "alert"
};
const _hoisted_144 = {
	key: 3,
	role: "status"
};
const _hoisted_145 = {
	key: 0,
	class: "claims"
};
const _hoisted_146 = ["disabled"];
const _hoisted_147 = {
	key: 1,
	role: "status"
};
const _hoisted_148 = {
	key: 2,
	role: "alert"
};
const _hoisted_149 = { class: "pair" };
const _hoisted_150 = ["onClick"];
const _hoisted_151 = { key: 0 };
const rowLimit = 32;
const columnLimit = 24;
const Audit = {
	__name: "LandAudit",
	props: [
		"context",
		"provider",
		"binding"
	],
	emits: ["search"],
	setup(__props) {
		const props = __props;
		const binding = computed(() => props.binding?.localId);
		const editing = shallowRef(null);
		const revisionChanged = ref(false);
		function editRule(catalog, code) {
			if (archived.value || !binding.value || editing.value) return;
			close();
			revisionChanged.value = false;
			editing.value = {
				authority: binding.value,
				basis: basis.value,
				info: info.value,
				catalog,
				code,
				title: title(catalog),
				mode: modes[basis.value],
				titles: new Map(catalogs.value.map((c) => [c.id, title(c)]))
			};
		}
		function finishEditing() {
			editing.value = null;
			if (revisionChanged.value || !data.value) refresh();
		}
		const modes = {
			accepted: "Accepted binding",
			bundled: "Bundled review",
			published: "Repository preview",
			reference: "Frozen Stage 6 + NLCD"
		};
		const tabs = {
			all: "All catalogs",
			support: "Dependencies",
			atlas: "Coverage",
			peers: "Self-consistency",
			matrix: "Matrix",
			changes: "Changes"
		};
		const basis = ref(binding.value ? "accepted" : "reference"), tab = ref("atlas");
		const archived = computed(() => basis.value === "reference");
		const info = shallowRef(null), data = shallowRef(null), pinned = shallowRef(null);
		const catalogs = computed(() => info.value?.catalogs ?? []);
		const eco = computed(() => info.value ? info.value.domain === "ECOSYSTEM" : binding.value === "ECOSYSTEM" || props.binding?.rootIdentity === "ecology:Ecosystem");
		const domain = computed(() => eco.value ? "ECOSYSTEM" : "LAND");
		const shared = computed(() => sharedCatalog(catalogs.value));
		const aggregate = computed(() => tab.value === "all" || tab.value === "support");
		const available = ref(false), busy = ref(""), problem = ref("");
		const progress = shallowRef(null);
		const sourceId = ref(""), targetId = ref(""), otherTarget = ref("");
		const find = (list, id) => list.find((c) => c.id === id);
		const source = computed(() => find(catalogs.value, sourceId.value));
		const target = computed(() => find(catalogs.value, targetId.value));
		const same = computed(() => sourceId.value === targetId.value);
		const key = () => pairKey(source.value, target.value);
		const native = computed(() => source.value?.kind === "native" && target.value?.kind === "native");
		const label = (c) => title(c) + " · " + c.entries.length;
		const notice = computed(() => ({
			accepted: "Reasoner’s accepted definitions. " + (info.value && !shared.value ? "Choose Bundled review for the shared hierarchy." : ""),
			bundled: "Packaged rules evaluated against this worldview, including review candidates. The binding is unchanged.",
			published: "Repository definitions for the selected catalogs. A named profile can pin this revision.",
			reference: "Recorded decisions from " + land_audit_reference_default.title + ". No rules are being evaluated."
		})[basis.value]);
		const results = computed(() => data.value && analyze(data.value));
		const reverse = shallowRef(null);
		const query = ref(""), columnQuery = ref(""), filter = ref("all"), byTarget = ref(false), active = ref("");
		const columnPage = ref(0), evidenceView = ref(false);
		const cell = shallowRef(null), modal = ref(null), detail = shallowRef(null), detailError = ref("");
		const claims = shallowRef(null), checkingClaims = ref(""), claimsError = ref("");
		let request, inspection, channel, timer, stamp;
		const cache = shallowReactive(/* @__PURE__ */ new Map());
		const all = shallowRef(null), coverage = shallowRef(null);
		let report = null, supportReport = null;
		const shortNames = {
			corine_2018_rules_v1: "CORINE",
			igbp_modis61_rules_v1: "MODIS (IGBP)",
			worldcover_2021_rules_v1: "WorldCover",
			nlcd_us_rules_v1: "NLCD",
			[dependencies]: "LAND dependencies",
			get21_ecosystem_pilot: "GET 2.1",
			eunis2021_terrestrial_pilot: "EUNIS terrestrial",
			eunis2012_inland_pilot: "EUNIS inland",
			eunis2022_marine_pilot: "EUNIS marine",
			[ecosystemDependencies]: "ECOSYSTEM dependencies"
		};
		const title = (c) => Object.hasOwn(shortNames, c.id) ? shortNames[c.id] : c.title;
		const population = shallowRef(null), statusUnavailable = ref(false);
		const monitorVisible = ref(!document.hidden);
		const cacheState = computed(() => statusUnavailable.value ? "unavailable" : population.value?.state);
		function availability(a, b) {
			return pairAvailability(a, b, cache, statusUnavailable.value ? null : population.value);
		}
		function cacheStatus(a, b, name = "") {
			const { local, server, pages } = availability(a, b);
			const cached = name ? name + " cached" : "Cached";
			if (server) return {
				ready: true,
				text: cached + " on server",
				detail: local ? "Available in this tab and on the Reasoner." : "The Reasoner can serve both directions without recomputing them."
			};
			if (local) return {
				ready: true,
				text: cached + " in this tab",
				detail: "Available in this tab without another request."
			};
			if (statusUnavailable.value || !population.value?.pairs) return null;
			return {
				ready: false,
				pages,
				text: pages ? pages.completed + " of " + pages.total + " pages cached" : name ? name + " not cached yet" : "Not cached yet",
				detail: "The Reasoner still needs to prepare some comparison pages."
			};
		}
		const selectedCache = computed(() => {
			if (aggregate.value || basis.value !== "accepted" || !source.value || !target.value) return null;
			return cacheStatus(source.value, target.value, same.value ? "Comparison" : "Pair");
		});
		function optionLabel(c, offered) {
			const selected = offered ? source.value : target.value;
			if (basis.value !== "accepted" || c === selected) return label(c);
			const a = offered ? c : source.value, b = tab.value === "peers" ? c : offered ? target.value : c;
			return label(c) + (a && b && availability(a, b).ready ? " · Cached" : "");
		}
		const cacheLabels = {
			queued: "Audit cache queued",
			warming: "Preparing audit cache",
			ready: "Audit cache ready",
			"on-demand": "Audit cache fills on demand",
			partial: "Some comparisons will load on demand",
			failed: "Background caching stopped. Comparisons will load on demand.",
			unavailable: "Cache status unavailable"
		};
		const cacheDetail = computed(() => {
			const item = population.value;
			if (!item?.total || statusUnavailable.value) return "";
			const from = find(catalogs.value, item.sourceCatalog), to = find(catalogs.value, item.targetCatalog);
			const pair = from && to && item.state === "warming" ? " · " + title(from) + " → " + title(to) : "";
			return item.completed.toLocaleString() + " of " + item.total.toLocaleString() + " audit pages ready" + pair;
		});
		watch([
			info,
			binding,
			basis
		], ([descriptor, id, mode]) => {
			statusUnavailable.value = false;
			population.value = id && mode === "accepted" ? descriptor?.cache ?? null : null;
		}, { flush: "sync" });
		watch([
			info,
			binding,
			basis,
			monitorVisible,
			editing
		], ([descriptor, id, mode, shown, editor], _, cleanup) => {
			if (!shown || editor || mode !== "accepted" || !id || !descriptor?.cache) return;
			const revision = descriptor.revision;
			const controller = new AbortController();
			let next, delay = 2e3;
			const stopped = () => controller.signal.aborted || document.hidden || !monitorVisible.value || editing.value || binding.value !== id || basis.value !== mode || info.value !== descriptor;
			function schedule() {
				if (["queued", "warming"].includes(population.value?.state)) next = setTimeout(check, delay);
			}
			async function check() {
				if (stopped()) return;
				try {
					const current = await props.context.api.request("api/v1/authority/" + encodeURIComponent(id) + "/preview/audit-status", {
						method: "POST",
						signal: controller.signal,
						headers: { "Content-Type": "application/json" },
						body: JSON.stringify({ revision })
					});
					if (stopped()) return;
					if (current.revision !== revision) {
						queueRefresh();
						return;
					}
					if (!current.cache) throw Error("Missing cache status");
					population.value = current.cache;
					statusUnavailable.value = false;
					delay = 2e3;
				} catch (error) {
					if (stopped()) return;
					statusUnavailable.value = true;
					if (/^409\b/.test(error.message)) {
						queueRefresh();
						return;
					}
					if (/^40[0134]\b/.test(error.message)) return;
					delay = Math.min(delay * 2, 3e4);
				}
				schedule();
			}
			cleanup(() => {
				clearTimeout(next);
				controller.abort();
			});
			schedule();
		});
		function visibilityChanged() {
			monitorVisible.value = visible && !document.hidden;
			queueRefresh();
		}
		const interim = shallowReactive(/* @__PURE__ */ new Map()), interimCoverage = shallowRef(null);
		const cacheView = ref(false);
		const building = computed(() => tab.value === "all" && !!info.value && !archived.value && !all.value);
		const grid = computed(() => catalogs.value.map((a) => ({
			a,
			items: catalogs.value.map((b) => {
				const s = (all.value?.cells ?? interim).get(pairKey(a, b));
				const pending = cacheView.value || building.value && !s;
				const status = pending && basis.value === "accepted" ? cacheStatus(a, b) : null;
				return {
					b,
					s,
					pending,
					status,
					appearance: pending ? {
						pending: true,
						ready: status?.ready
					} : !s ? "" : s.failures || s.missing ? "no" : s.covered === a.entries.length ? "yes" : s.covered ? "maybe" : "",
					sharedRequests: s ? common(a, b) : null
				};
			})
		})));
		function openPair(a, b, code) {
			sourceId.value = a.id;
			targetId.value = b.id;
			otherTarget.value = a === b ? shared.value?.id ?? b.id : b.id;
			changeTab(a === b ? "peers" : "atlas");
			if (code != null) {
				byTarget.value = true;
				active.value = code;
				query.value = code;
			}
		}
		async function measure(a, b, controller, showProgress) {
			if (controller.signal.aborted) throw Error("Cancelled");
			if (archived.value) return [historical(a, b), historical(b, a)];
			const { local, reversed } = availability(a, b);
			if (local) return [cache.get(pairKey(a, b)), cache.get(pairKey(b, a))];
			showProgress(0, a.entries.length * b.entries.length);
			const [from, to] = reversed ? [b, a] : [a, b];
			const pairs = await collect(info.value, from, to, (payload) => post(payload, controller), showProgress);
			if (controller.signal.aborted) throw Error("Cancelled");
			if (reversed) pairs.reverse();
			for (const item of pairs) remember(item);
			return pairs;
		}
		function clearCache() {
			cache.clear();
			report = null;
			supportReport = null;
		}
		function post(payload, controller, refresh = false) {
			controller.signal.throwIfAborted();
			const path = "api/v1/authority/" + encodeURIComponent(binding.value) + "/preview/audit";
			return props.context.api.request(path + (refresh ? "?refresh=true" : ""), {
				method: "POST",
				signal: controller.signal,
				includeProblemDetail: true,
				headers: { "Content-Type": "application/json" },
				body: JSON.stringify({
					...payload,
					published: basis.value === "published",
					bundled: basis.value === "bundled"
				})
			});
		}
		function close() {
			inspection?.abort();
			if (modal.value?.open) modal.value.close();
			cell.value = detail.value = null;
			claims.value = null;
			checkingClaims.value = claimsError.value = "";
			detailError.value = "";
		}
		function invalidate() {
			request?.abort();
			close();
			data.value = reverse.value = null;
			all.value = coverage.value = interimCoverage.value = null;
			interim.clear();
			cacheView.value = false;
			problem.value = "";
			busy.value = "";
			progress.value = null;
		}
		function resetFilter() {
			filter.value = "all";
			query.value = "";
			columnQuery.value = "";
			evidenceView.value = false;
			active.value = "";
		}
		function defaults(descriptor, reset) {
			const list = descriptor.catalogs;
			if (!list.length) throw Error("No executable catalogs in this selection.");
			const dep = sharedCatalog(list);
			const preferred = (archived.value ? ["nlcd_us_rules_v1"] : [
				"worldcover_2021_rules_v1",
				"igbp_modis61_rules_v1",
				"get21_ecosystem_pilot"
			]).map((id) => find(list, id)).filter(Boolean);
			const a = !reset && find(list, sourceId.value) || preferred[0] || list.find((c) => c !== dep) || list[0];
			const b = !reset && find(list, targetId.value) || dep || preferred.find((c) => c !== a) || list.find((c) => c !== a) || a;
			sourceId.value = a.id;
			targetId.value = tab.value === "peers" ? a.id : b.id;
			if (reset) otherTarget.value = b.id;
			if (tab.value === "support" && (!dep || list.length < 2)) tab.value = "atlas";
		}
		function historical(a, b) {
			if (eco.value) return null;
			const x = find(land_audit_reference_default.catalogs, a.id), y = find(land_audit_reference_default.catalogs, b.id);
			return x && y ? frozen(land_audit_reference_default, x, y) : null;
		}
		function remember(value) {
			cache.set(pairKey(value.source, value.target), value);
			let cost = 0;
			for (const item of cache.values()) cost += item.source.entries.length * item.target.entries.length * (item.evidence ? 2 : 1);
			while (cache.size > 32 || cost > 16e5) {
				const first = cache.values().next().value;
				cost -= first.source.entries.length * first.target.entries.length * (first.evidence ? 2 : 1);
				cache.delete(pairKey(first.source, first.target));
			}
		}
		function reportProgress(controller, caption) {
			return (done, total) => {
				if (controller.signal.aborted) return;
				busy.value = caption + " · " + done.toLocaleString() + " / " + total.toLocaleString() + " class pairs";
				progress.value = {
					done,
					total
				};
			};
		}
		async function measureSupport(controller) {
			if (supportReport) return supportReport;
			const dep = shared.value;
			if (!dep) return null;
			const matrices = [];
			for (const c of catalogs.value) {
				if (c === dep) continue;
				const [value] = await measure(c, dep, controller, reportProgress(controller, title(c) + " → " + title(dep)));
				if (!value) return null;
				matrices.push(value);
			}
			if (controller.signal.aborted) throw Error("Cancelled");
			return supportReport = support(dep, matrices);
		}
		async function load({ describe = false, reset = false, retry = true, refresh = false } = {}) {
			clearTimeout(timer);
			invalidate();
			const controller = request = new AbortController();
			const stopped = () => controller.signal.aborted;
			if (reset) {
				info.value = null;
				resetFilter();
				byTarget.value = false;
			}
			try {
				if (describe || !info.value) {
					busy.value = "Checking catalog revisions…";
					const next = archived.value ? land_audit_reference_default : await post({ operation: "describe" }, controller, refresh);
					if (stopped()) return;
					if (!archived.value) available.value = next.publishedAvailable;
					const nextStamp = epoch(binding.value, basis.value, next);
					if (stamp !== nextStamp) clearCache();
					stamp = nextStamp;
					defaults(next, reset && !sourceId.value);
					info.value = next;
				}
				if (tab.value === "support") {
					busy.value = "Checking shared dependencies…";
					const result = await measureSupport(controller);
					if (!stopped()) coverage.value = result;
					return;
				}
				if (tab.value === "all") {
					busy.value = "Checking all catalogs…";
					const full = report ?? await overview(catalogs.value, (a, b) => measure(a, b, controller, reportProgress(controller, title(a) + " → " + title(b))), historical, (_done, _total, pair, links) => {
						controller.signal.throwIfAborted();
						for (const [key, summary] of pair) interim.set(key, summary);
						interimCoverage.value = links;
					}, availability);
					if (!stopped()) {
						report = all.value = full;
						coverage.value = supportReport = full.coverage;
						interim.clear();
						interimCoverage.value = null;
					}
					return;
				}
				const a = source.value, b = target.value;
				const [f, r] = await measure(a, b, controller, reportProgress(controller, title(a) + " → " + title(b)));
				if (stopped()) return;
				reverse.value = r;
				data.value = f;
			} catch (e) {
				if (stopped()) return;
				if (retry && String(e.message).startsWith("409")) {
					clearCache();
					return load({
						describe: true,
						refresh: true,
						retry: false
					});
				}
				problem.value = e.message || "Could not read the audit.";
			} finally {
				if (!stopped()) busy.value = "";
			}
		}
		function refresh() {
			return load({
				describe: true,
				refresh: basis.value === "published"
			});
		}
		function changeCatalog(side, id) {
			if (side === "source") sourceId.value = id;
			else targetId.value = id;
			if (tab.value === "peers") targetId.value = sourceId.value;
			else otherTarget.value = targetId.value;
			byTarget.value = false;
			resetFilter();
			load();
		}
		function swap() {
			[sourceId.value, targetId.value] = [targetId.value, sourceId.value];
			byTarget.value = false;
			resetFilter();
			load();
		}
		function changeTab(next) {
			if (tab.value === next) return;
			const previous = targetId.value;
			if (next === "peers") {
				if (!same.value) otherTarget.value = targetId.value;
				targetId.value = sourceId.value;
			} else if ((tab.value === "peers" || aggregate.value) && next === "atlas" && same.value && find(catalogs.value, otherTarget.value)) targetId.value = otherTarget.value;
			tab.value = next;
			byTarget.value = false;
			resetFilter();
			if (previous !== targetId.value || aggregate.value || !data.value) load();
		}
		function queueRefresh() {
			if (!visible || archived.value || document.hidden || busy.value || cell.value || editing.value) return;
			clearTimeout(timer);
			timer = setTimeout(async () => {
				if (!visible || document.hidden || editing.value || cell.value || busy.value) return;
				if (!info.value || !(data.value || all.value || coverage.value)) return refresh();
				const controller = request = new AbortController();
				try {
					const current = await post({ operation: "describe" }, controller, basis.value === "published");
					if (controller.signal.aborted || cell.value || editing.value) return;
					available.value = current.publishedAvailable;
					if (epoch(binding.value, basis.value, current) !== stamp) refresh();
					else if (basis.value === "accepted") info.value = current;
				} catch {
					if (!controller.signal.aborted && !cell.value && !editing.value) refresh();
				}
			}, 100);
		}
		function changed(event) {
			if (event?.authority === binding.value && event.service === document.baseURI && !archived.value) {
				clearCache();
				if (editing.value) {
					revisionChanged.value = true;
					return;
				}
				invalidate();
				queueRefresh();
			}
		}
		const notification = (e) => changed(e.detail);
		watch([binding, basis], ([id], [old]) => {
			if (editing.value) revisionChanged.value = true;
			if (id !== old) {
				pinned.value = null;
				sourceId.value = targetId.value = otherTarget.value = "";
				available.value = false;
				const initial = id ? "accepted" : "reference";
				if (initial !== basis.value) {
					basis.value = initial;
					return;
				}
			}
			load({
				describe: true,
				reset: true,
				refresh: basis.value === "published"
			});
		});
		let visible = true;
		onActivated(() => {
			if (visible) return;
			visible = true;
			monitorVisible.value = !document.hidden;
			if (!editing.value) refresh();
		});
		onDeactivated(() => {
			visible = false;
			monitorVisible.value = false;
			clearTimeout(timer);
			invalidate();
		});
		onMounted(() => {
			load({
				describe: true,
				reset: true
			});
			window.addEventListener("focus", queueRefresh);
			window.addEventListener("pageshow", queueRefresh);
			document.addEventListener("visibilitychange", visibilityChanged);
			window.addEventListener("klab-authority-definitions", notification);
			try {
				channel = new BroadcastChannel("klab-authority-definitions");
				channel.onmessage = (e) => changed(e.data);
			} catch {}
		});
		onBeforeUnmount(() => {
			clearTimeout(timer);
			invalidate();
			cache.clear();
			channel?.close();
			window.removeEventListener("focus", queueRefresh);
			window.removeEventListener("pageshow", queueRefresh);
			document.removeEventListener("visibilitychange", visibilityChanged);
			window.removeEventListener("klab-authority-definitions", notification);
		});
		const entry = (catalog, code) => catalog?.entries.find((e) => e.code === code);
		const name = (catalog, code) => entry(catalog, code)?.label ?? code;
		const contains = (item, q) => [
			item?.code,
			item?.label,
			item?.alias
		].some((s) => s?.toLowerCase().includes(q));
		const term = computed(() => query.value.trim().toLowerCase());
		const supportRows = computed(() => coverage.value.rows.filter((r) => contains(r.entry, term.value) && (filter.value === "all" || filter.value === "multiple" && r.sources > 1 || filter.value === "single" && r.sources === 1 || filter.value === "none" && !r.sources)));
		function common(a, b) {
			const c = coverage.value ?? interimCoverage.value;
			if (!c) return null;
			const i = c.columns.findIndex((x) => x.catalog.id === a.id), j = c.columns.findIndex((x) => x.catalog.id === b.id);
			if (i < 0 || j < 0 || i === j) return null;
			return c.rows.filter((r) => r.counts[i] && r.counts[j]).length;
		}
		const matrixRows = computed(() => source.value.entries.filter((e) => contains(e, term.value)));
		const matrixColumns = computed(() => target.value.entries.filter((e) => contains(e, columnQuery.value.trim().toLowerCase())));
		const matrixData = computed(() => evidenceView.value && data.value?.evidence || data.value);
		const displayed = computed(() => matrixData.value === data.value ? results.value : analyze(matrixData.value));
		const slice = (items, index, limit) => items.slice(index * limit, (index + 1) * limit);
		const lookup = (a, b) => matrixData.value.get(a, b);
		const shown = computed(() => byTarget.value ? target.value : source.value);
		const counterparts = computed(() => byTarget.value ? source.value : target.value);
		const atlasRows = computed(() => {
			if (!byTarget.value) return displayed.value.rows;
			return target.value.entries.map((e) => {
				const matches = source.value.entries.filter((a) => match(lookup(a.code, e.code)));
				return {
					entry: e,
					matches,
					strongest: matches,
					missingParents: []
				};
			});
		});
		const visibleRows = computed(() => atlasRows.value.filter((r) => contains(r.entry, term.value) && (filter.value === "all" || (filter.value === "gaps" ? !r.matches.length : r.matches.length))));
		const selected = computed(() => visibleRows.value.find((r) => r.entry.code === active.value) ?? visibleRows.value[0]);
		const orient = (a, b) => byTarget.value ? [b, a] : [a, b];
		const decisions = computed(() => {
			const row = selected.value;
			if (!row) return [];
			return counterparts.value.entries.map((e) => {
				const [a, b] = orient(row.entry.code, e.code);
				const token = lookup(a, b);
				const parent = match(token) && !row.strongest.includes(e);
				return {
					e,
					a,
					b,
					token,
					parent,
					rank: match(token) ? parent ? 1 : 0 : token === "?" ? 2 : token === "X" ? 3 : 4
				};
			}).sort((x, y) => x.rank - y.rank || Number(x.token) - Number(y.token));
		});
		function viewTargets(next) {
			byTarget.value = next;
			resetFilter();
		}
		function focusEntry(code) {
			resetFilter();
			active.value = code;
		}
		function viewEvidence(enabled) {
			evidenceView.value = enabled;
			filter.value = "all";
		}
		const reviewNote = computed(() => cell.value && same.value && source.value?.id === "eunis2021_terrestrial_pilot" ? eunis_evidence_default[cell.value.a + " " + cell.value.b] : null);
		const reviewed = computed(() => source.value.id !== "eunis2021_terrestrial_pilot" ? [] : Object.entries(eunis_review_default).flatMap(([b, offers]) => offers.flatMap((a) => {
			const token = data.value.get(a, b);
			return token == null ? [] : [{
				a,
				b,
				token,
				issue: eunis_evidence_default[a + " " + b]?.criterion ?? "Stage 11 review"
			}];
		})));
		const nativeGroups = computed(() => ({
			pendingReview: reviewed.value.filter((item) => item.token === "?"),
			all: results.value.failures,
			overlaps: results.value.overlaps,
			unresolved: results.value.unresolvedPeers,
			conflicts: results.value.conflicts,
			review: reviewed.value
		}));
		const peers = computed(() => {
			const group = native.value ? nativeGroups.value[filter.value] ?? [] : results.value.failures;
			if (!term.value && (native.value || filter.value === "all")) return group;
			const found = new Set(source.value.entries.filter((e) => contains(e, term.value)).map((e) => e.code));
			return group.filter((f) => (native.value || filter.value === "all" || filter.value === f.issue) && (found.has(f.a) || found.has(f.b)));
		});
		const peerKinds = computed(() => new Set(results.value.failures.map((f) => f.issue)));
		const pinActive = computed(() => pinned.value?.key === key());
		const before = computed(() => pinActive.value ? pinned.value.matrix : historical(source.value, target.value));
		const changes = computed(() => {
			if (!before.value) return [];
			const membership = compare(before.value, data.value);
			if (!before.value.evidence || !data.value.evidence) return membership;
			const evidence = compare(before.value.evidence, data.value.evidence).map((row) => ({
				...row,
				change: "Evidence · " + row.change
			}));
			return membership.concat(evidence);
		});
		const changesShown = computed(() => changes.value.filter((c) => (filter.value === "all" || filter.value === c.change) && (!term.value || [
			entry(source.value, c.a),
			entry(target.value, c.b),
			entry(before.value.source, c.a),
			entry(before.value.target, c.b)
		].some((e) => contains(e, term.value)))));
		const list = computed(() => tab.value === "peers" ? peers.value : changesShown.value);
		const page = ref(0), limit = 40;
		const pageItems = computed(() => list.value.slice(page.value * limit, (page.value + 1) * limit));
		watch([
			query,
			filter,
			tab,
			data,
			pinned
		], () => page.value = 0);
		watch([
			columnQuery,
			tab,
			data
		], () => columnPage.value = 0);
		function pin() {
			pinned.value = {
				key: key(),
				matrix: data.value,
				mode: modes[basis.value],
				revision: info.value.revision,
				policy: info.value.policyFingerprint
			};
		}
		async function compareRequests() {
			const ctrl = inspection, { a, b } = cell.value;
			checkingClaims.value = "Checking shared requests…";
			claimsError.value = "";
			try {
				const loadSource = (c) => measure(c, shared.value, ctrl, (n, total) => {
					if (!ctrl.signal.aborted) checkingClaims.value = title(c) + " · " + n.toLocaleString() + " / " + total.toLocaleString();
				});
				const [left] = await loadSource(source.value);
				const [right] = await loadSource(target.value);
				if (!ctrl.signal.aborted) claims.value = commonSupport(left, a, right, b);
			} catch (e) {
				if (ctrl.signal.aborted) return;
				if (String(e.message).startsWith("409")) {
					clearCache();
					return refresh();
				}
				claimsError.value = e.message;
			} finally {
				if (!ctrl.signal.aborted) checkingClaims.value = "";
			}
		}
		async function inspect(a, b) {
			close();
			cell.value = {
				a,
				b,
				forward: data.value.get(a, b),
				reverse: reverse.value?.get(b, a),
				evidenceForward: data.value.evidence?.get(a, b),
				evidenceReverse: reverse.value?.evidence?.get(b, a)
			};
			modal.value.showModal();
			if (archived.value) return;
			const ctrl = inspection = new AbortController();
			try {
				const response = await post({
					operation: "detail",
					revision: info.value.revision,
					sourceCatalog: sourceId.value,
					targetCatalog: targetId.value,
					sourceCode: a,
					targetCode: b
				}, ctrl);
				if (ctrl.signal.aborted) return;
				checkRevision(info.value, response);
				if (response.source.code !== a || response.target.code !== b) throw Error("Class selection changed.");
				detail.value = response;
			} catch (e) {
				if (ctrl.signal.aborted) return;
				if (String(e.message).startsWith("409")) {
					clearCache();
					return refresh();
				}
				detailError.value = e.message;
			}
		}
		function download() {
			const { revision, policyFingerprint, worldview, coverageComparison } = info.value;
			if (tab.value === "support" && coverage.value) {
				const { rows, columns } = coverage.value;
				return save([[
					"basis",
					"worldview",
					"revision",
					"policy",
					"catalog",
					"request",
					"label",
					"supporting_catalogs",
					...columns.map((c) => c.catalog.id)
				], ...rows.map((r) => [
					basis.value,
					worldview,
					revision,
					policyFingerprint,
					shared.value.id,
					r.entry.code,
					r.entry.label,
					r.sources,
					...r.counts
				])], domain.value + "-dependencies.csv");
			}
			if (all.value) {
				const rows = [[
					"basis",
					"worldview",
					"revision",
					"policy",
					"coverage",
					"offered_catalog",
					"requested_catalog",
					"offered",
					"requested",
					"covered",
					"served",
					"matches",
					"failed_checks",
					"missing_ancestors",
					"changed_cells",
					"common_dependencies",
					"evidence_containments",
					"unresolved_memberships",
					"contradictions",
					"cross_catalog_evidence_matches"
				]];
				for (const { a, items } of grid.value) for (const { b, s, sharedRequests } of items) rows.push([
					basis.value,
					worldview,
					revision,
					policyFingerprint,
					coverageComparison,
					a.id,
					b.id,
					a.entries.length,
					b.entries.length,
					s?.covered,
					s?.served,
					s?.matches,
					s?.failures,
					s?.missing,
					s?.changes,
					sharedRequests,
					s?.overlaps,
					s?.unresolved,
					s?.contradictions,
					s?.evidenceMatches
				]);
				return save(rows, domain.value + "-overview.csv");
			}
			const rows = [[
				"basis",
				"worldview",
				"revision",
				"policy",
				"coverage",
				"offered_catalog",
				"offered_code",
				"offered_label",
				"requested_catalog",
				"requested_code",
				"requested_label",
				"decision",
				"distance",
				"reverse",
				"reverse_distance",
				"finding",
				"evidence_forward",
				"evidence_reverse",
				"stage_11_review"
			]];
			const issues = new Map([...results.value.failures, ...results.value.closure].map((f) => [JSON.stringify([f.a, f.b]), f.issue]));
			for (const finding of results.value.overlaps) {
				const k = JSON.stringify([finding.a, finding.b]);
				issues.set(k, [issues.get(k), finding.issue].filter(Boolean).join(" / "));
			}
			const review = new Set(same.value ? reviewed.value.map((f) => JSON.stringify([f.a, f.b])) : []);
			for (const a of source.value.entries) for (const b of target.value.entries) {
				const f = data.value.get(a.code, b.code), r = reverse.value?.get(b.code, a.code);
				rows.push([
					basis.value,
					worldview,
					revision,
					policyFingerprint,
					coverageComparison,
					sourceId.value,
					a.code,
					a.label,
					targetId.value,
					b.code,
					b.label,
					outcome(f),
					match(f) ? f : "",
					outcome(r),
					match(r) ? r : "",
					issues.get(JSON.stringify([a.code, b.code])),
					data.value.evidence?.get(a.code, b.code),
					reverse.value?.evidence?.get(b.code, a.code),
					review.has(JSON.stringify([a.code, b.code])) ? "yes" : ""
				]);
			}
			save(rows, domain.value + "-" + sourceId.value + "-to-" + targetId.value + ".csv");
		}
		function save(rows, filename) {
			const link = document.createElement("a");
			link.href = URL.createObjectURL(new Blob([csv(rows)], { type: "text/csv;charset=utf-8" }));
			link.download = filename.replace(/[^a-z0-9._-]/gi, "_");
			link.click();
			setTimeout(() => URL.revokeObjectURL(link.href), 1e3);
		}
		return (_ctx, _cache) => {
			return openBlock(), createElementBlock("section", {
				class: "audit",
				"aria-label": domain.value + " audit"
			}, [
				createElementVNode("header", _hoisted_2, [
					createElementVNode("h2", null, toDisplayString(domain.value) + " audit", 1),
					withDirectives(createElementVNode("select", {
						"aria-label": "Rule source",
						"onUpdate:modelValue": _cache[0] || (_cache[0] = ($event) => basis.value = $event)
					}, [(openBlock(), createElementBlock(Fragment, null, renderList(modes, (text, id) => {
						return createElementVNode("option", {
							value: id,
							key: id,
							hidden: id === "reference" && eco.value,
							disabled: id === "reference" ? eco.value : !binding.value || id === "published" && !available.value
						}, toDisplayString(text), 9, _hoisted_3);
					}), 64))], 512), [[vModelSelect, basis.value]]),
					!archived.value ? (openBlock(), createElementBlock("button", {
						key: 0,
						type: "button",
						onClick: refresh
					}, "Refresh")) : createCommentVNode("v-if", true),
					createElementVNode("button", {
						type: "button",
						disabled: !data.value && !all.value && !coverage.value,
						onClick: download,
						title: "Export the full report, including filtered rows"
					}, "Export CSV", 8, _hoisted_4)
				]),
				createElementVNode("div", _hoisted_5, [
					createElementVNode("p", null, toDisplayString(notice.value), 1),
					population.value && cacheLabels[cacheState.value] ? (openBlock(), createElementBlock("div", {
						key: 0,
						class: "cache-status",
						title: cacheDetail.value
					}, [
						cacheState.value === "ready" ? (openBlock(), createElementBlock("svg", _hoisted_7, [..._cache[28] || (_cache[28] = [createElementVNode("path", {
							d: "M2.5 8.5 6 12 13.5 4",
							fill: "none",
							stroke: "currentColor",
							"stroke-width": "2",
							"stroke-linecap": "round",
							"stroke-linejoin": "round"
						}, null, -1)])])) : createCommentVNode("v-if", true),
						createElementVNode("span", _hoisted_8, toDisplayString(cacheLabels[cacheState.value]), 1),
						cacheState.value === "warming" && population.value.total ? (openBlock(), createElementBlock(Fragment, { key: 1 }, [createElementVNode("progress", {
							"aria-label": "Background audit cache",
							"aria-valuetext": cacheDetail.value,
							value: population.value.completed,
							max: population.value.total
						}, null, 8, _hoisted_9), createElementVNode("strong", null, toDisplayString(Math.floor(100 * population.value.completed / population.value.total)) + "%", 1)], 64)) : createCommentVNode("v-if", true)
					], 8, _hoisted_6)) : createCommentVNode("v-if", true),
					info.value ? (openBlock(), createElementBlock("details", _hoisted_10, [createElementVNode("summary", null, toDisplayString(info.value.worldview) + " · " + toDisplayString(info.value.coverageComparison.toLowerCase()) + " · " + toDisplayString(info.value.revision.slice(0, 8)), 1), createElementVNode("div", _hoisted_11, [
						cacheDetail.value ? (openBlock(), createElementBlock("div", _hoisted_12, toDisplayString(cacheDetail.value), 1)) : createCommentVNode("v-if", true),
						createElementVNode("div", null, [_cache[29] || (_cache[29] = createTextVNode("Revision ", -1)), createElementVNode("code", null, toDisplayString(info.value.revision), 1)]),
						createElementVNode("div", null, [_cache[30] || (_cache[30] = createTextVNode("Policy ", -1)), createElementVNode("code", null, toDisplayString(info.value.policyFingerprint), 1)]),
						(openBlock(true), createElementBlock(Fragment, null, renderList(catalogs.value, (c) => {
							return openBlock(), createElementBlock("div", { key: c.id }, [createElementVNode("strong", null, toDisplayString(c.id), 1), createTextVNode(" · " + toDisplayString(c.edition) + " · " + toDisplayString(c.version), 1)]);
						}), 128))
					])])) : createCommentVNode("v-if", true)
				]),
				info.value ? (openBlock(), createElementBlock(Fragment, { key: 0 }, [createElementVNode("div", _hoisted_13, [(openBlock(), createElementBlock(Fragment, null, renderList(tabs, (text, id) => {
					return createElementVNode("button", {
						type: "button",
						key: id,
						"aria-pressed": tab.value === id,
						disabled: id === "support" && (!shared.value || catalogs.value.length < 2),
						onClick: ($event) => changeTab(id)
					}, toDisplayString(text), 9, _hoisted_14);
				}), 64))]), !aggregate.value ? (openBlock(), createElementBlock("div", _hoisted_15, [createElementVNode("label", null, [createElementVNode("span", _hoisted_16, [createTextVNode(toDisplayString(tab.value === "peers" ? "Classification" : "Offered catalog") + " ", 1), selectedCache.value ? (openBlock(), createElementBlock("span", {
					key: 0,
					class: "pair-status",
					role: "status",
					title: selectedCache.value.detail
				}, [selectedCache.value.ready ? (openBlock(), createElementBlock("svg", _hoisted_18, [..._cache[31] || (_cache[31] = [createElementVNode("path", {
					d: "M2.5 8.5 6 12 13.5 4",
					fill: "none",
					stroke: "currentColor",
					"stroke-width": "2",
					"stroke-linecap": "round",
					"stroke-linejoin": "round"
				}, null, -1)])])) : createCommentVNode("v-if", true), createTextVNode(" " + toDisplayString(selectedCache.value.text), 1)], 8, _hoisted_17)) : createCommentVNode("v-if", true)]), createElementVNode("select", {
					"aria-label": tab.value === "peers" ? "Classification" : "Offered catalog",
					value: sourceId.value,
					onChange: _cache[1] || (_cache[1] = ($event) => changeCatalog("source", $event.target.value))
				}, [(openBlock(true), createElementBlock(Fragment, null, renderList(catalogs.value, (c) => {
					return openBlock(), createElementBlock("option", {
						key: c.id,
						value: c.id
					}, toDisplayString(optionLabel(c, true)), 9, _hoisted_20);
				}), 128))], 40, _hoisted_19)]), tab.value !== "peers" ? (openBlock(), createElementBlock(Fragment, { key: 0 }, [createElementVNode("button", {
					type: "button",
					onClick: swap,
					class: "swap",
					disabled: same.value,
					"aria-label": "Reverse direction",
					title: "Reverse direction"
				}, "⇄", 8, _hoisted_21), createElementVNode("label", null, [_cache[32] || (_cache[32] = createTextVNode("Requested catalog ", -1)), createElementVNode("select", {
					value: targetId.value,
					onChange: _cache[2] || (_cache[2] = ($event) => changeCatalog("target", $event.target.value))
				}, [(openBlock(true), createElementBlock(Fragment, null, renderList(catalogs.value, (c) => {
					return openBlock(), createElementBlock("option", {
						key: c.id,
						value: c.id
					}, toDisplayString(optionLabel(c, false)), 9, _hoisted_23);
				}), 128))], 40, _hoisted_22)])], 64)) : createCommentVNode("v-if", true)])) : createCommentVNode("v-if", true)], 64)) : createCommentVNode("v-if", true),
				busy.value ? (openBlock(), createElementBlock("div", _hoisted_24, [createElementVNode("p", _hoisted_25, toDisplayString(busy.value), 1), progress.value ? (openBlock(), createElementBlock("progress", {
					key: 0,
					"aria-label": "Class pairs compared",
					max: progress.value.total,
					value: progress.value.done
				}, null, 8, _hoisted_26)) : (openBlock(), createElementBlock("progress", {
					key: 1,
					"aria-label": busy.value
				}, null, 8, _hoisted_27))])) : problem.value ? (openBlock(), createElementBlock("p", _hoisted_28, [createTextVNode(toDisplayString(problem.value) + " ", 1), createElementVNode("button", {
					type: "button",
					onClick: refresh
				}, "Retry")])) : tab.value === "support" && coverage.value ? (openBlock(), createElementBlock(Fragment, { key: 3 }, [
					createElementVNode("div", _hoisted_29, [
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(coverage.value.covered) + " / " + toDisplayString(coverage.value.total), 1), _cache[33] || (_cache[33] = createTextVNode("Source classes covered", -1))]),
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(coverage.value.served) + " / " + toDisplayString(coverage.value.rows.length), 1), _cache[34] || (_cache[34] = createTextVNode("Dependencies served", -1))]),
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(coverage.value.multiple), 1), _cache[35] || (_cache[35] = createTextVNode("Served by multiple catalogs", -1))]),
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(coverage.value.admissions.toLocaleString()), 1), _cache[36] || (_cache[36] = createTextVNode("Directed matches", -1))])
					]),
					_cache[41] || (_cache[41] = createElementVNode("p", { class: "explain" }, "Each count shows how many source classes satisfy a shared request. Select a count to inspect those classes, or a catalog heading to check its coverage.", -1)),
					createElementVNode("div", _hoisted_30, [
						withDirectives(createElementVNode("input", {
							type: "search",
							"onUpdate:modelValue": _cache[3] || (_cache[3] = ($event) => query.value = $event),
							placeholder: "Find a dependency",
							"aria-label": "Find a dependency"
						}, null, 512), [[vModelText, query.value]]),
						withDirectives(createElementVNode("select", {
							"onUpdate:modelValue": _cache[4] || (_cache[4] = ($event) => filter.value = $event),
							"aria-label": "Filter support"
						}, [..._cache[37] || (_cache[37] = [
							createElementVNode("option", { value: "all" }, "All dependencies", -1),
							createElementVNode("option", { value: "multiple" }, "Multiple catalogs", -1),
							createElementVNode("option", { value: "single" }, "One catalog only", -1),
							createElementVNode("option", { value: "none" }, "Unserved only", -1)
						])], 512), [[vModelSelect, filter.value]]),
						createElementVNode("span", _hoisted_31, toDisplayString(supportRows.value.length) + " of " + toDisplayString(coverage.value.rows.length) + " dependencies", 1)
					]),
					supportRows.value.length ? (openBlock(), createElementBlock("div", _hoisted_32, [createElementVNode("table", _hoisted_33, [createElementVNode("thead", null, [createElementVNode("tr", null, [
						_cache[38] || (_cache[38] = createElementVNode("th", { scope: "col" }, "Shared request", -1)),
						_cache[39] || (_cache[39] = createElementVNode("th", { scope: "col" }, "Catalogs", -1)),
						(openBlock(true), createElementBlock(Fragment, null, renderList(coverage.value.columns, (c) => {
							return openBlock(), createElementBlock("th", {
								scope: "col",
								key: c.catalog.id
							}, [createElementVNode("button", {
								type: "button",
								onClick: ($event) => openPair(c.catalog, shared.value)
							}, [createTextVNode(toDisplayString(title(c.catalog)), 1), createElementVNode("small", null, toDisplayString(c.covered) + " / " + toDisplayString(c.catalog.entries.length) + " covered", 1)], 8, _hoisted_34)]);
						}), 128))
					])]), createElementVNode("tbody", null, [(openBlock(true), createElementBlock(Fragment, null, renderList(supportRows.value, (row) => {
						return openBlock(), createElementBlock("tr", { key: row.entry.code }, [
							createElementVNode("th", {
								scope: "row",
								title: row.entry.meaning
							}, [createTextVNode(toDisplayString(row.entry.label), 1), row.entry.alias !== row.entry.label ? (openBlock(), createElementBlock("small", _hoisted_36, toDisplayString(row.entry.alias), 1)) : createCommentVNode("v-if", true)], 8, _hoisted_35),
							createElementVNode("td", { class: normalizeClass(!row.sources ? "no" : "") }, toDisplayString(row.sources) + " / " + toDisplayString(coverage.value.columns.length), 3),
							(openBlock(true), createElementBlock(Fragment, null, renderList(coverage.value.columns, (c, i) => {
								return openBlock(), createElementBlock("td", { key: c.catalog.id }, [createElementVNode("button", {
									type: "button",
									class: normalizeClass(row.counts[i] ? "yes" : ""),
									onClick: ($event) => openPair(c.catalog, shared.value, row.entry.code),
									"aria-label": title(c.catalog) + " → " + row.entry.label + " · " + row.counts[i] + " matches"
								}, toDisplayString(row.counts[i]), 11, _hoisted_37)]);
							}), 128))
						]);
					}), 128))])])])) : (openBlock(), createElementBlock("p", _hoisted_38, [_cache[40] || (_cache[40] = createTextVNode("No dependencies fit these filters. ", -1)), createElementVNode("button", {
						type: "button",
						class: "link",
						onClick: resetFilter
					}, "Show all")]))
				], 64)) : createCommentVNode("v-if", true),
				all.value || building.value ? (openBlock(), createElementBlock(Fragment, { key: 4 }, [
					all.value ? (openBlock(), createElementBlock("div", _hoisted_39, [
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(all.value.cells.size) + " / " + toDisplayString(catalogs.value.length ** 2), 1), _cache[42] || (_cache[42] = createTextVNode("Directions measured", -1))]),
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(all.value.evaluated.toLocaleString()), 1), _cache[43] || (_cache[43] = createTextVNode("Decisions", -1))]),
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(all.value.diagonal) + " / " + toDisplayString(catalogs.value.reduce((n, c) => n + c.entries.length, 0)), 1), _cache[44] || (_cache[44] = createTextVNode("Zero self-distances", -1))]),
						createElementVNode("div", { class: normalizeClass(all.value.issues ? "no" : "yes") }, [createElementVNode("b", null, toDisplayString(all.value.issues), 1), createTextVNode(toDisplayString(eco.value ? "Membership failures" : "Failed checks"), 1)], 2)
					])) : createCommentVNode("v-if", true),
					basis.value === "accepted" || building.value ? (openBlock(), createElementBlock("div", _hoisted_40, [basis.value === "accepted" ? (openBlock(), createElementBlock("div", _hoisted_41, [createElementVNode("button", {
						type: "button",
						"aria-pressed": !cacheView.value,
						onClick: _cache[5] || (_cache[5] = ($event) => cacheView.value = false)
					}, "Results", 8, _hoisted_42), createElementVNode("button", {
						type: "button",
						"aria-pressed": cacheView.value,
						onClick: _cache[6] || (_cache[6] = ($event) => cacheView.value = true)
					}, "Cache readiness", 8, _hoisted_43)])) : createCommentVNode("v-if", true), building.value && !cacheView.value ? (openBlock(), createElementBlock("p", _hoisted_44, [
						createElementVNode("strong", null, toDisplayString(unref(interim).size) + " of " + toDisplayString(catalogs.value.length ** 2) + " directions measured.", 1),
						basis.value === "accepted" ? (openBlock(), createElementBlock(Fragment, { key: 0 }, [createTextVNode(" Other cells show cache readiness.")], 64)) : createCommentVNode("v-if", true),
						catalogs.value.length > 2 ? (openBlock(), createElementBlock("span", _hoisted_45, " Scroll sideways for more catalogs.")) : createCommentVNode("v-if", true)
					])) : cacheView.value ? (openBlock(), createElementBlock("p", _hoisted_46, [catalogs.value.length > 2 ? (openBlock(), createElementBlock("span", _hoisted_47, "Scroll sideways for more catalogs. ")) : createCommentVNode("v-if", true), _cache[45] || (_cache[45] = createTextVNode(" Select a cell to open that comparison. The diagonal opens Self-consistency. ", -1))])) : createCommentVNode("v-if", true)])) : createCommentVNode("v-if", true),
					all.value && !cacheView.value ? (openBlock(), createElementBlock("p", _hoisted_48, "Read each row from offered to requested. Each cell counts offered classes with at least one match. The diagonal checks each catalog against itself.")) : createCommentVNode("v-if", true),
					all.value && !cacheView.value && eco.value ? (openBlock(), createElementBlock("p", _hoisted_49, "Shared requests show interoperability even when neither inventory can assign the other’s native codes. Select a diagonal cell to review unresolved directions and evidence overlaps.")) : createCommentVNode("v-if", true),
					createElementVNode("div", { class: normalizeClass(["scroll", { "cache-scroll": cacheView.value || building.value }]) }, [createElementVNode("table", {
						class: normalizeClass(["matrix summary", {
							readiness: cacheView.value,
							building: building.value && !cacheView.value
						}]),
						style: normalizeStyle({ "--columns": catalogs.value.length + 1 }),
						"aria-label": cacheView.value ? "Catalog pair cache readiness" : "Catalog comparison results"
					}, [createElementVNode("thead", null, [createElementVNode("tr", null, [_cache[46] || (_cache[46] = createElementVNode("th", { scope: "col" }, "Offered\xA0↓ \xA0 Requested\xA0→", -1)), (openBlock(true), createElementBlock(Fragment, null, renderList(catalogs.value, (c) => {
						return openBlock(), createElementBlock("th", {
							scope: "col",
							key: c.id,
							title: c.title
						}, toDisplayString(title(c)), 9, _hoisted_51);
					}), 128))])]), createElementVNode("tbody", null, [(openBlock(true), createElementBlock(Fragment, null, renderList(grid.value, ({ a, items }) => {
						return openBlock(), createElementBlock("tr", { key: a.id }, [createElementVNode("th", {
							scope: "row",
							title: a.title
						}, toDisplayString(title(a)), 9, _hoisted_52), (openBlock(true), createElementBlock(Fragment, null, renderList(items, ({ b, s, pending, status, appearance, sharedRequests }) => {
							return openBlock(), createElementBlock("td", { key: b.id }, [pending || s ? (openBlock(), createElementBlock("button", {
								key: 0,
								type: "button",
								onClick: ($event) => openPair(a, b),
								class: normalizeClass(appearance),
								title: pending ? status?.detail : a.title + " → " + b.title
							}, [createElementVNode("span", _hoisted_54, toDisplayString(title(a)) + " to " + toDisplayString(title(b)) + " · ", 1), pending ? (openBlock(), createElementBlock(Fragment, { key: 0 }, [createElementVNode("span", _hoisted_55, toDisplayString(status?.text ?? (basis.value === "accepted" ? "Cache unknown" : "Waiting for results")), 1), status?.pages ? (openBlock(), createElementBlock("progress", {
								key: 0,
								"aria-hidden": "true",
								value: status.pages.completed,
								max: status.pages.total
							}, null, 8, _hoisted_56)) : createCommentVNode("v-if", true)], 64)) : (openBlock(), createElementBlock(Fragment, { key: 1 }, [
								a === b ? (openBlock(), createElementBlock("strong", _hoisted_57, toDisplayString(s.failures ? s.failures + " failed" : s.overlaps ? "Review evidence" : "Passed"), 1)) : (openBlock(), createElementBlock(Fragment, { key: 1 }, [createElementVNode("strong", null, toDisplayString(s.covered) + " / " + toDisplayString(a.entries.length), 1), s.evidenceMatches != null ? (openBlock(), createElementBlock("span", _hoisted_58, toDisplayString(s.evidenceMatches) + " evidence " + toDisplayString(s.evidenceMatches === 1 ? "match" : "matches"), 1)) : (openBlock(), createElementBlock("span", _hoisted_59, toDisplayString(s.matches) + " " + toDisplayString(s.matches === 1 ? "match" : "matches"), 1))], 64)),
								s.unresolved != null ? (openBlock(), createElementBlock("span", _hoisted_60, toDisplayString(s.unresolved.toLocaleString()) + " unresolved", 1)) : createCommentVNode("v-if", true),
								s.overlaps != null ? (openBlock(), createElementBlock("span", {
									key: 3,
									class: normalizeClass(s.overlaps ? "no" : "")
								}, toDisplayString(s.overlaps) + " " + toDisplayString(s.overlaps === 1 ? "containment" : "containments"), 3)) : createCommentVNode("v-if", true),
								sharedRequests != null ? (openBlock(), createElementBlock("span", _hoisted_61, toDisplayString(sharedRequests) + " shared " + toDisplayString(sharedRequests === 1 ? "request" : "requests"), 1)) : createCommentVNode("v-if", true),
								s.missing ? (openBlock(), createElementBlock("span", _hoisted_62, toDisplayString(s.missing) + " missing " + toDisplayString(s.missing === 1 ? "ancestor" : "ancestors"), 1)) : createCommentVNode("v-if", true),
								s.changes ? (openBlock(), createElementBlock("span", _hoisted_63, toDisplayString(s.changes) + " changed", 1)) : createCommentVNode("v-if", true),
								!eco.value && s.changes === null ? (openBlock(), createElementBlock("span", _hoisted_64, "No baseline")) : createCommentVNode("v-if", true)
							], 64))], 10, _hoisted_53)) : (openBlock(), createElementBlock("span", _hoisted_65, "Unmeasured"))]);
						}), 128))]);
					}), 128))])], 14, _hoisted_50)], 2),
					all.value && !cacheView.value && !archived.value && !eco.value ? (openBlock(), createElementBlock("p", _hoisted_66, toDisplayString(all.value.changed) + " changed cells across " + toDisplayString(all.value.compared) + " directions with a frozen baseline. Select a cell to explore its classes or failed checks.", 1)) : createCommentVNode("v-if", true)
				], 64)) : info.value && !data.value && !busy.value && !problem.value && !coverage.value ? (openBlock(), createElementBlock("p", _hoisted_67, [createTextVNode(toDisplayString(archived.value ? "This pair was never measured in the frozen reference." : "No shared comparison is available for this selection.") + " ", 1), binding.value ? (openBlock(), createElementBlock("button", {
					key: 0,
					type: "button",
					onClick: _cache[7] || (_cache[7] = ($event) => basis.value = "bundled")
				}, "Evaluate bundled rules")) : createCommentVNode("v-if", true)])) : createCommentVNode("v-if", true),
				data.value ? (openBlock(), createElementBlock(Fragment, { key: 6 }, [
					tab.value === "peers" ? (openBlock(), createElementBlock("div", _hoisted_68, [
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(results.value.diagonal) + " / " + toDisplayString(source.value.entries.length), 1), _cache[47] || (_cache[47] = createTextVNode("Zero self-distances", -1))]),
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(results.value.hierarchy ? results.value.strict : results.value.admitted), 1), createTextVNode(toDisplayString(results.value.hierarchy ? "Strict inclusions" : "Admitted peers"), 1)]),
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(results.value.unresolved.toLocaleString()), 1), _cache[48] || (_cache[48] = createTextVNode("Unresolved directions", -1))]),
						createElementVNode("div", { class: normalizeClass(results.value.failures.length ? "no" : "yes") }, [createElementVNode("b", null, toDisplayString(results.value.failures.length), 1), createTextVNode(toDisplayString(native.value ? "Membership failures" : "Failed checks"), 1)], 2)
					])) : createCommentVNode("v-if", true),
					data.value.evidence && (tab.value === "atlas" || tab.value === "matrix") ? (openBlock(), createElementBlock("div", _hoisted_69, [createElementVNode("button", {
						type: "button",
						"aria-pressed": !evidenceView.value,
						onClick: _cache[8] || (_cache[8] = ($event) => viewEvidence(false))
					}, "Class membership", 8, _hoisted_70), createElementVNode("button", {
						type: "button",
						"aria-pressed": evidenceView.value,
						onClick: _cache[9] || (_cache[9] = ($event) => viewEvidence(true))
					}, "Rule evidence", 8, _hoisted_71)])) : createCommentVNode("v-if", true),
					tab.value === "atlas" || tab.value === "matrix" ? (openBlock(), createElementBlock("div", _hoisted_72, [
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(displayed.value.covered) + " / " + toDisplayString(source.value.entries.length), 1), _cache[49] || (_cache[49] = createTextVNode("Offered classes covered", -1))]),
						createElementVNode("div", { class: normalizeClass(displayed.value.covered === source.value.entries.length ? "yes" : target.value.kind === "native" ? "maybe" : "no") }, [createElementVNode("b", null, toDisplayString(source.value.entries.length - displayed.value.covered), 1), _cache[50] || (_cache[50] = createTextVNode("Uncovered classes", -1))], 2),
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(displayed.value.served.size) + " / " + toDisplayString(target.value.entries.length), 1), _cache[51] || (_cache[51] = createTextVNode("Requested classes served", -1))]),
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(displayed.value.rows.reduce((sum, r) => sum + r.matches.length, 0).toLocaleString()), 1), createTextVNode(toDisplayString(evidenceView.value ? "Evidence matches" : "Directed matches"), 1)])
					])) : createCommentVNode("v-if", true),
					evidenceView.value ? (openBlock(), createElementBlock("p", _hoisted_73, "These counts measure whether the offered findings satisfy the modeled diagnosis. A match here cannot establish native membership. Select a decision to compare both.")) : createCommentVNode("v-if", true),
					same.value && tab.value === "atlas" ? (openBlock(), createElementBlock("p", _hoisted_74, [_cache[52] || (_cache[52] = createTextVNode("Each class can satisfy itself. ", -1)), createElementVNode("button", {
						type: "button",
						class: "link",
						onClick: _cache[10] || (_cache[10] = ($event) => changeTab("peers"))
					}, "Check self-distances and peers")])) : createCommentVNode("v-if", true),
					!same.value && !evidenceView.value && target.value.kind === "native" && tab.value !== "changes" ? (openBlock(), createElementBlock("p", _hoisted_75, [_cache[53] || (_cache[53] = createTextVNode("A native code requires its own identity or declared lineage. Shared findings alone leave membership unresolved. ", -1)), shared.value ? (openBlock(), createElementBlock("button", {
						key: 0,
						type: "button",
						class: "link",
						onClick: _cache[11] || (_cache[11] = ($event) => changeTab("support"))
					}, "Compare shared requests")) : createCommentVNode("v-if", true)])) : createCommentVNode("v-if", true),
					results.value.closure.length ? (openBlock(), createElementBlock("p", _hoisted_76, [createTextVNode(toDisplayString(results.value.closure.length) + " missing ancestor matches ", 1), (openBlock(true), createElementBlock(Fragment, null, renderList(results.value.closure, (item) => {
						return openBlock(), createElementBlock("button", {
							type: "button",
							class: "link",
							key: item.a + " " + item.b,
							onClick: ($event) => inspect(item.a, item.b)
						}, toDisplayString(item.a) + " → " + toDisplayString(item.b), 9, _hoisted_77);
					}), 128))])) : createCommentVNode("v-if", true),
					tab.value === "peers" && native.value ? (openBlock(), createElementBlock("p", _hoisted_78, toDisplayString(results.value.contradictions) + " directions have an explicit contradiction. " + toDisplayString(results.value.overlaps.length) + " unrelated directions meet the other class’s entire modeled diagnosis. Unresolved membership prevents substitution and leaves disjointness open. Use the filter to inspect these directions. ", 1)) : tab.value === "peers" ? (openBlock(), createElementBlock("p", _hoisted_79, toDisplayString(results.value.hierarchy ? "Each class must match itself at zero and admit every declared ancestor at positive distance. Other admissions fail. Unresolved unrelated pairs are allowed." : "Each class must match itself at zero. Every other direction must be refused. Both admissions and unresolved peers count as failures.") + " " + toDisplayString(results.value.contradictions) + " contradictions among different classes. ", 1)) : createCommentVNode("v-if", true),
					tab.value === "changes" ? (openBlock(), createElementBlock("div", _hoisted_80, [
						createElementVNode("div", _hoisted_81, [
							createElementVNode("strong", null, toDisplayString(pinActive.value ? "Pinned comparison" : eco.value ? "Compare revisions" : "Frozen Stage 6 + NLCD"), 1),
							!archived.value ? (openBlock(), createElementBlock("button", {
								key: 0,
								type: "button",
								onClick: pin
							}, toDisplayString(pinned.value ? "Replace pin" : "Pin current pair"), 1)) : createCommentVNode("v-if", true),
							pinned.value ? (openBlock(), createElementBlock("button", {
								key: 1,
								type: "button",
								onClick: _cache[12] || (_cache[12] = ($event) => pinned.value = null)
							}, "Clear pin")) : createCommentVNode("v-if", true)
						]),
						pinned.value ? (openBlock(), createElementBlock("p", _hoisted_82, [!pinActive.value ? (openBlock(), createElementBlock("span", _hoisted_83, "Pin for another pair · ")) : createCommentVNode("v-if", true), createTextVNode(toDisplayString(pinned.value.matrix.source.title) + " → " + toDisplayString(pinned.value.matrix.target.title) + " · " + toDisplayString(pinned.value.mode) + " · " + toDisplayString(pinned.value.revision.slice(0, 12)) + " · " + toDisplayString(pinned.value.policy === info.value.policyFingerprint ? "Same policy" : "Different policy fingerprint"), 1)])) : createCommentVNode("v-if", true),
						archived.value && !pinActive.value ? (openBlock(), createElementBlock("p", _hoisted_84, "Select a current rule source to compare it with this reference.")) : !before.value ? (openBlock(), createElementBlock("p", _hoisted_85, "No historical comparison for this pair. Pin a measurement to compare across refreshes while this page stays open.")) : (openBlock(), createElementBlock("p", _hoisted_86, toDisplayString(changes.value.length) + " changed " + toDisplayString(native.value ? "decisions" : "cells") + ". Comparisons align by catalog ID and code. Rule, worldview or policy changes can all affect decisions.", 1))
					])) : createCommentVNode("v-if", true),
					tab.value !== "changes" || before.value && (!archived.value || pinActive.value) ? (openBlock(), createElementBlock("div", _hoisted_87, [
						tab.value === "atlas" ? (openBlock(), createElementBlock("div", _hoisted_88, [createElementVNode("button", {
							type: "button",
							"aria-pressed": !byTarget.value,
							onClick: _cache[13] || (_cache[13] = ($event) => viewTargets(false))
						}, "Offered", 8, _hoisted_89), createElementVNode("button", {
							type: "button",
							"aria-pressed": byTarget.value,
							onClick: _cache[14] || (_cache[14] = ($event) => viewTargets(true))
						}, "Requested", 8, _hoisted_90)])) : createCommentVNode("v-if", true),
						withDirectives(createElementVNode("input", {
							type: "search",
							"onUpdate:modelValue": _cache[15] || (_cache[15] = ($event) => query.value = $event),
							placeholder: tab.value === "matrix" ? "Find an offered class" : "Find a class or code",
							"aria-label": "Filter classes"
						}, null, 8, _hoisted_91), [[vModelText, query.value]]),
						tab.value === "matrix" ? withDirectives((openBlock(), createElementBlock("input", {
							key: 1,
							type: "search",
							"onUpdate:modelValue": _cache[16] || (_cache[16] = ($event) => columnQuery.value = $event),
							placeholder: "Find a requested class",
							"aria-label": "Filter requested classes"
						}, null, 512)), [[vModelText, columnQuery.value]]) : createCommentVNode("v-if", true),
						tab.value === "atlas" ? withDirectives((openBlock(), createElementBlock("select", {
							key: 2,
							"onUpdate:modelValue": _cache[17] || (_cache[17] = ($event) => filter.value = $event),
							"aria-label": "Filter coverage"
						}, [
							_cache[54] || (_cache[54] = createElementVNode("option", { value: "all" }, "All classes", -1)),
							createElementVNode("option", _hoisted_92, toDisplayString(byTarget.value ? "Unserved only" : "Uncovered only"), 1),
							_cache[55] || (_cache[55] = createElementVNode("option", { value: "matches" }, "With matches", -1))
						], 512)), [[vModelSelect, filter.value]]) : tab.value === "peers" && native.value ? withDirectives((openBlock(), createElementBlock("select", {
							key: 3,
							"onUpdate:modelValue": _cache[18] || (_cache[18] = ($event) => filter.value = $event),
							"aria-label": "Filter native findings"
						}, [
							createElementVNode("option", _hoisted_93, "Membership failures (" + toDisplayString(results.value.failures.length) + ")", 1),
							createElementVNode("option", _hoisted_94, "Evidence containments (" + toDisplayString(results.value.overlaps.length) + ")", 1),
							createElementVNode("option", _hoisted_95, "Unresolved memberships (" + toDisplayString(results.value.unresolvedPeers.length.toLocaleString()) + ")", 1),
							createElementVNode("option", _hoisted_96, "Contradictions (" + toDisplayString(results.value.conflicts.length) + ")", 1),
							reviewed.value.length ? (openBlock(), createElementBlock("option", _hoisted_97, "Stage 11 review (" + toDisplayString(reviewed.value.length) + ")", 1)) : createCommentVNode("v-if", true),
							reviewed.value.length ? (openBlock(), createElementBlock("option", _hoisted_98, "Still unresolved in review (" + toDisplayString(nativeGroups.value.pendingReview.length) + ")", 1)) : createCommentVNode("v-if", true)
						], 512)), [[vModelSelect, filter.value]]) : tab.value === "peers" ? withDirectives((openBlock(), createElementBlock("select", {
							key: 4,
							"onUpdate:modelValue": _cache[19] || (_cache[19] = ($event) => filter.value = $event),
							"aria-label": "Filter failed checks"
						}, [_cache[56] || (_cache[56] = createElementVNode("option", { value: "all" }, "All failed checks", -1)), (openBlock(true), createElementBlock(Fragment, null, renderList(peerKinds.value, (kind) => {
							return openBlock(), createElementBlock("option", { key: kind }, toDisplayString(kind), 1);
						}), 128))], 512)), [[vModelSelect, filter.value]]) : tab.value === "changes" ? withDirectives((openBlock(), createElementBlock("select", {
							key: 5,
							"onUpdate:modelValue": _cache[20] || (_cache[20] = ($event) => filter.value = $event),
							"aria-label": "Filter changes"
						}, [_cache[57] || (_cache[57] = createElementVNode("option", { value: "all" }, "All changes", -1)), (openBlock(true), createElementBlock(Fragment, null, renderList(new Set(changes.value.map((c) => c.change)), (kind) => {
							return openBlock(), createElementBlock("option", { key: kind }, toDisplayString(kind), 1);
						}), 128))], 512)), [[vModelSelect, filter.value]]) : createCommentVNode("v-if", true),
						tab.value === "atlas" ? (openBlock(), createElementBlock("span", _hoisted_99, toDisplayString(visibleRows.value.length) + " of " + toDisplayString(shown.value.entries.length) + " classes", 1)) : createCommentVNode("v-if", true)
					])) : createCommentVNode("v-if", true),
					tab.value === "atlas" ? (openBlock(), createElementBlock(Fragment, { key: 11 }, [selected.value ? (openBlock(), createElementBlock("div", {
						key: 0,
						class: normalizeClass(["workspace", { habitats: eco.value }])
					}, [eco.value ? (openBlock(), createElementBlock("div", _hoisted_100, [(openBlock(true), createElementBlock(Fragment, null, renderList(visibleRows.value, (r) => {
						return openBlock(), createElementBlock("button", {
							type: "button",
							key: r.entry.code,
							"aria-pressed": selected.value === r,
							onClick: ($event) => active.value = r.entry.code
						}, [
							shown.value.kind !== "shared" ? (openBlock(), createElementBlock("code", _hoisted_102, toDisplayString(r.entry.code), 1)) : createCommentVNode("v-if", true),
							createElementVNode("span", null, toDisplayString(r.entry.label), 1),
							createElementVNode("span", { class: normalizeClass(["badge", r.matches.length ? "yes" : target.value.kind === "native" ? "maybe" : "no"]) }, [createTextVNode(toDisplayString(r.matches.length) + " ", 1), _cache[58] || (_cache[58] = createElementVNode("span", { class: "sr" }, "matches", -1))], 2)
						], 8, _hoisted_101);
					}), 128))])) : (openBlock(), createElementBlock("div", _hoisted_103, [(openBlock(true), createElementBlock(Fragment, null, renderList(visibleRows.value, (r) => {
						return openBlock(), createElementBlock("button", {
							type: "button",
							key: r.entry.code,
							class: normalizeClass(["tile", { gap: !r.matches.length }]),
							"aria-pressed": selected.value === r,
							onClick: ($event) => active.value = r.entry.code
						}, [
							createElementVNode("span", _hoisted_105, [createElementVNode("code", { title: r.entry.code }, toDisplayString(r.entry.code), 9, _hoisted_106), createElementVNode("span", { class: normalizeClass(["badge", r.matches.length ? "yes" : "no"]) }, [createTextVNode(toDisplayString(r.matches.length || "Gap"), 1), r.matches.length ? (openBlock(), createElementBlock("span", _hoisted_107, toDisplayString(r.matches.length === 1 ? " match" : " matches"), 1)) : createCommentVNode("v-if", true)], 2)]),
							createCommentVNode(" Only locally drawn SVG from a fixed scene palette. No catalog markup or labels. "),
							createElementVNode("span", {
								class: "art",
								innerHTML: unref(terrain)(shown.value.id, r.entry.code)
							}, null, 8, _hoisted_108),
							createElementVNode("strong", null, toDisplayString(r.entry.label), 1)
						], 10, _hoisted_104);
					}), 128))])), createElementVNode("aside", null, [
						createElementVNode("div", _hoisted_109, [createElementVNode("code", null, toDisplayString(selected.value.entry.code), 1), createElementVNode("span", { class: normalizeClass(["badge", selected.value.matches.length ? "yes" : "no"]) }, toDisplayString(selected.value.matches.length ? selected.value.matches.length + (selected.value.matches.length === 1 ? " match" : " matches") : byTarget.value ? "Unserved" : "Uncovered"), 3)]),
						createElementVNode("h3", null, toDisplayString(selected.value.entry.label), 1),
						!archived.value ? (openBlock(), createElementBlock("button", {
							key: 0,
							type: "button",
							class: "edit-rule",
							onClick: _cache[21] || (_cache[21] = ($event) => editRule(shown.value, selected.value.entry.code))
						}, "Edit & test rule")) : createCommentVNode("v-if", true),
						eco.value && selected.value.entry.alias !== selected.value.entry.code ? (openBlock(), createElementBlock("code", _hoisted_110, toDisplayString(selected.value.entry.alias), 1)) : createCommentVNode("v-if", true),
						selected.value.entry.meaning ? (openBlock(), createElementBlock("p", _hoisted_111, toDisplayString(selected.value.entry.meaning), 1)) : createCommentVNode("v-if", true),
						selected.value.entry.parents.length ? (openBlock(), createElementBlock("p", _hoisted_112, [_cache[59] || (_cache[59] = createTextVNode("Parents ", -1)), (openBlock(true), createElementBlock(Fragment, null, renderList(selected.value.entry.parents, (p) => {
							return openBlock(), createElementBlock("button", {
								type: "button",
								key: p,
								class: "link",
								onClick: ($event) => focusEntry(p)
							}, toDisplayString(name(shown.value, p)), 9, _hoisted_113);
						}), 128))])) : createCommentVNode("v-if", true),
						!selected.value.matches.length ? (openBlock(), createElementBlock("p", _hoisted_114, "No " + toDisplayString(byTarget.value ? "offered class satisfies this request" : "request is satisfied by this class") + ". Inspect the decisions below.", 1)) : createCommentVNode("v-if", true),
						createElementVNode("h4", null, toDisplayString(byTarget.value ? "Offered classes" : "Requested classes"), 1),
						createElementVNode("div", _hoisted_115, [(openBlock(true), createElementBlock(Fragment, null, renderList(decisions.value, (d) => {
							return openBlock(), createElementBlock("button", {
								type: "button",
								key: d.e.code,
								onClick: ($event) => inspect(d.a, d.b)
							}, [createElementVNode("span", null, [
								eco.value && counterparts.value.kind === "native" ? (openBlock(), createElementBlock("code", _hoisted_117, toDisplayString(d.e.code) + " · ", 1)) : createCommentVNode("v-if", true),
								createTextVNode(toDisplayString(d.e.label) + " ", 1),
								d.parent ? (openBlock(), createElementBlock("small", _hoisted_118, "Ancestor")) : createCommentVNode("v-if", true)
							]), createElementVNode("span", { class: normalizeClass(["badge", unref(tone)(d.token)]) }, toDisplayString(unref(score)(d.token)), 3)], 8, _hoisted_116);
						}), 128))])
					])], 2)) : (openBlock(), createElementBlock("p", _hoisted_119, [_cache[60] || (_cache[60] = createTextVNode("No classes fit these filters. ", -1)), createElementVNode("button", {
						type: "button",
						onClick: resetFilter
					}, "Show all")]))], 64)) : tab.value === "matrix" ? (openBlock(), createElementBlock(Fragment, { key: 12 }, [
						_cache[63] || (_cache[63] = createElementVNode("div", { class: "line legend" }, [
							createElementVNode("span", { class: "yes" }, "Number · distance"),
							createElementVNode("span", { class: "maybe" }, "? · unresolved"),
							createElementVNode("span", null, "D · contradiction"),
							createElementVNode("span", null, "X · No match"),
							createElementVNode("span", null, "I · incompatible")
						], -1)),
						matrixRows.value.length > rowLimit || matrixColumns.value.length > columnLimit ? (openBlock(), createElementBlock("div", _hoisted_120, [
							createElementVNode("span", null, "Rows " + toDisplayString(matrixRows.value.length ? page.value * rowLimit + 1 : 0) + "–" + toDisplayString(Math.min((page.value + 1) * rowLimit, matrixRows.value.length)) + " of " + toDisplayString(matrixRows.value.length), 1),
							createElementVNode("button", {
								type: "button",
								disabled: !page.value,
								onClick: _cache[22] || (_cache[22] = ($event) => page.value--)
							}, "Previous rows", 8, _hoisted_121),
							createElementVNode("button", {
								type: "button",
								disabled: (page.value + 1) * rowLimit >= matrixRows.value.length,
								onClick: _cache[23] || (_cache[23] = ($event) => page.value++)
							}, "Next rows", 8, _hoisted_122),
							createElementVNode("span", null, "Columns " + toDisplayString(matrixColumns.value.length ? columnPage.value * columnLimit + 1 : 0) + "–" + toDisplayString(Math.min((columnPage.value + 1) * columnLimit, matrixColumns.value.length)) + " of " + toDisplayString(matrixColumns.value.length), 1),
							createElementVNode("button", {
								type: "button",
								disabled: !columnPage.value,
								onClick: _cache[24] || (_cache[24] = ($event) => columnPage.value--)
							}, "Previous columns", 8, _hoisted_123),
							createElementVNode("button", {
								type: "button",
								disabled: (columnPage.value + 1) * columnLimit >= matrixColumns.value.length,
								onClick: _cache[25] || (_cache[25] = ($event) => columnPage.value++)
							}, "Next columns", 8, _hoisted_124)
						])) : createCommentVNode("v-if", true),
						!matrixRows.value.length || !matrixColumns.value.length ? (openBlock(), createElementBlock("p", _hoisted_125, [_cache[61] || (_cache[61] = createTextVNode("No classes fit these filters. ", -1)), createElementVNode("button", {
							type: "button",
							class: "link",
							onClick: resetFilter
						}, "Show all")])) : (openBlock(), createElementBlock("div", {
							class: "scroll",
							tabindex: "0",
							key: page.value + "-" + columnPage.value
						}, [createElementVNode("table", _hoisted_126, [createElementVNode("thead", null, [createElementVNode("tr", null, [_cache[62] || (_cache[62] = createElementVNode("th", { scope: "col" }, "Offered ↓ \xA0 Requested →", -1)), (openBlock(true), createElementBlock(Fragment, null, renderList(slice(matrixColumns.value, columnPage.value, columnLimit), (b) => {
							return openBlock(), createElementBlock("th", {
								scope: "col",
								key: b.code,
								title: b.label
							}, toDisplayString(b.code), 9, _hoisted_127);
						}), 128))])]), createElementVNode("tbody", null, [(openBlock(true), createElementBlock(Fragment, null, renderList(slice(matrixRows.value, page.value, rowLimit), (a) => {
							return openBlock(), createElementBlock("tr", { key: a.code }, [createElementVNode("th", _hoisted_128, toDisplayString(a.code) + " · " + toDisplayString(a.label), 1), (openBlock(true), createElementBlock(Fragment, null, renderList(slice(matrixColumns.value, columnPage.value, columnLimit), (b) => {
								return openBlock(), createElementBlock("td", { key: b.code }, [createElementVNode("button", {
									type: "button",
									title: a.label + " → " + b.label + " · " + unref(score)(lookup(a.code, b.code)),
									"aria-label": a.label + " → " + b.label + " · " + unref(score)(lookup(a.code, b.code)),
									class: normalizeClass(unref(match)(lookup(a.code, b.code)) ? "yes" : lookup(a.code, b.code) === "?" ? "maybe" : ""),
									onClick: ($event) => inspect(a.code, b.code)
								}, toDisplayString(lookup(a.code, b.code)), 11, _hoisted_129)]);
							}), 128))]);
						}), 128))])])]))
					], 64)) : tab.value === "peers" || before.value && (!archived.value || pinActive.value) ? (openBlock(), createElementBlock(Fragment, { key: 13 }, [!list.value.length ? (openBlock(), createElementBlock("p", _hoisted_130, toDisplayString(filter.value !== "all" || term.value ? "No results fit these filters." : tab.value !== "peers" ? "All recorded cells agree." : native.value ? "All self-distances and source inclusions are correct. No unrelated class was admitted." : "All self-consistency checks passed."), 1)) : (openBlock(), createElementBlock(Fragment, { key: 1 }, [(openBlock(), createElementBlock("div", {
						class: "scroll",
						key: page.value
					}, [createElementVNode("table", _hoisted_131, [createElementVNode("thead", null, [createElementVNode("tr", null, [
						_cache[64] || (_cache[64] = createElementVNode("th", null, "Offered", -1)),
						_cache[65] || (_cache[65] = createElementVNode("th", null, "Requested", -1)),
						createElementVNode("th", null, toDisplayString(tab.value === "peers" ? "Finding" : "Change"), 1),
						_cache[66] || (_cache[66] = createElementVNode("th", null, "Decision", -1))
					])]), createElementVNode("tbody", null, [(openBlock(true), createElementBlock(Fragment, null, renderList(pageItems.value, (item) => {
						return openBlock(), createElementBlock("tr", { key: JSON.stringify([
							item.a,
							item.b,
							item.change
						]) }, [
							createElementVNode("td", null, toDisplayString(item.a) + " · " + toDisplayString(entry(source.value, item.a)?.label ?? name(before.value.source, item.a)), 1),
							createElementVNode("td", null, toDisplayString(item.b) + " · " + toDisplayString(entry(target.value, item.b)?.label ?? name(before.value.target, item.b)), 1),
							createElementVNode("td", null, [createTextVNode(toDisplayString(item.issue ?? item.change) + " ", 1), tab.value === "peers" && data.value.evidence ? (openBlock(), createElementBlock("small", _hoisted_132, "Evidence · " + toDisplayString(unref(score)(data.value.evidence.get(item.a, item.b))), 1)) : createCommentVNode("v-if", true)]),
							createElementVNode("td", null, [item.change ? (openBlock(), createElementBlock("span", _hoisted_133, toDisplayString(unref(score)(item.from)) + " → ", 1)) : createCommentVNode("v-if", true), item.token ?? item.to ? (openBlock(), createElementBlock("button", {
								key: 1,
								type: "button",
								class: "link",
								onClick: ($event) => inspect(item.a, item.b)
							}, toDisplayString(unref(score)(item.token ?? item.to)), 9, _hoisted_134)) : (openBlock(), createElementBlock("span", _hoisted_135, "Removed"))])
						]);
					}), 128))])])])), createElementVNode("div", _hoisted_136, [
						createElementVNode("span", null, toDisplayString(page.value * limit + 1) + "–" + toDisplayString(page.value * limit + pageItems.value.length) + " of " + toDisplayString(list.value.length), 1),
						page.value ? (openBlock(), createElementBlock("button", {
							key: 0,
							type: "button",
							onClick: _cache[26] || (_cache[26] = ($event) => page.value--)
						}, "Previous")) : createCommentVNode("v-if", true),
						(page.value + 1) * limit < list.value.length ? (openBlock(), createElementBlock("button", {
							key: 1,
							type: "button",
							onClick: _cache[27] || (_cache[27] = ($event) => page.value++)
						}, "Next")) : createCommentVNode("v-if", true)
					])], 64))], 64)) : createCommentVNode("v-if", true)
				], 64)) : createCommentVNode("v-if", true),
				createElementVNode("dialog", {
					ref_key: "modal",
					ref: modal,
					"aria-labelledby": "audit-title",
					onCancel: withModifiers(close, ["prevent"]),
					onClick: withModifiers(close, ["self"])
				}, [cell.value ? (openBlock(), createElementBlock("article", _hoisted_137, [
					createElementVNode("div", { class: "line" }, [_cache[67] || (_cache[67] = createElementVNode("h3", { id: "audit-title" }, "Pair evidence", -1)), createElementVNode("button", {
						type: "button",
						autofocus: "",
						onClick: close
					}, "Close")]),
					reviewNote.value ? (openBlock(), createElementBlock("div", _hoisted_138, [
						createElementVNode("strong", null, "Stage 14 review · " + toDisplayString(reviewNote.value.criterion), 1),
						createElementVNode("p", null, toDisplayString(reviewNote.value.reason), 1),
						createElementVNode("small", null, toDisplayString(reviewNote.value.source), 1)
					])) : createCommentVNode("v-if", true),
					createElementVNode("div", _hoisted_139, [(openBlock(true), createElementBlock(Fragment, null, renderList([cell.value.forward, cell.value.reverse], (value, i) => {
						return openBlock(), createElementBlock("section", { key: i }, [
							createElementVNode("h4", null, toDisplayString(i ? "Reverse" : "Offered → requested"), 1),
							createElementVNode("p", null, toDisplayString(i ? name(target.value, cell.value.b) : name(source.value, cell.value.a)) + " → " + toDisplayString(i ? name(source.value, cell.value.a) : name(target.value, cell.value.b)), 1),
							createElementVNode("span", { class: normalizeClass(["badge", unref(tone)(value)]) }, toDisplayString(unref(score)(value)), 3),
							cell.value.evidenceForward ? (openBlock(), createElementBlock("p", _hoisted_140, "Rule evidence · " + toDisplayString(unref(score)(i ? cell.value.evidenceReverse : cell.value.evidenceForward)), 1)) : createCommentVNode("v-if", true),
							detail.value ? (openBlock(), createElementBlock("ul", _hoisted_141, [(openBlock(true), createElementBlock(Fragment, null, renderList(detail.value[i ? "reverse" : "forward"].explanations, (text, j) => {
								return openBlock(), createElementBlock("li", { key: j }, toDisplayString(text), 1);
							}), 128))])) : createCommentVNode("v-if", true),
							detail.value?.[i ? "reverseUnproven" : "forwardUnproven"]?.length ? (openBlock(), createElementBlock(Fragment, { key: 2 }, [_cache[68] || (_cache[68] = createElementVNode("strong", null, "Unproven requirements", -1)), createElementVNode("ul", null, [(openBlock(true), createElementBlock(Fragment, null, renderList(detail.value[i ? "reverseUnproven" : "forwardUnproven"], (text, j) => {
								return openBlock(), createElementBlock("li", { key: j }, toDisplayString(text), 1);
							}), 128))])], 64)) : createCommentVNode("v-if", true)
						]);
					}), 128))]),
					archived.value ? (openBlock(), createElementBlock("p", _hoisted_142, "This reference records outcomes only. Use Bundled review to inspect the current rules and reasoning.")) : detailError.value ? (openBlock(), createElementBlock("p", _hoisted_143, toDisplayString(detailError.value), 1)) : !detail.value ? (openBlock(), createElementBlock("p", _hoisted_144, "Reading rule evidence…")) : (openBlock(), createElementBlock(Fragment, { key: 4 }, [
						native.value && shared.value ? (openBlock(), createElementBlock("div", _hoisted_145, [
							!claims.value ? (openBlock(), createElementBlock("button", {
								key: 0,
								type: "button",
								disabled: !!checkingClaims.value,
								onClick: compareRequests
							}, "Compare shared requests", 8, _hoisted_146)) : createCommentVNode("v-if", true),
							checkingClaims.value ? (openBlock(), createElementBlock("span", _hoisted_147, toDisplayString(checkingClaims.value), 1)) : createCommentVNode("v-if", true),
							claimsError.value ? (openBlock(), createElementBlock("p", _hoisted_148, toDisplayString(claimsError.value), 1)) : createCommentVNode("v-if", true),
							claims.value ? (openBlock(), createElementBlock(Fragment, { key: 3 }, [
								createElementVNode("h4", null, toDisplayString(claims.value.count) + " shared " + toDisplayString(claims.value.count === 1 ? "request" : "requests") + " in common", 1),
								_cache[69] || (_cache[69] = createElementVNode("p", { class: "muted" }, "Most specific requests in each group", -1)),
								(openBlock(true), createElementBlock(Fragment, null, renderList(claims.value.groups, (group, i) => {
									return openBlock(), createElementBlock("p", { key: i }, [createElementVNode("strong", null, toDisplayString(i === 0 ? "Both classes" : i === 1 ? cell.value.a + " only" : cell.value.b + " only"), 1), createTextVNode(" " + toDisplayString(group.map((e) => e.label).join(" · ") || "None"), 1)]);
								}), 128))
							], 64)) : createCommentVNode("v-if", true)
						])) : createCommentVNode("v-if", true),
						createElementVNode("details", null, [createElementVNode("summary", null, toDisplayString(native.value ? "Evidence comparison" : "Exact comparison") + " · " + toDisplayString(detail.value.exact.status), 1), createElementVNode("ul", null, [(openBlock(true), createElementBlock(Fragment, null, renderList(detail.value.exact.explanations, (text, j) => {
							return openBlock(), createElementBlock("li", { key: j }, toDisplayString(text), 1);
						}), 128))])]),
						createElementVNode("div", _hoisted_149, [(openBlock(true), createElementBlock(Fragment, null, renderList([detail.value.source, detail.value.target], (item, i) => {
							return openBlock(), createElementBlock("section", { key: i }, [
								createElementVNode("h4", null, toDisplayString(i ? target.value.title : source.value.title), 1),
								createElementVNode("code", null, toDisplayString(item.code) + " · " + toDisplayString(item.alias), 1),
								createElementVNode("button", {
									type: "button",
									class: "edit-rule",
									onClick: ($event) => editRule(i ? target.value : source.value, i ? cell.value.b : cell.value.a)
								}, "Edit " + toDisplayString(i ? "requested" : "offered") + " rule", 9, _hoisted_150),
								createElementVNode("p", null, toDisplayString(item.criteria), 1),
								item.rationale ? (openBlock(), createElementBlock("p", _hoisted_151, toDisplayString(item.rationale), 1)) : createCommentVNode("v-if", true),
								createElementVNode("pre", null, toDisplayString(item.formattedComposition || item.composition), 1)
							]);
						}), 128))])
					], 64))
				])) : createCommentVNode("v-if", true)], 544),
				editing.value ? (openBlock(), createBlock(Audit$1, {
					key: 7,
					session: editing.value,
					context: __props.context,
					stale: revisionChanged.value,
					onClose: finishEditing
				}, null, 8, [
					"session",
					"context",
					"stale"
				])) : createCommentVNode("v-if", true)
			], 8, _hoisted_1);
		};
	}
};
Audit.__scopeId = "data-v-land-audit";
const style = document.createElement("style");
style.textContent = "\n.audit[data-v-land-audit]{container-type:inline-size;font:14px/1.45 var(--klab-font);color:var(--klab-ink);min-width:0;max-width:100%;padding-block:6px 24px;overflow-wrap:anywhere;font-variant-numeric:tabular-nums}\n.audit[data-v-land-audit] *{box-sizing:border-box}\n.line[data-v-land-audit]{display:flex;align-items:center;gap:8px;flex-wrap:wrap}\n.edit-rule[data-v-land-audit]{color:var(--klab-action);justify-self:start}\nh2[data-v-land-audit],h3[data-v-land-audit],h4[data-v-land-audit],p[data-v-land-audit],pre[data-v-land-audit]{margin:0}\nh2[data-v-land-audit],h3[data-v-land-audit]{letter-spacing:-.025em;line-height:1.2}\nh2[data-v-land-audit]{font-size:23px;margin-right:auto}\nh3[data-v-land-audit]{font-size:19px}\nh4[data-v-land-audit],label[data-v-land-audit]{font-weight:600;font-size:13px}\ncode[data-v-land-audit],pre[data-v-land-audit]{font:12px/1.45 var(--klab-mono)}\npre[data-v-land-audit]{white-space:pre-wrap;background:var(--klab-surface-alt);padding:10px}\nbutton[data-v-land-audit],input[data-v-land-audit],select[data-v-land-audit]{font:inherit;line-height:1.35;color:inherit;border:1px solid var(--klab-field-border);border-radius:var(--klab-radius);padding:7px 10px;background:var(--klab-surface);max-width:100%;min-width:0}\nbutton[data-v-land-audit],summary[data-v-land-audit],select[data-v-land-audit]{cursor:pointer}\nbutton[data-v-land-audit]{font-weight:600}\nbutton[data-v-land-audit]:disabled,select[data-v-land-audit]:disabled{opacity:.55;cursor:default}\nbutton[data-v-land-audit]:not(:disabled):hover{background:var(--klab-selection);color:var(--klab-action)}\nbutton[data-v-land-audit]:focus-visible,select[data-v-land-audit]:focus-visible,input[data-v-land-audit]:focus-visible,summary[data-v-land-audit]:focus-visible,.scroll[data-v-land-audit]:focus-visible{outline:2px solid var(--klab-action);outline-offset:2px}\n.link[data-v-land-audit]{border:0;padding:2px;background:none;color:var(--klab-action);text-decoration:underline;text-underline-offset:2px}\n.caption[data-v-land-audit],.muted[data-v-land-audit],.explain[data-v-land-audit],small[data-v-land-audit],.baseline p[data-v-land-audit]{font-size:13px;color:var(--klab-muted)}\n.caption[data-v-land-audit]{margin:10px 0 16px;justify-content:space-between}\n.cache-status[data-v-land-audit]{display:flex;align-items:center;gap:7px;min-width:0;color:var(--klab-ink);margin-inline-end:auto;margin-inline-start:10px}\n.cache-status progress[data-v-land-audit]{width:96px;min-width:32px;height:7px;accent-color:var(--klab-action)}\n.catalog-label[data-v-land-audit]{justify-content:space-between;row-gap:2px}\n.pair-status[data-v-land-audit]{display:inline-flex;align-items:center;gap:4px;font-weight:400;color:var(--klab-muted);font-variant-numeric:tabular-nums}\n.pair-status svg[data-v-land-audit],.cache-status svg[data-v-land-audit]{color:var(--klab-success,var(--klab-ink))}\n.caption details[data-v-land-audit]{max-width:100%}\n.caption details[open][data-v-land-audit]{width:100%}\n.fine[data-v-land-audit]{display:grid;gap:4px;padding-block:10px}\n.tabs[data-v-land-audit]{gap:4px;border-bottom:1px solid var(--klab-border)}\n.tabs button[data-v-land-audit]{border:0;border-bottom:3px solid transparent;border-radius:0;background:none;color:var(--klab-muted);padding:10px 14px}\n.tabs button[aria-pressed=true][data-v-land-audit]{border-bottom-color:var(--klab-action);color:var(--klab-action)}\n.selectors[data-v-land-audit]{display:grid;grid-template-columns:minmax(0,1fr) auto minmax(0,1fr);align-items:end;gap:12px;margin:16px 0}\n.selectors label[data-v-land-audit]:only-child{grid-column:1/-1}\n.selectors select[data-v-land-audit]{display:block;width:100%;margin-top:5px;font:15px var(--klab-font);text-overflow:ellipsis}\n.swap[data-v-land-audit]{font:20px/1 var(--klab-font);border-color:transparent;background:none}\n.metrics[data-v-land-audit]{display:grid;grid-template-columns:repeat(4,1fr);gap:1px;border:1px solid var(--klab-border);background:var(--klab-border);border-radius:6px;overflow:hidden;margin-bottom:16px}\n.metrics div[data-v-land-audit]{display:grid;gap:1px;padding:12px 16px;background:var(--klab-surface);font-size:13px;color:var(--klab-muted)}\n.metrics b[data-v-land-audit]{font-variant-numeric:tabular-nums;font-size:23px;font-weight:600;letter-spacing:-.03em;color:var(--klab-ink)}\n.metrics .no b[data-v-land-audit],.metrics .yes b[data-v-land-audit]{color:inherit}\n.empty[data-v-land-audit],.baseline[data-v-land-audit]{padding:18px;background:var(--klab-surface-alt);border-radius:var(--klab-radius);margin:14px 0}\n.empty progress[data-v-land-audit]{display:block;width:100%;height:8px;margin-top:8px;accent-color:var(--klab-action)}\n.baseline strong[data-v-land-audit]{margin-right:auto}\n.baseline p[data-v-land-audit],.baseline div+p[data-v-land-audit]{margin-top:6px}\n.tools[data-v-land-audit]{margin:16px 0}\n.tools input[data-v-land-audit]{flex:1;min-width:min(100%,160px);max-width:300px}\n.tools .muted[data-v-land-audit],.pagination span[data-v-land-audit]{margin-right:auto}\n.segment[data-v-land-audit]{gap:0;flex-wrap:nowrap}\n.segment button[data-v-land-audit]:first-child{border-radius:var(--klab-radius) 0 0 var(--klab-radius)}\n.segment button[data-v-land-audit]:last-child{border-radius:0 var(--klab-radius) var(--klab-radius) 0;margin-left:-1px}\n.segment [aria-pressed=true][data-v-land-audit]{color:var(--klab-action-ink);background:var(--klab-action);border-color:var(--klab-action)}\n.interpretation[data-v-land-audit],.claims[data-v-land-audit]{margin-bottom:14px}\n.claims[data-v-land-audit]{padding:12px;background:var(--klab-surface-alt);font-size:13px}\n.claims p[data-v-land-audit],.claims span[data-v-land-audit]{margin-top:5px}\n.claims strong[data-v-land-audit],.claims span[data-v-land-audit]{margin-inline-end:8px}\n.tabs+.metrics[data-v-land-audit]{margin-top:16px}\n.workspace[data-v-land-audit]{display:grid;grid-template-columns:minmax(0,1fr) clamp(284px,32%,380px);gap:18px;align-items:start}\n.habitats[data-v-land-audit]{grid-template-columns:minmax(0,1.15fr) minmax(0,1fr)}\n.habitat-list[data-v-land-audit]{max-height:68vh;overflow:auto;background:var(--klab-surface)}\n.habitat-list button[data-v-land-audit]{display:flex;width:100%;align-items:center;text-align:left;border:0;border-bottom:1px solid var(--klab-border);border-radius:0;padding:11px 12px;gap:12px;font-weight:400}\n.habitat-list code[data-v-land-audit]{flex:0 0 52px;font-weight:600}\n.habitat-list .badge[data-v-land-audit]{margin-left:auto;min-width:30px;text-align:center}\n.habitat-list button[aria-pressed=true][data-v-land-audit]{background:var(--klab-selection);color:var(--klab-action);font-weight:600}\n.habitat-list button[data-v-land-audit]:focus-visible{outline-offset:-2px}\n.tiles[data-v-land-audit]{display:grid;grid-template-columns:repeat(auto-fill,minmax(min(100%,148px),1fr));gap:10px}\n.tile[data-v-land-audit]{border:1px solid var(--klab-border);padding:10px;display:grid;grid-template-rows:auto auto 1fr;gap:3px;align-items:start;text-align:left;border-radius:7px}\n.tile.gap[data-v-land-audit]{border-color:var(--klab-danger);background:var(--klab-danger-bg)}\n.tile[aria-pressed=true][data-v-land-audit]{border-color:var(--klab-action);box-shadow:inset 0 0 0 1px var(--klab-action);background:var(--klab-selection)}\n.tile strong[data-v-land-audit]{font-size:14px;line-height:1.25;font-weight:600}\n.upper[data-v-land-audit],aside .line[data-v-land-audit],article>.line[data-v-land-audit]{justify-content:space-between}\n.upper code[data-v-land-audit]{white-space:nowrap;overflow:hidden;text-overflow:ellipsis;min-width:0;flex:1}\n.art[data-v-land-audit]{display:block;width:100%;max-width:180px;justify-self:center}\n.art[data-v-land-audit] svg{display:block;width:100%;height:auto}\n.badge[data-v-land-audit],.legend span[data-v-land-audit]{display:inline-block;font-size:12px;font-weight:600;line-height:1.5;padding:2px 7px;border-radius:var(--klab-radius);font-variant-numeric:tabular-nums}\n.upper .badge[data-v-land-audit]{min-width:24px;text-align:center;border-radius:20px}\naside[data-v-land-audit]{background:var(--klab-surface);border:1px solid var(--klab-border);padding:16px;display:grid;gap:10px;border-radius:7px;position:sticky;top:10px;min-width:0;max-height:calc(100vh - 28px);overflow:auto}\naside p[data-v-land-audit]{font-size:13px}\n.warning[data-v-land-audit]{color:var(--klab-danger)}\naside h4[data-v-land-audit]{margin-top:8px}\n.decisions[data-v-land-audit]{overflow:auto;max-height:55vh}\n.decisions button[data-v-land-audit]{display:flex;width:100%;gap:8px;align-items:center;justify-content:space-between;padding:10px 1px;text-align:left;border:0;border-top:1px solid var(--klab-border);font-weight:400;border-radius:0;font-size:13px}\n.decisions button[data-v-land-audit]:focus-visible{outline-offset:-2px}\n.decisions small[data-v-land-audit]{display:block;font-size:12px}\n.decisions .badge[data-v-land-audit]{flex-shrink:0;max-width:50%}\n.scroll[data-v-land-audit]{overflow:auto;max-height:68vh}\ntable[data-v-land-audit]{width:100%;border-spacing:0;isolation:isolate;text-align:left;font-size:13px}\ntd[data-v-land-audit],th[data-v-land-audit]{background:var(--klab-surface);padding:8px;border-bottom:1px solid var(--klab-border)}\nth[data-v-land-audit]{font-weight:600;background:var(--klab-surface-alt)}\nthead th[data-v-land-audit]{position:sticky;top:0;z-index:2}\n.matrix th[data-v-land-audit]:first-child{position:sticky;left:0;min-width:165px;max-width:200px;border-right:1px solid var(--klab-border);z-index:1}\n.matrix thead th[data-v-land-audit]:first-child{z-index:3}\n.matrix th[data-v-land-audit]:not(:first-child){max-width:124px;min-width:36px;font:12px var(--klab-mono);text-align:center}\n.matrix td[data-v-land-audit]{padding:1px}\n.matrix button[data-v-land-audit]{border:0;border-radius:0;width:100%;min-height:34px;padding:4px;font:13px var(--klab-mono);color:var(--klab-muted)}\n.matrix button[data-v-land-audit]:focus-visible{outline-offset:-2px}\n.summary[data-v-land-audit]{margin:12px 0;min-width:540px}\n.summary th[data-v-land-audit]:not(:first-child){font:600 13px var(--klab-font);min-width:100px}\n.summary td[data-v-land-audit]{text-align:center}\n.summary button[data-v-land-audit]{position:relative;font:13px var(--klab-font);min-height:74px;padding:8px}\n.summary strong[data-v-land-audit],.summary span[data-v-land-audit]{display:block}\n.summary strong[data-v-land-audit]{font-size:16px}\n.overview-mode[data-v-land-audit]{margin-bottom:8px;gap:6px 14px}\n/* Stable columns keep results aligned and scrolled cells clear of the sticky heading. */\n.cache-scroll[data-v-land-audit]{--cell-width:154px;scroll-padding-inline-start:var(--cell-width);scroll-snap-type:x proximity}\n.cache-scroll .summary[data-v-land-audit]{table-layout:fixed;min-width:calc(var(--columns) * var(--cell-width))}\n.cache-scroll th[data-v-land-audit]:not(:first-child){scroll-snap-align:none start}\n@container(max-width:480px){.cache-scroll[data-v-land-audit]{--cell-width:50cqi}}\n.cache-scroll th[data-v-land-audit]:first-child{min-width:0}\n.scroll-hint[data-v-land-audit]{display:none}\n@container(max-width:615px){.scroll-hint[data-v-land-audit]{display:inline}}\n.readiness button[data-v-land-audit]{min-height:56px}\n.cache-scroll button[data-v-land-audit]{font-variant-numeric:tabular-nums}\n.building button[data-v-land-audit]{min-height:78px}\n.cache-scroll button.ready[data-v-land-audit]{background:var(--klab-selection);color:var(--klab-action);font-weight:600}\n.cache-scroll button.pending[data-v-land-audit]:hover{text-decoration:underline;text-underline-offset:2px}\n.cache-scroll progress[data-v-land-audit]{display:block;width:90%;height:6px;margin:4px auto 0;accent-color:var(--klab-action)}\n.support th[data-v-land-audit]:first-child{min-width:180px;max-width:275px}\n.support th button[data-v-land-audit]{background:transparent;color:var(--klab-action);font-weight:600}\n.support button[data-v-land-audit]{min-height:44px}\n.support td button[data-v-land-audit]{font-size:15px}\n.support small[data-v-land-audit],.issues small[data-v-land-audit]{display:block;font-weight:400;font-size:12px}\n.support th:first-child small[data-v-land-audit]{font-family:var(--klab-mono)}\n.support tbody tr:hover th[data-v-land-audit]{background:var(--klab-selection)}\n.legend[data-v-land-audit]{margin:12px 0}\n.issues[data-v-land-audit]{min-width:550px}\n.pagination[data-v-land-audit]{margin-block:10px}\ndialog[data-v-land-audit]{border:none;border-radius:8px;padding:0;width:min(820px,94vw);max-width:94vw;max-height:90vh;background:var(--klab-surface);color:var(--klab-ink);box-shadow:var(--klab-shadow)}\ndialog[data-v-land-audit]::backdrop{background:var(--klab-overlay)}\narticle[data-v-land-audit]{padding:22px}\narticle>.line[data-v-land-audit]{padding-bottom:10px}\n.pair[data-v-land-audit]{display:grid;gap:20px;grid-template-columns:1fr 1fr;margin-block:14px}\n.pair section[data-v-land-audit]{min-width:0;display:grid;gap:8px;align-content:start;border-top:1px solid var(--klab-border);padding-top:12px}\n.pair .badge[data-v-land-audit]{justify-self:start}\nul[data-v-land-audit]{padding-left:18px;margin:4px 0}\n.audit .yes[data-v-land-audit]{color:var(--klab-success);background:var(--klab-success-bg)}\n.audit .maybe[data-v-land-audit]{color:var(--klab-warning);background:var(--klab-warning-bg)}\n.audit .no[data-v-land-audit]{color:var(--klab-danger);background:var(--klab-danger-bg)}\n.sr[data-v-land-audit]{position:absolute;height:1px;width:1px;overflow:hidden;clip-path:inset(50%)}\n@container(max-width:720px){\n.workspace[data-v-land-audit]{grid-template-columns:1fr}\n.habitat-list[data-v-land-audit]{max-height:38vh}\naside[data-v-land-audit]{position:static;max-height:none}\n.tiles[data-v-land-audit]{max-height:46vh;overflow:auto;padding:2px;grid-template-columns:repeat(auto-fill,minmax(min(100%,134px),1fr))}\n.heading h2[data-v-land-audit]{flex-basis:100%}\n.cache-status[data-v-land-audit]{order:1;width:100%;margin-inline:0}\n.cache-status progress[data-v-land-audit]{flex:1}\n.tabs button[data-v-land-audit]{padding:9px 7px}\n.metrics div[data-v-land-audit]{padding:10px}\n.metrics b[data-v-land-audit]{font-size:20px}\n}\n@container(max-width:540px){\n.selectors[data-v-land-audit]{grid-template-columns:1fr auto;gap:6px}\n.swap[data-v-land-audit]{grid-row:1/3;grid-column:2;align-self:center}\n.metrics[data-v-land-audit]{grid-template-columns:1fr 1fr}\n.tools input[data-v-land-audit]{max-width:none}\n.tabs[data-v-land-audit]{display:grid;grid-template-columns:repeat(auto-fit,minmax(104px,1fr))}\n.matrix th[data-v-land-audit]:first-child{min-width:110px}\n.issues[data-v-land-audit]{min-width:0}\n.issues thead[data-v-land-audit]{position:absolute;clip-path:inset(50%);width:1px;height:1px;overflow:hidden}\n.issues tr[data-v-land-audit]{display:grid;grid-template-columns:1fr 1fr}\n.issues td[data-v-land-audit]:first-child,.issues td[data-v-land-audit]:nth-child(2){grid-column:1/-1;border-bottom:0}\n.issues td[data-v-land-audit]:first-child:before,.issues td[data-v-land-audit]:nth-child(2):before{display:block;color:var(--klab-muted);font-weight:600}\n.issues td[data-v-land-audit]:first-child:before{content:\"Offered\"}\n.issues td[data-v-land-audit]:nth-child(2):before{content:\"Requested\"}\n.issues td[data-v-land-audit]:last-child{text-align:right}\n.support th[data-v-land-audit]:first-child{max-width:145px}\n.support th[data-v-land-audit]:nth-child(2){min-width:70px}\n}\n@media(max-width:620px){.pair[data-v-land-audit]{grid-template-columns:1fr}article[data-v-land-audit]{padding:14px}}\n";
document.head.appendChild(style);

//#endregion
export { Audit as default };