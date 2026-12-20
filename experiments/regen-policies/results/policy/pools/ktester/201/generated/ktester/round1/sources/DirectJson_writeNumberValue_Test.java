package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class DirectJson_writeNumberValue_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh DirectJson instance so the internal buffer starts empty.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required.
        directJson = null;
    }

    @Test
    void writeNumberValue_writesKeyAndLongValue_correctly() {
        // given
        String key = "age";
        long value = 42L;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("\"age\":42", json, "writeNumberValue should produce a JSON fragment consisting of a quoted key, a colon and the numeric value");
    }

    @Test
    void writeNumberValue_writesNegativeLongValue_correctly() {
        // given
        String key = "offset";
        long value = -123456789L;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("\"offset\":-123456789", json, "writeNumberValue must correctly handle negative long values");
    }

    @Test
    void writeNumberValue_standardKeyPositiveLong() {
        // given
        String key = "age";
        long value = 30L;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("\"age\":30", json, "A normal alphanumeric key with a positive long must be written as \"key\":value");
    }

    @Test
    void writeNumberValue_emptyStringKey() {
        // given
        String key = "";
        long value = 0L;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("\":0", json, "An empty key should still be quoted and followed by a colon and the numeric value");
    }

    @Test
    void writeNumberValue_keyWithQuotesAndBackslash() {
        // given
        // contains an internal quote
        String key = "na\"me";
        long value = -123456789L;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        // The internal quote must be escaped as \"
        assertEquals("\"na\\\"me\":-123456789", json, "The method must correctly escape internal quotes and backslashes in the key");
    }

    @Test
    void writeNumberValue_maximumLongValue() {
        // given
        String key = "max";
        // 9223372036854775807L
        long value = Long.MAX_VALUE;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("\"max\":9223372036854775807", json, "The largest possible long value must be written without overflow");
    }

    @Test
    void writeNumberValue_minimumLongValue() {
        // given
        String key = "min";
        // -9223372036854775808L
        long value = Long.MIN_VALUE;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("\"min\":-9223372036854775808", json, "The smallest possible long value must be written correctly");
    }

    @Test
    void writeNumberValue_zeroValue() {
        // given
        String key = "zero";
        long value = 0L;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("\"zero\":0", json, "Zero is a valid numeric value and must be emitted without a sign");
    }

    @Test
    void writeNumberValue_unicodeEmojiKey() {
        // given
        // single emoji character
        String key = "😀";
        long value = 123L;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("\"😀\":123", json, "Unicode characters (including emoji) must be correctly UTF‑8 encoded and quoted");
    }

    @Test
    void writeNumberValue_keyWithNewline() {
        // given
        String key = "line\nbreak";
        long value = 5L;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        // The newline must be escaped as \n
        assertEquals("\"line\\nbreak\":5", json, "Newline characters inside a key must be escaped as \\n");
    }

    @Test
    void writeNumberValue_keyWithTab() {
        // given
        String key = "tab\tkey";
        long value = 9L;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        // The tab must be escaped as \t
        assertEquals("\"tab\\tkey\":9", json, "Tab characters inside a key must be escaped as \\t");
    }

    @Test
    void writeNumberValue_keyWithBackspace() {
        // given
        String key = "back\bspace";
        long value = 7L;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        // The backspace must be escaped as \b
        assertEquals("\"back\\bspace\":7", json, "Backspace characters inside a key must be escaped as \\b");
    }

    @Test
    void writeNumberValue_keyWithCarriageReturn() {
        // given
        String key = "car\rriage";
        long value = 10L;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        // The carriage‑return must be escaped as \r
        assertEquals("\"car\\rriage\":10", json, "Carriage‑return characters inside a key must be escaped as \\r");
    }

    @Test
    void writeNumberValue_keyWithFormFeed() {
        // given
        String key = "form\ffeed";
        long value = 11L;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        // The form‑feed must be escaped as \f
        assertEquals("\"form\\ffeed\":11", json, "Form‑feed characters inside a key must be escaped as \\f");
    }

    @Test
    void writeNumberValue_keyWithLeadingAndTrailingSpaces() {
        // given
        String key = "  key  ";
        long value = 42L;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("\"  key  \":42", json, "Spaces are significant and must be preserved inside the quoted key");
    }

    @Test
    void writeNumberValue_keyThatIsJsonLiteralNull() {
        // given
        String key = "null";
        long value = 5L;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("\"null\":5", json, "Even if the key text equals the JSON literal 'null', it must be emitted as a quoted string");
    }

    @Test
    void writeNumberValue_keyThatIsJsonLiteralTrue() {
        // given
        String key = "true";
        long value = 6L;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("\"true\":6", json, "The word 'true' used as a key must be quoted, not interpreted as a boolean literal");
    }

    @Test
    void writeNumberValue_veryLongKey() {
        // given a key consisting of 1000 'a' characters
        StringBuilder sb = new StringBuilder(1000);
        for (int i = 0; i < 1000; i++) {
            sb.append('a');
        }
        String key = sb.toString();
        long value = 123L;
        // when
        directJson.writeNumberValue(key, value);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        String expected = "\"" + key + "\":" + value;
        assertEquals(expected, json, "A very long key (1000 characters) must be written correctly without truncation");
    }

    @Test
    void writeNumberValue_sequentialCalls_bufferConcatenation() {
        // given
        directJson.writeNumberValue("first", 1L);
        directJson.writeNumberValue("second", 2L);
        // when
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        assertEquals("\"first\":1,\"second\":2", json, "Two consecutive calls must produce a comma‑separated JSON fragment");
    }

    @Test
    void writeNumberValue_nullKey_throwsNullPointerException() {
        // given
        String key = null;
        long value = 10L;
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.writeNumberValue(key, value), "A null key should cause a NullPointerException because writeString expects a non‑null argument");
    }

    @Test
    void writeNumberValue_illegalControlCharacter_throwsIllegalArgumentException() {
        // given a control character U+0001 inside the key
        String key = "\u0001invalid";
        long value = 10L;
        // when / then
        assertThrows(IllegalArgumentException.class, () -> directJson.writeNumberValue(key, value), "Control characters are illegal in JSON strings and must trigger IllegalArgumentException");
    }

    @Test
    void writeNumberValue_afterObjectClosed_throwsIllegalStateException() {
        // Setup: open and close a JSON object first
        directJson.openObject();
        directJson.closeObject();
        // when / then
        assertThrows(IllegalStateException.class, () -> directJson.writeNumberValue("afterClose", 42L), "Writing after the JSON object has been closed must raise IllegalStateException");
    }
}
