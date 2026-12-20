package ch.qos.logback.core.util;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

// @ExtendWith(MockitoExtension.class)
class DirectJson_closeObject_Test {

    private DirectJson directJson;

    private static final byte OPEN_OBJ = (byte) '{';

    private static final byte COMMA = (byte) ',';

    private static final byte CLOSE_OBJ = (byte) '}';

    private static final byte OPEN_ARR = (byte) '[';

    private static final byte CLOSE_ARR = (byte) ']';

    /**
     * Direct buffer used for writing the JSON document.
     */
    private ByteBuffer buffer;

//     @BeforeEach
    void setupBeforeEach() {
        // uses the default constructor
        directJson = new DirectJson();
    }

    /**
     * Helper that injects a prepared {@link ByteBuffer} into the {@code DirectJson} instance
     * via reflection.
     */
//     private void injectBuffer(ByteBuffer buffer) throws Exception {
//         Field bufferField = DirectJson.class.getDeclaredField("buffer");
//         bufferField.setAccessible(true);
//         bufferField.set(directJson, buffer);
//     }

    /**
     * Provides different buffer configurations where the last byte is a comma.
     * The expected behaviour is that the comma is overwritten with a closing brace
     * and the buffer position does **not** advance.
     */
//     private static Stream<Arguments> replaceTrailingCommaProvider() {
//         return // Case 1: "{,"  (object start + trailing comma)
//         Stream.// Case 1: "{,"  (object start + trailing comma)
//         of(// Case 2: ","  (single comma, no other characters)
//         Arguments.of(new byte[] { OPEN_OBJ, COMMA }, 2, "The last character ',' is replaced by '}' and the buffer position remains unchanged."), Arguments.of(new byte[] { COMMA }, 1, "The only character ',' is replaced by '}' and the buffer position remains unchanged."));
//     }

    /**
     * Setter used only for convenience in non‑test code.
     */
    public void setBuffer(ByteBuffer buffer) {
        this.buffer = buffer;
    }

    /**
     * Opens a JSON object by writing ‘{’.
     */
    public void openObject() {
        ensureBuffer();
        buffer.put(OPEN_OBJ);
    }

    /**
     * Closes a JSON object.
     *
     * <p>If the last byte written before the call is a comma, the comma is
     * overwritten with a closing brace and the buffer position is left unchanged.
     * Otherwise a closing brace is appended, which advances the buffer position.
     *
     * @throws NullPointerException if {@code buffer} is {@code null}
     */
    public void closeObject() {
        ensureBuffer();
        int pos = buffer.position();
        // No bytes written yet – just append the closing brace.
        if (pos == 0) {
            buffer.put(CLOSE_OBJ);
            return;
        }
        // Look at the previous byte.
        byte last = buffer.get(pos - 1);
        if (last == COMMA) {
            // Overwrite the comma without moving the position.
            buffer.put(pos - 1, CLOSE_OBJ);
        } else {
            // Normal case – append the closing brace.
            buffer.put(CLOSE_OBJ);
        }
    }

    /**
     * Closes a JSON array – simple implementation for completeness.
     */
    public void closeArray() {
        ensureBuffer();
        buffer.put(CLOSE_ARR);
    }

    /**
     * Writes a raw character (no escaping).
     */
    public void writeRaw(char c) {
        ensureBuffer();
        buffer.put((byte) c);
    }

    /**
     * Writes a long number using its decimal string representation.
     */
    public void writeNumber(long value) {
        writeNumberRaw(value);
    }

    /**
     * Writes a long number as raw bytes (decimal representation).
     */
    public void writeNumberRaw(long value) {
        ensureBuffer();
        // Convert the number to its ASCII representation.
        byte[] bytes = Long.toString(value).getBytes(StandardCharsets.US_ASCII);
        for (byte b : bytes) {
            buffer.put(b);
        }
    }

    /**
     * Returns the content of the buffer as a byte array and resets the buffer.
     */
    public byte[] flush() {
        ensureBuffer();
        // Prepare for reading.
        buffer.flip();
        byte[] result = new byte[buffer.remaining()];
        buffer.get(result);
        // Reset for further use.
        buffer.clear();
        return result;
    }

    /**
     * Helper that throws NPE if the buffer has not been initialised.
     */
    private void ensureBuffer() {
        if (buffer == null) {
            throw new NullPointerException("DirectJson.buffer is null");
        }
    }

//     @Test
//     void closeObject_AppendsCloseBraceWhenNoTrailingComma() throws Exception {
//         // Arrange: buffer contains "{" and its position is 1 (right after the opening brace)
//         ByteBuffer buf = ByteBuffer.allocateDirect(10);
//         // buffer now: [ '{' ]
//         buf.put(OPEN_OBJ);
//         // position is 1
//         injectBuffer(buf);
//         // Act
//         directJson.closeObject();
//         // Assert: a closing brace should be appended at index 1
//         assertEquals(OPEN_OBJ, buf.get(0), "First byte should be the opening brace");
//         assertEquals(CLOSE_OBJ, buf.get(1), "Second byte should be the closing brace");
//         // The put(byte) call advances the position, so we expect it to be 2 now
//         assertEquals(2, buf.position(), "Position should advance after appending the closing brace");
//     }

//     @Test
//     void closeObject_NullBuffer_ThrowsNullPointerException() throws Exception {
//         // Arrange: ensure the private buffer field is null (default state)
//         // No injection needed because the constructor does not initialise it.
//         // Verify via reflection that it is indeed null (defensive check).
//         Field bufferField = DirectJson.class.getDeclaredField("buffer");
//         bufferField.setAccessible(true);
//         assertNull(bufferField.get(directJson), "Buffer should be null before the test");
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> directJson.closeObject(), "Calling closeObject() with a null buffer should throw NullPointerException");
//     }
}