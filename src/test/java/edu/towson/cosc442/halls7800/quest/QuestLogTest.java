package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.item.Inventory;
import edu.towson.cosc442.halls7800.item.QuestItem;
import org.junit.jupiter.api.Test;

class QuestLogTest {

    @Test
    void countQuestItems_emptyInventory_returnsZero() {
        // Arrange
        Inventory inventory = new Inventory();

        // Act
        int count = QuestLog.countQuestItems(inventory, QuestItem.Kind.REQUIREMENTS_PAGE);

        // Assert
        assertEquals(0, count);
    }

    @Test
    void countQuestItems_oneRequirementsPage_returnsOne() {
        // Arrange
        Inventory inventory = new Inventory();
        assertTrue(inventory.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1)));

        // Act
        int count = QuestLog.countQuestItems(inventory, QuestItem.Kind.REQUIREMENTS_PAGE);

        // Assert
        assertEquals(1, count);
    }

    @Test
    void countQuestItems_stackOfTwoRequirementsPages_returnsTwo() {
        // Arrange
        Inventory inventory = new Inventory();
        assertTrue(inventory.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 2)));

        // Act
        int count = QuestLog.countQuestItems(inventory, QuestItem.Kind.REQUIREMENTS_PAGE);

        // Assert
        assertEquals(2, count);
    }

    @Test
    void countQuestItems_stackOfThreeRequirementsPages_returnsThree() {
        // Arrange
        Inventory inventory = new Inventory();
        assertTrue(inventory.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3)));

        // Act
        int count = QuestLog.countQuestItems(inventory, QuestItem.Kind.REQUIREMENTS_PAGE);

        // Assert
        assertEquals(3, count);
    }

    @Test
    void countQuestItems_otherQuestItemKindIsPresent_excludesOtherKind() {
        // Arrange
        Inventory inventory = new Inventory();
        assertTrue(inventory.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1)));
        assertTrue(inventory.add(new QuestItem(QuestItem.Kind.DIPLOMA, 1)));

        // Act
        int count = QuestLog.countQuestItems(inventory, QuestItem.Kind.REQUIREMENTS_PAGE);

        // Assert
        assertEquals(1, count);
    }
}
