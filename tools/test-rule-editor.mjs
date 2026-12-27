import test from "node:test";
import assert from "node:assert/strict";
import {definition, publicationTarget} from "../src/main/webui/rule-editor.mjs";

const measure={kind:"constraint",minimum:"0.80000000000000000000001",maximum:null};
const rule={criteria:{kind:"group",minimum:0,children:[measure,
  {kind:"durationWhere",windowLength:"1E+1",minimum:"2",condition:measure}]},
  provenance:{note:'Text with "minimum": "0.5" stays text'}};
const entry={rule,sourceCatalog:"inventory",entryId:"entry1:pinned"};
const snapshot={revision:8,repository:{writable:true,revision:"blob"},
  policies:{sample:{listId:"public",entryEditor:false}},catalogNames:{inventory:"public"},
  codelists:{sample:{entries:[{code:"Renamed",value:entry.entryId}]}}};
const mock=(key=definition(rule),list=snapshot,rev=8)=>async (operation,values)=>{
  if(operation==="LIST") return list;
  assert.equal(operation,"GET_DEFINITION");
  assert.deepEqual(values,{expectedRevision:8,namespace:"sample",alias:"Renamed"});
  return {revision:rev,editor:{value:key}};
};

test("measurements keep exact tokens, cardinalities remain integers and notes stay literal",()=>{
  const text=definition(rule);
  assert.ok(text.includes('"minimum":0.80000000000000000000001'));
  assert.ok(text.includes('"windowLength":1E+1'));
  assert.equal(JSON.parse(text).criteria.minimum,0);
  assert.equal(JSON.parse(text).provenance.note,rule.provenance.note);
  for(const minimum of ["", "NaN", "1,5", "1]","01", "1e","-","0."])
    assert.throws(()=>definition({...measure,minimum}));
});

test("a first override locates its published alias by identity after a catalog rename",async()=>{
  const text=definition(rule).replace("1E+1","10.00");
  assert.deepEqual(await publicationTarget(mock(text),entry),
    {namespace:"sample",alias:"Renamed",expectedRevision:8,repositoryRevision:"blob"});
});

test("protect the draft when the rule, revision, or repository changes",async()=>{
  const text=definition(rule);
  await assert.rejects(publicationTarget(mock(text.replace("00001","00002")),entry),/differs/);
  await assert.rejects(publicationTarget(mock(text,snapshot,9),entry),/differs/);
  await assert.rejects(publicationTarget(mock(text,{...snapshot,repository:{writable:false}}),entry),/read-only/);
  await assert.rejects(publicationTarget(mock(text,{...snapshot,codelists:{}}),entry),/one editable/);
  await assert.rejects(publicationTarget(mock(text),{...entry,entryId:"entry1:unrelated"}),/one editable/);
});
