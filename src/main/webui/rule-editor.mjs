// The preview sends BigDecimal values as strings. Convert just those fields
// back to numeric JSON tokens, without a trip through floating point.
const decimal = (object,key) => (object.kind==="constraint" || object.kind==="durationWhere")
  && ["minimum","maximum","windowLength"].includes(key);
// Normalize equivalent scales only for comparison (10, 10.0, 1E+1).
function normalized(value) {
  const parts=/^(-?)(\d+)(?:\.(\d+))?(?:[eE]([+-]?\d+))?$/.exec(String(value));
  const digits=(parts[2]+(parts[3] || "")).replace(/^0+/,"");
  if(!digits) return "0";
  const significant=digits.replace(/0+$/,"");
  return parts[1]+significant+"e"+(BigInt(parts[4] || 0)+BigInt(digits.length-significant.length-(parts[3]?.length || 0)));
}

export function definition(value,compare=false) {
  if(Array.isArray(value)) return "["+value.map(item=>definition(item,compare)).join(",")+"]";
  if(value && typeof value==="object") return "{"+Object.keys(value).sort().map(key=>{
    const v=value[key], prefix=JSON.stringify(key)+":";
    if(!decimal(value,key) || v===null) return prefix+definition(v,compare);
    if(!/^-?(0|[1-9]\d*)(\.\d+)?([eE][+-]?\d+)?$/.test(String(v)))
      throw Error("Enter a number for each measurement, using a decimal point. Clear an optional limit to leave it open.");
    return prefix+(compare ? normalized(v) : v);
  }).join(",")+"}";
  return JSON.stringify(value);
}

function repositoryDefinition(text) {
  // Protect unseen repository edits. Older engines without source tokens
  // cannot compare high-precision literals reliably, so fail closed there.
  const value=JSON.parse(text,function(key,v,context) {
    if(typeof v!=="number" || !decimal(this,key)) return v;
    if(!context?.source) throw Error("Use a browser with exact JSON number support to publish a measurement.");
    return context.source;
  });
  return definition(value,true);
}

export async function publicationTarget(command,entry) {
  const snapshot=await command("LIST");
  if(!snapshot.repository?.writable) throw Error("This repository is read-only. You can still download the rule.");
  const found=[];
  for(const [namespace,list] of Object.entries(snapshot.codelists)) {
    const policy=snapshot.policies?.[namespace];
    // Reasoner sets entryEditor only after the first override in a list.
    // An executable seed with a published identity is editable from day one.
    const listId=snapshot.catalogNames?.[entry.sourceCatalog] ?? entry.sourceCatalog;
    if(policy?.listId!==listId) continue;
    for(const row of list.entries) if(row.value===entry.entryId) found.push({namespace,alias:row.code});
  }
  if(found.length!==1) throw Error("This rule needs one editable repository entry for its source class. Check the Codelists tab.");
  const target={...found[0],expectedRevision:snapshot.revision};
  const current=await command("GET_DEFINITION",target);
  if(current.revision!==snapshot.revision || !Number.isSafeInteger(current.revision) ||
     !current.editor || repositoryDefinition(current.editor.value)!==definition(entry.rule,true))
    throw Error("The repository rule differs from the one you tested. Download your draft and reopen the class in Repository preview.");
  return {...target,repositoryRevision:snapshot.repository.revision};
}

export function notifyChange(authority) {
  const detail={authority,service:document.baseURI};
  window.dispatchEvent(new CustomEvent("klab-authority-definitions",{detail}));
  try {
    const channel=new BroadcastChannel("klab-authority-definitions");
    channel.postMessage(detail);
    channel.close();
  } catch { /* The other panel also checks for changes when focused. */ }
}
