# Issue #18: Shrine Altars Verification

## Scope

Issue #18 implements Option B, Shrine Altars, from `FEATURES.md`.

The implementation is production rules behavior only. It does not add screens or alter
dungeon-generation algorithms.

## Modified production classes

- `src/main/java/edu/towson/cosc442/halls7800/world/Floor.java`
  - Stores independent altar charges by position.
  - Initializes depths 1-9 to 3 charges and the Atrium/Sanctum to 0 through `setTerrain`.
  - Uses `putIfAbsent`, preventing repeated terrain assignments from replenishing depleted altars.
  - Rejects invalid consumption amounts and prevents negative charge counts.
- `src/main/java/edu/towson/cosc442/halls7800/engine/DropCommand.java`
  - Preserves existing invalid-slot and equipped-cursed rejection behavior.
  - Identifies eligible unidentified items for 1 charge.
  - Reveals weapon and armor upgrade/curse state.
  - Uses existing run-wide identification APIs for potions and scrolls.
  - Cleanses known cursed equipment for 2 charges, or leaves it unchanged with only 1 charge.
- `src/main/java/edu/towson/cosc442/halls7800/engine/Examiner.java`
  - Reports remaining altar charges or dormant state in look mode.

No production RNG calls or dungeon-generation changes were introduced.

## Acceptance-criteria status

| Criterion | Status | Evidence |
|---|---|---|
| 1. Lower-floor altars start with 3 charges; Atrium/Sanctum are powerless | Verified by shrine tests | Initial charge test; depths 0, 1, 9, and 10 are covered. |
| 2. Unidentified item reveals and consumes 1 charge | Verified by shrine tests | Weapon, armor, potion, and scroll identification tests. |
| 3. Known cursed equipment cleanses for 2 charges; exactly 1 leaves it unchanged | Verified by shrine tests | 3-charge, 2-charge, and 1-charge curse-cleansing coverage. |
| 4. Unknown cursed equipment is identified first and cleansed by a later drop | Verified by shrine tests | The unknown-cursed weapon test uses two separate drops. |
| 5. Ineligible, identified, quest, and dormant drops behave normally | Verified in part | Already identified, quest-item, and dormant altar drops are covered. Gold drop remains untested because gold is not inventory-droppable. |
| 6. Charges persist across floor transitions and save/continue | Floor-transition persistence verified | Leaving and returning depth 1 preserves charge state. Save/continue shrine persistence is not yet independently demonstrated. |
| 7. Shrine scroll identification affects Lost in Translation | Verified by shrine tests | A scroll shrine drop advances progress and reaches the READY state. |
| 8. Examiner reports charges; existing generation/replay compatibility remains stable | Verified by shrine tests and compatibility tests | Examiner charge/dormancy tests pass. Fixed and procedural compatibility evidence was captured before implementation and remains unchanged. |

This table records implementation and test evidence, not a claim that every acceptance
criterion has been fully verified end to end.

## Shrine acceptance tests

The 12 shrine acceptance tests in
`src/test/java/edu/towson/cosc442/halls7800/engine/ShrineAltarTest.java` cover:

1. Initial charges at depths 0, 1, 9, and 10.
2. Independent altars and repeated terrain assignments.
3. Weapon and armor identification.
4. Potion and scroll identification.
5. Scroll identification reaching Lost in Translation READY.
6. Known curse cleansing with 3, 2, and 1 remaining charges.
7. Unknown cursed equipment requiring two drops.
8. Ineligible and already identified items dropping normally.
9. Dormant and powerless altars.
10. Invalid-slot and equipped-cursed rejection without state mutation.
11. Charge persistence when leaving and returning to a floor.
12. Examiner charge and dormancy messages.

The human reviewer independently verified all 12 ShrineAltarTest tests passing.

## Compatibility verification

The independent pre-feature compatibility report
`docs/evidence/features/issue-18-compatibility-before.txt` records `BUILD SUCCESS`
with 3 compatibility tests, 0 failures, 0 errors, and 0 skipped.

It covers:

- Fixed Atrium and Sanctum terrain layouts.
- Procedural terrain, monster, and item fingerprints for seeds 12345, 2024,
  and 7800 at depths 1, 5, and 9.
- A deterministic existing replay sequence without altar drops.

Thus, compatibility verification covers selected deterministic seeds and the captured
Atrium replay sequence. It is not evidence for every possible historical run or every
seed.

The three compatibility tests passed frozen post-feature verification:

- The Atrium/Sanctum fixed-layout test.
- The nine procedural seed/depth fingerprint cases.
- The replay state test that excludes altar drops.

## Charge persistence

The existing floor cache retains each `Floor` and its mutable `Floor.java` altar-charge
map when the player leaves and returns. This behavior was verified directly by the
ShrineAltarTest floor-transition test.

Because `ReplayRunner` rebuilds state by replaying commands from the same seed, altar
charges are expected to be reconstructed when a recorded `R:<slot>` drop is replayed.
This reconstruction has not been independently demonstrated for a shrine save/continue
session.

## Gold limitation

Gold is not an inventory item. `Inventory.add(Gold)` rejects gold, and
`PickUpCommand` sends gold directly to the player's purse. Therefore, the existing
`DropCommand` API cannot submit a gold item for a drop test. Gold behavior on a
charged shrine remains an acceptance limitation in test coverage.

## Save/continue verification status

Save/continue shrine verification was not completed.

An attempted generated-session integration test used seed 2024 and attempted to
navigate from the Atrium to depth 1, locate an unknown scroll pile, and then reach a
shrine. Navigation to the generated scroll pile failed before the player reached the
shrine or executed shrine drop/save/replay operations.

The unfinished integration test was withdrawn. The original
`ReplayRunnerTest.savedRecordReplaysToTheSameState()` regression test remains
unchanged and covers replay behavior generally.

The unsuccessful attempt is preserved as evidence in
`docs/evidence/features/issue-18-replay-attempt.txt`.

This report makes no claim that shrine save/continue persistence has been successfully
verified.
