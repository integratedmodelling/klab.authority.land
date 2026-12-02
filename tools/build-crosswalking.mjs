// The component archive ships a browser ESM. Rebuild it after editing the authored Vue component.
import { createHash } from "node:crypto";
import { readFileSync, writeFileSync } from "node:fs";
import { createRequire } from "node:module";
import { dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const root = resolve(dirname(fileURLToPath(import.meta.url)), "..");
const dashboard = resolve(root, process.argv[2] || "../klab-services/klab.core.services/src/main/webui");
const { parse, compileScript, compileStyle } = createRequire(resolve(dashboard, "package.json"))("@vue/compiler-sfc");
const filename = "LandCrosswalking.vue";
const source = readFileSync(resolve(root, "src/main/webui", filename), "utf8").replaceAll("\r\n", "\n");
const hash = createHash("sha256").update(source).digest("hex");
const id = "data-v-land-crosswalk";
const { descriptor, errors } = parse(source, { filename });
if (errors.length) throw Error(errors.join("\n"));
const script = compileScript(descriptor, { id, inlineTemplate: true, genDefaultAs: "Crosswalking", isProd: true });
const css = compileStyle({ source: descriptor.styles[0].content, filename, id, scoped: true });
if (css.errors.length) throw Error(css.errors.join("\n"));
const module = [
  "// Generated from " + filename + " · SHA-256 " + hash,
  script.content,
  "Crosswalking.__scopeId = " + JSON.stringify(id) + ";",
  "const style = document.createElement('style');",
  "style.textContent = " + JSON.stringify(css.code) + ";",
  "document.head.appendChild(style);",
  "export default Crosswalking;", "",
].join("\n");
writeFileSync(resolve(root, "src/main/resources/META-INF/klab/webui/land-crosswalking.js"), module);
