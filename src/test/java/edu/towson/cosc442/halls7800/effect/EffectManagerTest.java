package edu.towson.cosc442.halls7800.effect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.util.List;
import org.junit.jupiter.api.Test;

class EffectManagerTest {

    @Test
    void apply_burningWhileWet_isResisted() {
        // Arrange
        EffectManager effects = new EffectManager();

        // Act
        effects.apply(EffectType.WET, 5, 0);
        EffectManager.Outcome outcome = effects.apply(EffectType.BURNING, 3, 2);

        // Assert
        assertEquals(EffectManager.Outcome.RESISTED, outcome);
        assertTrue(effects.has(EffectType.WET));
        assertFalse(effects.has(EffectType.BURNING));
        assertEquals(5, effects.remaining(EffectType.WET));
    }

    @Test
    void apply_weakerAndShorterRefresh_doesNotReduceExistingState() {
        // Arrange
        EffectManager effects = new EffectManager();

        // Act
        EffectManager.Outcome first = effects.apply(EffectType.WEAKENED, 5, 3);
        EffectManager.Outcome second = effects.apply(EffectType.WEAKENED, 2, 1);

        // Assert
        assertEquals(EffectManager.Outcome.APPLIED, first);
        assertEquals(EffectManager.Outcome.STACKED, second);
        assertEquals(5, effects.remaining(EffectType.WEAKENED));
        assertEquals(3, effects.magnitude(EffectType.WEAKENED));
    }

    @Test
    void apply_extendEffect_addsOrdinaryDuration() {
        // Arrange
        EffectManager effects = new EffectManager();

        // Act
        effects.apply(EffectType.SLOWED, 3, 0);
        EffectManager.Outcome outcome = effects.apply(EffectType.SLOWED, 4, 0);

        // Assert
        assertEquals(EffectManager.Outcome.STACKED, outcome);
        assertTrue(effects.has(EffectType.SLOWED));
        assertEquals(7, effects.remaining(EffectType.SLOWED));
    }

    @Test
    void apply_extendEffectAtMaximumDuration_capsDuration() {
        // Arrange
        EffectManager effects = new EffectManager();

        // Act
        effects.apply(EffectType.SLOWED, EffectType.MAX_DURATION - 2, 0);
        EffectManager.Outcome outcome = effects.apply(EffectType.SLOWED, 5, 0);

        // Assert
        assertEquals(EffectManager.Outcome.STACKED, outcome);
        assertEquals(EffectType.MAX_DURATION, effects.remaining(EffectType.SLOWED));
    }

    @Test
    void tick_poisonWithOneTurnRemaining_dealsDamageAndExpires() {
        // Arrange
        Player player = new Player("Tester", new Position(1, 1));
        EffectManager effects = player.effects();
        effects.apply(EffectType.POISONED, 1, 2);
        int startingHp = player.hp();

        // Act
        List<String> messages = effects.tick(player, Terrain.FLOOR);

        // Assert
        assertEquals(startingHp - 2, player.hp());
        assertFalse(effects.has(EffectType.POISONED));
        assertEquals(0, effects.remaining(EffectType.POISONED));
        assertEquals(0, effects.magnitude(EffectType.POISONED));
        assertEquals(List.of("You suffer 2 poison damage.", "You are no longer poisoned."),
                messages);
    }

    @Test
    void repeatedPoisonIntensifies() {
        EffectManager effects = new EffectManager();
        effects.apply(EffectType.POISONED, 4, 1);
        effects.apply(EffectType.POISONED, 2, 1);

        assertEquals(2, effects.magnitude(EffectType.POISONED));
        assertEquals(4, effects.remaining(EffectType.POISONED));
    }
}
