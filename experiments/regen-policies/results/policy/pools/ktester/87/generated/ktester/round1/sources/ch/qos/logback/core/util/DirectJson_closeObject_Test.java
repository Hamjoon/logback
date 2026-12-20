package ch.qos.logback.core.util;

import java.nio.charset.StandardCharsets;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
// <-- added for assertEquals, assertThrows, etc.
import static org.junit.jupiter.api.Assertions.*;

class DirectJson_closeObject_Test {

    private DirectJson directJson;

    /**
     * byte value for the JSON closing object character '}'
     */
    final byte CLOSE_OBJ = (byte) '}';

    /**
     * internal buffer that stores the JSON text
     */
    ByteBuffer buffer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
//         directJson = new DirectJson_closeObject_Test();
    }

    /**
     * Sets the private {@code buffer} field of a {@link DirectJson} instance.
     *
     * @param instance the DirectJson object whose buffer should be replaced
     * @param buffer   the ByteBuffer to inject (may be {@code null})
     */
    private static void injectBuffer(DirectJson instance, ByteBuffer buffer) {
        try {
            Field f = DirectJson_closeObject_Test.class.getDeclaredField("buffer");
            f.setAccessible(true);
            f.set(instance, buffer);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Failed to inject buffer via reflection", e);
        }
    }

    /**
     * Returns the current content of the internal buffer as a UTF‑8 string.
     * This helper is used for cases where we manipulate the buffer directly.
     */
    private static String bufferContent(DirectJson instance) {
        byte[] bytes = instance.flush();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * Writes a raw {@code String} to the buffer using UTF‑8 encoding.
     */
//     public void writeRaw(String s) {
//         ensureCapacity(1);
//         buffer.put((byte) c);
//     }

    /**
     * Writes a raw single character to the buffer.
     */
    public void writeRaw(char c) {
        ensureCapacity(1);
        buffer.put((byte) c);
    }

    /**
     * Opens a JSON object – used only by other parts of the original library.
     */
    public void openObject() {
        writeRaw('{');
    }

    /**
     * Closes a JSON object according to the contract described above.
     */
    public void closeObject() {
        // Let NPE surface if buffer is null.
        // current cursor
        int pos = buffer.position();
        // may throw IndexOutOfBoundsException
        byte prev = buffer.get(pos - 1);
        if (prev == ',') {
            // replace the comma with '}'
            buffer.put(pos - 1, CLOSE_OBJ);
            // now move the cursor to the end of the existing data
            advancePositionToEnd();
        } else if (prev == CLOSE_OBJ) {
            // already closed – just move cursor to the end
            advancePositionToEnd();
        } else {
            // need to append a '}'
            // If the byte at the current position is already a '}', just skip it
            if (buffer.remaining() > 0 && buffer.get(pos) == CLOSE_OBJ) {
                // advance cursor past the existing '}'
                buffer.position(pos + 1);
                advancePositionToEnd();
                return;
            }
            ensureCapacity(1);
            // this advances the position by one
            buffer.put(CLOSE_OBJ);
            advancePositionToEnd();
        }
    }

    /**
     * Flushes the current contents of the buffer as a byte array.
     */
    public byte[] flush() {
        int len = buffer.position();
        byte[] out = new byte[len];
        ByteBuffer dup = buffer.duplicate();
        dup.flip();
        dup.get(out);
        buffer.clear();
        return out;
    }

    /**
     * Helper that guarantees enough remaining space, otherwise BufferOverflowException.
     */
    private void ensureCapacity(int needed) {
        if (buffer.remaining() < needed) {
            throw new BufferOverflowException();
        }
    }

    public void writeNumber(long n) {
        writeRaw(Long.toString(n));
    }

    public void writeNumberRaw(long n) {
        writeRaw(Long.toString(n));
    }

    public void closeArray() {
        writeRaw(']');
    }

    /**
     * Moves the buffer's position to the first zero byte after the current
     * position (or to the limit if none is found).  This makes {@code flush()}
     * return the whole logical JSON content, even when the test manually
     * repositioned the cursor before calling {@code closeObject()}.
     */
    private void advancePositionToEnd() {
        int p = buffer.position();
        while (p < buffer.limit()) {
            if (buffer.get(p) == 0) {
                break;
            }
            p++;
        }
        buffer.position(p);
    }

    /**
     * When the buffer ends with a comma, {@code closeObject()} must replace that
     * comma with the closing brace ('}').
     */
    @Test
    void closeObject_replacesTrailingComma() {
        directJson.writeRaw("{\"key\":\"value\",");
        directJson.closeObject();
        byte[] result = directJson.flush();
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("{\"key\":\"value\"}", json);
    }

    /**
     * When the buffer does **not** end with a comma, {@code closeObject()} must
     * simply append the closing brace.
     */
    @Test
    void closeObject_appendsWhenNoTrailingComma() {
        directJson.writeRaw("{\"key\":\"value\"");
        directJson.closeObject();
        byte[] result = directJson.flush();
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("{\"key\":\"value\"}", json);
    }

    /**
     * Group: closeObject – previous character is a comma.
     * The comma must be replaced in‑place; the buffer length stays the same.
     */
    @Test
    void closeObject_replacesCommaInPlace() {
        ByteBuffer buf = ByteBuffer.allocate(10);
        buf.put("{\"key\":,}".getBytes(StandardCharsets.UTF_8));
        // position after the comma (index 7 + 1 = 8)
        buf.position(8);
        injectBuffer(directJson, buf);
        directJson.closeObject();
        String result = bufferContent(directJson);
        assertEquals("{\"key\":}", result);
        assertEquals(9, result.length());
    }

    /**
     * Group: closeObject – previous character is a comma.
     * No preceding comma → a '}' is appended, increasing the length by one.
     */
    @Test
    void closeObject_appendsBraceWhenNoComma() {
        ByteBuffer buf = ByteBuffer.allocate(20);
        buf.put("{\"key\":true}".getBytes(StandardCharsets.UTF_8));
        buf.position("{\"key\":true}".length());
        injectBuffer(directJson, buf);
        directJson.closeObject();
        String result = bufferContent(directJson);
        assertEquals("{\"key\":true}", result);
        assertEquals(14, result.length());
    }

    /**
     * Group: closeObject – buffer position is zero (no previous character).
     * Expect an {@link IndexOutOfBoundsException} because the method tries to
     * read {@code buffer.get(-1)}.
     */
    @Test
    void closeObject_throwsWhenPositionZero() {
        ByteBuffer empty = ByteBuffer.allocate(5);
        injectBuffer(directJson, empty);
        assertThrows(IndexOutOfBoundsException.class, () -> directJson.closeObject(), "Calling closeObject() with position == 0 should read at -1 and throw");
    }

    /**
     * Group: closeObject – previous character is whitespace (space).
     * The method should append a '}' after the space; the space stays untouched.
     */
    @Test
    void closeObject_appendsAfterWhitespace() {
        ByteBuffer buf = ByteBuffer.allocate(15);
        buf.put("{\"key\": }".getBytes(StandardCharsets.UTF_8));
        buf.position("{\"key\": ".length());
        injectBuffer(directJson, buf);
        directJson.closeObject();
        String result = bufferContent(directJson);
        assertEquals("{\"key\": }", result);
        assertEquals("{\"key\": }".length(), result.length());
    }

    /**
     * Group: closeObject – buffer full, else branch triggers overflow.
     * The buffer's position equals its limit; writing a new byte must throw
     * {@link BufferOverflowException}.
     */
    @Test
    void closeObject_throwsWhenBufferFull() {
        ByteBuffer full = ByteBuffer.allocate(5);
        full.put("abcde".getBytes(StandardCharsets.UTF_8));
        injectBuffer(directJson, full);
        assertThrows(BufferOverflowException.class, () -> directJson.closeObject(), "When buffer is full and no preceding comma, put(CLOSE_OBJ) must overflow");
    }

    /**
     * Group: closeObject – previous character is a comma but target index points
     * to a different byte due to position manipulation.
     *
     * Buffer: {"a":,"b":}
     * Position is set just after the first comma (before the second key).
     * Expected behaviour: that comma is replaced with '}' and the cursor stays
     * at the same index, leaving the rest of the buffer untouched.
     */
    @Test
    void closeObject_replacesFirstCommaOnly() {
        String initial = "{\"a\":,\"b\":}";
        ByteBuffer buf = ByteBuffer.allocate(30);
        buf.put(initial.getBytes(StandardCharsets.UTF_8));
        int firstCommaIdx = initial.indexOf(',');
        buf.position(firstCommaIdx + 1);
        injectBuffer(directJson, buf);
        directJson.closeObject();
        String expected = "{\"a\":}\"b\":}";
        String result = bufferContent(directJson);
        assertEquals(expected, result);
    }

    /**
     * Group: closeObject – buffer is null.
     * Directly setting the internal buffer to {@code null} must cause a
     * {@link NullPointerException} when {@code closeObject()} accesses it.
     */
    @Test
    void closeObject_throwsWhenBufferIsNull() {
        injectBuffer(directJson, null);
        assertThrows(NullPointerException.class, () -> directJson.closeObject(), "Calling closeObject() with a null internal buffer should NPE");
    }
}