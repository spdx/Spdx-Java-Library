# AGENTS.md

Guidelines for AI agents contributing to **Spdx-Java-Library** (`org.spdx:java-spdx-library`).

## Project overview

Foundational Java library for processing and validating **SPDX 2.x** and **SPDX 3.x** documents on the JVM.

- **Build and target:** Apache Maven (`pom.xml`), **Java 8** source/target (CI runs **JDK 17**). Source and test code shall not use Java 9+ APIs or syntax.
- **Companion models:** `org.spdx:spdx-java-core` (`IModelStore`, `ModelRegistry`, `DefaultModelStore`), `spdx-java-model-2_X` (`SpdxModelInfoV2_X`), and `spdx-java-model-3_0` (`SpdxModelInfoV3_0`).
- **Architecture:**
  - Entry point: `org.spdx.library.SpdxModelFactory` (`SpdxModelFactory.init()`).
  - Model objects are stateless facades backed by `org.spdx.storage.IModelStore` (default: `org.spdx.storage.simple.InMemSpdxStore`).
  - Conversion: `org.spdx.library.conversion.Spdx2to3Converter`; licenses, parsing, comparison, and verification codes: `org.spdx.storage.listedlicense` and `org.spdx.utility`.
  - Serialization formats (JSON, YAML, XML, RDF, JSON-LD, tag-value, spreadsheet) live in companion store repositories; this library provides the core object model, validation, and utilities.

## Specification compliance

1. **SPDX 2 validation:** SPDX 2 JSON output shall pass validation against the official **SPDX 2 JSON Schema**.
2. **SPDX 3 validation:** SPDX 3 JSON/JSON-LD output shall pass validation against **both** the official **SPDX 3 SHACL** shapes and the **SPDX 3 JSON Schema**.
3. **Strict case sensitivity:** Code shall preserve and enforce exact spec casing for values, identifiers, enums, property names, and URLs/URIs, and shall not normalize, case-fold, or compare case-insensitively unless mandated by a cited SPDX spec clause. When casing rules are uncertain, values shall be treated as case-sensitive and the agent shall ask.
4. **Spec clause traceability:** Code comments or Javadoc shall cite the **specific clause/section and version** (e.g., SPDX 2.3 or SPDX 3.0.1) when implementing or validating spec behavior.
5. **When unsure about the spec:** Agents shall not guess; they shall ask the human operator and confirm the operator understands how the change aligns with the spec.
   - If the operator cannot reliably answer, agents should refer them to primary sources:
     - **SPDX specs:** https://spdx.org/specifications (3.0.1 terms: https://spdx.github.io/spdx-spec/v3.0.1/)
     - **SPDX usage guide:** https://spdx.github.io/using/ (2.3 → 3.0 relationship table: https://spdx.github.io/using/diff/v2.3-v3.0/#translating-from-23-to-30_8)
     - **Issues and PRs:** [Spdx-Java-Library](https://github.com/spdx/Spdx-Java-Library/issues) and [spdx-spec](https://github.com/spdx/spdx-spec/issues)
     - **Mailing list and minutes:** `spdx-tech@lists.spdx.org` (https://lists.spdx.org/g/spdx) and https://github.com/spdx/meetings
   - If the spec itself is ambiguous, appears wrong, or contains typos, agents should recommend reporting it to the mailing list or [spdx-spec](https://github.com/spdx/spdx-spec/issues) rather than implementing speculative behavior.

### SPDX 3 RDF and knowledge graph notes

SPDX 3 JSON-LD serializes a knowledge graph, not a plain JSON tree:
- **Exact IRIs:** `spdxId`, class/type URIs, and property IRIs shall be treated as opaque strings; schemes (`http`/`https`), trailing slashes, and casing shall not be normalized.
- **Graph, not tree:** `@graph` order is insignificant; nodes can be referenced multiple times, form cycles, or point to external elements (`ExternalMap` / `import`). Code shall not assume tree-only traversal.
- **Context and shape equivalence:** Code shall use the official SPDX 3 `@context` and exact term names, and shall not hardcode ad-hoc aliases or assume a single nesting shape (flat `@graph` vs. nested objects).
- **Typed literals and open world:** Exact RDF/XSD datatypes and formats shall be preserved for SHACL `sh:datatype` and JSON Schema checks. Unknown/extension properties shall not be silently dropped, and unstated constraints shall not be invented.
- **Serialization and canonicalization:** [SPDX 3.0.1](https://spdx.github.io/spdx-spec/v3.0.1/serializations/) | [SPDX 3.1-dev (unreleased)](https://spdx.github.io/spdx-spec/v3.1-dev/serializations/)

## Coding, testing, and documentation conventions

- **License headers:** New Java files shall include the Apache-2.0 SPDX header matching `src/main/java` (`SPDX-FileCopyrightText`, `SPDX-FileType: SOURCE`, `SPDX-License-Identifier: Apache-2.0`).
- **Standard library and existing dependencies:** Code should use Java 8 standard library APIs and existing project dependencies (`spdx-java-core`, `commons-lang3`, `gson`, `jsoup`, `slf4j-api`) before implementing custom utilities, and shall not add new Maven dependencies unless explicitly requested.
- **Javadoc and nullability:** Javadoc shall pass `doclint=all,-missing` (valid HTML, accurate `@param`/`@return`/`@throws`). `javax.annotation.Nullable` (`jsr305`) should be used where appropriate.
- **Documentation and comment style:** Documentation shall use ISO verbal forms (`shall` / `shall not`, `should` / `should not`, `may` / `need not`, `can` / `cannot`) and sentence case for headings. Code comments, `src/test/`, and `src/examples/` shall remain compact, omit unnecessary details that do not contribute to coverage or understanding, and state behavior accurately without overclaiming or underclaiming.
- **Thread safety and scope:** Concurrent store access shall use `enterCriticalSection` / `leaveCriticalSection`. Changes shall not touch unrelated files, `resources/stdlicenses/`, or `TestFiles/` unless required.
- **Compact, high-coverage tests (JUnit 4 `4.13.2`):** Tests shall maintain high coverage while remaining concise and easy to review:
  - Tests should use `@Parameterized` or small helpers/tables instead of copy-pasted test methods.
  - Tests should load a minimal base document and mutate it in code for invalid/edge-case variants rather than adding large SPDX 3 JSON/JSON-LD fixture files.
  - Assertions should focus on the behavior under test rather than huge payloads.

## Build and verification

```bash
mvn --batch-mode verify                                                      # Unit tests, Javadoc, SPDX plugin (CI)
mvn test -Dtest=ClassName                                                    # Single test class
mvn --batch-mode compile com.github.spotbugs:spotbugs-maven-plugin:spotbugs  # SpotBugs (effort=Max, threshold=High)
```

- **Code changes:** Agents shall run both `verify` and `spotbugs` above and shall fix any new SpotBugs findings (see `target/spotbugsXml.xml`), Javadoc errors, or compiler warnings.
- **Docs-only changes** (e.g., `AGENTS.md`, Markdown): A Maven build need not be run.

## Contribution, PRs, and issue communication

Contributions shall follow [CONTRIBUTING.md](CONTRIBUTING.md) — humans shall review, verify, and take ownership of all AI-assisted work.

- **Human-only upstream interaction:** This repository does not accept automated opening of PRs or issues, or automated comment replies from AI agents; all interaction with repository reviewers and maintainers shall be conducted by a human. Agents shall draft text locally and discourage verbatim copy-pasting so the operator reviews, edits in their own words, and owns what they post.
- **Branches and commits:** Branch names shall be meaningful and without prefixes (no `feat/`, `fix/`, `chore/`); work for unreleased spec versions shall target `spec/X.X` instead of `master`. Commit messages should be concise while retaining key differentiating details, and shall end with a `Signed-off-by:` trailer (`git commit -s`).
- **Small, focused PRs:** PRs should contain one logical change.
  - **Title:** Titles shall be short, imperative, and in sentence case (e.g., `Fix Spdx2to3Converter dropping packages with no relationships`), shall not use Conventional Commits prefixes unless requested, and should mention `SPDX 2` / `SPDX 3` when version-specific.
  - **Description:** Descriptions should concisely cover: (1) **Background and why** (issue link + SPDX spec version/clause), (2) **What changed** (high-level, not a diff recap), (3) **Outcome** (before/after and compatibility; complex or lengthy changes should use a compact comparison table or staged steps), and (4) **Verification** (only checks actually run; unrun checks shall not be claimed), plus a brief **AI disclosure**.
- **Issue and PR replies:** Replies shall be direct, technical, and evidence-based (citing code, tests, or spec clauses) and shall not include filler, praise, or speculation.
