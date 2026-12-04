// Add the CSV URL for the published, sanitized "Widget Feed" sheet below.
const CSV_URL = "https://docs.google.com/spreadsheets/d/e/2PACX-1vSdPAarcK0j5YbWgu8fVvT6N6LWLGCTweTWigTrUUIIOPtSKLWL31CVF77OIdfWqg/pub?gid=1088506791&single=true&output=csv";

function parseCSV(text) {
  return text.trim().split(/\\r?\\n/).slice(1).map(line => {
    const cells = line.match(/(?:^|,)(?:\"((?:[^"]|\"\")*)\"|([^,]*))/g) || [];
    return cells.map(c => c.replace(/^,/, "").replace(/^\"|\"$/g, "").replace(/\"\"/g, '\"'));
  });
}
function showStatus(message){document.getElementById("status").textContent=message}
async function refresh(){
  if(CSV_URL.startsWith("PASTE_")){showStatus("Add your published CSV URL in app.js");return}
  showStatus("Refreshing…");
  try{
    const response=await fetch(CSV_URL,{cache:"no-store"});
    if(!response.ok) throw new Error("Could not read the sheet");
    const rows=parseCSV(await response.text());
    const data=Object.fromEntries(rows.map(r=>[r[0],r[1]]));
    const pct=Math.max(0,Math.min(100,Number(data.progress)*100||0));
    document.getElementById("progress").textContent=pct.toFixed(1)+"%";
    document.getElementById("count").textContent=`${data.completed||0} of ${data.total||0} requirements completed`;
    document.getElementById("bar").style.width=pct+"%";
    document.getElementById("completed").textContent=data.completed??"—";
    document.getElementById("inprogress").textContent=data.in_progress??"—";
    document.getElementById("notstarted").textContent=data.not_started??"—";
    document.getElementById("nextTask").textContent=data.next_task||"No next milestone set";
    document.getElementById("nextDate").textContent=data.next_date||"Add a date in Widget Feed";
    document.getElementById("targetWindow").textContent=data.target_window||"Not set";
    document.getElementById("updated").textContent="Sheet connected";
    showStatus("Updated just now");
  }catch(e){showStatus("Connection error — check the published sheet URL")}
}
document.getElementById("refresh").addEventListener("click",refresh);
if("serviceWorker" in navigator) window.addEventListener("load",()=>navigator.serviceWorker.register("./sw.js"));
refresh();
