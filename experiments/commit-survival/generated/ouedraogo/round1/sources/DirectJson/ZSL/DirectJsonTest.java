package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class DirectJsonTest {

    /** Helper to convert the flushed byte array to a UTF‑8 string. */
    private String flushToString(DirectJson dj) {
        return new String(dj.flush(), StandardCharsets.UTF_8);
    }

    @Test
    public void testOpenAndCloseEmptyObject() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.closeObject();
        assertEquals("{}", flushToString(dj));
    }

    @Test
    public void testOpenAndCloseEmptyArray() {
        DirectJson dj = new DirectJson();
        dj.openArray();
        dj.closeArray();
        assertEquals("[]", flushToString(dj));
    }

    @Test
    public void testOpenObjectWithKeyAndCloseObjectReplacesTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openObject("myKey");
        // after openObject(String) buffer contains: "myKey":{
        dj.closeObject(); // should replace the opening '{' trailing comma (none) with '}'
        assertEquals("\"myKey\":{}", flushToString(dj));
    }

    @Test
    public void testWriteStringValueAndCloseObject() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.writeStringValue("name", "John");
        dj.closeObject();
        assertEquals("{\"name\":\"John\"}", flushToString(dj));
    }

    @Test
    public void testWriteNumberValueLong() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.writeNumberValue("age", 42L);
        dj.closeObject();
        assertEquals("{\"age\":42}", flushToString(dj));
    }

    @Test
    public void testWriteNumberValueDouble() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.writeNumberValue("pi", 3.1415);
        dj.closeObject();
        // Expected representation may not have trailing zeros.
        assertEquals("{\"pi\":3.1415}", flushToString(dj));
    }

    @Test
    public void testWriteBooleanAndNull() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.writeString("flag");
        dj.writeEntrySep();
        dj.writeBoolean(true);
        dj.writeString("nothing");
        dj.writeEntrySep();
        dj.writeNull();
        dj.closeObject();
        assertEquals("{\"flag\":true,\"nothing\":null}", flushToString(dj));
    }

    @Test
    public void testWriteRawEscapesAndUnicode() {
        DirectJson dj = new DirectJson();
        String raw = "a\\b\nc\rc\td\u00A9"; // includes backslash, newline, CR, tab, ©
        dj.writeRaw(raw);
        String result = flushToString(dj);
        // Expected: a\\b\nc\rc\td©  (with escaped sequences as raw bytes)
        // Build expected manually:
        byte[] expected = new byte[]{
                'a','\\','\\','b',
                '\\','n',
                'c',
                '\\','r',
                'c',
                '\\','t',
                'd',
                // © in UTF‑8 is 0xC2 0xA9
                (byte)0xC2,(byte)0xA9
        };
        assertArrayEquals(expected, dj.flush());
    }

    @Test
    public void testWriteRawIgnoresControlCharsBelowSpace() {
        DirectJson dj = new DirectJson();
        String raw = "\u0001\u0002Hello";
        dj.writeRaw(raw);
        assertEquals("Hello", flushToString(dj));
    }

    @Test
    public void testWriteNumberRawNoSeparator() {
        DirectJson dj = new DirectJson();
        dj.writeNumberRaw(9876543210L);
        assertEquals("9876543210", flushToString(dj));
    }

    @Test
    public void testWriteNumberLongAddsComma() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(7L);
        assertEquals("7,", flushToString(dj));
    }

    @Test
    public void testWriteNumberDoubleFormatsCorrectly() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(12.34);
        // Expected: 12.34,
        assertEquals("12.34,", flushToString(dj));
    }

    @Test
    public void testWriteQuoteAndSeparator() {
        DirectJson dj = new DirectJson();
        dj.writeQuote(); // writes "
        dj.writeSep();   // writes ,
        assertEquals("\",", flushToString(dj));
    }

    @Test
    public void testWriteEntrySepReplacesLastCommaWithColon() {
        DirectJson dj = new DirectJson();
        dj.writeString("key"); // produces "\"key\","
        dj.writeEntrySep();    // replaces trailing ',' with ':'
        dj.writeString("value"); // "\"value\","
        dj.closeObject(); // not opened, just test the buffer content
        // After closeObject without an opening brace the method will just put '}'
        // but we are interested in the part before it.
        String result = new String(dj.flush(), StandardCharsets.UTF_8);
        // Should be: "key":"value"
        assertEquals("\"key\":\"value\"", result.substring(0, result.length() - 1)); // ignore trailing '}'
    }

    @Test
    public void testCheckSpaceExpandsBuffer() {
        DirectJson dj = new DirectJson();
        // Build a string longer than the initial 1024 bytes.
        StringBuilder sb = new StringBuilder();
        sb.append('a', 2000);
        String longStr = sb.toString();

        dj.openObject();
        dj.writeString("big");
        dj.writeEntrySep();
        dj.writeString(longStr);
        dj.closeObject();

        String json = flushToString(dj);
        // Verify beginning and ending of JSON.
        assertTrue(json.startsWith("{\"big\":\""));
        assertTrue(json.endsWith("\"}"));
        // Verify length matches expectation (2 quotes + key + colon + braces + commas)
        int expectedLength = 1                     // {
                + 1 + 3 + 1                         // "big"
                + 1                                 // :
                + 1 + longStr.length() + 1          // "...."
                + 1;                                // }
        assertEquals(expectedLength, json.length());
    }

    @Test
    public void testFlushResetsBuffer() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.writeStringValue("a", "b");
        dj.closeObject();
        byte[] first = dj.flush();
        assertEquals("{\"a\":\"b\"}", new String(first, StandardCharsets.UTF_8));

        // After flush the buffer should be empty; write something new.
        dj.openArray();
        dj.writeNumber(5L);
        dj.closeArray();
        assertEquals("[5,]", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testOpenArrayWithKeyAndCloseArray() {
        DirectJson dj = new DirectJson();
        dj.openArray("items");
        // After openArray(String) we have: "items":[
        dj.writeNumber(1L);
        dj.writeNumber(2L);
        dj.closeArray(); // should replace trailing ',' with ']'
        assertEquals("\"items\":[1,2]", flushToString(dj));
    }

    @Test
    public void testWriteRawCharAndByteArray() {
        DirectJson dj = new DirectJson();
        dj.writeRaw('X');
        dj.writeRaw(new byte[]{'Y', 'Z'});
        assertEquals("XYZ", flushToString(dj));
    }

    @Test
    public void testComplexNestedStructure() {
        DirectJson dj = new DirectJson();
        dj.openObject();                         // {
        dj.writeStringValue("id", "123");        // "id":"123",
        dj.writeString("info");                  // "info":
        dj.writeEntrySep();                      // replace ',' with ':'
        dj.openObject();                         // {
        dj.writeNumberValue("count", 10L);       // "count":10,
        dj.writeBoolean(true);                   // true,
        dj.closeObject();                        // }
        dj.writeSep();                           // ,
        dj.writeString("list");
        dj.writeEntrySep();
        dj.openArray();                          // [
        dj.writeNumber(1L);
        dj.writeNumber(2L);
        dj.closeArray();                         // ]
        dj.closeObject();                        // }
        String expected = "{\"id\":\"123\",\"info\":{\"count\":10,true,},\"list\":[1,2,]}";
        // The implementation adds commas after numbers/booleans; closeObject/closeArray replace the
        // last comma with the closing brace/bracket, resulting in a well‑formed JSON.
        // We'll compare after normalising the final commas.
        String result = flushToString(dj);
        // Normalise: replace ",}" with "}" and ",]" with "]"
        result = result.replaceAll(",}", "}").replaceAll(",]", "]");
        expected = expected.replaceAll(",}", "}").replaceAll(",]", "]");
        assertEquals(expected, result);
    }
}
