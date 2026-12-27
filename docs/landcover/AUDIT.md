# LAND audit in the Reasoner dashboard

Open **Authorities → LAND → Audit**. The tab is part of the authority component and uses the signed-in dashboard session. It reads the same directional decisions as the provider. No diagram, class label, code prefix or browser-side similarity score determines a match.

## Choose a rule source

To try a change to any executable class, open **Coverage → Edit & test rule**. The [rule editing guide](../RULE_EDITING.md) explains how to check a threshold, find unintended overlaps and review publication.

| Selection | What the view measures | When the result changes |
| --- | --- | --- |
| Accepted binding | Native definitions and the comparison policy accepted by Reasoner | After a new binding is accepted or revalidated |
| Repository preview | Definitions supplied by Reasoner for the selected catalogs, falling back to the corresponding seed when an override was removed | After a published revision becomes available to the binding. A named profile can pin that revision to an accepted generation |
| Bundled review | Executable land-cover catalogs in this provider archive, including the shared requests and independent US NLCD candidate, validated against the current worldview and policy | After a component or worldview change |
| Frozen Stage 6 + NLCD | The original 19 measured directions, 16,720 cells, from the pinned evidence | Only by an explicit reference rebuild |

The local `imod` LAND source selects CORINE, MODIS IGBP, ESA WorldCover, shared dependencies (`land.dependencies`) and US legacy NLCD (`land.nlcd.us`). A running Reasoner can still have an earlier binding. The accepted catalog list shows what was actually admitted. For repository-backed aliases, the matching repository document must contain the namespaces and entry codes. An omitted definition uses the installed rule. See the [five-catalog review](PILOT_REVIEW.md) for the updated baseline and integration checks.

**Bundled review** compares the packaged seeds without repository overrides or later runtime registrations. The review does not install a catalog, change a codelist or grant a model a new identity. It can fail validation if the worldview lacks a required concept. The frozen measurements are also available when the provider is installed without a binding.

Choose a `RULES` binding. The same module serves the [ECOSYSTEM explorer](../ecosystems/AUDIT.md) with its own inventories and membership policy. Each binding is evaluated separately. `ENTRY_ONLY` bindings and draft legends without executable rules do not participate. For policy experiments or harmonized profiles, use **Crosswalking**.

## Read the results

**Dependencies** counts supporting classes per shared request and source catalog. Use the filter to isolate requests supported by a single inventory, multiple inventories or none. Select a count to open that request in Coverage. A class can satisfy several requests, so its contribution to total coverage is counted once and its matches individually. **Export CSV** here saves the full support table.

* **All catalogs** evaluates each pair in both directions on demand. A row offers classes, a column requests them. A fraction counts distinct offered classes with at least one match, while the match count includes every satisfied request. Open a diagonal cell to see the self-consistency checks. Off-diagonal cells open Coverage. A missing historical measurement is explicitly marked.
* **Coverage** keeps that direction fixed. Switch between offered and requested tiles to see uncovered sources or unserved requests. Choose a tile to see the matching classes, then select any decision to inspect both directions, the compositions, criteria and unmet requirements. More specific satisfied requests come first. The ancestor marker identifies a broader request also met by the same source. The illustrations are navigation aids, with a neutral fallback for new codes.
* **Self-consistency** requires zero self-distance. In flat classifications it also requires an explicit refusal in every other direction. An unresolved comparison fails that test. For a hierarchy, every declared ancestor must be reached at positive distance and every other admission fails. Unrelated requests can overlap. A missing ancestor in a cross-catalog match is reported separately.
* **Matrix** exposes every cell and its explanation. Numbers are accepted distances. `D` indicates a contradiction, `X` indicates missing required coverage, `I` another explicit incompatibility and `?` an unresolved decision. Refusals on incomplete evidence must not be reported as logical contradictions.
* **Changes** aligns decisions by the provider catalog ID and original source code. It shows added or removed cells, new or lost matches, changed distances and other decision changes. A new match between peers can be a regression. The default comparison uses the frozen evidence. **Pin current pair** keeps one temporary comparison in memory across refreshes. Clearing it or leaving the workspace releases the pin. A changed class label alone does not count as a changed decision. Use the revision and policy details when attributing a difference.

**Export CSV** saves the full selected matrix with both decisions, findings and provenance, regardless of filters. From All catalogs it saves the overview. No local policy or private rule is sent to a published Site. The separate Sites remain historical snapshots.

## Current five-catalog checks

Compare the accepted rules with the frozen reference. The [updated run](PILOT_REVIEW.md) has 239 matches, covers all 92 source entries and exercises all 48 requests. NLCD serves 17 requests through 51 matches. All 380 directions between different NLCD entries refuse mediation. The 25 catalog pairs were checked again against the published LAND document.

## Stage 7 local verification

The offline provider run used the Stage 6 candidate vocabulary and complete coverage, with the five packaged catalogs. All 19,600 directed cells were measured. All 16,720 previously recorded decisions, including distances, agreed. All 140 self-distances were zero. There were 53 declared strict inclusions and no missing ancestor matches.

| Offered | Classes reaching at least one LAND request | Requests served out of 48 | Matches | Failed peer checks |
| --- | ---: | ---: | ---: | ---: |
| CORINE | 44 / 44 | 43 | 89 | 0 |
| MODIS IGBP | 17 / 17 | 21 | 62 | 0 |
| ESA WorldCover | 11 / 11 | 25 | 36 | 0 |
| US NLCD | 17 / 20 | 16 | 41 | 23 |

The six new measurements compare source legends directly. Each number below counts directed class pairs. These measurements do not extend the frozen reference.

| Other legend | NLCD → other | Other → NLCD |
| --- | ---: | ---: |
| CORINE | 0 | 8 |
| MODIS IGBP | 1 | 10 |
| ESA WorldCover | 2 | 5 |

To reproduce the historical open questions, select **Frozen Stage 6 + NLCD**, offer NLCD and request LAND dependencies. Filter to **Uncovered only** for codes 21, 22 and 23. In **Self-consistency**, filter to **Admitted peer** for 51 → 52 at distance 3 and 72 → 71 at distance 1. The other 21 failed directions are unresolved. See [the independent transfer](NLCD.md). The current bundled rules incorporate the subsequent fixes.

## Updating the explorer

Reasoner loads the UI from the component archive accepted with the worldview. Replacing a loose module or installing another archive beside an existing accepted binding does not update that binding. Rebuild and admit a matching component through the normal Resources and Reasoner workflow for provider changes. The current binding uses named profiles, so a repository refresh may still return the captured definitions. Repository access is managed by the host and a failed repository read can prevent a preview.

The module reads catalog IDs, labels, parent links, aliases and editions from the provider. A new selected executable catalog appears without a browser code change. To include a new packaged candidate in Bundled review, add it to the provider's executable seeds or its explicit review list. Add an illustration only if useful. Keep the historical snapshot independent of the evolving catalog files.

The read-only route is `POST api/v1/authority/{localId}/preview/audit`. Use `describe` to obtain the catalog list, revision, policy fingerprint and window sizes. Supply that revision and the two provider IDs on `audit` and `detail`. The two optional flags `published` and `bundled` are mutually exclusive. The provider chooses the policy. Each window contains at most 12 offered rows by 48 requested columns. The reverse value in a cell describes the opposite direction for that same pair. The browser transposes it when reversing the axes.

A manual refresh, returning to the tab, focusing the window and matching definition-save notifications check the descriptor again. A new binding, revision, catalog descriptor or policy invalidates previous results. A conflicting window discards the entire calculation and retries once. A failed check displays the error without presenting stale counts as current.

## Build and check

Run from the authority checkout with the dashboard's Node dependencies installed. Set `KLAB_DASHBOARD_UI` to the dashboard directory when `../klab-services/klab.core.services/src/main/webui` is elsewhere. The generated module is checked in so normal authority builds do not need Node. Vue is supplied by the host.

```sh
node tools/build-audit.mjs
node tools/build-audit.mjs --check --preview
node --test tools/test-audit.mjs
python tools/build-audit-reference.py /path/to/imod --check
mvn "-Dtest=LandDashboardTest,AuditPreviewTest" "-Dland.ontology=/path/to/imod/src/land.kwv" test
mvn package
```

The optional `--preview` flag writes `target/land-audit.html`, a self-contained copy of the unbound tab with the frozen measurements. It uses no service and cannot recalculate rules.

Omit `--check` from the Python command only to regenerate the reference from the original evidence. It verifies the pinned records before writing. Do not refresh it from the candidate under test. The current US transfer test needs the revised land ontology. The small prototype vocabulary lacks `land:AgriculturalUse`.

These checks measure class mediation. They do not establish that the resolver can discover a particular model or that a dependent model consumes the correct observed code. Those integration probes remain distinct in the [mediation plan](MEDIATION_PLAN.md).
