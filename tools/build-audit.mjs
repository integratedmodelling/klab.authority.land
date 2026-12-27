// Compile the provider as one ESM file. Only Vue itself comes from the Reasoner dashboard.
import { mkdirSync, readFileSync, writeFileSync } from "node:fs";
import { createHash } from "node:crypto";
import { createRequire } from "node:module";
import { dirname, resolve } from "node:path";
import { fileURLToPath, pathToFileURL } from "node:url";

const root = resolve(dirname(fileURLToPath(import.meta.url)), "..");
const dashboard = resolve(root, process.env.KLAB_DASHBOARD_UI || "../klab-services/klab.core.services/src/main/webui");
const host = createRequire(resolve(dashboard, "package.json"));
const { parse, compileScript, compileStyle } = host("@vue/compiler-sfc");
const { rolldown } = await import(pathToFileURL(host.resolve("rolldown")).href);
const components = new Map(["LandAudit","RuleEditor","RuleCondition"].map(name=>
  [resolve(root,"src/main/webui",name+".vue"),name]));
const input = resolve(root,"src/main/webui/LandAudit.vue");
const bundle = await rolldown({
  input, external:["vue"], cwd:root,
  plugins:[{
    name:"land-audit",
    load(path) {
      const name = components.get(resolve(path));
      if(!name) return;
      const filename = name+".vue";
      const id = "data-v-"+name.replace(/([a-z])([A-Z])/g,"$1-$2").toLowerCase();
      const source = readFileSync(path,"utf8").replaceAll("\r\n","\n");
      const {descriptor,errors} = parse(source,{filename});
      if(errors.length) throw Error(errors.join("\n"));
      const js = compileScript(descriptor,{ id, inlineTemplate:true, genDefaultAs:"Audit", isProd:true });
      const css = compileStyle({ source:descriptor.styles[0].content, filename, id, scoped:true });
      if(css.errors.length) throw Error(css.errors.join("\n"));
      return {code:[
        js.content,
        "Audit.__scopeId = " + JSON.stringify(id) + ";",
        "const style = document.createElement('style');",
        "style.textContent = " + JSON.stringify(css.code) + ";",
        "document.head.appendChild(style);",
        "export default Audit;"
      ].join("\n"),moduleType:"js"};
    }
  }]
});
try {
  const {output} = await bundle.generate({format:"esm",comments:false,minify:false});
  if(output.length!==1 || output[0].imports.some(id=>id!=="vue")) throw Error("Unexpected module dependency");
  const dest=resolve(root,"src/main/resources/META-INF/klab/webui/land-audit.js");
  const body="// Generated from LandAudit.vue and its local modules with tools/build-audit.mjs\n"+
    output[0].code.replaceAll("\r\n","\n");
  if(process.argv.includes("--check")){
    if(readFileSync(dest,"utf8").replaceAll("\r\n","\n")!==body) throw Error("Rebuild land-audit.js");
  } else writeFileSync(dest,body);
} finally { await bundle.close(); }

// Optional smoke test and offline copy of the exact unbound dashboard tab.
// It has no binding, credentials, repository access or simulated comparison service.
if(process.argv.includes("--preview")) {
  const preview=await rolldown({
    input:"virtual:preview",cwd:root,
    plugins:[{
      name:"land-offline",
      resolveId(id) {
        if(id==="virtual:preview") return id;
        if(id==="vue") return host.resolve("vue/dist/vue.runtime.esm-browser.prod.js");
        if(id==="land-audit") return resolve(root,"src/main/resources/META-INF/klab/webui/land-audit.js");
      },
      load(id) {
        if(id==="virtual:preview")
          return 'import {createApp} from "vue"; import Audit from "land-audit"; createApp(Audit).mount("#app");';
      }
    }]
  });
  try {
    const {output}=await preview.generate({format:"iife"});
    if(output.length!==1 || output[0].imports.length) throw Error("Unexpected preview dependency");
    const js=output[0].code.replaceAll("\r\n","\n").replace(/<\/script/gi,"<\\/script");
    const hash=createHash("sha256").update(js).digest("base64");
    const css=readFileSync(resolve(dashboard,"src/styles/theme.css"),"utf8");
    mkdirSync(resolve(root,"target"),{recursive:true});
    writeFileSync(resolve(root,"target/land-audit.html"),[
      '<!doctype html><html lang="en"><meta charset="utf-8">',
      '<meta name="viewport" content="width=device-width, initial-scale=1">',
      '<meta http-equiv="Content-Security-Policy" content="default-src \'none\'; script-src \'sha256-'+hash+
        '\'; style-src \'unsafe-inline\'; base-uri \'none\'; form-action \'none\'">',
      '<title>LAND audit · Frozen Stage 6 + NLCD</title>',
      '<style>'+css+'body{background:var(--klab-background);margin:18px auto;padding:0 12px;max-width:1170px}</style>',
      '<div id="app"></div><script>'+js+'</script></html>'
    ].join("\n"));
  } finally { await preview.close(); }
}
