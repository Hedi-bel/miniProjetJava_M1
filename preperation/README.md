# Preparation (UML / diagrams)

This folder contains **Mermaid** diagram sources for StockMaster (from the project spec).

## Files

- `uml-class-diagram.mmd` — Mermaid class diagram (domain + layered services/DAOs idea)
- `use-case-diagram.mmd` — Mermaid use case diagram
- `er-diagram.mmd` — Mermaid ER diagram (database-oriented)

## How to view

- **VS Code**: install a Mermaid preview extension (e.g. “Markdown Preview Mermaid Support”) and preview the `.mmd` or paste into a Markdown file.
- **GitHub**: you can embed Mermaid in Markdown, e.g.

  ```mermaid
  (paste contents of a .mmd file)
  ```

- **Online**: https://mermaid.live (paste the file contents).

> Tip: keep these in sync with `database/schema.sql` once you write it.
