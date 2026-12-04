# Software Quality Improvement Plan

This roadmap prioritizes work for a limited development schedule. Priorities may change as
reproduction, implementation, and review produce new evidence. It supplements rather than
replaces the measurements and detailed tables in the [original quality baseline](quality-baseline.md).
This document is tracked by **Issue #5 — Establish prioritized software quality improvement roadmap**.

## Baseline and prioritization

The baseline records 14 passing JUnit tests and eight owner-reported exploratory scenarios, but
automated confidence is limited: line coverage is **30.50%**, branch coverage **20.60%**, and
the direct mutation kill rate **8.35%** (4,081 of 5,196 generated mutants have no test coverage).
Coverage is especially low in `quest` (7.5% branches), while `gen` has 51.2% line coverage but
weak mutation results. SpotBugs reported 48 priority-2 findings. See the baseline for
method/package breakdowns, test evidence, and scoring details; these measurements are not
repeated here.

Priorities weigh **gameplay impact**, **reliability risk**, **supporting evidence** (including
reproducibility and source evidence), **regression risk**, **implementation effort**, and
**dependencies**. Player-visible loss of progress or resources and correctness at save/replay
boundaries merit early attention. Focused, deterministic tests and small fixes are preferred to
broad refactors. Suspected causes below are hypotheses supported by source inspection; **none of
the five reports is claimed to have been reproduced at runtime**.

## Reported defects to investigate

Severity is provisional and describes impact if confirmed, not reproduction status.

| Issue | Severity | Report and source-supported suspected cause | Proposed reproduction / regression evidence |
|---|---|---|---|
| #7 | High | A failed shop purchase reportedly costs gold and removes stock. In [`Shop.buy`](../src/main/java/edu/towson/cosc442/halls7800/quest/Shop.java), gold is spent and stock removed before `Inventory.add`; a full pack can make insertion fail without rollback. | Fill all slots with non-stackable items; attempt to buy an item that cannot merge. Verify gold, stock, and pack are unchanged on failure, and that a successful purchase updates each exactly once. |
| #8 | High | Archivist reportedly counts a stack of three requirement pages as one. [`QuestLog.countQuestItems`](../src/main/java/edu/towson/cosc442/halls7800/quest/QuestLog.java) counts matching stack objects, not each stack's quantity. | Obtain three pages that merge into one stack, update quest progress, then speak with the Archivist. Verify progress is 3/3, completion and rewards occur once, and unrelated quest-item kinds do not count. |
| #10 | Medium | Poison reportedly applies after a shield absorbs all damage. [`CombatResolver.resolve`](../src/main/java/edu/towson/cosc442/halls7800/combat/CombatResolver.java) applies the on-hit effect when pre-shield `damage > 0`, even if `afterShield` is zero. | Use deterministic combat randomness for a poison attack against a shield that fully absorbs it. Verify no poison effect; also cover partial absorption with damage getting through, immunity, and a failed effect roll. |
| #12 | High | Continue reportedly restores a different state, possibly after a snare. In [`GameSession.submit`](../src/main/java/edu/towson/cosc442/halls7800/engine/GameSession.java), a stunned turn advances time but records no command; replaying the action list can therefore omit that turn. This is a plausible cause, not a confirmed explanation of the report. | Reproduce the reported seed/actions where practical, including a snare and a consumed stunned turn. Compare the saved/replayed run with the uninterrupted run at matching points, including player state, turn, effects, monsters, and floor. |
| #15 | High | A trapdoor reportedly bypasses a living guardian. Trapdoors call `changeFloor` directly in [`Traps`](../src/main/java/edu/towson/cosc442/halls7800/engine/Traps.java), while the guardian seal is enforced by [`StairsCommand`](../src/main/java/edu/towson/cosc442/halls7800/engine/StairsCommand.java). [`TrapPlacer.tableFor`](../src/main/java/edu/towson/cosc442/halls7800/gen/TrapPlacer.java) excludes trapdoors based on a boss on the *next* depth, so placement on a boss floor warrants targeted investigation. | Reproduce on a guardian floor using the reported seed if possible, and test a deterministic trapdoor there. Verify the player cannot descend past a living guardian and can proceed after its defeat; separately verify intended trapdoor behavior on non-guardian floors. |

The reports themselves remain unconfirmed in [`BUGS.md`](../BUGS.md). Reported experience and
source-level hypotheses should not be presented as runtime verification.

## Broader quality initiatives

These are distinct from fixing the five reports. Each should improve future defect detection as well
as address its immediate target.

| Issues | Initiative and evidence | Intended benefit and testing strategy |
|---|---|---|
| #6 | Investigate and integrate PMD. The baseline records 48 SpotBugs findings; static-analysis signal and workflow coverage should be evaluated deliberately rather than by warning count alone. | Assess PMD's useful rule coverage, overlap, false positives, and maintainable configuration on this codebase. Integrate only with an understood rule set and actionable findings; verify its local and CI behavior without blanket suppressions. |
| #9 | Strengthen inventory, shop, and quest regression protection. Baseline `quest` coverage is 17.8% line / 7.5% branch, and its PIT report records 1 detected mutant out of 181 (reported detected totals can include timeouts). | Add focused tests for capacity, stack merging and quantity, failed/successful purchases, sales, quest progress, turn-in, and reward behavior. Include the #7 and #8 regressions and meaningful state assertions. |
| #11 | Strengthen combat and status-effect boundary testing. Baseline branch coverage is 14.2% in `combat` and 38.6% in `effect`. | Use deterministic randomness and focused boundaries for hit/miss, armor, shield absorption, immunity, on-hit effects, effect duration/ticking/stacking, and lethal outcomes. Include #10's absorbed-hit regression. |
| #14 | Strengthen complete-state save and replay verification. Baseline `persist` coverage is 19.9% line / 14.1% branch; ordinary exploratory save/continue passing does not establish exact replay equivalence. | Test record serialization/parsing and replay from the same seed across representative action sequences. Compare relevant complete state—not just successful loading—including player, inventory/equipment, effects, floor contents, quests, turn, and run progression. Include #12 and codec boundary cases. |
| #16 | Verify dungeon-generation invariants across deterministic seeds. Baseline `gen` coverage is 51.2% line / 40.6% branch, with 23 of 449 mutants reported detected (reported detected totals can include timeouts). | Exercise a repeatable, documented seed set and assert structural invariants such as valid/reachable entry and exit, usable stairs, appropriate guardian placement, and trap-placement constraints. Check that the same seed yields the same generated result; add focused seeds for any discovered counterexample. |

## Additional source-supported findings

These concerns were identified by source inspection, not runtime reproduction. They are separate
from the five player reports.

* **[CommandCodec stair-token validation (#13)](../src/main/java/edu/towson/cosc442/halls7800/engine/CommandCodec.java):**
  decoding `S` treats only `D` as descending and maps every other argument—including missing or
  malformed values—to ascending. Test that only the documented `S:D` and `S:U` encodings are
  accepted and malformed stair tokens are rejected, without changing valid replay behavior.
* **[FloorContents nested collection exposure (#17)](../src/main/java/edu/towson/cosc442/halls7800/engine/FloorContents.java):**
  `piles()` wraps the map but exposes its mutable list values. A caller can modify internal piles
  through the returned map. Verify both the map and nested collections cannot mutate owned state
  through a read-only API, while normal item operations continue to work.

## Approved implementation order

1. PMD investigation and integration (#6).
2. Inventory, shop, and quest improvements (#7, #8, #9).
3. Combat and status-effect improvements (#10, #11).
4. Persistence and replay improvements (#12, #13, #14).
5. Dungeon generation and progression improvements (#15, #16).
6. FloorContents encapsulation (#17).
7. Selected product feature and Easter egg, tracked in separate issues to be created later.
8. Final comparable quality assessment and presentation.

## Deferred scope and contextual findings

* **Broad `GameSession` refactoring** is deferred. Its baseline class complexity is high (157 total,
  116 missed), but a sweeping redesign would increase regression risk and dilute the focused
  fixes. Add only narrowly necessary changes; use regression evidence to guide any later
  decomposition.
* **Extensive JavaFX testing** is deferred in favor of deterministic, headless rules and replay
  tests. Baseline `ui` and `ui.audio` automated coverage is 0%, and the most complex UI paths are
  uncovered; this remains a limitation, not evidence that UI behavior is correct. Add focused UI
  checks later where a concrete user-visible risk justifies their cost.
* **Indiscriminate SpotBugs warning elimination** is not a goal. The baseline's 48 findings include
  24 `CT_CONSTRUCTOR_THROW` findings and exposed-representation warnings. Constructor validation
  that rejects invalid objects is legitimate and must be preserved; review each finding for
  correctness and safe remediation rather than suppressing or removing checks to improve a count.
* The `RoomDecorator.paintPillars` odd-number check operates on interior offsets from room
  boundaries, which are nonnegative; the signed-negative modulo concern does not currently
  establish a defect. In `SymbolLegend.draw`, integer division selects a discrete column index
  (with a ceiling calculation for entries per column); that is intentional layout arithmetic.
  Neither SpotBugs observation alone justifies a behavior change. Revisit only if testing or
  visual evidence demonstrates a problem.

## Verification workflow

For each issue, reproduce the reported behavior before fixing where practical and preserve the
failure as a focused regression test or equivalent repeatable evidence. Review the change and its
scope; independently execute the applicable regression tests; evaluate relevant coverage,
mutation, and static-analysis evidence without weakening assertions or tool settings; and check
for side effects in related flows. Commit focused changes with issue references, confirm required
CI checks pass, and close an issue only after independent verification. A reported reproduction,
an AI-generated result, or a passing general test suite alone is not sufficient verification.

## Provisional SQI update

The original provisional SQI is **38.71/100**. Following the engineering-workflow improvement from
**60/100 to 100/100**, the current provisional SQI is **42.71/100**: the unchanged 10% workflow
weight contributes four additional points. All other dimension scores are carried forward from
the original provisional assessment pending reassessment; this is not a claim that their
underlying quality has changed. Preserve the original weights and formulas from the
[baseline methodology](quality-baseline.md#10-approved-software-quality-index-sqi) for the final
comparable assessment, and report raw evidence and limitations alongside the score.
