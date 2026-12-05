package edu.towson.cosc442.halls7800.compatibility;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.AsciiRenderer;
import edu.towson.cosc442.halls7800.engine.FloorContents;
import edu.towson.cosc442.halls7800.gen.ProceduralFloorSource;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Food;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.KeyItem;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.item.Wand;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CompatibilityFingerprintTest {

    private static final String ATRIUM_ALTAR_POSITIONS =
            "20:7,21:7,22:7,23:7,20:8,21:8,22:8,23:8";
    private static final String ATRIUM_TERRAIN_SHA =
            "d6bbe2a4d00ed6a4a04f4b914fbd735ab53dd13acb9a204a7f61151ed03dd042";
    private static final String SANCTUM_ALTAR_POSITIONS = "19:1";
    private static final String SANCTUM_TERRAIN_SHA =
            "5462647ea6d45eca2bd3c8e499fee04cba59e4f9df1699b358580c98266adf0d";

    private record GeneratedExpected(String terrain, String monster, String item) {
    }

    private static final Map<String, GeneratedExpected> PROCEDURAL_EXPECTED = Map.ofEntries(
            Map.entry("12345|1", new GeneratedExpected(
                    "e98c43ad3c389189ba73c46e0d071929cf9c84e5b9c9b9ff45a946e00a4483d0",
                    "8e8116a36ecac7339738c985689f7c160606a89f093bb405e5cd4d73a11d99b0",
                    "8ce615f3ee8484e0861cce7054551fa03691e61b927216b47e1f3b52f4ed347e")),
            Map.entry("12345|5", new GeneratedExpected(
                    "88270e6d76111994b2e550ac2238cfaf0f36d615f93b08b4fa5f8ef81975d6ba",
                    "5def2cc9d0cc1a5ca8136b30b52033cdda2aa872151f96a70c9ee8f230a7a2ea",
                    "b0cae4c3a5522a59449b3d73c3a76f38011df939e3c6d8e81036496a966f60d0")),
            Map.entry("12345|9", new GeneratedExpected(
                    "d95a70d19691d0a9d75ff92afbf5cc9ac0e152f514763d08b2bbf0aa771ad2aa",
                    "2c8afce4e91415bd5e885298c01134f2b2966b927a5009aa417b51ee91996d5f",
                    "c6d1d2c4a7c5c69e9be223222a2ea22a5782a993c10a845563c3c7dacd83be5a")),
            Map.entry("2024|1", new GeneratedExpected(
                    "3fa8635953f84ca60fecfa600d8769a88a4b7e38da6422437a7da9e3191540cd",
                    "cf42f60a7f2bdd60a07a25d144b93924a9081c757c015186f8c8c64d1e37a23a",
                    "cb0d2795f8b94c3c1d465e0eb9a7ceff353543177bd026d74ee0710a37b48413")),
            Map.entry("2024|5", new GeneratedExpected(
                    "b80aec053be0001ac92f6dccf732390f37c2ff6f224eae38af21292a0b3596e6",
                    "d2beb85ae313df6f716609f48a87ef5025f561fcbed23ece055e108a5c68a572",
                    "3a602120a9de713ec3e446b4fb9ed8cc800a0de422df140a775229402f0e25cf")),
            Map.entry("2024|9", new GeneratedExpected(
                    "885453bb27c16e1ef2053aec99a850c16770eef877f266c3acb251e30f897dc7",
                    "8298683c14e4bc07897a57b471d2f03d29a025b6ab9f5cef38a56d6011eddced",
                    "c13a490b62aced1c29c7d3d03a9683c7e8dc41743ccd49f47e72644b8c54f95e")),
            Map.entry("7800|1", new GeneratedExpected(
                    "9b75509d7a3ae6f1273e40f09ef7fe80297fb1c468f5ab11eeba0b9ad8a9d527",
                    "53f71a1de67988bdd4771e571598ae322e3ef6934a87fec2c7ee7046cd5cb008",
                    "03c83cf3339004e4251d9c5b8d4156e53375c7fe9168185ad5d6325c334dd10b")),
            Map.entry("7800|5", new GeneratedExpected(
                    "53a7be705104584af508c5d83489bda83597a45fc1b7032d9ad0039e91b95baf",
                    "dcd4420682c7b2d6161c31641c7ea860611fb59f6e5a701899b063714a481afc",
                    "06a686d7cd4e346f69d1bf0d18b1367b125b693e9fafeac0162619eefa11c5a7")),
            Map.entry("7800|9", new GeneratedExpected(
                    "abb7060bed497c9f7e6301f74214f8f9c152712eb35b42e0a31d2efb174c581e",
                    "aa7df0e604c3d704870938e1cf6fc94c8c4319031a6b3f5f2b7c227cf275f0f1",
                    "96e38d11c6de10d246a14dae4a567e769c726e67ec9772832a4c7d6dfeeadbea")));

    @Test
    void fixedAtriumAndSanctumLayouts_fixedAltarLayout() {
        // Arrange
        ProceduralFloorSource source = new ProceduralFloorSource(12345L);

        // Act
        Floor atrium = source.createFloor(0);
        Floor sanctum = source.createFloor(10);
        String atriumFingerprint = floorFingerprint(atrium);
        String sanctumFingerprint = floorFingerprint(sanctum);

        // Assert
        assertEquals(8, atrium.positionsOf(Terrain.ALTAR).size());
        assertEquals(1, sanctum.positionsOf(Terrain.ALTAR).size());
        assertTrue(atrium.positionsOf(Terrain.ALTAR).stream().allMatch(atrium::isPassable));
        assertTrue(sanctum.positionsOf(Terrain.ALTAR).stream().allMatch(sanctum::isPassable));
        assertEquals(ATRIUM_ALTAR_POSITIONS, altarPositions(atrium),
                "Atrium altar positions must match the captured fixed layout");
        assertEquals(ATRIUM_TERRAIN_SHA, sha256(AsciiRenderer.render(atrium, null, false)),
                "Atrium terrain hash must match the captured fixed layout");
        assertEquals(SANCTUM_ALTAR_POSITIONS, altarPositions(sanctum),
                "Sanctum altar positions must match the captured fixed layout");
        assertEquals(SANCTUM_TERRAIN_SHA, sha256(AsciiRenderer.render(sanctum, null, false)),
                "Sanctum terrain hash must match the captured fixed layout");
        assertTrue(atriumFingerprint.contains("|terrainSha=" + ATRIUM_TERRAIN_SHA));
        assertTrue(sanctumFingerprint.contains("|terrainSha=" + SANCTUM_TERRAIN_SHA));
    }

    @Test
    void representativeProceduralSeeds_fixedTerrainMonsterAndItemFingerprints() {
        // Arrange
        long[] seeds = {12345L, 2024L, 7800L};
        int[] depths = {1, 5, 9};

        // Act
        for (long seed : seeds) {
            ProceduralFloorSource source = new ProceduralFloorSource(seed);
            for (int depth : depths) {
                Floor floor = source.createFloor(depth);
                FloorContents contents = source.populate(floor);
                String key = seed + "|" + depth;
                GeneratedExpected expected = PROCEDURAL_EXPECTED.get(key);
                String fingerprint = generatedFingerprint(floor, contents);

                // Assert
                assertEquals(expected.terrain,
                        sha256(AsciiRenderer.render(floor, null, false)),
                        "Terrain hash differs for seed " + seed + " depth " + depth);
                assertTrue(fingerprint.contains("|monsterSha=" + expected.monster),
                        "Monster hash differs for seed " + seed + " depth " + depth);
                assertTrue(fingerprint.contains("|itemSha=" + expected.item),
                        "Item hash differs for seed " + seed + " depth " + depth);
            }
        }
    }

    private static String altarPositions(Floor floor) {
        StringBuilder altars = new StringBuilder();
        for (Position position : floor.positionsOf(Terrain.ALTAR)) {
            if (altars.length() > 0) {
                altars.append(',');
            }
            altars.append(position.x()).append(':').append(position.y());
        }
        return altars.toString();
    }

    static String floorFingerprint(Floor floor) {
        String terrain = AsciiRenderer.render(floor, null, false);
        StringBuilder altars = new StringBuilder();
        for (Position position : floor.positionsOf(Terrain.ALTAR)) {
            if (altars.length() > 0) {
                altars.append(',');
            }
            altars.append(position.x()).append(':').append(position.y());
        }
        return "depth=" + floor.depth()
                + "|size=" + floor.width() + "x" + floor.height()
                + "|altars=" + altars
                + "|terrainSha=" + sha256(terrain)
                + "|terrain=" + terrain.replace("\n", "\\n");
    }

    private static String generatedFingerprint(Floor floor, FloorContents contents) {
        String terrain = AsciiRenderer.render(floor, null, false);

        List<Monster> monsters = new ArrayList<>(contents.monsters());
        monsters.sort(Comparator
                .comparingInt((Monster monster) -> monster.position().x())
                .thenComparingInt(monster -> monster.position().y())
                .thenComparing(monster -> monster.type().name()));
        StringBuilder monsterText = new StringBuilder();
        for (Monster monster : monsters) {
            if (monsterText.length() > 0) {
                monsterText.append(',');
            }
            monsterText.append(monster.type().name())
                    .append('@').append(monster.position().x()).append(':').append(monster.position().y())
                    .append("|hp=").append(monster.hp()).append('/').append(monster.maxHp())
                    .append("|state=").append(monster.state().name());
        }

        List<Map.Entry<Position, List<Item>>> piles = new ArrayList<>(contents.piles().entrySet());
        piles.sort(Comparator
                .comparingInt((Map.Entry<Position, List<Item>> entry) -> entry.getKey().x())
                .thenComparingInt(entry -> entry.getKey().y()));
        StringBuilder itemText = new StringBuilder();
        for (Map.Entry<Position, List<Item>> pile : piles) {
            List<Item> items = new ArrayList<>(pile.getValue());
            items.sort(Comparator
                    .comparing((Item item) -> item.category().name())
                    .thenComparing(CompatibilityFingerprintTest::itemKind));
            for (Item item : items) {
                if (itemText.length() > 0) {
                    itemText.append(',');
                }
                itemText.append(item.category().name())
                        .append(':').append(itemKind(item))
                        .append("@").append(pile.getKey().x()).append(':').append(pile.getKey().y())
                        .append("|qty=").append(item.quantity())
                        .append(itemEquipmentDetails(item));
            }
        }

        String monsterFingerprint = monsterText.toString();
        String itemFingerprint = itemText.toString();
        return "terrain=" + terrain.replace("\n", "\\n")
                + "|terrainSha=" + sha256(terrain)
                + "|monsters=" + monsterFingerprint
                + "|monsterSha=" + sha256(monsterFingerprint)
                + "|items=" + itemFingerprint
                + "|itemSha=" + sha256(itemFingerprint);
    }

    static String itemKind(Item item) {
        if (item instanceof Weapon weapon) {
            return "WEAPON_" + weapon.kind().name();
        }
        if (item instanceof Armor armor) {
            return "ARMOR_" + armor.kind().name();
        }
        if (item instanceof Potion potion) {
            return "POTION_" + potion.kind().name();
        }
        if (item instanceof Scroll scroll) {
            return "SCROLL_" + scroll.kind().name();
        }
        if (item instanceof Food food) {
            return "FOOD_" + food.kind().name();
        }
        if (item instanceof Wand wand) {
            return "WAND_" + wand.kind().name();
        }
        if (item instanceof ThrownWeapon thrown) {
            return "THROWN_" + thrown.kind().name();
        }
        if (item instanceof QuestItem quest) {
            return "QUEST_" + quest.kind().name();
        }
        if (item instanceof Gold) {
            return "GOLD";
        }
        if (item instanceof KeyItem key) {
            return key.isMaster() ? "KEY_MASTER" : "KEY_DEPTH_" + key.depth();
        }
        return item.category().name();
    }

    private static String itemEquipmentDetails(Item item) {
        if (item instanceof Weapon weapon) {
            return "|upgrade=" + weapon.upgrade() + "|known=" + weapon.isKnown();
        }
        if (item instanceof Armor armor) {
            return "|upgrade=" + armor.upgrade() + "|known=" + armor.isKnown();
        }
        if (item instanceof Wand wand) {
            return "|charges=" + wand.charges() + "|capacity=" + wand.capacity();
        }
        return "";
    }

    static String sha256(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte value : digest) {
                hex.append(String.format("%02x", value & 0xff));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
