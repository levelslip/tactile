---
trigger: always_on
description: Consult the XERJ index (prefix tactile) for codebase exploration, symbol lookup, and architecture questions.
---

# XERJ

This project is indexed in the local XERJ node (`http://localhost:9200`, data in `~/.xerj/data`, autoindex state in `~/.xerj/state/tactile`) under the `tactile` prefix.

Rules:
- Before reading whole files or modifying code, query XERJ first:
  - `xerj def "<symbol>" --prefix tactile` (or `xerj_def` MCP tool) for go-to-definition (`path:line` + signature).
  - `xerj search "<plain words>" --prefix tactile` (or `xerj_search` MCP tool) for ranked code/doc passages.
  - `xerj_references` MCP tool for callers and symbol usages.
- Read targeted line ranges around cited hits (`StartLine`/`EndLine`) rather than entire files.
- After modifying code files, refresh the project index:
  ```sh
  xerj autoindex . --url http://127.0.0.1:9200 --prefix tactile --state-dir "$HOME/.xerj/state/tactile" --progress plain
  ```
