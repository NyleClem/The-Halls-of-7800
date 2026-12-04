# Initial PMD and CPD Baseline

This assessment records the initial PMD and Copy/Paste Detector (CPD) results for GitHub
Issue #6, captured before production-code changes. It adds supplemental evidence to the
[existing quality baseline](quality-baseline.md); it does not replace that baseline or change
the established SQI methodology.

## Assessment and configuration

The owner independently verified this run on December 4, 2026, at 5:02 PM:

| Item | Result |
|---|---|
| Command | `./mvnw.cmd -B clean test pmd:pmd pmd:cpd` |
| Build | Success in 26.663 seconds |
| Maven / Java | Maven 3.9.16; Eclipse Adoptium Java 21.0.13.1, amd64 |
| Java source target | 17 |
| Maven PMD plugin | 3.28.0 |
| PMD / CPD analyzer | 7.17.0 |
| Production source files | 125 |
| JUnit | 14 passed; 0 failures, errors, or skipped |

PMD and CPD complement the existing tools rather than replacing them: JUnit checks behavior,
JaCoCo measures exercised code, PIT evaluates whether tests detect mutations, and SpotBugs
analyzes compiled bytecode for bug patterns. PMD adds source-level maintainability,
complexity, style, and correctness rules; CPD separately detects sufficiently large repeated
token sequences.

The pinned plugin targets Java 17 and uses
[`config/pmd-ruleset.xml`](../config/pmd-ruleset.xml): the bundled Maven PMD default rules
plus `CognitiveComplexity`, `CyclomaticComplexity`, and `NPathComplexity`. Analysis covers
production sources only; tests are excluded. CPD retains its default detection settings,
including the 100-token minimum.

## Initial findings

The generated PMD XML reports **103 violations and 0 processing errors**, all in production
source paths. The table counts rule violations, not unique methods; a method can be reported
by more than one complexity rule.

| Rule | Violations |
|---|---:|
| CyclomaticComplexity | 48 |
| UselessParentheses | 20 |
| CognitiveComplexity | 19 |
| NPathComplexity | 10 |
| EmptyCatchBlock | 4 |
| UnnecessaryFullyQualifiedName | 1 |
| UnusedFormalParameter | 1 |
| **Total** | **103** |

The three complexity rules account for **77 violations (74.8%)**: 48 cyclomatic, 19
cognitive, and 10 NPath findings. These are signals for review, not proof that a method is
incorrect or must be rewritten.

Representative findings from the report:

* [`Combat.attackWith`](../src/main/java/edu/towson/cosc442/halls7800/combat/Combat.java#L50)
  has cognitive and cyclomatic complexity of 19 and NPath complexity of 3,600. Consider
  focused tests for its event, effect, statistics, and death paths before deciding whether
  decomposition is warranted.
* [`CommandCodec.decode`](../src/main/java/edu/towson/cosc442/halls7800/engine/CommandCodec.java#L30)
  has cyclomatic complexity of 20. This is relevant to the roadmap's malformed-command
  validation work; test accepted and rejected encodings before changing the decoder.
* [`GameView.drawMap`](../src/main/java/edu/towson/cosc442/halls7800/ui/GameView.java#L356)
  has cognitive complexity of 34, cyclomatic complexity of 26, and NPath complexity of
  290,304. This supports the roadmap's deferred UI-testing focus, not a broad refactor by
  itself.
* [`GameSession.killMonster`](../src/main/java/edu/towson/cosc442/halls7800/engine/GameSession.java#L240)
  has cognitive complexity of 22, cyclomatic complexity of 16, and NPath complexity of
  3,552. Its reward and progression behavior merits targeted regression coverage.

PMD also reports four `EmptyCatchBlock` findings. At least one,
[`HallsApp.recordAchievements`](../src/main/java/edu/towson/cosc442/halls7800/app/HallsApp.java#L198),
documents its best-effort behavior in a comment; findings should be reviewed individually,
not removed indiscriminately.

CPD reports **0 duplication groups and 0 duplicated lines**. Duplicated lines are counted
as the sum of each group's line count multiplied by its participating locations; with no
groups, both this total and repeated lines beyond the first copy are zero.

## Reports, CI, and limitations

The run generated all four reports:

* HTML: `target/reports/pmd.html`, `target/reports/cpd.html`
* XML: `target/pmd.xml`, `target/cpd.xml`

CI runs the PMD and CPD report goals and uploads the complete `target/reports/` directory,
including the HTML support resources, plus both XML files. The workflow checks that the
reports exist and are nonempty. It does not run violation-check goals or impose
violation-based build thresholds; findings alone do not fail the build.

Static-analysis findings are heuristic indicators, not automatically defects. A zero CPD
result does not establish that no duplication exists: CPD has a minimum-token threshold and
this run's configured scope. Source XRef warnings only disable links to generated source
cross-references; they do not prevent analysis or report generation.

The results inform, but do not reorder or redefine, the existing
[quality improvement roadmap](quality-improvement-plan.md): combat complexity supports its
focused testing initiative, `CommandCodec` results align with its input-validation work,
and the `GameSession`/UI results reinforce targeted testing over broad refactoring. PMD
remains supplemental evidence and is not incorporated into the SQI formula.

## Preserved screenshots

* [PMD overview](evidence/pmd/pmd-overview.png)
* [CPD overview](evidence/pmd/cpd-overview.png)
