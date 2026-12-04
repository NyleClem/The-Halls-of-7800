# The Halls of 7800 — Initial Software Quality Baseline

| Assessment detail | Value |
|---|---|
| Assessment date | December 4, 2026 |
| Baseline commit | [`b27df74`](https://github.com/NyleClem/The-Halls-of-7800/commit/b27df74) |
| Repository | [NyleClem/The-Halls-of-7800](https://github.com/NyleClem/The-Halls-of-7800) |
| Assessment type | Read-only quality baseline; no application, test, build, or CI files changed |

## 1. Assessment context and method

The Halls of 7800 is a Java/JavaFX, turn-based dungeon game built with Maven Wrapper. Per the project owner, the only project change before this baseline was correcting Maven Wrapper executable permissions for GitHub Actions; production code has not been changed.

The baseline is based on the existing JUnit, JaCoCo, PIT, and SpotBugs reports, source inspection, the existing workflow and Maven configuration, and owner-reported manual exploratory gameplay. No Maven goals were rerun to generate reports.

| Environment/tool | Baseline |
|---|---|
| Local platform | Windows on ARM |
| Local JDK | x64 Eclipse Adoptium JDK 21.0.13.1, used for JavaFX compatibility |
| Maven | 3.9.16 |
| Java compilation target | Java 17 |
| CI platform/JDK | GitHub Actions, Ubuntu, Temurin Java 17 |
| JUnit | 5.14.4 |
| JaCoCo | 0.8.12 |
| PIT | 1.30.1; JUnit 5 plugin 1.2.2 |
| SpotBugs Maven plugin | 4.10.4.1 |

The build and dependency versions are configured in [`pom.xml`](../pom.xml). The actual commands and CI behavior are described in [Section 9](#9-existing-quality-engineering-workflow). The JavaFX dependency and architecture compatibility issues encountered on the local Windows ARM environment were resolved by using an x64 JDK; these environment issues are not treated as confirmed gameplay defects.

## 2. JUnit baseline

The existing JUnit run executed **14 tests in 12 test classes**: **14 passed, 0 failures, 0 errors, and 0 skipped**. The recorded command was:

```text
./mvnw.cmd clean test
```

The passing result is useful evidence that the current tests and build pass in the recorded local environment. It does not establish comprehensive correctness: the suite is small, and the coverage and mutation results below show that many branches and behaviors remain untested or insufficiently asserted.

| Test class | Main area exercised |
|---|---|
| [`CombatResolverTest`](../src/test/java/edu/towson/cosc442/halls7800/combat/CombatResolverTest.java) | Combat resolution |
| [`EffectManagerTest`](../src/test/java/edu/towson/cosc442/halls7800/effect/EffectManagerTest.java) | Status effects |
| [`GameSessionTest`](../src/test/java/edu/towson/cosc442/halls7800/engine/GameSessionTest.java) | Session and turn behavior |
| [`TurnSchedulerTest`](../src/test/java/edu/towson/cosc442/halls7800/engine/TurnSchedulerTest.java) | Turn scheduling |
| [`UseItemCommandTest`](../src/test/java/edu/towson/cosc442/halls7800/engine/UseItemCommandTest.java) | Item-use behavior |
| [`DungeonGeneratorTest`](../src/test/java/edu/towson/cosc442/halls7800/gen/DungeonGeneratorTest.java) | Dungeon generation |
| [`InventoryTest`](../src/test/java/edu/towson/cosc442/halls7800/item/InventoryTest.java) | Inventory behavior |
| [`HighScoreTableTest`](../src/test/java/edu/towson/cosc442/halls7800/persist/HighScoreTableTest.java) | High-score table |
| [`ReplayRunnerTest`](../src/test/java/edu/towson/cosc442/halls7800/persist/ReplayRunnerTest.java) | Replay execution |
| [`FieldOfViewTest`](../src/test/java/edu/towson/cosc442/halls7800/world/FieldOfViewTest.java) | Visibility and field of view |
| [`PathfinderTest`](../src/test/java/edu/towson/cosc442/halls7800/world/PathfinderTest.java) | Pathfinding |
| [`PositionTest`](../src/test/java/edu/towson/cosc442/halls7800/world/PositionTest.java) | Position operations |

The tests focus on selected units and rules. There is no automated UI/gameplay end-to-end suite. Shop and dialogue/quest behavior, monster AI, boss phases, save/continue paths, and many failure and boundary cases need stronger automated verification.

## 3. JaCoCo coverage baseline

The aggregate values below are from the existing JaCoCo XML report. Percentages are calculated from the raw counts; instruction coverage and line coverage are separate measurements.

| Metric | Covered | Missed | Total | Coverage |
|---|---:|---:|---:|---:|
| Instructions | 10,800 | 24,627 | 35,427 | 30.49% |
| Lines | 1,847 | 4,209 | 6,056 | 30.50% |
| Branches | 665 | 2,563 | 3,228 | 20.60% |
| Methods | 428 | 740 | 1,168 | 36.64% |
| Classes | 96 | 50 | 146 | 65.75% |
| Cyclomatic complexity | 616 | 2,263 | 2,879 | 21.40% |

### Package breakdown

| Package | Instruction coverage | Line coverage | Branch coverage | Total complexity | Missed complexity |
|---|---:|---:|---:|---:|---:|
| `app` | 0.0% | 0.0% | 0.0% | 52 | 52 |
| `combat` | 35.3% | 31.3% | 14.2% | 65 | 58 |
| `effect` | 60.4% | 62.1% | 38.6% | 64 | 38 |
| `engine` | 30.5% | 30.7% | 16.9% | 616 | 487 |
| `entity` | 41.6% | 32.1% | 8.3% | 388 | 332 |
| `gen` | 50.4% | 51.2% | 40.6% | 316 | 208 |
| `item` | 38.9% | 38.0% | 21.6% | 289 | 229 |
| `persist` | 23.6% | 19.9% | 14.1% | 109 | 94 |
| `progression` | 48.7% | 50.0% | 18.6% | 57 | 49 |
| `quest` | 21.4% | 17.8% | 7.5% | 126 | 109 |
| `ui` | 0.0% | 0.0% | 0.0% | 331 | 331 |
| `ui.audio` | 0.0% | 0.0% | 0.0% | 110 | 110 |
| `util` | 83.2% | 80.5% | 63.9% | 41 | 17 |
| `world` | 74.4% | 72.3% | 54.3% | 315 | 149 |

The `entity` package has only **8.3% branch coverage** despite 41.6% instruction coverage; `engine` has 16.9% branch coverage. This leaves many alternative gameplay paths unverified. `quest` has 7.5% branch coverage, and the `app`, `ui`, and `ui.audio` packages have no coverage. In particular, the lack of automated UI coverage means manual interaction remains important even though exploratory play passed.

## 4. PIT mutation-testing baseline

The recorded command was:

```text
./mvnw.cmd test-compile org.pitest:pitest-maven:mutationCoverage
```

PIT 1.30.1 analyzed 114 classes. The aggregate report and owner-verified console results establish:

| Result | Count / value |
|---|---:|
| Generated mutants | 5,196 |
| Directly killed | 434 |
| Timed out | 8 |
| Reported detected, including timeouts | 442 |
| Survived | 673 |
| No coverage | 4,081 |
| Mutants with test coverage | 1,115 |
| Reported mutation score | 442/5,196 = 8.51% (9% rounded) |
| Reported test strength | 442/1,115 = 39.64% (40% rounded) |
| Direct mutation kill rate | 434/5,196 = 8.35% |
| Uncovered mutant percentage | 4,081/5,196 = 78.54% |
| PIT line coverage | 1,749/6,005 = 29.13% |

**Interpretation:** directly killed mutants are mutations for which a test failed as expected; timed-out mutants are inconclusive and are not direct kills. Surviving mutants were executed without being detected by tests. Uncovered mutants were not reached by tests. The report's 442 detected total includes the eight timeouts, so the direct-kill rate is shown separately.

### Package mutation results

“Detected” is the PIT report's package mutation-coverage count and includes any timed-out mutants aggregated into the report's killed total. Surviving and uncovered values below reconcile to the report's test-covered and generated counts.

| Package | Generated | Detected* | Survived | No coverage | PIT line coverage |
|---|---:|---:|---:|---:|---:|
| `app` | **90** | 0 | 0 | 90 | 0% |
| `combat` | 98 | 18 | 15 | 65 | 31% |
| `effect` | 70 | 21 | 16 | 33 | 59% |
| `engine` | 797 | 92 | 116 | 589 | 29% |
| `entity` | 536 | 31 | 62 | 443 | 30% |
| `gen` | 449 | 23 | 193 | 233 | 51% |
| `item` | 331 | 42 | 25 | 264 | 37% |
| `persist` | 121 | 23 | 3 | 95 | 20% |
| `progression` | 88 | 1 | 21 | 66 | 48% |
| `quest` | 181 | 1 | 17 | 163 | 17% |
| `ui` | 1,723 | 0 | 0 | 1,723 | 0% |
| `ui.audio` | 161 | 0 | 0 | 161 | 0% |
| `util` | 80 | 24 | 48 | 8 | 75% |
| `world` | 471 | 166 | 157 | 148 | 70% |
| **Total** | **5,196** | **442** | **673** | **4,081** | **29% aggregate** |

**Package discrepancy:** the supplied package list initially gave `app` as 57 mutants. The existing PIT report's app package page and index show **90** (`0/90`). The supplied package counts with 57 sum to 5,163; replacing 57 with the report value 90 makes the package generated counts reconcile to 5,196. This baseline uses the existing report value and flags the discrepancy rather than silently retaining the conflicting figure. Other package generated/detected counts match the report.

`progression` has 48% line coverage but only 1/88 detected mutants and 5% test strength. `gen` has 51% line coverage but only 23/449 detected mutants and 11% test strength. These figures indicate that reaching code is not consistently translating into tests that detect behavior changes.

## 5. SpotBugs baseline

SpotBugs 4.10.4.1 was run with the following recorded commands:

```text
./mvnw.cmd spotbugs:spotbugs
./mvnw.cmd spotbugs:check
./mvnw.cmd spotbugs:gui
```

The XML report contains **48 findings and 0 analysis errors**. `spotbugs:check` failed because findings were present; analysis itself completed without errors. All findings have reported priority 2.

### Findings by SpotBugs category

| Category | Findings |
|---|---:|
| `BAD_PRACTICE` | 24 |
| `MALICIOUS_CODE` | 21 |
| `STYLE` | 3 |
| **Total** | **48** |

The SpotBugs GUI labels the three `STYLE` findings as “Dodgy code.” The `MALICIOUS_CODE` category is a tool category; it does **not** establish that the application contains malicious code.

### Findings by bug pattern

| Pattern | Findings |
|---|---:|
| `CT_CONSTRUCTOR_THROW` | 24 |
| `EI_EXPOSE_REP` | 12 |
| `EI_EXPOSE_REP2` | 6 |
| `MS_PKGPROTECT` | 3 |
| `DCN_NULLPOINTER_EXCEPTION` | 1 |
| `ICAST_IDIV_CAST_TO_DOUBLE` | 1 |
| `IM_BAD_CHECK_FOR_ODD` | 1 |
| **Total** | **48** |

The three specific findings for follow-up are:

| Class/method | Source line | Pattern | Priority |
|---|---:|---|---:|
| [`CommandCodec.decode`](../src/main/java/edu/towson/cosc442/halls7800/engine/CommandCodec.java#L48) | 48 | `DCN_NULLPOINTER_EXCEPTION` | 2 |
| [`RoomDecorator.paintPillars`](../src/main/java/edu/towson/cosc442/halls7800/gen/RoomDecorator.java#L156) | 156 | `IM_BAD_CHECK_FOR_ODD` | 2 |
| [`SymbolLegend.draw`](../src/main/java/edu/towson/cosc442/halls7800/ui/SymbolLegend.java#L136) | 136 | `ICAST_IDIV_CAST_TO_DOUBLE` | 2 |

These are tool-reported findings, not confirmed functional defects. In particular, constructor-throws findings can be associated with deliberate validation; legitimate validation should not be removed just to reduce warning counts. Mutable representation warnings should be reviewed individually to distinguish intentional engine access from unsafe exposure.

## 6. Maintainability and cyclomatic complexity

Complexity values were read from the JaCoCo XML report. Class complexity is the aggregate of its methods; it should not be confused with the complexity of any one method.

### Ten highest-complexity classes

| Class | Total complexity | Missed complexity |
|---|---:|---:|
| [`GameSession`](../src/main/java/edu/towson/cosc442/halls7800/engine/GameSession.java) | 157 | 116 |
| [`GameView`](../src/main/java/edu/towson/cosc442/halls7800/ui/GameView.java) | 138 | 138 |
| [`MonsterAi`](../src/main/java/edu/towson/cosc442/halls7800/entity/MonsterAi.java) | 90 | 90 |
| [`RoomDecorator`](../src/main/java/edu/towson/cosc442/halls7800/gen/RoomDecorator.java) | 90 | 52 |
| [`Floor`](../src/main/java/edu/towson/cosc442/halls7800/world/Floor.java) | 87 | 53 |
| [`Player`](../src/main/java/edu/towson/cosc442/halls7800/entity/Player.java) | 83 | 69 |
| [`TitleScreen`](../src/main/java/edu/towson/cosc442/halls7800/ui/TitleScreen.java) | 81 | 81 |
| [`UseItemCommand`](../src/main/java/edu/towson/cosc442/halls7800/engine/UseItemCommand.java) | 71 | 67 |
| [`TileRenderer`](../src/main/java/edu/towson/cosc442/halls7800/ui/TileRenderer.java) | 67 | 67 |
| [`Room`](../src/main/java/edu/towson/cosc442/halls7800/world/Room.java) | 61 | 26 |

### Highest-complexity methods

Ties are retained, so this table contains all methods at the cutoff rather than arbitrarily omitting tied methods. Branch counts are covered/total.

| Method | Complexity | Missed complexity | Branches covered/total |
|---|---:|---:|---:|
| [`GameView.keyPressed`](../src/main/java/edu/towson/cosc442/halls7800/ui/GameView.java) | 39 | 39 | 0/64 |
| [`GameView.drawMap`](../src/main/java/edu/towson/cosc442/halls7800/ui/GameView.java) | 30 | 30 | 0/58 |
| [`MoveCommand.execute`](../src/main/java/edu/towson/cosc442/halls7800/engine/MoveCommand.java) | 21 | 19 | 11/40 |
| [`MonsterAi.takeTurn`](../src/main/java/edu/towson/cosc442/halls7800/entity/MonsterAi.java) | 21 | 21 | 0/37 |
| [`AudioPlayer.soundFor`](../src/main/java/edu/towson/cosc442/halls7800/ui/audio/AudioPlayer.java) | 21 | 21 | 0/22 |
| [`Combat.attackWith`](../src/main/java/edu/towson/cosc442/halls7800/combat/Combat.java) | 19 | 19 | 0/36 |
| [`TileRenderer.drawTerrain`](../src/main/java/edu/towson/cosc442/halls7800/ui/TileRenderer.java) | 18 | 18 | 0/23 |
| [`AchievementTracker.check`](../src/main/java/edu/towson/cosc442/halls7800/progression/AchievementTracker.java) | 17 | 16 | 11/32 |
| [`GameView.refresh`](../src/main/java/edu/towson/cosc442/halls7800/ui/GameView.java) | 17 | 17 | 0/32 |
| [`Combat.report`](../src/main/java/edu/towson/cosc442/halls7800/combat/Combat.java) | 16 | 16 | 0/30 |
| [`CombatResolver.resolve`](../src/main/java/edu/towson/cosc442/halls7800/combat/CombatResolver.java) | 16 | 15 | 12/30 |
| [`GameSession.killMonster`](../src/main/java/edu/towson/cosc442/halls7800/engine/GameSession.java) | 16 | 16 | 0/30 |
| [`FloorValidator.validate`](../src/main/java/edu/towson/cosc442/halls7800/gen/FloorValidator.java) | 16 | 13 | 17/30 |

Nine of these thirteen methods have zero branch coverage. High complexity creates more possible decision paths to verify; when automated tests cover none of those branches, changes in those methods carry increased risk of introducing regressions that the suite will not detect.

The method complexity distribution is:

| Complexity band | Methods |
|---|---:|
| 1–10 | 1,131 |
| 11–20 | 32 |
| 21–30 | 4 |
| Greater than 30 | 1 |
| **Total** | **1,168** |

There are **37 methods with complexity greater than 10**, the maximum method complexity is **39**, and average method complexity is approximately **2.46**. The low average reflects the large number of simple methods; it does not offset the risk concentrated in individual hotspots such as input handling, rendering, movement, combat, and monster behavior. Several of the highest-complexity methods have no covered branches.

## 7. Manual exploratory gameplay

The project owner reports manually launching and playing the game. These are **human-reported exploratory results**, not automated tests, exhaustive validation, or a repeatable coverage measure.

**Summary: 8 scenarios assessed, 8 passed, 0 failed, and 0 untested.**

| Exploratory scenario | Result |
|---|---|
| Startup and menus | Passed |
| Movement and exploration | Passed |
| Combat | Passed |
| Inventory and items | Passed |
| Traps and status effects | Passed |
| NPCs and shops | Passed |
| Floor progression | Passed |
| Save and continue | Passed |

No unexpected gameplay behavior was reported during that exploratory session. Ordinary save/continue worked, but the specifically reported replay inconsistency in [bug report #4](../BUGS.md) remains unverified. The game’s controls and intended rules are summarized in [`HOW_TO_PLAY.md`](../HOW_TO_PLAY.md).

## 8. Preliminary source inspection and reported defects

These are preliminary maintainability observations and defect hypotheses, not a declaration that all issues are confirmed:

- [`GameSession`](../src/main/java/edu/towson/cosc442/halls7800/engine/GameSession.java) coordinates multiple gameplay concerns, including command submission, turn progression, monster deaths, rewards, and replay recording. This centralization increases coupling and makes regression testing important.
- [`GameView`](../src/main/java/edu/towson/cosc442/halls7800/ui/GameView.java) combines input handling and rendering; both are untested by the current automated suite.
- Combat, movement, AI, item handling, and achievement logic contain complex paths with insufficient branch and mutation coverage.
- [`Shop.buy`](../src/main/java/edu/towson/cosc442/halls7800/quest/Shop.java#L93) spends gold and removes stock before attempting to add the item to the inventory (lines 102–105). If insertion fails, the method returns a full-inventory message without reversing those earlier changes. This is a plausible explanation for the documented report, but still requires targeted behavioral verification.
- [`GameSession.submit`](../src/main/java/edu/towson/cosc442/halls7800/engine/GameSession.java#L132) records the command only in the non-stunned branch. A stunned turn therefore appears to be omitted from the action record. Its relationship to the reported continue/replay inconsistency is a hypothesis pending reproduction.
- [`CommandCodec.decode`](../src/main/java/edu/towson/cosc442/halls7800/engine/CommandCodec.java#L48) catches `NullPointerException` together with malformed-input exceptions. This may obscure an unexpected null defect; it is not itself proof of incorrect behavior.
- The `RoomDecorator.paintPillars` and `SymbolLegend.draw` SpotBugs findings merit behavioral review. Their existence does not establish that the reported behavior is wrong.
- Mutable internal representations should be reviewed one API at a time; some may be intentional engine design. The `quest` package’s low coverage and mutation results make shop and dialogue behavior particularly promising areas for focused automated tests.

### Existing player reports and verification status

All five reports in [`BUGS.md`](../BUGS.md) are described there as unconfirmed. Their targeted verification remains **pending**:

| ID | Reported behavior | Targeted verification |
|---|---|---|
| #1 | Shielding does not prevent poison after a fully absorbed hit | Pending reproduction and regression scenario |
| #2 | A failed Conover purchase loses gold and removes stock | Pending reproduction and regression scenario |
| #3 | Archivist counts stacked requirements pages as one page | Pending reproduction and regression scenario |
| #4 | Continue/replay may restore a different state, possibly after a snare | Pending reproduction using the reported seed/actions; ordinary save/continue passing does not close this report |
| #5 | Hidden trapdoor may bypass a living floor guardian | Pending reproduction and regression scenario |

No player-reported issue is reclassified here as an independently confirmed defect. Before fixing any verified issue, preserve its original behavior with a reproducible test or equivalent evidence where feasible.

## 9. Existing quality-engineering workflow

The current [GitHub Actions workflow](../.github/workflows/quality.yml) runs on pushes and pull requests, sets up Temurin Java 17, and executes:

```text
./mvnw -B clean test
```

It passes after the Maven Wrapper executable-permission correction. The JaCoCo report goal is bound to the Maven `test` phase in [`pom.xml`](../pom.xml), so CI runs report generation, but the workflow does not publish reports as artifacts.

| Capability | Current state |
|---|---|
| Automated build and JUnit in CI | Yes |
| JaCoCo report generation in CI | Yes |
| JaCoCo report artifact publication | No |
| SpotBugs in CI | No |
| PIT in CI | No |
| Coverage or mutation quality gate in CI | No |

GitHub Actions versions currently produce a Node.js 20 deprecation warning. This is a workflow maintenance item, distinct from application behavior. Future quality changes are expected to be tracked through GitHub Issues, focused commits, and independent verification; these are planned improvements, not part of the current workflow.

## 10. Approved Software Quality Index (SQI)

The SQI is an **approved custom, project-specific comparative measure**. It is not an industry-standard software-quality score or an academic grading rubric. Keep the weights and formulas below unchanged during the final comparative assessment unless the project owner approves a methodology change.

### Dimension scores and weighted result

Unrounded values are used in the weighted sum; displayed results are rounded to two decimal places.

| Dimension | Weight | Baseline score | Weighted contribution |
|---|---:|---:|---:|
| Test coverage | 20% | 27.95 | 5.59 |
| Mutation effectiveness | 20% | 8.35 | 1.67 |
| Static analysis | 15% | 52.00 | 7.80 |
| Maintainability | 15% | 51.00 | 7.65 |
| Functional correctness | 20% | 50.00 | 10.00 |
| Engineering workflow | 10% | 60.00 | 6.00 |
| **Provisional overall SQI** | **100%** |  | **38.71/100** |

The functional score has **50 verified points** from the eight passing exploratory scenarios. The five defect regression scenarios have not yet been verified and currently contribute no points; they account for up to 50 additional functional points, or 10 weighted overall points. A reported defect reproduced as a failure does not earn a passing-scenario point. Record original behavior before a fix where feasible, and use that evidence for the final comparative assessment without changing the formula.

### Approved formulas

**Test coverage (20% weight)**

```text
0.15 × instruction coverage
+ 0.35 × line coverage
+ 0.35 × branch coverage
+ 0.15 × method coverage
```

Using percentages from the raw JaCoCo counts gives **27.95424343**, displayed as **27.95**.

**Mutation effectiveness (20% weight)**

```text
100 × directly killed mutants / total generated mutants
```

Timeouts are not direct kills; uncovered mutants remain in the denominator. The baseline is `100 × 434 / 5,196 = 8.35257891`, displayed as **8.35**.

**Static analysis (15% weight)**

```text
max(0, 100 − 5 × priority-1 findings
        − 1 × priority-2 findings
        − 0.5 × priority-3 findings)
```

All 48 findings are priority 2, so the baseline is **52**. Use the same SpotBugs configuration and priority classification during reassessment; disclose any necessary configuration change.

**Maintainability (15% weight)**

```text
max(0, 100 − N11–20 − 3 × N21–30 − 5 × N>30)
```

With 32 methods in the 11–20 band, 4 in the 21–30 band, and 1 above 30, the baseline is `100 − 32 − 12 − 5 = 51`.

**Functional correctness (20% weight)**

Fifty points are allocated to the eight fixed exploratory scenarios (6.25 points each); fifty points are allocated to the five reported-defect regression scenarios (10 points each). Failed or unverified scenarios earn no verified points. Report failures and unverified scenarios separately.

**Engineering workflow (10% weight)**

| Criterion | Points |
|---|---:|
| Automated CI build and JUnit | 40 |
| Automated JaCoCo report generation | 20 |
| CI quality-report artifact publication | 10 |
| Automated SpotBugs analysis | 15 |
| Automated PIT analysis | 15 |

The baseline is `40 + 20 = 60`.

### Limitations of the SQI

The weights are project-owner choices rather than universal constants. The static-analysis score is sensitive to finding counts and consistent priority configuration; maintainability is sensitive to complexity-band thresholds; and functional scoring depends on the defined scenario set and the quality of its evidence. SQI values are most useful for comparing this project against its own later baseline under the same rules. Raw report metrics and scenario outcomes must remain visible alongside the index.

## 11. Baseline conclusion

The owner-reported exploratory session found the game functional in eight tested scenarios, and all 14 existing JUnit tests pass. However, **30.50% line coverage, 20.60% branch coverage, and an 8.35% direct mutation kill rate** do not provide strong automated confidence in correctness. Important complexity hotspots overlap with uncovered gameplay and UI paths; SpotBugs reports 48 priority-2 findings; and all five player-reported defects remain pending targeted verification.

Meaningful improvement should focus on focused regression tests for the reported behaviors, game-session/replay logic, combat and movement edge cases, generation and progression mutations, shop/dialogue behavior, and UI input/rendering. The current evidence is not sufficient for a confident production-readiness recommendation.

## 12. Evidence and reconciliation

The owner reports executing a read-only PowerShell audit directly against the JaCoCo and SpotBugs XML reports; all final reconciliation and confirmed-baseline checks passed. The audit verified package, class, and method additive counters, complexity distribution, SpotBugs totals, categories, patterns, priorities, and specific finding locations. The audit initially queried `DODGY` as a SpotBugs category; the final audit corrected this to `STYLE` and passed.

This assessment independently checked the JaCoCo aggregate and package counters and the SpotBugs total, error count, categories, pattern counts, priorities, and three finding locations directly from XML. The PIT report index and package pages were checked without rerunning PIT. The `app` mutant discrepancy is documented in [Section 4](#4-pit-mutation-testing-baseline).

Existing report locations:

These are locally generated reports and are not expected to be directly available in the public GitHub repository. The paths below refer to the local workspace where the reports were generated:

- `target/site/jacoco/index.html`
- `target/site/jacoco/jacoco.xml`
- `target/pit-reports/index.html`
- `target/spotbugsXml.xml`

### Baseline Screenshot Evidence

The following four baseline evidence screenshots are preserved in the repository:

| Screenshot | Supporting evidence |
|---|---|
| [JaCoCo overview](evidence/baseline/jacoco-overview.png) | Aggregate and package-level coverage and complexity measurements. |
| [JaCoCo engine breakdown](evidence/baseline/jacoco-engine.png) | Class-level coverage and complexity hotspots within the core game engine. |
| [PIT overview](evidence/baseline/pit-overview.png) | Initial mutation coverage, test strength, and package-level mutation results. |
| [SpotBugs summary](evidence/baseline/spotbugs-summary.png) | 48 findings: 24 bad practice, 21 malicious code vulnerability category, and 3 dodgy code findings. |
