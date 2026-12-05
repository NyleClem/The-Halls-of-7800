package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CommandCodecTest {

    @Test
    void decode_sD_returnsDescendingCommandWithExactRoundTrip() {
        // Arrange
        String token = "S:D";

        // Act
        Command decoded = CommandCodec.decode(token);

        // Assert
        StairsCommand stairs = assertInstanceOf(StairsCommand.class, decoded);
        assertTrue(stairs.isDown());
        assertEquals("S:D", stairs.encode());
    }

    @Test
    void decode_sU_returnsAscendingCommandWithExactRoundTrip() {
        // Arrange
        String token = "S:U";

        // Act
        Command decoded = CommandCodec.decode(token);

        // Assert
        StairsCommand stairs = assertInstanceOf(StairsCommand.class, decoded);
        assertEquals(false, stairs.isDown());
        assertEquals("S:U", stairs.encode());
    }

    @Test
    void decode_missingStairDirection_rejected() {
        // Arrange
        String token = "S";

        // Act
        // Assert
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode(token));
    }

    @Test
    void decode_emptyStairDirection_rejected() {
        // Arrange
        String token = "S:";

        // Act
        // Assert
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode(token));
    }

    @Test
    void decode_unknownStairDirection_rejected() {
        // Arrange
        String token = "S:X";

        // Act
        // Assert
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode(token));
    }

    @Test
    void decode_extraStairDirectionContent_rejected() {
        // Arrange
        String token = "S:D:EXTRA";

        // Act
        // Assert
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode(token));
    }

    @Test
    void decode_lowercaseStairDirection_rejected() {
        // Arrange
        String token = "S:d";

        // Act
        // Assert
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode(token));
    }
}
