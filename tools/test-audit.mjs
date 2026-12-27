// node --test tools/test-audit.mjs
import assert from "node:assert/strict";
import {readFileSync} from "node:fs";
import test from "node:test";
import {
  analyze, ancestors, collect, compare, csv, dependencies, epoch, frozen, match,
  matrix, outcome, refusal, overview, pairAvailability, pairKey, sharedCatalog, commonSupport, support
} from "../src/main/webui/land-audit.mjs";
import {terrain} from "../src/main/webui/land-audit-terrain.mjs";

const reference = JSON.parse(readFileSync(new URL("../src/main/webui/land-audit-reference.json", import.meta.url), "utf8"));
const byId = id => reference.catalogs.find(c => c.id === id);
const clc = byId("corine_2018_rules_v1"), igbp = byId("igbp_modis61_rules_v1");
const wc = byId("worldcover_2021_rules_v1"), dep = byId(dependencies), nlcd = byId("nlcd_us_rules_v1");
const read = (a,b) => frozen(reference,a,b);
const codes = entries => entries.map(e => e.code);
const catalog = (id, ...keys) => ({id, entries:keys.map(code => ({code, parents:[]}))});

test("cache readiness requires one complete page layout or both local readings",()=>{
  const cache=new Map();
  const status=(pairs,a=igbp,b=dep)=>pairAvailability(a,b,cache,{pairs});
  const direct={sourceCatalog:igbp.id,targetCatalog:dep.id,completed:1,total:2};
  const inverse={sourceCatalog:dep.id,targetCatalog:igbp.id,completed:1,total:4};
  assert.equal(pairAvailability(igbp,dep,cache,null).ready,false);
  assert.equal(status([]).ready,false);
  assert.equal(status([direct,inverse]).ready,false);
  assert.equal(status([direct,inverse]).pages,direct);
  assert.equal(status([inverse]).pages,inverse);
  assert.equal(status([inverse]).reversed,true);
  assert.equal(status([inverse]).ready,false);
  const full={...inverse,completed:4};
  assert.equal(status([direct,full]).server,true);
  assert.equal(status([direct,full]).reversed,true);
  assert.equal(status([full],dep,igbp).reversed,false);
  assert.equal(status([full,{...direct,completed:2}]).reversed,false);
  assert.equal(status([full],wc,dep).ready,false);
  cache.set(pairKey(igbp,dep),{});
  assert.equal(status([]).ready,false);
  cache.set(pairKey(dep,igbp),{});
  assert.equal(pairAvailability(igbp,dep,cache,null).local,true);
  assert.equal(status([]).server,false);
  assert.equal(status([]).ready,true);
  cache.clear();
  assert.equal(status([]).ready,false);
  cache.set(pairKey(dep,dep),{});
  assert.equal(status([],dep,dep).local,true);
  assert.equal(status([{...inverse,targetCatalog:dep.id,completed:4}],dep,dep).server,true);
});

test("shared support counts a source once, separates single-inventory requests and retains common ancestors",()=>{
  assert.equal(sharedCatalog(reference.catalogs),dep);
  const tree={...catalog("shared","root","left","right","none"),kind:"shared"};
  tree.entries[1].parents=tree.entries[2].parents=["root"];
  const a=matrix(catalog("A","x","y"),tree,[["1","0","?","?"],["1","0","?","?"]]);
  const b=matrix(catalog("B","x","y"),tree,[["1","?","0","?"],["?","?","?","?"]]);
  const summary=support(tree,[a,b]);
  assert.deepEqual([summary.served,summary.multiple,summary.covered,summary.total,summary.admissions],[3,1,3,4,6]);
  assert.deepEqual(summary.rows.map(r=>r.counts),[[2,1],[2,0],[0,1],[0,0]]);
  assert.deepEqual(commonSupport(a,"x",b,"x").groups.map(codes),[["root"],["left"],["right"]]);
  assert.deepEqual(commonSupport(a,"x",a,"y").groups.map(codes),[["left"],[],[]]);
  assert.throws(()=>commonSupport(a,"no-such-class",b,"x"),/Incomplete/);
  assert.throws(()=>support(dep,[a]),/Expected/);
});

test("native membership failures, unproven membership, contradictions and evidence containment are separate",()=>{
  const c={...catalog("native","root","child","other"),kind:"native"};
  c.entries[1].parents=["root"];
  const decisions=matrix(c,c,[["0","?","?"],["1","0","D"],["?","D","0"]]);
  decisions.evidence=matrix(c,c,[["0","?","?"],["1","0","D"],["1","D","0"]]);
  const s=analyze(decisions);
  assert.deepEqual([s.diagonal,s.strict,s.failures.length,s.conflicts.length,s.unresolvedPeers.length],[3,1,0,2,3]);
  assert.deepEqual(s.overlaps,[{a:"other",b:"root",token:"?",issue:"Evidence containment"}]);
  decisions.cells[0][2]="0";
  assert.deepEqual(analyze(decisions).failures.map(x=>x.issue),["Undeclared inclusion"]);
  const flat={...catalog("native","a","b"),kind:"native"};
  assert.deepEqual(analyze(matrix(flat,flat,[["0","?"],["?","0"]])).failures,[]);
});

test("native windows retain membership and evidence in both directions, including short diagonal edges",async()=>{
  const source={...catalog("native","a","b","c","d","e"),kind:"native"};
  const calls=[],progress=[];
  function fetch({sourceOffset:i,targetOffset:j}) {
    calls.push([i,j]);
    const row=(x,y)=>x===y?"0":x>y?"1":"?";
    const cells=fn=>[source.entries.slice(j,j+2).map((_,k)=>fn(i,j+k)).join(" ")];
    return {...info,sourceOffset:i,targetOffset:j,forward:cells((x,y)=>x===y?"0":"?"),
      reverse:cells((x,y)=>x===y?"0":"?"),evidenceForward:cells(row),evidenceReverse:cells((x,y)=>row(y,x))};
  }
  const spec={...info,pageRows:1,pageColumns:2};
  const [a,b]=await collect(spec,source,source,fetch,done=>progress.push(done));
  assert.deepEqual(a.cells,b.cells);
  assert.deepEqual(a.evidence.cells,b.evidence.cells);
  assert.deepEqual(a.evidence.cells[4],["1","1","1","1","0"]);
  assert.equal(a.get("e","a"),"?");
  assert.equal(progress.at(-1),25);
  assert.equal(calls.length,11);
  await assert.rejects(collect(spec,source,source,q=>({...fetch(q),evidenceForward:undefined})),/rows/);
  await assert.rejects(collect(spec,source,source,q=>({...fetch(q),evidenceReverse:["? ?"]})),/cells|disagree/);
});

test("catalog overview measures once per unordered pair and reports only recorded drift", async () => {
  const calls=[];
  const measure=async(a,b)=>{
    calls.push([a,b]);
    return [read(a,b), read(b,a)];
  };
  const full=await overview(reference.catalogs,measure,read);
  assert.equal(calls.length,15);
  assert.deepEqual([full.cells.size,full.diagonal,full.issues,full.evaluated,full.compared,full.changed],
    [19,140,23,16720,19,0]);
  assert.equal(full.cells.has(pairKey(nlcd,clc)),false);
  assert.equal(full.cells.get(pairKey(dep,dep)).failures,0);
  assert.equal(full.cells.get(pairKey(nlcd,nlcd)).failures,23);
  assert.deepEqual(full.cells.get(pairKey(nlcd,dep)),{
    covered:17,served:16,matches:41,failures:0,missing:0,changes:0
  });
  const drift=await overview([wc],async(a,b)=>{
    const current=read(a,b);
    current.cells[0][1]="0";
    return [current];
  },read);
  assert.equal(drift.changed,1);
  assert.equal(drift.issues,1);
});

test("overview publishes complete readings together, prioritizes cache hits and reuses support",async()=>{
  const dep={...catalog("shared","T","U"),kind:"shared"};
  const a=catalog("A","X"), b=catalog("B","Y");
  const calls=[],updates=[],sources=[];
  const measure=async(from,to)=>{
    calls.push(pairKey(from,to));
    const forward=matrix(from,to,from.entries.map(()=>to.entries.map(()=> "0")));
    const reverse=matrix(to,from,to.entries.map(()=>from.entries.map(()=> "D")));
    if(to===dep && from!==dep) sources.push(forward);
    return [forward,reverse];
  };
  const full=await overview([a,dep,b],measure,()=>null,(done,total,pair,links)=>{
    assert.equal(total,6);
    assert.equal(calls.length,done);
    updates.push({cells:new Map(pair),links});
  },(x,y)=>({local:x===b && y===dep,server:updates.length===1 && x===a && y===a}));
  assert.deepEqual(calls.slice(0,3),[pairKey(b,dep),pairKey(a,a),pairKey(a,dep)]);
  assert.equal(new Set(calls).size,6);
  assert.deepEqual(updates.map(x=>x.cells.size),[2,1,2,2,1,1]);
  assert.equal(updates[0].cells.get(pairKey(b,dep)).covered,1);
  assert.equal(updates[0].cells.get(pairKey(dep,b)).covered,0);
  assert.deepEqual(updates[0].links.columns.map(c=>c.catalog.id),["B"]);
  assert.deepEqual(updates[2].links.columns.map(c=>c.catalog.id),["A","B"]);
  assert.deepEqual(full.coverage,support(dep,sources.reverse()));
  assert.deepEqual(full.cells,new Map(updates.flatMap(x=>[...x.cells])));
});

test("overview never publishes a half-pair on a failed reverse reading",async()=>{
  const updates=[];
  const a=catalog("A","X"), b=catalog("B","Y");
  await assert.rejects(overview([a,b],async(x,y)=>[
    matrix(x,y,[["0"]]),{source:y,target:x,get(){throw Error("broken reverse");}}
  ],()=>null,(_done,_total,pair)=>updates.push(pair)),/broken reverse/);
  assert.equal(updates.length,1);
  assert.equal(updates[0][0][0],pairKey(a,a));
});

test("the 19 measured blocks retain every directed count and no unmeasured pairs", () => {
  assert.deepEqual([clc,igbp,wc,dep,nlcd].map(c => c.entries.length), [44,17,11,48,20]);
  // Counts exclude the diagonal for admissions, unknowns and contradictions.
  const expected = [
    // candidate, request, admitted, unknown, contradiction, covered rows, served columns
    [clc,clc,   0, 0,28,44,44], [clc,igbp, 3,22, 8, 3, 2],
    [clc,wc,    1, 8, 6, 1, 1], [clc,dep, 89,68, 2,44,43],
    [igbp,clc,  0,12, 8, 0, 0], [igbp,igbp,0, 0,38,17,17],
    [igbp,wc,   5, 2, 8, 5, 1], [igbp,dep,62,38, 2,17,21],
    [wc,clc,    0, 7, 6, 0, 0], [wc,igbp,  0, 9, 8, 0, 0],
    [wc,wc,     0, 0,10,11,11], [wc,dep,  36,23, 4,11,25],
    [dep,clc,   0,51, 2, 0, 0], [dep,igbp, 0,27, 2, 0, 0],
    [dep,wc,    1, 8, 4, 1, 1], [dep,dep, 53,84, 0,48,48],
    [dep,nlcd,  1,33, 0, 1, 1], [nlcd,dep,41,60, 0,17,16],
    [nlcd,nlcd, 2,21,12,20,20]
  ];
  assert.equal(Object.values(reference.matrices).flatMap(Object.keys).length, expected.length);
  let total = 0;
  for (const [source,target,...counts] of expected) {
    const report = analyze(read(source,target));
    assert.deepEqual([report.admitted, report.unresolved, report.contradictions, report.covered,
      report.served.size], counts, source.id + " → " + target.id);
    assert.deepEqual(report.closure, []);
    total += source.entries.length * target.entries.length;
  }
  assert.equal(total, 16720);
  for (const native of [clc,igbp,wc]) {
    assert.equal(read(native,nlcd), null);
    assert.equal(read(nlcd,native), null);
  }
  assert.equal(read(igbp,clc).get("11","142"), "X"); // recorded Stage 6 change
  assert.equal(read(dep,nlcd).get("PerennialSnowOrIce","12"), "0");
});

test("flat classifications require zero self-distance and explicitly refused peers in both directions", () => {
  for (const list of [clc,igbp,wc,nlcd]) {
    const report = analyze(read(list,list));
    assert.equal(report.hierarchy, false);
    assert.equal(report.diagonal, list.entries.length);
    if (list !== nlcd) assert.deepEqual(report.failures, []);
  }
  const gaps = analyze(read(nlcd,nlcd)).failures;
  assert.equal(gaps.length, 23);
  assert.deepEqual(gaps.slice(0,2), [
    {a:"51",b:"52",token:"3",issue:"Admitted peer"},
    {a:"72",b:"71",token:"1",issue:"Admitted peer"}
  ]);
  assert.ok(gaps.slice(2).every(g => g.token === "?" && g.issue === "Unresolved peer"));
  const list = catalog("flat","a","b");
  assert.deepEqual(analyze(matrix(list,list,[["1","D"],["X","0"]])).failures,
    [{a:"a",b:"a",token:"1",issue:"Self-distance must be zero"}]);
  assert.ok(["D","X","I"].every(refusal));
  assert.ok(!refusal("?") && !match("?"));
  assert.equal(outcome("?"), "Unresolved");
  assert.equal(outcome("X"), "No match");
  assert.ok(refusal("X"));
  assert.equal(outcome(undefined), "Unmeasured");
});

test("declared ancestry requires positive distances for every transitive parent and no other inclusions", () => {
  const report = analyze(read(dep,dep));
  assert.equal(report.diagonal, 48);
  assert.equal(report.strict, 53);
  assert.deepEqual(report.failures, []);
  assert.deepEqual(ancestors(dep).get("DenseTallTrees"),
    new Set(["DominantTrees","TreesAtLeast10","Trees","WoodyCover","Vegetation"]));
  const tree = catalog("tree","root","branch","leaf");
  tree.entries[1].parents = ["root"];
  tree.entries[2].parents = ["branch"];
  const invalid = matrix(tree,tree,[["0","?","1"],["0","0","D"],["?","1","0"]]);
  assert.deepEqual(analyze(invalid).failures.map(f => [f.a,f.b,f.issue]), [
    ["root","leaf","Undeclared inclusion"], ["branch","root","Missing strict inclusion"],
    ["leaf","root","Missing strict inclusion"]
  ]);
  const partial = analyze(matrix(catalog("other","a"),tree,[["?","2","1"]]));
  assert.deepEqual(partial.closure, [{a:"a",b:"root",token:"?",issue:"Missing ancestor"}]);
  assert.deepEqual(codes(partial.rows[0].strongest), ["leaf"]);
  for (const parent of ["leaf","nonexistent"]) {
    tree.entries[0].parents = [parent];
    assert.throws(() => ancestors(tree), /ancestry/);
  }
});

test("all 48 dependencies are served by native legends, NLCD has three uncovered classes", () => {
  const served = new Set([clc,igbp,wc].flatMap(c => [...analyze(read(c,dep)).served]));
  assert.deepEqual(served, new Set(codes(dep.entries)));
  const {rows} = analyze(read(nlcd,dep));
  assert.deepEqual(rows.filter(r => !r.matches.length).map(r => r.entry.code), ["21","22","23"]);
  const row = code => rows.find(r => r.entry.code === code);
  assert.ok(codes(row("21").unknown).includes("ArtificialSurface"));
  assert.deepEqual(codes(row("90").strongest), ["WoodyCover","WetGround"]);
  assert.deepEqual(codes(row("95").strongest), ["WetHerbaceousCover"]);
});

test("compare aligns stable codes on both axes across reordering, additions, removals and changed outcomes", () => {
  const before = matrix(catalog("A","a","b","gone"),catalog("B","x","y","z"),
    [["0","D","?"],["X","1","2"],["?","I","X"]]);
  const after = matrix(catalog("A","new","b","a"),catalog("B","y","x","w"),
    [["X","1","I"],["D","?","0"],["3","0","X"]]);
  const delta = compare(before,after);
  assert.equal(delta.filter(d => d.change === "Added cell").length, 5);
  assert.equal(delta.filter(d => d.change === "Removed cell").length, 5);
  assert.deepEqual(delta.filter(d => d.from && d.to), [
    {a:"a",b:"y",from:"D",to:"3",change:"New match"},
    {a:"b",b:"x",from:"X",to:"?",change:"Decision"},
    {a:"b",b:"y",from:"1",to:"D",change:"Lost match"}
  ]);
  const changed = matrix(before.source,before.target,[["0","D","?"],["X","1","3"],["?","I","X"]]);
  assert.deepEqual(compare(before,changed), [{a:"b",b:"z",from:"2",to:"3",change:"Distance"}]);
  assert.throws(() => compare(before,read(wc,dep)), /Different catalogs/);
  assert.throws(() => matrix(catalog("A","a","a"),before.target,[]), /Duplicate/);
});

const info = {revision:"one",policyFingerprint:"policy",pageRows:7,pageColumns:17};
// Emulate the wire shape using independently recorded directions. The reverse
// tokens use the same offsets as forward tokens on each rectangular page.
function page(source,target,{sourceOffset:i,targetOffset:j}) {
  const from = codes(source.entries.slice(i,i+info.pageRows));
  const to = codes(target.entries.slice(j,j+info.pageColumns));
  const forward = read(source,target), reverse = read(target,source);
  return {...info, sourceOffset:i, targetOffset:j,
    forward:from.map(x => to.map(y => forward.get(x,y)).join(" ")),
    reverse:from.map(x => to.map(y => reverse.get(y,x)).join(" "))};
}

test("rectangular pagination reconstructs independent forward and reverse distances including short edges", async () => {
  const windows = [], progress = [];
  const [forward,reverse] = await collect(info,wc,dep,request => {
    const {sourceOffset,targetOffset,...query} = request;
    assert.deepEqual(query, {operation:"audit",revision:"one",sourceCatalog:wc.id,targetCatalog:dep.id});
    windows.push([sourceOffset,targetOffset]);
    return page(wc,dep,request);
  }, (done,total) => progress.push([done,total]));
  assert.deepEqual(windows, [[0,0],[0,17],[0,34],[7,0],[7,17],[7,34]]);
  assert.deepEqual(progress, [119,238,336,404,472,528].map(n => [n,528]));
  assert.deepEqual(forward.cells, read(wc,dep).cells);
  assert.deepEqual(reverse.cells, read(dep,wc).cells);
  assert.equal(reverse.get("DenseTallTrees","10"), "2");
});

test("revision and policy changes invalidate partial audits and their cache identity", async () => {
  for (const field of ["revision","policyFingerprint"]) {
    const drift = {...info,[field]:"changed"};
    assert.notEqual(epoch("id","binding",info),epoch("id","binding",drift));
    const progress = [];
    await assert.rejects(collect(info,wc,dep,req => ({
      ...page(wc,dep,req), ...(req.targetOffset ? drift : {})
    }), n => progress.push(n)), /409/);
    assert.deepEqual(progress,[119]);
  }
  assert.notEqual(epoch("id","binding",info),epoch("id","published",info));
  assert.notEqual(epoch("id","binding",info),epoch("other","binding",info));
});

test("reject malformed windows, incomplete rows, invalid tokens and inconsistent reverse decisions", async () => {
  await assert.rejects(collect({...info,pageRows:0},wc,dep,() => {}), /dimensions/);
  for (const [change,error] of [
    [p => p.sourceOffset++, /window/], [p => p.forward.pop(), /rows/],
    [p => p.reverse[0] = "D", /cells/], [p => p.forward[0] = p.forward[0].replace(/^\S+/,"-1"), /cells/],
    [p => p.reverse[0] = p.reverse[0].replace(/^\S+/,"?"), /disagree/]
  ]) {
    await assert.rejects(collect(info,nlcd,nlcd,req => {
      const p = page(nlcd,nlcd,req);
      if (!req.sourceOffset && !req.targetOffset) change(p);
      return p;
    }), error);
  }
});

test("CSV escapes quotes and line breaks and protects untrusted spreadsheet inputs", () => {
  assert.equal(csv([['a,"b"','a\nb'],[null,"0"]]), '\uFEFF"a,""b""","a\nb"\r\n"","0"');
  for (const value of ["=1","+2"," -3"," @name","＝1","＋1","－1","＠name","\tX","\rX","\nX"])
    assert.equal(csv([[value]]), '\uFEFF"\'' + value + '"');
});

test("terrain emits only known inert SVGs and a neutral fallback for untrusted identifiers", () => {
  const fallback = terrain("unknown","unknown");
  for (const id of ["__proto__","constructor","toString",'<script>alert(1)</script>',"111\" onload=\"run()"]) {
    assert.equal(terrain(id,"111"), fallback);
    assert.equal(terrain(clc.id,id), fallback);
  }
  for (const c of reference.catalogs) for (const e of c.entries) {
    const svg = terrain(c.id,e.code);
    assert.ok(svg !== fallback, c.id + "/" + e.code);
    assert.match(svg,/^<svg .*<\/svg>$/s);
    assert.doesNotMatch(svg,/<(?:script|foreignObject|image|use)\b|\s(?:on\w+|href|xlink:href)=|url\(/i);
  }
});
