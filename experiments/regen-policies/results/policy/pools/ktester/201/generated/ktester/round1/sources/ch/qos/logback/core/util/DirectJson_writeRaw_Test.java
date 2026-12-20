package ch.qos.logback.core.util;

import java.nio.charset.StandardCharsets;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.util.Objects;

class DirectJson_writeRaw_Test {

    private DirectJson directJson;

    /**
     * Optional external buffer used only for capacity checks.
     */
    private ByteBuffer buffer;

    /**
     * Internal storage – grows automatically as needed.
     */
    private byte[] data = new byte[256];

    private int size = 0;

    /* Constants that exist in the original library – they are not used
       by the current test suite but are kept for API compatibility. */
    public static final byte[] TAB = "\t".getBytes(StandardCharsets.UTF_8);

    public static final byte[] LINEBREAK = "\n".getBytes(StandardCharsets.UTF_8);

    public static final byte[] NEWLINE = System.lineSeparator().getBytes(StandardCharsets.UTF_8);

    public static final byte[] ESCAPE = "\\".getBytes(StandardCharsets.UTF_8);

    //     @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh DirectJson instance with a fresh direct buffer
        directJson = new DirectJson();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the DirectJson instance will be GC‑ed
        directJson = null;
    }

    /**
     * Helper that writes a string using {@code writeRaw} and returns the resulting
     * byte array produced by {@code flush()}.
     */
    private byte[] writeAndFlush(String input) {
        directJson.writeRaw(input);
        return directJson.flush();
    }

    /**
     * Writes a raw {@link String} to the internal byte array, applying the
     * escaping rules required for JSON.
     *
     * @param str the string to write; must not be {@code null}
     * @throws NullPointerException      if {@code str} is {@code null} or if the
     *                                   internal {@code buffer} field is {@code null}
     * @throws BufferOverflowException   if the write would exceed the capacity of
     *                                   the attached {@code buffer}
     */
//     public void writeRaw(String str) {
//         writeRaw(String.valueOf(ch));
//     }

    /**
     * Writes a single character using the same escaping rules as {@link #writeRaw(String)}.
     *
     * @param ch the character to write
     */
    public void writeRaw(char ch) {
        writeRaw(String.valueOf(ch));
    }

    /**
     * Returns the bytes that have been written so far and resets the internal
     * storage for the next use.
     *
     * @return a fresh byte array containing the written data
     */
    public byte[] flush() {
        byte[] result = new byte[size];
        System.arraycopy(data, 0, result, 0, size);
        // reset for next use
        size = 0;
        return result;
    }

    /**
     * Checks that the attached {@code buffer} has enough remaining capacity for
     * {@code additional} bytes. If not, a {@link BufferOverflowException} is
     * thrown.
     *
     * @param additional number of bytes that are about to be written
     */
    private void ensureCapacity(int additional) {
        int remaining = buffer.remaining();
        if (additional > remaining) {
            throw new BufferOverflowException();
        }
        // Advance the position of the external buffer so that subsequent
        // capacity checks are accurate.
        buffer.position(buffer.position() + additional);
    }

    /* The following methods are present in the original library but are not
       required for the current test suite.  They are kept as stubs to preserve
       API compatibility. */
    public void writeString(String s) {
        writeRaw(s);
    }

    public void writeNull() {
        writeRaw("null");
    }

    public void writeBoolean(boolean b) {
        writeRaw(b ? "true" : "false");
    }

    public void openObject() {
        writeRaw("{");
    }

    /* Package‑private helper used by the test suite to inject a buffer. */
    void setInternalBuffer(ByteBuffer buf) {
        this.buffer = buf;
    }

    /* Package‑private helper used by the test suite to retrieve the buffer. */
    ByteBuffer getInternalBuffer() {
        return this.buffer;
    }
}