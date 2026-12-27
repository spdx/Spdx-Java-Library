# AGENTS.md

Guidelines for AI agents contributing to **Spdx-Java-Library** (`org.spdx:java-spdx-library`).

## Project Overview

Spdx-Java-Library is a foundational Java library for processing and validating **SPDX 2.x** and **SPDX 3.x** documents on the JVM.

- **Language & Build:** Java with Apache Maven (`pom.xml`).
- **Target Compatibility:** `maven.compiler.source` and `maven.compiler.target` are set to **Java 8** (CI builds and verifies with **JDK 17**). Do not use Java 9+ APIs or syntax in source or test code.
- **Core Companion Dependencies:**
  - `org.spdx:spdx-java-core` — shared core interfaces and utilities (`IModelStore`, `ModelRegistry`, `DefaultModelStore`, etc.).
  - `org.spdx:spdx-java-model-2_X` — SPDX 2.x object model (`SpdxModelInfoV2_X`).
  - `org.spdx:spdx-java-model-3_0` — SPDX 3.0 object model (`SpdxModelInfoV3_0`).
- **Architecture:**
  - Entry point: `org.spdx.library.SpdxModelFactory` (`SpdxModelFactory.init()`).
  - Model objects are stateless facades backed by an `org.spdx.storage.IModelStore` implementation (default in-memory store: `org.spdx.storage.simple.InMemSpdxStore`).
  - SPDX 2 to SPDX 3 conversion lives in `org.spdx.library.conversion.Spdx2to3Converter`.
  - License listing, parsing, comparison, and verification code helpers live under `org.spdx.storage.listedlicense` and `org.spdx.utility`.
  - Serialization formats (JSON, YAML, XML, RDF, JSON-LD, tag-value, spreadsheet) are implemented in separate companion store repositories; this library provides the core object model, validation hooks, and utilities.

## Specification Compliance (Mandatory)

1. **SPDX 2 JSON Validation:** Any SPDX 2 JSON output produced or affected by changes must pass validation against the official **SPDX 2 JSON Schema**.
2. **SPDX 3 JSON / JSON-LD Validation:** Any SPDX 3 JSON/JSON-LD output produced or affected by changes must pass validation against **both** the official **SPDX 3 SHACL** shapes and the official **SPDX 3 JSON Schema**.
3. **Strict Case Sensitivity:** Values, identifiers, enums, property names, and URLs/URIs must strictly preserve and enforce the exact casing defined in the SPDX specification. Do not normalize, lowercase, uppercase, or perform case-insensitive comparisons unless explicitly mandated by the specific SPDX spec clause. When unsure whether a field is case-sensitive, treat it as case-sensitive and ask.
4. **Spec Clause Traceability:** When implementing, modifying, or validating spec-defined behavior, cite the **specific clause or section** of the relevant SPDX specification (including spec version, e.g., SPDX 2.3 or SPDX 3.0.1) in code comments or Javadoc.
5. **When Unsure About the Spec:** Do **not** guess or invent an interpretation. Ask the human operator and make sure they understand what the change does and how it aligns with the spec before proceeding.
   - If the human operator cannot reliably answer, point them to the relevant primary sources with links:
     - **SPDX Specifications:** https://spdx.org/specifications (SPDX 3.0.1 terms: https://spdx.github.io/spdx-spec/v3.0.1/)
     - **SPDX Usage Guide:** https://spdx.github.io/using/ (SPDX 2.3 to 3.0 relationship translation table: https://spdx.github.io/using/diff/v2.3-v3.0/#translating-from-23-to-30_8)
     - **GitHub Issues & PRs:** [Spdx-Java-Library](https://github.com/spdx/Spdx-Java-Library/issues) and [spdx-spec](https://github.com/spdx/spdx-spec/issues)
     - **SPDX Mailing List:** `spdx-tech@lists.spdx.org` (general hub: https://lists.spdx.org/g/spdx)
     - **Meeting Minutes:** https://github.com/spdx/meetings
   - If the specification itself is ambiguous, appears wrong, or contains typos, encourage the human operator to report it to the SPDX mailing list or open an issue on [spdx-spec](https://github.com/spdx/spdx-spec/issues) before implementing speculative behavior.

### SPDX 3 RDF & Knowledge Graph Notes

SPDX 3 JSON-LD is a serialization of a knowledge graph, not a plain JSON tree:

- **IRIs Are Exact Identifiers:** Treat `spdxId`, class/type URIs, and property IRIs as opaque, case-sensitive strings. Do not normalize schemes (`http`/`https`), trailing slashes, or casing.
- **Graph, Not Tree:** Element ordering in `@graph` is not significant; the same `spdxId` can be referenced from multiple places, and references may form cycles or point to external elements (e.g., `ExternalMap` / `import`). Avoid tree-only traversal assumptions.
- **Respect `@context` & Serialization Equivalence:** Use the official SPDX 3 `@context` and exact term names. Do not hardcode ad-hoc compacted aliases or assume a single nesting shape (flat `@graph` vs. nested objects can represent the same graph).
- **Preserve Typed Literals:** Keep exact RDF/XSD datatypes and string formats (e.g., timestamps, enums, numbers vs. strings) so round-tripping continues to pass SHACL `sh:datatype` and JSON Schema checks.
- **Extensions & Open-World Data:** Do not silently drop valid unknown/extension properties or invent constraints not present in the SPDX 3 spec, SHACL shapes, or JSON Schema.
- **Serialization & Canonicalization References:**
  - SPDX 3.0.1: https://spdx.github.io/spdx-spec/v3.0.1/serializations/
  - SPDX 3.1-dev (unreleased): https://spdx.github.io/spdx-spec/v3.1-dev/serializations/

## Coding Conventions

- **License Headers:** Include the Apache-2.0 SPDX header matching existing files in `src/main/java` (with `SPDX-FileCopyrightText`, `SPDX-FileType: SOURCE`, and `SPDX-License-Identifier: Apache-2.0`).
- **Javadoc:** `maven-javadoc-plugin` runs with `doclint=all,-missing`. Keep Javadoc HTML valid and avoid broken `@param`, `@return`, or `@throws` tags.
- **Static Analysis:** SpotBugs is configured with `effort=Max`, `threshold=High`, and `failOnError=true`. Fix any SpotBugs warnings introduced by your changes.
- **Nullability:** Use `javax.annotation.Nullable` (from `jsr305`) where appropriate to match existing code.
- **Thread Safety:** Respect `enterCriticalSection` / `leaveCriticalSection` when coordinating concurrent access to a model store.
- **Minimal Scope:** Keep changes focused on the task. Do not modify unrelated files, bundled `resources/stdlicenses/`, or `TestFiles/` unless required.

## Testing Guidelines

Keep test coverage high while keeping tests compact and easy for humans to review.

- **Parameterize & Reuse:** Avoid copy-pasting nearly identical test methods. Use JUnit 4 `@Parameterized` or small helper methods/tables to cover multiple inputs and edge cases concisely.
- **Mutate a Base Document Over Adding Large Fixtures:** SPDX 3 JSON/JSON-LD files can be very large and difficult for reviewers to inspect. Instead of committing many near-duplicate variant files to `TestFiles/` or `src/test/resources/`, prefer loading a minimal base document and modifying it in code (e.g., removing/altering a field or URL) to test invalid or edge-case variants. Add a new static fixture file only when programmatic mutation cannot cleanly represent the case.
- **Focused Assertions:** Test the behavior being changed directly rather than duplicating unrelated setup or asserting over huge payloads.

## Build, Test, and Verification Commands

Run these commands from the repository root:

```bash
# Run unit tests and build verification (matches CI)
mvn --batch-mode verify

# Run a single JUnit 4 test class
mvn test -Dtest=ClassName

# Run SpotBugs analysis (matches CI spotbugs job)
mvn --batch-mode compile com.github.spotbugs:spotbugs-maven-plugin:spotbugs
```

- For **code changes**, run both `mvn --batch-mode verify` and `mvn --batch-mode compile com.github.spotbugs:spotbugs-maven-plugin:spotbugs`, and fix any new SpotBugs findings, Javadoc errors, or compiler warnings introduced by the change.
- For **docs-only changes** (e.g., `AGENTS.md` or Markdown files), no Maven build is required.
- Tests use **JUnit 4** (`junit:junit:4.13.2`).
- Check `target/spotbugsXml.xml` if SpotBugs reports issues.

## Contribution & Review Policy

- Follow [CONTRIBUTING.md](CONTRIBUTING.md), including its **AI usage policy**: AI-generated changes must be reviewed and verified by a human for correctness, spec compliance, security, and performance.
- **Branch Names:** Use a meaningful, descriptive branch name without prefixes (e.g., no `feat/`, `fix/`, `chore/`).
- **Commit Messages & DCO:** Keep commit messages easy to review and follow — concise, yet without skipping important differentiating details (e.g., why this change differs from alternatives or what edge case it fixes). Always include a `Signed-off-by:` trailer at the bottom for DCO (`git commit -s`).
- Note that changes targeting a future SPDX specification version belong on the corresponding `spec/X.X` branch rather than `master`.

## PRs & Issue Communication

Prefer **small, focused PRs** (one logical change per PR). Keep PRs and replies easy for a human reviewer to scan — give enough context to review confidently without bloated prose.

- **No Autonomous Upstream Actions:** AI agents must **never** post comments, open pull requests, or open issues directly on the upstream repository. Draft text locally for the human operator to review instead.
- **No Blind Copy-Pasting:** Discourage the human operator from copying and pasting AI-generated comments verbatim. Any text posted publicly should be read, verified, edited in the operator's own words, and owned by them.

- **PR Title:** Short, imperative, sentence-case summary (e.g., `Fix Spdx2to3Converter dropping packages with no relationships`). No Conventional Commits prefixes (`feat:`, `fix:`, etc.) unless requested. Mention `SPDX 2` or `SPDX 3` when version-specific.
- **PR Description:** Be concise and cover four points:
  1. **Background & Why:** Brief context, link to the issue (`Fixes #...` / `Relates to #...`), and the relevant SPDX spec version/clause if applicable.
  2. **What Changed:** High-level summary of the behavioral or code changes (do not restate the full diff line by line).
  3. **Outcome:** Before/after behavior, edge cases affected, or any compatibility impact. When complex or lengthy, summarize in a compact comparison table or step-by-step/staged breakdown instead of long paragraphs.
  4. **Verification:** Exact checks actually run (e.g., `mvn --batch-mode verify`, SpotBugs, SPDX 2 JSON Schema, SPDX 3 SHACL + JSON Schema). Never claim unrun checks passed.
- **AI Disclosure:** Briefly note if AI tools generated or significantly assisted with the change, per [CONTRIBUTING.md](CONTRIBUTING.md).
- **Issue & PR Replies:** Stay direct, technical, and evidence-based — reference specific code, test output, or spec clauses. Skip filler, boilerplate praise, and speculative claims; ask for clarification when requirements or spec wording are ambiguous.
