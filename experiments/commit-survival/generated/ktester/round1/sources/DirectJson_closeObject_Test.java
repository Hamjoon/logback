package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DirectJson_closeObject_Test {

    private DirectJson directJson;

    private static final byte OPEN_OBJ = (byte) '{';

    private static final byte COMMA = (byte) ',';

    private static final byte CLOSE_OBJ = (byte) '}';

    @BeforeEach
    void setupBeforeEach() {
        // uses the default constructor
        directJson = new DirectJson();
    }

    /**
     * Helper that injects a prepared {@link ByteBuffer} into the {@code DirectJson} instance
     * via reflection.
     */
    private void injectBuffer(ByteBuffer buffer) throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, buffer);
    }

    /**
     * Provides different buffer configurations where the last byte is a comma.
     * The expected behaviour is that the comma is overwritten with a closing brace
     * and the buffer position does **not** advance.
     */
    private static Stream<Arguments> replaceTrailingCommaProvider() {
        return Stream.of(// Case 1: "{,"  (object start + trailing comma)
        Arguments.of(new byte[] { OPEN_OBJ, COMMA }, 2, "The last character ',' is replaced by '}' and the buffer position remains unchanged."), // Case 2: ","  (single comma, no other characters)
        Arguments.of(new byte[] { COMMA }, 1, "The only character ',' is replaced by '}' and the buffer position remains unchanged."));
    }

//     @Test
//     void closeObject_ReplacesTrailingCommaWithCloseBrace() throws Exception {
//         // Arrange: fill a direct buffer with the supplied bytes
//         ByteBuffer buf = ByteBuffer.allocateDirect(10);
//         for (byte b : initialBytes) {
//             buf.put(b);
//         }
//         // At this point buf.position() == expectedPosition
//         injectBuffer(buf);
//         // Act
//         directJson.closeObject();
//         // Assert: the last byte must be the closing brace
//         assertEquals(CLOSE_OBJ, buf.get(buf.position() - 1), "The byte at the former last position should be the closing brace");
//         // The rest of the buffer should be unchanged
//         for (int i = 0; i < buf.position() - 1; i++) {
//             assertEquals(initialBytes[i], buf.get(i), "Byte at index " + i + " should remain unchanged");
//         }
//         // Position must stay the same because we used put(index, byte)
//         assertEquals(expectedPosition, buf.position(), "Position should remain unchanged when replacing a trailing comma");
//     }

    @Test
    void closeObject_AppendsCloseBraceWhenNoTrailingComma() throws Exception {
        // Arrange: buffer contains "{" and its position is 1 (right after the opening brace)
        ByteBuffer buf = ByteBuffer.allocateDirect(10);
        // buffer now: [ '{' ]
        buf.put(OPEN_OBJ);
        // position is 1
        injectBuffer(buf);
        // Act
        directJson.closeObject();
        // Assert: a closing brace should be appended at index 1
        assertEquals(OPEN_OBJ, buf.get(0), "First byte should be the opening brace");
        assertEquals(CLOSE_OBJ, buf.get(1), "Second byte should be the closing brace");
        // The put(byte) call advances the position, so we expect it to be 2 now
        assertEquals(2, buf.position(), "Position should advance after appending the closing brace");
    }

    @Test
    void closeObject_NullBuffer_ThrowsNullPointerException() throws Exception {
        // Arrange: ensure the private buffer field is null (default state)
        // No injection needed because the constructor does not initialise it.
        // Verify via reflection that it is indeed null (defensive check).
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        assertNull(bufferField.get(directJson), "Buffer should be null before the test");
        // Act & Assert
        assertThrows(NullPointerException.class, () -> directJson.closeObject(), "Calling closeObject() with a null buffer should throw NullPointerException");
    }
}