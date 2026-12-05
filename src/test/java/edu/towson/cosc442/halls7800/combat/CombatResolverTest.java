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
