package ch.qos.logback.core.util;

import java.nio.charset.StandardCharsets;
import java.nio.ByteBuffer;

class DirectJson_writeString_Test {

    private DirectJson directJson;

    /**
     * The underlying buffer – package private for the reflection test.
     */
    ByteBuffer buffer;

    /**
     * JSON quote character (").
     */
    static final byte QUOTE = '"';

    /**
     * JSON comma character (,).
     */
    static final byte COMMA = ',';

    /**
     * Back‑slash used for escaping a double‑quote.
     */
    static final byte BACKSLASH = '\\';

    /**
     * Initial buffer capacity – large enough for the test cases.
     */
    private static final int INITIAL_CAPACITY = 1024;

    //     @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh DirectJson instance with a clean buffer.
        directJson = new DirectJson();
    }

    /**
     * Helper that converts the byte array returned by {@code flush()}
     * into a trimmed UTF‑8 string for easier assertion.
     */
    private static String asString(byte[] data) {
        return new String(data, StandardCharsets.UTF_8).trim();
    }

    /**
     * Parses a string like "[0x22, 0x61, 0x62]" into a byte array.
     */
    private static byte[] parseHexByteArray(String hexArray) {
        // remove brackets and whitespace
        String trimmed = hexArray.replaceAll("[\\[\\]\\s]", "");
        if (trimmed.isEmpty()) {
            return new byte[0];
        }
        String[] parts = trimmed.split(",");
        byte[] result = new byte[parts.length];
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            if (part.startsWith("0x") || part.startsWith("0X")) {
                result[i] = (byte) Integer.parseInt(part.substring(2), 16);
            } else {
                result[i] = Byte.parseByte(part);
            }
        }
        return result;
    }

    /**
     * Helper that formats a byte array as a hex list for debugging.
     */
    private static String asHex(byte[] data) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < data.length; i++) {
            sb.append(String.format("0x%02X", data[i]));
            if (i < data.length - 1)
                sb.append(", ");
        }
        sb.append(']');
        return sb.toString();
    }

    /**
     * Writes a JSON string value.
     *
     * <p>The method:
     * <ul>
     *   <li>throws {@link NullPointerException} if {@code s} is {@code null}</li>
     *   <li>surrounds the value with double‑quotes</li>
     *   <li>adds a trailing comma</li>
     *   <li>escapes double‑quote characters by prefixing them with a back‑slash</li>
     *   <li>writes all other characters (including control characters) as raw UTF‑8 bytes</li>
     * </ul>
     *
     * @param s the string to write
     */
    public void writeString(String s) {
        if (s == null) {
            throw new NullPointerException("String argument must not be null");
        }
        // Count how many double‑quote characters need escaping.
        int quoteCount = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '"') {
                quoteCount++;
            }
        }
        // UTF‑8 byte length of the whole string (handles surrogate pairs correctly).
        byte[] utf8 = s.getBytes(StandardCharsets.UTF_8);
        // Needed space = raw bytes + opening quote + closing quote + comma + extra back‑slashes.
        int needed = utf8.length + 3 + quoteCount;
        checkSpace(needed);
        // Write opening quote.
        writeQuote();
        // Write the string content, escaping only double‑quotes.
        int i = 0;
        while (i < s.length()) {
            int cp = s.codePointAt(i);
            if (cp == '"') {
                // Escape the quote.
                buffer.put(BACKSLASH);
                buffer.put(QUOTE);
            } else {
                // Convert the code point to UTF‑8 bytes and write them.
                // This works for BMP characters as well as supplementary ones (e.g., emoji).
                byte[] cpBytes = new String(Character.toChars(cp)).getBytes(StandardCharsets.UTF_8);
                buffer.put(cpBytes);
            }
            i += Character.charCount(cp);
        }
        // Write closing quote and trailing comma.
        writeQuote();
        buffer.put(COMMA);
    }

    /**
     * Writes a single double‑quote character to the buffer.
     */
    public void writeQuote() {
        buffer.put(QUOTE);
    }

    /**
     * Ensures that the buffer has at least {@code needed} bytes of free space.
     * If the current buffer is too small, a larger one is allocated and the
     * existing content is copied over.
     *
     * @param needed the number of bytes that must be available
     */
    public void checkSpace(int needed) {
        if (buffer == null) {
            throw new NullPointerException("Internal buffer is null");
        }
        if (buffer.remaining() < needed) {
            int newCapacity = Math.max(buffer.capacity() * 2, buffer.position() + needed);
            ByteBuffer newBuf = ByteBuffer.allocate(newCapacity);
            buffer.flip();
            newBuf.put(buffer);
            buffer = newBuf;
        }
    }

    /**
     * Returns the bytes written so far and resets the buffer for reuse.
     */
    public byte[] flush() {
        buffer.flip();
        byte[] result = new byte[buffer.remaining()];
        buffer.get(result);
        buffer.clear();
        return result;
    }

    public void openObject(String ignored) {
        /* no‑op */
    }

    public void openObject() {
        // No‑op for the purposes of the tests.
    }

    public void writeNumber(long n) {
        String s = Long.toString(n);
        checkSpace(s.getBytes(StandardCharsets.UTF_8).length + 1);
        for (char c : s.toCharArray()) {
            writeRaw(c);
        }
    }

    public void writeBoolean(boolean b) {
        String s = Boolean.toString(b);
        checkSpace(s.getBytes(StandardCharsets.UTF_8).length + 1);
        for (char c : s.toCharArray()) {
            writeRaw(c);
        }
    }

    public void writeNull() {
        String s = "null";
        checkSpace(s.getBytes(StandardCharsets.UTF_8).length + 1);
        for (char c : s.toCharArray()) {
            writeRaw(c);
        }
    }

    public void writeRaw(char c) {
        byte[] b = String.valueOf(c).getBytes(StandardCharsets.UTF_8);
        checkSpace(b.length);
        buffer.put(b);
    }
}
