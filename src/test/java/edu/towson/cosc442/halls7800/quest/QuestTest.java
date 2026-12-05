package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class QuestTest {

    @Test
    void setProgress_clampedAndBoundaryValues_transitionActiveToReady() {
        // Arrange
        Quest quest = new Quest(Quest.Id.LOST_REQUIREMENTS);
        quest.start();

        // Act
        quest.setProgress(-5);
        Quest.State belowMinimumState = quest.state();
        int belowMinimumProgress = quest.progress();

        quest.setProgress(2);
        Quest.State belowGoalState = quest.state();
        int belowGoalProgress = quest.progress();

        quest.setProgress(3);
        Quest.State atGoalState = quest.state();
        int atGoalProgress = quest.progress();

        quest.setProgress(99);
        Quest.State aboveGoalState = quest.state();
        int aboveGoalProgress = quest.progress();

        // Assert
        assertAll(
                () -> assertEquals(Quest.State.ACTIVE, belowMinimumState),
                () -> assertEquals(0, belowMinimumProgress),
                () -> assertEquals(Quest.State.ACTIVE, belowGoalState),
                () -> assertEquals(2, belowGoalProgress),
                () -> assertEquals(Quest.State.READY, atGoalState),
                () -> assertEquals(3, atGoalProgress),
                () -> assertEquals(Quest.State.READY, aboveGoalState),
                () -> assertEquals(3, aboveGoalProgress));
    }

    @Test
    void setProgress_readyToBelowGoal_returnsActiveAndUpdatesProgress() {
        // Arrange
        Quest quest = new Quest(Quest.Id.LOST_REQUIREMENTS);
        quest.start();
        quest.setProgress(3);
        assertEquals(Quest.State.READY, quest.state());

        // Act
        quest.setProgress(2);

        // Assert
        assertAll(
                () -> assertEquals(Quest.State.ACTIVE, quest.state()),
                () -> assertEquals(2, quest.progress()),
                () -> assertTrue(quest.isOpen()));
    }

    @Test
    void setProgress_notStartedOrCompleted_doesNotChangeStateOrProgress() {
        // Arrange
        Quest notStarted = new Quest(Quest.Id.TRANSLATION);
        Quest completed = new Quest(Quest.Id.TRANSLATION);
        completed.start();
        completed.setProgress(completed.id().goal());
        completed.complete();

        // Act
        notStarted.setProgress(5);
        completed.setProgress(1);

        // Assert
        assertAll(
                () -> assertEquals(Quest.State.NOT_STARTED, notStarted.state()),
                () -> assertEquals(0, notStarted.progress()),
                () -> assertEquals(Quest.State.COMPLETED, completed.state()),
                () -> assertEquals(completed.id().goal(), completed.progress()),
                () -> assertFalse(completed.isOpen()));
    }

    @Test
    void complete_readyOnceThenRepeatedCompletionThrows() {
        // Arrange
        Quest quest = new Quest(Quest.Id.LOST_REQUIREMENTS);
        quest.start();
        quest.setProgress(quest.id().goal());
        assertEquals(Quest.State.READY, quest.state());

        // Act
        quest.complete();
        IllegalStateException repeated =
                assertThrows(IllegalStateException.class, quest::complete);

        // Assert
        assertAll(
                () -> assertEquals(Quest.State.COMPLETED, quest.state()),
                () -> assertEquals(quest.id().goal(), quest.progress()),
                () -> assertFalse(quest.isOpen()),
                () -> assertEquals("LOST_REQUIREMENTS is not ready to complete (COMPLETED)",
                        repeated.getMessage()));
    }
}
