---
name: graphify-first
description: MANDATORY before and after every feature change, refactor, or debugging session in this project. Enforces Graphify-based code navigation prior to reading or editing files.
---

# Graphify-First Workflow (Mandatory)

Follow these steps in order for every feature change, refactor, or debugging task:

1. **Update the graph:**
   ```bash
   graphify update .
   ```
2. **Query context first:**
   - Run `graphify query "<question>"`
   - Inspect related symbols with `graphify explain "<Symbol>"` and `graphify path "<From>" "<To>"`
3. **Summarize findings before editing:**
   - Affected symbols
   - Callers / related dependencies
   - Files to modify
4. **Open only relevant files:**
   - Open source (`.kt`) files identified by the graph.
   - Open `AndroidManifest.xml`, XML resources, or `.kts` files directly when not covered by the AST graph.
5. **Make minimal edits:** apply the smallest change that solves the task.
6. **Verify and re-sync:**
   - Run `graphify update .`
   - Build and run unit tests (`./gradlew assembleDebug testDebugUnitTest`)
   - Re-check symbol impact in the graph.

## Fallback Rule
If `graphify` fails, returns ambiguous output, or misses symbols: state that explicitly and repair/update the graph first (`graphify extract . --code-only --force` if needed). Direct text search (`rg`/`grep`) is only a fallback with an explicit reason stated.
