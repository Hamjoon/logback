package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.nio.charset.StandardCharsets;

/**
 * Comprehensive JUnit‑4 test suite for {@link DirectJson}.
 *
 * The tests cover every public method, including edge cases such as
 * buffer expansion, escaping of special characters, handling of the
 * trailing separator when closing objects/arrays and the formatting of
 * numbers (both integer and floating point).
 */
public class DirectJsonTest {

    /** Helper that converts the flushed byte array to a UTF‑8 string. */
    private static String asString(DirectJson dj) {
        return new String(dj.flush(), StandardCharsets.UTF_8);
    }

    @Test
    public void testOpenAndCloseObject_NoContent() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.closeObject();
        assertEquals("{}", asString(dj));
    }

    @Test
    public void testOpenAndCloseArray_NoContent() {
        DirectJson dj = new DirectJson();
        dj.openArray();
        dj.closeArray();
        assertEquals("[]", asString(dj));
    }

    @Test
    public void testOpenObjectWithKeyAndClose() {
        DirectJson dj = new DirectJson();
        dj.openObject("person");   // writes "\"person\":" and '{'
        dj.closeObject();          // should close the inner object
        // Result should be: "person":{}
        assertEquals("\"person\":{}", asString(dj));
    }

    @Test
    public void testOpenArrayWithKeyAndClose() {
        DirectJson dj = new DirectJson();
        dj.openArray("items");
        dj.closeArray();
        // Result should be: "items":[]
        assertEquals("\"items\":[", asString(dj).substring(0, 9)); // first part
        assertTrue(asString(dj).endsWith("]"));
    }

    @Test
    public void testCloseObjectReplacesTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.writeStringValue("name", "Bob"); // leaves a trailing ','
        dj.closeObject();                  // should replace that ',' with '}'
        assertEquals("{\"name\":\"Bob\"}", asString(dj));
    }

    @Test
    public void testCloseArrayReplacesTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openArray();
        dj.writeString("elem"); // writes "\"elem\","
        dj.closeArray();        // replace trailing ',' with ']'
        assertEquals("[\"elem\"]", asString(dj));
    }

    @Test
    public void testWriteRawEscapesSpecialCharacters() {
        DirectJson dj = new DirectJson();
        dj.writeRaw("a\\b\nc\rd\tt");
        // Expected literal representation:
        // a \ \ b \ n c \ r d \ t t
        String expected = "a\\\\b\\nc\\rd\\tt";
        assertEquals(expected, asString(dj));
    }

    @Test
    public void testWriteRawUnicodeAndControlCharacters() {
        DirectJson dj = new DirectJson();
        // Unicode character (euro sign) > 0x80 and a control char (0x01)
        dj.writeRaw("\u20AC\u0001X");
        // The control char (0x01) should be omitted, euro sign encoded in UTF‑8 (0xE2 0x82 0xAC)
        byte[] result = dj.flush();
        assertEquals(4, result.length);
        assertArrayEquals(new byte[] {(byte)0xE2, (byte)0x82, (byte)0xAC, (byte)'X'}, result);
    }

    @Test
    public void testWriteQuoteAndSeparator() {
        DirectJson dj = new DirectJson();
        dj.writeQuote();
        dj.writeSep();
        assertArrayEquals(new byte[] {'"', ','}, dj.flush());
    }

    @Test
    public void testWriteNumberRaw() {
        DirectJson dj = new DirectJson();
        dj.writeNumberRaw(12345L);
        assertEquals("12345", asString(dj));
    }

    @Test
    public void testWriteNumberLong() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(0L);
        dj.writeNumber(9876L);
        assertEquals("0,9876,", asString(dj));
    }

    @Test
    public void testWriteNumberDouble_FractionalPart() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(12.34);
        assertEquals("12.34,", asString(dj));
    }

    @Test
    public void testWriteNumberDouble_NoFractionalPart() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(5.0);
        // Implementation writes a dot even if there is no fractional digit
        assertEquals("5.,", asString(dj));
    }

    @Test
    public void testWriteEntrySeparatorReplacesCommaWithColon() {
        DirectJson dj = new DirectJson();
        dj.writeString("key"); // writes "\"key\","
        dj.writeEntrySep();   // replace last ',' with ':'
        assertEquals("\"key\":", asString(dj));
    }

    @Test
    public void testWriteStringValue() {
        DirectJson dj = new DirectJson();
        dj.writeStringValue("city", "Paris");
        // closeObject to replace trailing comma
        dj.closeObject();
        assertEquals("{\"city\":\"Paris\"}", asString(dj));
    }

    @Test
    public void testWriteNumberValue_Long() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("age", 30L);
        dj.closeObject(); // replace trailing ','
        assertEquals("{\"age\":30}", asString(dj));
    }

    @Test
    public void testWriteNumberValue_Double() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("ratio", 2.5);
        dj.closeObject(); // replace trailing ','
        assertEquals("{\"ratio\":2.5}", asString(dj));
    }

    @Test
    public void testWriteBooleanAndNull() {
        DirectJson dj = new DirectJson();
        dj.writeBoolean(true);
        dj.writeBoolean(false);
        dj.writeNull();
        assertEquals("true,false,null,", asString(dj));
    }

    @Test
    public void testCheckSpaceTriggersBufferExpansion() {
        DirectJson dj = new DirectJson();
        // Build a string longer than the initial 1024‑byte buffer.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1100; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        // writeString checks space and should enlarge the buffer.
        dj.writeString(longString);
        // The output should be the quoted string followed by a comma.
        String result = asString(dj);
        assertTrue(result.startsWith("\""));
        assertTrue(result.endsWith("\","));
        // Verify length (2 quotes + comma + original length)
        assertEquals(longString.length() + 3, result.length());
    }

    @Test
    public void testFlushResetsBuffer() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.writeStringValue("a", "b");
        dj.closeObject();
        byte[] first = dj.flush();
        assertEquals("{\"a\":\"b\"}", new String(first, StandardCharsets.UTF_8));

        // After flush the buffer should be empty; a new write produces fresh output.
        dj.writeNumber(42L);
        assertEquals("42,", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteRawByteArray() {
        DirectJson dj = new DirectJson();
        byte[] data = new byte[] { 'x', 'y', 'z' };
        dj.writeRaw(data);
        assertEquals("xyz", asString(dj));
    }

    @Test
    public void testWriteRawChar() {
        DirectJson dj = new DirectJson();
        dj.writeRaw('Q');
        assertEquals("Q", asString(dj));
    }

    @Test
    public void testComplexJsonConstruction() {
        DirectJson dj = new DirectJson();
        dj.openObject();                         // {
        dj.writeStringValue("name", "Alice");    // "name":"Alice",
        dj.writeNumberValue("score", 95L);       // "score":95,
        dj.writeBoolean(true);                  // true,
        dj.writeNull();                          // null,
        dj.openArray("tags");                     // "tags":[
        dj.writeString("fast");                  // "fast",
        dj.writeString("reliable");              // "reliable",
        dj.closeArray();                         // ]
        dj.closeObject();                         // }

        String expected = "{\"name\":\"Alice\",\"score\":95,true,null,\"tags\":[\"fast\",\"reliable\"]}";
        assertEquals(expected, asString(dj));
    }
}
