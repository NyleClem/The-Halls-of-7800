# Bug reports

Reports collected from people who have played The Halls of 7800. They are copied here as they
were submitted, lightly formatted. Verification status is recorded with reports that have been
investigated.

---

## 1. Shield doesn't stop poison

**Reported by:** a player on Undergraduate

I drank a potion of shielding before going into a room full of bugs. A few of them bit me and the
message log said the hits were completely absorbed ("for 0 (3 absorbed)" or something like that),
but right after that it said I was poisoned and I started losing health anyway. I thought the
whole point of the shield was that the hit doesn't land.

**Expected:** if the shield soaks up the entire hit, I shouldn't get poisoned by it.

**Steps:** drink a potion of shielding (the tiger statue's blessing seems to do the same thing) and
let something with a poison bite attack you. Happened more than once.

**Status:** Fixed and independently verified locally. Tracked by GitHub Issue #10.

**Root cause:** `CombatResolver.resolve` checked pre-shield `damage` when determining whether to
apply on-hit status effects, so a fully shielded hit could still inflict poison.

**Fix:** The on-hit effect condition now checks `afterShield > 0` instead of `damage > 0`.
This prevents status effects from taking hold when the shield absorbs every point of damage.

**Before the fix:** Pre-fix verification executed 4 tests: 3 passed and 1 failed, with zero errors
or skipped tests, in 8.708 seconds. The fully absorbed poisonous attack returned
`result.inflicted() == POISONED` instead of `null`; later assertions in that failing test were not
reached.

**Three deterministic regressions:** the focused tests cover full shield absorption, partial
shield absorption with positive damage remaining, and a poisonous attack without a shield. They
verify HP, shield consumption, damage and absorption results, inflicted status, poison duration and
magnitude, and scripted RNG consumption. Fully absorbed attacks intentionally no longer consume
the on-hit RNG roll. Partial and unshielded attacks retain their existing RNG consumption.

**After the fix:** The full clean test suite reported BUILD SUCCESS with 48 tests passed, zero
failures, errors, or skipped tests, in 15.194 seconds. Evidence: [pre-fix
verification](docs/evidence/defects/issue-10-before.txt) and [post-fix
verification](docs/evidence/defects/issue-10-after.txt).

**Verification:** Independent local verification is complete; CI verification is pending.

---

## 2. Lost my gold buying from Conover

**Reported by:** a player on Freshman

My pack was full (I'd been hoarding everything). I went to Conover's shop and tried to buy the
armor. He said "Your pack's full. Even I can't fit more in there." which is fair, but my gold went
down anyway, and the armor was gone from his list. It's not in my pack and it's not on the floor.
I just paid for nothing.

**Expected:** either it doesn't let me buy it and I keep my gold, or it puts it at my feet.

I think buying a healing potion with a full pack worked fine a bit earlier, so maybe it's only
some items?

**Status:** Fixed and locally verified. Tracked by GitHub Issue #7.

**Root cause:** The shop deducted gold, removed the item from stock, and identified it before
confirming that the player's inventory could accept it.

**Before the fix:** The three focused `ShopTest` tests produced 1 failure and 0 errors. The failed
purchase reduced gold from 1000 to 955, reduced stock from 12 to 11 entries, and identified the
healing potion despite not adding it to the inventory. See
[before-fix test evidence](docs/evidence/defects/issue-7-before.txt).

**Fix:** The shop now attempts inventory insertion before committing the remaining transaction
mutations. If insertion fails, the purchase returns the existing full-pack message without
changing gold, stock, or identification.

**After the fix:** All three `ShopTest` regression scenarios passed. The full local command
`./mvnw.cmd -B clean test` completed successfully in 14.306 seconds: 17 tests passed, with zero
failures, errors, or skipped tests. See
[after-fix test evidence](docs/evidence/defects/issue-7-after.txt).

**Verification:** Local verification is complete; CI verification is pending.

---

## 3. Archivist only counts one requirements page

**Reported by:** a player on Undergraduate

I found all three torn requirements pages on the first few floors. They all show up in my pack
on one line ("3 torn requirements pages"). When I go back and talk to Archivist Dehlinger, the
Archivist says "You have 1 of 3 pages". The quest log also says 1/3. I checked every floor again and there
aren't any more pages.

**Expected:** three pages should finish the quest.

**Status:** Fixed and locally verified. Tracked by GitHub Issue #8.

**Root cause:** `QuestLog.countQuestItems` counted matching inventory stacks rather than the
individual item quantities in those stacks.

**Before the fix:** The focused run executed 8 tests: 3 passed and 5 failed, with zero errors or
skipped tests; the build failed in 7.852 seconds. Stacks of two and three requirements pages were
both counted as one, so quest progress and readiness were incorrect. The completion test failed
during its Arrange section because its quantity-count precondition was incorrect, before reward
delivery was exercised. See the [QuestLog before-fix evidence](docs/evidence/defects/issue-8-questlog-before.txt)
and [conversation before-fix evidence](docs/evidence/defects/issue-8-conversations-before.txt).

**Fix:** `QuestLog.countQuestItems` now sums the quantities of matching quest items while
preserving the existing item-kind filtering. Separate matching stacks were not manufactured in
tests because the production inventory API merges compatible items.

**After the fix:** All eight new regression tests passed, including quest readiness and completion,
page consumption, gold and refactoring-scroll rewards, reward identification, and preservation of
unrelated inventory items and quantities. The full local command `./mvnw.cmd -B clean test`
completed successfully in 14.468 seconds: 25 tests passed, with zero failures, errors, or skipped
tests. See the [QuestLog after-fix evidence](docs/evidence/defects/issue-8-questlog-after.txt)
and [conversation after-fix evidence](docs/evidence/defects/issue-8-conversations-after.txt).

**Verification:** Local verification is complete; CI verification is pending.

---

## 4. "Continue" puts me somewhere else

**Reported by:** a player on Graduate, seed 61 (from the side panel)

I pressed Esc to save partway through floor 2 and came back later with Continue. The game loaded
but things were wrong: a monster I'm pretty sure I had already killed was alive again, I was
standing in a different spot, and my health didn't match what I remembered. Earlier on that
floor I'd stepped on a snare and was stuck for a turn or two, not sure if that matters.

Other saves have loaded fine for me, so it doesn't happen every time.

**Expected:** Continue should put me back exactly where I left off. The README says the same
seed and actions always produce the same game.

---

## 5. Fell past a guardian

**Reported by:** a player on Undergraduate, seed 4

On one of the guardian floors (I think it was the Spaghetti Hydra one, depth 3) I stepped on a
hidden trapdoor before I'd even found the guardian, and fell to the next floor. I didn't have to
fight it at all. I thought the guardians are supposed to seal the way down until you beat them?
The notice board in the Atrium says so too.

---

# Independently Discovered Defects

## Issue #13 - Malformed stair commands silently interpreted as ascending commands

**Discovery:** This defect was identified through source-code inspection during quality analysis.

**Root cause:** `CommandCodec.decode` treated every stair direction other than `D` as ascending,
including missing and malformed arguments.

**Expected:** Valid `S:D` and `S:U` commands are accepted; malformed stair directions are rejected
with `IllegalArgumentException`.

**Risk:** Malformed recorded actions could be silently interpreted as valid ascending commands during
replay.

**Fix:** The stair branch now explicitly and null-safely validates `D` and `U`, rejecting every other
stair direction argument.

**Regression coverage:** Seven deterministic tests cover both valid commands and five malformed inputs:
`S:D`, `S:U`, `S`, `S:`, `S:X`, `S:D:EXTRA`, and `S:d`.

**Pre-fix independent verification:** 7 tests executed: 2 passed and 5 failed, with zero errors or
skipped tests, in 8.647 seconds. All five malformed stair tokens were incorrectly accepted.

**Post-fix independent verification:** The full suite of 73 tests passed, with zero failures, errors,
or skipped tests, in 15.146 seconds.

**Compatibility:** Valid command encodings remain unchanged: `S:D` is descending and `S:U` is
ascending. The existing `ReplayRunnerTest` passed after the fix, but comprehensive historical replay
compatibility has not been established.

**Evidence:**

- [Pre-fix evidence](docs/evidence/defects/issue-13-before.txt)
- [Post-fix evidence](docs/evidence/defects/issue-13-after.txt)

**Status:** Fixed and independently verified locally; CI verification is pending.
