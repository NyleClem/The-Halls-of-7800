package edu.towson.cosc442.halls7800.compatibility;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import edu.towson.cosc442.halls7800.engine.AsciiRenderer;
import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.SearchCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.persist.ReplayRunner;
import edu.towson.cosc442.halls7800.persist.RunRecord;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ReplayCompatibilityTest {

    private static final long SEED = 2024L;
    private static final String PLAYER_NAME = "Compatibility Ada";
    private static final List<String> ACTIONS = List.of(
            "M:EAST", "W", "F",
            "M:SOUTH", "W",
            "M:EAST", "W", "F",
            "M:NORTH", "W",
            "M:WEST", "W");
    private static final String GAMEPLAY_FINGERPRINT =
            "depth=0|turn=11|player=27:13|hp=25/25"
                    + "|terrainSha=bd000c991384a4a3e76f46b1cb5d8ca8c5c060d0fd051d1412b1359cae9f7a7f"
                    + "|inventory=[ARMOR:ARMOR_TU_HOODIE|qty=1|upgrade=0|known=true,"
                    + "FOOD:FOOD_ENERGY_BAR|qty=1,FOOD:FOOD_TRAIL_RATION|qty=1,"
                    + "POTION:POTION_HEALING|qty=1,"
                    + "WEAPON:WEAPON_DAGGER|qty=1|upgrade=0|known=true]"
                    + "|inventorySha=0b56481d1c7d19b8780c3be5210795d21ca8895b85977b54acfeaf0d6a82106d"
                    + "|monsters=[]"
                    + "|monsterSha=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"
                    + "|floorItems=[]"
                    + "|floorItemSha=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";

    @Test
    void existingNoAltarDropSequence_replaysToStableGameplayFingerprint() {
        // Arrange
        GameSession original = GameFactory.newGame(SEED, PLAYER_NAME, Difficulty.GRADUATE);

        // Act
        for (String token : ACTIONS) {
            switch (token) {
                case "M:EAST" -> original.submit(new MoveCommand(Direction.EAST));
                case "M:SOUTH" -> original.submit(new MoveCommand(Direction.SOUTH));
                case "M:NORTH" -> original.submit(new MoveCommand(Direction.NORTH));
                case "M:WEST" -> original.submit(new MoveCommand(Direction.WEST));
                case "W" -> original.submit(new WaitCommand());
                case "F" -> original.submit(new SearchCommand());
                default -> throw new IllegalArgumentException("Unexpected fixture token: " + token);
            }
        }
        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        GameSession restored = ReplayRunner.replay(saved);
        String originalFingerprint = gameplayFingerprint(original);
        String restoredFingerprint = gameplayFingerprint(restored);

        // Assert
        assertFalse(saved.actions().stream().anyMatch(action -> action.startsWith("R:")));
        assertEquals(ACTIONS, saved.actions(), "Captured replay action list changed");
        assertEquals(GAMEPLAY_FINGERPRINT, originalFingerprint,
                "Original replay gameplay fingerprint differs from the captured baseline");
        assertEquals(GAMEPLAY_FINGERPRINT, restoredFingerprint,
                "Restored replay gameplay fingerprint differs from the captured baseline");
        assertEquals(originalFingerprint, restoredFingerprint,
                "Replay restoration differs from the original gameplay state");
    }

    private static String gameplayFingerprint(GameSession session) {
        StringBuilder inventory = new StringBuilder();
        List<Item> items = new ArrayList<>(session.player().inventory().items());
        items.sort(Comparator
                .comparing((Item item) -> item.category().name())
                .thenComparing(CompatibilityFingerprintTest::itemKind));
        for (Item item : items) {
            if (inventory.length() > 0) {
                inventory.append(',');
            }
            inventory.append(item.category().name())
                    .append(':').append(CompatibilityFingerprintTest.itemKind(item))
                    .append("|qty=").append(item.quantity());
            if (item instanceof edu.towson.cosc442.halls7800.item.Weapon weapon) {
                inventory.append("|upgrade=").append(weapon.upgrade()).append("|known=").append(weapon.isKnown());
            }
            if (item instanceof edu.towson.cosc442.halls7800.item.Armor armor) {
                inventory.append("|upgrade=").append(armor.upgrade()).append("|known=").append(armor.isKnown());
            }
        }

        StringBuilder monsters = new StringBuilder();
        List<Monster> monsterList = new ArrayList<>(session.monsters());
        monsterList.sort(Comparator
                .comparingInt((Monster monster) -> monster.position().x())
                .thenComparingInt(monster -> monster.position().y())
                .thenComparing(monster -> monster.type().name()));
        for (Monster monster : monsterList) {
            if (monsters.length() > 0) {
                monsters.append(',');
            }
            monsters.append(monster.type().name())
                    .append('@').append(monster.position().x()).append(':').append(monster.position().y())
                    .append("|hp=").append(monster.hp()).append('/').append(monster.maxHp())
                    .append("|state=").append(monster.state().name());
        }

        StringBuilder floorItems = new StringBuilder();
        List<Map.Entry<Position, List<Item>>> piles = new ArrayList<>(session.contents().piles().entrySet());
        piles.sort(Comparator
                .comparingInt((Map.Entry<Position, List<Item>> entry) -> entry.getKey().x())
                .thenComparingInt(entry -> entry.getKey().y()));
        for (Map.Entry<Position, List<Item>> pile : piles) {
            List<Item> pileItems = new ArrayList<>(pile.getValue());
            pileItems.sort(Comparator
                    .comparing((Item item) -> item.category().name())
                    .thenComparing(CompatibilityFingerprintTest::itemKind));
            for (Item item : pileItems) {
                if (floorItems.length() > 0) {
                    floorItems.append(',');
                }
                floorItems.append(item.category().name())
                        .append(':').append(CompatibilityFingerprintTest.itemKind(item))
                        .append('@').append(pile.getKey().x()).append(':').append(pile.getKey().y())
                        .append("|qty=").append(item.quantity());
                if (item instanceof edu.towson.cosc442.halls7800.item.Weapon weapon) {
                    floorItems.append("|upgrade=").append(weapon.upgrade()).append("|known=").append(weapon.isKnown());
                }
                if (item instanceof edu.towson.cosc442.halls7800.item.Armor armor) {
                    floorItems.append("|upgrade=").append(armor.upgrade()).append("|known=").append(armor.isKnown());
                }
            }
        }

        Position playerPosition = session.player().position();
        String terrain = AsciiRenderer.render(session.currentFloor(), playerPosition, false);
        return "depth=" + session.depth()
                + "|turn=" + session.turn()
                + "|player=" + playerPosition.x() + ':' + playerPosition.y()
                + "|hp=" + session.player().hp() + '/' + session.player().maxHp()
                + "|terrainSha=" + CompatibilityFingerprintTest.sha256(terrain)
                + "|inventory=[" + inventory + ']'
                + "|inventorySha=" + CompatibilityFingerprintTest.sha256(inventory.toString())
                + "|monsters=[" + monsters + ']'
                + "|monsterSha=" + CompatibilityFingerprintTest.sha256(monsters.toString())
                + "|floorItems=[" + floorItems + ']'
                + "|floorItemSha=" + CompatibilityFingerprintTest.sha256(floorItems.toString());
    }
}
