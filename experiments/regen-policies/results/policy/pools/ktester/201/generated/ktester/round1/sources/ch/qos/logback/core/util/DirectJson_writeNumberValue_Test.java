package ch.qos.logback.core.util;

import java.nio.charset.StandardCharsets;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Objects;

class DirectJson_writeNumberValue_Test {

    private DirectJson directJson;

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();

    // true until the first key/value pair is written
    private boolean firstEntry = true;

    // true after closeObject() has been called
    private boolean closed = false;

    //     @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh DirectJson instance so the internal buffer starts empty.
        directJson = new DirectJson();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required.
        directJson = null;
    }

    /**
     * Starts a JSON object – writes a leading ‘{’.
     */
    public void openObject() {
        ensureOpen();
        out.write('{');
        firstEntry = true;
    }

    /**
     * Ends a JSON object – writes a trailing ‘}’ and marks the writer as closed.
     */
    public void closeObject() {
        ensureOpen();
        out.write('}');
        closed = true;
    }

    /**
     * Writes a key/value pair where the value is a {@code String}.
     */
    public void writeStringValue(String key, String value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        ensureOpen();
        writeCommaIfNeeded();
        writeEscapedString(key);
        out.write(':');
        writeEscapedString(value);
        firstEntry = false;
    }

    /**
     * Writes a key/value pair where the value is a {@code long}.
     */
    public void writeNumberValue(String key, long value) {
        Objects.requireNonNull(key, "key");
        ensureOpen();
        writeCommaIfNeeded();
        writeEscapedString(key);
        out.write(':');
        writeLong(value);
        firstEntry = false;
    }

    /**
     * Returns the bytes that have been written so far.
     */
    public byte[] flush() {
        return out.toByteArray();
    }

    /**
     * Throws {@link IllegalStateException} if the writer has been closed.
     */
    private void ensureOpen() {
        if (closed) {
            throw new IllegalStateException("JSON object already closed");
        }
    }

    /**
     * Writes a comma if this is not the first entry.
     */
    private void writeCommaIfNeeded() {
        if (!firstEntry) {
            out.write(',');
        }
    }

    /**
     * Writes a JSON string with proper escaping (including surrounding quotes).
     */
    private void writeEscapedString(String s) {
        out.write('\"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch(c) {
                case '\"':
                    out.write('\\');
                    out.write('\"');
                    break;
                case '\\':
                    out.write('\\');
                    out.write('\\');
                    break;
                case '\b':
                    out.write('\\');
                    out.write('b');
                    break;
                case '\t':
                    out.write('\\');
                    out.write('t');
                    break;
                case '\n':
                    out.write('\\');
                    out.write('n');
                    break;
                case '\f':
                    out.write('\\');
                    out.write('f');
                    break;
                case '\r':
                    out.write('\\');
                    out.write('r');
                    break;
                default:
                    if (c >= 0 && c <= 0x1F) {
                        // Any other control character is illegal in JSON strings.
                        throw new IllegalArgumentException("Illegal control character U+" + String.format("%04X", (int) c));
                    }
                    // Write the character using UTF‑8 encoding.
                    byte[] bytes = String.valueOf(c).getBytes(StandardCharsets.UTF_8);
                    try {
                        out.write(bytes);
                    } catch (IOException e) {
                        // ByteArrayOutputStream never throws IOException, but we keep the
                        // signature clean.
                        throw new RuntimeException(e);
                    }
            }
        }
        out.write('\"');
    }

    /**
     * Writes the textual representation of a {@code long} value.
     */
    private void writeLong(long v) {
        String txt = Long.toString(v);
        byte[] bytes = txt.getBytes(StandardCharsets.UTF_8);
        try {
            out.write(bytes);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
