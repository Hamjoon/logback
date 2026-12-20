package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Comprehensive JUnit‑4 test suite for {@link DirectJson}.
 * The tests cover every public method, edge cases and internal
 * buffer‑growth logic.
 */
public class DirectJsonTest {

    /** Helper to obtain the current buffer content as a UTF‑8 string. */
    private static String dump(DirectJson dj) {
        return new String(dj.flush(), StandardCharsets.UTF_8);
    }

    @Test
    public void testOpenAndCloseObjectWithoutComma() {
        DirectJson dj = new DirectJson();
        dj.openObject();          // {
        dj.closeObject();         // }
        assertEquals("{}", dump(dj));
    }

    @Test
    public void testOpenAndCloseObjectWithTrailingCommaReplaced() {
        DirectJson dj = new DirectJson();
        dj.openObject();          // {
        dj.writeString("name");   // "name",
        dj.closeObject();         // "name"}
        assertEquals("{\"name\"}", dump(dj));
    }

    @Test
    public void testOpenAndCloseArrayWithoutComma() {
        DirectJson dj = new DirectJson();
        dj.openArray();           // [
        dj.closeArray();          // ]
        assertEquals("[]", dump(dj));
    }

    @Test
    public void testOpenAndCloseArrayWithTrailingCommaReplaced() {
        DirectJson dj = new DirectJson();
        dj.openArray();               // [
        dj.writeNumber(7L);           // 7,
        dj.closeArray();              // 7]
        assertEquals("[7]", dump(dj));
    }

    @Test
    public void testOpenObjectWithKeyAndOpenArrayWithKey() {
        DirectJson dj = new DirectJson();
        dj.openObject("obj");          // "obj":
        dj.openArray("arr");           // "arr":
        // after the two calls the buffer should be:
        // "obj":{ "arr":[
        assertEquals("\"obj\":{ \"arr\":[", dump(dj));
    }

    @Test
    public void testWriteRawEscapesAndUnicode() {
        DirectJson dj = new DirectJson();
        String raw = "a\\b\nc\rd\te\u00A0"; // includes backslash, LF, CR, TAB, NBSP
        dj.writeRaw(raw);
        // Expected representation:
        // a\\b\nc\rd\te<UTF‑8 NBSP>
        // NBSP (U+00A0) in UTF‑8 is 0xC2 0xA0
        String expected = "a\\\\b\\n" + "c\\r" + "d\\t" + "e" + new String(new byte[]{(byte)0xC2, (byte)0xA0}, StandardCharsets.UTF_8);
        assertEquals(expected, dump(dj));
    }

    @Test
    public void testWriteRawCharAndByteArray() {
        DirectJson dj = new DirectJson();
        dj.writeRaw('X');
        dj.writeRaw(new byte[]{'Y', 'Z'});
        assertEquals("XYZ", dump(dj));
    }

    @Test
    public void testWriteQuoteAndSeparator() {
        DirectJson dj = new DirectJson();
        dj.writeQuote();   // "
        dj.writeSep();     // ,
        assertEquals("\",", dump(dj));
    }

    @Test
    public void testWriteStringAndEntrySeparator() {
        DirectJson dj = new DirectJson();
        dj.writeString("key"); // "key",
        dj.writeEntrySep();    // "key":
        assertEquals("\"key\":", dump(dj));
    }

    @Test
    public void testWriteNumberRaw() {
        DirectJson dj = new DirectJson();
        dj.writeNumberRaw(12345L);
        assertEquals("12345", dump(dj));
    }

    @Test
    public void testWriteNumberLong() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(9876L);
        assertEquals("9876,", dump(dj));
    }

    @Test
    public void testWriteNumberDouble() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(12.34);
        // The implementation writes whole part, dot, then each fractional digit.
        assertEquals("12.34,", dump(dj));
    }

    @Test
    public void testWriteStringValue() {
        DirectJson dj = new DirectJson();
        dj.writeStringValue("k", "v");
        // Expected: "k":"v",
        assertEquals("\"k\":\"v\",", dump(dj));
    }

    @Test
    public void testWriteNumberValueLong() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("num", 42L);
        // Expected: "num":42,
        assertEquals("\"num\":42,", dump(dj));
    }

    @Test
    public void testWriteNumberValueDouble() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("d", 3.1415);
        // Expected: "d":3.1415,
        assertEquals("\"d\":3.1415,", dump(dj));
    }

    @Test
    public void testWriteBooleanAndNull() {
        DirectJson dj = new DirectJson();
        dj.writeBoolean(true);
        dj.writeBoolean(false);
        dj.writeNull();
        // Expected: true,false,null,
        assertEquals("true,false,null,", dump(dj));
    }

    @Test
    public void testCheckSpaceTriggersResize() {
        DirectJson dj = new DirectJson();
        // Build a string longer than the initial capacity (1024).
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 2000; i++) {
            sb.append('x');
        }
        String longStr = sb.toString();

        // writeString checks space internally and should cause a resize.
        dj.writeString(longStr);
        // The output should be a quoted long string followed by a comma.
        String result = dump(dj);
        assertTrue(result.startsWith("\""));
        assertTrue(result.endsWith("\","));
        assertEquals(longStr.length() + 3, result.length()); // quote + content + quote + comma
    }

    @Test
    public void testFlushClearsBuffer() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.writeString("a");
        dj.closeObject();
        byte[] first = dj.flush();
        assertEquals("{\"a\"}", new String(first, StandardCharsets.UTF_8));

        // After flush the buffer must be empty; a subsequent write should start fresh.
        dj.writeNumber(5L);
        assertEquals("5,", dump(dj));
    }
}
