package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.util.stream.Stream;

class DirectJson_closeObject_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        directJson = new DirectJson();
    }

    /**
     * Sets the private {@code buffer} field of a {@link DirectJson} instance.
     *
     * @param instance the DirectJson object whose buffer should be replaced
     * @param buffer   the ByteBuffer to inject (may be {@code null})
     */
    private static void injectBuffer(DirectJson instance, ByteBuffer buffer) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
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
     * When the buffer ends with a comma, {@code closeObject()} must replace that
     * comma with the closing brace ('}').
     */
    @Test
    void closeObject_replacesTrailingComma() {
        // GIVEN – a JSON fragment that ends with a comma
        // buffer now ends with ','
        directJson.writeRaw("{\"key\":\"value\",");
        // WHEN – closeObject is invoked
        directJson.closeObject();
        // THEN – the trailing comma is replaced by '}'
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
        // GIVEN – a JSON fragment that does not end with a comma
        // buffer ends with 'e'
        directJson.writeRaw("{\"key\":\"value\"");
        // WHEN – closeObject is invoked
        directJson.closeObject();
        // THEN – a '}' is appended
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
        // Prepare a buffer that contains: {"key":,}
        // Position is set just after the comma (index 7, before the '}')
        ByteBuffer buf = ByteBuffer.allocate(10);
        buf.put("{\"key\":,}".getBytes(StandardCharsets.UTF_8));
        // After writing the whole string, position == length (9). Move back to after comma.
        // index after ',' (0‑based)
        buf.position(8);
        injectBuffer(directJson, buf);
        // Act
        directJson.closeObject();
        // Verify that the comma was replaced with '}'
        String result = bufferContent(directJson);
        assertEquals("{\"key\":}", result);
        // Length must stay unchanged (9 characters)
        assertEquals(9, result.length());
    }

    /**
     * Group: closeObject – previous character is a comma.
     * No preceding comma → a '}' is appended, increasing the length by one.
     */
    @Test
    void closeObject_appendsBraceWhenNoComma() {
        // Prepare a buffer that contains: {"key":true}
        // Position is set after the final 'e' (no comma before cursor)
        ByteBuffer buf = ByteBuffer.allocate(20);
        buf.put("{\"key\":true}".getBytes(StandardCharsets.UTF_8));
        // position = 13
        buf.position("{\"key\":true}".length());
        injectBuffer(directJson, buf);
        // Act
        directJson.closeObject();
        // Verify that a '}' was appended
        String result = bufferContent(directJson);
        assertEquals("{\"key\":true}", result);
        // Length increased by 1 (original 13 → 14)
        assertEquals(14, result.length());
    }

    /**
     * Group: closeObject – buffer position is zero (no previous character).
     * Expect an {@link IndexOutOfBoundsException} because the method tries to
     * read {@code buffer.get(-1)}.
     */
    @Test
    void closeObject_throwsWhenPositionZero() {
        // position = 0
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
        // Buffer contains: {"key": }  (space before cursor)
        ByteBuffer buf = ByteBuffer.allocate(15);
        buf.put("{\"key\": }".getBytes(StandardCharsets.UTF_8));
        // Position after the space (index of space + 1)
        // after space, before '}'
        buf.position("{\"key\": ".length());
        injectBuffer(directJson, buf);
        // Act
        directJson.closeObject();
        // Expected JSON: {"key": }   (space followed by '}')
        String result = bufferContent(directJson);
        assertEquals("{\"key\": }", result);
        // Length increased by 1 because we appended '}'
        assertEquals("{\"key\": }".length(), result.length());
    }

    /**
     * Group: closeObject – buffer full, else branch triggers overflow.
     * The buffer's position equals its limit; writing a new byte must throw
     * {@link BufferOverflowException}.
     */
    @Test
    void closeObject_throwsWhenBufferFull() {
        // Allocate a tiny buffer, fill it completely, and ensure the last byte is not a comma.
        ByteBuffer full = ByteBuffer.allocate(5);
        // position == limit == 5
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
        // Position after the first comma (index of that comma + 1)
        // should be after "\"a\":"
        int firstCommaIdx = initial.indexOf(',');
        buf.position(firstCommaIdx + 1);
        injectBuffer(directJson, buf);
        // Act
        directJson.closeObject();
        // Expected string: {"a":}"b":}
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
