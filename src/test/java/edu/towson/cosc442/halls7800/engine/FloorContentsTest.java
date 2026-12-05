package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class FloorContentsTest {

    @Test
    void piles_outerMapMutationRejected_ownedStateUnchanged() {
        // Arrange
        FloorContents contents = new FloorContents();
        Position originalPosition = new Position(2, 3);
        Position addedPosition = new Position(4, 5);
        Potion original = new Potion(Potion.Kind.HEALING, 1);
        contents.addItem(originalPosition, original);
        Map<Position, List<Item>> piles = contents.piles();

        // Act
        assertThrows(UnsupportedOperationException.class,
                () -> piles.put(addedPosition,
                        List.of(new Scroll(Scroll.Kind.DOCUMENTATION, 1))));

        // Assert
        assertEquals(1, contents.itemStackCount());
        assertFalse(piles.containsKey(addedPosition));
        assertFalse(contents.piles().containsKey(addedPosition));
        assertEquals(List.of(original), contents.itemsAt(originalPosition));
        assertEquals(1, contents.piles().get(originalPosition).size());
        assertSame(original, contents.piles().get(originalPosition).get(0));
    }

    @Test
    void piles_nestedListMutationRejected_ownedStateUnchanged() {
        // Arrange
        FloorContents contents = new FloorContents();
        Position position = new Position(7, 8);
        Potion original = new Potion(Potion.Kind.HEALING, 1);
        contents.addItem(position, original);
        List<Item> returnedPile = contents.piles().get(position);

        // Act
        UnsupportedOperationException thrown =
                assertThrows(UnsupportedOperationException.class,
                        () -> returnedPile.clear());

        // Assert
        assertTrue(thrown instanceof UnsupportedOperationException);
        assertEquals(1, contents.itemStackCount());
        assertEquals(List.of(original), contents.itemsAt(position));
        assertSame(original, contents.itemsAt(position).get(0));
    }

    @Test
    void addItemAndRemoveItem_internalOperations_preserveOrderAndRemoveEmptyPiles() {
        // Arrange
        FloorContents contents = new FloorContents();
        Position position = new Position(10, 11);
        Potion first = new Potion(Potion.Kind.HEALING, 1);
        Scroll second = new Scroll(Scroll.Kind.REFACTORING, 1);

        // Act
        contents.addItem(position, first);
        contents.addItem(position, second);
        List<Item> beforeRemoval = List.copyOf(contents.itemsAt(position));
        boolean firstRemoved = contents.removeItem(position, first);
        List<Item> afterFirstRemoval = List.copyOf(contents.itemsAt(position));
        boolean secondRemoved = contents.removeItem(position, second);

        // Assert
        assertEquals(List.of(first, second), beforeRemoval);
        assertTrue(firstRemoved);
        assertEquals(List.of(second), afterFirstRemoval);
        assertSame(second, afterFirstRemoval.get(0));
        assertTrue(secondRemoved);
        assertEquals(0, contents.itemStackCount());
        assertFalse(contents.piles().containsKey(position));
        assertTrue(contents.itemsAt(position).isEmpty());
    }

    @Test
    void addItem_matchingStackableItems_mergeWithoutDuplicatePileEntries() {
        // Arrange
        FloorContents contents = new FloorContents();
        Position position = new Position(12, 13);
        Potion first = new Potion(Potion.Kind.HEALING, 1);
        Potion second = new Potion(Potion.Kind.HEALING, 2);

        // Act
        contents.addItem(position, first);
        contents.addItem(position, second);
        List<Item> pile = contents.piles().get(position);

        // Assert
        assertEquals(1, contents.piles().size());
        assertEquals(1, contents.itemStackCount());
        assertEquals(1, pile.size());
        assertEquals(3, pile.get(0).quantity());
        assertSame(first, pile.get(0));
    }

    @Test
    void piles_previouslyReturnedCollection_remainsSnapshotAndFreshCallReflectsChanges() {
        // Arrange
        FloorContents contents = new FloorContents();
        Position position = new Position(14, 15);
        Position addedPosition = new Position(16, 17);
        Potion first = new Potion(Potion.Kind.HEALING, 1);
        Scroll second = new Scroll(Scroll.Kind.DOCUMENTATION, 1);
        Potion third = new Potion(Potion.Kind.SHIELDING, 1);
        contents.addItem(position, first);
        contents.addItem(position, second);
        Map<Position, List<Item>> previous = contents.piles();

        // Act
        contents.addItem(position, third);
        contents.removeItem(position, first);
        contents.addItem(addedPosition, first);
        Map<Position, List<Item>> fresh = contents.piles();

        // Assert
        assertEquals(1, previous.size());
        assertEquals(List.of(first, second), previous.get(position));
        assertFalse(previous.containsKey(addedPosition));
        assertEquals(2, fresh.size());
        assertEquals(List.of(second, third), fresh.get(position));
        assertEquals(List.of(first), fresh.get(addedPosition));
    }

}
