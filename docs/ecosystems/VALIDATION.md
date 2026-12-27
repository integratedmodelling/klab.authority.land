# Validating ECOSYSTEM catalogs

## What runs at admission

The host prepares aliases before the ontology is available. The private candidate then validates every effective rule in the selected catalogs. An all-of branch is tested as one joint attribution on one patch. The admission check also covers each arm of an alternative and verifies all mandatory predicates survived construction. A failure prevents installation of the bridge.

A Reasoner can implement the optional `AttributionPredeclaration` API. For a private, unsealed ECOSYSTEM admission the provider queues distinct joint builders. The service receives deferred `ObservableBuildStrategy` objects. It uses its own scope to prepare independent copies of supported strategies before writing their attribution axioms. The original builders still run through the regular semantic checks. The provider verifies satisfiability and retention of direct traits and roles before the catalog hierarchy is checked. An unsupported shape, a sealed host or an older API keeps the ordinary validation path. No inference depends on the number of strategies staged.

Preparation is deliberately narrow. The head must be a named subject. The strategy must add simple traits in one operation, with distinct lexical families. Explicit denials, complex expressions and roles still use normal construction. A separate declaration snapshot allows the offline audit to reuse validated catalog rules while it compares pairs. A mutable service adapter cannot opt into this local snapshot through its public API.

The other costly operation was a request for all superclasses while checking the identity obligations of a bearer. With a cold, synchronized buffering HermiT instance, the host now identifies classes that can supply identity evidence and asks whether the bearer entails each relevant owner. It checks satisfiability first and still requires the complete existential witness on the bearer. The index belongs to the OWL environment and expires on a structural change. When the hierarchy is already classified, or a supported snapshot cannot be established, the service uses its normal hierarchy queries.

## Repeating the checks

1. Run the [provider checks](README.md#editing-and-testing) with both a declaration fixture and the intended IMOD project. Run `ReasonerPatternSemanticsTest` against the older API and the service API that exposes the optional method. Both must reject a builder that loses a predicate.
2. In the Reasoner checkout run `AttributionPredeclarationTest`, `BearerIdentityDiscoveryTest`, `SemanticsBuilderTraitTest` and the identity requirement and cache tests. Check ordinary and prepared invalid branches, anonymous intersections, cycles, nested lexical roots, retractions and a changed evidence owner during discovery.
3. For an isolated integration run, pin the ontology sources, plugin archive, service revision, both codelist documents and the other authority snapshots. Capture `owl.compilationMetrics()` before and after each authority's `WorldviewBoundAuthority.validate` call. Track actual flushes and bound-index builds separately from requests. Include the whole build in a separate timing. At debug level the provider reports the number of staged builders.
4. Restore the snapshots into a fresh candidate with the same ontology bytes and both RULES bindings. Require valid bean and logical states, OWL consistency, zero unsatisfiable classes, lexical-root identity and subsumption, every source alias at self-distance zero, positive and negative probes, and typed observables. A consistency pass alone does not establish that a mapped class can be substituted for a peer.

## Stage 11 results

The local workload included 26 ontology documents and two observation strategy files, 841 ECOSYSTEM aliases from five catalogs and 140 LAND aliases from five catalogs. The comparison used the same staged rule tables. The earlier run used ordinary joint builds through the transport strategy. Its draft depth root was renamed from `MarineBenthicZone` to `MarineDepthZone` before the optimized run because GET M2.4 describes water above the seabed. The child predicates and rule tables stayed fixed.

| ECOSYSTEM validation | Ordinary builds | Host batching |
| --- | ---: | ---: |
| Actual OWL flushes | 881 | 79 |
| Bound-index builds | 891 | 89 |
| Entailment queries | 88,555 | 61,970 |
| Satisfiability queries | 2,244 | 2,244 |
| Elapsed seconds | 627.2 | 165.7 |

The host staged 803 of 813 distinct joint strategies. Independent single-predicate checks still run eagerly. The initial worldview build without the two pattern declarations took 375.7 and 181.3 seconds respectively. After building the supporting ontology, the offline harness temporarily clears the private bootstrap actor's seal and restores it in a finally block to model pre-seal admission. No published actor participates. The complete candidate restored both snapshots through the normal compilation path and staged the same 803 strategies. Its build took 375.3 seconds before the alias checks. The table covers the ECOSYSTEM validation portion of the bootstrap alone. LAND had the same counts in both runs, including 159 flushes. Its time varied from 141.4 to 70.5 seconds, an indication of the effect of host load. These elapsed times are single runs with concurrent test activity. Work counts are the more reliable comparison.

Two focused HermiT workloads used one warm-up and three timed fresh fixtures per path.

| Workload | Operation count | Warm median |
| --- | --- | --- |
| Three deferred joint builders | Three flushes and indexes fell to one each | 144 to 129 ms |
| Bearer identity with 126 unrelated attributes and seven complements | Two global hierarchy queries fell to zero. Targeted entailments rose from three to seven | 296 to 36 ms |

Those four additional local proofs avoid forcing an early classification of every class. A final consistency and unsatisfiable-class pass still runs on the whole candidate.
