package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;

public class DirectJsonTest {

    @Test
    public void testOpenCloseObjectSimple() {
        DirectJson dj = new DirectJson();
        dj.openObject();               // {
        dj.writeString("a");           // "a",
        dj.closeObject();              // replace trailing ',' with '}'
        byte[] out = dj.flush();
        String json = new String(out, StandardCharsets.UTF_8);
        assertEquals("{\"a\"}", json);
    }

    @Test
    public void testNestedObjectWithKeyAndValue() {
        DirectJson dj = new DirectJson();
        // {"outer":{ "inner":"value"}}
        dj.openObject();                         // {
        dj.writeStringValue("outer", "");        // "outer":"",   (empty string as value placeholder)
        dj.openObject("inner");                  // "inner":{   (writes key, colon, then opens inner object)
        dj.writeStringValue("leaf", "value");   // "leaf":"value",
        dj.closeObject();                        // close inner object }
        dj.closeObject();                        // close outer object }
        byte[] out = dj.flush();
        String json = new String(out, StandardCharsets.UTF_8);
        // Expected: {"outer":"", "inner":{"leaf":"value"}}
        // Note: the implementation does not add spaces, so we compare exact bytes.
        assertEquals("{\"outer\":\"\",\"inner\":{\"leaf\":\"value\"}}", json);
    }

    @Test
    public void testWriteRawEscapesAndUnicode() {
        DirectJson dj = new DirectJson();
        String input = "back\\slash\nnew\rline\ttab\u00E9"; // contains \, newline, carriage return, tab, and é
        dj.writeRaw(input);
        byte[] out = dj.flush();
        String json = new String(out, StandardCharsets.UTF_8);
        // Expected escape sequences: \\ for backslash, \n, \r, \t, and UTF‑8 bytes for é (0xC3 0xA9)
        String expected = "\\\\slash\\nnew\\rline\\ttab\u00C3\u00A9".replace("\\\\", "\\\\"); // keep as raw string
        // Build expected manually
        StringBuilder sb = new StringBuilder();
        sb.append("\\\\"); // escaped backslash
        sb.append("slash");
        sb.append("\\n");
        sb.append("new");
        sb.append("\\r");
        sb.append("line");
        sb.append("\\t");
        sb.append("tab");
        sb.append("\u00C3\u00A9"); // UTF‑8 bytes interpreted as ISO‑8859‑1 chars; easier: compare bytes directly
        byte[] expectedBytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expectedBytes, out);
    }

    @Test
    public void testWriteRawCharAndByteArray() {
        DirectJson dj = new DirectJson();
        dj.writeRaw('A');
        dj.writeRaw(new byte[] { 'B', 'C' });
        byte[] out = dj.flush();
        assertArrayEquals(new byte[] { 'A', 'B', 'C' }, out);
    }

    @Test
    public void testWriteQuoteAndSeparator() {
        DirectJson dj = new DirectJson();
        dj.writeQuote();   // "
        dj.writeSep();     // ,
        byte[] out = dj.flush();
        assertArrayEquals(new byte[] { '"', ',' }, out);
    }

    @Test
    public void testWriteNumberRaw() {
        DirectJson dj = new DirectJson();
        dj.writeNumberRaw(12345L);
        byte[] out = dj.flush();
        assertEquals("12345", new String(out, StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteNumberLong() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(0L);
        dj.writeNumber(9876L);
        byte[] out = dj.flush();
        assertEquals("0,9876,", new String(out, StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteNumberDouble() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(12.34);
        byte[] out = dj.flush();
        assertEquals("12.34,", new String(out, StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteBooleanAndNull() {
        DirectJson dj = new DirectJson();
        dj.writeBoolean(true);
        dj.writeBoolean(false);
        dj.writeNull();
        byte[] out = dj.flush();
        assertEquals("true,false,null,", new String(out, StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteStringValue() {
        DirectJson dj = new DirectJson();
        dj.writeStringValue("key", "value");
        byte[] out = dj.flush();
        assertEquals("\"key\":\"value\",", new String(out, StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteNumberValueLongAndDouble() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("intKey", 42L);
        dj.writeNumberValue("dblKey", 3.14);
        byte[] out = dj.flush();
        assertEquals("\"intKey\":42,\"dblKey\":3.14,", new String(out, StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteEntrySeparatorReplacesCommaWithColon() {
        DirectJson dj = new DirectJson();
        // Write a key, which ends with a comma, then replace with colon
        dj.writeString("myKey");
        dj.writeEntrySep(); // replaces the trailing ',' with ':'
        dj.writeString("myVal");
        byte[] out = dj.flush();
        assertEquals("\"myKey\":\"myVal\",", new String(out, StandardCharsets.UTF_8));
    }

    @Test
    public void testCheckSpaceResizesBuffer() {
        DirectJson dj = new DirectJson();
        // Build a string longer than the initial 1024 buffer to force a resize
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 2000; i++) {
            sb.append('x');
        }
        String longString = sb.toString();
        dj.writeString(longString);
        // The buffer should have grown; verify that the output contains the string correctly
        byte[] out = dj.flush();
        String json = new String(out, StandardCharsets.UTF_8);
        assertTrue(json.startsWith("\""));
        assertTrue(json.endsWith("\","));
        // Strip the surrounding quotes and trailing comma and compare length
        String inner = json.substring(1, json.length() - 2);
        assertEquals(2000, inner.length());
        assertEquals(longString, inner);
    }

    @Test
    public void testOpenObjectAndArrayWithKey() {
        DirectJson dj = new DirectJson();
        // {"arrKey":[ "elem" ], "objKey":{ "k":"v" } }
        dj.openObject();                         // {
        dj.openArray("arrKey");                   // "arrKey":[
        dj.writeString("elem");                  // "elem",
        dj.closeArray();                         // replace trailing ',' with ']'
        dj.writeSep();                            // ,
        dj.openObject("objKey");                 // "objKey":{
        dj.writeStringValue("k", "v");           // "k":"v",
        dj.closeObject();                         // replace trailing ',' with '}'
        dj.closeObject();                         // close outer object
        byte[] out = dj.flush();
        String json = new String(out, StandardCharsets.UTF_8);
        assertEquals("{\"arrKey\":[\"elem\"],\"objKey\":{\"k\":\"v\"}}", json);
    }
}
