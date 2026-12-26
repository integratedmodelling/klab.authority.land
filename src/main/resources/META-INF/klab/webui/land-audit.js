// Generated from LandAudit.vue and its local modules with tools/build-audit.mjs
import { Fragment, computed, createCommentVNode, createElementBlock, createElementVNode, createTextVNode, normalizeClass, onActivated, onBeforeUnmount, onDeactivated, onMounted, openBlock, ref, renderList, shallowRef, toDisplayString, unref, vModelSelect, vModelText, watch, withDirectives, withModifiers } from "vue";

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
//#region src/main/webui/land-audit.mjs
const dependencies = "land_dependencies_v1";
const match = (token) => typeof token === "string" && /^\d+$/.test(token);
const refusal = (token) => [
	"D",
	"X",
	"I"
].includes(token);
const outcome = (token) => ({
	D: "Contradiction",
	X: "Missing coverage",
	I: "Incompatible",
	"?": "Unresolved",
	"0": "Equivalent"
})[token] ?? (match(token) ? "Match" : "Unmeasured");
const score = (token) => match(token) ? outcome(token) + " · " + token : outcome(token);
const tone = (token) => match(token) ? "yes" : token === "?" ? "maybe" : "no";
const pairKey = (a, b) => JSON.stringify([a.id, b.id]);
const epoch = (binding, basis, info) => JSON.stringify([
	binding,
	basis,
	info.worldview,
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
	let total = 0;
	for (let i = 0; i < m; i += pageRows) for (let j = 0; j < n; j += pageColumns) {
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
		for (let x = 0; x < height; x++) for (let y = 0; y < width; y++) {
			forward[i + x][j + y] = f[x][y];
			reverse[j + y][i + x] = r[x][y];
		}
		total += height * width;
		progress(total, m * n);
	}
	if (source.id === target.id && forward.some((row, i) => row.some((v, j) => v !== reverse[i][j]))) throw Error("Forward and reverse decisions disagree within the same edition.");
	return [matrix(source, target, forward), matrix(target, source, reverse)];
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
				if (self && token === "0") diagonal++;
				if (ancestor && match(token) && token !== "0") strict++;
				const issue = self ? token !== "0" && "Self-distance must be zero" : !hierarchy ? !refusal(token) && (match(token) ? "Admitted peer" : "Unresolved peer") : ancestor ? (!match(token) || token === "0") && "Missing strict inclusion" : match(token) && "Undeclared inclusion";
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
async function overview(catalogs, measure, historical, progress = () => {}) {
	const cells = /* @__PURE__ */ new Map();
	let evaluated = 0, changed = 0, compared = 0, done = 0;
	let diagonal = 0, issues = 0;
	const total = catalogs.length * (catalogs.length + 1) / 2;
	for (let i = 0; i < catalogs.length; i++) for (let j = i; j < catalogs.length; j++) {
		const both = await measure(catalogs[i], catalogs[j]);
		for (const value of both.slice(0, i === j ? 1 : 2)) {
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
			cells.set(pairKey(a, b), {
				covered: result.covered,
				served: result.served.size,
				matches: result.rows.reduce((n, r) => n + r.matches.length, 0),
				failures: result.failures.length,
				missing: result.closure.length,
				changes
			});
		}
		progress(++done, total);
	}
	return {
		evaluated,
		changed,
		compared,
		diagonal,
		issues,
		cells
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
//#region src/main/webui/LandAudit.vue
const _hoisted_1 = {
	class: "audit",
	"aria-label": "LAND audit"
};
const _hoisted_2 = { class: "line heading" };
const _hoisted_3 = ["value", "disabled"];
const _hoisted_4 = ["disabled"];
const _hoisted_5 = { class: "line caption" };
const _hoisted_6 = { key: 0 };
const _hoisted_7 = { class: "fine" };
const _hoisted_8 = {
	class: "line tabs",
	role: "group",
	"aria-label": "Audit view"
};
const _hoisted_9 = ["aria-pressed", "onClick"];
const _hoisted_10 = {
	key: 0,
	class: "selectors"
};
const _hoisted_11 = ["value"];
const _hoisted_12 = ["value"];
const _hoisted_13 = ["disabled"];
const _hoisted_14 = ["value"];
const _hoisted_15 = ["value"];
const _hoisted_16 = {
	key: 1,
	role: "status",
	class: "empty"
};
const _hoisted_17 = {
	key: 2,
	role: "alert",
	class: "empty no"
};
const _hoisted_18 = { class: "metrics" };
const _hoisted_19 = { class: "scroll" };
const _hoisted_20 = { class: "matrix summary" };
const _hoisted_21 = ["title"];
const _hoisted_22 = ["title"];
const _hoisted_23 = ["title", "onClick"];
const _hoisted_24 = { key: 0 };
const _hoisted_25 = { key: 2 };
const _hoisted_26 = { key: 3 };
const _hoisted_27 = { key: 4 };
const _hoisted_28 = {
	key: 1,
	class: "muted"
};
const _hoisted_29 = {
	key: 0,
	class: "explain"
};
const _hoisted_30 = {
	key: 4,
	class: "empty"
};
const _hoisted_31 = {
	key: 0,
	class: "metrics"
};
const _hoisted_32 = {
	key: 1,
	class: "metrics"
};
const _hoisted_33 = { key: 2 };
const _hoisted_34 = {
	key: 3,
	class: "no"
};
const _hoisted_35 = ["onClick"];
const _hoisted_36 = {
	key: 4,
	class: "explain"
};
const _hoisted_37 = {
	key: 5,
	class: "baseline"
};
const _hoisted_38 = { class: "line" };
const _hoisted_39 = { key: 0 };
const _hoisted_40 = { key: 0 };
const _hoisted_41 = { key: 1 };
const _hoisted_42 = { key: 2 };
const _hoisted_43 = { key: 3 };
const _hoisted_44 = {
	key: 6,
	class: "line tools"
};
const _hoisted_45 = {
	key: 0,
	class: "line segment",
	role: "group",
	"aria-label": "Browse classes"
};
const _hoisted_46 = ["aria-pressed"];
const _hoisted_47 = ["aria-pressed"];
const _hoisted_48 = ["placeholder"];
const _hoisted_49 = { value: "gaps" };
const _hoisted_50 = {
	key: 4,
	class: "muted"
};
const _hoisted_51 = {
	key: 0,
	class: "workspace"
};
const _hoisted_52 = { class: "tiles" };
const _hoisted_53 = ["aria-pressed", "onClick"];
const _hoisted_54 = { class: "line upper" };
const _hoisted_55 = ["title"];
const _hoisted_56 = {
	key: 0,
	class: "sr"
};
const _hoisted_57 = ["innerHTML"];
const _hoisted_58 = { class: "line" };
const _hoisted_59 = { key: 0 };
const _hoisted_60 = { key: 1 };
const _hoisted_61 = ["onClick"];
const _hoisted_62 = {
	key: 2,
	class: "warning"
};
const _hoisted_63 = { class: "decisions" };
const _hoisted_64 = ["onClick"];
const _hoisted_65 = { key: 0 };
const _hoisted_66 = {
	key: 1,
	class: "empty"
};
const _hoisted_67 = {
	class: "scroll",
	tabindex: "0"
};
const _hoisted_68 = { class: "matrix" };
const _hoisted_69 = ["title"];
const _hoisted_70 = { scope: "row" };
const _hoisted_71 = [
	"title",
	"aria-label",
	"onClick"
];
const _hoisted_72 = {
	key: 0,
	class: "empty"
};
const _hoisted_73 = { class: "scroll" };
const _hoisted_74 = { class: "issues" };
const _hoisted_75 = { key: 0 };
const _hoisted_76 = ["onClick"];
const _hoisted_77 = { key: 2 };
const _hoisted_78 = { class: "line pagination" };
const _hoisted_79 = { key: 0 };
const _hoisted_80 = { class: "pair" };
const _hoisted_81 = { key: 0 };
const _hoisted_82 = { key: 0 };
const _hoisted_83 = {
	key: 1,
	role: "alert"
};
const _hoisted_84 = {
	key: 2,
	role: "status"
};
const _hoisted_85 = { class: "pair" };
const _hoisted_86 = { key: 0 };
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
		const modes = {
			accepted: "Accepted binding",
			bundled: "Bundled review",
			published: "Repository preview",
			reference: "Frozen Stage 6 + NLCD"
		};
		const tabs = {
			all: "All catalogs",
			atlas: "Coverage",
			peers: "Self-consistency",
			matrix: "Matrix",
			changes: "Changes"
		};
		const basis = ref(binding.value ? "accepted" : "reference"), tab = ref("atlas");
		const archived = computed(() => basis.value === "reference");
		const info = shallowRef(null), data = shallowRef(null), pinned = shallowRef(null);
		const catalogs = computed(() => info.value?.catalogs ?? []);
		const available = ref(false), busy = ref(""), problem = ref("");
		const sourceId = ref(""), targetId = ref(""), otherTarget = ref("");
		const find = (list, id) => list.find((c) => c.id === id);
		const source = computed(() => find(catalogs.value, sourceId.value));
		const target = computed(() => find(catalogs.value, targetId.value));
		const same = computed(() => sourceId.value === targetId.value);
		const label = (c) => title(c) + " · " + c.entries.length;
		const notice = computed(() => ({
			accepted: "Reasoner’s accepted definitions. " + (!find(catalogs.value, "land_dependencies_v1") ? "For the shared hierarchy and NLCD, choose Bundled review." : ""),
			bundled: "Packaged rules evaluated against this worldview, including review candidates. The binding is unchanged.",
			published: "Repository definitions for the selected catalogs. A named profile can pin this revision.",
			reference: "Recorded decisions from " + land_audit_reference_default.title + ". No rules are being evaluated."
		})[basis.value]);
		const results = computed(() => data.value && analyze(data.value));
		const reverse = shallowRef(null);
		const query = ref(""), filter = ref("all"), byTarget = ref(false), active = ref("");
		const cell = shallowRef(null), modal = ref(null), detail = shallowRef(null), detailError = ref("");
		let request, inspection, channel, timer, stamp;
		const cache = /* @__PURE__ */ new Map();
		const all = shallowRef(null);
		let report = null;
		const shortNames = {
			corine_2018_rules_v1: "CORINE",
			igbp_modis61_rules_v1: "IGBP",
			worldcover_2021_rules_v1: "WorldCover",
			nlcd_us_rules_v1: "NLCD",
			[dependencies]: "LAND dependencies"
		};
		const title = (c) => Object.hasOwn(shortNames, c.id) ? shortNames[c.id] : c.title;
		const summary = (a, b) => all.value.cells.get(pairKey(a, b));
		const grid = computed(() => catalogs.value.map((a) => ({
			a,
			items: catalogs.value.map((b) => ({
				b,
				s: summary(a, b)
			}))
		})));
		function openPair(a, b) {
			sourceId.value = a.id;
			targetId.value = b.id;
			otherTarget.value = a === b ? find(catalogs.value, "land_dependencies_v1")?.id ?? b.id : b.id;
			changeTab(a === b ? "peers" : "atlas");
		}
		async function measure(a, b, controller, showProgress) {
			if (controller.signal.aborted) throw Error("Cancelled");
			if (archived.value) return [historical(a, b), historical(b, a)];
			if (cache.has(pairKey(a, b)) && cache.has(pairKey(b, a))) return [cache.get(pairKey(a, b)), cache.get(pairKey(b, a))];
			const pairs = await collect(info.value, a, b, (payload) => post(payload, controller), showProgress);
			if (controller.signal.aborted) throw Error("Cancelled");
			for (const item of pairs) remember(item);
			return pairs;
		}
		function clearCache() {
			cache.clear();
			report = null;
		}
		function post(payload, controller, refresh = false) {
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
			detailError.value = "";
		}
		function invalidate() {
			request?.abort();
			close();
			data.value = reverse.value = null;
			all.value = null;
			problem.value = "";
			busy.value = "";
		}
		function resetFilter() {
			filter.value = "all";
			query.value = "";
			active.value = "";
		}
		function defaults(descriptor, reset) {
			const list = descriptor.catalogs;
			if (!list.length) throw Error("No executable LAND catalogs in this selection.");
			const a = !reset && find(list, sourceId.value) || find(list, "nlcd_us_rules_v1") || list[0];
			const b = !reset && find(list, targetId.value) || find(list, "land_dependencies_v1") || find(list, "worldcover_2021_rules_v1") || list.find((c) => c !== a) || a;
			sourceId.value = a.id;
			targetId.value = tab.value === "peers" ? a.id : b.id;
			if (reset) otherTarget.value = b.id;
		}
		function historical(a, b) {
			const x = find(land_audit_reference_default.catalogs, a.id), y = find(land_audit_reference_default.catalogs, b.id);
			return x && y ? frozen(land_audit_reference_default, x, y) : null;
		}
		function remember(value) {
			cache.set(pairKey(value.source, value.target), value);
			if (cache.size > 8) cache.delete(cache.keys().next().value);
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
				if (tab.value === "all") {
					busy.value = "Checking all catalogs…";
					const full = report ?? await overview(catalogs.value, (a, b) => measure(a, b, controller), historical, (done, total) => {
						if (!stopped()) busy.value = "Checked " + done + " of " + total + " catalog pairs…";
					});
					if (!stopped()) report = all.value = full;
					return;
				}
				const a = source.value, b = target.value;
				busy.value = "Comparing " + a.entries.length + " × " + b.entries.length + " classes…";
				const [f, r] = await measure(a, b, controller, (done, total) => {
					if (!stopped()) busy.value = "Compared " + done + " of " + total + " pairs…";
				});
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
				problem.value = e.message || "Could not read the LAND audit.";
			} finally {
				if (!stopped()) busy.value = "";
			}
		}
		function refresh() {
			return load({
				describe: true,
				refresh: true
			});
		}
		function changeCatalog(side, id) {
			if (side === "source") sourceId.value = id;
			else targetId.value = id;
			if (tab.value === "peers") targetId.value = sourceId.value;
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
			if (tab.value !== "all" && next === "peers") {
				otherTarget.value = targetId.value;
				targetId.value = sourceId.value;
			} else if (tab.value === "peers" && next === "atlas" && find(catalogs.value, otherTarget.value)) targetId.value = otherTarget.value;
			tab.value = next;
			byTarget.value = false;
			resetFilter();
			if (previous !== targetId.value || next === "all" || !data.value) load();
		}
		function queueRefresh() {
			if (!visible || archived.value || document.hidden) return;
			clearTimeout(timer);
			timer = setTimeout(refresh, 100);
		}
		function changed(event) {
			if (event?.authority === binding.value && event.service === document.baseURI && !archived.value) {
				clearCache();
				invalidate();
				queueRefresh();
			}
		}
		const notification = (e) => changed(e.detail);
		watch([binding, basis], ([id], [old]) => {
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
				refresh: true
			});
		});
		let visible = true;
		onActivated(() => {
			if (visible) return;
			visible = true;
			refresh();
		});
		onDeactivated(() => {
			visible = false;
			clearTimeout(timer);
			invalidate();
		});
		onMounted(() => {
			load({
				describe: true,
				reset: true,
				refresh: true
			});
			window.addEventListener("focus", queueRefresh);
			window.addEventListener("pageshow", queueRefresh);
			document.addEventListener("visibilitychange", queueRefresh);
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
			document.removeEventListener("visibilitychange", queueRefresh);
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
		const shown = computed(() => byTarget.value ? target.value : source.value);
		const counterparts = computed(() => byTarget.value ? source.value : target.value);
		const atlasRows = computed(() => {
			if (!byTarget.value) return results.value.rows;
			return target.value.entries.map((e) => {
				const matches = source.value.entries.filter((a) => match(data.value.get(a.code, e.code)));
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
				const token = data.value.get(a, b);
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
		const peers = computed(() => results.value.failures.filter((f) => (filter.value === "all" || filter.value === f.issue) && (!term.value || contains(entry(source.value, f.a), term.value) || contains(entry(target.value, f.b), term.value))));
		const peerKinds = computed(() => new Set(results.value.failures.map((f) => f.issue)));
		const pinActive = computed(() => pinned.value?.key === key());
		const before = computed(() => pinActive.value ? pinned.value.matrix : historical(source.value, target.value));
		const changes = computed(() => before.value ? compare(before.value, data.value) : []);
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
		function pin() {
			pinned.value = {
				key: key(),
				matrix: data.value,
				mode: modes[basis.value],
				revision: info.value.revision,
				policy: info.value.policyFingerprint
			};
		}
		async function inspect(a, b) {
			close();
			cell.value = {
				a,
				b,
				forward: data.value.get(a, b),
				reverse: reverse.value?.get(b, a)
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
					"changed_cells"
				]];
				for (const { a, items } of grid.value) for (const { b, s } of items) rows.push([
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
					s?.changes
				]);
				return save(rows, "LAND-overview.csv");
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
				"finding"
			]];
			const issues = new Map([...results.value.failures, ...results.value.closure].map((f) => [JSON.stringify([f.a, f.b]), f.issue]));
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
					issues.get(JSON.stringify([a.code, b.code]))
				]);
			}
			save(rows, "LAND-" + sourceId.value + "-to-" + targetId.value + ".csv");
		}
		function save(rows, filename) {
			const link = document.createElement("a");
			link.href = URL.createObjectURL(new Blob([csv(rows)], { type: "text/csv;charset=utf-8" }));
			link.download = filename.replace(/[^a-z0-9._-]/gi, "_");
			link.click();
			setTimeout(() => URL.revokeObjectURL(link.href), 1e3);
		}
		return (_ctx, _cache) => {
			return openBlock(), createElementBlock("section", _hoisted_1, [
				createElementVNode("header", _hoisted_2, [
					_cache[14] || (_cache[14] = createElementVNode("h2", null, "LAND audit", -1)),
					withDirectives(createElementVNode("select", {
						"aria-label": "Rule source",
						"onUpdate:modelValue": _cache[0] || (_cache[0] = ($event) => basis.value = $event)
					}, [(openBlock(), createElementBlock(Fragment, null, renderList(modes, (text, id) => {
						return createElementVNode("option", {
							value: id,
							key: id,
							disabled: id !== "reference" && (!binding.value || id === "published" && !available.value)
						}, toDisplayString(text), 9, _hoisted_3);
					}), 64))], 512), [[vModelSelect, basis.value]]),
					!archived.value ? (openBlock(), createElementBlock("button", {
						key: 0,
						type: "button",
						onClick: refresh
					}, "Refresh")) : createCommentVNode("v-if", true),
					createElementVNode("button", {
						type: "button",
						disabled: !data.value && !all.value,
						onClick: download,
						title: "Export the overview or every decision for the selected pair"
					}, "Export CSV", 8, _hoisted_4)
				]),
				createElementVNode("div", _hoisted_5, [createElementVNode("p", null, toDisplayString(notice.value), 1), info.value ? (openBlock(), createElementBlock("details", _hoisted_6, [createElementVNode("summary", null, toDisplayString(info.value.worldview) + " · " + toDisplayString(info.value.coverageComparison.toLowerCase()) + " · " + toDisplayString(info.value.revision.slice(0, 8)), 1), createElementVNode("div", _hoisted_7, [
					createElementVNode("div", null, [_cache[15] || (_cache[15] = createTextVNode("Revision ", -1)), createElementVNode("code", null, toDisplayString(info.value.revision), 1)]),
					createElementVNode("div", null, [_cache[16] || (_cache[16] = createTextVNode("Policy ", -1)), createElementVNode("code", null, toDisplayString(info.value.policyFingerprint), 1)]),
					(openBlock(true), createElementBlock(Fragment, null, renderList(catalogs.value, (c) => {
						return openBlock(), createElementBlock("div", { key: c.id }, [createElementVNode("strong", null, toDisplayString(c.id), 1), createTextVNode(" · " + toDisplayString(c.edition) + " · " + toDisplayString(c.version), 1)]);
					}), 128))
				])])) : createCommentVNode("v-if", true)]),
				info.value ? (openBlock(), createElementBlock(Fragment, { key: 0 }, [createElementVNode("div", _hoisted_8, [(openBlock(), createElementBlock(Fragment, null, renderList(tabs, (text, id) => {
					return createElementVNode("button", {
						type: "button",
						key: id,
						"aria-pressed": tab.value === id,
						onClick: ($event) => changeTab(id)
					}, toDisplayString(text), 9, _hoisted_9);
				}), 64))]), tab.value !== "all" ? (openBlock(), createElementBlock("div", _hoisted_10, [createElementVNode("label", null, [createTextVNode(toDisplayString(tab.value === "peers" ? "Classification" : "Offered catalog") + " ", 1), createElementVNode("select", {
					value: sourceId.value,
					onChange: _cache[1] || (_cache[1] = ($event) => changeCatalog("source", $event.target.value))
				}, [(openBlock(true), createElementBlock(Fragment, null, renderList(catalogs.value, (c) => {
					return openBlock(), createElementBlock("option", {
						key: c.id,
						value: c.id
					}, toDisplayString(label(c)), 9, _hoisted_12);
				}), 128))], 40, _hoisted_11)]), tab.value !== "peers" ? (openBlock(), createElementBlock(Fragment, { key: 0 }, [createElementVNode("button", {
					type: "button",
					onClick: swap,
					class: "swap",
					disabled: same.value,
					"aria-label": "Reverse direction",
					title: "Reverse direction"
				}, "⇄", 8, _hoisted_13), createElementVNode("label", null, [_cache[17] || (_cache[17] = createTextVNode("Requested catalog ", -1)), createElementVNode("select", {
					value: targetId.value,
					onChange: _cache[2] || (_cache[2] = ($event) => changeCatalog("target", $event.target.value))
				}, [(openBlock(true), createElementBlock(Fragment, null, renderList(catalogs.value, (c) => {
					return openBlock(), createElementBlock("option", {
						key: c.id,
						value: c.id
					}, toDisplayString(label(c)), 9, _hoisted_15);
				}), 128))], 40, _hoisted_14)])], 64)) : createCommentVNode("v-if", true)])) : createCommentVNode("v-if", true)], 64)) : createCommentVNode("v-if", true),
				busy.value ? (openBlock(), createElementBlock("p", _hoisted_16, toDisplayString(busy.value), 1)) : problem.value ? (openBlock(), createElementBlock("p", _hoisted_17, [createTextVNode(toDisplayString(problem.value) + " ", 1), createElementVNode("button", {
					type: "button",
					onClick: refresh
				}, "Retry")])) : all.value ? (openBlock(), createElementBlock(Fragment, { key: 3 }, [
					createElementVNode("div", _hoisted_18, [
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(all.value.cells.size) + " / " + toDisplayString(catalogs.value.length ** 2), 1), _cache[18] || (_cache[18] = createTextVNode("Directions measured", -1))]),
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(all.value.evaluated.toLocaleString()), 1), _cache[19] || (_cache[19] = createTextVNode("Decisions", -1))]),
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(all.value.diagonal) + " / " + toDisplayString(catalogs.value.reduce((n, c) => n + c.entries.length, 0)), 1), _cache[20] || (_cache[20] = createTextVNode("Zero self-distances", -1))]),
						createElementVNode("div", { class: normalizeClass(all.value.issues ? "no" : "yes") }, [createElementVNode("b", null, toDisplayString(all.value.issues), 1), _cache[21] || (_cache[21] = createTextVNode("Failed checks", -1))], 2)
					]),
					_cache[23] || (_cache[23] = createElementVNode("p", { class: "explain" }, "Read each row from offered to requested. Each cell counts offered classes with at least one match. The diagonal checks each catalog against itself.", -1)),
					createElementVNode("div", _hoisted_19, [createElementVNode("table", _hoisted_20, [createElementVNode("thead", null, [createElementVNode("tr", null, [_cache[22] || (_cache[22] = createElementVNode("th", { scope: "col" }, "Offered ↓ \xA0 Requested →", -1)), (openBlock(true), createElementBlock(Fragment, null, renderList(catalogs.value, (c) => {
						return openBlock(), createElementBlock("th", {
							scope: "col",
							key: c.id,
							title: c.title
						}, toDisplayString(title(c)), 9, _hoisted_21);
					}), 128))])]), createElementVNode("tbody", null, [(openBlock(true), createElementBlock(Fragment, null, renderList(grid.value, ({ a, items }) => {
						return openBlock(), createElementBlock("tr", { key: a.id }, [createElementVNode("th", {
							scope: "row",
							title: a.title
						}, toDisplayString(title(a)), 9, _hoisted_22), (openBlock(true), createElementBlock(Fragment, null, renderList(items, ({ b, s }) => {
							return openBlock(), createElementBlock("td", { key: b.id }, [s ? (openBlock(), createElementBlock("button", {
								key: 0,
								type: "button",
								class: normalizeClass(s.failures || s.missing ? "no" : s.covered === a.entries.length ? "yes" : s.covered ? "maybe" : ""),
								title: a.title + " → " + b.title,
								onClick: ($event) => openPair(a, b)
							}, [
								a === b ? (openBlock(), createElementBlock("strong", _hoisted_24, toDisplayString(s.failures ? s.failures + " failed" : "Passed"), 1)) : (openBlock(), createElementBlock(Fragment, { key: 1 }, [createElementVNode("strong", null, toDisplayString(s.covered) + " / " + toDisplayString(a.entries.length), 1), createElementVNode("span", null, toDisplayString(s.matches) + " " + toDisplayString(s.matches === 1 ? "match" : "matches"), 1)], 64)),
								s.missing ? (openBlock(), createElementBlock("span", _hoisted_25, toDisplayString(s.missing) + " missing ancestors", 1)) : createCommentVNode("v-if", true),
								s.changes ? (openBlock(), createElementBlock("span", _hoisted_26, toDisplayString(s.changes) + " changed", 1)) : createCommentVNode("v-if", true),
								s.changes === null ? (openBlock(), createElementBlock("span", _hoisted_27, "No baseline")) : createCommentVNode("v-if", true)
							], 10, _hoisted_23)) : (openBlock(), createElementBlock("span", _hoisted_28, "Unmeasured"))]);
						}), 128))]);
					}), 128))])])]),
					!archived.value ? (openBlock(), createElementBlock("p", _hoisted_29, toDisplayString(all.value.changed) + " changed cells across " + toDisplayString(all.value.compared) + " directions with a frozen baseline. Select a cell to explore its classes or failed checks.", 1)) : createCommentVNode("v-if", true)
				], 64)) : info.value && !data.value ? (openBlock(), createElementBlock("p", _hoisted_30, [_cache[24] || (_cache[24] = createTextVNode("This pair was never measured in the frozen reference. ", -1)), binding.value ? (openBlock(), createElementBlock("button", {
					key: 0,
					type: "button",
					onClick: _cache[3] || (_cache[3] = ($event) => basis.value = "bundled")
				}, "Evaluate bundled rules")) : createCommentVNode("v-if", true)])) : createCommentVNode("v-if", true),
				data.value ? (openBlock(), createElementBlock(Fragment, { key: 5 }, [
					tab.value === "peers" ? (openBlock(), createElementBlock("div", _hoisted_31, [
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(results.value.diagonal) + " / " + toDisplayString(source.value.entries.length), 1), _cache[25] || (_cache[25] = createTextVNode("Zero self-distances", -1))]),
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(results.value.hierarchy ? results.value.strict : results.value.admitted), 1), createTextVNode(toDisplayString(results.value.hierarchy ? "Strict inclusions" : "Admitted peers"), 1)]),
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(results.value.unresolved), 1), _cache[26] || (_cache[26] = createTextVNode("Unresolved directions", -1))]),
						createElementVNode("div", { class: normalizeClass(results.value.failures.length ? "no" : "yes") }, [createElementVNode("b", null, toDisplayString(results.value.failures.length), 1), _cache[27] || (_cache[27] = createTextVNode("Failed checks", -1))], 2)
					])) : tab.value !== "changes" ? (openBlock(), createElementBlock("div", _hoisted_32, [
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(results.value.covered) + " / " + toDisplayString(source.value.entries.length), 1), _cache[28] || (_cache[28] = createTextVNode("Offered classes covered", -1))]),
						createElementVNode("div", { class: normalizeClass(results.value.covered === source.value.entries.length ? "yes" : "no") }, [createElementVNode("b", null, toDisplayString(source.value.entries.length - results.value.covered), 1), _cache[29] || (_cache[29] = createTextVNode("Uncovered classes", -1))], 2),
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(results.value.served.size) + " / " + toDisplayString(target.value.entries.length), 1), _cache[30] || (_cache[30] = createTextVNode("Requested classes served", -1))]),
						createElementVNode("div", null, [createElementVNode("b", null, toDisplayString(results.value.rows.reduce((sum, r) => sum + r.matches.length, 0)), 1), _cache[31] || (_cache[31] = createTextVNode("Directed matches", -1))])
					])) : createCommentVNode("v-if", true),
					same.value && tab.value === "atlas" ? (openBlock(), createElementBlock("p", _hoisted_33, [_cache[32] || (_cache[32] = createTextVNode("Each class can satisfy itself. ", -1)), createElementVNode("button", {
						type: "button",
						class: "link",
						onClick: _cache[4] || (_cache[4] = ($event) => changeTab("peers"))
					}, "Check self-distances and peers")])) : createCommentVNode("v-if", true),
					results.value.closure.length ? (openBlock(), createElementBlock("p", _hoisted_34, [createTextVNode(toDisplayString(results.value.closure.length) + " missing ancestor matches ", 1), (openBlock(true), createElementBlock(Fragment, null, renderList(results.value.closure, (item) => {
						return openBlock(), createElementBlock("button", {
							type: "button",
							class: "link",
							key: item.a + " " + item.b,
							onClick: ($event) => inspect(item.a, item.b)
						}, toDisplayString(item.a) + " → " + toDisplayString(item.b), 9, _hoisted_35);
					}), 128))])) : createCommentVNode("v-if", true),
					tab.value === "peers" ? (openBlock(), createElementBlock("p", _hoisted_36, toDisplayString(results.value.hierarchy ? "Each class must match itself at zero and admit every declared ancestor at positive distance. Other admissions fail. Unresolved unrelated pairs are allowed." : "Each class must match itself at zero. Every other direction must be refused. Both admissions and unresolved peers count as failures.") + " " + toDisplayString(results.value.contradictions) + " contradictions among different classes. ", 1)) : createCommentVNode("v-if", true),
					tab.value === "changes" ? (openBlock(), createElementBlock("div", _hoisted_37, [
						createElementVNode("div", _hoisted_38, [
							createElementVNode("strong", null, toDisplayString(pinActive.value ? "Pinned comparison" : "Frozen Stage 6 + NLCD"), 1),
							!archived.value ? (openBlock(), createElementBlock("button", {
								key: 0,
								type: "button",
								onClick: pin
							}, toDisplayString(pinned.value ? "Replace pin" : "Pin current pair"), 1)) : createCommentVNode("v-if", true),
							pinned.value ? (openBlock(), createElementBlock("button", {
								key: 1,
								type: "button",
								onClick: _cache[5] || (_cache[5] = ($event) => pinned.value = null)
							}, "Clear pin")) : createCommentVNode("v-if", true)
						]),
						pinned.value ? (openBlock(), createElementBlock("p", _hoisted_39, [!pinActive.value ? (openBlock(), createElementBlock("span", _hoisted_40, "Pin for another pair · ")) : createCommentVNode("v-if", true), createTextVNode(toDisplayString(pinned.value.matrix.source.title) + " → " + toDisplayString(pinned.value.matrix.target.title) + " · " + toDisplayString(pinned.value.mode) + " · " + toDisplayString(pinned.value.revision.slice(0, 12)) + " · " + toDisplayString(pinned.value.policy === info.value.policyFingerprint ? "Same policy" : "Different policy fingerprint"), 1)])) : createCommentVNode("v-if", true),
						archived.value && !pinActive.value ? (openBlock(), createElementBlock("p", _hoisted_41, "Select a current rule source to compare it with this reference.")) : !before.value ? (openBlock(), createElementBlock("p", _hoisted_42, "No historical comparison for this pair. Pin a measurement to compare across refreshes while this page stays open.")) : (openBlock(), createElementBlock("p", _hoisted_43, toDisplayString(changes.value.length) + " changed cells. Comparisons align by catalog ID and code. Rule, worldview or policy changes can all affect decisions.", 1))
					])) : createCommentVNode("v-if", true),
					tab.value !== "changes" || before.value && (!archived.value || pinActive.value) ? (openBlock(), createElementBlock("div", _hoisted_44, [
						tab.value === "atlas" ? (openBlock(), createElementBlock("div", _hoisted_45, [createElementVNode("button", {
							type: "button",
							"aria-pressed": !byTarget.value,
							onClick: _cache[6] || (_cache[6] = ($event) => viewTargets(false))
						}, "Offered", 8, _hoisted_46), createElementVNode("button", {
							type: "button",
							"aria-pressed": byTarget.value,
							onClick: _cache[7] || (_cache[7] = ($event) => viewTargets(true))
						}, "Requested", 8, _hoisted_47)])) : createCommentVNode("v-if", true),
						withDirectives(createElementVNode("input", {
							type: "search",
							"onUpdate:modelValue": _cache[8] || (_cache[8] = ($event) => query.value = $event),
							placeholder: tab.value === "matrix" ? "Find an offered class" : "Find a class or code",
							"aria-label": "Filter classes"
						}, null, 8, _hoisted_48), [[vModelText, query.value]]),
						tab.value === "atlas" ? withDirectives((openBlock(), createElementBlock("select", {
							key: 1,
							"onUpdate:modelValue": _cache[9] || (_cache[9] = ($event) => filter.value = $event),
							"aria-label": "Filter coverage"
						}, [
							_cache[33] || (_cache[33] = createElementVNode("option", { value: "all" }, "All classes", -1)),
							createElementVNode("option", _hoisted_49, toDisplayString(byTarget.value ? "Unserved only" : "Uncovered only"), 1),
							_cache[34] || (_cache[34] = createElementVNode("option", { value: "matches" }, "With matches", -1))
						], 512)), [[vModelSelect, filter.value]]) : tab.value === "peers" ? withDirectives((openBlock(), createElementBlock("select", {
							key: 2,
							"onUpdate:modelValue": _cache[10] || (_cache[10] = ($event) => filter.value = $event),
							"aria-label": "Filter failed checks"
						}, [_cache[35] || (_cache[35] = createElementVNode("option", { value: "all" }, "All failed checks", -1)), (openBlock(true), createElementBlock(Fragment, null, renderList(peerKinds.value, (kind) => {
							return openBlock(), createElementBlock("option", { key: kind }, toDisplayString(kind), 1);
						}), 128))], 512)), [[vModelSelect, filter.value]]) : tab.value === "changes" ? withDirectives((openBlock(), createElementBlock("select", {
							key: 3,
							"onUpdate:modelValue": _cache[11] || (_cache[11] = ($event) => filter.value = $event),
							"aria-label": "Filter changes"
						}, [_cache[36] || (_cache[36] = createElementVNode("option", { value: "all" }, "All changes", -1)), (openBlock(true), createElementBlock(Fragment, null, renderList(new Set(changes.value.map((c) => c.change)), (kind) => {
							return openBlock(), createElementBlock("option", { key: kind }, toDisplayString(kind), 1);
						}), 128))], 512)), [[vModelSelect, filter.value]]) : createCommentVNode("v-if", true),
						tab.value === "atlas" ? (openBlock(), createElementBlock("span", _hoisted_50, toDisplayString(visibleRows.value.length) + " of " + toDisplayString(shown.value.entries.length) + " classes", 1)) : createCommentVNode("v-if", true)
					])) : createCommentVNode("v-if", true),
					tab.value === "atlas" ? (openBlock(), createElementBlock(Fragment, { key: 7 }, [selected.value ? (openBlock(), createElementBlock("div", _hoisted_51, [createElementVNode("div", _hoisted_52, [(openBlock(true), createElementBlock(Fragment, null, renderList(visibleRows.value, (r) => {
						return openBlock(), createElementBlock("button", {
							type: "button",
							key: r.entry.code,
							class: normalizeClass(["tile", { gap: !r.matches.length }]),
							"aria-pressed": selected.value === r,
							onClick: ($event) => active.value = r.entry.code
						}, [
							createElementVNode("span", _hoisted_54, [createElementVNode("code", { title: r.entry.code }, toDisplayString(r.entry.code), 9, _hoisted_55), createElementVNode("span", { class: normalizeClass(["badge", r.matches.length ? "yes" : "no"]) }, [createTextVNode(toDisplayString(r.matches.length || "Gap"), 1), r.matches.length ? (openBlock(), createElementBlock("span", _hoisted_56, toDisplayString(r.matches.length === 1 ? " match" : " matches"), 1)) : createCommentVNode("v-if", true)], 2)]),
							createCommentVNode(" Only locally drawn SVG from a fixed scene palette. No catalog markup or labels. "),
							createElementVNode("span", {
								class: "art",
								innerHTML: unref(terrain)(shown.value.id, r.entry.code)
							}, null, 8, _hoisted_57),
							createElementVNode("strong", null, toDisplayString(r.entry.label), 1)
						], 10, _hoisted_53);
					}), 128))]), createElementVNode("aside", null, [
						createElementVNode("div", _hoisted_58, [createElementVNode("code", null, toDisplayString(selected.value.entry.code), 1), createElementVNode("span", { class: normalizeClass(["badge", selected.value.matches.length ? "yes" : "no"]) }, toDisplayString(selected.value.matches.length ? selected.value.matches.length + (selected.value.matches.length === 1 ? " match" : " matches") : byTarget.value ? "Unserved" : "Uncovered"), 3)]),
						createElementVNode("h3", null, toDisplayString(selected.value.entry.label), 1),
						selected.value.entry.meaning ? (openBlock(), createElementBlock("p", _hoisted_59, toDisplayString(selected.value.entry.meaning), 1)) : createCommentVNode("v-if", true),
						selected.value.entry.parents.length ? (openBlock(), createElementBlock("p", _hoisted_60, [_cache[37] || (_cache[37] = createTextVNode("Parents ", -1)), (openBlock(true), createElementBlock(Fragment, null, renderList(selected.value.entry.parents, (p) => {
							return openBlock(), createElementBlock("button", {
								type: "button",
								key: p,
								class: "link",
								onClick: ($event) => focusEntry(p)
							}, toDisplayString(name(shown.value, p)), 9, _hoisted_61);
						}), 128))])) : createCommentVNode("v-if", true),
						!selected.value.matches.length ? (openBlock(), createElementBlock("p", _hoisted_62, "No " + toDisplayString(byTarget.value ? "offered class satisfies this request" : "request is satisfied by this class") + ". Inspect the decisions below.", 1)) : createCommentVNode("v-if", true),
						createElementVNode("h4", null, toDisplayString(byTarget.value ? "Offered classes" : "Requested classes"), 1),
						createElementVNode("div", _hoisted_63, [(openBlock(true), createElementBlock(Fragment, null, renderList(decisions.value, (d) => {
							return openBlock(), createElementBlock("button", {
								type: "button",
								key: d.e.code,
								onClick: ($event) => inspect(d.a, d.b)
							}, [createElementVNode("span", null, [createTextVNode(toDisplayString(d.e.label) + " ", 1), d.parent ? (openBlock(), createElementBlock("small", _hoisted_65, "Ancestor")) : createCommentVNode("v-if", true)]), createElementVNode("span", { class: normalizeClass(["badge", unref(tone)(d.token)]) }, toDisplayString(unref(score)(d.token)), 3)], 8, _hoisted_64);
						}), 128))])
					])])) : (openBlock(), createElementBlock("p", _hoisted_66, [_cache[38] || (_cache[38] = createTextVNode("No classes fit these filters. ", -1)), createElementVNode("button", {
						type: "button",
						onClick: resetFilter
					}, "Show all")]))], 64)) : tab.value === "matrix" ? (openBlock(), createElementBlock(Fragment, { key: 8 }, [_cache[40] || (_cache[40] = createElementVNode("div", { class: "line legend" }, [
						createElementVNode("span", { class: "yes" }, "Number · distance"),
						createElementVNode("span", { class: "maybe" }, "? · unresolved"),
						createElementVNode("span", null, "D · contradiction"),
						createElementVNode("span", null, "X · missing coverage"),
						createElementVNode("span", null, "I · incompatible")
					], -1)), createElementVNode("div", _hoisted_67, [createElementVNode("table", _hoisted_68, [createElementVNode("thead", null, [createElementVNode("tr", null, [_cache[39] || (_cache[39] = createElementVNode("th", { scope: "col" }, "Offered ↓ \xA0 Requested →", -1)), (openBlock(true), createElementBlock(Fragment, null, renderList(target.value.entries, (b) => {
						return openBlock(), createElementBlock("th", {
							scope: "col",
							key: b.code,
							title: b.label
						}, toDisplayString(b.code), 9, _hoisted_69);
					}), 128))])]), createElementVNode("tbody", null, [(openBlock(true), createElementBlock(Fragment, null, renderList(results.value.rows.filter((r) => contains(r.entry, term.value)), (r) => {
						return openBlock(), createElementBlock("tr", { key: r.entry.code }, [createElementVNode("th", _hoisted_70, toDisplayString(r.entry.code) + " · " + toDisplayString(r.entry.label), 1), (openBlock(true), createElementBlock(Fragment, null, renderList(target.value.entries, (b) => {
							return openBlock(), createElementBlock("td", { key: b.code }, [createElementVNode("button", {
								type: "button",
								title: r.entry.label + " → " + b.label + " · " + unref(score)(data.value.get(r.entry.code, b.code)),
								"aria-label": r.entry.label + " → " + b.label + " · " + unref(score)(data.value.get(r.entry.code, b.code)),
								class: normalizeClass(unref(match)(data.value.get(r.entry.code, b.code)) ? "yes" : data.value.get(r.entry.code, b.code) === "?" ? "maybe" : ""),
								onClick: ($event) => inspect(r.entry.code, b.code)
							}, toDisplayString(data.value.get(r.entry.code, b.code)), 11, _hoisted_71)]);
						}), 128))]);
					}), 128))])])])], 64)) : tab.value === "peers" || before.value && (!archived.value || pinActive.value) ? (openBlock(), createElementBlock(Fragment, { key: 9 }, [!list.value.length ? (openBlock(), createElementBlock("p", _hoisted_72, toDisplayString(filter.value !== "all" || term.value ? "No results fit these filters." : tab.value === "peers" ? "All self-consistency checks passed." : "All recorded cells agree."), 1)) : (openBlock(), createElementBlock(Fragment, { key: 1 }, [createElementVNode("div", _hoisted_73, [createElementVNode("table", _hoisted_74, [createElementVNode("thead", null, [createElementVNode("tr", null, [
						_cache[41] || (_cache[41] = createElementVNode("th", null, "Offered", -1)),
						_cache[42] || (_cache[42] = createElementVNode("th", null, "Requested", -1)),
						createElementVNode("th", null, toDisplayString(tab.value === "peers" ? "Finding" : "Change"), 1),
						_cache[43] || (_cache[43] = createElementVNode("th", null, "Decision", -1))
					])]), createElementVNode("tbody", null, [(openBlock(true), createElementBlock(Fragment, null, renderList(pageItems.value, (item) => {
						return openBlock(), createElementBlock("tr", { key: JSON.stringify([item.a, item.b]) }, [
							createElementVNode("td", null, toDisplayString(item.a) + " · " + toDisplayString(entry(source.value, item.a)?.label ?? name(before.value.source, item.a)), 1),
							createElementVNode("td", null, toDisplayString(item.b) + " · " + toDisplayString(entry(target.value, item.b)?.label ?? name(before.value.target, item.b)), 1),
							createElementVNode("td", null, toDisplayString(item.issue ?? item.change), 1),
							createElementVNode("td", null, [item.change ? (openBlock(), createElementBlock("span", _hoisted_75, toDisplayString(unref(score)(item.from)) + " → ", 1)) : createCommentVNode("v-if", true), item.token ?? item.to ? (openBlock(), createElementBlock("button", {
								key: 1,
								type: "button",
								class: "link",
								onClick: ($event) => inspect(item.a, item.b)
							}, toDisplayString(unref(score)(item.token ?? item.to)), 9, _hoisted_76)) : (openBlock(), createElementBlock("span", _hoisted_77, "Removed"))])
						]);
					}), 128))])])]), createElementVNode("div", _hoisted_78, [
						createElementVNode("span", null, toDisplayString(page.value * limit + 1) + "–" + toDisplayString(page.value * limit + pageItems.value.length) + " of " + toDisplayString(list.value.length), 1),
						page.value ? (openBlock(), createElementBlock("button", {
							key: 0,
							type: "button",
							onClick: _cache[12] || (_cache[12] = ($event) => page.value--)
						}, "Previous")) : createCommentVNode("v-if", true),
						(page.value + 1) * limit < list.value.length ? (openBlock(), createElementBlock("button", {
							key: 1,
							type: "button",
							onClick: _cache[13] || (_cache[13] = ($event) => page.value++)
						}, "Next")) : createCommentVNode("v-if", true)
					])], 64))], 64)) : createCommentVNode("v-if", true)
				], 64)) : createCommentVNode("v-if", true),
				createElementVNode("dialog", {
					ref_key: "modal",
					ref: modal,
					"aria-labelledby": "audit-title",
					onCancel: withModifiers(close, ["prevent"]),
					onClick: withModifiers(close, ["self"])
				}, [cell.value ? (openBlock(), createElementBlock("article", _hoisted_79, [
					createElementVNode("div", { class: "line" }, [_cache[44] || (_cache[44] = createElementVNode("h3", { id: "audit-title" }, "Pair evidence", -1)), createElementVNode("button", {
						type: "button",
						autofocus: "",
						onClick: close
					}, "Close")]),
					createElementVNode("div", _hoisted_80, [(openBlock(true), createElementBlock(Fragment, null, renderList([cell.value.forward, cell.value.reverse], (value, i) => {
						return openBlock(), createElementBlock("section", { key: i }, [
							createElementVNode("h4", null, toDisplayString(i ? "Reverse" : "Offered → requested"), 1),
							createElementVNode("p", null, toDisplayString(i ? name(target.value, cell.value.b) : name(source.value, cell.value.a)) + " → " + toDisplayString(i ? name(source.value, cell.value.a) : name(target.value, cell.value.b)), 1),
							createElementVNode("span", { class: normalizeClass(["badge", unref(tone)(value)]) }, toDisplayString(unref(score)(value)), 3),
							detail.value ? (openBlock(), createElementBlock("ul", _hoisted_81, [(openBlock(true), createElementBlock(Fragment, null, renderList(detail.value[i ? "reverse" : "forward"].explanations, (text, j) => {
								return openBlock(), createElementBlock("li", { key: j }, toDisplayString(text), 1);
							}), 128))])) : createCommentVNode("v-if", true),
							detail.value?.[i ? "reverseUnproven" : "forwardUnproven"]?.length ? (openBlock(), createElementBlock(Fragment, { key: 1 }, [_cache[45] || (_cache[45] = createElementVNode("strong", null, "Unproven requirements", -1)), createElementVNode("ul", null, [(openBlock(true), createElementBlock(Fragment, null, renderList(detail.value[i ? "reverseUnproven" : "forwardUnproven"], (text, j) => {
								return openBlock(), createElementBlock("li", { key: j }, toDisplayString(text), 1);
							}), 128))])], 64)) : createCommentVNode("v-if", true)
						]);
					}), 128))]),
					archived.value ? (openBlock(), createElementBlock("p", _hoisted_82, "This reference records outcomes only. Use Bundled review to inspect the current rules and reasoning.")) : detailError.value ? (openBlock(), createElementBlock("p", _hoisted_83, toDisplayString(detailError.value), 1)) : !detail.value ? (openBlock(), createElementBlock("p", _hoisted_84, "Reading rule evidence…")) : (openBlock(), createElementBlock(Fragment, { key: 3 }, [createElementVNode("details", null, [createElementVNode("summary", null, "Exact comparison · " + toDisplayString(detail.value.exact.status), 1), createElementVNode("ul", null, [(openBlock(true), createElementBlock(Fragment, null, renderList(detail.value.exact.explanations, (text, j) => {
						return openBlock(), createElementBlock("li", { key: j }, toDisplayString(text), 1);
					}), 128))])]), createElementVNode("div", _hoisted_85, [(openBlock(true), createElementBlock(Fragment, null, renderList([detail.value.source, detail.value.target], (item, i) => {
						return openBlock(), createElementBlock("section", { key: i }, [
							createElementVNode("h4", null, toDisplayString(i ? target.value.title : source.value.title), 1),
							createElementVNode("code", null, toDisplayString(item.code) + " · " + toDisplayString(item.alias), 1),
							createElementVNode("p", null, toDisplayString(item.criteria), 1),
							item.rationale ? (openBlock(), createElementBlock("p", _hoisted_86, toDisplayString(item.rationale), 1)) : createCommentVNode("v-if", true),
							createElementVNode("pre", null, toDisplayString(item.formattedComposition || item.composition), 1)
						]);
					}), 128))])], 64))
				])) : createCommentVNode("v-if", true)], 544)
			]);
		};
	}
};
Audit.__scopeId = "data-v-land-audit";
const style = document.createElement("style");
style.textContent = "\n.audit[data-v-land-audit]{container-type:inline-size;font:14px/1.45 var(--klab-font);color:var(--klab-ink);min-width:0;max-width:100%;padding-block:6px 24px;overflow-wrap:anywhere}\n.audit[data-v-land-audit] *{box-sizing:border-box}\n.line[data-v-land-audit]{display:flex;align-items:center;gap:8px;flex-wrap:wrap}\nh2[data-v-land-audit],h3[data-v-land-audit],h4[data-v-land-audit],p[data-v-land-audit],pre[data-v-land-audit]{margin:0}\nh2[data-v-land-audit],h3[data-v-land-audit]{letter-spacing:-.025em;line-height:1.2}\nh2[data-v-land-audit]{font-size:23px;margin-right:auto}\nh3[data-v-land-audit]{font-size:19px}\nh4[data-v-land-audit],label[data-v-land-audit]{font-weight:600;font-size:13px}\ncode[data-v-land-audit],pre[data-v-land-audit]{font:12px/1.45 var(--klab-mono)}\npre[data-v-land-audit]{white-space:pre-wrap;background:var(--klab-surface-alt);padding:10px}\nbutton[data-v-land-audit],input[data-v-land-audit],select[data-v-land-audit]{font:inherit;line-height:1.35;color:inherit;border:1px solid var(--klab-field-border);border-radius:var(--klab-radius);padding:7px 10px;background:var(--klab-surface);max-width:100%;min-width:0}\nbutton[data-v-land-audit],summary[data-v-land-audit],select[data-v-land-audit]{cursor:pointer}\nbutton[data-v-land-audit]{font-weight:600}\nbutton[data-v-land-audit]:disabled,select[data-v-land-audit]:disabled{opacity:.55;cursor:default}\nbutton[data-v-land-audit]:not(:disabled):hover{background:var(--klab-selection);color:var(--klab-action)}\nbutton[data-v-land-audit]:focus-visible,select[data-v-land-audit]:focus-visible,input[data-v-land-audit]:focus-visible,summary[data-v-land-audit]:focus-visible,.scroll[data-v-land-audit]:focus-visible{outline:2px solid var(--klab-action);outline-offset:2px}\n.link[data-v-land-audit]{border:0;padding:2px;background:none;color:var(--klab-action);text-decoration:underline;text-underline-offset:2px}\n.caption[data-v-land-audit],.muted[data-v-land-audit],.explain[data-v-land-audit],small[data-v-land-audit],.baseline p[data-v-land-audit]{font-size:13px;color:var(--klab-muted)}\n.caption[data-v-land-audit]{margin:10px 0 16px;justify-content:space-between}\n.caption details[data-v-land-audit]{max-width:100%}\n.caption details[open][data-v-land-audit]{width:100%}\n.fine[data-v-land-audit]{display:grid;gap:4px;padding-block:10px}\n.tabs[data-v-land-audit]{gap:4px;border-bottom:1px solid var(--klab-border)}\n.tabs button[data-v-land-audit]{border:0;border-bottom:3px solid transparent;border-radius:0;background:none;color:var(--klab-muted);padding:10px 14px}\n.tabs button[aria-pressed=true][data-v-land-audit]{border-bottom-color:var(--klab-action);color:var(--klab-action)}\n.selectors[data-v-land-audit]{display:grid;grid-template-columns:minmax(0,1fr) auto minmax(0,1fr);align-items:end;gap:12px;margin:16px 0}\n.selectors label[data-v-land-audit]:only-child{grid-column:1/-1}\n.selectors select[data-v-land-audit]{display:block;width:100%;margin-top:5px;font:15px var(--klab-font);text-overflow:ellipsis}\n.swap[data-v-land-audit]{font:20px/1 var(--klab-font);border-color:transparent;background:none}\n.metrics[data-v-land-audit]{display:grid;grid-template-columns:repeat(4,1fr);gap:1px;border:1px solid var(--klab-border);background:var(--klab-border);border-radius:6px;overflow:hidden;margin-bottom:16px}\n.metrics div[data-v-land-audit]{display:grid;gap:1px;padding:12px 16px;background:var(--klab-surface);font-size:13px;color:var(--klab-muted)}\n.metrics b[data-v-land-audit]{font-variant-numeric:tabular-nums;font-size:23px;font-weight:600;letter-spacing:-.03em;color:var(--klab-ink)}\n.metrics .no b[data-v-land-audit],.metrics .yes b[data-v-land-audit]{color:inherit}\n.empty[data-v-land-audit],.baseline[data-v-land-audit]{padding:18px;background:var(--klab-surface-alt);border-radius:var(--klab-radius);margin:14px 0}\n.baseline strong[data-v-land-audit]{margin-right:auto}\n.baseline p[data-v-land-audit],.baseline div+p[data-v-land-audit]{margin-top:6px}\n.tools[data-v-land-audit]{margin:16px 0}\n.tools input[data-v-land-audit]{flex:1;min-width:min(100%,160px);max-width:300px}\n.tools .muted[data-v-land-audit],.pagination span[data-v-land-audit]{margin-right:auto}\n.segment[data-v-land-audit]{gap:0;flex-wrap:nowrap}\n.segment button[data-v-land-audit]:first-child{border-radius:var(--klab-radius) 0 0 var(--klab-radius)}\n.segment button[data-v-land-audit]:last-child{border-radius:0 var(--klab-radius) var(--klab-radius) 0;margin-left:-1px}\n.segment [aria-pressed=true][data-v-land-audit]{color:var(--klab-action-ink);background:var(--klab-action);border-color:var(--klab-action)}\n.workspace[data-v-land-audit]{display:grid;grid-template-columns:minmax(0,1fr) clamp(284px,32%,380px);gap:18px;align-items:start}\n.tiles[data-v-land-audit]{display:grid;grid-template-columns:repeat(auto-fill,minmax(min(100%,148px),1fr));gap:10px}\n.tile[data-v-land-audit]{border:1px solid var(--klab-border);padding:10px;display:grid;grid-template-rows:auto auto 1fr;gap:3px;align-items:start;text-align:left;border-radius:7px}\n.tile.gap[data-v-land-audit]{border-color:var(--klab-danger);background:var(--klab-danger-bg)}\n.tile[aria-pressed=true][data-v-land-audit]{border-color:var(--klab-action);box-shadow:inset 0 0 0 1px var(--klab-action);background:var(--klab-selection)}\n.tile strong[data-v-land-audit]{font-size:14px;line-height:1.25;font-weight:600}\n.upper[data-v-land-audit],aside .line[data-v-land-audit],article>.line[data-v-land-audit]{justify-content:space-between}\n.upper code[data-v-land-audit]{white-space:nowrap;overflow:hidden;text-overflow:ellipsis;min-width:0;flex:1}\n.art[data-v-land-audit]{display:block;width:100%;max-width:180px;justify-self:center}\n.art[data-v-land-audit] svg{display:block;width:100%;height:auto}\n.badge[data-v-land-audit],.legend span[data-v-land-audit]{display:inline-block;font-size:12px;font-weight:600;line-height:1.5;padding:2px 7px;border-radius:var(--klab-radius);font-variant-numeric:tabular-nums}\n.upper .badge[data-v-land-audit]{min-width:24px;text-align:center;border-radius:20px}\naside[data-v-land-audit]{background:var(--klab-surface);border:1px solid var(--klab-border);padding:16px;display:grid;gap:10px;border-radius:7px;position:sticky;top:10px;min-width:0;max-height:calc(100vh - 28px);overflow:auto}\naside p[data-v-land-audit]{font-size:13px}\n.warning[data-v-land-audit]{color:var(--klab-danger)}\naside h4[data-v-land-audit]{margin-top:8px}\n.decisions[data-v-land-audit]{overflow:auto;max-height:55vh}\n.decisions button[data-v-land-audit]{display:flex;width:100%;gap:8px;align-items:center;justify-content:space-between;padding:10px 1px;text-align:left;border:0;border-top:1px solid var(--klab-border);font-weight:400;border-radius:0;font-size:13px}\n.decisions button[data-v-land-audit]:focus-visible{outline-offset:-2px}\n.decisions small[data-v-land-audit]{display:block;font-size:12px}\n.decisions .badge[data-v-land-audit]{flex-shrink:0;max-width:50%}\n.scroll[data-v-land-audit]{overflow:auto;max-height:68vh}\ntable[data-v-land-audit]{width:100%;border-spacing:0;isolation:isolate;text-align:left;font-size:13px}\ntd[data-v-land-audit],th[data-v-land-audit]{background:var(--klab-surface);padding:8px;border-bottom:1px solid var(--klab-border)}\nth[data-v-land-audit]{font-weight:600;background:var(--klab-surface-alt)}\nthead th[data-v-land-audit]{position:sticky;top:0;z-index:2}\n.matrix th[data-v-land-audit]:first-child{position:sticky;left:0;min-width:165px;max-width:200px;border-right:1px solid var(--klab-border);z-index:1}\n.matrix thead th[data-v-land-audit]:first-child{z-index:3}\n.matrix th[data-v-land-audit]:not(:first-child){max-width:124px;min-width:36px;font:12px var(--klab-mono);text-align:center}\n.matrix td[data-v-land-audit]{padding:1px}\n.matrix button[data-v-land-audit]{border:0;border-radius:0;width:100%;min-height:34px;padding:4px;font:13px var(--klab-mono);color:var(--klab-muted)}\n.matrix button[data-v-land-audit]:focus-visible{outline-offset:-2px}\n.summary[data-v-land-audit]{margin:12px 0;min-width:540px}\n.summary th[data-v-land-audit]:not(:first-child){font:600 13px var(--klab-font);min-width:100px}\n.summary td[data-v-land-audit]{text-align:center}\n.summary button[data-v-land-audit]{font:13px var(--klab-font);min-height:74px;padding:8px}\n.summary strong[data-v-land-audit],.summary span[data-v-land-audit]{display:block}\n.summary strong[data-v-land-audit]{font-size:16px}\n.legend[data-v-land-audit]{margin:12px 0}\n.issues[data-v-land-audit]{min-width:550px}\n.pagination[data-v-land-audit]{margin-top:10px}\ndialog[data-v-land-audit]{border:none;border-radius:8px;padding:0;width:min(820px,94vw);max-width:94vw;max-height:90vh;background:var(--klab-surface);color:var(--klab-ink);box-shadow:var(--klab-shadow)}\ndialog[data-v-land-audit]::backdrop{background:var(--klab-overlay)}\narticle[data-v-land-audit]{padding:22px}\narticle>.line[data-v-land-audit]{padding-bottom:10px}\n.pair[data-v-land-audit]{display:grid;gap:20px;grid-template-columns:1fr 1fr;margin-block:14px}\n.pair section[data-v-land-audit]{min-width:0;display:grid;gap:8px;align-content:start;border-top:1px solid var(--klab-border);padding-top:12px}\n.pair .badge[data-v-land-audit]{justify-self:start}\nul[data-v-land-audit]{padding-left:18px;margin:4px 0}\n.audit .yes[data-v-land-audit]{color:var(--klab-success);background:var(--klab-success-bg)}\n.audit .maybe[data-v-land-audit]{color:var(--klab-warning);background:var(--klab-warning-bg)}\n.audit .no[data-v-land-audit]{color:var(--klab-danger);background:var(--klab-danger-bg)}\n.sr[data-v-land-audit]{position:absolute;height:1px;width:1px;overflow:hidden;clip-path:inset(50%)}\n@container(max-width:720px){\n.workspace[data-v-land-audit]{grid-template-columns:1fr}\naside[data-v-land-audit]{position:static;max-height:none}\n.tiles[data-v-land-audit]{max-height:46vh;overflow:auto;padding:2px;grid-template-columns:repeat(auto-fill,minmax(min(100%,134px),1fr))}\n.heading h2[data-v-land-audit]{flex-basis:100%}\n.tabs button[data-v-land-audit]{padding:9px 7px}\n.metrics div[data-v-land-audit]{padding:10px}\n.metrics b[data-v-land-audit]{font-size:20px}\n}\n@container(max-width:540px){\n.selectors[data-v-land-audit]{grid-template-columns:1fr auto;gap:6px}\n.swap[data-v-land-audit]{grid-row:1/3;grid-column:2;align-self:center}\n.metrics[data-v-land-audit]{grid-template-columns:1fr 1fr}\n.tools input[data-v-land-audit]{max-width:none}\n.tabs[data-v-land-audit]{display:grid;grid-template-columns:repeat(auto-fit,minmax(104px,1fr))}\n.matrix th[data-v-land-audit]:first-child{min-width:110px}\n}\n@media(max-width:620px){.pair[data-v-land-audit]{grid-template-columns:1fr}article[data-v-land-audit]{padding:14px}}\n";
document.head.appendChild(style);

//#endregion
export { Audit as default };