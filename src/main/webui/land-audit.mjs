// Only the provider decides membership and evidence entailment. Keep the two separate.
export const dependencies = "land_dependencies_v1";
export const ecosystemDependencies = "ecosystem_dependencies_v1";
export const sharedCatalog = catalogs => catalogs.find(c=>c.kind==="shared")
  ?? catalogs.find(c=>[dependencies,ecosystemDependencies].includes(c.id));
export const match = token => typeof token === "string" && /^\d+$/.test(token);
export const refusal = token => ["D", "X", "I"].includes(token);
export const outcome = token => ({
  D: "Contradiction", X: "No match", I: "Incompatible", "?": "Unresolved",
  "0": "Exact fit"
})[token] ?? (match(token) ? "Match" : "Unmeasured");
export const score = token => match(token) ? outcome(token) + " · " + token : outcome(token);
export const tone = token => match(token) ? "yes" : token === "?" ? "maybe" : "no";
export const pairKey = (a,b) => JSON.stringify([a.id, b.id]);
// A complete set of pages contains both readings. Never combine partial sets:
// the two orientations can have different layouts, even different page counts.
export function pairAvailability(a,b,cache,population) {
  const local=cache.has(pairKey(a,b)) && cache.has(pairKey(b,a));
  const pairs=population?.pairs;
  const find=(x,y)=>pairs?.find(p=>p.sourceCatalog===x.id && p.targetCatalog===y.id);
  const direct=find(a,b), inverse=a.id!==b.id ? find(b,a) : null;
  const complete=p=>p?.total>0 && p.completed===p.total;
  // Prefer the selected direction unless only the other layout has usable pages
  // or it can serve the entire comparison without more reasoning.
  const reversed=!!inverse && (!direct || (!complete(direct) && complete(inverse)));
  const pages=reversed ? inverse : direct;
  const server=complete(pages);
  return {local,server,reversed,ready:local || server,pages};
}

export const epoch = (binding, basis, info) => JSON.stringify([binding,basis,info.worldview,info.domain,
  info.revision,info.policyFingerprint,info.coverageComparison,info.catalogs]);

export function checkRevision(info, data) {
  if (data.revision !== info.revision || data.policyFingerprint !== info.policyFingerprint)
    throw Error("409 The audit changed during evaluation.");
}

function parse(lines, rows, columns) {
  if (!Array.isArray(lines) || lines.length !== rows) throw Error("Incomplete audit rows.");
  return lines.map(line => {
    const cells = columns ? line.split(" ") : [];
    if (cells.length !== columns || cells.some(x => !match(x) && !refusal(x) && x !== "?"))
      throw Error("Invalid or incomplete audit cells.");
    return cells;
  });
}

// Screens index by stable catalog ID and class code. Never compare positions across editions.
export function matrix(source, target, cells) {
  const row = new Map(source.entries.map((e,i) => [e.code, i]));
  const col = new Map(target.entries.map((e,i) => [e.code, i]));
  if (row.size !== source.entries.length || col.size !== target.entries.length)
    throw Error("Duplicate source codes in one edition.");
  return {source, target, cells, get: (a,b) => cells[row.get(a)]?.[col.get(b)]};
}

export function frozen(info, source, target) {
  const lines = info.matrices[source.id]?.[target.id];
  return lines ? matrix(source,target,parse(lines,source.entries.length,target.entries.length)) : null;
}

// Populate both directions from the same atomic series of provider responses. A page
// from a different revision or policy invalidates the entire series, including its inverse.
export async function collect(info, source, target, post, progress = () => {}) {
  const {pageRows, pageColumns} = info;
  if (![pageRows,pageColumns].every(n => Number.isSafeInteger(n) && n > 0))
    throw Error("Missing provider page dimensions.");
  const m = source.entries.length, n = target.entries.length;
  const forward = Array.from({length:m},()=>[]);
  const reverse = Array.from({length:n},()=>[]);
  const native = source.kind==="native" && target.kind==="native";
  const proofF = native && Array.from({length:m},()=>[]);
  const proofR = native && Array.from({length:n},()=>[]);
  const same = source.id===target.id;
  let total = 0;
  for (let i=0; i<m; i+=pageRows) {
    for (let j=0; j<n; j+=pageColumns) {
      // Reverse decisions fill the complete opposite triangle on square, aligned blocks.
      // Retain both independent readings wherever windows overlap.
      if(same && pageColumns%pageRows===0 && i>=j+pageColumns) continue;
      const result = await post({operation:"audit", revision:info.revision, sourceCatalog:source.id,
        targetCatalog:target.id, sourceOffset:i, targetOffset:j});
      checkRevision(info,result);
      if (result.sourceOffset !== i || result.targetOffset !== j) throw Error("Unexpected audit window.");
      const height=Math.min(m-i,pageRows), width=Math.min(n-j,pageColumns);
      const f=parse(result.forward,height,width), r=parse(result.reverse,height,width);
      const ef=native && parse(result.evidenceForward,height,width);
      const er=native && parse(result.evidenceReverse,height,width);
      for (let x=0;x<height;x++) {
        for (let y=0;y<width;y++) {
          const a=i+x,b=j+y;
          forward[a][b]=f[x][y];
          reverse[b][a]=r[x][y];
          if(native) { proofF[a][b]=ef[x][y]; proofR[b][a]=er[x][y]; }
          if(same && pageColumns%pageRows===0 && b>=Math.floor(a/pageColumns)*pageColumns+pageColumns) {
            forward[b][a]=r[x][y];
            reverse[a][b]=f[x][y];
            if(native) { proofF[b][a]=er[x][y]; proofR[a][b]=ef[x][y]; }
            total++;
          }
        }
      }
      total += height * width;
      progress(total,m*n);
    }
  }
  if (same && forward.some((row,i)=>row.some((v,j)=>v!==reverse[i][j] || (native && proofF[i][j]!==proofR[i][j]))))
    throw Error("Forward and reverse decisions disagree within the same edition.");
  const a=matrix(source,target,forward), b=matrix(target,source,reverse);
  if(native) {
    a.evidence=matrix(source,target,proofF);
    b.evidence=matrix(target,source,proofR);
  }
  return [a,b];
}

export function ancestors(catalog) {
  const entries = new Map(catalog.entries.map(e => [e.code,e]));
  const all = new Map();
  function visit(code, path = new Set()) {
    if (all.has(code)) return all.get(code);
    if (!entries.has(code) || path.has(code)) throw Error("Invalid class ancestry at " + code);
    path.add(code);
    const parents = new Set();
    for (const parent of entries.get(code).parents) {
      parents.add(parent);
      for (const ancestor of visit(parent,path)) parents.add(ancestor);
    }
    path.delete(code);
    all.set(code,parents);
    return parents;
  }
  for (const code of entries.keys()) visit(code);
  return all;
}

export function analyze(data) {
  const {source,target,get}=data;
  const same = source.id === target.id;
  const paths=ancestors(target);
  const hierarchy = [...paths.values()].some(p => p.size);
  const served=new Set(), failures=[], closure=[];
  const unresolvedPeers=[], overlaps=[], conflicts=[];
  let diagonal=0, contradictions=0, admitted=0, unresolved=0, strict=0;
  const rows=source.entries.map(entry=>{
    const a=entry.code;
    const matches=[], unknown=[], missingParents=new Set();
    for (const requested of target.entries) {
      const b=requested.code, token=get(a,b);
      const self=same && a===b;
      if (match(token)) {
        matches.push(requested);
        served.add(b);
        if (!self) admitted++;
        if (!same) for (const parent of paths.get(b)) {
          if (!match(get(a,parent))) missingParents.add(parent);
        }
      }
      if (token==="?") {
        unknown.push(requested);
        if (!self) unresolved++;
      }
      if (token==="D" && !self) contradictions++;
      if (same) {
        const ancestor=paths.get(a).has(b);
        const native=source.kind==="native";
        if (self && token==="0") diagonal++;
        if (ancestor && match(token) && token!=="0") strict++;
        if(native && !self && !ancestor) {
          const evidence=data.evidence?.get(a,b);
          if(token==="?") unresolvedPeers.push({a,b,token,issue:"Unresolved membership"});
          if(token==="D") conflicts.push({a,b,token,issue:"Contradiction"});
          if(match(evidence)) overlaps.push({a,b,token,issue:"Evidence containment"});
        }
        const issue=self ? token!=="0" && "Self-distance must be zero"
          : !hierarchy && !native ? !refusal(token) && (match(token)?"Admitted peer":"Unresolved peer")
          : ancestor ? (!match(token)||token==="0") && "Missing strict inclusion"
          : match(token) && "Undeclared inclusion";
        if (issue) failures.push({a,b,token,issue});
      }
    }
    for (const b of missingParents) closure.push({a,b,token:get(a,b),issue:"Missing ancestor"});
    const implied = new Set(matches.flatMap(e=>[...paths.get(e.code)]));
    return {entry,matches,unknown, strongest:matches.filter(e=>!implied.has(e.code)),missingParents:[...missingParents]};
  });
  failures.sort((a,b)=>Number(a.token==="?")-Number(b.token==="?"));
  return {rows,served,admitted,unresolved,contradictions,diagonal,strict,failures,closure,hierarchy,
    unresolvedPeers,overlaps,conflicts,
    covered:rows.filter(r=>r.matches.length).length};
}

export function compare(before, after) {
  if (pairKey(before.source,before.target)!==pairKey(after.source,after.target))
    throw Error("Different catalogs cannot be treated as revisions.");
  const changes=[];
  const union=(a,b)=>new Set([...a.entries,...b.entries].map(e=>e.code));
  const targets=union(before.target,after.target);
  for(const a of union(before.source,after.source)) {
    for (const b of targets) {
      const from=before.get(a,b),to=after.get(a,b);
      if(from===to) continue;
      const change=from==null?"Added cell":to==null?"Removed cell":match(from)&&match(to)?"Distance":
        match(to)?"New match":match(from)?"Lost match":"Decision";
      changes.push({a,b,from,to,change});
    }
  }
  return changes;
}

// Prefer shared dependencies within each group. Recheck server readiness between
// pairs so a newly warmed comparison can move ahead of the remaining cold ones.
function nextPair(pending,availability) {
  let ready=-1;
  for(let i=0;i<pending.length;i++) {
    const {local,server}=availability(...pending[i]);
    if(local) return i;
    if(server && ready<0) ready=i;
  }
  return ready<0 ? 0 : ready;
}

// Visit each unordered pair once. Publish the two independent readings together,
// only after the entire pair has been validated. Missing historical blocks stay absent.
export async function overview(catalogs, measure, historical, progress=()=>{}, availability) {
  const cells=new Map(), columns=new Map();
  const dep=sharedCatalog(catalogs), inventories=catalogs.filter(c=>c!==dep);
  const pending=dep ? inventories.map(c=>[c,dep]) : [];
  for(const [i,a] of catalogs.entries()) {
    for(const b of catalogs.slice(i)) {
      if(a!==b && (a===dep || b===dep)) continue;
      pending.push([a,b]);
    }
  }
  let evaluated=0, changed=0, compared=0, done=0;
  let diagonal=0, issues=0, links=null;
  const total=pending.length;
  while(pending.length) {
    const index=availability ? nextPair(pending,availability) : 0;
    const [[from,to]]=pending.splice(index,1);
    const both=await measure(from,to);
    const pair=[];
    for(const value of both.slice(0,from===to?1:2)) {
      if(!value) continue;
      const {source:a,target:b}=value;
      const result=analyze(value);
      const count=a.entries.length*b.entries.length;
      evaluated+=count;
      diagonal+=result.diagonal;
      issues+=result.failures.length;
      const prior=historical(a,b);
      const changes=prior ? compare(prior,value).length : null;
      if(prior) {
        changed+=changes;
        compared++;
      }
      if(b.id===dep?.id && a.id!==b.id) {
        columns.set(a.id,supportColumn(a,result));
        links=combineSupport(dep,inventories.map(c=>columns.get(c.id)).filter(Boolean));
      }
      pair.push([pairKey(a,b),{
        ...(value.evidence && a.id!==b.id ? {
          evidenceMatches:value.evidence.cells.reduce((sum,row)=>sum+row.filter(match).length,0)
        } : {}),
        ...(a.kind==="native" && a.id===b.id ? {overlaps:result.overlaps.length,
          unresolved:result.unresolvedPeers.length,contradictions:result.contradictions} : {}),
        covered:result.covered, served:result.served.size,
        matches:result.rows.reduce((n,r)=>n+r.matches.length,0),
        failures:result.failures.length, missing:result.closure.length, changes
      }]);
    }
    for(const [key,summary] of pair) cells.set(key,summary);
    progress(++done,total,pair,links);
  }
  return {evaluated,changed,compared,diagonal,issues,cells,
    coverage:columns.size===inventories.length ? links : null};
}

// Reuse the same analysis for the overview and the Dependencies report. Retain
// only per-request counts, not another copy of the comparison matrices.
function supportColumn(catalog,report) {
  const counts=new Map();
  for(const row of report.rows) for(const entry of row.matches)
    counts.set(entry.code,(counts.get(entry.code)??0)+1);
  return {catalog,counts,covered:report.covered,served:counts.size,
    admissions:[...counts.values()].reduce((a,b)=>a+b,0),missing:report.closure.length};
}

function combineSupport(shared,parts) {
  const rows=shared.entries.map(entry=>({entry,counts:[],sources:0}));
  const columns=parts.map(({counts,...column})=>{
    for(const row of rows) {
      const n=counts.get(row.entry.code)??0;
      row.counts.push(n);
      if(n) row.sources++;
    }
    return column;
  });
  return {rows,columns,covered:columns.reduce((n,c)=>n+c.covered,0),
    total:columns.reduce((n,c)=>n+c.catalog.entries.length,0),
    admissions:columns.reduce((n,c)=>n+c.admissions,0),served:rows.filter(r=>r.sources).length,
    multiple:rows.filter(r=>r.sources>1).length};
}

export function support(shared, matrices) {
  return combineSupport(shared,matrices.map(data=>{
    if(data.target.id!==shared.id || data.source.id===shared.id) throw Error("Expected source → shared decisions.");
    return supportColumn(data.source,analyze(data));
  }));
}

// Compare the requests two selected classes actually serve. Remove broader
// requests within each group only, preserving common parents of different children.
export function commonSupport(left,a,right,b) {
  const shared=left.target;
  if(right.target.id!==shared.id) throw Error("Different shared catalogs.");
  const paths=ancestors(shared);
  const both=[],leftOnly=[],rightOnly=[];
  for(const entry of shared.entries) {
    const x=left.get(a,entry.code),y=right.get(b,entry.code);
    if(x==null || y==null) throw Error("Incomplete shared decisions.");
    if(match(x) && match(y)) both.push(entry);
    else if(match(x)) leftOnly.push(entry);
    else if(match(y)) rightOnly.push(entry);
  }
  function specific(items) {
    const broader=new Set(items.flatMap(e=>[...paths.get(e.code)]));
    return items.filter(e=>!broader.has(e.code));
  }
  return {count:both.length,groups:[both,leftOnly,rightOnly].map(specific)};
}

export function csv(rows) {
  // Published labels and codes are untrusted spreadsheet input.
  return "\uFEFF"+rows.map(row=>row.map(value=>{
    let text=String(value??"");
    if (/^\s*[=+\-@＝＋－＠]|^[\t\r\n]/u.test(text)) text="'"+text;
    return '"'+text.replaceAll('"','""')+'"';
  }).join(",")).join("\r\n");
}
