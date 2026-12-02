# Land-cover mediation in a live Reasoner

The test loads one LAND binding for CORINE 2018, MODIS MCD12Q1 Collection 6.1 IGBP and ESA WorldCover
2021 v200. All three share the same reference patch, reference year and binding policy. Each scheme
has its own codelist namespace under that binding. The class guides document the interpretations
that produced these results. [CORINE](CORINE.md) · [IGBP](IGBP.md) · [WorldCover](WORLDCOVER.md)

## Cross-classification results

These are directional comparisons on the **same footprint**. The question for each row is whether
the candidate satisfies every required criterion of the target. An HTTP client submits the
**target first**, followed by the candidate, to `POST /api/v1/distance`.

| Candidate | Target | Reasoner HTTP distance | LAND decision | Reason |
| --- | --- | ---: | --- | --- |
| CORINE 111 · Continuous urban fabric | IGBP 13 · Urban and built-up lands | 50 | Compatible, distance 1 | A continuous residential fabric with more than 80% impervious cover meets the IGBP minimum of 30%. |
| IGBP 13 · Urban and built-up lands | CORINE 111 · Continuous urban fabric | −50 | Unknown | At 30% sealing, a patch can satisfy IGBP without proving continuity, residential use or the CORINE threshold. |
| CORINE 335 · Glaciers and perpetual snow | WorldCover 70 · Snow and ice | 50 | Compatible, distance 1 | Both require perennial snow or ice. The CORINE prototype also requires at least 50% cover at seasonal minimum for the mixed-rock delineation. |
| CORINE 131 · Mineral extraction sites | WorldCover 50 · Built-up | −50 | Incompatible | CORINE requires a mineral working. The WorldCover built-up rule explicitly excludes one. |
| CORINE 313 · Mixed forest | IGBP 5 · Mixed forests | −50 | Unknown | CORINE measures broad-leaved and coniferous shares. IGBP measures evergreen and deciduous shares. One pair of measurements does not establish the other. |

The HTTP values are the stock Reasoner matcher's integers. For these standalone identity heads it
scales a LAND refinement distance of 1 to 50. A negative result declines the candidate. The runner
also requests the typed decision and explanation directly from the **same serving actor**, which
distinguishes insufficient evidence from a contradiction. The JSON report preserves both.

On 30 November 2026 the test resolved **44 CORINE, 17 IGBP and 11 WorldCover aliases** as distinct
authority identities. All 72 returned HTTP self-distance zero. The second candidate was rejected
with `Unresolved or unsatisfiable concept: landcover:ContinuousCoverage`. The five cross-scheme
results above came from the surviving actor. The packaged component's SHA-256 was
`5449cc782a0381f9f0c0aed40e24b9e3c81d65d928c7c21e2edaf7f7b0da1d67`.

On 1 December 2026 the serving actor verified the lexical roots of all 106 landcover predicates,
the 71 enclosing-parent relationships and the seven additional parents declared with `is`.
All 72 aliases again returned self-distance zero, and the five cross-classification comparisons
gave the results in the table. The runner records the hierarchy checks in `results.json` under
`landcoverHierarchy`.

### Worldview calibration of impervious cover

The original five catalog comparisons gave the same decisions with both the default
`PROVEN_ONLY` policy and the calibrated test binding. The latter sets `admission: "ALPHA_CUT"`,
`admissionAlpha: 0.5` and a half-width of 0.10 for `landcover:ImperviousFraction` in unit `"1"`.
The runner also submits two synthetic residential-fabric rules to the live resolution and distance
routes. Both use the composition, residential qualification and measurement support of CORINE 111.
Only the lower endpoint changes.

| Target | Candidate minimum (inclusive) | LAND decision and distance | HTTP distance |
| --- | ---: | --- | ---: |
| CORINE 111, more than 80% | 75% | `COMPATIBLE`, 50 | 2500 |
| CORINE 111, more than 80% | 74.99% | `UNKNOWN`, −1 | −50 |

Both candidates share some measurements with CORINE 111, giving symmetric overlap 1. The 75%
candidate fits down to its own lower bound at alpha 0.5. The 74.99% candidate includes values
outside that cut. The JSON report records the two decisions under `thresholdCalibration`.
The original catalog identities and their five cross-classification comparisons are also tested.
Equivalent policy settings and the exact observation rule are in the [language reference](../../README.md#calibrating-published-thresholds).

## Test worldview and service boundary

The runner parses three ontology documents through the worldview parser and language adapter.

* The [test root](../../tools/landcover-live/imod.kwv) supplies the core aliases needed by the proposed vocabulary.
* The [landcover ontology](../../src/main/resources/vocabularies/landcover.kwv) supplies the arrangements,
  materials, traits and measurements. Each numeric quality declares its unit and describes the patch.
* The [binding ontology](../../tools/landcover-live/landtest.kwv) declares `landtest:CoverType`,
  selects all three catalog revisions and assigns their namespaces.

The run uses the real Resources authority validator with the descriptor of a locally installed
PF4J component. A private Reasoner compiles the worldview, validates the rules and captures the
configured authority. The runner writes the capture to disk and reads it back. An independent
Reasoner actor restores the component and catalog snapshot, rechecks the rules against its own OWL
hierarchy and measurement service, and passes the normal candidate consistency and document checks.
The Resources validator runs in-process. Shared Resources, the Hub and external GIS datasets are
outside this fixture.

The serving Reasoner publishes the restored worldview with an empty local LAND plugin registry.
The test requests `public/ui/config` from its production dashboard controller, finds **Catalogs** and
**Crosswalking**, and fetches both JavaScript modules anonymously from the advertised URLs. It
checks the bytes against the packaged tools and checks that a different archive hash and an
undeclared filename both return HTTP 404. The browser uses that live manifest and those modules.
It also simulates opening the dashboard before publication and checks that Crosswalking appears on refresh.

On 2 December 2026 the original dashboard code returned an empty `authorityPages` list with LAND
bound and the current component in the accepted capture. Replaying the same LAND archive with the
corrected Reasoner returned `catalogs` and `crosswalking`. Both advertised module URLs returned
HTTP 200. This comparison used the same test worldview and an empty serving plugin registry.

The authenticated loopback service exposes the production resolution and search controllers. For each of the three catalog
IDs it submits the same `/api/v1/authority/search` query as **Find classes** and checks the total.
For each YAML entry the client posts the qualified alias as plain text to
`/api/v1/resolve/concept`, deserializes the returned authority identity and posts the pair of
identity objects as JSON to `/api/v1/distance`. A separate candidate reuses the same capture with
`landcover:ContinuousCoverage` removed. The serving actor continues to answer the catalog requests
after the second candidate is rejected.

On 2 December 2026 a browser opened the packaged **Catalogs** page against the loopback Reasoner.
**Find classes** returned 44 CORINE identities, 17 IGBP identities and 11 WorldCover identities
through the common **Search** page. The second CORINE page showed matches 21–40. The read-only
**Codelists** view used the same LAND binding.

The writable browser fixture uses a disposable Git remote and an independent reader. It
renamed the CORINE namespace to `land.cover` and the catalog to `corine-reviewed`.
**Find classes** returned results under the published name. Two browser tabs retained CORINE
on opposite axes and recovered the edited CORINE 111 / IGBP 13 equivalence with distance
zero in both directions. The local mediation settings survived the rename.

The authenticated `POST /api/v1/authority/LAND/preview/crosswalking` endpoint serves the matrix and its cell explanations. The runner checks CORINE 111 against IGBP 13, CORINE 335 against WorldCover 70, and CORINE 131 against WorldCover 50 in both directions. It submits a local admission alpha of 0.625 and verifies that a fresh read still returns the worldview policy. The report records both verdicts and the exact evidence under `crosswalking`.

The browser edit test gives its two disposable class interpretations the same composition and impervious-cover minima of 0.80 and 0.30. Saving 0.30 for the first class in **Codelists** changes the cell from a one-way match to equivalence in both tabs. The explanation reports distance zero in both directions. The original tab retains its local admission alpha of 0.625, including when a response from before the edit arrives late.

Each ontology compilation validates the selected rules once per binding. The actor retains
the admitted catalog's satisfiable concepts for later comparisons. Before retaining these
proofs, five repetitions of the five HTTP comparisons issued 265 OWL satisfiability queries.
The final run issued 25, one per request for normal Reasoner eligibility. Both runs recorded
zero additional reasoner creations, flushes and entailment queries on this workload. The median
five-request batch went from 84 ms to 44 ms on this machine. The final producer and disk capture
took 19.5 seconds and the independent accepted actor took 13.2 seconds. Windows reported transient
writes to the optional identity answer cache, which used its memory fallback. The configured
snapshot round trip and all asserted HTTP results succeeded.

## Repeat the run

Use JDK 21, Maven, Python 3 and sibling checkouts of this component and `klab-services` with the
`WorldviewBoundAuthority` integration. LAND's compile-time `klab.core.services` dependency must
include `WebUiConfiguration.Builder.authorityPage`. Start in the LAND checkout. The commands below are PowerShell.
Maven can run with `-o` when all dependencies are present locally.

```powershell
$land = (Get-Location).Path
$services = (Resolve-Path ../klab-services).Path
Push-Location $services
.\mvnw.cmd -pl klab.services.reasoner.server,klab.services.resources -am -Pwebui -DskipTests package
Pop-Location

$apiJar = Join-Path $services 'klab.core.api/target/klab.core.api-1.0.0-SNAPSHOT.jar'
mvn "-Dklab.api.jar=$apiJar" package
$classpath = Join-Path $land 'target/land-server-classpath.txt'
mvn -f "$services/klab.services.reasoner.server/pom.xml" dependency:build-classpath "-DincludeScope=runtime" "-Dmdep.outputFile=$classpath"
python tools/landcover-live/run.py --services "$services" --classpath "$classpath"
```

Add `--browser` to exercise the packaged Crosswalking page in headless Edge using the sibling dashboard's Vite and Playwright dependencies. The browser test opens cells, changes the policy, pages through the matrix and exercises full-page mode at desktop and mobile widths. Its edit scenario uses the Codelists form, a disposable Git repository and separate reader and writer mirrors under the test output directory.

The [runner](../../tools/landcover-live/run.py) pins local copies of the host JARs and component,
checks the packaged catalogs and vocabulary against the source, and starts a JVM with private
service data under `target/lc-*`. The port is assigned by the OS. The process closes the listener
and prints the path to `results.json` on success. The [HTTP assertions](../../tools/landcover-live/LandCoverLive.java)
run against references obtained from the service.

## Compatibility with the established `imod` worldview

The [compatibility runner](../../tools/landcover-live/compare_imod.py) accepts the Resources
`GET /api/v1/list/WORLDVIEW` export, a verified persistent authority `catalog.json`, the ODO
file corresponding to the worldview's declared import, and the API and Reasoner JARs built from
the unmodified services revision. It copies the inputs and starts separate baseline and modified
Reasoner processes. Both use the same component archives, captured provider answers, ontology
documents, observation strategies and HTTP requests. All inputs can be supplied locally.

```powershell
python tools/landcover-live/compare_imod.py `
    --worldview "$worldviewExport" --capture "$authorityCapture" --odo "$declaredOdoFile" `
    --baseline-api "$baselineApiJar" --baseline-reasoner "$baselineReasonerJar"
```

The program re-runs the Resources authority validator on the exported documents with the
descriptors from the verified capture. The report retains the original Resources discovery
diagnostics and compares each admitted authority's canonical identity, display label, parents,
root membership and HTTP self-distance. It also checks the authored Human and Water
equivalences, the M49 mapped identity for Spain, the WRB Luvisol codelist alias and the
existing CORINE source hierarchy. Each build must pass independently, then the launcher compares
the two reports and records its JAR hashes in `comparison.json`.

The comparison on 30 November 2026 used services revision `a90f1c0bc8b8` for the baseline.
Both Reasoners admitted **26 ontologies, two strategy documents and seven authority bindings**.
They agreed on every published alias across the nine codelist namespaces.

| Established binding | Comparison on the two Reasoners |
| --- | --- |
| TAXA | Homo sapiens resolved with the same parent and the authored `society:Human` equivalence. The species and genera working lists were empty in this capture. |
| CHEM (PubChem) | Water, CID 962, retained its three direct parents and its `chemistry:Water` equivalence. |
| WRB | All 32 soil-group aliases matched. `soil.groups:Luvisol` and `WRB:LV` resolved to the same identity. |
| UN.M49 | Spain resolved with the same three parents and mapped to `geography:M49SelfGoverningIdentity`. |
| UN.ICC | Wheat resolved with the same canonical URI, parent and crop-type root. |
| LAND, entry-only | All eight source aliases matched. Continuous urban fabric retained distance 50 to the Urban fabric target. |
| ECOSYSTEM, entry-only | All 69 GET and EUNIS aliases matched. The editable working list was empty in this capture. |

The live Resources export reported `Missing authority provider descriptor` for WRB and included six
discovered bindings. The installed persistent capture contained five provider archives covering all
seven declarations, including WRB. Both runs supplied these same verified descriptors to the
Resources validator and kept the exported ontology and strategy documents intact. Tests used
captured TAXA and PubChem answers. The complete before-and-after reports matched, including roots,
labels, parent URNs, every published alias and its canonical value.

| Replayed input | SHA-256 or revision |
| --- | --- |
| Resources WORLDVIEW response | `c811ad58f259e04e7fe753d2164c9376cd545f021a58c29794fd59a1edee58fb` |
| Persistent authority catalog revision | `64de0f8895f95c341459973eb9c7e252dffa10052151f95a5716a03594db1fe1` |
| Declared ODO 0.2.2 bytes | `008d603a91eb345c4c4e69e8a90267c0f74d39f56a24373e5e9cc5ba251ea549` |

The final builds passed 129 LAND tests and 93 Reasoner authority tests. The latter include
ordinary and staged bindings in the same registry, failed-bridge release, configured snapshot
replay and long escaped authority terminals. A broader Reasoner run also exposed five ODO fixture
failures. All five reproduced on the unmodified revision because the fixtures expect release 0.2.2 while
reading the bundled 0.2.3 document. The `imod` comparison supplied the exact declared 0.2.2 bytes.
