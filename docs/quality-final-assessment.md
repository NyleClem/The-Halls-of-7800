# The Halls of 7800 - Final Software Quality Assessment

**Assessment date:** December 4, 2026  
**Assessment scope:** Baseline-to-final comparison for Issue #20  
**Final evidence:** [GitHub Actions run 47475012000](https://github.com/NyleClem/The-Halls-of-7800/actions/runs/47475012000), attempt 1, artifact `quality-reports-47475012000-1.zip`

## 1. Executive summary

The final independently verified quality evidence shows measurable improvement in automated test coverage, mutation effectiveness, functional regression verification, and engineering workflow. JUnit grew from 14 tests to 96 tests across 22 test classes; instruction, line, branch, method, class, and complexity coverage all increased; and the direct PIT mutation kill rate rose from 8.35% to 24.26%.

The final Software Quality Index (SQI) is **53.01095814/100**, compared with the **38.71136447/100** baseline. This is an improvement of **14.30 points**, or **36.94% relative**. The gain is driven primarily by expanded coverage and mutation effectiveness, plus the final engineering workflow score and three verified defect regressions.

Quality improvement is real but incomplete. SpotBugs remains at **48 priority-2 findings**, maintainability worsened by one method in a higher-complexity band, and PMD increased from **103** findings to **108** findings. The replay inconsistency and trapdoor guardian-bypass reports remain unresolved, and shrine save/continue persistence has not been independently verified. The project is therefore recommended for **continued controlled beta testing**, not an unrestricted production release.

## 2. Assessment methodology and evidence provenance

This assessment compares the preserved original baseline with independently verified final results supplied for GitHub Actions workflow run 47475012000, attempt 1. It preserves the baseline methodology and frozen SQI formulas in [quality-baseline.md](quality-baseline.md).

Evidence sources are:

- JUnit, JaCoCo, PIT, SpotBugs, PMD, and CPD final reports in `quality-reports-47475012000-1.zip`;
- the existing [quality baseline](quality-baseline.md);
- the [quality improvement plan](quality-improvement-plan.md);
- the [initial PMD and CPD baseline](pmd-baseline.md);
- the [Shrine Altar verification report](shrine-altar-verification.md);
- independently verified defect evidence in [BUGS.md](../BUGS.md);
- the repository [quality workflow](../.github/workflows/quality.yml).

The baseline reports were generated locally on Windows with Eclipse Adoptium Java 21. The final automated reports were generated in Ubuntu GitHub Actions CI with Temurin Java 17. Both source compilations target Java 17, but the operating system and JDK runtime differ. This environment difference limits direct comparison and should be considered when interpreting exact metrics. The workflow itself executes JUnit/JaCoCo, SpotBugs, PMD/CPD, PIT, report-completeness checks, and artifact upload under Java 17.

Final JUnit and static-analysis counts are presented as independently verified final values. They are not inferred from local target directories or re-run Maven goals.

## 3. Baseline-to-final comparison

| Area | Baseline | Final | Change |
|---|---:|---:|---:|
| JUnit tests | 14 tests in 12 test classes | 96 tests in 22 test classes | +82 tests; 585.71% growth |
| JUnit failures/errors/skipped | 0 / 0 / 0 | 0 / 0 / 0 | Unchanged |
| JaCoCo instructions | 10,800 / 35,427 = 30.49% | 14,978 / 35,765 = 41.88% | +11.39 percentage points |
| JaCoCo lines | 1,847 / 6,056 = 30.50% | 2,648 / 6,129 = 43.20% | +12.70 percentage points |
| JaCoCo branches | 665 / 3,228 = 20.60% | 1,197 / 3,300 = 36.27% | +15.67 percentage points |
| JaCoCo methods | 428 / 1,168 = 36.64% | 621 / 1,172 = 52.99% | +16.35 percentage points |
| JaCoCo classes | 96 / 146 = 65.75% | 113 / 146 = 77.40% | +11.65 percentage points |
| JaCoCo complexity | 616 / 2,879 = 21.40% | 1,068 / 2,919 = 36.59% | +15.19 percentage points |
| PIT generated mutants | 5,196 | 5,256 | +60 |
| PIT directly killed | 434 | 1,275 | +841 |
| PIT timed out | 8 | 8 | 0 |
| PIT survived | 673 | 465 | -208 |
| PIT no coverage | 4,081 | 3,508 | -573 |
| PIT direct kill rate | 434 / 5,196 = 8.35% | 1,275 / 5,256 = 24.26% | +15.91 percentage points |
| PIT reported detected | 442 including timeouts | 1,283 including timeouts | +841 |
| PIT reported detection rate | 442 / 5,196 = 8.51% | 1,283 / 5,256 = 24.41% | +15.90 percentage points |
| PIT reported test strength | 442 / 1,115 = 39.64% | 1,283 / 1,748 = 73.40% | +33.76 percentage points |
| SpotBugs findings | 48 priority 2 | 48 priority 2 | 0; no reduction |
| Methods complexity 11-20 | 32 | 32 | 0 |
| Methods complexity 21-30 | 4 | 5 | +1 |
| Methods complexity above 30 | 1 | 1 | 0 |
| Methods above complexity 10 | 37 | 38 | +1 |
| PMD findings | 103 | 108 | +5 |
| CPD duplication groups | 0 | 0 | 0 |
| Exploratory gameplay | 8 passed, 0 failed, 0 untested | 7 passed, 0 failed, 1 untested | Save/continue untested instead of passed |
| Engineering workflow score | 60 | 100 | +40 |
| Overall SQI | 38.71136447 | 53.01095814 | +14.30 points |

## 4. Interpretation of coverage and mutation improvements

The JUnit increase of 82 tests and corresponding JaCoCo gains indicate substantially wider automated exercise of production behavior. Branch coverage increased from 20.60% to 36.27%, a gain of 15.67 percentage points and approximately 76% relative improvement; method coverage increased from 36.64% to 52.99%. These improvements reduce the amount of unexecuted code, but neither coverage nor test count alone proves correctness.

PIT provides stronger evidence of assertion effectiveness. The direct kill rate increased from 8.35% to 24.26%, and the reported test strength increased from 39.64% to 73.40%. PIT directly killed 841 additional mutants, while surviving mutants fell from 673 to 465 and uncovered mutants fell from 4,081 to 3,508.

The final figures are still limited: 3,508 mutants remain uncovered, and PIT's reported detection rate includes 8 timed-out mutants. Timed-out mutants are not direct kills and should not be interpreted as stronger evidence. Coverage and mutation improvements demonstrate meaningful progress, not comprehensive mutation confidence.

## 5. Static analysis, complexity, PMD and CPD results

### SpotBugs

Final SpotBugs reports **48 findings, all priority 2**. The count is unchanged from the baseline, so there is **no evidence of a reduction** in static-analysis warnings. The 48 findings must not be described as removed or resolved. They remain heuristic warnings to be reviewed by finding pattern and source context.

### JaCoCo method-complexity distribution

The final maintainability distribution is:

| Complexity band | Baseline methods | Final methods |
|---|---:|---:|
| 1-10 | 1,131 | 1,134 |
| 11-20 | 32 | 32 |
| 21-30 | 4 | 5 |
| Above 30 | 1 | 1 |
| Total | 1,168 | 1,172 |

Methods above complexity 10 increased from 37 to 38. The maintainability dimension therefore decreased from 51 to 48 under the frozen formula.

### PMD

The PMD and CPD comparisons use the initial Task 4 PMD/CPD measurements as the baseline.

Final PMD findings increased from 103 to 108:

| Rule | Final findings |
|---|---:|
| CyclomaticComplexity | 50 |
| CognitiveComplexity | 21 |
| UselessParentheses | 20 |
| NPathComplexity | 10 |
| EmptyCatchBlock | 4 |
| CollapsibleIfStatements | 1 |
| UnusedFormalParameter | 1 |
| UnnecessaryFullyQualifiedName | 1 |
| **Total** | **108** |

The increases in complexity-rule findings and total findings are evidence of additional or newly reported source complexity signals, not proof that 108 findings are defects. PMD remains supplemental to JUnit, JaCoCo, PIT, and SpotBugs. Its warnings require source-context review before refactoring.

### CPD

CPD reports **zero duplication groups** at the configured 100-token threshold. This result is unchanged from the initial PMD/CPD baseline. CPD does not establish that no duplication exists below the configured threshold.

## 6. Functional reassessment and defect verification

The final exploratory gameplay results are human-reported manual verification, not an automated or exhaustive test. The final assessment found:

| Scenario | Result |
|---|---|
| Startup and menus | Passed |
| Movement and exploration | Passed |
| Combat | Passed |
| Inventory and items | Passed |
| Traps and status effects | Passed |
| NPCs and shops | Passed |
| Floor progression | Passed |
| Save and continue | Untested |

Seven scenarios passed, zero failed, and save/continue remained untested.

Three original beta defect reports were independently reproduced, corrected, and regression tested:

- **Issue #7 - failed purchase transaction:** stock, gold, and identification state are protected from failed inventory insertion.
- **Issue #8 - stacked quest-item counting:** quest-item quantities are counted rather than stack objects.
- **Issue #10 - poison after fully absorbed attacks:** status effects are not applied when shield absorption leaves no damage. The shield correction intentionally changes RNG consumption for fully absorbed attacks, by avoiding the on-hit effect RNG roll; this creates a potential historical replay compatibility risk until replay behavior is verified for those attacks.

One independently discovered defect was also corrected:

- **Issue #13 - malformed stair command decoding:** valid `S:D` and `S:U` commands remain supported, and malformed variants are rejected.

Issue #13 is credited for its corrected behavior and regression evidence, but it is not assigned an additional point in the frozen functional formula.

The following original beta reports remain unresolved:

- Replay inconsistency, including the possibility that snare/stun turns affect restored state;
- Trapdoor guardian bypass, where trapdoor progression may bypass a living guardian.

Ordinary save/continue exploration, without exact replay evidence for the reported seed/action conditions, does not close the replay report.

## 7. Feature and Easter egg verification

### Shrine Altars - Issue #18

The Shrine Altar implementation and 12 ShrineAltarTest acceptance tests passed. Three frozen compatibility tests also passed:

- fixed Atrium/Sanctum terrain layouts;
- procedural terrain, monster, and item fingerprints for selected seeds and depths;
- a captured Atrium replay sequence.

Compatibility evidence covers selected seeds and one captured replay sequence, not every historical run. Shrine save/continue persistence remains independently unverified. The attempted integration check did not reach a shrine and was withdrawn; the failed attempt is documented in [issue-18-replay-attempt.txt](evidence/features/issue-18-replay-attempt.txt).

Gold is not droppable through the existing inventory API, so gold-drop behavior could not be exercised in the Shrine drop acceptance test. This is a limitation of the existing inventory interface, not an affirmative result for that scenario.

### Tiger statue Easter egg - Issue #19

Issue #19 has three passing tests and successful manual gameplay verification with a screenshot. The screenshot evidence is preserved at [issue-19-easter-egg.png](evidence/features/issue-19-easter-egg.png).

Neither the Shrine feature nor the tiger-statue Easter egg adds points to the frozen functional formula.

### Broader quality improvements

- **Issue #9 - inventory, shop, and quest regression coverage:** 20 additional inventory, shop, and quest regression tests.
- **Issue #11 - combat and status-effect regression coverage:** 18 additional combat and status-effect regression tests.
- **Issue #17 - floor item collection snapshots:** structural snapshots protect floor item collections against unauthorized structural mutation, with five tests. This verifies structural snapshot behavior; it does not claim deep immutability or reduced SpotBugs findings.

## 8. Final SQI formulas and weighted contributions

The original formulas and weights are preserved exactly.

| Dimension | Weight | Baseline | Baseline weighted contribution | Final | Final weighted contribution |
|---|---:|---:|---:|---:|---:|
| Coverage | 20% | 27.95424343 | 5.590848686 | 42.04679982 | 8.409359964 |
| Mutation effectiveness | 20% | 8.35257891 | 1.670515782 | 24.25799087 | 4.851598174 |
| Static analysis | 15% | 52 | 7.800000000 | 52 | 7.800000000 |
| Maintainability | 15% | 51 | 7.650000000 | 48 | 7.200000000 |
| Functional correctness | 20% | 50 | 10.000000000 | 73.75 | 14.750000000 |
| Engineering workflow | 10% | 60 | 6.000000000 | 100 | 10.000000000 |
| **SQI** | **100%** | **38.71136447** | **38.71136447** | **53.01095814** | **53.01095814** |

### Engineering workflow scoring

The original engineering workflow criteria and points are:

- Automated CI build and JUnit: 40
- Automated JaCoCo: 20
- CI artifact publication: 10
- Automated SpotBugs: 15
- Automated PIT: 15

Final total: **100**.

### Coverage formula

```text
100 × (0.15 × 14978/35765 + 0.35 × 2648/6129 + 0.35 × 1197/3300 + 0.15 × 621/1172) = 42.04679982
```

### Mutation formula

```text
100 × directly killed mutants / generated mutants
```

The final result is `100 × 1275 / 5256 = 24.25799087`. Timed-out mutants are not direct kills.

### Static-analysis formula

```text
max(0,
  100
  - 5 × priority-1 findings
  - 1 × priority-2 findings
  - 0.5 × priority-3 findings)
```

All 48 final findings are priority 2, preserving the score of `100 - 48 = 52`.

### Maintainability formula

```text
max(0,
  100
  - N11–20
  - 3 × N21–30
  - 5 × N>30)
```

The final result is `100 - 32 - 3 × 5 - 5 × 1 = 48`.

### Functional formula

The final functional calculation is:

```text
7 × 6.25 + 3 × 10 = 73.75
```

Seven passed exploratory scenarios contribute 43.75 points, and the three verified original defect regressions contribute 30 points. Save/continue remains untested. Issue #13, Issue #18, and Issue #19 are important work but do not add points under the frozen formula.

The baseline-to-final SQI improvement is:

```text
53.01095814 - 38.71136447 = 14.29859367 points
14.29859367 / 38.71136447 × 100 = 36.94% relative improvement
```

## 9. Remaining risks and prioritized future work

1. **Complete replay and save/continue verification (high priority).** Reproduce the seed 61 replay inconsistency and compare complete state before and after save/continue, including turn effects, monsters, player state, inventory, floor contents, quests, and progression.
2. **Verify and correct trapdoor guardian progression (high priority).** Use deterministic guardian-floor coverage to verify that trapdoors cannot bypass a living guardian and that valid post-defeat progression remains intact.
3. **Complete Shrine persistence verification (high priority).** Exercise shrine drops through save/continue and replay, including charge consumption and independent altar state. Verify historical compatibility beyond the selected Atrium replay and selected seeds.
4. **Increase mutation coverage for uncovered gameplay paths (high priority).** Prioritize save/replay, movement, monster AI, quest/shop, combat, traps, and status-effect boundaries. Increase meaningful assertions rather than simply maximizing test count.
5. **Investigate complexity and PMD regression (medium priority).** The final increase to 38 methods above complexity 10 and 108 PMD findings warrants review of concentrated hotspots. Use focused tests and narrowly justified decomposition rather than broad UI or session rewrites.
6. **Triage and improve SpotBugs findings (medium priority).** Preserve validation and legitimate encapsulation while reviewing the unchanged 48 findings for confirmed defects or safe remediation. Do not suppress findings merely to improve the count.
7. **Address remaining automated coverage gaps (medium priority).** Prioritize UI input/rendering and end-to-end save/replay behavior, using headless or deterministic boundaries where practical.
8. **Resolve gold and shrine API limitations (low to medium priority).** Confirm whether gold is intentionally non-droppable and document or extend the inventory/drop API only if product behavior requires it.

## 10. Release-readiness recommendation

**Recommendation:** continue controlled beta testing. Do not recommend an unrestricted production release yet.

The final evidence is materially stronger than the baseline: JUnit passes with no failures or skips, coverage and mutation effectiveness improve substantially, and all major defect regressions tested so far pass. Engineering workflow now includes automated JUnit, JaCoCo, artifact publication, SpotBugs, PIT, PMD/CPD, and report completeness verification.

Release remains guarded by unresolved replay and trapdoor reports, incomplete Shrine save/continue verification, unchanged static-analysis findings, higher PMD findings, and a small worsening of the maintainability distribution. These are sufficient reasons to require focused verification and independent review before unrestricted release.

## 11. Evidence references

- [Final GitHub Actions run 47475012000](https://github.com/NyleClem/The-Halls-of-7800/actions/runs/47475012000)
- [Original quality baseline](quality-baseline.md)
- [Quality improvement plan](quality-improvement-plan.md)
- [Initial PMD and CPD baseline](pmd-baseline.md)
- [Shrine Altar verification](shrine-altar-verification.md)
- [Bug reports and verification status](../BUGS.md)
- [Quality GitHub Actions workflow](../.github/workflows/quality.yml)

Existing repository defect evidence:

- [Issue #7 before-fix evidence](evidence/defects/issue-7-before.txt)
- [Issue #7 after-fix evidence](evidence/defects/issue-7-after.txt)
- [Issue #8 QuestLog before-fix evidence](evidence/defects/issue-8-questlog-before.txt)
- [Issue #8 QuestLog after-fix evidence](evidence/defects/issue-8-questlog-after.txt)
- [Issue #10 before-fix evidence](evidence/defects/issue-10-before.txt)
- [Issue #10 after-fix evidence](evidence/defects/issue-10-after.txt)
- [Issue #13 before-fix evidence](evidence/defects/issue-13-before.txt)
- [Issue #13 after-fix evidence](evidence/defects/issue-13-after.txt)
- [Issue #17 before-fix evidence](evidence/improvements/issue-17-before.txt)
- [Issue #17 after-fix evidence](evidence/improvements/issue-17-after.txt)

Existing feature evidence:

- [Issue #18 compatibility-before evidence](evidence/features/issue-18-compatibility-before.txt)
- [Issue #18 replay-attempt limitation](evidence/features/issue-18-replay-attempt.txt)
- [Issue #19 tiger-statue screenshot](evidence/features/issue-19-easter-egg.png)
