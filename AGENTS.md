# AGENTS.md

Guidelines for AI agents contributing to **Spdx-Java-Library** (`org.spdx:java-spdx-library`).

## Project Overview

Foundational Java library for processing and validating **SPDX 2.x** and **SPDX 3.x** documents on the JVM.

- **Build & Target:** Apache Maven (`pom.xml`), **Java 8** source/target (CI runs **JDK 17**). Do not use Java 9+ APIs or syntax.
- **Companion Models:** `org.spdx:spdx-java-core` (`IModelStore`, `ModelRegistry`, `DefaultModelStore`), `spdx-java-model-2_X` (`SpdxModelInfoV2_X`), and `spdx-java-model-3_0` (`SpdxModelInfoV3_0`).
- **Architecture:**
  - Entry point: `org.spdx.library.SpdxModelFactory` (`SpdxModelFactory.init()`).
  - Model objects are stateless facades backed by `org.spdx.storage.IModelStore` (default: `org.spdx.storage.simple.InMemSpdxStore`).
  - Conversion: `org.spdx.library.conversion.Spdx2to3Converter`; licenses, parsing, comparison, and verification codes: `org.spdx.storage.listedlicense` and `org.spdx.utility`.
  - Serialization formats (JSON, YAML, XML, RDF, JSON-LD, tag-value, spreadsheet) live in companion store repositories; this library provides the core object model, validation, and utilities.

## Specification Compliance (Mandatory)

1. **SPDX 2 Validation:** SPDX 2 JSON output must pass the official **SPDX 2 JSON Schema**.
2. **SPDX 3 Validation:** SPDX 3 JSON/JSON-LD output must pass **both** official **SPDX 3 SHACL** shapes and the **SPDX 3 JSON Schema**.
3. **Strict Case Sensitivity:** Preserve and enforce exact spec casing for values, identifiers, enums, property names, and URLs/URIs. Do not normalize, case-fold, or compare case-insensitively unless mandated by a cited SPDX spec clause. When unsure, treat as case-sensitive and ask.
4. **Spec Clause Traceability:** Cite the **specific clause/section and version** (e.g., SPDX 2.3 or SPDX 3.0.1) in code comments or Javadoc when implementing or validating spec behavior.
5. **When Unsure About the Spec:** Never guess. Ask the human operator and confirm they understand how the change aligns with the spec.
   - If the operator cannot reliably answer, refer them to primary sources:
     - **SPDX Specs:** https://spdx.org/specifications (3.0.1 terms: https://spdx.github.io/spdx-spec/v3.0.1/)
     - **SPDX Usage Guide:** https://spdx.github.io/using/ (2.3 → 3.0 relationship table: https://spdx.github.io/using/diff/v2.3-v3.0/#translating-from-23-to-30_8)
     - **Issues & PRs:** [Spdx-Java-Library](https://github.com/spdx/Spdx-Java-Library/issues) and [spdx-spec](https://github.com/spdx/spdx-spec/issues)
     - **Mailing List & Minutes:** `spdx-tech@lists.spdx.org` (https://lists.spdx.org/g/spdx) and https://github.com/spdx/meetings
   - If the spec itself is ambiguous, appears wrong, or has typos, encourage reporting it to the mailing list or [spdx-spec](https://github.com/spdx/spdx-spec/issues) rather than implementing speculative behavior.

### SPDX 3 RDF & Knowledge Graph Notes

SPDX 3 JSON-LD serializes a knowledge graph, not a plain JSON tree:
- **Exact IRIs:** Treat `spdxId`, class/type URIs, and property IRIs as opaque strings; never normalize schemes (`http`/`https`), trailing slashes, or casing.
- **Graph, Not Tree:** `@graph` order is insignificant; nodes may be referenced multiple times, form cycles, or point to external elements (`ExternalMap` / `import`). Avoid tree-only traversal assumptions.
- **Context & Shape Equivalence:** Use the official SPDX 3 `@context` and exact term names. Do not hardcode ad-hoc aliases or assume a single nesting shape (flat `@graph` vs. nested objects).
- **Typed Literals & Open World:** Preserve exact RDF/XSD datatypes and formats for SHACL `sh:datatype` and JSON Schema checks. Do not silently drop unknown/extension properties or invent unstated constraints.
- **Serialization & Canonicalization:** [SPDX 3.0.1](https://spdx.github.io/spdx-spec/v3.0.1/serializations/) | [SPDX 3.1-dev (unreleased)](https://spdx.github.io/spdx-spec/v3.1-dev/serializations/)

## Coding & Testing Conventions

- **License Headers:** Include the Apache-2.0 SPDX header matching `src/main/java` (`SPDX-FileCopyrightText`, `SPDX-FileType: SOURCE`, `SPDX-License-Identifier: Apache-2.0`).
- **Javadoc & Nullability:** Keep Javadoc valid (`doclint=all,-missing`: valid HTML, accurate `@param`/`@return`/`@throws`). Use `javax.annotation.Nullable` (`jsr305`).
- **Thread Safety & Scope:** Use `enterCriticalSection` / `leaveCriticalSection` for concurrent store access. Do not touch unrelated files, `resources/stdlicenses/`, or `TestFiles/` unless required.
- **Compact, High-Coverage Tests (JUnit 4 `4.13.2`):** Keep tests concise and easy to review:
  - Use `@Parameterized` or small helpers/tables instead of copy-pasted test methods.
  - Prefer loading a minimal base document and mutating it in code for invalid/edge-case variants rather than adding large SPDX 3 JSON/JSON-LD fixture files.
  - Write focused assertions on the behavior under test rather than huge payloads.

## Build & Verification

```bash
mvn --batch-mode verify                                                      # Unit tests, Javadoc, SPDX plugin (CI)
mvn test -Dtest=ClassName                                                    # Single test class
mvn --batch-mode compile com.github.spotbugs:spotbugs-maven-plugin:spotbugs  # SpotBugs (effort=Max, threshold=High)
```

- **Code changes:** Run both `verify` and `spotbugs` above; fix any new SpotBugs findings (see `target/spotbugsXml.xml`), Javadoc errors, or compiler warnings.
- **Docs-only changes** (e.g., `AGENTS.md`, Markdown): No Maven build required.

## Contribution, PRs & Issue Communication

Follow [CONTRIBUTING.md](CONTRIBUTING.md) — humans must review, verify, and take ownership of all AI-assisted work.

- **No Autonomous Upstream Actions:** Never post comments, open PRs, or open issues upstream. Draft locally; discourage blind copy-pasting so the operator edits and posts in their own words.
- **Branches & Commits:** Use meaningful branch names without prefixes (no `feat/`, `fix/`, `chore/`); target `spec/X.X` instead of `master` for unreleased spec versions. Write concise commit messages that retain key differentiating details, always signed off with `Signed-off-by:` (`git commit -s`).
- **Small, Focused PRs:** Prefer one logical change per PR.
  - **Title:** Short, imperative, sentence-case (e.g., `Fix Spdx2to3Converter dropping packages with no relationships`); no Conventional Commits prefixes unless requested; mention `SPDX 2` / `SPDX 3` when version-specific.
  - **Description:** Cover concisely: (1) **Background & Why** (issue link + SPDX spec version/clause), (2) **What Changed** (high-level, not a diff recap), (3) **Outcome** (before/after & compatibility; use a compact table or staged steps when complex/long), (4) **Verification** (only checks actually run), plus a brief **AI disclosure**.
- **Issue & PR Replies:** Stay direct, technical, and evidence-based (cite code, tests, or spec clauses). Skip filler, praise, and speculation.
