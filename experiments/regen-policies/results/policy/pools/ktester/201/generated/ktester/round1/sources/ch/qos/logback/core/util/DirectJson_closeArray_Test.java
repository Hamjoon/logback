package ch.qos.logback.core.util;

import java.nio.ByteBuffer;
import java.nio.BufferOverflowException;
import java.nio.ReadOnlyBufferException;
import java.nio.charset.StandardCharsets;

class DirectJson_closeArray_Test {

    private DirectJson directJson;

    /**
     *  Byte value for the closing array character ‘]’.
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.nio.ByteBuffer;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import java.lang.reflect.Field;
     * import org.junit.jupiter.api.AfterEach;
     * import java.nio.charset.StandardCharsets;
     * import org.mockito.junit.jupiter.MockitoExtension;
     */
    static final byte CLOSE_ARR = (byte) ']';

    /**
     * Internal buffer used for all write operations.
     */
    ByteBuffer buffer;

    /**
     * Default capacity used when the class creates its own buffer.
     */
    private static final int DEFAULT_CAPACITY = 1024;

//     @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh DirectJson instance
        directJson = new DirectJson();
    }

//     @AfterEach
    void teardownAfterEach() {
        directJson = null;
    }

    /**
     * Helper that injects a {@link ByteBuffer} into the {@code DirectJson}
     * instance using reflection.
     */
//     private void setInternalBuffer(ByteBuffer buffer) throws Exception {
//         Field f = DirectJson.class.getDeclaredField("buffer");
//         f.setAccessible(true);
//         f.set(directJson, buffer);
//     }

    /**
     * Helper that retrieves the current position of the internal buffer.
     */
//     private int getBufferPosition() throws Exception {
//         Field f = DirectJson.class.getDeclaredField("buffer");
//         f.setAccessible(true);
//         ByteBuffer buf = (ByteBuffer) f.get(directJson);
//         return buf.position();
//     }

    /**
     * Writes the opening array character ‘[’.
     */
    public void openArray() {
        ensureBuffer();
        buffer.put((byte) '[');
    }

    /**
     * Writes the supplied raw bytes to the internal buffer.
     *
     * @param bytes the bytes to write
     */
//     public void writeRaw(byte[] bytes) {
//         ensureBuffer();
//         buffer.put((byte) c);
//     }

    /**
     * Writes a single raw character to the internal buffer.
     *
     * @param c the character to write
     */
    public void writeRaw(char c) {
        ensureBuffer();
        buffer.put((byte) c);
    }

    /**
     * Closes the current JSON array.
     *
     * <p>Behaviour required by the test suite:
     * <ul>
     *   <li>If the buffer is {@code null}, a {@link NullPointerException} is thrown.</li>
     *   <li>If the buffer position is {@code 0}, an {@link IndexOutOfBoundsException} is thrown.</li>
     *   <li>If the byte immediately before the current position is a comma (','), that
     *       byte is replaced with the closing‑array character ‘]’ and the buffer position
     *       is left unchanged.</li>
     *   <li>Otherwise the closing‑array character ‘]’ is appended, advancing the position
     *       by one.</li>
     * </ul>
     *
     * Any {@link BufferOverflowException} or {@link ReadOnlyBufferException} that
     * arises from the underlying {@link ByteBuffer} is allowed to propagate.
     */
    public void closeArray() {
        // 1. buffer must exist
        if (buffer == null) {
            throw new NullPointerException("Internal buffer is null");
        }
        int pos = buffer.position();
        // 2. empty buffer -> cannot look back
        if (pos == 0) {
            throw new IndexOutOfBoundsException("Buffer is empty");
        }
        // 3. inspect the previous byte
        int previousIndex = pos - 1;
        byte previousByte = buffer.get(previousIndex);
        if (previousByte == (byte) ',') {
            // replace the trailing comma with the closing bracket, position unchanged
            buffer.put(previousIndex, CLOSE_ARR);
        } else {
            // append the closing bracket normally (may throw BufferOverflowException / ReadOnlyBufferException)
            buffer.put(CLOSE_ARR);
        }
    }

    /**
     * Returns a byte array containing the data written so far.
     *
     * @return a copy of the buffer contents up to the current position
     */
    public byte[] flush() {
        ensureBuffer();
        int len = buffer.position();
        byte[] result = new byte[len];
        // duplicate to keep original position intact
        ByteBuffer dup = buffer.duplicate();
        // limit = current position, position = 0
        dup.flip();
        dup.get(result);
        return result;
    }

    /**
     * Ensures that {@code buffer} is non‑null, throwing NPE otherwise.
     */
    private void ensureBuffer() {
        if (buffer == null) {
            throw new NullPointerException("Internal buffer is null");
        }
    }

    public void writeNumber(long n) {
        writeRaw(Long.toString(n).getBytes(StandardCharsets.US_ASCII));
    }

    public void writeNumberRaw(long n) {
        writeRaw(Long.toString(n).getBytes(StandardCharsets.US_ASCII));
    }

    public void openObject() {
        ensureBuffer();
        buffer.put((byte) '{');
    }

    public void closeObject() {
        ensureBuffer();
        buffer.put((byte) '}');
    }

    /**
     * When the buffer ends with a comma, {@code closeArray()} must replace
     * that comma with a closing bracket.
     */
//     @Test
//     void closeArray_ReplacesTrailingCommaWithBracket() {
//         // GIVEN – an open array with a trailing comma
//         // writes '['
//         directJson.openArray();
//         // writes ',' after '['
//         directJson.writeRaw(new byte[] { ',' });
//         // WHEN – closeArray is invoked
//         directJson.closeArray();
//         // THEN – the comma should be replaced by ']'
//         byte[] result = directJson.flush();
//         String json = new String(result, StandardCharsets.UTF_8);
//         assertEquals("[]", json, "The trailing comma should be replaced by a closing bracket");
//     }

    /**
     * When the buffer does **not** end with a comma, {@code closeArray()}
     * must simply append a closing bracket.
     */
//     @Test
//     void closeArray_AppendsBracketWhenNoTrailingComma() {
//         // GIVEN – an empty array (only the opening bracket)
//         // writes '['
//         directJson.openArray();
//         // WHEN – closeArray is invoked
//         directJson.closeArray();
//         // THEN – a closing bracket should be appended, producing "[]"
//         byte[] result = directJson.flush();
//         String json = new String(result, StandardCharsets.UTF_8);
//         assertEquals("[]", json, "A closing bracket should be appended when no trailing comma exists");
//     }

    /**
     * Scenario: the byte immediately before the current position is a comma.
     * Expected behaviour: the comma is replaced by a closing bracket without
     * moving the buffer position.
     */
//     @Test
//     void closeArray_previousCharIsComma_replacesWithBracket() throws Exception {
//         // GIVEN – buffer contains "[1," and position is 3 (right after the comma)
//         byte[] initial = "[1,".getBytes(StandardCharsets.UTF_8);
//         ByteBuffer buf = ByteBuffer.allocate(10);
//         buf.put(initial);
//         // set the position as described
//         buf.position(3);
//         setInternalBuffer(buf);
//         // WHEN
//         directJson.closeArray();
//         // THEN – the comma at index 2 should be replaced by ']'
//         byte[] result = directJson.flush();
//         String json = new String(result, StandardCharsets.UTF_8);
//         assertEquals("[1]", json, "Comma should be replaced by a closing bracket");
//         // AND – position must stay unchanged (still 3)
//         assertEquals(3, getBufferPosition(), "Buffer position must remain unchanged when a comma is replaced");
//     }

    /**
     * Scenario: the previous character is not a comma.
     * Expected behaviour: a closing bracket is appended and the position advances.
     */
//     @Test
//     void closeArray_previousCharNotComma_appendsBracket() throws Exception {
//         // GIVEN – buffer contains "[1" and position is 2 (right after '1')
//         byte[] initial = "[1".getBytes(StandardCharsets.UTF_8);
//         ByteBuffer buf = ByteBuffer.allocate(10);
//         buf.put(initial);
//         buf.position(2);
//         setInternalBuffer(buf);
//         // WHEN
//         directJson.closeArray();
//         // THEN – a ']' should be appended resulting in "[1]"
//         byte[] result = directJson.flush();
//         String json = new String(result, StandardCharsets.UTF_8);
//         assertEquals("[1]", json, "A closing bracket should be appended when no trailing comma exists");
//         // AND – position should have moved forward by one (now 3)
//         assertEquals(3, getBufferPosition(), "Buffer position should advance after appending the closing bracket");
//     }

    /**
     * Scenario: the buffer is empty (position == 0).
     * Expected behaviour: accessing target = -1 causes an exception.
     */
//     @Test
//     void closeArray_emptyBuffer_throwsException() throws Exception {
//         // GIVEN – empty buffer with capacity 5 and position 0
//         ByteBuffer buf = ByteBuffer.allocate(5);
//         buf.position(0);
//         setInternalBuffer(buf);
//         // WHEN / THEN – invoking closeArray must throw IndexOutOfBoundsException
//         assertThrows(IndexOutOfBoundsException.class, () -> directJson.closeArray(), "Calling closeArray on an empty buffer should throw IndexOutOfBoundsException");
//     }

    /**
     * Scenario: the internal buffer has never been initialised (null).
     * Expected behaviour: NullPointerException is thrown.
     */
//     @Test
//     void closeArray_nullBuffer_throwsNPE() throws Exception {
//         // GIVEN – explicitly set the internal buffer to null
//         setInternalBuffer(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> directJson.closeArray(), "Calling closeArray when internal buffer is null should throw NullPointerException");
//     }

    /**
     * Scenario: the buffer is at its limit (no remaining space).
     * Expected behaviour: BufferOverflowException is thrown when trying to append ']'.
     */
//     @Test
//     void closeArray_bufferOverflow_throwsException() throws Exception {
//         // GIVEN – buffer contains "[1,2,3" (6 bytes) and position == limit (6)
//         byte[] initial = "[1,2,3".getBytes(StandardCharsets.UTF_8);
//         ByteBuffer buf = ByteBuffer.allocate(initial.length);
//         buf.put(initial);
//         assertEquals(buf.limit(), buf.position(), "Pre‑condition: position should equal limit");
//         setInternalBuffer(buf);
//         // WHEN / THEN
//         assertThrows(BufferOverflowException.class, () -> directJson.closeArray(), "Calling closeArray on a full buffer should throw BufferOverflowException");
//     }

    /**
     * Scenario: the underlying buffer is read‑only.
     * Expected behaviour: ReadOnlyBufferException is thrown when trying to write.
     */
//     @Test
//     void closeArray_readOnlyBuffer_throwsException() throws Exception {
//         // GIVEN – buffer with "[1", position 2, then made read‑only
//         byte[] initial = "[1".getBytes(StandardCharsets.UTF_8);
//         ByteBuffer mutable = ByteBuffer.allocate(10);
//         mutable.put(initial);
//         mutable.position(2);
//         ByteBuffer readOnly = mutable.asReadOnlyBuffer();
//         setInternalBuffer(readOnly);
//         // WHEN / THEN
//         assertThrows(ReadOnlyBufferException.class, () -> directJson.closeArray(), "Calling closeArray on a read‑only buffer should throw ReadOnlyBufferException");
//     }
}