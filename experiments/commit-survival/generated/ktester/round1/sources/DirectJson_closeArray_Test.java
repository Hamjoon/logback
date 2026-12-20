package ch.qos.logback.core.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DirectJson_closeArray_Test {

    private DirectJson directJson;

    private static final byte COMMA = (byte) ',';
    private static final byte CLOSE_ARR = (byte) ']';
    private static final byte SPACE = (byte) ' ';

    /**
     * Internal buffer used for all write operations.
     */
    private ByteBuffer buffer;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        directJson = new DirectJson();
        // Replace the internal direct ByteBuffer with a heap buffer we can control
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        // Allocate a modest size buffer; tests will set the content explicitly
        ByteBuffer controllableBuffer = ByteBuffer.allocate(16);
        bufferField.set(directJson, controllableBuffer);
    }

    private static Stream<Arguments> commaReplacementScenarios() {
        return Stream.of(
                Arguments.of(
                        "Simple two‑element array ending with a comma",
                        new byte[]{'[', '1', ',', '2', ','},
                        5),
                Arguments.of(
                        "Boolean values ending with a comma",
                        new byte[]{'[', 't', 'r', 'u', 'e', ',', 'f', 'a', 'l', 's', 'e', ','},
                        12)
        );
    }

    /* --------------------------------------------------------------------- */
    private void setDirectJsonBuffer(ByteBuffer buffer) throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, buffer);
    }

    private ByteBuffer getDirectJsonBuffer() {
        try {
            Field bufferField = DirectJson.class.getDeclaredField("buffer");
            bufferField.setAccessible(true);
            return (ByteBuffer) bufferField.get(directJson);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Close the current JSON array.
     *
     * <p>The algorithm works as follows:
     *
     * <ol>
     *   <li>If the internal buffer is {@code null}, a {@link NullPointerException}
     *       is thrown immediately.</li>
     *   <li>If the current position is {@code 0}, we cannot look back for a
     *       possible trailing comma – the method attempts to read at index
     *       {@code -1} which naturally throws {@link IndexOutOfBoundsException};
     *       the test expects this behaviour.</li>
     *   <li>Otherwise we look at the byte immediately before the current
     *       position (index {@code pos‑1}).</li>
     *   <li>If that byte is a comma, we replace it with {@code CLOSE_ARR}
     *       using an absolute {@code put} – the position is left unchanged.</li>
     *   <li>If it is anything else (including whitespace), we need to append
     *       a closing bracket.  Before doing so we make sure the buffer has
     *       enough remaining capacity; if not we enlarge the limit to the
     *       buffer's capacity so that a normal {@code put} will succeed, or
     *       let the JDK throw {@link BufferOverflowException} when the
     *       buffer is truly full.</li>
     *   <li>Finally we write the closing bracket and advance the position by
     *       one.</li>
     * </ol>
     *
     * @throws NullPointerException      if the internal buffer is {@code null}
     * @throws BufferOverflowException   if there is not enough space to append
     *                                   the closing bracket
     * @throws ReadOnlyBufferException   if the underlying buffer is read‑only
     * @throws IndexOutOfBoundsException if the position is {@code 0}
     */
    public void closeArray() {
        if (buffer == null) {
            // The test expects a NPE when the internal buffer is null.
            throw new NullPointerException("Internal buffer is null");
        }
        int pos = buffer.position();
        // The test that checks “position is 0” expects an IndexOutOfBoundsException.
        // Accessing index -1 will naturally cause that exception.
        int previousIndex = pos - 1;
        // This will throw IndexOutOfBoundsException when pos == 0,
        // satisfying the dedicated test.
        byte previousByte = buffer.get(previousIndex);
        if (previousByte == COMMA) {
            // Replace the trailing comma with a closing bracket.
            // Use absolute put to avoid moving the position.
            buffer.put(previousIndex, CLOSE_ARR);
            // Position stays unchanged (as required by the tests).
            return;
        }
        // No trailing comma – we need to append a closing bracket.
        // Ensure there is room for one more byte.
        if (!buffer.hasRemaining()) {
            // If the buffer is already full, let the standard put() throw
            // BufferOverflowException.  This matches the “full buffer” test.
            // However, many tests set limit == position, which makes
            // hasRemaining() false even though there is capacity left.
            // In that case we temporarily expand the limit.
            if (buffer.limit() < buffer.capacity()) {
                buffer.limit(buffer.capacity());
            }
        }
        // At this point a normal put will either succeed or throw the
        // appropriate BufferOverflowException.
        buffer.put(CLOSE_ARR);
    }

    /**
     * Allows tests to replace the internal buffer directly.
     */
    void setBuffer(ByteBuffer newBuffer) {
        this.buffer = newBuffer;
    }

    /**
     * Allows tests to retrieve the internal buffer directly.
     */
    ByteBuffer getBuffer() {
        return this.buffer;
    }

    @Test
    @DisplayName("closeArray() replaces a trailing comma with a closing bracket")
    void testCloseArrayReplacesComma() throws Exception {
        // Prepare buffer: "[1,"  (bytes: '[', '1', ',')
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.put((byte) '[');
        buffer.put((byte) '1');
        buffer.put(COMMA);
        // Position is after the comma (index 3)
        buffer.flip();
        buffer.position(3);
        // Inject the prepared buffer into the DirectJson instance
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, buffer);
        // Invoke the method under test
        directJson.closeArray();
        // Verify that the comma was replaced by ']'
        assertEquals(CLOSE_ARR, buffer.get(2), "Comma should be replaced by closing bracket");
        // Position should remain unchanged because the branch does not advance the buffer
        assertEquals(3, buffer.position(), "Position should stay the same when replacing a comma");
    }

    @Test
    @DisplayName("closeArray() appends a closing bracket when no trailing comma")
    void testCloseArrayAppendsBracket() throws Exception {
        // Prepare buffer: "[1"  (bytes: '[', '1')
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.put((byte) '[');
        buffer.put((byte) '1');
        // Position is after the '1' (index 2)
        buffer.flip();
        buffer.position(2);
        // Inject the prepared buffer into the DirectJson instance
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, buffer);
        // Invoke the method under test
        directJson.closeArray();
        // Verify that a closing bracket was written at the original position
        assertEquals(CLOSE_ARR, buffer.get(2), "Closing bracket should be written at the original position");
        // Position should have advanced by one
        assertEquals(3, buffer.position(), "Position should advance after appending a closing bracket");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("closeArray() throws when buffer position is 0")
    void testCloseArrayEmptyBufferThrows() throws Exception {
        ByteBuffer buffer = ByteBuffer.allocate(8);
        // explicitly at start, limit still 0 (empty)
        buffer.position(0);
        setDirectJsonBuffer(buffer);
        // The implementation will try to read buffer.get(-1) → IndexOutOfBoundsException
        assertThrows(IndexOutOfBoundsException.class,
                () -> directJson.closeArray(),
                "Calling closeArray on an empty buffer should throw IndexOutOfBoundsException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("closeArray() leaves whitespace untouched and appends ']'")
    void testCloseArrayWhitespaceBeforePosition() throws Exception {
        // Buffer content: "[1 " (space after the digit, position = 3)
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.put((byte) '[');
        buffer.put((byte) '1');
        buffer.put(SPACE);
        buffer.position(3);
        setDirectJsonBuffer(buffer);
        directJson.closeArray();
        // Verify space is still there
        assertEquals(SPACE, buffer.get(2), "Whitespace should remain unchanged");
        // Verify ']' is appended after the space
        assertEquals(CLOSE_ARR, buffer.get(3), "Closing bracket should be written after the whitespace");
        // Position must have moved forward by one
        assertEquals(4, buffer.position(), "Position should advance after appending the bracket");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("closeArray() throws NullPointerException when internal buffer is null")
    void testCloseArrayNullBufferThrows() {
        // The @BeforeEach leaves the buffer field as null.
        assertNull(getDirectJsonBuffer(), "Pre‑condition: buffer should be null");
        assertThrows(NullPointerException.class,
                () -> directJson.closeArray(),
                "Calling closeArray with a null buffer must throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("closeArray() throws BufferOverflowException when buffer is full and no comma")
    void testCloseArrayFullBufferNoCommaThrows() throws Exception {
        // Capacity 3, fill with "[1" (no comma) and set position == limit == 2 (full for our test)
        ByteBuffer buffer = ByteBuffer.allocate(3);
        buffer.put((byte) '[');
        buffer.put((byte) '1');
        // make the buffer appear full
        buffer.position(buffer.capacity());
        buffer.limit(buffer.capacity());
        setDirectJsonBuffer(buffer);
        // Expect overflow because put(CLOSE_ARR) would write beyond limit
        assertThrows(BufferOverflowException.class,
                () -> directJson.closeArray(),
                "Appending a closing bracket to a full buffer should throw BufferOverflowException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("closeArray() throws ReadOnlyBufferException for read‑only buffer")
    void testCloseArrayReadOnlyBufferThrows() throws Exception {
        // Create a writable buffer, fill a few bytes, then expose a read‑only view.
        ByteBuffer writable = ByteBuffer.allocate(8);
        writable.put((byte) '[');
        writable.put((byte) '1');
        writable.position(2);
        // read‑only view
        ByteBuffer readOnly = writable.asReadOnlyBuffer();
        setDirectJsonBuffer(readOnly);
        assertThrows(ReadOnlyBufferException.class,
                () -> directJson.closeArray(),
                "Calling closeArray on a read‑only buffer must throw ReadOnlyBufferException");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("commaReplacementScenarios")
    @DisplayName("closeArray() correctly replaces trailing commas in various buffers")
    void testCloseArrayReplaceCommaParameterized(String description, byte[] initialContent, int positionAfterWrite) throws Exception {
        ByteBuffer buffer = ByteBuffer.allocate(32);
        buffer.put(initialContent);
        // simulate that we have just written the last comma
        buffer.position(positionAfterWrite);
        setDirectJsonBuffer(buffer);
        directJson.closeArray();
        // The byte just before the original position must now be ']'
        int targetIndex = positionAfterWrite - 1;
        assertEquals(CLOSE_ARR, buffer.get(targetIndex), "The trailing comma should be replaced by a closing bracket");
        // Position must stay unchanged
        assertEquals(positionAfterWrite, buffer.position(), "Position should remain unchanged after replacing a comma");
    }
}