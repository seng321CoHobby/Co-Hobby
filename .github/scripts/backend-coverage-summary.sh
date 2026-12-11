#!/usr/bin/env bash
# Prints the backend line coverage from JaCoCo's CSV report as Markdown (#63):
# the overall figure the build gate checks (50%) and the service layer against the
# NFR-M-02 target (70%), which only warns. Usage: backend-coverage-summary.sh <jacoco.csv>
set -euo pipefail

csv="${1:-backend/target/site/jacoco/jacoco.csv}"
if [[ ! -f "$csv" ]]; then
  echo "No JaCoCo report at $csv (the build stopped before the verify phase)."
  exit 0
fi

# Columns: GROUP,PACKAGE,CLASS,...,LINE_MISSED (8),LINE_COVERED (9),...
awk -F, '
  NR == 1 { next }
  { missed += $8; covered += $9 }
  $2 == "com.cohobby.service" { svc_missed += $8; svc_covered += $9 }
  function pct(c, m) { return (c + m) == 0 ? 0 : 100 * c / (c + m) }
  END {
    total = pct(covered, missed)
    svc = pct(svc_covered, svc_missed)
    print "### Backend coverage (lines)"
    print ""
    print "| Scope | Covered | Target | Result |"
    print "|---|---|---|---|"
    printf "| Overall | %.1f%% (%d/%d) | 50%% (build gate) | %s |\n", total, covered, covered + missed, (total >= 50 ? "pass" : "FAIL")
    printf "| `com.cohobby.service` | %.1f%% (%d/%d) | 70%% (NFR-M-02, report only) | %s |\n", svc, svc_covered, svc_covered + svc_missed, (svc >= 70 ? "met" : "below target")
    if (svc < 70) {
      printf "::warning title=Service-layer coverage::%.1f%% is below the NFR-M-02 target of 70%%\n", svc > "/dev/stderr"
    }
  }
' "$csv"
