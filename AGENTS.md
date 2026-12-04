# Project instructions

## Controlled development

- Inspect relevant code, tests, documentation, and evidence before proposing a change.
- Before implementation, explain the problem, approach, affected files, risks, and verification plan; wait for human approval.
- Keep changes within the approved scope; avoid unrelated refactoring.
- Associate significant work with a GitHub Issue and keep changes focused for individual commits.
- Never stage, commit, push, or close GitHub Issues without explicit human authorization.
- Obtain explicit human approval before changing dependencies, Maven or CI configuration, quality-tool settings, or measurement scope.

## Application integrity

- Preserve gameplay and behavior unless an approved defect fix or feature requires a change.
- Maintain Java 17 source compatibility (`maven.compiler.release` is 17). Local JavaFX execution uses an x64 JDK 21; do not raise the source target to match the local runtime.
- Keep game rules independent of JavaFX. The UI should read game state and submit commands through existing boundaries.
- Preserve deterministic behavior: use the seeded randomness design and keep random purposes isolated. When relevant, verify same-seed generation, save/continue, and replay consistency.
- Use `ScriptedRng` for deterministic tests involving randomness when appropriate.
- Treat reports in `BUGS.md` as unconfirmed until reproduced or otherwise verified. Distinguish reported behavior from confirmed defects.
- `FEATURES.md` describes alternative requests. Get human direction on which option to implement, follow its acceptance criteria, and preserve its stated seed-generation and save/replay guarantees.

## Testing

- Use the Maven Wrapper and existing JUnit 5 infrastructure. In Git Bash on Windows, use `./mvnw.cmd`; Linux CI uses `./mvnw`.
- Structure new JUnit tests using explicit `// Arrange`, `// Act`, and `// Assert` sections.
- Use descriptive test names following `methodName_condition_expectedBehavior`. Names should communicate expected return values and observable state changes where applicable.
- Capture independent snapshots when testing preservation of mutable state.
- Tests must contain meaningful assertions that can detect incorrect behavior. Structural coverage alone does not demonstrate test effectiveness; use mutation testing when appropriate to assess assertion strength.
- Add focused regression tests for changed behavior, including relevant boundaries and equivalence partitions. Reproduce defects before fixing them whenever practical.
- Never weaken, remove, skip, or bypass tests just to obtain a passing result.
- Targeted or incremental tests may be used during development. After implementation, run the complete local regression suite with `./mvnw.cmd clean test` and report the exact command and result.

## Quality evidence

- Use JaCoCo, PIT, and SpotBugs when relevant:
  - JaCoCo: `./mvnw.cmd test`
  - PIT: `./mvnw.cmd test-compile org.pitest:pitest-maven:mutationCoverage`
  - SpotBugs: `./mvnw.cmd compile spotbugs:spotbugs`
- Do not manipulate metrics by excluding difficult code or weakening tool configurations. Do not suppress findings, remove legitimate input validation, or weaken encapsulation solely to reduce warnings. Investigate the cause and justify any necessary suppression.
- Preserve the original baseline measurements and screenshot evidence, and the established SQI methodology in `docs/quality-baseline.md`. Document later measurements separately; never overwrite original baseline results.
- Distinguish verified results from assumptions and unverified claims. Report remaining risks and limitations.

## GitHub workflow and verification

- Significant changes must be associated with GitHub Issues. An issue is not considered resolved or ready to close until independent human verification is complete and applicable CI checks pass.
- Summarize modified files, implementation decisions, test and quality results, and remaining concerns. Provide exact commands for independent local verification.
- AI-reported success does not replace human review and independent verification. Issue closure still requires explicit human authorization.

## Environment and instruction maintenance

- The developer uses VS Code and Git Bash on Windows. Do not hardcode machine-specific paths.
- Treat this file as an evolving project document: propose instruction improvements when new risks or useful practices emerge, but do not modify it without human approval.
