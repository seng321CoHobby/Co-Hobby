// Prints the frontend coverage from Vitest's json-summary report as Markdown (#63).
// Usage: node frontend-coverage-summary.mjs <coverage-summary.json>
import { existsSync, readFileSync } from 'node:fs'

const file = process.argv[2] ?? 'frontend/coverage/coverage-summary.json'
if (!existsSync(file)) {
  console.log(`No frontend coverage report at ${file} (the tests did not finish).`)
  process.exit(0)
}

const { total } = JSON.parse(readFileSync(file, 'utf8'))
const row = (name) => `| ${name} | ${total[name].pct}% (${total[name].covered}/${total[name].total}) |`
console.log(['### Frontend coverage', '', '| Counter | Covered |', '|---|---|',
  ...['lines', 'statements', 'functions', 'branches'].map(row)].join('\n'))
