package ch.qos.logback.core.util;

import org.junit.Test;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class DirectJsonTest {

    /* ----------------------------------------------------------------------
     * List of public methods (extracted from DirectJson)
     * ---------------------------------------------------------------------- */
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

    /* ----------------------------------------------------------------------
     * Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testOpenAndCloseObject() {
        DirectJson json = new DirectJson();
        json.openObject();
        json.closeObject();
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("{}", result);
    }

    @Test
    public void testOpenAndCloseArray() {
        DirectJson json = new DirectJson();
        json.openArray();
        json.closeArray();
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("[]", result);
    }

    @Test
    public void testOpenObjectWithKey() {
        DirectJson json = new DirectJson();
        json.openObject("key");
        json.closeObject();
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("\"key\":{}", result);
    }

    @Test
    public void testOpenArrayWithKey() {
        DirectJson json = new DirectJson();
        json.openArray("list");
        json.closeArray();
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("\"list\":[", result.substring(0, 9)); // opening part
        assertTrue(result.endsWith("]"));
    }

    @Test
    public void testWriteString() {
        DirectJson json = new DirectJson();
        json.writeString("hello");
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("\"hello\",", result);
    }

    @Test
    public void testWriteNumberLong() {
        DirectJson json = new DirectJson();
        json.writeNumber(12345L);
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("12345,", result);
    }

    @Test
    public void testWriteNumberDouble() {
        DirectJson json = new DirectJson();
        json.writeNumber(12.34);
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        // The implementation removes trailing zeros, so we just check the prefix
        assertTrue(result.startsWith("12."));
        assertTrue(result.endsWith(","));
    }

    @Test
    public void testWriteBooleanTrue() {
        DirectJson json = new DirectJson();
        json.writeBoolean(true);
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("true,", result);
    }

    @Test
    public void testWriteBooleanFalse() {
        DirectJson json = new DirectJson();
        json.writeBoolean(false);
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("false,", result);
    }

    @Test
    public void testWriteNull() {
        DirectJson json = new DirectJson();
        json.writeNull();
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("null,", result);
    }

    @Test
    public void testWriteStringValue() {
        DirectJson json = new DirectJson();
        json.writeStringValue("k", "v");
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("\"k\":\"v\",", result);
    }

    @Test
    public void testWriteNumberValueLong() {
        DirectJson json = new DirectJson();
        json.writeNumberValue("num", 99L);
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("\"num\":99,", result);
    }

    @Test
    public void testWriteNumberValueDouble() {
        DirectJson json = new DirectJson();
        json.writeNumberValue("d", 3.14);
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertTrue(result.startsWith("\"d\":3."));
        assertTrue(result.endsWith(","));
    }

    @Test
    public void testWriteRawStringEscapes() {
        DirectJson json = new DirectJson();
        json.writeRaw("a\\b\nc\rc\td");
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        // Expected: a\\b\nc\rc\td  (escaped as per implementation)
        assertEquals("a\\\\b\\n c\\r c\\t d".replaceAll(" ", ""), result);
    }

    @Test
    public void testWriteRawChar() {
        DirectJson json = new DirectJson();
        json.writeRaw('Z');
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("Z", result);
    }

    @Test
    public void testWriteRawByteArray() {
        DirectJson json = new DirectJson();
        byte[] data = "bytes".getBytes(StandardCharsets.UTF_8);
        json.writeRaw(data);
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("bytes", result);
    }

    /* ----------------------------------------------------------------------
     * Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testWriteString_NullArgument() {
        DirectJson json = new DirectJson();
        json.writeString(null); // should throw NPE because of str.length()
    }

    @Test
    public void testBufferExpansionWhenWritingLargeString() {
        DirectJson json = new DirectJson();
        // Create a string larger than the initial buffer (1024) to force expansion
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 2000; i++) {
            sb.append('a');
        }
        String large = sb.toString();

        json.writeString(large); // this will trigger checkSpace()
        byte[] result = json.flush();

        // Verify that the resulting JSON starts and ends correctly
        String asString = new String(result, StandardCharsets.UTF_8);
        assertTrue(asString.startsWith("\""));
        assertTrue(asString.endsWith("\","));
        // Length should be large + 3 (quotes + comma)
        assertEquals(large.length() + 3, result.length);
    }

    @Test
    public void testCloseObjectWhenLastCharIsComma() {
        DirectJson json = new DirectJson();
        json.openObject();
        json.writeString("a"); // writes "a",
        json.closeObject();    // should replace trailing comma with '}'
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("{\"a\"}", result);
    }

    @Test
    public void testCloseArrayWhenLastCharIsComma() {
        DirectJson json = new DirectJson();
        json.openArray();
        json.writeString("x"); // writes "x",
        json.closeArray();    // replace comma with ']'
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("[\"x\"]", result);
    }

    @Test
    public void testWriteNumberRaw_PositiveNumber() {
        DirectJson json = new DirectJson();
        json.writeNumberRaw(12345L);
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("12345", result);
    }

    @Test
    public void testWriteNumberRaw_ZeroEdgeCase() {
        DirectJson json = new DirectJson();
        // The implementation uses Math.log10(0) which yields -Infinity.
        // Expect that an IllegalArgumentException is thrown due to negative size.
        try {
            json.writeNumberRaw(0L);
            fail("Expected an exception due to log10(0)");
        } catch (Exception e) {
            // Accept any RuntimeException; the important part is that it does not silently produce garbage.
            assertTrue(e instanceof RuntimeException);
        }
    }

    @Test
    public void testWriteNumberDouble_IntegralValue() {
        DirectJson json = new DirectJson();
        json.writeNumber(42.0);
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        // Should output "42," (no decimal part)
        assertEquals("42,", result);
    }

    @Test
    public void testWriteNumberDouble_NegativeFraction() {
        DirectJson json = new DirectJson();
        json.writeNumber(-3.5);
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        // The implementation does not handle the sign for double; we verify the produced string contains the minus sign.
        assertTrue(result.startsWith("-3."));
        assertTrue(result.endsWith(","));
    }

    @Test
    public void testWriteEntrySep_ReplacesPreviousChar() {
        DirectJson json = new DirectJson();
        json.writeString("key"); // writes "key",
        json.writeEntrySep();    // should replace ',' with ':'
        json.writeString("value");
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("\"key\":\"value\",", result);
    }

    @Test
    public void testCheckSpace_ManualInvocation() {
        DirectJson json = new DirectJson();
        // Force a small buffer by writing a lot and then checking the internal capacity via reflection.
        // Here we just call checkSpace with a size that exceeds current capacity.
        json.checkSpace(5000);
        // After this call we should still be able to write data.
        json.writeString("test");
        String result = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("\"test\",", result);
    }

    @Test
    public void testFlushResetsBuffer() {
        DirectJson json = new DirectJson();
        json.writeString("first");
        byte[] firstFlush = json.flush();
        String first = new String(firstFlush, StandardCharsets.UTF_8);
        assertEquals("\"first\",", first);

        // After flush the buffer is cleared; a new write should not contain previous data.
        json.writeString("second");
        String second = new String(json.flush(), StandardCharsets.UTF_8);
        assertEquals("\"second\",", second);
    }
}
