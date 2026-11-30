#!/usr/bin/env python3

import html
import json
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
TARGET = ROOT / "target"
JSON_REPORT = TARGET / "cucumber-report.json"
HTML_REPORT = TARGET / "cucumber-report.html"
CSS_REPORT = TARGET / "cucumber-report.css"

CSS = """
:root { color-scheme: light; font-family: system-ui, sans-serif; color: #172b4d; background: #f4f6f8; }
body { max-width: 1100px; margin: 2rem auto; padding: 0 1rem; }
h1 { margin-bottom: .25rem; }
.muted { color: #526579; }
.summary { display: grid; grid-template-columns: repeat(auto-fit, minmax(130px, 1fr)); gap: .75rem; margin: 1.5rem 0; }
.card, .feature { background: white; border: 1px solid #dfe4ea; border-radius: .5rem; padding: 1rem; }
.card strong { display: block; font-size: 1.6rem; }
.passed { color: #16794b; }
.failed { color: #b42318; }
.skipped { color: #8a5a00; }
.unknown { color: #526579; }
.feature { margin: 1rem 0; }
.feature h2 { margin: 0 0 .25rem; }
.scenario { border-top: 1px solid #e6e9ed; padding: .8rem 0; }
summary { cursor: pointer; font-weight: 600; }
table { border-collapse: collapse; width: 100%; margin-top: .75rem; }
th, td { padding: .5rem; text-align: left; vertical-align: top; border-bottom: 1px solid #e6e9ed; }
th { width: 6rem; }
pre { white-space: pre-wrap; overflow-wrap: anywhere; background: #fff4f2; padding: .75rem; }
code { overflow-wrap: anywhere; }
"""


def esc(value):
    return html.escape(str(value if value is not None else ""), quote=True)


def duration_text(nanoseconds):
    try:
        seconds = max(0, int(nanoseconds or 0)) / 1_000_000_000
    except (TypeError, ValueError):
        seconds = 0
    return f"{seconds:.2f}s"


def result_status(result):
    status = (result or {}).get("status", "unknown").lower()
    if status in {"failed", "ambiguous", "undefined", "pending"}:
        return "failed"
    if status == "skipped":
        return "skipped"
    if status == "passed":
        return "passed"
    return "unknown"


def report_scenario(scenario):
    steps = []
    for hook_name in ("before", "after"):
        for hook in scenario.get(hook_name, []):
            steps.append((hook_name.title() + " hook", hook.get("result", {}), hook.get("match", {})))
    for step in scenario.get("steps", []):
        steps.append((step.get("keyword", "") + step.get("name", ""), step.get("result", {}), step.get("match", {})))

    statuses = [result_status(result) for _, result, _ in steps]
    if "failed" in statuses:
        status = "failed"
    elif "unknown" in statuses:
        status = "unknown"
    elif "skipped" in statuses:
        status = "skipped"
    else:
        status = "passed"

    counts = {name: statuses.count(name) for name in ("passed", "failed", "skipped", "unknown")}
    duration = sum(int((result or {}).get("duration", 0) or 0) for _, result, _ in steps)
    rows = []
    for name, result, match in steps:
        step_status = result_status(result)
        location = (match or {}).get("location")
        rows.append(
            "<tr>"
            f'<td class="{step_status}">{esc(step_status.title())}</td>'
            f"<td>{esc(name.strip())}</td>"
            f"<td>{esc(duration_text((result or {}).get('duration')))}</td>"
            f"<td>{esc(location)}</td>"
            "</tr>"
        )
        error = (result or {}).get("error_message")
        if error:
            rows.append(f'<tr><td colspan="4"><pre>{esc(error)}</pre></td></tr>')

    details = (
        "<details><summary>Steps "
        f"({counts['passed']} passed, {counts['failed']} failed, {counts['skipped']} skipped)"
        f" · {esc(duration_text(duration))}</summary>"
        "<table><thead><tr><th>Status</th><th>Step</th><th>Duration</th><th>Definition</th></tr></thead>"
        f"<tbody>{''.join(rows)}</tbody></table></details>"
    )
    title = scenario.get("name") or scenario.get("id") or "Unnamed scenario"
    return status, duration, (
        f'<section class="scenario"><p class="{status}"><strong>{esc(status.title())}</strong>'
        f" · {esc(scenario.get('keyword', 'Scenario'))}: {esc(title)}</p>{details}</section>"
    )


def main():
    if not JSON_REPORT.is_file():
        raise FileNotFoundError(f"Cucumber JSON report not found: {JSON_REPORT}")

    features = json.loads(JSON_REPORT.read_text(encoding="utf-8"))
    if not isinstance(features, list):
        raise ValueError("Cucumber JSON report must contain a list of features")

    totals = {name: 0 for name in ("passed", "failed", "skipped", "unknown")}
    feature_html = []
    scenario_count = 0

    for feature in features:
        scenarios_html = []
        feature_scenarios = feature.get("elements", [])
        for scenario in feature_scenarios:
            status, _, rendered = report_scenario(scenario)
            totals[status] += 1
            scenario_count += 1
            scenarios_html.append(rendered)

        uri = feature.get("uri", "")
        feature_html.append(
            '<section class="feature"><h2>'
            f"{esc(feature.get('name') or 'Unnamed feature')}</h2>"
            f'<p class="muted">{esc(uri)}</p>{"".join(scenarios_html)}</section>'
        )

    cards = "".join(
        f'<div class="card"><span>{name.title()}</span><strong class="{name}">{totals[name]}</strong></div>'
        for name in ("passed", "failed", "skipped", "unknown")
    )
    status = "failed" if totals["failed"] or totals["unknown"] else "passed"
    document = f"""<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Cucumber test report</title>
  <link rel="stylesheet" href="cucumber-report.css">
</head>
<body>
  <h1>Cucumber test report</h1>
  <p class="{status}"><strong>{status.title()}</strong> · {scenario_count} scenarios</p>
  <div class="summary">{cards}</div>
  {''.join(feature_html) if feature_html else '<p>No features were reported.</p>'}
</body>
</html>
"""

    HTML_REPORT.write_text(document, encoding="utf-8")
    CSS_REPORT.write_text(CSS.strip() + "\n", encoding="utf-8")
    print(f"Generated {HTML_REPORT} from {JSON_REPORT}")


if __name__ == "__main__":
    main()
