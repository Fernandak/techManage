#!/usr/bin/env python3
"""Report all vulnerability matches, never silently suppress by severity."""
import collections
import json
import pathlib
import sys

for name in ("builder", "runtime"):
    data = json.loads((pathlib.Path(sys.argv[1]) / (name + ".json")).read_text())
    results = data.get("Results") or []
    packages = sum(len(r.get("Packages") or []) for r in results)
    if not results or not packages:
        raise ValueError("No recognized packages: " + name)
    counts = collections.Counter()
    findings = []
    for result in results:
        for v in result.get("Vulnerabilities") or []:
            severity = v.get("Severity", "UNKNOWN")
            counts[severity] += 1
            findings.append(dict(target=result.get("Target"), package=v.get("PkgName"),
                installed=v.get("InstalledVersion"), fixed=v.get("FixedVersion"),
                severity=severity, advisory=v.get("VulnerabilityID"), status=v.get("Status")))
    summary = dict(image=name, packages=packages, targets=[dict(target=r.get("Target"),
        type=r.get("Type"), packages=len(r.get("Packages") or [])) for r in results],
        os=data.get("Metadata", {}).get("OS"), severity=dict(counts),
        matches=len(findings), distinct_advisories=len({f["advisory"] for f in findings}))
    print(json.dumps(summary, ensure_ascii=False), flush=True)
    for finding in findings:
        print(json.dumps(finding, ensure_ascii=False))
print("IMAGE AUDIT COMPLETE — findings require review, not automatic release approval.")
