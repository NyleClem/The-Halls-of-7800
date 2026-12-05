package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.quest.Quest;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.FloorParser;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ShrineAltarTest {

    private static final Position ALTAR = new Position(2, 1);

    @Test
    void initialAltarCharges_depth0_1_9And10_haveRequiredPower() {
        // Arrange
        Floor atrium = FloorParser.parse("Atrium", 0, "#####", "#@_.#", "#####");
        Floor upper = FloorParser.parse("Upper", 1, "#####", "#<_.#", "#####");
        Floor lower = FloorParser.parse("Lower", 9, "#####", "#<_.#", "#####");
        Floor sanctum = FloorParser.parse("Sanctum", 10, "#####", "#<_.#", "#####");

        // Act
        assertEquals(Terrain.ALTAR, atrium.terrainAt(ALTAR));
        assertEquals(Terrain.ALTAR, upper.terrainAt(ALTAR));
        assertEquals(Terrain.ALTAR, lower.terrainAt(ALTAR));
        assertEquals(Terrain.ALTAR, sanctum.terrainAt(ALTAR));
        int atriumCharges = atrium.altarChargesAt(ALTAR);
        int upperCharges = upper.altarChargesAt(ALTAR);
        int lowerCharges = lower.altarChargesAt(ALTAR);
        int sanctumCharges = sanctum.altarChargesAt(ALTAR);

        // Assert
        assertEquals(0, atriumCharges);
        assertEquals(3, upperCharges);
        assertEquals(3, lowerCharges);
        assertEquals(0, sanctumCharges);
    }

    @Test
    void altarCharges_twoAltarsAndRepeatedAssignments_areIndependentAndPersistent() {
        // Arrange
        Floor floor = FloorParser.parse("Shrines", 5, "#######", "#@__..#", "#######");
        Position first = new Position(2, 1);
        Position second = new Position(3, 1);

        // Act
        assertEquals(Terrain.ALTAR, floor.terrainAt(first));
        assertEquals(Terrain.ALTAR, floor.terrainAt(second));
        assertEquals(3, floor.altarChargesAt(first));
        assertEquals(3, floor.altarChargesAt(second));
        assertTrue(floor.consumeAltarCharges(first, 2));
        floor.setTerrain(first, Terrain.FLOOR);
        floor.setTerrain(first, Terrain.ALTAR);
        assertTrue(floor.consumeAltarCharges(first, 1));
        assertTrue(floor.consumeAltarCharges(second, 1));

        // Assert
        assertEquals(0, floor.altarChargesAt(first));
        assertEquals(2, floor.altarChargesAt(second));
        assertFalse(floor.consumeAltarCharges(first, 1));
        assertThrows(IllegalArgumentException.class,
                () -> floor.consumeAltarCharges(first, 0));
    }

    @Test
    void identifyingWeaponAndArmor_revealsUpgradeAndCurseAndConsumesOneCharge() {
        // Arrange
        GameSession game = shrineSession();
        game.player().setPosition(ALTAR);
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 2, false);
        Armor armor = new Armor(Armor.Kind.STUDDED_LEATHER, -2, false);
        game.player().inventory().add(weapon);
        game.player().inventory().add(armor);

        // Act
        CommandResult weaponResult = game.submit(new DropCommand(game.player().inventory().indexOf(weapon)));

        // Assert
        assertTrue(weaponResult.performed());
        assertTrue(weapon.isKnown());
        assertFalse(weapon.isCursed());
        assertEquals(2, game.floor().altarChargesAt(ALTAR));
        assertTrue(weaponResult.message().contains("+2 dagger"));
        assertTrue(weaponResult.message().contains("not cursed"));

        // Act
        game.player().setPosition(ALTAR);
        CommandResult armorResult = game.submit(new DropCommand(game.player().inventory().indexOf(armor)));

        // Assert
        assertTrue(armorResult.performed());
        assertTrue(armor.isKnown());
        assertTrue(armor.isCursed());
        assertEquals(1, game.floor().altarChargesAt(ALTAR));
        assertTrue(armorResult.message().contains("-2 studded leather"));
        assertTrue(armorResult.message().contains("cursed"));
    }

    @Test
    void identifyingPotionAndScroll_consumesOneChargeAndIdentifiesRunWideKind() {
        // Arrange
        GameSession game = shrineSession();
        game.player().setPosition(ALTAR);
        Potion potion = new Potion(Potion.Kind.HASTE, 1);
        Scroll scroll = new Scroll(Scroll.Kind.DOCUMENTATION, 1);
        game.player().inventory().add(potion);
        game.player().inventory().add(scroll);
        game.quests().get(Quest.Id.TRANSLATION).start();

        // Act
        CommandResult potionResult = game.submit(new DropCommand(game.player().inventory().indexOf(potion)));

        // Assert
        assertTrue(potionResult.performed());
        assertTrue(game.identification().isKnown(Potion.Kind.HASTE));
        assertEquals(2, game.floor().altarChargesAt(ALTAR));
        assertTrue(potionResult.message().contains("potion of haste"));

        // Act
        game.player().setPosition(ALTAR);
        CommandResult scrollResult = game.submit(new DropCommand(game.player().inventory().indexOf(scroll)));

        // Assert
        assertTrue(scrollResult.performed());
        assertTrue(game.identification().isKnown(Scroll.Kind.DOCUMENTATION));
        assertEquals(1, game.floor().altarChargesAt(ALTAR));
        assertEquals(1, game.quests().get(Quest.Id.TRANSLATION).progress());
        assertTrue(scrollResult.message().contains("scroll"));
    }

    @Test
    void scrollDropAtShrine_reachesTranslationQuestReady() {
        // Arrange
        GameSession game = shrineSession();
        game.player().setPosition(ALTAR);
        Scroll.Kind[] kinds = Scroll.Kind.values();
        game.quests().get(Quest.Id.TRANSLATION).start();
        for (int i = 0; i < 4; i++) {
            game.identification().identify(new Scroll(kinds[i], 1));
        }
        game.quests().update(game);
        assertEquals(4, game.quests().get(Quest.Id.TRANSLATION).progress());

        Scroll finalScroll = new Scroll(kinds[4], 1);
        game.player().inventory().add(finalScroll);

        // Act
        CommandResult result = game.submit(
                new DropCommand(game.player().inventory().indexOf(finalScroll)));

        // Assert
        assertTrue(result.performed());
        assertTrue(game.identification().isKnown(kinds[4]));
        assertEquals(Quest.State.READY, game.quests().get(Quest.Id.TRANSLATION).state());
        assertEquals(5, game.quests().get(Quest.Id.TRANSLATION).progress());
        assertEquals(2, game.floor().altarChargesAt(ALTAR));
    }

    @Test
    void knownCursedEquipment_threeTwoAndOneCharges_obeysCleansingRules() {
        // Arrange
        GameSession threeCharges = shrineSession();
        threeCharges.player().setPosition(ALTAR);
        Weapon cursedThree = new Weapon(Weapon.Kind.DAGGER, -2, true);
        threeCharges.player().inventory().add(cursedThree);

        // Act
        CommandResult resultThree = threeCharges.submit(
                new DropCommand(threeCharges.player().inventory().indexOf(cursedThree)));

        // Assert
        assertTrue(resultThree.performed());
        assertFalse(cursedThree.isCursed());
        assertEquals(0, cursedThree.upgrade());
        assertEquals(1, threeCharges.floor().altarChargesAt(ALTAR));
        assertTrue(resultThree.message().contains("lifts the curse"));

        // Arrange
        GameSession twoCharges = shrineSession();
        twoCharges.floor().consumeAltarCharges(ALTAR, 1);
        twoCharges.player().setPosition(ALTAR);
        Armor cursedTwo = new Armor(Armor.Kind.LEATHER, -1, true);
        twoCharges.player().inventory().add(cursedTwo);

        // Act
        CommandResult resultTwo = twoCharges.submit(
                new DropCommand(twoCharges.player().inventory().indexOf(cursedTwo)));

        // Assert
        assertTrue(resultTwo.performed());
        assertFalse(cursedTwo.isCursed());
        assertEquals(0, cursedTwo.upgrade());
        assertEquals(0, twoCharges.floor().altarChargesAt(ALTAR));

        // Arrange
        GameSession oneCharge = shrineSession();
        oneCharge.floor().consumeAltarCharges(ALTAR, 2);
        oneCharge.player().setPosition(ALTAR);
        Weapon cursedOne = new Weapon(Weapon.Kind.MACE, -1, true);
        oneCharge.player().inventory().add(cursedOne);

        // Act
        CommandResult resultOne = oneCharge.submit(
                new DropCommand(oneCharge.player().inventory().indexOf(cursedOne)));

        // Assert
        assertTrue(resultOne.performed());
        assertTrue(cursedOne.isCursed());
        assertEquals(-1, cursedOne.upgrade());
        assertEquals(1, oneCharge.floor().altarChargesAt(ALTAR));
        assertTrue(resultOne.message().contains("only 1 charge"));
        assertTrue(resultOne.message().contains("curse remains"));
    }

    @Test
    void unknownCursedEquipment_requiresTwoSeparateDrops() {
        // Arrange
        GameSession game = shrineSession();
        game.player().setPosition(ALTAR);
        Weapon weapon = new Weapon(Weapon.Kind.RAPIER, -1, false);
        game.player().inventory().add(weapon);

        // Act
        CommandResult first = game.submit(new DropCommand(game.player().inventory().indexOf(weapon)));

        // Assert
        assertTrue(first.performed());
        assertFalse(game.player().inventory().contains(weapon));
        assertTrue(weapon.isKnown());
        assertTrue(weapon.isCursed());
        assertEquals(-1, weapon.upgrade());
        assertEquals(2, game.floor().altarChargesAt(ALTAR));
        assertTrue(first.message().contains("cursed"));

        // Act
        CommandResult pickup = game.submit(new PickUpCommand());
        game.player().setPosition(ALTAR);

        // Assert
        assertTrue(pickup.performed());
        assertTrue(game.player().inventory().contains(weapon));

        // Act
        CommandResult second = game.submit(new DropCommand(game.player().inventory().indexOf(weapon)));

        // Assert
        assertTrue(second.performed());
        assertFalse(weapon.isCursed());
        assertEquals(0, weapon.upgrade());
        assertEquals(0, game.floor().altarChargesAt(ALTAR));
    }

    @Test
    void ineligibleAlreadyIdentifiedAndDormantItems_dropNormallyWithoutMutation() {
        // Arrange
        GameSession game = shrineSession();
        game.player().setPosition(ALTAR);
        game.player().setWeapon(null);
        Weapon identified = new Weapon(Weapon.Kind.DAGGER, 1, true);
        Potion knownPotion = new Potion(Potion.Kind.POISON, 1);
        QuestItem quest = new QuestItem(QuestItem.Kind.DIPLOMA, 1);
        game.identification().identify(knownPotion);
        game.player().inventory().add(identified);
        game.player().inventory().add(knownPotion);
        game.player().inventory().add(quest);

        // Act
        CommandResult weaponResult = game.submit(
                new DropCommand(game.player().inventory().indexOf(identified)));
        CommandResult potionResult = game.submit(
                new DropCommand(game.player().inventory().indexOf(knownPotion)));
        CommandResult questResult = game.submit(
                new DropCommand(game.player().inventory().indexOf(quest)));

        // Assert
        assertTrue(weaponResult.message().startsWith("You drop "));
        assertTrue(potionResult.message().startsWith("You drop "));
        assertTrue(questResult.message().startsWith("You drop "));
        assertEquals(3, game.floor().altarChargesAt(ALTAR));
        assertTrue(game.identification().isIdentified(identified));

        // Arrange
        GameSession dormant = shrineSession();
        dormant.floor().consumeAltarCharges(ALTAR, 2);
        dormant.floor().consumeAltarCharges(ALTAR, 1);
        dormant.player().setPosition(ALTAR);
        Potion unknown = new Potion(Potion.Kind.BLINDNESS, 1);
        dormant.player().inventory().add(unknown);

        // Act
        CommandResult dormantResult = dormant.submit(
                new DropCommand(dormant.player().inventory().indexOf(unknown)));

        // Assert
        assertTrue(dormantResult.performed());
        assertFalse(dormant.identification().isKnown(Potion.Kind.BLINDNESS));
        assertEquals(0, dormant.floor().altarChargesAt(ALTAR));
        assertTrue(dormantResult.message().startsWith("You drop "));
    }

    @Test
    void invalidSlotOnChargedShrine_isRejectedWithoutMutation() {
        // Arrange
        GameSession game = shrineSession();
        game.player().setPosition(ALTAR);
        List<?> inventoryBefore = List.copyOf(game.player().inventory().items());
        Set<Potion.Kind> knownPotionsBefore =
                Set.copyOf(game.identification().knownPotions());
        Set<Scroll.Kind> knownScrollsBefore =
                Set.copyOf(game.identification().knownScrolls());
        int turnBefore = game.turn();
        int chargesBefore = game.floor().altarChargesAt(ALTAR);

        // Act
        CommandResult result = game.submit(new DropCommand(999));

        // Assert
        assertFalse(result.performed());
        assertEquals(0, result.timeCost());
        assertEquals(inventoryBefore, game.player().inventory().items());
        assertEquals(knownPotionsBefore, game.identification().knownPotions());
        assertEquals(knownScrollsBefore, game.identification().knownScrolls());
        assertEquals(turnBefore, game.turn());
        assertEquals(chargesBefore, game.floor().altarChargesAt(ALTAR));
        assertTrue(result.message().contains("don't have"));
    }

    @Test
    void powerlessAltarAndInvalidOrEquippedCursedDrops_doNotMutateState() {
        // Arrange
        GameSession atrium = shrineSession();
        atrium.changeFloor(0);
        atrium.floor().setTerrain(atrium.player().position(), Terrain.ALTAR);
        assertEquals(0, atrium.depth());
        assertEquals(Terrain.ALTAR, atrium.floor().terrainAt(atrium.player().position()));
        assertEquals(0, atrium.floor().altarChargesAt(atrium.player().position()));
        Potion potion = new Potion(Potion.Kind.POISON, 1);
        atrium.player().inventory().add(potion);
        int invalidSlot = 999;

        // Act
        CommandResult powerlessDrop = atrium.submit(
                new DropCommand(atrium.player().inventory().indexOf(potion)));
        int chargesBeforeInvalid = atrium.floor().altarChargesAt(atrium.player().position());
        CommandResult invalidResult = atrium.submit(new DropCommand(invalidSlot));

        // Assert
        assertTrue(powerlessDrop.performed());
        assertFalse(atrium.identification().isKnown(Potion.Kind.POISON));
        assertEquals(chargesBeforeInvalid, atrium.floor().altarChargesAt(atrium.player().position()));
        assertTrue(invalidResult.message().contains("don't have"));

        // Arrange
        GameSession cursed = shrineSession();
        cursed.player().setPosition(ALTAR);
        Weapon cursedWeapon = new Weapon(Weapon.Kind.DAGGER, -1, true);
        cursed.player().inventory().add(cursedWeapon);
        cursed.player().setWeapon(cursedWeapon);
        int chargesBefore = cursed.floor().altarChargesAt(ALTAR);
        boolean knownBefore = cursed.identification().isIdentified(cursedWeapon);

        // Act
        CommandResult rejected = cursed.submit(
                new DropCommand(cursed.player().inventory().indexOf(cursedWeapon)));

        // Assert
        assertFalse(rejected.performed());
        assertTrue(cursed.player().isEquipped(cursedWeapon));
        assertTrue(cursedWeapon.isCursed());
        assertEquals(chargesBefore, cursed.floor().altarChargesAt(ALTAR));
        assertEquals(knownBefore, cursed.identification().isIdentified(cursedWeapon));
        assertTrue(rejected.message().contains("won't come off"));
    }

    @Test
    void floorTransition_preservesEachAltarChargeCount() {
        // Arrange
        GameSession game = shrineSession();
        game.player().setPosition(ALTAR);
        Potion potion = new Potion(Potion.Kind.VITALITY, 1);
        game.player().inventory().add(potion);
        assertEquals(1, game.depth());
        assertEquals(ALTAR, game.player().position());
        assertEquals(Terrain.ALTAR, game.floor().terrainAt(ALTAR));
        assertEquals(3, game.floor().altarChargesAt(ALTAR));

        // Act
        game.submit(new DropCommand(game.player().inventory().indexOf(potion)));
        int beforeTransition = game.floor().altarChargesAt(ALTAR);
        game.changeFloor(0);
        assertEquals(0, game.depth());
        game.changeFloor(1);
        game.player().setPosition(ALTAR);
        int afterTransition = game.floor().altarChargesAt(ALTAR);

        // Assert
        assertEquals(1, game.depth());
        assertEquals(ALTAR, game.player().position());
        assertEquals(Terrain.ALTAR, game.floor().terrainAt(ALTAR));
        assertEquals(2, beforeTransition);
        assertEquals(beforeTransition, afterTransition);
    }

    @Test
    void examiner_reportsRemainingAndDormantAltarCharges() {
        // Arrange
        GameSession game = shrineSession();
        game.player().setPosition(ALTAR);
        game.floor().updateVisibility(List.of(ALTAR));
        assertEquals(1, game.depth());
        assertEquals(ALTAR, game.player().position());
        assertEquals(Terrain.ALTAR, game.floor().terrainAt(ALTAR));
        assertTrue(game.floor().isVisible(ALTAR));
        assertEquals(3, game.floor().altarChargesAt(ALTAR));

        // Act
        String threeCharges = Examiner.describe(game, ALTAR);
        game.floor().consumeAltarCharges(ALTAR, 2);
        String oneCharge = Examiner.describe(game, ALTAR);
        game.floor().consumeAltarCharges(ALTAR, 1);
        String dormant = Examiner.describe(game, ALTAR);

        // Assert
        assertTrue(threeCharges.contains("3 charges left"));
        assertTrue(oneCharge.contains("1 charge left"));
        assertTrue(dormant.contains("dormant"));
    }

    private static GameSession shrineSession() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Atrium", "#####", "#@..#", "#####" )
                .add("Shrine", "#####", "#<_.#", "#####" );
        GameSession game = new GameSession(17L, source, "Tester");
        game.changeFloor(1);
        game.player().setPosition(ALTAR);
        assertEquals(1, game.depth());
        assertEquals(ALTAR, game.player().position());
        assertEquals(Terrain.ALTAR, game.floor().terrainAt(ALTAR));
        assertEquals(3, game.floor().altarChargesAt(ALTAR));
        return game;
    }
}
