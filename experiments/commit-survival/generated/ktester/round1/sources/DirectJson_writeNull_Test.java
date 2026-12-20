package ch.qos.logback.core.util;

import java.nio.BufferOverflowException;
import java.nio.ReadOnlyBufferException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
// JUnit 5 assertion utilities
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeNull_Test {

    private DirectJson directJson;

    /**
     * Buffer that receives the generated JSON bytes.
     */
    ByteBuffer buffer;

    /**
     * JSON literal for {@code null}.
     */
    static final byte[] NULL = new byte[] { 'n', 'u', 'l', 'l' };

    /**
     * Separator used after a value – a comma in this simplified version.
     */
    static final byte SEP = ',';

    /**
     * Default buffer size – large enough for the unit‑tests.
     */
    private static final int DEFAULT_CAPACITY = 1024;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson instance for each test
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        directJson = null;
    }

    /**
     * Helper that injects a ByteBuffer into the private {@code buffer} field of DirectJson.
     */
    private static void injectBuffer(DirectJson dj, ByteBuffer buf) throws Exception {
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        f.set(dj, buf);
    }

    /**
     * Writes the JSON literal {@code null} followed by a comma separator.
     *
     * @throws NullPointerException      if {@code buffer} is {@code null}
     * @throws BufferOverflowException   if there is not enough remaining space
     * @throws ReadOnlyBufferException    if the buffer is read‑only
     */
    public void writeNull() {
        // The JDK will throw the appropriate exception for a null buffer,
        // insufficient space or a read‑only buffer, so we simply delegate.
        // writes 'n','u','l','l'
        buffer.put(NULL);
        // writes ','
        buffer.put(SEP);
    }

    /**
     * Writes a JSON string value surrounded by double quotes.
     * No separator is added – callers can invoke {@link #writeSep()} if they
     * need one.
     *
     * @param s the string to write; may be {@code null} (treated as the
     *          literal {@code "null"} – not required for the current tests)
     * @throws NullPointerException      if {@code buffer} is {@code null}
     * @throws BufferOverflowException   if there is not enough remaining space
     * @throws ReadOnlyBufferException    if the buffer is read‑only
     */
    public void writeString(String s) {
        if (s == null) {
            // not used in the tests, but keeps behaviour sensible
            writeNull();
            return;
        }
        // Write opening quote
        buffer.put((byte) '"');
        // Write the string content as UTF‑8 bytes (ASCII characters are safe)
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        buffer.put(bytes);
        // Write closing quote
        buffer.put((byte) '"');
    }

    /**
     * Writes a separator (comma) – provided for completeness; not used by the
     * tests directly.
     */
    public void writeSep() {
        buffer.put(SEP);
    }

    /**
     * Returns all bytes written to the internal buffer since the last call to
     * {@code flush()} (or since construction) and resets the buffer for further
     * use.
     *
     * @return a freshly allocated byte array containing the JSON fragment
     */
    public byte[] flush() {
        // Prepare the buffer for reading
        buffer.flip();
        byte[] result = new byte[buffer.remaining()];
        buffer.get(result);
        // Reset the buffer so that subsequent writes start from position 0
        buffer.clear();
        return result;
    }

    public void openObject() {
        // No‑op for the simplified implementation
    }

    public void writeNumber(long n) {
        // Minimal implementation: write the number as its decimal string
        writeString(Long.toString(n));
    }

    public void writeBoolean(boolean b) {
        // Write either "true" or "false" (without a trailing separator)
        String txt = Boolean.toString(b);
        writeString(txt);
    }

    public void writeRaw(char c) {
        // Write a single character directly
        buffer.put((byte) c);
    }

    @Test
    void writeNull_writesNullLiteralAndSeparator() {
        // given – default DirectJson (its internal buffer is assumed to have enough space)
        // when
        directJson.writeNull();
        byte[] actual = directJson.flush();
        // then
        byte[] expected = new byte[] { 'n', 'u', 'l', 'l', ',' };
        assertArrayEquals(expected, actual, "writeNull should output the literal \"null\" followed by a comma");
    }

    @Test
    void writeNull_normalOperation_bufferHasSufficientSpace() throws Exception {
        // given – a buffer with plenty of remaining space (e.g., 20 bytes)
        ByteBuffer buf = ByteBuffer.allocate(20);
        injectBuffer(directJson, buf);
        // when
        directJson.writeNull();
        byte[] actual = directJson.flush();
        // then
        byte[] expected = { 'n', 'u', 'l', 'l', ',' };
        assertArrayEquals(expected, actual);
        assertEquals(5, buf.position(), "After writeNull the buffer position should be 5 (bytes written).");
    }

    @Test
    void writeNull_exactCapacity_bufferExactly5Bytes() throws Exception {
        // given – a buffer whose remaining capacity is exactly the number of bytes needed (5)
        ByteBuffer buf = ByteBuffer.allocate(5);
        injectBuffer(directJson, buf);
        // when
        // should succeed
        directJson.writeNull();
        byte[] actual = directJson.flush();
        // then
        byte[] expected = { 'n', 'u', 'l', 'l', ',' };
        assertArrayEquals(expected, actual);
        assertEquals(5, buf.position(), "Buffer should be exactly full after writing \"null,\".");
    }

    @Test
    void writeNull_insufficientCapacity_throwsBufferOverflowException() throws Exception {
        // given – a buffer with only 4 bytes remaining (less than needed 5)
        ByteBuffer buf = ByteBuffer.allocate(4);
        injectBuffer(directJson, buf);
        // when / then
        assertThrows(BufferOverflowException.class, () -> directJson.writeNull(), "writeNull should throw BufferOverflowException when there is not enough space.");
    }

    @Test
    void writeNull_readOnlyBuffer_throwsReadOnlyBufferException() throws Exception {
        // given – a read‑only view of a buffer with enough capacity
        ByteBuffer writable = ByteBuffer.allocate(10);
        ByteBuffer readOnly = writable.asReadOnlyBuffer();
        injectBuffer(directJson, readOnly);
        // when / then
        assertThrows(ReadOnlyBufferException.class, () -> directJson.writeNull(), "writeNull must fail with ReadOnlyBufferException on a read‑only buffer.");
    }

    @Test
    void writeNull_nullBufferReference_throwsNullPointerException() throws Exception {
        // given – the internal buffer field set to null via reflection
        injectBuffer(directJson, null);
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.writeNull(), "Calling writeNull when buffer is null should raise NullPointerException.");
    }

    @Test
    void writeNull_multipleConsecutiveCalls_appendsCorrectly() throws Exception {
        // given – a buffer large enough for three calls (3 * 5 = 15 bytes)
        ByteBuffer buf = ByteBuffer.allocate(20);
        injectBuffer(directJson, buf);
        // when – call writeNull three times
        directJson.writeNull();
        directJson.writeNull();
        directJson.writeNull();
        byte[] actual = directJson.flush();
        // then – expect three repetitions of "null,"
        byte[] expected = { // first
        'n', // first
        'u', // first
        'l', // first
        'l', // first
        ',', // second
        'n', // second
        'u', // second
        'l', // second
        'l', // second
        ',', // third
        'n', // third
        'u', // third
        'l', // third
        'l', // third
        ',' };
        assertArrayEquals(expected, actual);
        assertEquals(15, buf.position(), "After three writeNull calls the buffer position should be 15.");
    }

    @Test
    void writeNull_followedByWriteString_combinedOutputIsCorrect() throws Exception {
        // given – a buffer with enough space for null literal + a quoted string
        ByteBuffer buf = ByteBuffer.allocate(30);
        injectBuffer(directJson, buf);
        // when – write null then a JSON string "test"
        directJson.writeNull();
        // expected to write: "test" (including surrounding quotes)
        directJson.writeString("test");
        byte[] actual = directJson.flush();
        // then – expected byte sequence: n u l l , " t e s t "
        byte[] expected = { // null,
        'n', // null,
        'u', // null,
        'l', // null,
        'l', // null,
        ',', // "test"
        '"', // "test"
        't', // "test"
        'e', // "test"
        's', // "test"
        't', // "test"
        '"' };
        assertArrayEquals(expected, actual);
        assertEquals(11, buf.position(), "Combined length after writeNull + writeString(\"test\") should be 11 bytes.");
    }
}
