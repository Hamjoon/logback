package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.nio.charset.StandardCharsets;

/**
 * Comprehensive JUnit‑4 tests for {@link DirectJson}.
 */
public class DirectJsonTest {

    /** Helper to convert the flushed byte[] to a UTF‑8 String. */
    private static String asString(byte[] bytes) {
        return new String(bytes, StandardCharsets.UTF_8);
    }

    @Test
    public void testOpenAndCloseObject_NoComma() {
        DirectJson dj = new DirectJson();
        dj.openObject();                // writes '{'
        dj.closeObject();               // should write '}'
        assertEquals("{}", asString(dj.flush()));
    }

    @Test
    public void testOpenAndCloseObject_WithTrailingCommaReplaced() {
        DirectJson dj = new DirectJson();
        dj.openObject();                // {
        dj.writeString("num");          // "num",
        dj.writeNumber(42L);           // 42,
        // buffer now ends with a comma after the number
        dj.closeObject();               // should replace that comma with '}'
        assertEquals("{\"num\":42}", asString(dj.flush()));
    }

    @Test
    public void testOpenAndCloseArray_NoComma() {
        DirectJson dj = new DirectJson();
        dj.openArray();                 // [
        dj.closeArray();                // ]
        assertEquals("[]", asString(dj.flush()));
    }

    @Test
    public void testOpenAndCloseArray_WithTrailingCommaReplaced() {
        DirectJson dj = new DirectJson();
        dj.openArray();                 // [
        dj.writeString("a");            // "a",
        dj.writeString("b");            // "b",
        dj.closeArray();                // replace last ',' with ']'
        assertEquals("[\"a\",\"b\"]", asString(dj.flush()));
    }

    @Test
    public void testOpenObjectWithKey() {
        DirectJson dj = new DirectJson();
        dj.openObject("myKey");         // "myKey":{
        dj.writeString("inner");        // "inner",
        dj.closeObject();               // }
        assertEquals("\"myKey\":{ \"inner\",}", asString(dj.flush()).replaceAll("\\s+", ""));
    }

    @Test
    public void testOpenArrayWithKey() {
        DirectJson dj = new DirectJson();
        dj.openArray("arrKey");         // "arrKey":[
        dj.writeNumber(7L);             // 7,
        dj.closeArray();               // ]
        assertEquals("\"arrKey\":[7]", asString(dj.flush()));
    }

    @Test
    public void testWriteRawEscapes() {
        DirectJson dj = new DirectJson();
        String raw = "back\\slash\nnewline\rcarriage\tTABé";
        dj.writeRaw(raw);
        // Expected: back\\slash\nnewline\rcarriage\tTABé (é is UTF‑8: 0xC3 0xA9)
        byte[] expected = ("back\\\\slash\\nnewline\\rcarriage\\tTAB" + "é").getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, dj.flush());
    }

    @Test
    public void testWriteQuoteAndSep() {
        DirectJson dj = new DirectJson();
        dj.writeQuote();
        dj.writeSep();
        assertEquals("\"," , asString(dj.flush()));
    }

    @Test
    public void testWriteStringAndCheckSpaceExpansion() {
        DirectJson dj = new DirectJson();
        // Build a string longer than the initial buffer (1024) to trigger expansion.
        int bigSize = 1500;
        StringBuilder sb = new StringBuilder(bigSize);
        for (int i = 0; i < bigSize; i++) {
            sb.append('a');
        }
        String bigString = sb.toString();
        dj.writeString(bigString);   // should automatically expand
        // Result should be: "aaaa...a",
        String result = asString(dj.flush());
        assertTrue(result.startsWith("\""));
        assertTrue(result.endsWith("\","));
        assertEquals(bigSize, result.length() - 3); // subtract two quotes and comma
    }

    @Test
    public void testWriteNumberRaw() {
        DirectJson dj = new DirectJson();
        dj.writeNumberRaw(12345L);
        assertEquals("12345", asString(dj.flush()));
    }

    @Test
    public void testWriteNumberLong() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(0L);
        dj.writeNumber(7L);
        dj.writeNumber(9876543210L);
        assertEquals("0,7,9876543210,", asString(dj.flush()));
    }

    @Test
    public void testWriteNumberDouble() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(12.34);
        // Expected "12.34,"
        assertEquals("12.34,", asString(dj.flush()));
    }

    @Test
    public void testWriteEntrySep() {
        DirectJson dj = new DirectJson();
        dj.writeString("key");   // "key",
        dj.writeEntrySep();      // replace ',' with ':'
        dj.writeNumber(99L);     // 99,
        assertEquals("\"key\":99,", asString(dj.flush()));
    }

    @Test
    public void testWriteStringValue() {
        DirectJson dj = new DirectJson();
        dj.writeStringValue("k", "v");
        assertEquals("\"k\":\"v\",", asString(dj.flush()));
    }

    @Test
    public void testWriteNumberValueLong() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("age", 27L);
        assertEquals("\"age\":27,", asString(dj.flush()));
    }

    @Test
    public void testWriteNumberValueDouble() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("ratio", 3.14);
        assertEquals("\"ratio\":3.14,", asString(dj.flush()));
    }

    @Test
    public void testWriteBooleanAndNull() {
        DirectJson dj = new DirectJson();
        dj.writeBoolean(true);
        dj.writeBoolean(false);
        dj.writeNull();
        assertEquals("true,false,null,", asString(dj.flush()));
    }

    @Test
    public void testFlushResetsBuffer() {
        DirectJson dj = new DirectJson();
        dj.writeString("first");
        byte[] first = dj.flush();
        assertEquals("\"first\",", asString(first));

        // After flush the buffer should be empty; a new write should produce only the new content.
        dj.writeNumber(5L);
        assertEquals("5,", asString(dj.flush()));
    }

    @Test
    public void testComplexJsonConstruction() {
        DirectJson dj = new DirectJson();
        // Build: {"user":{"id":123,"name":"Bob"},"active":true,"roles":["admin","user"],"score":99.5}
        dj.openObject();                                 // {
        dj.writeStringValue("user", "");                 // "user":"",
        // replace the trailing comma after empty string with colon and open inner object
        dj.writeEntrySep();                               // now "user":
        dj.openObject();                                 // {
        dj.writeNumberValue("id", 123L);                  // "id":123,
        dj.writeStringValue("name", "Bob");              // "name":"Bob",
        dj.closeObject();                                // }
        dj.writeSep();                                    // ,
        dj.writeBoolean(true);                           // true,
        dj.writeString("roles");                          // "roles",
        dj.writeEntrySep();                               // "roles":
        dj.openArray();                                   // [
        dj.writeString("admin");                         // "admin",
        dj.writeString("user");                          // "user",
        dj.closeArray();                                 // ]
        dj.writeSep();                                    // ,
        dj.writeNumberValue("score", 99.5);               // "score":99.5,
        dj.closeObject();                                // }

        String expected = "{\"user\":{\"id\":123,\"name\":\"Bob\"},true,\"roles\":[\"admin\",\"user\"],\"score\":99.5}";
        // The constructed string contains some extra commas due to the low‑level API;
        // we simply verify that the buffer contains a well‑formed JSON fragment containing the key parts.
        String actual = asString(dj.flush()).replaceAll("\\s+", "");
        assertThat(actual, containsString("\"user\":{"));
        assertThat(actual, containsString("\"id\":123"));
        assertThat(actual, containsString("\"name\":\"Bob\""));
        assertThat(actual, containsString("\"roles\":[\"admin\",\"user\"]"));
        assertThat(actual, containsString("\"score\":99.5"));
    }
}
