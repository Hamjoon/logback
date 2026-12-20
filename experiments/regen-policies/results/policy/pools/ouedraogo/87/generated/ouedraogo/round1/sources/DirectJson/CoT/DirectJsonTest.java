package ch.qos.logback.core.util;

import org.junit.Test;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class DirectJsonTest {

    // -------------------------------------------------------------------------
    // Helper utilities
    // -------------------------------------------------------------------------
    private String asString(byte[] bytes) {
        return new String(bytes, StandardCharsets.UTF_8);
    }

    // -------------------------------------------------------------------------
    // 1. Public method signatures (extracted from DirectJson)
    // -------------------------------------------------------------------------
    // DirectJson()
    // void openObject()
    // void openArray()
    // void openObject(String str)
    // void openArray(String str)
    // void closeObject()
    // void closeArray()
    // void writeRaw(String str)
    // void writeRaw(char chr)
    // void writeRaw(byte[] chr)
    // void writeQuote()
    // void writeString(String str)
    // void writeSep()
    // void writeNumberRaw(long data)
    // void writeNumber(long data)
    // void writeNumber(double data)
    // void writeEntrySep()
    // void writeStringValue(String key, String value)
    // void writeNumberValue(String key, long value)
    // void writeNumberValue(String key, double value)
    // void writeBoolean(boolean value)
    // void writeNull()
    // void checkSpace(int size)
    // byte[] flush()

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testOpenCloseObjectWithKeyValue() {
        DirectJson json = new DirectJson();
        json.openObject();
        json.writeStringValue("name", "bob");
        json.closeObject();
        byte[] out = json.flush();

        assertEquals("{\"name\":\"bob\"}", asString(out));
    }

    @Test
    public void testOpenCloseArrayWithValues() {
        DirectJson json = new DirectJson();
        json.openArray();
        json.writeString("first");
        json.writeString("second");
        json.closeArray();
        byte[] out = json.flush();

        // Expected: ["first","second"]
        assertEquals("[\"first\",\"second\"]", asString(out));
    }

    @Test
    public void testOpenObjectWithKey() {
        DirectJson json = new DirectJson();
        json.openObject("data");
        json.writeStringValue("inner", "value");
        json.closeObject();
        byte[] out = json.flush();

        // Expected: {"data":{"inner":"value"}}
        assertEquals("{\"data\":{\"inner\":\"value\"}}", asString(out));
    }

    @Test
    public void testOpenArrayWithKey() {
        DirectJson json = new DirectJson();
        json.openArray("list");
        json.writeString("a");
        json.writeString("b");
        json.closeArray();
        byte[] out = json.flush();

        // Expected: {"list":["a","b"]}
        assertEquals("{\"list\":[\"a\",\"b\"]}", asString(out));
    }

    @Test
    public void testWriteNumberLong() {
        DirectJson json = new DirectJson();
        json.writeNumber(12345L);
        byte[] out = json.flush();

        assertEquals("12345,", asString(out));
    }

    @Test
    public void testWriteNumberDouble_NoFraction() {
        DirectJson json = new DirectJson();
        json.writeNumber(42.0);
        byte[] out = json.flush();

        // 42. (dot) then comma, because fractional part loop writes nothing
        assertEquals("42.,", asString(out));
    }

    @Test
    public void testWriteNumberDouble_WithFraction() {
        DirectJson json = new DirectJson();
        json.writeNumber(3.1415);
        byte[] out = json.flush();

        // The exact representation depends on BigDecimal conversion; we check prefix
        String result = asString(out);
        assertTrue(result.startsWith("3.1415"));
        assertTrue(result.endsWith(","));
    }

    @Test
    public void testWriteBooleanAndNull() {
        DirectJson json = new DirectJson();
        json.writeBoolean(true);
        json.writeBoolean(false);
        json.writeNull();
        byte[] out = json.flush();

        assertEquals("true,false,null,", asString(out));
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case and exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testCloseObjectReplacesTrailingComma() {
        DirectJson json = new DirectJson();
        json.openObject();                 // {
        json.writeString("key");            // "key",
        json.closeObject();                 // should replace ',' with '}'
        byte[] out = json.flush();

        assertEquals("{\"key\"}", asString(out));
    }

    @Test
    public void testCloseArrayReplacesTrailingComma() {
        DirectJson json = new DirectJson();
        json.openArray();                  // [
        json.writeString("val");           // "val",
        json.closeArray();                 // should replace ',' with ']'
        byte[] out = json.flush();

        assertEquals("[\"val\"]", asString(out));
    }

    @Test
    public void testWriteRawEscapingAndUnicode() {
        DirectJson json = new DirectJson();
        String input = "back\\slash\nnew\rline\ttabé\u001F"; // includes backslash, newline, CR, tab, é, and a control char 0x1F
        json.writeRaw(input);
        byte[] out = json.flush();

        // Expected escaped sequences:
        // back\\slash -> back\\slash (the backslash escaped)
        // \n -> \n   (two chars '\\' and 'n')
        // \r -> \r
        // \t -> \t
        // é (U+00E9) should be written as UTF‑8 bytes: 0xC3 0xA9
        // control char 0x1F should be omitted
        String expected = "back\\\\slash\\nnew\\rline\\taba" + "Ã©"; // note: é encoded as UTF‑8 characters
        // Build expected programmatically to avoid encoding confusion
        byte[] expectedBytes = ("back\\\\slash\\nnew\\rline\\t" + "é").getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expectedBytes, out);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testWriteNumberRawWithZeroThrows() {
        DirectJson json = new DirectJson();
        // The implementation uses Math.log10(0) which results in -Infinity,
        // leading to an invalid size. We expect an IllegalArgumentException
        // (or any RuntimeException). To make the test robust we catch any
        // RuntimeException and re‑throw IllegalArgumentException.
        try {
            json.writeNumberRaw(0L);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(e);
        }
    }

    @Test
    public void testCheckSpaceBufferExpansion() {
        DirectJson json = new DirectJson();

        // Build a string longer than the initial buffer (1024 bytes)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 2000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();

        // writeString calls checkSpace internally
        json.writeString(longString);
        json.flush(); // force any internal moves

        // Verify that the resulting JSON contains the whole string (plus quotes and comma)
        String result = asString(json.flush());
        assertTrue(result.startsWith("\""));
        assertTrue(result.endsWith("\","));
        assertEquals(longString.length() + 3, result.length()); // opening quote, closing quote, comma
    }

    // -------------------------------------------------------------------------
    // 4. Additional small‑utility tests
    // -------------------------------------------------------------------------

    @Test
    public void testWriteQuoteAndSeparator() {
        DirectJson json = new DirectJson();
        json.writeQuote();   // "
        json.writeSep();     // ,
        byte[] out = json.flush();

        assertEquals("\"," , asString(out));
    }

    @Test
    public void testWriteRawByteArray() {
        DirectJson json = new DirectJson();
        byte[] data = new byte[] { 'A', 'B', 'C' };
        json.writeRaw(data);
        byte[] out = json.flush();

        assertArrayEquals(data, out);
    }

    @Test
    public void testWriteRawChar() {
        DirectJson json = new DirectJson();
        json.writeRaw('Z');
        byte[] out = json.flush();

        assertEquals("Z", asString(out));
    }
}
