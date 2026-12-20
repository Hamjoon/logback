package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.nio.charset.StandardCharsets;

/**
 * Comprehensive JUnit4 test suite for {@link DirectJson}.
 *
 * The tests cover:
 * <ul>
 *   <li>Object/array delimiters and proper comma/colon handling</li>
 *   <li>String quoting, escaping and raw writing</li>
 *   <li>Number writing (long, double, raw) including edge values</li>
 *   <li>Boolean and null literals</li>
 *   <li>Dynamic buffer growth via {@code checkSpace}</li>
 *   <li>Flush semantics (content retrieval and buffer reset)</li>
 * </ul>
 */
public class DirectJsonTest {

    /** Helper that converts the current buffer content to a UTF‑8 string. */
    private static String asString(DirectJson dj) {
        return new String(dj.flush(), StandardCharsets.UTF_8);
    }

    /* -------------------------------------------------------------
     *  Basic object/array opening & closing
     * ------------------------------------------------------------- */

    @Test
    public void testOpenCloseObjectSimple() {
        DirectJson dj = new DirectJson();
        dj.openObject();                     // {
        dj.writeStringValue("k", "v");       // "k":"v",
        dj.closeObject();                    // replace trailing ',' with '}'

        assertEquals("{\"k\":\"v\"}", asString(dj));
    }

    @Test
    public void testOpenCloseArraySimple() {
        DirectJson dj = new DirectJson();
        dj.openArray();                      // [
        dj.writeString("a");                 // "a",
        dj.closeArray();                     // replace trailing ',' with ']'

        assertEquals("[\"a\"]", asString(dj));
    }

    @Test
    public void testOpenObjectWithKey() {
        DirectJson dj = new DirectJson();
        dj.openObject("inner");              // "inner":
        dj.openObject();                     // {
        dj.writeStringValue("x", "y");       // "x":"y",
        dj.closeObject();                    // }
        dj.closeObject();                    // replace ',' after inner object

        assertEquals("{\"inner\":{\"x\":\"y\"}}", asString(dj));
    }

    @Test
    public void testOpenArrayWithKey() {
        DirectJson dj = new DirectJson();
        dj.openArray("list");                // "list":
        dj.openArray();                      // [
        dj.writeString("elem");              // "elem",
        dj.closeArray();                     // ]
        dj.closeArray();                     // replace ',' after inner array

        assertEquals("{\"list\":[\"elem\"]}", asString(dj));
    }

    @Test
    public void testCloseObjectWhenNoTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        // write a number (which ends with a comma) then overwrite the comma
        dj.writeNumber(42L);                 // 42,
        // manually move back one position and replace the comma with a space
        // (simulating a scenario where the last char is not a comma)
        dj.buffer.position(dj.buffer.position() - 1);
        dj.buffer.put((byte) ' ');
        dj.closeObject();                    // should just append '}'

        assertEquals("{42 }", asString(dj));
    }

    /* -------------------------------------------------------------
     *  Raw writing and escaping
     * ------------------------------------------------------------- */

    @Test
    public void testWriteRawEscapesAllSpecialChars() {
        DirectJson dj = new DirectJson();
        String raw = "back\\slash\nnew\rline\ttab\u00A9"; // includes © (U+00A9)
        dj.writeRaw(raw);
        // Expected byte sequence:
        // back\\slash\nnew\rline\ttab©
        byte[] expected = ("back\\\\slash\\nnew\\rline\\ttab©").getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, dj.flush());
    }

    @Test
    public void testWriteRawCharAndByteArray() {
        DirectJson dj = new DirectJson();
        dj.writeRaw('A');
        dj.writeRaw(new byte[]{'B', 'C'});
        assertEquals("ABC", asString(dj));
    }

    /* -------------------------------------------------------------
     *  String handling
     * ------------------------------------------------------------- */

    @Test
    public void testWriteStringAddsQuotesAndComma() {
        DirectJson dj = new DirectJson();
        dj.writeString("hello");
        assertEquals("\"hello\",", asString(dj));
    }

    @Test
    public void testWriteStringValueProducesKeyColonValue() {
        DirectJson dj = new DirectJson();
        dj.writeStringValue("key", "value");
        // writeStringValue writes "key": then entrySep (:) then "value",
        assertEquals("{\"key\":\"value\"}", asString(dj));
    }

    @Test
    public void testWriteEntrySepReplacesLastCommaWithColon() {
        DirectJson dj = new DirectJson();
        dj.writeString("foo");   // "foo",
        dj.writeEntrySep();      // becomes "foo":
        assertEquals("\"foo\":", asString(dj));
    }

    /* -------------------------------------------------------------
     *  Number handling
     * ------------------------------------------------------------- */

    @Test
    public void testWriteNumberRawWritesDigitsWithoutComma() {
        DirectJson dj = new DirectJson();
        dj.writeNumberRaw(12345L);
        assertEquals("12345", asString(dj));
    }

    @Test
    public void testWriteNumberLongZeroAndPositive() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(0L);
        dj.writeNumber(7L);
        assertEquals("0,7,", asString(dj));
    }

    @Test
    public void testWriteNumberDoubleWholeAndFractionalParts() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(12.34);
        // Expected: 12.34,
        assertEquals("12.34,", asString(dj));
    }

    @Test
    public void testWriteNumberDoubleWithTrailingZeros() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(5.0);
        // BigDecimal strips trailing zeroes, so result should be "5,"
        assertEquals("5,", asString(dj));
    }

    /* -------------------------------------------------------------
     *  Boolean and null literals
     * ------------------------------------------------------------- */

    @Test
    public void testWriteBooleanTrueAndFalse() {
        DirectJson dj = new DirectJson();
        dj.writeBoolean(true);
        dj.writeBoolean(false);
        assertEquals("true,false,", asString(dj));
    }

    @Test
    public void testWriteNullLiteral() {
        DirectJson dj = new DirectJson();
        dj.writeNull();
        assertEquals("null,", asString(dj));
    }

    /* -------------------------------------------------------------
     *  Buffer growth via checkSpace
     * ------------------------------------------------------------- */

    @Test
    public void testCheckSpaceExpandsBufferBeyondInitialCapacity() {
        DirectJson dj = new DirectJson();
        // Each writeString adds at least 3 bytes (quotes + comma). Write enough to exceed 1024.
        int repetitions = 400; // 400 * ~4 > 1024
        for (int i = 0; i < repetitions; i++) {
            dj.writeString("x" + i);
        }
        // No exception means buffer grew successfully.
        // Verify the beginning and end of the output.
        String result = asString(dj);
        assertTrue(result.startsWith("\"x0\","));
        assertTrue(result.endsWith("\"x399\","));
    }

    /* -------------------------------------------------------------
     *  Flush semantics
     * ------------------------------------------------------------- */

    @Test
    public void testFlushReturnsBytesAndResetsBuffer() {
        DirectJson dj = new DirectJson();
        dj.writeString("first");
        byte[] firstFlush = dj.flush();
        assertEquals("\"first\",", new String(firstFlush, StandardCharsets.UTF_8));

        // After flush the buffer must be empty; writing new data should not contain old data.
        dj.writeString("second");
        assertEquals("\"second\",", asString(dj));
    }

    /* -------------------------------------------------------------
     *  Comprehensive scenario mixing all features
     * ------------------------------------------------------------- */

    @Test
    public void testComplexJsonStructure() {
        DirectJson dj = new DirectJson();

        // {"name":"Alice","age":30,"active":true,"scores":[1,2,3],"meta":{"nullVal":null}}
        dj.openObject();
        dj.writeStringValue("name", "Alice");
        dj.writeNumberValue("age", 30L);
        dj.writeString("active"); // will be overwritten by entrySep
        dj.writeEntrySep();
        dj.writeBoolean(true);
        dj.writeString("scores");
        dj.writeEntrySep();
        dj.openArray();
        dj.writeNumber(1L);
        dj.writeNumber(2L);
        dj.writeNumber(3L);
        dj.closeArray();
        dj.writeString("meta");
        dj.writeEntrySep();
        dj.openObject();
        dj.writeString("nullVal");
        dj.writeEntrySep();
        dj.writeNull();
        dj.closeObject();
        dj.closeObject();

        String expected = "{\"name\":\"Alice\",\"age\":30,\"active\":true,\"scores\":[1,2,3],\"meta\":{\"nullVal\":null}}";
        assertEquals(expected, asString(dj));
    }
}
