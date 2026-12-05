package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CombatResolverTest {

    private final Player player = new Player("Tester", new Position(1, 1));
    private final Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(2, 1), false);

    @Test
    void hitChance_equalAccuracyAndEvasion_returnsBaseChance() {
        // Arrange
        int accuracy = 4;
        int evasion = 4;

        // Act
        int chance = CombatResolver.hitChance(accuracy, evasion);

        // Assert
        assertEquals(70, chance);
    }

    @Test
    void hitChance_extremeAccuracyDifferences_areClamped() {
        // Arrange
        int accuracyAtMinimum = -100;
        int accuracyAtMaximum = 100;

        // Act
        int minimumChance = CombatResolver.hitChance(accuracyAtMinimum, 100);
        int maximumChance = CombatResolver.hitChance(accuracyAtMaximum, -100);

        // Assert
        assertEquals(CombatResolver.MIN_HIT_PERCENT, minimumChance);
        assertEquals(CombatResolver.MAX_HIT_PERCENT, maximumChance);
    }

    @Test
    void resolve_rollBelowHitChance_isHit() {
        // Arrange
        AttackProfile attack = new AttackProfile(0, 3, 3, DamageType.PHYSICAL, 0,
                null, 0, 0, 0, "hit");
        ScriptedRng rng = new ScriptedRng(59, 50, 0, 1);
        int startingHp = goblin.hp();

        // Act
        AttackResult result = CombatResolver.resolve(player, goblin, attack, rng);

        // Assert
        assertTrue(result.hit());
        assertFalse(result.critical());
        assertEquals(2, result.damage());
        assertEquals(startingHp - 2, goblin.hp());
        assertEquals(0, rng.remaining());
    }

    @Test
    void resolve_rollAtHitChance_isMiss() {
        // Arrange
        AttackProfile attack = new AttackProfile(0, 3, 3, DamageType.PHYSICAL, 0,
                null, 0, 0, 0, "hit");
        ScriptedRng rng = new ScriptedRng(60);
        int startingHp = goblin.hp();

        // Act
        AttackResult result = CombatResolver.resolve(player, goblin, attack, rng);

        // Assert
        assertFalse(result.hit());
        assertFalse(result.critical());
        assertEquals(0, result.damage());
        assertEquals(0, result.absorbed());
        assertFalse(result.immune());
        assertFalse(result.killed());
        assertNull(result.inflicted());
        assertEquals(startingHp, goblin.hp());
        assertEquals(0, rng.remaining());
    }

    @Test
    void resolve_oddDamageBelowCriticalThreshold_isCriticalWithRounding() {
        // Arrange
        AttackProfile attack = new AttackProfile(0, 3, 3, DamageType.PHYSICAL, 20,
                null, 0, 0, 0, "hit");
        ScriptedRng rng = new ScriptedRng(10, 19, 0);
        int startingHp = goblin.hp();

        // Act
        AttackResult result = CombatResolver.resolve(player, goblin, attack, rng);

        // Assert
        assertTrue(result.hit());
        assertTrue(result.critical());
        assertEquals(5, result.damage());
        assertEquals(startingHp - 5, goblin.hp());
        assertEquals(0, rng.remaining());
    }

    @Test
    void resolve_critRollAtThreshold_isNotCritical() {
        // Arrange
        AttackProfile attack = new AttackProfile(0, 3, 3, DamageType.PHYSICAL, 20,
                null, 0, 0, 0, "hit");
        ScriptedRng rng = new ScriptedRng(10, 20, 0, 1);
        int startingHp = goblin.hp();

        // Act
        AttackResult result = CombatResolver.resolve(player, goblin, attack, rng);

        // Assert
        assertTrue(result.hit());
        assertFalse(result.critical());
        assertEquals(2, result.damage());
        assertEquals(startingHp - 2, goblin.hp());
        assertEquals(0, rng.remaining());
    }

    @Test
    void resolve_sleepingDefender_isAlwaysHitAndCriticalWithoutHitRng() {
        // Arrange
        Monster sleepingGoblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN,
                new Position(2, 1), true);
        AttackProfile attack = new AttackProfile(0, 3, 3, DamageType.PHYSICAL, 20,
                null, 0, 0, 0, "hit");
        ScriptedRng rng = new ScriptedRng(0);
        int startingHp = sleepingGoblin.hp();

        // Act
        AttackResult result = CombatResolver.resolve(player, sleepingGoblin, attack, rng);

        // Assert
        assertTrue(result.hit());
        assertTrue(result.critical());
        assertEquals(5, result.damage());
        assertEquals(startingHp - 5, sleepingGoblin.hp());
        assertEquals(0, rng.remaining());
    }

    @Test
    void resolve_stunnedDefender_isAlwaysHitWithoutHitRngAndUsesCritRng() {
        // Arrange
        goblin.effects().apply(EffectType.STUNNED, 2, 0);
        AttackProfile attack = new AttackProfile(0, 3, 3, DamageType.PHYSICAL, 20,
                null, 0, 0, 0, "hit");
        ScriptedRng rng = new ScriptedRng(20, 0, 1);
        int startingHp = goblin.hp();

        // Act
        AttackResult result = CombatResolver.resolve(player, goblin, attack, rng);

        // Assert
        assertTrue(result.hit());
        assertFalse(result.critical());
        assertEquals(2, result.damage());
        assertEquals(startingHp - 2, goblin.hp());
        assertEquals(0, rng.remaining());
    }

    @Test
    void resolve_physicalDamageAtMaximumArmorRoll_isReducedToZero() {
        // Arrange
        AttackProfile attack = new AttackProfile(0, 1, 1, DamageType.PHYSICAL, 0,
                null, 0, 0, 0, "hit");
        ScriptedRng rng = new ScriptedRng(10, 50, 0, 1);
        int startingHp = goblin.hp();

        // Act
        AttackResult result = CombatResolver.resolve(player, goblin, attack, rng);

        // Assert
        assertTrue(result.hit());
        assertEquals(0, result.damage());
        assertEquals(startingHp, goblin.hp());
        assertEquals(0, rng.remaining());
    }

    @Test
    void resolve_nonphysicalDamage_bypassesArmor() {
        // Arrange
        AttackProfile attack = new AttackProfile(0, 3, 3, DamageType.FIRE, 0,
                null, 0, 0, 0, "sear");
        ScriptedRng rng = new ScriptedRng(10, 50, 0);
        int startingHp = goblin.hp();

        // Act
        AttackResult result = CombatResolver.resolve(player, goblin, attack, rng);

        // Assert
        assertTrue(result.hit());
        assertFalse(result.critical());
        assertEquals(3, result.damage());
        assertEquals(startingHp - 3, goblin.hp());
        assertEquals(0, rng.remaining());
    }

    @Test
    void resolve_weakenedAttacker_uses67PercentDamage() {
        // Arrange
        player.effects().apply(EffectType.WEAKENED, 3, 0);
        AttackProfile attack = new AttackProfile(0, 3, 3, DamageType.FIRE, 0,
                null, 0, 0, 0, "sear");
        ScriptedRng rng = new ScriptedRng(10, 50, 0);
        int startingHp = goblin.hp();

        // Act
        AttackResult result = CombatResolver.resolve(player, goblin, attack, rng);

        // Assert
        assertTrue(result.hit());
        assertEquals(2, result.damage());
        assertEquals(startingHp - 2, goblin.hp());
        assertEquals(0, rng.remaining());
    }

    @Test
    void resolve_immuneDefender_takesNoDamageAndNoEffect() {
        // Arrange
        Monster firewall = new Monster(MonsterType.FIREWALL_ELEMENTAL,
                new Position(2, 1), false);
        AttackProfile attack = new AttackProfile(0, 3, 3, DamageType.FIRE, 0,
                EffectType.BURNING, 100, 3, 2, "sear");
        ScriptedRng rng = new ScriptedRng(10, 50, 0);
        int startingHp = firewall.hp();

        // Act
        AttackResult result = CombatResolver.resolve(player, firewall, attack, rng);

        // Assert
        assertTrue(result.hit());
        assertFalse(result.critical());
        assertTrue(result.immune());
        assertFalse(result.killed());
        assertEquals(0, result.damage());
        assertEquals(0, result.absorbed());
        assertNull(result.inflicted());
        assertEquals(startingHp, firewall.hp());
        assertFalse(firewall.effects().has(EffectType.BURNING));
        assertEquals(0, rng.remaining());
    }

    @Test
    void resolve_lethalDamage_doesNotApplyOnHitEffect() {
        // Arrange
        AttackProfile attack = new AttackProfile(0, 20, 20, DamageType.POISON, 0,
                EffectType.POISONED, 100, 4, 2, "bite");
        ScriptedRng rng = new ScriptedRng(10, 50, 0, 99);
        int startingHp = goblin.hp();

        // Act
        AttackResult result = CombatResolver.resolve(player, goblin, attack, rng);

        // Assert
        assertTrue(result.hit());
        assertFalse(result.immune());
        assertTrue(result.killed());
        assertEquals(startingHp, result.damage());
        assertEquals(0, goblin.hp());
        assertEquals(0, result.absorbed());
        assertNull(result.inflicted());
        assertFalse(goblin.effects().has(EffectType.POISONED));
        assertEquals(1, rng.remaining());
    }

    @Test
    void hitDealsRolledDamageMinusArmor() {
        // hit roll 10, no crit (50), damage roll index 3 -> 4, armor roll 1
        ScriptedRng rng = new ScriptedRng(10, 50, 3, 1);

        AttackResult result = CombatResolver.resolve(player, goblin, player.meleeAttack(), rng);

        assertTrue(result.hit());
        assertEquals(3, result.damage());
        assertEquals(MonsterType.OFF_BY_ONE_GOBLIN.maxHp() - 3, goblin.hp());
    }

    @Test
    void resolve_poisonousAttackFullyAbsorbed_preventsDamageAndPoison() {
        // Arrange
        goblin.effects().apply(EffectType.SHIELDED, 5, 3);
        AttackProfile poisonBite = new AttackProfile(0, 3, 3, DamageType.POISON, 0,
                EffectType.POISONED, 100, 4, 2, "bite");
        ScriptedRng rng = new ScriptedRng(10, 50, 0, 0);

        // Act
        AttackResult result = CombatResolver.resolve(player, goblin, poisonBite, rng);

        // Assert
        assertTrue(result.hit());
        assertFalse(result.immune());
        assertFalse(result.killed());
        assertEquals(0, result.damage());
        assertEquals(3, result.absorbed());
        assertNull(result.inflicted());
        assertEquals(MonsterType.OFF_BY_ONE_GOBLIN.maxHp(), goblin.hp());
        assertFalse(goblin.effects().has(EffectType.SHIELDED));
        assertEquals(0, goblin.effects().magnitude(EffectType.SHIELDED));
        assertFalse(goblin.effects().has(EffectType.POISONED));
        assertEquals(0, goblin.effects().magnitude(EffectType.POISONED));
        assertEquals(0, goblin.effects().remaining(EffectType.POISONED));
        assertEquals(1, rng.remaining());
    }

    @Test
    void resolve_poisonousAttackPartiallyAbsorbed_appliesRemainingDamageAndPoison() {
        // Arrange
        goblin.effects().apply(EffectType.SHIELDED, 5, 2);
        AttackProfile poisonBite = new AttackProfile(0, 3, 3, DamageType.POISON, 0,
                EffectType.POISONED, 100, 4, 2, "bite");
        ScriptedRng rng = new ScriptedRng(10, 50, 0, 0);

        // Act
        AttackResult result = CombatResolver.resolve(player, goblin, poisonBite, rng);

        // Assert
        assertTrue(result.hit());
        assertFalse(result.immune());
        assertFalse(result.killed());
        assertEquals(1, result.damage());
        assertEquals(2, result.absorbed());
        assertEquals(EffectType.POISONED, result.inflicted());
        assertEquals(MonsterType.OFF_BY_ONE_GOBLIN.maxHp() - 1, goblin.hp());
        assertFalse(goblin.effects().has(EffectType.SHIELDED));
        assertEquals(0, goblin.effects().magnitude(EffectType.SHIELDED));
        assertTrue(goblin.effects().has(EffectType.POISONED));
        assertEquals(4, goblin.effects().remaining(EffectType.POISONED));
        assertEquals(2, goblin.effects().magnitude(EffectType.POISONED));
        assertEquals(0, rng.remaining());
    }

    @Test
    void resolve_poisonousAttackWithoutShield_appliesDamageAndPoison() {
        // Arrange
        AttackProfile poisonBite = new AttackProfile(0, 3, 3, DamageType.POISON, 0,
                EffectType.POISONED, 100, 4, 2, "bite");
        ScriptedRng rng = new ScriptedRng(10, 50, 0, 0);

        // Act
        AttackResult result = CombatResolver.resolve(player, goblin, poisonBite, rng);

        // Assert
        assertTrue(result.hit());
        assertFalse(result.immune());
        assertFalse(result.killed());
        assertEquals(3, result.damage());
        assertEquals(0, result.absorbed());
        assertEquals(EffectType.POISONED, result.inflicted());
        assertEquals(MonsterType.OFF_BY_ONE_GOBLIN.maxHp() - 3, goblin.hp());
        assertFalse(goblin.effects().has(EffectType.SHIELDED));
        assertEquals(0, goblin.effects().magnitude(EffectType.SHIELDED));
        assertTrue(goblin.effects().has(EffectType.POISONED));
        assertEquals(4, goblin.effects().remaining(EffectType.POISONED));
        assertEquals(2, goblin.effects().magnitude(EffectType.POISONED));
        assertEquals(0, rng.remaining());
    }
}
