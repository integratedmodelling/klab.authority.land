# Try a classification change in Reasoner

Open **Authorities → LAND → Audit** or **Authorities → ECOSYSTEM → Audit**. In **Coverage**, select an offered class or a requested class and choose **Edit & test rule**. In a matrix or a self-consistency report, open a decision and choose which side to edit. The original source identity, edition and class code stay attached to the rule.

## Try a threshold without publishing

1. Choose CORINE in **Offered catalog**. Find class **111**, continuous urban fabric. Open its rule.
2. Check the original interpretation under **Source and original interpretation**. For an experiment, lower the minimum impervious fraction from 0.8 to 0.7. A fraction of 0.7 means 70 percent. **More than** excludes that boundary. **At least** includes it.
3. Choose **Test draft**. Look for changes involving discontinuous urban fabric, then inspect the shared requests. **Only gains and losses of matches** hides distance changes and changes between two kinds of refusal.
4. Choose **Back to rule**, revise the threshold and explain the evidence in the note. Test again. Use **Close → Discard draft** to leave this experiment without changing any definitions.

## Review a habitat

In **Self-consistency**, choose EUNIS terrestrial and **Still unresolved in review**. Select the decision for N18 offered to N1A. Compare the source accounts and the required shrub layer. Atlantic and Baltic affinities are alternatives. Requiring both would change the diagnosis.

* **All conditions** requires every child. **Any condition** requires at least one. **At least** lets you set the number of required children.
* **Change** searches the observations and characteristics already used in this binding. **Add group** starts a nested set of alternatives. Inspect **Context and use** to check where and when an observation applies.
* **Must be absent** is available for attributes that support explicit denial. An unrecorded habitat feature usually leaves an open question. Record an exclusion only when the source justifies it.
* A class can satisfy another class's modeled description without acquiring its code. Such a change appears under **Rule evidence**. Check any newly indistinguishable diagnoses, dropped parent matches, classes losing their last shared match or requests losing their last supporting class.

## Keep or share a draft

**Download draft** saves the rule as a JSON file for review. The dashboard keeps the draft in memory while its editor is open. Download before leaving the workspace or reopening a changed revision.

Administrators can choose **Review publication** after a complete test with no new issues or lost coverage. The editor checks the published definition and rechecks the impact against the repository when starting from the accepted binding. If another edit changed the result, download the draft and reopen the class in **Repository preview**. **Publish rule** uses Reasoner's existing revision and permission checks and updates the shared repository. Models keep using their accepted definitions until the updated binding is admitted. Codelist and catalog management stay in **Codelists**.

Executable LAND and ECOSYSTEM catalogs in `RULES` mode include the shared dependencies. A catalog needs a published source identity to accept its first override. **Bundled review** allows draft tests and downloads only. The frozen reference and identity-only catalogs have no executable editor.

## Reproduce the checks

The preview operations `edit` and `test` are read-only. An edit retrieves the rule and vocabulary at the selected revision. A test checks the affected row and column in both directions, counting the diagonal once. It also checks affected dependency paths and searches for other supporting classes before reporting the last one lost. All other pairs retain the same inputs. Publication uses the existing `UPDATE_DEFINITION` operation.

With the matching IMOD checkout, JDK 21, the sibling Reasoner dashboard's Node dependencies and a local Chromium executable, run the following in the component directory.

```powershell
node tools/build-audit.mjs --check
node --test tools/test-audit.mjs tools/test-rule-editor.mjs
mvn "-Dland.worldview=$imod" "-Dland.ontology=$imod/src/land.kwv" "-Dtest=RuleDraftPreviewTest,RuleDraftPreviewAudit,AuditPreviewTest,EcosystemPreviewAudit" test
node tools/test-rule-editor-ui.mjs "C:/Program Files (x86)/Google/Chrome/Application/chrome.exe"
node tools/test-audit-ui.mjs "C:/Program Files (x86)/Google/Chrome/Application/chrome.exe"
```

The browser tests replay provider results locally and simulate repository responses. They do not publish. The editor fixtures under `target/stage14/editor` include deliberately conflicting CORINE and EUNIS rules. Rebuild the checked-in dashboard module with `node tools/build-audit.mjs` after source changes.
