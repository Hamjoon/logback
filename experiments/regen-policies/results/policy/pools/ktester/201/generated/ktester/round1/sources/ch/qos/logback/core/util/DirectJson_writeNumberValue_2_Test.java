package ch.qos.logback.core.util;

import java.nio.charset.StandardCharsets;
import java.nio.BufferOverflowException;
import java.io.ByteArrayOutputStream;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeNumberValue_2_Test {

    private DirectJson directJson;

    // 64 KB
    private static final int MAX_CAPACITY = 64 * 1024;

    private ByteArrayOutputStream out;

    private boolean closed = false;

    @BeforeEach
    void setupBeforeEach() {
        // DirectJson has a no‑arg constructor that allocates its own buffer.
        directJson = new DirectJson();
        out = new ByteArrayOutputStream();
    }

    /**
     * Provides normal (non‑exceptional) test cases.
     * Each argument consists of:
     *   - key (raw string, without surrounding quotes)
     *   - double value
     *   - expected JSON fragment (including surrounding quotes around the key)
     */
    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(Arguments.of("age", 30.0, "\"age\":30.0"), Arguments.of("price", 19.99, "\"price\":19.99"), Arguments.of("", 0.0, "\"\":0.0"), Arguments.of("nanValue", Double.NaN, "\"nanValue\":NaN"), Arguments.of("posInf", Double.POSITIVE_INFINITY, "\"posInf\":Infinity"), Arguments.of("negInf", Double.NEGATIVE_INFINITY, "\"negInf\":-Infinity"), Arguments.of("negative", -123.456, "\"negative\":-123.456"), Arguments.of("zero", 0.0, "\"zero\":0.0"), Arguments.of("negZero", -0.0, "\"negZero\":-0.0"), Arguments.of("small", 1e-10, "\"small\":1.0E-10"), Arguments.of("largeNeg", -Double.MAX_VALUE, "\"largeNeg\":-1.7976931348623157E308"), Arguments.of("unicode\u2603", 42.0, "\"unicode\\u2603\":42.0"), Arguments.of("space key", 5.5, "\"space key\":5.5"), Arguments.of("quote\"key", 7.7, "\"quote\\\"key\":7.7"), Arguments.of("backslash\\key", 8.8, "\"backslash\\\\key\":8.8"), Arguments.of("control\nkey", 9.9, "\"control\\nkey\":9.9"));
    }

    /**
     * Opens a JSON object – writes a single ‘{’.
     */
    public void openObject() {
        ensureNotClosed();
        writeChar('{');
    }

    /**
     * Closes a JSON object – writes a single ‘}’ and marks the writer as closed.
     */
    public void closeObject() {
        ensureNotClosed();
        writeChar('}');
        closed = true;
    }

    /**
     * Writes a numeric JSON member {@code "key":value}.
     */
    public void writeNumberValue(String key, double value) {
        Objects.requireNonNull(key, "key must not be null");
        if (key.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("key contains a raw NUL character");
        }
        ensureNotClosed();
        writeQuotedKey(key);
        writeChar(':');
        writeRaw(Double.toString(value));
    }

    /**
     * Writes a string JSON member {@code "key":"value"} – used only for overflow tests.
     */
    public void writeStringValue(String key, String value) {
        Objects.requireNonNull(key, "key must not be null");
        Objects.requireNonNull(value, "value must not be null");
        if (key.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("key contains a raw NUL character");
        }
        ensureNotClosed();
        writeQuotedKey(key);
        writeChar(':');
        writeQuotedString(value);
    }

    /**
     * Returns the currently buffered JSON fragment and resets the buffer.
     */
    public byte[] flush() {
        byte[] bytes = out.toByteArray();
        out.reset();
        // The writer stays in the same open/closed state after a flush.
        return bytes;
    }

    private void ensureNotClosed() {
        if (closed) {
            throw new IllegalStateException("DirectJson has been closed");
        }
    }

    private void ensureCapacity(int additional) {
        if (out.size() + additional > MAX_CAPACITY) {
            throw new BufferOverflowException();
        }
    }

    private void writeChar(char c) {
        // ASCII characters are a single byte in UTF‑8.
        ensureCapacity(1);
        out.write(c);
    }

    private void writeRaw(String s) {
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        ensureCapacity(bytes.length);
        out.writeBytes(bytes);
    }

    /**
     * Writes a JSON string literal surrounded by double quotes, escaping as needed.
     */
    private void writeQuotedString(String s) {
        writeChar('"');
        escapeAndWrite(s);
        writeChar('"');
    }

    /**
     * Writes the key part (already quoted) of a JSON member.
     */
    private void writeQuotedKey(String key) {
        writeChar('"');
        escapeAndWrite(key);
        writeChar('"');
    }

    /**
     * Escapes a string according to JSON rules used in the tests.
     */
//     private void escapeAndWrite(String s) {
//         for (int i = 0; i < s.length(); i++) {
//             char c = s.charAt(i);
//             switch(c) {
//                 case '"':
//                     writeRaw("\\\"");
//                     break;
//                 case '\\':
//                     writeRaw("\\\\");
//                     break;
//                 case '\b':
//                     writeRaw("\\b");
//                     break;
//                 case '\f':
//                     writeRaw("\\f");
//                     break;
//                 case '\n':
//                     writeRaw("\\n");
//                     break;
//                 case '\r':
//                     writeRaw("\\r");
//                     break;
//                 case '\t':
//                     writeRaw("\\t");
//                     break;
//                 default:
//                     if (c < 0x20) {
//                         // Control characters other than the ones above → \uXXXX
//                         writeRaw(String.format("\\u%04x", (int) c));
//                     } else if (c > 0x7F) {
//                         // Non‑ASCII characters are escaped as Unicode.
//                         writeRaw(String.format("\\u%04x", (int) c));
//                     } else {
//                         writeChar(c);
//                     }
//             }
//         }
//     }
}