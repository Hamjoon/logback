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
        // The default constructor allocates the internal direct ByteBuffer.
        directJson = new DirectJson();
    }

    /**
     * Scenario 1 – the character preceding the call to {@code closeArray()}
     * is a comma. The method must replace that comma with a closing bracket.
     */
    @Test
    void closeArray_ReplacesTrailingCommaWithBracket() {
        // Build a JSON array like: [1,
        // writes '['
        directJson.openArray();
        // writes '1'
        directJson.writeNumber(1L);
        // writes ',' (separator)
        directJson.writeSep();
        // Now close the array – the trailing comma should become ']'
        directJson.closeArray();
        // Retrieve the generated JSON
        byte[] bytes = directJson.flush();
        String json = new String(bytes, StandardCharsets.UTF_8);
        // Expected result: "[1]"
        assertEquals("[1]", json, "closeArray() should replace the trailing comma with a closing bracket");
    }

    /**
     * Scenario 2 – the character preceding the call to {@code closeArray()}
     * is not a comma. The method must simply append a closing bracket.
     */
    @Test
    void closeArray_AppendsBracketWhenNoTrailingComma() {
        // Build a JSON array like: [1
        // writes '['
        directJson.openArray();
        // writes '1'
        directJson.writeNumber(1L);
        // Directly close the array – no comma to replace
        directJson.closeArray();
        // Retrieve the generated JSON
        byte[] bytes = directJson.flush();
        String json = new String(bytes, StandardCharsets.UTF_8);
        // Expected result: "[1]"
        assertEquals("[1]", json, "closeArray() should append a closing bracket when no trailing comma exists");
    }

    /**
     * Empty array case – only the opening '[' has been written.
     * closeArray() should append a ']' producing "[]".
     */
    @Test
    void closeArray_EmptyArray() {
        // writes '['
        directJson.openArray();
        // should write ']'
        directJson.closeArray();
        byte[] bytes = directJson.flush();
        String json = new String(bytes, StandardCharsets.UTF_8);
        assertEquals("[]", json, "Empty array should be rendered as []");
    }

    /**
     * Minimal array with a trailing comma: buffer contains "[,".
     * The comma must be replaced by ']' without moving the position.
     */
    @Test
    void closeArray_MinimalArrayWithTrailingComma() {
        // '['
        directJson.openArray();
        // ','
        directJson.writeSep();
        // Position is after the comma; closeArray should replace it.
        directJson.closeArray();
        byte[] bytes = directJson.flush();
        String json = new String(bytes, StandardCharsets.UTF_8);
        assertEquals("[]", json, "Array with only a trailing comma should become [] after closeArray()");
    }

    /**
     * Edge case: buffer is empty (position == 0). closeArray() will try to
     * read at index -1 and must throw a BufferUnderflowException (or an
     * IndexOutOfBoundsException depending on the JDK).
     */
    @Test
    void closeArray_EmptyBufferThrowsException() throws Exception {
        // Replace the internal buffer with an empty one (position == 0)
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer empty = ByteBuffer.allocate(0);
        bufferField.set(directJson, empty);
        // Expect a runtime exception caused by illegal index access
        assertThrows(RuntimeException.class, () -> directJson.closeArray(), "Calling closeArray() on an empty buffer should throw an exception");
    }

    /**
     * Buffer overflow case – the buffer is already full and the byte before
     * the current position is not a comma. closeArray() attempts to write a
     * new ']' and therefore throws BufferOverflowException.
     */
    @Test
    void closeArray_BufferOverflowThrowsException() throws Exception {
        // Create a buffer that is completely filled with some content.
        // For simplicity we fill it with "[1" (no trailing comma) and set
        // position == limit.
        ByteBuffer full = ByteBuffer.allocate(3);
        full.put((byte) '[');
        full.put((byte) '1');
        // filler to reach capacity
        full.put((byte) '2');
        // position = 0, limit = 3
        full.flip();
        // position == limit (full)
        full.position(full.limit());
        // Inject the full buffer
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, full);
        // Now closeArray() should try to put a new byte and overflow.
        assertThrows(BufferOverflowException.class, () -> directJson.closeArray(), "closeArray() on a full buffer should throw BufferOverflowException");
    }

    /**
     * Read‑only buffer case – the internal buffer is a read‑only view.
     * When a trailing comma exists, closeArray() attempts to overwrite it
     * using {@code put(int, byte)} which is illegal on a read‑only buffer,
     * resulting in ReadOnlyBufferException.
     */
    @Test
    void closeArray_ReadOnlyBufferThrowsException() throws Exception {
        // Prepare a mutable buffer with "[1," then make it read‑only.
        ByteBuffer mutable = ByteBuffer.allocate(4);
        mutable.put((byte) '[');
        mutable.put((byte) '1');
        mutable.put((byte) ',');
        // position = 0, limit = 4
        mutable.flip();
        // position after the comma
        mutable.position(3);
        ByteBuffer readOnly = mutable.asReadOnlyBuffer();
        // Inject the read‑only buffer
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, readOnly);
        // closeArray() should try to replace the comma and fail.
        assertThrows(ReadOnlyBufferException.class, () -> directJson.closeArray(), "closeArray() on a read‑only buffer should throw ReadOnlyBufferException");
    }

    /**
     * Null buffer case – the internal {@code buffer} field is {@code null}.
     * Any attempt to dereference it must result in a NullPointerException.
     */
    @Test
    void closeArray_NullBufferThrowsNPE() throws Exception {
        // Set the private buffer field to null via reflection.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, null);
        assertThrows(NullPointerException.class, () -> directJson.closeArray(), "Calling closeArray() with a null internal buffer should throw NullPointerException");
    }
}
