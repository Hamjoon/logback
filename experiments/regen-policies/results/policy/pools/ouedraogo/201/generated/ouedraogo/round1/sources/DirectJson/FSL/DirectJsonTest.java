package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Comprehensive tests for {@link DirectJson}.
 */
public class DirectJsonTest {

    private String flush(DirectJson dj) {
        return new String(dj.flush(), StandardCharsets.UTF_8);
    }

    @Test
    public void testWriteStringAndEntrySeparator() {
        DirectJson dj = new DirectJson();
        dj.writeString("key");      // writes "\"key\","
        dj.writeEntrySep();         // changes the trailing ',' to ':'
        dj.writeString("value");    // writes "\"value\","
        assertEquals("\"key\":\"value\",", flush(dj));
    }

    @Test
    public void testOpenObjectWithKeyAndCloseObject() {
        DirectJson dj = new DirectJson();
        dj.openObject("obj");       // writes "\"obj\":{"
        dj.closeObject();           // should result in "\"obj\":{}"
        assertEquals("\"obj\":{}", flush(dj));
    }

    @Test
    public void testCloseObjectReplacesTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openObject();            // writes '{'
        dj.writeString("a");        // writes "\"a\","
        dj.closeObject();           // replaces the ',' with '}'
        assertEquals("{\"a\"}", flush(dj));
    }

    @Test
    public void testCloseArrayReplacesTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openArray();             // writes '['
        dj.writeString("item");     // writes "\"item\","
        dj.closeArray();            // replaces the ',' with ']'
        assertEquals("[\"item\"]", flush(dj));
    }

    @Test
    public void testWriteRawEscapesSpecialCharacters() {
        DirectJson dj = new DirectJson();
        // contains backslash, newline, carriage return, tab, a high‑unicode char (é) and a control char (U+0001)
        String raw = "\\\n\r\té\u0001";
        dj.writeRaw(raw);
        // Expected: "\\" (escaped backslash) + "\n" -> "\\n" + "\r" -> "\\r" + "\t" -> "\\t" + "é"
        String expected = "\\\\n\\r\\té";
        assertEquals(expected, flush(dj));
    }

    @Test
    public void testWriteNumberLong() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(0L);
        dj.writeNumber(12345L);
        assertEquals("0,12345,", flush(dj));
    }

    @Test
    public void testWriteNumberRawNoTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.writeNumberRaw(6789L);
        assertEquals("6789", flush(dj));
    }

    @Test
    public void testWriteNumberDouble() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(12.34);
        assertEquals("12.34,", flush(dj));
    }

    @Test
    public void testWriteBooleanAndNull() {
        DirectJson dj = new DirectJson();
        dj.writeBoolean(true);
        dj.writeBoolean(false);
        dj.writeNull();
        assertEquals("true,false,null,", flush(dj));
    }

    @Test
    public void testWriteStringValue() {
        DirectJson dj = new DirectJson();
        dj.writeStringValue("k", "v");
        assertEquals("\"k\":\"v\",", flush(dj));
    }

    @Test
    public void testWriteNumberValueLong() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("num", 42L);
        assertEquals("\"num\":42,", flush(dj));
    }

    @Test
    public void testWriteNumberValueDouble() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("d", 3.1415);
        assertEquals("\"d\":3.1415,", flush(dj));
    }

    @Test
    public void testOpenArrayWithKey() {
        DirectJson dj = new DirectJson();
        dj.openArray("arr");        // writes "\"arr\":["
        dj.closeArray();            // should close to "\"arr\":[]"
        assertEquals("\"arr\":[]", flush(dj));
    }

    @Test
    public void testCheckSpaceExpansion() {
        DirectJson dj = new DirectJson();
        // Build a string longer than the initial buffer (1024 bytes)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1100; i++) {
            sb.append('a');
        }
        String longKey = sb.toString();
        dj.writeString(longKey);    // forces buffer growth
        // The output should be a quoted key followed by a comma
        String expected = "\"" + longKey + "\",";
        assertEquals(expected, flush(dj));
    }

    @Test
    public void testWriteEntrySepAfterKeyWithoutValue() {
        DirectJson dj = new DirectJson();
        dj.writeString("onlyKey");  // writes "\"onlyKey\","
        dj.writeEntrySep();         // changes ',' to ':'
        // No value written afterwards – closing object should replace the ':' with '}'
        dj.closeObject();
        assertEquals("{\"onlyKey\"}", flush(dj));
    }

    @Test
    public void testWriteRawHighUnicodeCharacters() {
        DirectJson dj = new DirectJson();
        // Unicode characters above 0x80 (e.g., Japanese "漢")
        String unicode = "漢";
        dj.writeRaw(unicode);
        // The UTF‑8 bytes for "漢" are 0xE6 0xBC 0xA2
        byte[] expectedBytes = unicode.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expectedBytes, dj.flush());
    }
}
