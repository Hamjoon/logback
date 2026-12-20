package ch.qos.logback.core.util;

import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DirectJsonTest {

    /* Helper to convert flushed bytes to a String */
    private String json(DirectJson dj) {
        return new String(dj.flush(), StandardCharsets.UTF_8);
    }

    @Test
    public void testOpenAndCloseObjectSimple() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.closeObject();

        assertEquals("{}", json(dj));
    }

    @Test
    public void testOpenAndCloseArraySimple() {
        DirectJson dj = new DirectJson();
        dj.openArray();
        dj.closeArray();

        assertEquals("[]", json(dj));
    }

    @Test
    public void testWriteStringAddsQuotesAndComma() {
        DirectJson dj = new DirectJson();
        dj.writeString("hello");

        // writeString writes: "hello",
        assertEquals("\"hello\",", json(dj));
    }

    @Test
    public void testWriteStringValueProducesKeyValuePair() {
        DirectJson dj = new DirectJson();
        dj.writeStringValue("k", "v");

        // "k":"v",
        assertEquals("\"k\":\"v\",", json(dj));
    }

    @Test
    public void testWriteNumberLongZeroAndNonZero() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(0L);
        dj.writeNumber(12345L);

        // 0,12345,
        assertEquals("0,12345,", json(dj));
    }

    @Test
    public void testWriteNumberRawDoesNotAppendComma() {
        DirectJson dj = new DirectJson();
        dj.writeNumberRaw(6789L);
        // raw number without trailing comma
        assertEquals("6789", json(dj));
    }

    @Test
    public void testWriteNumberDoubleTypical() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(123.456);

        // Expect "123.456,"
        assertEquals("123.456,", json(dj));
    }

    @Test
    public void testWriteBooleanTrueAndFalse() {
        DirectJson dj = new DirectJson();
        dj.writeBoolean(true);
        dj.writeBoolean(false);

        assertEquals("true,false,", json(dj));
    }

    @Test
    public void testWriteNull() {
        DirectJson dj = new DirectJson();
        dj.writeNull();

        assertEquals("null,", json(dj));
    }

    @Test
    public void testWriteQuote() {
        DirectJson dj = new DirectJson();
        dj.writeQuote();

        assertEquals("\"", json(dj));
    }

    @Test
    public void testWriteSep() {
        DirectJson dj = new DirectJson();
        dj.writeSep();

        assertEquals(",", json(dj));
    }

    @Test
    public void testWriteEntrySepReplacesLastCommaWithColon() {
        DirectJson dj = new DirectJson();
        dj.writeString("key");          // "key",
        dj.writeEntrySep();             // replace last ',' with ':'
        dj.writeString("value");        // "value",

        // Result should be: "key":"value",
        assertEquals("\"key\":\"value\",", json(dj));
    }

    @Test
    public void testOpenObjectWithKeyAndCloseReplacesTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openObject("person"); // writes "person":{
        dj.writeString("name");  // "name",
        dj.closeObject();        // replaces trailing ',' with '}'

        // Expected: {"person":{"name"}}
        assertEquals("{\"person\":{\"name\"}}", json(dj));
    }

    @Test
    public void testOpenArrayWithKeyAndCloseReplacesTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openArray("list");    // writes "list":[
        dj.writeNumber(1L);      // 1,
        dj.closeArray();         // replaces trailing ',' with ']'

        // Expected: {"list":[1]}
        assertEquals("{\"list\":[1]}", json(dj));
    }

    @Test
    public void testWriteRawEscapesSpecialCharacters() {
        DirectJson dj = new DirectJson();
        dj.writeRaw("line1\nline2\\tab\tend\r");

        // Expected sequence: line1\nline2\\tab\tend\r
        String expected = "line1\\nline2\\\\tab\\tend\\r";
        assertEquals(expected, json(dj));
    }

    @Test
    public void testWriteRawUnicodeCharacter() {
        DirectJson dj = new DirectJson();
        // Unicode character é (U+00E9)
        dj.writeRaw("café");

        // In UTF-8 "café" => 63 61 66 C3 A9
        byte[] expectedBytes = "café".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expectedBytes, dj.flush());
    }

    @Test
    public void testCheckSpaceTriggersBufferGrowth() {
        DirectJson dj = new DirectJson();

        // Write enough key/value pairs to exceed the initial 1024-byte buffer.
        // Each pair roughly 10 bytes, so 200 pairs will exceed it.
        for (int i = 0; i < 200; i++) {
            dj.writeStringValue("k" + i, "v" + i);
        }
        // Close the outer object to make a well‑formed JSON.
        dj.openObject();
        dj.closeObject();

        // Ensure no exception and the output contains the first and last keys.
        String result = json(dj);
        assertThat(result, containsString("\"k0\":\"v0\","));
        assertThat(result, containsString("\"k199\":\"v199\","));
    }

    @Test
    public void testWriteNumberValueLongAndDouble() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("int", 42L);
        dj.writeNumberValue("dbl", 3.14);

        // Expected: "int":42,"dbl":3.14,
        assertEquals("\"int\":42,\"dbl\":3.14,", json(dj));
    }

    @Test
    public void testComplexJsonConstruction() {
        DirectJson dj = new DirectJson();

        // Build: {"user":{"id":123,"name":"Bob"},"active":true,"score":99.5,"tags":["a","b"]}
        dj.openObject();                                 // {
        dj.writeString("user"); dj.writeEntrySep();      // "user":
        dj.openObject();                                 // {
        dj.writeNumberValue("id", 123L);                 // "id":123,
        dj.writeStringValue("name", "Bob");              // "name":"Bob",
        dj.closeObject();                                // }
        dj.writeString("active"); dj.writeEntrySep();    // ,"active":
        dj.writeBoolean(true);                           // true,
        dj.writeString("score"); dj.writeEntrySep();     // ,"score":
        dj.writeNumber(99.5);                             // 99.5,
        dj.writeString("tags"); dj.writeEntrySep();      // ,"tags":
        dj.openArray();                                  // [
        dj.writeString("a");                             // "a",
        dj.writeString("b");                             // "b",
        dj.closeArray();                                 // ]
        dj.closeObject();                                // }

        String expected = "{\"user\":{\"id\":123,\"name\":\"Bob\"},\"active\":true,\"score\":99.5,\"tags\":[\"a\",\"b\"]}";
        assertEquals(expected, json(dj));
    }
}
