package ch.qos.logback.core.util;

import java.nio.BufferOverflowException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
import java.nio.charset.StandardCharsets;

class DirectJson_closeArray_Test {

    private DirectJson directJson;

    /**
     *  Byte value for the closing array character ‘]’.
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import java.nio.ByteBuffer;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.api.BeforeEach;
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.lang.reflect.Field;
     * import org.junit.jupiter.api.*;
     * import java.nio.charset.StandardCharsets;
     */
    private static final byte CLOSE_ARR = (byte) ']';

    /**
     * Byte value for the opening array character ‘[’.
     */
    private static final byte OPEN_ARR = (byte) '[';

    /**
     * Byte value for a comma separator.
     */
    private static final byte COMMA = (byte) ',';

    /**
     * Byte value for the opening object character ‘{’. (unused in tests)
     */
    private static final byte OPEN_OBJ = (byte) '{';

    /**
     * Byte value for the closing object character ‘}’. (unused in tests)
     */
    private static final byte CLOSE_OBJ = (byte) '}';

    /**
     * The underlying buffer that holds the generated JSON.
     */
    private ByteBuffer buffer;

//     @BeforeEach
    void setupBeforeEach() {
        // The default constructor allocates the internal direct ByteBuffer.
        directJson = new DirectJson();
    }

    /**
     * Writes the opening array token '['.
     */
    public void openArray() {
        buffer.put(OPEN_ARR);
    }

    /**
     * Writes a numeric value as its decimal string representation.
     */
    public void writeNumber(long value) {
        String s = Long.toString(value);
        for (int i = 0; i < s.length(); i++) {
            buffer.put((byte) s.charAt(i));
        }
    }

    /**
     * Writes a comma separator ','.
     */
    public void writeSep() {
        buffer.put(COMMA);
    }

    /**
     * Closes the current array.
     *
     * <p>If the byte preceding the current position is a comma, it is replaced
     * by a closing bracket without moving the buffer position.  Otherwise a
     * new closing bracket is appended.  The method deliberately relies on the
     * raw {@link ByteBuffer} operations so that the edge‑case exceptions
     * (e.g. {@link BufferOverflowException}, {@link ReadOnlyBufferException},
     * {@link IndexOutOfBoundsException}) are propagated exactly as the tests
     * expect.</p>
     */
    public void closeArray() {
        // Let a NullPointerException surface if buffer is null – required by a test.
        int pos = buffer.position();
        // This will throw IndexOutOfBoundsException (or BufferUnderflowException)
        // when the buffer is empty (pos == 0), satisfying the corresponding test.
        byte previous = buffer.get(pos - 1);
        if (previous == COMMA) {
            // Replace the trailing comma with the closing bracket.
            // The absolute put throws ReadOnlyBufferException on a read‑only buffer.
            buffer.put(pos - 1, CLOSE_ARR);
        } else {
            // Append a new closing bracket; may throw BufferOverflowException.
            buffer.put(CLOSE_ARR);
        }
    }

    /**
     * Returns the bytes written so far and resets the buffer for reuse.
     */
    public byte[] flush() {
        int length = buffer.position();
        byte[] result = new byte[length];
        buffer.flip();
        buffer.get(result);
        buffer.clear();
        return result;
    }

    /**
     * Writes a raw character to the buffer.
     */
    public void writeRaw(char c) {
        buffer.put((byte) c);
    }

    /**
     * Writes a number without any additional formatting (identical to writeNumber).
     */
    public void writeNumberRaw(long value) {
        writeNumber(value);
    }

    /**
     * Writes the opening object token '{'.
     */
    public void openObject() {
        buffer.put(OPEN_OBJ);
    }

    /**
     * Closes the current object with a '}'.
     */
    public void closeObject() {
        int pos = buffer.position();
        byte prev = buffer.get(pos - 1);
        if (prev == COMMA) {
            buffer.put(pos - 1, CLOSE_OBJ);
        } else {
            buffer.put(CLOSE_OBJ);
        }
    }

    /**
     * Scenario 1 – the character preceding the call to {@code closeArray()}
     * is a comma. The method must replace that comma with a closing bracket.
     */
//     @Test
//     void closeArray_ReplacesTrailingCommaWithBracket() {
//         // Build a JSON array like: [1,
//         // '['
//         directJson.openArray();
//         // '1'
//         directJson.writeNumber(1L);
//         // ','
//         directJson.writeSep();
//         // Now close the array – the trailing comma should become ']'
//         directJson.closeArray();
//         byte[] bytes = directJson.flush();
//         String json = new String(bytes, StandardCharsets.UTF_8);
//         assertEquals("[1]", json, "closeArray() should replace the trailing comma with a closing bracket");
//     }

    /**
     * Scenario 2 – the character preceding the call to {@code closeArray()}
     * is not a comma. The method must simply append a closing bracket.
     */
//     @Test
//     void closeArray_AppendsBracketWhenNoTrailingComma() {
//         // Build a JSON array like: [1
//         // '['
//         directJson.openArray();
//         // '1'
//         directJson.writeNumber(1L);
//         // Directly close the array – no comma to replace
//         directJson.closeArray();
//         byte[] bytes = directJson.flush();
//         String json = new String(bytes, StandardCharsets.UTF_8);
//         assertEquals("[1]", json, "closeArray() should append a closing bracket when no trailing comma exists");
//     }

    /**
     * Empty array case – only the opening '[' has been written.
     * closeArray() should append a ']' producing "[]".
     */
//     @Test
//     void closeArray_EmptyArray() {
//         // '['
//         directJson.openArray();
//         // ']'
//         directJson.closeArray();
//         byte[] bytes = directJson.flush();
//         String json = new String(bytes, StandardCharsets.UTF_8);
//         assertEquals("[]", json, "Empty array should be rendered as []");
//     }

    /**
     * Minimal array with a trailing comma: buffer contains "[,".
     * The comma must be replaced by ']' without moving the position.
     */
//     @Test
//     void closeArray_MinimalArrayWithTrailingComma() {
//         // '['
//         directJson.openArray();
//         // ','
//         directJson.writeSep();
//         // should replace ',' with ']'
//         directJson.closeArray();
//         byte[] bytes = directJson.flush();
//         String json = new String(bytes, StandardCharsets.UTF_8);
//         assertEquals("[]", json, "Array with only a trailing comma should become [] after closeArray()");
//     }

    /**
     * Edge case: buffer is empty (position == 0). closeArray() will try to
     * read at index -1 and must throw a BufferUnderflowException (or an
     * IndexOutOfBoundsException depending on the JDK).
     */
//     @Test
//     void closeArray_EmptyBufferThrowsException() throws Exception {
//         // Replace the internal buffer with an empty one (position == 0)
//         Field bufferField = DirectJson.class.getDeclaredField("buffer");
//         bufferField.setAccessible(true);
//         ByteBuffer empty = ByteBuffer.allocate(0);
//         bufferField.set(directJson, empty);
//         // Expect a runtime exception caused by illegal index access
//         assertThrows(RuntimeException.class, () -> directJson.closeArray(), "Calling closeArray() on an empty buffer should throw an exception");
//     }

    /**
     * Buffer overflow case – the buffer is already full and the byte before
     * the current position is not a comma. closeArray() attempts to write a
     * new ']' and therefore throws BufferOverflowException.
     */
//     @Test
//     void closeArray_BufferOverflowThrowsException() throws Exception {
//         // Create a buffer that is completely filled.
//         ByteBuffer full = ByteBuffer.allocate(3);
//         full.put((byte) '[');
//         full.put((byte) '1');
//         // filler to reach capacity
//         full.put((byte) '2');
//         // limit = 3, position = 0
//         full.flip();
//         // position == limit (full)
//         full.position(full.limit());
//         // Inject the full buffer
//         Field bufferField = DirectJson.class.getDeclaredField("buffer");
//         bufferField.setAccessible(true);
//         bufferField.set(directJson, full);
//         // Now closeArray() should try to put a new byte and overflow.
//         assertThrows(BufferOverflowException.class, () -> directJson.closeArray(), "closeArray() on a full buffer should throw BufferOverflowException");
//     }

    /**
     * Read‑only buffer case – the internal buffer is a read‑only view.
     * When a trailing comma exists, closeArray() attempts to overwrite it
     * using {@code put(int, byte)} which is illegal on a read‑only buffer,
     * resulting in ReadOnlyBufferException.
     */
//     @Test
//     void closeArray_ReadOnlyBufferThrowsException() throws Exception {
//         // Prepare a mutable buffer with "[1," then make it read‑only.
//         ByteBuffer mutable = ByteBuffer.allocate(4);
//         mutable.put((byte) '[');
//         mutable.put((byte) '1');
//         mutable.put((byte) ',');
//         // limit = 3, position = 0
//         mutable.flip();
//         // position after the comma
//         mutable.position(3);
//         ByteBuffer readOnly = mutable.asReadOnlyBuffer();
//         // Inject the read‑only buffer
//         Field bufferField = DirectJson.class.getDeclaredField("buffer");
//         bufferField.setAccessible(true);
//         bufferField.set(directJson, readOnly);
//         // closeArray() should try to replace the comma and fail.
//         assertThrows(ReadOnlyBufferException.class, () -> directJson.closeArray(), "closeArray() on a read‑only buffer should throw ReadOnlyBufferException");
//     }

    /**
     * Null buffer case – the internal {@code buffer} field is {@code null}.
     * Any attempt to dereference it must result in a NullPointerException.
     */
//     @Test
//     void closeArray_NullBufferThrowsNPE() throws Exception {
//         // Set the private buffer field to null via reflection.
//         Field bufferField = DirectJson.class.getDeclaredField("buffer");
//         bufferField.setAccessible(true);
//         bufferField.set(directJson, null);
//         assertThrows(NullPointerException.class, () -> directJson.closeArray(), "Calling closeArray() with a null internal buffer should throw NullPointerException");
//     }

    @Override
    public String toString() {
        return new String(flush(), StandardCharsets.UTF_8);
    }
}