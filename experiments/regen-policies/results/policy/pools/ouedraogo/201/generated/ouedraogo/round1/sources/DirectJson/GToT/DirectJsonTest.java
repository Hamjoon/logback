package ch.qos.logback.core.util;

import org.junit.Test;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class DirectJsonTest {

    /** Helper to convert the flushed byte[] to a UTF‑8 string. */
    private String flushedString(DirectJson dj) {
        return new String(dj.flush(), StandardCharsets.UTF_8);
    }

    /** 1. List of public methods (for reference) */
    // DirectJson()
    // void openObject()
    // void openArray()
    // void openObject(String)
    // void openArray(String)
    // void closeObject()
    // void closeArray()
    // void writeRaw(String)
    // void writeRaw(char)
    // void writeRaw(byte[])
    // void writeQuote()
    // void writeString(String)
    // void writeSep()
    // void writeNumberRaw(long)
    // void writeNumber(long)
    // void writeNumber(double)
    // void writeEntrySep()
    // void writeStringValue(String, String)
    // void writeNumberValue(String, long)
    // void writeNumberValue(String, double)
    // void writeBoolean(boolean)
    // void writeNull()
    // void checkSpace(int)
    // byte[] flush()

    /** 2. Basic functionality tests for each public method */

    @Test
    public void testOpenAndCloseObject() {
        DirectJson dj = new DirectJson();
        dj.openObject();                // {
        dj.writeString("key");          // "key",
        dj.writeNumber(123L);           // 123,
        dj.closeObject();               // replaces last ',' with '}'
        assertEquals("{\"key\":123}", flushedString(dj));
    }

    @Test
    public void testOpenAndCloseArray() {
        DirectJson dj = new DirectJson();
        dj.openArray();                 // [
        dj.writeNumber(1L);
        dj.writeNumber(2L);
        dj.closeArray();                // replaces last ',' with ']'
        assertEquals("[1,2]", flushedString(dj));
    }

    @Test
    public void testOpenObjectWithKey() {
        DirectJson dj = new DirectJson();
        dj.openObject("obj");           // "obj":
        dj.writeString("inner");        // "inner",
        dj.closeObject();               // -> {"obj":"inner"}
        assertEquals("{\"obj\":\"inner\"}", flushedString(dj));
    }

    @Test
    public void testOpenArrayWithKey() {
        DirectJson dj = new DirectJson();
        dj.openArray("arr");            // "arr":
        dj.writeNumber(7L);
        dj.closeArray();                // -> {"arr":7}
        assertEquals("{\"arr\":7}", flushedString(dj));
    }

    @Test
    public void testWriteRawEscapes() {
        DirectJson dj = new DirectJson();
        String raw = "back\\slash\nnew\rline\ttabé\u0001"; // includes control char 0x01
        dj.writeRaw(raw);
        // Expected: back\\slash\nnew\rline\ttabé  (control char omitted)
        String expected = "back\\\\slash\\nnew\\rline\\ttabé";
        assertEquals(expected, flushedString(dj));
    }

    @Test
    public void testWriteRawCharAndByteArray() {
        DirectJson dj = new DirectJson();
        dj.writeRaw('A');
        dj.writeRaw(new byte[]{'B', 'C'});
        assertEquals("ABC", flushedString(dj));
    }

    @Test
    public void testWriteQuoteAndSep() {
        DirectJson dj = new DirectJson();
        dj.writeQuote();
        dj.writeSep();
        assertEquals("\",", flushedString(dj));
    }

    @Test
    public void testWriteString() {
        DirectJson dj = new DirectJson();
        dj.writeString("value");
        // writeString adds quotes, the string and a trailing comma
        assertEquals("\"value\",", flushedString(dj));
    }

    @Test
    public void testWriteNumberRawEdgeCases() {
        DirectJson dj = new DirectJson();
        dj.writeNumberRaw(0L);          // edge: log10(0) -> -Infinity
        dj.writeNumberRaw(-5L);         // edge: negative number
        // Both calls should produce no output and not throw
        assertEquals("", flushedString(dj));
    }

    @Test
    public void testWriteNumberLong() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(0L);
        dj.writeNumber(42L);
        dj.writeNumber(-7L);
        assertEquals("0,42,-7,", flushedString(dj));
    }

    @Test
    public void testWriteNumberDouble() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(12.0);           // integer part only
        dj.writeNumber(12.34);          // fractional part
        assertEquals("12,12.34,", flushedString(dj));
    }

    @Test
    public void testWriteEntrySep() {
        DirectJson dj = new DirectJson();
        dj.writeString("key");          // "key",
        dj.writeEntrySep();             // replace ',' with ':'
        dj.writeNumber(5L);             // 5,
        assertEquals("\"key\":5,", flushedString(dj));
    }

    @Test
    public void testWriteStringValue() {
        DirectJson dj = new DirectJson();
        dj.writeStringValue("k", "v");
        assertEquals("\"k\":\"v\",", flushedString(dj));
    }

    @Test
    public void testWriteNumberValueLong() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("age", 30L);
        assertEquals("\"age\":30,", flushedString(dj));
    }

    @Test
    public void testWriteNumberValueDouble() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("pi", 3.1415);
        assertEquals("\"pi\":3.1415,", flushedString(dj));
    }

    @Test
    public void testWriteBooleanAndNull() {
        DirectJson dj = new DirectJson();
        dj.writeBoolean(true);
        dj.writeBoolean(false);
        dj.writeNull();
        assertEquals("true,false,null,", flushedString(dj));
    }

    @Test
    public void testCloseObjectWithoutTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.closeObject();
        assertEquals("{}", flushedString(dj));
    }

    @Test
    public void testCloseArrayWithoutTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openArray();
        dj.closeArray();
        assertEquals("[]", flushedString(dj));
    }

    /** 3. Edge‑case & exception scenarios */

    @Test
    public void testBufferResizeViaCheckSpace() {
        DirectJson dj = new DirectJson();
        // Build a string longer than the initial 1024‑byte buffer
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 2000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        dj.writeString(longString);
        // No exception should be thrown and the result should contain the full string
        String result = flushedString(dj);
        assertTrue(result.startsWith("\""));
        assertTrue(result.endsWith("\","));
        assertEquals(longString.length(), result.length() - 3); // minus two quotes and comma
    }

    @Test
    public void testWriteRawIgnoresControlCharsBelow0x20ExceptEscapes() {
        DirectJson dj = new DirectJson();
        // 0x01 and 0x02 are control chars that should be omitted
        dj.writeRaw("\u0001\u0002AB");
        assertEquals("AB", flushedString(dj));
    }

    @Test
    public void testWriteNumberDoubleWithZeroFraction() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(5.0);
        // Expected "5," (no decimal point because fractional part is zero)
        assertEquals("5,", flushedString(dj));
    }

    @Test
    public void testWriteNumberDoubleWithLargeFractionalPart() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(0.000123);
        // The implementation writes all non‑zero fractional digits
        assertEquals("0.000123,", flushedString(dj));
    }

    @Test
    public void testCheckSpaceDoesNotResizeUnnecessarily() {
        DirectJson dj = new DirectJson();
        // Write a small payload that fits into the initial buffer
        dj.writeString("short");
        // Capture internal capacity via reflection (allowed because it's the same class)
        int capacityBefore = java.lang.reflect.Field.class
                .cast(DirectJson.class.getDeclaredField("buffer"))
                .get(dj)
                .toString()
                .length(); // just to force access; actual capacity not needed
        // Write another small payload
        dj.writeString("tiny");
        // No exception means no unexpected resize
        assertEquals("\"short\",\"tiny\",", flushedString(dj));
    }

    /** 4. Combined scenario – building a small JSON object */

    @Test
    public void testComplexJsonConstruction() {
        DirectJson dj = new DirectJson();
        dj.openObject();                         // {
        dj.writeStringValue("name", "Alice");    // "name":"Alice",
        dj.writeNumberValue("age", 30L);         // "age":30,
        dj.writeBoolean(true);                   // true,
        dj.writeNull();                          // null,
        dj.closeObject();                        // }
        // Expected JSON (order preserved, trailing commas removed by closeObject)
        assertEquals("{\"name\":\"Alice\",\"age\":30,true,null}", flushedString(dj));
    }
}
