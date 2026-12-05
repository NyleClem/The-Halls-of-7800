package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.gen.FixedLayouts;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExaminerTest {

    private static final Position ATRIUM_TIGER_STATUE = new Position(4, 12);
    private static final Position ATRIUM_NOTICE_BOARD = new Position(38, 12);
    private static final String TIGER_STATUE_ETCHING =
            "Etched into the stone: Tigers never retreat. They just refactor.";

    @Test
    void examiningAtriumTigerStatue_revealsHiddenMessageAndPreservesDescriptions() {
        // Arrange
        FixedFloorSource source = new FixedFloorSource()
                .add("Atrium", FixedLayouts.ATRIUM);
        GameSession game = new GameSession(17L, source, "Tester");
        game.contents().addNpc(new Npc(Npc.Role.TIGER_STATUE, ATRIUM_TIGER_STATUE));
        game.player().setPosition(ATRIUM_TIGER_STATUE);
        game.floor().updateVisibility(List.of(ATRIUM_TIGER_STATUE));

        // Act
        String description = Examiner.describe(game, ATRIUM_TIGER_STATUE);

        // Assert
        assertTrue(description.contains("A statue of a tiger in black and gold. Its nose looks lucky."));
        assertTrue(description.contains("Terrain: floor."));
        assertTrue(description.contains(TIGER_STATUE_ETCHING));
    }

    @Test
    void examiningAtriumNoticeBoard_preservesDescriptionWithoutHiddenMessage() {
        // Arrange
        FixedFloorSource source = new FixedFloorSource()
                .add("Atrium", FixedLayouts.ATRIUM);
        GameSession game = new GameSession(17L, source, "Tester");
        game.contents().addNpc(new Npc(Npc.Role.NOTICE_BOARD, ATRIUM_NOTICE_BOARD));
        game.player().setPosition(ATRIUM_NOTICE_BOARD);
        game.floor().updateVisibility(List.of(ATRIUM_NOTICE_BOARD));

        // Act
        String description = Examiner.describe(game, ATRIUM_NOTICE_BOARD);

        // Assert
        assertTrue(description.contains("A notice board covered in flyers. Walk into it to read one."));
        assertTrue(description.contains("Terrain:"));
        assertFalse(description.contains(TIGER_STATUE_ETCHING));
    }

    @Test
    void examiningSameCoordinatesOnAnotherFloor_doesNotRevealHiddenMessage() {
        // Arrange
        FixedFloorSource source = new FixedFloorSource()
                .add("Atrium", FixedLayouts.ATRIUM)
                .add("Other",
                        "#################",
                        "#@..............#",
                        "#...............#",
                        "#...............#",
                        "#...............#",
                        "#...............#",
                        "#...............#",
                        "#...............#",
                        "#...............#",
                        "#...............#",
                        "#...............#",
                        "#...............#",
                        "#...............#",
                        "#...............#",
                        "#...............#",
                        "#################");
        GameSession game = new GameSession(17L, source, "Tester");
        game.changeFloor(1);
        game.contents().addNpc(new Npc(Npc.Role.TIGER_STATUE, ATRIUM_TIGER_STATUE));
        game.player().setPosition(ATRIUM_TIGER_STATUE);
        game.floor().updateVisibility(List.of(ATRIUM_TIGER_STATUE));

        // Act
        String description = Examiner.describe(game, ATRIUM_TIGER_STATUE);

        // Assert
        assertTrue(description.contains("A statue of a tiger in black and gold. Its nose looks lucky."));
        assertTrue(description.contains("Terrain: floor."));
        assertFalse(description.contains(TIGER_STATUE_ETCHING));
    }
}
