# ECOSYSTEM audit in the Reasoner dashboard

Open **Authorities → ECOSYSTEM → Audit** on a Reasoner that has accepted the IMOD `RULES` binding and the matching component. Choose **Accepted binding** to inspect what the loaded worldview uses. The same module serves the [LAND audit](../landcover/AUDIT.md). Each authority has its own catalog set, policy and revision. Comparisons stay within the selected authority.

## Find a dependency that several inventories can supply

1. Open **Dependencies**. Each row represents one shared request. Each inventory column counts the classes that can supply it. The totals count each covered source class once. A source satisfying three requests adds three directed matches.
2. Select **Multiple catalogs**, **One catalog only** or **Unserved only** to see how portable a request is in the selected binding. Search by label, code or alias. Select any count, including a zero, to open the corresponding **Coverage** view. Select an inventory heading to inspect all of its classes.
3. For example, search for `MarineSeagrass`. GET M1.1 and EUNIS MA522, MA623 and MB522 supply this request. The broader `SeagrassHabitat` also accepts MB252. The latter class permits remnant bed structures. A model requiring living seagrass needs the narrower request.
4. In **Coverage**, switch between **Offered** and **Requested** to find uncovered classes or unserved requests. A parent link follows the classification hierarchy. Select a decision to inspect both directions, the actual criteria, source note and unmet requirements.

**All catalogs** evaluates each catalog pair in both directions on demand. A row offers classes to the column's requests. The main fraction counts offered classes with at least one authorized match. The shared request count gives the number of dependencies for which both inventories have witnesses. The witnesses can be different classes. Select a diagonal cell to check a single classification.

## Compare native membership and evidence

A request for a native class accepts that class or a declared source descendant in its edition. Positive evidence alone cannot establish that an observation belongs to another inventory. Explicitly contradictory requirements can rule out membership. A dependency asks only for the evidence in its definition. A zero distance to a dependency establishes a full fit in that direction and preserves the source identity.

**Class membership** shows provider decisions. **Rule evidence** compares the underlying modeled diagnoses, which may omit parts of the authoritative class definition. Both **Coverage** and **Matrix** offer this switch for two native catalogs. In the matrix, numbers denote distances in the selected view. `D` indicates contradiction, `?` an unresolved decision, `X` **No match** because required coverage is missing and `I` another explicit incompatibility. Both axes can be filtered and paged independently.

* Offer EUNIS marine MA522 and request GET M. The coastal seagrass class supplies the marine finding. Its membership in the GET realm remains unresolved.
* Offer GET M1.1 and request EUNIS marine MA522. Filter each axis in **Matrix** and select their intersection. Choose **Compare shared requests** in the decision dialog. The classes satisfy five common requests. The most specific is Marine seagrass. GET supplies shelf bed evidence. MA522 supplies littoral bed, seagrass on sand and coastal littoral evidence. The dialog removes broader ancestors within each group separately.
* Select **Changes** and **Pin current pair** to compare a later revision with the current one. Membership and evidence changes are listed separately. The pin lasts for this workspace. The Stage 6 and NLCD reference belongs to LAND only.

## Investigate disjointness

In **Self-consistency**, choose a native inventory and use the findings filter.

| Finding | What to check |
| --- | --- |
| Membership failures | Self-distance must be zero. Every declared ancestor must be reached at positive distance. An unrelated positive admission is a failure. |
| Evidence containments | Does one entry meet the entire modeled diagnosis of another in the same inventory, outside self and declared ancestor directions? Review any such pair even when the source identity policy prevents membership. |
| Unresolved memberships | The evidence cannot establish or exclude this membership. The reverse of a strict source inclusion may also be unresolved. These cases are open questions about disjointness. |
| Contradictions | A required finding conflicts with an explicit exclusion. Each direction is counted separately. |
| Stage 11 review | For the terrestrial inventory, re-evaluate the [original 76 directions](EUNIS_REVIEW_QUEUE.md). Only the [offered and requested codes](../../src/main/webui/eunis-review.json) are pinned. The current binding supplies every decision. |
| Still unresolved in review | Restrict those 76 directions to the ones that remain unknown in this revision. Open a pair for its Stage 14 source notes and use either edit button to [test a distinction](../RULE_EDITING.md). |

For example, offer N18 and request N1A to see the missing shrub layer. Offer Q46 and request Q42 to see a contradiction about carbonate precipitation. For the shared hierarchy, inspect transitive ancestor inclusion and unexpected admissions. The flat LAND classifications retain their stricter requirement of explicit refusal between distinct classes.

## Stage 14 checks

The reference run of the five ECOSYSTEM catalogs covered 707,281 ordered cells. The four source inventories covered all 690 entries through 3,880 matches, serving 151 shared requests. Of those requests, 118 had multiple supporting inventories. All 841 self-distances were zero.

| Within an inventory | Entries | Strict ancestor directions | Contradictions | Unresolved directions | Unrelated evidence containments |
| --- | ---: | ---: | ---: | ---: | ---: |
| GET 2.1 | 146 | 245 | 0 | 20,925 | 0 |
| EUNIS terrestrial | 270 | 0 | 192 | 72,438 | 0 |
| EUNIS marine | 253 | 4 | 0 | 63,752 | 0 |
| EUNIS inland | 21 | 0 | 2 | 418 | 0 |

The original 76 terrestrial directions now give 17 explicit contradictions and 59 unknowns. Across **different** native inventories, 887 directions satisfied the requested evidence and zero assigned a native class. The matched evidence is an aid to interpretation. The dashboard does not produce an official crosswalk.

The default GET 2.1 to shared catalog view compares 22,046 pairs. On **Accepted binding**, the header percentage tracks completed comparison pages across ECOSYSTEM. **Audit cache ready** covers the full scheduled sweep. The in-report progress bar tracks the selected view separately. The Reasoner's [background warm-up](../landcover/AUDIT.md#background-warm-up) starts with this view after the accepted worldview becomes operational. You can open any view while it runs. The progress bar shows how many pairs have been checked. If you leave and reopen Audit, the provider can reuse completed pages from the same validated binding. After a restart, the Reasoner can also [reuse individual decisions](../landcover/AUDIT.md#repeated-requests) when the worldview, policy and effective rules still match. For example, changing one GET definition leaves the other 145 rows reusable when those inputs are unchanged.

The status beside the selectors applies to the current pair. For example, GET 2.1 and the shared catalog can show **Pair cached on server** once their 52 pages are ready, even while the remaining catalogs are being prepared. **Pair cached in this tab** means the browser can reuse both directions immediately. In either menu, **Cached** marks choices that are ready with the other selected catalog.

On **All catalogs**, [Results](../landcover/AUDIT.md#background-warm-up) fills in one pair at a time. For example, GET coverage and the reverse reading can appear while EUNIS comparisons still show their cache status. Each inventory pair gains its shared request count once both inventories have been compared with the shared catalog. Switch to **Cache readiness** during or after the audit to inspect every pair. Select a cell to open that comparison or a diagonal cell to see self-consistency.

## Revisions, export and verification

**Repository preview** reads repository definitions supplied by the host. **Bundled review** uses the component's executable seeds. Neither changes the active binding. The dashboard validates the provider revision on each page. Refresh after changing a definition or binding. **Export CSV** saves the complete support table, overview or selected pair independently of display filters. Native pair exports include the evidence tokens and flag the original review directions.

The [preview API](../landcover/AUDIT.md#updating-the-explorer) serves both bindings. The descriptor identifies the domain, catalog kind, source keys, parents and optional notes. Native pairs include `evidenceForward` and `evidenceReverse` alongside `forward` and `reverse`. Matrix pages contain space-delimited rows. Details contain individual evidence tokens and the provider verdicts. The view requests at most 12 by 48 cells per window and reuses the reverse decisions. The Reasoner caches concept relations and habitat implications only for vocabulary admitted in that actor's audit revision.

Run with JDK 21, the matching k.LAB dependencies and the sibling dashboard's Node dependencies. Set `$imod` to the IMOD project root. The optional browser replay uses Playwright from the dashboard, local provider responses and the built module. It needs no running services or credentials.

```powershell
node tools/build-audit.mjs --check
node --test tools/test-audit.mjs
mvn "-Dland.worldview=$imod" "-Dland.ontology=$imod/src/land.kwv" "-Dtest=EcosystemPreviewTest,EcosystemPreviewAudit,AuditPreviewTest,LandDashboardTest" test
node tools/test-audit-ui.mjs "C:/Program Files (x86)/Google/Chrome/Application/chrome.exe"
```

The explicit audit writes the descriptor, detail samples and full matrices under `target/stage13/preview`. Rebuild the module with `node tools/build-audit.mjs` after source changes. Package and admit the updated component through Resources and Reasoner to replace the module captured for the existing binding. Repository edits alone cannot replace a captured module.
