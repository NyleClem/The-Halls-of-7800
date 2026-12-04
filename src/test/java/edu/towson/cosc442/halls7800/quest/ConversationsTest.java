package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConversationsTest {

    private static final Npc ARCHIVIST =
            new Npc(Npc.Role.ARCHIVIST, new Position(1, 1));

    @Test
    void update_twoRequirementsPages_keepsArchivistQuestActive() {
        // Arrange
        GameSession session = newGame();
        Conversations.talk(session, ARCHIVIST);
        assertTrue(session.player().inventory().add(
                new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 2)));

        // Act
        session.quests().update(session);
        String response = Conversations.talk(session, ARCHIVIST);

        // Assert
        Quest quest = session.quests().get(Quest.Id.LOST_REQUIREMENTS);
        assertAll(
                () -> assertEquals(2, quest.progress()),
                () -> assertEquals(Quest.State.ACTIVE, quest.state()),
                () -> assertTrue(response.contains("You have 2 of 3 pages")));
    }

    @Test
    void update_threeStackedRequirementsPages_marksArchivistQuestReady() {
        // Arrange
        GameSession session = newGame();
        Conversations.talk(session, ARCHIVIST);
        assertTrue(session.player().inventory().add(
                new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3)));

        // Act
        session.quests().update(session);

        // Assert
        Quest quest = session.quests().get(Quest.Id.LOST_REQUIREMENTS);
        assertAll(
                () -> assertEquals(3, quest.progress()),
                () -> assertEquals(Quest.State.READY, quest.state()));
    }

    @Test
    void talk_readyRequirementsQuest_completesConsumesPagesAndAwardsRewards() {
        // Arrange
        GameSession session = newGame();
        Quest quest = session.quests().get(Quest.Id.LOST_REQUIREMENTS);
        quest.start();
        quest.setProgress(quest.id().goal());
        assertTrue(session.player().inventory().add(new Potion(Potion.Kind.HEALING, 3)));
        QuestItem pages = new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3);
        assertTrue(session.player().inventory().add(pages));
        List<ItemSnapshot> unrelatedItemsBefore = session.player().inventory().items().stream()
                .filter(item -> !(item instanceof QuestItem questItem
                        && questItem.kind() == QuestItem.Kind.REQUIREMENTS_PAGE))
                .map(item -> new ItemSnapshot(item, item.quantity()))
                .toList();
        int goldBefore = session.player().gold();

        assertEquals(Quest.State.READY, quest.state());
        assertEquals(3, QuestLog.countQuestItems(
                session.player().inventory(), QuestItem.Kind.REQUIREMENTS_PAGE));

        // Act
        String response = Conversations.talk(session, ARCHIVIST);

        // Assert
        assertAll(
                () -> assertEquals(Quest.State.COMPLETED, quest.state()),
                () -> assertEquals(0, QuestLog.countQuestItems(
                        session.player().inventory(), QuestItem.Kind.REQUIREMENTS_PAGE)),
                () -> assertFalse(session.player().inventory().contains(pages)),
                () -> assertEquals(goldBefore + Conversations.REQUIREMENTS_GOLD, session.player().gold()),
                () -> assertEquals(1, session.player().inventory().ofType(Scroll.class).stream()
                        .filter(scroll -> scroll.kind() == Scroll.Kind.REFACTORING)
                        .mapToInt(Scroll::quantity)
                        .sum()),
                () -> assertTrue(session.identification().isKnown(Scroll.Kind.REFACTORING)),
                () -> assertTrue(response.contains("All three pages!")));

        for (ItemSnapshot snapshot : unrelatedItemsBefore) {
            assertAll(
                    () -> assertTrue(session.player().inventory().contains(snapshot.item())),
                    () -> assertEquals(snapshot.quantity(), snapshot.item().quantity()));
        }
    }

    private static GameSession newGame() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Atrium", "#####", "#@..#", "#####");
        return new GameSession(7L, source, "Tester");
    }

    private record ItemSnapshot(Item item, int quantity) {
    }
}
