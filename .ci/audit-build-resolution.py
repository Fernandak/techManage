#!/usr/bin/env python3
"""Query OSV only with public Maven coordinates. Report matches, not exploitability."""
import json
import re
import sys
import time
import urllib.error
import urllib.request
from pathlib import Path

def call(queries):
    request = urllib.request.Request("https://api.osv.dev/v1/querybatch",
        data=json.dumps({"queries": queries}).encode(), headers={"Content-Type":"application/json"})
    for attempt in range(4):
        try:
            with urllib.request.urlopen(request, timeout=45) as response:
                results = json.load(response)["results"]
            if len(results) != len(queries):
                raise ValueError("Incomplete OSV batch")
            return results
        except (urllib.error.URLError, TimeoutError) as exc:
            if attempt == 3:
                raise
            time.sleep(2 ** attempt)

def scan(name, coordinates):
    if not coordinates:
        raise ValueError("Empty dependency inventory")
    findings = []
    for i in range(0, len(coordinates), 50):
        batch = coordinates[i:i+50]
        results = call([{"package":{"name": c["package"],"ecosystem":"Maven"},"version":c["version"]} for c in batch])
        for c, result in zip(batch, results):
            ids = sorted({v["id"] for v in result.get("vulns", [])})
            if result.get("next_page_token"):
                raise ValueError("OSV pagination not handled; refusing incomplete result")
            if ids:
                findings.append({**c, "advisories": ids})
    print(json.dumps({"inventory":name,"packages":len(coordinates),"matched_packages":len(findings),
                      "advisory_ids":len({v for f in findings for v in f["advisories"]}),
                      "findings":findings}, ensure_ascii=False), flush=True)
    return findings

# A fresh repository contains only artifacts fetched during the plugin-resolution command.
# It includes the resolver's own closure; do not mistake it for a pure plugin classpath.
root = Path(sys.argv[1])
coordinates = {}
for path in root.rglob("*.jar"):
    parts = path.relative_to(root).parts
    if len(parts) < 4:
        continue
    group, artifact, version = ".".join(parts[:-3]), parts[-3], parts[-2]
    if not path.name.startswith(artifact + "-" + version):
        continue
    if not all(re.fullmatch(r"[A-Za-z0-9_.+-]+", x) for x in (group, artifact, version)):
        raise ValueError("Unexpected Maven coordinate")
    coordinates[(group, artifact, version)] = {"package":group+":"+artifact,"version":version,"scope":"build-resolution"}
if len(coordinates) < 30:
    raise ValueError("Unexpectedly small plugin-resolution inventory")
print(json.dumps({"coordinates":sorted(coordinates.values(), key=lambda x:(x["package"],x["version"]))}),flush=True)
findings = scan("build-resolution-cache", sorted(coordinates.values(),key=lambda x:(x["package"],x["version"])))
if len(sys.argv) != 3:
    raise ValueError("Expected plugin resolution report")
plugins = {}
owner = None
for line in Path(sys.argv[2]).read_text().splitlines():
    if not line.strip():
        continue
    match = re.fullmatch(r"( {3}| {6})([A-Za-z0-9_.+-]+):([A-Za-z0-9_.+-]+):jar:([A-Za-z0-9_.+-]+)",line)
    if not match:
        continue
    indent, group, artifact, version = match.groups()
    coord = (group + ":" + artifact, version)
    if len(indent) == 3:
        owner = coord
        if owner in plugins:
            raise ValueError("Duplicate plugin")
        plugins[owner] = set()
    elif owner is not None:
        plugins[owner].add(coord)
if len(plugins) < 8 or any(not members for members in plugins.values()):
    raise ValueError("Incomplete per-plugin report")
by_coord = {(f["package"],f["version"]): f["advisories"] for f in findings}
owners = set()
for owner, members in sorted(plugins.items()):
    owners.update(members)
    matches = [{"package": pkg,"version": ver,"advisories": by_coord[(pkg,ver)]}
               for pkg,ver in sorted(members) if (pkg,ver) in by_coord]
    print(json.dumps({"plugin": owner[0],"version":owner[1],"resolved":len(members),"matches":matches}),flush=True)
unattributed = [{"package":pkg,"version":ver,"advisories":ids} for (pkg,ver),ids in sorted(by_coord.items()) if (pkg,ver) not in owners]
print(json.dumps({"unattributed_cache_matches":unattributed}),flush=True)
# Report effective plugin resolution, not exploitability or an exact loaded class realm.

print("PLUGIN RESOLUTION INVENTORY COMPLETE — coverage is not a complete plugin execution graph or zero-CVE certification.")
