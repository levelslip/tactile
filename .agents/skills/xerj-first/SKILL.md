---
name: xerj-first
description: MANDATORY before and after every feature change, refactor, or debugging session in this project. Enforces XERJ-based code navigation prior to reading or editing files.
---

# XERJ-First Workflow (Mandatory)

Follow these steps in order for every feature change, refactor, or debugging task:

1. **Query context first (prefix `tactile`):**
   - Run `xerj def "<Symbol>" --prefix tactile` (or `xerj_def` MCP tool) for exact definitions (`path:line` + signature).
   - Run `xerj search "<plain words>" --prefix tactile` (or `xerj_search` MCP tool) for ranked code and documentation passages.
   - Check usages/callers with `xerj_references` when modifying existing APIs.
2. **Summarize findings before editing:**
   - Affected symbols
   - Callers / related dependencies
   - Files to modify
3. **Open only relevant line ranges:**
   - Read targeted line ranges around XERJ hits in `.kt` files.
   - Open `AndroidManifest.xml`, XML resources under `app/src/main/res/`, or `.kts` files directly when needed.
4. **Make minimal edits:** apply the smallest change that solves the task.
5. **Verify and re-sync:**
   - Build and run unit tests (`./gradlew assembleDebug testDebugUnitTest`).
   - Refresh the XERJ index:
     ```sh
     xerj autoindex . --url http://127.0.0.1:9200 --prefix tactile --state-dir "$HOME/.xerj/state/tactile" --progress plain
     ```

## Fallback Rule
If `xerj` returns stale results or misses a newly added symbol, refresh the index with `xerj autoindex` first. Direct text search (`rg`/`grep`) is only a fallback when XERJ is unavailable or for non-indexed config/XML literals.
