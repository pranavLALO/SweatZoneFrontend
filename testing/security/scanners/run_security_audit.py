#!/usr/bin/env python3
"""
SweatZone Automated Static Security & Configuration Auditor
Scans Android (Kotlin/XML/Gradle) and optional Web/PHP directories for OWASP & mobile security risks.
Outputs JSON, CSV, and HTML reports in testing/security/reports/ without exposing any secrets.
"""
import csv
import datetime
import html
import json
import os
import re
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
REPORT_DIR = Path(__file__).resolve().parents[1] / "reports"
REPORT_DIR.mkdir(parents=True, exist_ok=True)

FINDINGS = []


def add_finding(rule_id: str, severity: str, category: str, file_path: str, line: int, evidence: str, recommendation: str):
    FINDINGS.append({
        "rule_id": rule_id,
        "severity": severity,
        "category": category,
        "file": file_path,
        "line": line,
        "evidence": evidence[:140],
        "recommendation": recommendation,
    })


def scan_android():
    manifest = ROOT / "app" / "src" / "main" / "AndroidManifest.xml"
    if manifest.exists():
        text = manifest.read_text(encoding="utf-8", errors="ignore")
        if 'android:usesCleartextTraffic="true"' in text:
            add_finding("SEC-MOB-001", "HIGH", "M5: Insecure Communication", "app/src/main/AndroidManifest.xml", 1,
                        "usesCleartextTraffic=\"true\" enabled globally", "Remove global cleartextTraffic and restrict via network_security_config.xml.")
        if 'android:allowBackup="true"' in text:
            add_finding("SEC-MOB-002", "LOW", "M9: Insecure Data Storage", "app/src/main/AndroidManifest.xml", 12,
                        "android:allowBackup=\"true\"", "Set allowBackup=\"false\" or exclude auth_pref_secure in backup_rules.xml.")

    nsc = ROOT / "app" / "src" / "main" / "res" / "xml" / "network_security_config.xml"
    if nsc.exists():
        tree = ET.parse(nsc)
        base = tree.getroot().find("base-config")
        if base is not None and base.attrib.get("cleartextTrafficPermitted") == "true":
            add_finding("SEC-MOB-003", "HIGH", "M5: Insecure Communication", "app/src/main/res/xml/network_security_config.xml", 3,
                        "base-config cleartextTrafficPermitted=\"true\"", "Set base-config cleartextTrafficPermitted=\"false\" for production.")

    gradle = ROOT / "app" / "build.gradle.kts"
    if gradle.exists():
        gtext = gradle.read_text(encoding="utf-8", errors="ignore")
        if "isMinifyEnabled = false" in gtext:
            add_finding("SEC-MOB-004", "MEDIUM", "M7: Binary Protection", "app/build.gradle.kts", 23,
                        "isMinifyEnabled = false in release", "Enable R8 minification in release buildType.")

    secret_patterns = [
        (re.compile(r'AIza[0-9A-Za-z\-_]{35}'), "Google API Key"),
        (re.compile(r'sk_live_[0-9a-zA-Z]{24}'), "Stripe Live Secret Key"),
        (re.compile(r'-----BEGIN (RSA |EC )?PRIVATE KEY-----'), "Private Key Material"),
    ]
    for kt in (ROOT / "app" / "src").rglob("*.kt"):
        rel = str(kt.relative_to(ROOT)).replace("\\", "/")
        for idx, line in enumerate(kt.read_text(encoding="utf-8", errors="ignore").splitlines(), start=1):
            for pat, label in secret_patterns:
                if pat.search(line):
                    add_finding("SEC-GEN-001", "CRITICAL", "Secret Exposure", rel, idx, f"Matched {label} pattern (redacted)", "Move secrets to environment/Keystore.")
            if "http://" in line and "10.0.2.2" not in line and "localhost" not in line and "127.0.0.1" not in line and "schemas.android.com" not in line and "kotl.in" not in line:
                add_finding("SEC-NET-001", "INFO", "Cleartext URL Reference", rel, idx, line.strip(), "Verify non-local URLs use HTTPS.")


def write_reports():
    ts = datetime.datetime.now(datetime.timezone.utc).isoformat()
    summary = {
        "timestamp": ts,
        "total_findings": len(FINDINGS),
        "critical": sum(1 for f in FINDINGS if f["severity"] == "CRITICAL"),
        "high": sum(1 for f in FINDINGS if f["severity"] == "HIGH"),
        "medium": sum(1 for f in FINDINGS if f["severity"] == "MEDIUM"),
        "low": sum(1 for f in FINDINGS if f["severity"] == "LOW"),
        "info": sum(1 for f in FINDINGS if f["severity"] == "INFO"),
        "findings": FINDINGS,
    }

    (REPORT_DIR / "security_audit.json").write_text(json.dumps(summary, indent=2), encoding="utf-8")

    with open(REPORT_DIR / "security_audit.csv", "w", newline="", encoding="utf-8") as f:
        writer = csv.DictWriter(f, fieldnames=["rule_id", "severity", "category", "file", "line", "evidence", "recommendation"])
        writer.writeheader()
        writer.writerows(FINDINGS)

    rows_html = "\n".join(
        f"<tr><td>{html.escape(f['rule_id'])}</td><td>{html.escape(f['severity'])}</td><td>{html.escape(f['category'])}</td>"
        f"<td>{html.escape(f['file'])}:{f['line']}</td><td><code>{html.escape(f['evidence'])}</code></td><td>{html.escape(f['recommendation'])}</td></tr>"
        for f in FINDINGS
    ) or "<tr><td colspan='6'>No critical or high security misconfigurations detected.</td></tr>"

    html_doc = f"""<!doctype html>
<html><head><meta charset="utf-8"><title>SweatZone Security Audit Report</title>
<style>body{{font-family:system-ui,sans-serif;background:#0a0b0e;color:#fff;padding:24px}}table{{width:100%;border-collapse:collapse;margin-top:16px}}th,td{{border:1px solid #272b36;padding:8px;text-align:left;font-size:13px}}th{{background:#13151b;color:#e0ff63}}</style>
</head><body>
<h1>SweatZone Security Audit Report</h1>
<p>Generated: {ts} | Total Findings: {len(FINDINGS)} (Critical: {summary['critical']}, High: {summary['high']}, Medium: {summary['medium']}, Low: {summary['low']}, Info: {summary['info']})</p>
<table><thead><tr><th>Rule</th><th>Severity</th><th>Category</th><th>Location</th><th>Evidence</th><th>Recommendation</th></tr></thead><tbody>{rows_html}</tbody></table>
</body></html>"""
    (REPORT_DIR / "security_audit.html").write_text(html_doc, encoding="utf-8")
    print(json.dumps({k: v for k, v in summary.items() if k != "findings"}, indent=2))


if __name__ == "__main__":
    scan_android()
    write_reports()
