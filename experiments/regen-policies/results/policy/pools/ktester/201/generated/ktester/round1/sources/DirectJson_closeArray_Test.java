package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.*;

@ExtendWith(MockitoExtension.class)
class DirectJson_closeArray_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh DirectJson instance.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        directJson = null;
    }

    /**
     * Helper that injects a {@link ByteBuffer} into the {@code DirectJson}
     * instance using reflection.
     */
    private void setInternalBuffer(ByteBuffer buffer) throws Exception {
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        f.set(directJson, buffer);
    }

    /**
     * Helper that retrieves the current position of the internal buffer.
     */
    private int getBufferPosition() throws Exception {
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        ByteBuffer buf = (ByteBuffer) f.get(directJson);
        return buf.position();
    }

    /**
     * When the buffer ends with a comma, {@code closeArray()} must replace
     * that comma with a closing bracket.
     */
    @Test
    void closeArray_ReplacesTrailingCommaWithBracket() {
        // GIVEN – an open array with a trailing comma
        // writes '['
        directJson.openArray();
        // writes ',' after the '['
        directJson.writeRaw(new byte[] { ',' });
        // WHEN – closeArray is invoked
        directJson.closeArray();
        // THEN – the comma should be replaced by ']'
        byte[] result = directJson.flush();
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("[]", json, "The trailing comma should be replaced by a closing bracket");
    }

    /**
     * When the buffer does **not** end with a comma, {@code closeArray()}
     * must simply append a closing bracket.
     */
    @Test
    void closeArray_AppendsBracketWhenNoTrailingComma() {
        // GIVEN – an empty array (only the opening bracket)
        // writes '['
        directJson.openArray();
        // WHEN – closeArray is invoked
        directJson.closeArray();
        // THEN – a closing bracket should be appended, producing "[]"
        byte[] result = directJson.flush();
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("[]", json, "A closing bracket should be appended when no trailing comma exists");
    }

    /**
     * Scenario: the byte immediately before the current position is a comma.
     * Expected behaviour: the comma is replaced by a closing bracket without
     * moving the buffer position.
     */
    @Test
    void closeArray_previousCharIsComma_replacesWithBracket() throws Exception {
        // GIVEN – buffer contains "[1," and position is 3 (right after the comma)
        byte[] initial = "[1,".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(10);
        buf.put(initial);
        // set the position as described
        buf.position(3);
        setInternalBuffer(buf);
        // WHEN
        directJson.closeArray();
        // THEN – the comma at index 2 should be replaced by ']'
        byte[] result = directJson.flush();
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("[1]", json, "Comma should be replaced by a closing bracket");
        // AND – position must stay unchanged (still 3)
        assertEquals(3, getBufferPosition(), "Buffer position must remain unchanged when a comma is replaced");
    }

    /**
     * Scenario: the previous character is not a comma.
     * Expected behaviour: a closing bracket is appended and the position advances.
     */
    @Test
    void closeArray_previousCharNotComma_appendsBracket() throws Exception {
        // GIVEN – buffer contains "[1" and position is 2 (right after '1')
        byte[] initial = "[1".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(10);
        buf.put(initial);
        buf.position(2);
        setInternalBuffer(buf);
        // WHEN
        directJson.closeArray();
        // THEN – a ']' should be appended resulting in "[1]"
        byte[] result = directJson.flush();
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("[1]", json, "A closing bracket should be appended when no trailing comma exists");
        // AND – position should have moved forward by one (now 3)
        assertEquals(3, getBufferPosition(), "Buffer position should advance after appending the closing bracket");
    }

    /**
     * Scenario: the buffer is empty (position == 0).
     * Expected behaviour: accessing target = -1 causes an exception.
     */
    @Test
    void closeArray_emptyBuffer_throwsException() throws Exception {
        // GIVEN – empty buffer with capacity 5 and position 0
        ByteBuffer buf = ByteBuffer.allocate(5);
        buf.position(0);
        setInternalBuffer(buf);
        // WHEN / THEN – invoking closeArray must throw IndexOutOfBoundsException
        assertThrows(IndexOutOfBoundsException.class, () -> directJson.closeArray(), "Calling closeArray on an empty buffer should throw IndexOutOfBoundsException");
    }

    /**
     * Scenario: the internal buffer has never been initialised (null).
     * Expected behaviour: NullPointerException is thrown.
     */
    @Test
    void closeArray_nullBuffer_throwsNPE() throws Exception {
        // GIVEN – explicitly set the internal buffer to null
        setInternalBuffer(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> directJson.closeArray(), "Calling closeArray when internal buffer is null should throw NullPointerException");
    }

    /**
     * Scenario: the buffer is at its limit (no remaining space).
     * Expected behaviour: BufferOverflowException is thrown when trying to append ']'.
     */
    @Test
    void closeArray_bufferOverflow_throwsException() throws Exception {
        // GIVEN – buffer contains "[1,2,3" (6 bytes) and position == limit (6)
        byte[] initial = "[1,2,3".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(initial.length);
        buf.put(initial);
        // position is already at limit after put
        assertEquals(buf.limit(), buf.position(), "Pre‑condition: position should equal limit");
        setInternalBuffer(buf);
        // WHEN / THEN
        assertThrows(BufferOverflowException.class, () -> directJson.closeArray(), "Calling closeArray on a full buffer should throw BufferOverflowException");
    }

    /**
     * Scenario: the underlying buffer is read‑only.
     * Expected behaviour: ReadOnlyBufferException is thrown when trying to write.
     */
    @Test
    void closeArray_readOnlyBuffer_throwsException() throws Exception {
        // GIVEN – buffer with "[1", position 2, then made read‑only
        byte[] initial = "[1".getBytes(StandardCharsets.UTF_8);
        ByteBuffer mutable = ByteBuffer.allocate(10);
        mutable.put(initial);
        mutable.position(2);
        // creates a read‑only view
        ByteBuffer readOnly = mutable.asReadOnlyBuffer();
        setInternalBuffer(readOnly);
        // WHEN / THEN
        assertThrows(ReadOnlyBufferException.class, () -> directJson.closeArray(), "Calling closeArray on a read‑only buffer should throw ReadOnlyBufferException");
    }
}
