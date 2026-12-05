package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class InventoryTest {

    @Test
    void matchingPotionsShareOneSlot() {
        Inventory pack = new Inventory(5);

        pack.add(new Potion(Potion.Kind.HEALING, 1));
        pack.add(new Potion(Potion.Kind.HEALING, 2));

        assertEquals(1, pack.size());
        assertEquals(3, pack.get(0).quantity());
    }

    @Test
    void constructor_capacityOneThroughTwentySixIsValidAndOutsideBoundsThrows() {
        // Arrange
        // No fixture setup is needed before testing the constructor boundaries.

        // Act
        // Assertions are performed directly across the valid and invalid equivalence partitions.

        // Assert
        assertAll(
                () -> {
                    for (int capacity = 1; capacity <= 26; capacity++) {
                        assertEquals(capacity, new Inventory(capacity).capacity());
                    }
                },
                () -> assertThrows(IllegalArgumentException.class, () -> new Inventory(0)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Inventory(27)));
    }

    @Test
    void add_lastFreeSlotAtCapacityAccepted() {
        // Arrange
        Inventory pack = new Inventory(1);
        Potion potion = new Potion(Potion.Kind.HEALING, 1);

        // Act
        boolean added = pack.add(potion);

        // Assert
        assertAll(
                () -> assertTrue(added),
                () -> assertTrue(pack.isFull()),
                () -> assertEquals(1, pack.size()),
                () -> assertSame(potion, pack.get(0)));
    }

    @Test
    void add_incompatibleFullInventoryRejectedWithoutChange() {
        // Arrange
        Inventory pack = new Inventory(1);
        Potion existing = new Potion(Potion.Kind.HEALING, 1);
        Potion rejected = new Potion(Potion.Kind.SHIELDING, 1);
        assertTrue(pack.add(existing));
        List<Item> itemsBefore = List.copyOf(pack.items());
        List<Integer> quantitiesBefore = quantities(itemsBefore);

        // Act
        boolean added = pack.add(rejected);

        // Assert
        assertAll(
                () -> assertFalse(added),
                () -> assertTrue(pack.isFull()),
                () -> assertEquals(1, pack.size()),
                () -> assertEquals(itemsBefore, List.copyOf(pack.items())),
                () -> assertEquals(quantitiesBefore, quantities(pack.items())),
                () -> assertFalse(pack.contains(rejected)));
    }

    @Test
    void canAddAndAdd_incompatibleStackKindsOccupySeparateSlots() {
        // Arrange
        Inventory pack = new Inventory(2);
        Potion healing = new Potion(Potion.Kind.HEALING, 1);
        Potion shielding = new Potion(Potion.Kind.SHIELDING, 2);

        // Act
        boolean healingCanAdd = pack.canAdd(healing);
        boolean healingAdded = pack.add(healing);
        boolean shieldingCanAdd = pack.canAdd(shielding);
        boolean shieldingAdded = pack.add(shielding);

        // Assert
        assertAll(
                () -> assertTrue(healingCanAdd),
                () -> assertTrue(healingAdded),
                () -> assertTrue(shieldingCanAdd),
                () -> assertTrue(shieldingAdded),
                () -> assertEquals(2, pack.size()),
                () -> assertSame(healing, pack.get(0)),
                () -> assertSame(shielding, pack.get(1)),
                () -> assertEquals(1, pack.get(0).quantity()),
                () -> assertEquals(2, pack.get(1).quantity()),
                () -> assertTrue(pack.isFull()));
    }

    @Test
    void remove_partialCountLeavesOriginalAndReturnsNewStack() {
        // Arrange
        Inventory pack = new Inventory(2);
        ThrownWeapon darts = new ThrownWeapon(ThrownWeapon.Kind.DART, 5);
        assertTrue(pack.add(darts));

        // Act
        Item removed = pack.remove(darts, 2);

        // Assert
        assertAll(
                () -> assertTrue(pack.contains(darts)),
                () -> assertEquals(1, pack.size()),
                () -> assertEquals(3, darts.quantity()),
                () -> assertSame(darts, pack.get(0)),
                () -> assertEquals(2, removed.quantity()),
                () -> assertTrue(removed instanceof ThrownWeapon));
    }

    @Test
    void remove_invalidCountThrowsAndPreservesStack() {
        // Arrange
        Inventory pack = new Inventory(2);
        Potion potion = new Potion(Potion.Kind.HEALING, 3);
        assertTrue(pack.add(potion));
        List<Item> itemsBefore = List.copyOf(pack.items());
        List<Integer> quantitiesBefore = quantities(itemsBefore);

        // Act
        IllegalArgumentException belowMinimum =
                assertThrows(IllegalArgumentException.class, () -> pack.remove(potion, 0));
        IllegalArgumentException aboveQuantity =
                assertThrows(IllegalArgumentException.class, () -> pack.remove(potion, 4));

        // Assert
        assertAll(
                () -> assertEquals("Cannot remove 0 of 3", belowMinimum.getMessage()),
                () -> assertEquals("Cannot remove 4 of 3", aboveQuantity.getMessage()),
                () -> assertEquals(itemsBefore, List.copyOf(pack.items())),
                () -> assertEquals(quantitiesBefore, quantities(pack.items())),
                () -> assertEquals(3, potion.quantity()));
    }

    @Test
    void remove_itemNotInPackThrowsAndPreservesInventory() {
        // Arrange
        Inventory pack = new Inventory(2);
        Potion owned = new Potion(Potion.Kind.HEALING, 2);
        Potion unowned = new Potion(Potion.Kind.HEALING, 1);
        assertTrue(pack.add(owned));
        List<Item> itemsBefore = List.copyOf(pack.items());
        List<Integer> quantitiesBefore = quantities(itemsBefore);

        // Act
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> pack.remove(unowned, 1));

        // Assert
        assertAll(
                () -> assertEquals("Item is not in the pack", exception.getMessage()),
                () -> assertEquals(itemsBefore, List.copyOf(pack.items())),
                () -> assertEquals(quantitiesBefore, quantities(pack.items())),
                () -> assertEquals(2, owned.quantity()));
    }

    private static List<Integer> quantities(List<? extends Item> items) {
        return items.stream().map(Item::quantity).toList();
    }
}
