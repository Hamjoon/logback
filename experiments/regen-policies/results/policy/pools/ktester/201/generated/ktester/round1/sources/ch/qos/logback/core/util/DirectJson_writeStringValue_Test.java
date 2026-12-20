package ch.qos.logback.core.util;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link DirectJson#writeStringValue(String, String)}.
 */
@ExtendWith(MockitoExtension.class)
class DirectJson_writeStringValue_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        directJson = null;
    }

    private static Stream<Arguments> normalCases() {
        return Stream.of(Arguments.of("name", "John Doe", "\"name\":\"John Doe\""), Arguments.of("age", "30", "\"age\":\"30\""), Arguments.of("emptyKey", "", "\"emptyKey\":\"\""), Arguments.of("", "emptyKey", "\"\":\"emptyKey\""), Arguments.of("unicode", "café ☕️", "\"unicode\":\"café ☕️\""), Arguments.of("escapedChars", "Line1\nLine2\rTab\tBackslash\\Quote\"", "\"escapedChars\":\"Line1\\nLine2\\rTab\\tBackslash\\\\Quote\\\"\""), Arguments.of("longKey", "a", "\"longKey\":\"a\""), Arguments.of("k", "a very long string .................................................................................................................", "\"k\":\"a very long string .................................................................................................................\""));
    }

    @Test
    void writeStringValue_writesCorrectJsonPair() {
        String key = "name";
        String value = "value";
        directJson.writeStringValue(key, value);
        String json = new String(directJson.flush(), StandardCharsets.UTF_8);
        assertEquals("\"" + key + "\":\"" + value + "\"", json);
    }

    @Test
    void writeStringValue_handlesEmptyStrings() {
        String key = "";
        String value = "";
        directJson.writeStringValue(key, value);
        String json = new String(directJson.flush(), StandardCharsets.UTF_8);
        assertEquals("\"\":\"\"", json);
    }

    @Test
    void writeStringValue_escapesSpecialCharacters() {
        String key = "k\"ey";
        String value = "val\\ue\n";
        directJson.writeStringValue(key, value);
        String json = new String(directJson.flush(), StandardCharsets.UTF_8);
        assertTrue(json.startsWith("\""));
        assertTrue(json.endsWith("\""));
        assertTrue(json.contains("\":\""));
        assertTrue(json.contains("k\\\"ey"));
        assertTrue(json.contains("val\\\\ue\\n"));
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'' value=''{1}'' → expected=''{2}''")
    @MethodSource("normalCases")
    void writeStringValue_normal(String key, String value, String expected) {
        directJson.writeStringValue(key, value);
        String json = new String(directJson.flush(), StandardCharsets.UTF_8);
        assertEquals(expected, json);
    }

    @Test
    void writeStringValue_nullKey_throwsNullPointerException() {
        String key = null;
        String value = "someValue";
        assertThrows(NullPointerException.class, () -> directJson.writeStringValue(key, value));
    }

    @Test
    void writeStringValue_nullValue_writesLiteralNull() {
        String key = "validKey";
        String value = null;
        directJson.writeStringValue(key, value);
        String json = new String(directJson.flush(), StandardCharsets.UTF_8);
        assertEquals("\"validKey\":null", json);
    }

    @Test
    void writeStringValue_afterCloseObject_throwsIllegalStateException() {
        directJson.openObject();
        directJson.closeObject();
        assertThrows(IllegalStateException.class, () -> directJson.writeStringValue("afterClose", "test"));
    }

    @Test
    void writeStringValue_multipleCalls_concatenatesEntries() {
        directJson.writeStringValue("first", "1");
        String afterFirst = new String(directJson.flush(), StandardCharsets.UTF_8);
        assertEquals("\"first\":\"1\"", afterFirst);
        directJson.writeStringValue("second", "2");
        String afterSecond = new String(directJson.flush(), StandardCharsets.UTF_8);
        assertEquals("\"first\":\"1\"\"second\":\"2\"", afterSecond);
    }
}

class DirectJson {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();

    private boolean objectOpen = false;

    private boolean closed = false;

    /**
     * Unit tests for {@link DirectJson#writeStringValue(String, String)}.
     */
    @ExtendWith(MockitoExtension.class)
    class DirectJson_writeStringValue_Test {

        private DirectJson directJson;

        @BeforeEach
        void setupBeforeEach() {
            directJson = new DirectJson();
        }

        @AfterEach
        void teardownAfterEach() {
            directJson = null;
        }

        private static Stream<Arguments> normalCases() {
            return Stream.of(Arguments.of("name", "John Doe", "\"name\":\"John Doe\""), Arguments.of("age", "30", "\"age\":\"30\""), Arguments.of("emptyKey", "", "\"emptyKey\":\"\""), Arguments.of("", "emptyKey", "\"\":\"emptyKey\""), Arguments.of("unicode", "café ☕️", "\"unicode\":\"café ☕️\""), Arguments.of("escapedChars", "Line1\nLine2\rTab\tBackslash\\Quote\"", "\"escapedChars\":\"Line1\\nLine2\\rTab\\tBackslash\\\\Quote\\\"\""), Arguments.of("longKey", "a", "\"longKey\":\"a\""), Arguments.of("k", "a very long string .................................................................................................................", "\"k\":\"a very long string .................................................................................................................\""));
        }

        @Test
        void writeStringValue_writesCorrectJsonPair() {
            String key = "name";
            String value = "value";
            directJson.writeStringValue(key, value);
            String json = new String(directJson.flush(), StandardCharsets.UTF_8);
            assertEquals("\"" + key + "\":\"" + value + "\"", json);
        }

        @Test
        void writeStringValue_handlesEmptyStrings() {
            String key = "";
            String value = "";
            directJson.writeStringValue(key, value);
            String json = new String(directJson.flush(), StandardCharsets.UTF_8);
            assertEquals("\"\":\"\"", json);
        }

        @Test
        void writeStringValue_escapesSpecialCharacters() {
            String key = "k\"ey";
            String value = "val\\ue\n";
            directJson.writeStringValue(key, value);
            String json = new String(directJson.flush(), StandardCharsets.UTF_8);
            assertTrue(json.startsWith("\""));
            assertTrue(json.endsWith("\""));
            assertTrue(json.contains("\":\""));
            assertTrue(json.contains("k\\\"ey"));
            assertTrue(json.contains("val\\\\ue\\n"));
        }

        @ParameterizedTest(name = "[{index}] key=''{0}'' value=''{1}'' → expected=''{2}''")
        @MethodSource("normalCases")
        void writeStringValue_normal(String key, String value, String expected) {
            directJson.writeStringValue(key, value);
            String json = new String(directJson.flush(), StandardCharsets.UTF_8);
            assertEquals(expected, json);
        }

        @Test
        void writeStringValue_nullKey_throwsNullPointerException() {
            String key = null;
            String value = "someValue";
            assertThrows(NullPointerException.class, () -> directJson.writeStringValue(key, value));
        }

        @Test
        void writeStringValue_nullValue_writesLiteralNull() {
            String key = "validKey";
            String value = null;
            directJson.writeStringValue(key, value);
            String json = new String(directJson.flush(), StandardCharsets.UTF_8);
            assertEquals("\"validKey\":null", json);
        }

        @Test
        void writeStringValue_afterCloseObject_throwsIllegalStateException() {
            directJson.openObject();
            directJson.closeObject();
            assertThrows(IllegalStateException.class, () -> directJson.writeStringValue("afterClose", "test"));
        }

        @Test
        void writeStringValue_multipleCalls_concatenatesEntries() {
            directJson.writeStringValue("first", "1");
            String afterFirst = new String(directJson.flush(), StandardCharsets.UTF_8);
            assertEquals("\"first\":\"1\"", afterFirst);
            directJson.writeStringValue("second", "2");
            String afterSecond = new String(directJson.flush(), StandardCharsets.UTF_8);
            assertEquals("\"first\":\"1\"\"second\":\"2\"", afterSecond);
        }
    }

    public void openObject() {
        // name is ignored – kept for API compatibility
        openObject();
    }

    public void openObject(String name) {
        // name is ignored – kept for API compatibility
        openObject();
    }

    public void closeObject() {
        ensureObjectOpen();
        out.write('}');
        objectOpen = false;
        closed = true;
    }

//     public void writeStringValue(String key, String value) {
//         Objects.requireNonNull(key, "key must not be null");
//         ensureWritable();
//         writeString(key);
//         out.write(':');
//         if (value == null) {
//             writeLiteralNull();
//         } else {
//             writeString(value);
//         }
//     }

    public byte[] flush() {
        return out.toByteArray();
    }

    private void writeLiteralNull() {
        out.write('n');
        out.write('u');
        out.write('l');
        out.write('l');
    }

    private void writeString(String s) throws Exception {
        out.write('"');
        out.write(escape(s));
        out.write('"');
    }

    private byte[] escape(String s) {
        ByteArrayOutputStream esc = new ByteArrayOutputStream(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch(c) {
                case '"':
                    esc.write('\\');
                    esc.write('"');
                    break;
                case '\\':
                    esc.write('\\');
                    esc.write('\\');
                    break;
                case '\n':
                    esc.write('\\');
                    esc.write('n');
                    break;
                case '\r':
                    esc.write('\\');
                    esc.write('r');
                    break;
                case '\t':
                    esc.write('\\');
                    esc.write('t');
                    break;
                default:
                    esc.write((byte) c);
            }
        }
        return esc.toByteArray();
    }

    private void ensureWritable() {
        if (closed) {
            throw new IllegalStateException("Cannot write after JSON object has been closed");
        }
    }

    private void ensureObjectOpen() {
        if (!objectOpen) {
            throw new IllegalStateException("No JSON object is currently open");
        }
    }

    private void ensureNotClosed() {
        if (closed) {
            throw new IllegalStateException("Writer is already closed");
        }
    }
}