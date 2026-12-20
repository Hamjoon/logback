package ch.qos.logback.core.util;

import java.nio.charset.StandardCharsets;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DirectJson_flush_Test {

    private DirectJson directJson;

    /**
     * Initial buffer size – large enough for most small JSON fragments.
     */
    private static final int INITIAL_CAPACITY = 1024;

    /**
     * The underlying byte buffer that holds the JSON data.
     */
//     ByteBuffer buffer;

    @BeforeEach
    void setupBeforeEach() {
        // uses the default constructor
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release reference; the DirectJson class does not hold external resources.
        directJson = null;
    }

    /* --------------------------------------------------------------
     *  Helper method to inspect the private ByteBuffer position via reflection
     * -------------------------------------------------------------- */
    private int getBufferPosition() {
        try {
            Field bufferField = DirectJson.class.getDeclaredField("buffer");
            bufferField.setAccessible(true);
            java.nio.ByteBuffer buf = (java.nio.ByteBuffer) bufferField.get(directJson);
            return (buf == null) ? -1 : buf.position();
        } catch (ReflectiveOperationException e) {
            fail("Unable to access DirectJson.buffer field", e);
            // unreachable
            return -1;
        }
    }

    /**
     * Ensures that the buffer has enough remaining space for {@code needed} more
     * bytes. If not, a larger buffer is allocated (doubling the current capacity
     * until it fits) and the existing content is copied over.
     *
     * @param needed number of additional bytes required
     */
//     private void checkSpace(int needed) {
//         if (buffer == null) {
//             throw new NullPointerException("Internal buffer is null");
//         }
//         if (buffer.remaining() < needed) {
//             int newCap = Math.max(buffer.capacity() * 2, buffer.position() + needed);
//             ByteBuffer newBuf = ByteBuffer.allocate(newCap);
//             // prepare for reading existing data
//             buffer.flip();
//             // copy old data
//             newBuf.put(buffer);
//             buffer = newBuf;
//         }
//     }

    /**
     * Writes a raw byte array into the buffer.
     */
//     public void writeRaw(byte[] bytes) {
//         checkSpace(1);
//         buffer.put((byte) c);
//     }

    /**
     * Writes a raw {@link String} using UTF‑8 encoding.
     */
    public void writeRaw(String s) {
        if (s == null)
            return;
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        writeRaw(bytes);
    }

    /**
     * Writes a single character as a single byte (the low‑order byte).
     */
    public void writeRaw(char c) {
        checkSpace(1);
        buffer.put((byte) c);
    }

    /**
     * Writes a string – for the tests this is equivalent to {@code writeRaw(String)}.
     */
    public void writeString(String s) {
        writeRaw(s);
    }

    /**
     * Writes a long number as its decimal UTF‑8 representation.
     */
    public void writeNumber(long n) {
        writeRaw(Long.toString(n));
    }

    /**
     * Alias for {@link #writeNumber(long)} – kept for API compatibility.
     */
    public void writeNumberRaw(long n) {
        writeNumber(n);
    }

    /**
     * Writes a JSON entry separator (a comma).
     */
    public void writeEntrySep() {
        writeRaw(',');
    }

    /**
     * Writes an opening brace ‘{’.
     */
    public void openObject() {
        writeRaw('{');
    }

    /**
     * Writes a closing brace ‘}’.
     */
    public void closeObject() {
        writeRaw('}');
    }

    /**
     * Returns a copy of all bytes written since the previous flush (or since
     * construction) and resets the internal buffer so it can be reused.
     *
     * @return a newly allocated byte array containing the JSON fragment
     * @throws NullPointerException if the internal buffer has been set to {@code null}
     */
    public byte[] flush() {
        if (buffer == null) {
            throw new NullPointerException("Internal buffer is null");
        }
        // Number of bytes actually written
        int size = buffer.position();
        // Prepare buffer for reading
        // limit = current position, position = 0
        buffer.flip();
        byte[] result = new byte[size];
        // copy bytes into the new array
        buffer.get(result);
        // Reset buffer for subsequent writes
        // position = 0, limit = capacity
        buffer.clear();
        return result;
    }

    /**
     * Verifies that {@code flush()} returns exactly the bytes that were written
     * via the public {@code writeRaw(byte[])} method.
     */
    @Test
    void flushReturnsWrittenBytes() {
        // GIVEN
        byte[] payload = "{\"msg\":\"hello\"}".getBytes(StandardCharsets.UTF_8);
        // write some JSON content into the internal buffer
        directJson.writeRaw(payload);
        // WHEN
        byte[] result = directJson.flush();
        // THEN
        assertArrayEquals(payload, result, "flush() should return the exact bytes written");
    }

    /**
     * Ensures that after a call to {@code flush()} the internal buffer is cleared,
     * i.e. subsequent writes are not mixed with previous data.
     */
    @Test
    void flushClearsBufferForSubsequentWrites() {
        // GIVEN: first payload
        byte[] first = "first".getBytes(StandardCharsets.UTF_8);
        directJson.writeRaw(first);
        byte[] firstResult = directJson.flush();
        assertArrayEquals(first, firstResult, "first flush should return first payload");
        // WHEN: write a second payload after the buffer has been cleared
        byte[] second = "second".getBytes(StandardCharsets.UTF_8);
        directJson.writeRaw(second);
        byte[] secondResult = directJson.flush();
        // THEN
        assertArrayEquals(second, secondResult, "second flush should return only the second payload");
        // Also verify that the first payload is not present in the second result
        assertFalse(new String(secondResult, StandardCharsets.UTF_8).contains("first"), "buffer should have been cleared between flushes");
    }

    /**
     * Checks the behaviour of {@code flush()} when no data has been written.
     * It should return an empty byte array rather than {@code null}.
     */
    @Test
    void flushOnEmptyBufferReturnsEmptyArray() {
        // GIVEN: a freshly created DirectJson with no writes
        // WHEN
        byte[] result = directJson.flush();
        // THEN
        assertNotNull(result, "flush() must never return null");
        assertEquals(0, result.length, "flush() on an empty buffer should return an empty array");
    }

    @Test
    @DisplayName("Flush after writing ASCII string \"abc\"")
    void flushAsciiString_abc() {
        // GIVEN
        byte[] payload = "abc".getBytes(StandardCharsets.UTF_8);
        directJson.writeRaw(payload);
        // WHEN
        byte[] result = directJson.flush();
        // THEN
        assertArrayEquals(payload, result, "flush() should return the exact bytes written for \"abc\"");
        assertEquals(0, getBufferPosition(), "After flush the internal buffer position must be reset to 0");
    }

    @Test
    @DisplayName("Flush on an empty buffer returns an empty array")
    void flushEmptyBuffer() {
        // GIVEN: a freshly created DirectJson with no writes
        // WHEN
        byte[] result = directJson.flush();
        // THEN
        assertNotNull(result, "flush() must never return null");
        assertEquals(0, result.length, "flush() on an empty buffer should return an empty array");
    }

    @Test
    @DisplayName("Buffer can be reused after a first flush")
    void flushReuseAfterFirstFlush() {
        // FIRST write + flush
        directJson.writeString("first");
        byte[] firstResult = directJson.flush();
        assertArrayEquals("first".getBytes(StandardCharsets.UTF_8), firstResult, "First flush should return the bytes for \"first\"");
        // SECOND write + flush
        directJson.writeString("1234");
        byte[] secondResult = directJson.flush();
        assertArrayEquals("1234".getBytes(StandardCharsets.UTF_8), secondResult, "Second flush should return the bytes for \"1234\"");
    }

    @Test
    @DisplayName("Returned array is a copy, not a view of the internal buffer")
    void flushReturnedArrayIsCopy() {
        // GIVEN: write "xyz"
        directJson.writeString("xyz");
        byte[] first = directJson.flush();
        // MODIFY the returned array – this must NOT affect the internal buffer
        first[0] = 0;
        // WRITE the same data again and flush a second time
        directJson.writeString("xyz");
        byte[] second = directJson.flush();
        // EXPECT the second result to be the original UTF‑8 bytes for "xyz"
        byte[] expected = "xyz".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, second, "Modifying the previously returned array must not influence later flushes");
    }

    @Test
    @DisplayName("Flush after writing 5,000 'x' characters")
    void flushLargeData_5000x() {
        // GIVEN: a string of 5,000 'x' characters
        StringBuilder sb = new StringBuilder(5000);
        sb.append("x".repeat(5000));
        String largeString = sb.toString();
        // writeRaw(String) uses UTF‑8 internally
        directJson.writeRaw(largeString);
        // WHEN
        byte[] result = directJson.flush();
        // THEN
        assertEquals(5000, result.length, "Result length must be 5,000");
        for (byte b : result) {
            assertEquals((byte) 'x', b, "All bytes must be the ASCII value for 'x' (120)");
        }
    }

    @Test
    @DisplayName("Two consecutive flushes on an empty DirectJson")
    void flushRepeatedEmpty() {
        byte[] first = directJson.flush();
        byte[] second = directJson.flush();
        assertEquals(0, first.length, "First empty flush should return empty array");
        assertEquals(0, second.length, "Second empty flush should also return empty array");
    }

    @Test
    @DisplayName("Flush after mixed writeRaw(byte[]) and writeRaw(char) calls")
    void flushMixedWrites() {
        // write a single byte (65 = 'A')
        directJson.writeRaw(new byte[] { 65 });
        // write a single character (66 = 'B')
        directJson.writeRaw('B');
        byte[] result = directJson.flush();
        assertArrayEquals(new byte[] { 65, 66 }, result, "flush() must contain bytes from both writeRaw overloads");
    }

    @Test
    @DisplayName("Flush after writing Unicode character \"é\"")
    void flushUnicodeString() {
        // U+00E9
        directJson.writeString("é");
        byte[] result = directJson.flush();
        // UTF‑8 encoding of 'é' is 0xC3 0xA9 => 195, 169
        assertArrayEquals(new byte[] { (byte) 0xC3, (byte) 0xA9 }, result, "flush() must return the UTF‑8 bytes for \"é\"");
    }

    @Test
    @DisplayName("Modifying a previously returned array does not affect subsequent flushes")
    void flushModificationDoesNotAffectBuffer() {
        // Write "abc" and flush
        directJson.writeString("abc");
        byte[] first = directJson.flush();
        // Change the first byte of the returned array
        first[0] = 0;
        // Flush again without any new writes – should be empty
        byte[] second = directJson.flush();
        assertEquals(0, second.length, "After modification, a subsequent flush without new writes must be empty");
    }

    @Test
    @DisplayName("flush() throws NullPointerException when internal buffer is null")
    void flushWhenBufferIsNull() throws Exception {
        // Use reflection to set the private 'buffer' field to null
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, null);
        // Expect NPE when calling flush()
        assertThrows(NullPointerException.class, () -> directJson.flush(), "flush() should throw NullPointerException when internal buffer is null");
    }
}