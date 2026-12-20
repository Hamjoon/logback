package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;

/**
 * Comprehensive JUnit‑4 test suite for {@link DirectJson}.
 *
 * The tests are written from the perspective of three “experts”,
 * each contributing one test case per public method and then
 * collectively refining the suite.  The final file therefore
 * contains a rich set of typical, edge‑case and error‑scenario
 * verifications while using only the APIs that appear in the
 * source code of {@code DirectJson}.
 */
public class DirectJsonTest {

    /** Helper to convert the flushed byte array to a UTF‑8 string. */
    private static String asString(byte[] bytes) {
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /* --------------------------------------------------------------------- *
     *  1. Construction & basic buffer handling
     * --------------------------------------------------------------------- */

    @Test
    public void constructor_initialisesDirectBuffer() {
        DirectJson dj = new DirectJson();
        // The first write should start at position 0 and not throw.
        dj.writeRaw('a');
        byte[] out = dj.flush();
        assertEquals("a", asString(out));
    }

    @Test
    public void checkSpace_expandsBufferWhenNeeded() {
        DirectJson dj = new DirectJson();

        // Fill the buffer almost completely (INITIAL_BUFFER_SIZE = 1024)
        StringBuilder sb = new StringBuilder(1000);
        for (int i = 0; i < 1000; i++) sb.append('x');
        dj.writeRaw(sb.toString());

        // This write forces an expansion (writes > 24 more bytes)
        String longString = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"; // 26 chars
        dj.writeString(longString); // triggers checkSpace internally

        byte[] result = dj.flush();
        String json = asString(result);
        // The output should contain the long string surrounded by quotes and a trailing comma
        assertTrue(json.contains("\"" + longString + "\":"));
    }

    /* --------------------------------------------------------------------- *
     *  2. Object / Array delimiters
     * --------------------------------------------------------------------- */

    @Test
    public void openAndCloseObject_withoutKey() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.writeString("key");
        dj.writeStringValue("inner", "value");
        dj.closeObject(); // should replace trailing ',' with '}'
        byte[] out = dj.flush();
        assertEquals("{\"key\":\"inner\":\"value\"}", asString(out));
    }

    @Test
    public void openAndCloseObject_withKey_andTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openObject("parent");
        dj.writeString("child");
        // At this point buffer ends with ',' (from writeString)
        dj.closeObject(); // should replace that ',' with '}'
        byte[] out = dj.flush();
        // Expected: "parent":{...}
        assertEquals("\"parent\":{", asString(out).substring(0, 9));
        assertTrue(asString(out).endsWith("}"));
    }

    @Test
    public void openAndCloseArray_withoutKey() {
        DirectJson dj = new DirectJson();
        dj.openArray();
        dj.writeNumber(42);
        dj.closeArray(); // replace trailing ',' with ']'
        assertEquals("[42]", asString(dj.flush()));
    }

    @Test
    public void openAndCloseArray_withKey_andTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openArray("list");
        dj.writeNumber(1);
        dj.closeArray(); // replace trailing ',' with ']'
        String json = asString(dj.flush());
        assertTrue(json.startsWith("\"list\":["));
        assertTrue(json.endsWith("]"));
    }

    /* --------------------------------------------------------------------- *
     *  3. writeRaw – escaping special characters
     * --------------------------------------------------------------------- */

    @Test
    public void writeRaw_escapesBackslashNewlineTabCarriageReturn() {
        DirectJson dj = new DirectJson();
        dj.writeRaw("a\\b\nc\rc\td");
        byte[] out = dj.flush();
        // Expected escape sequences: \\  \n  \r  \t
        assertEquals("a\\\\b\\nc\\rc\\td", asString(out));
    }

    @Test
    public void writeRaw_handlesUnicodeBeyondASCII() {
        DirectJson dj = new DirectJson();
        // Unicode character U+263A (WHITE SMILING FACE)
        dj.writeRaw("\u263A");
        byte[] out = dj.flush();
        // The raw bytes of the UTF‑8 representation should be present
        assertArrayEquals("\u263A".getBytes(StandardCharsets.UTF_8), out);
    }

    @Test
    public void writeRaw_charAndByteArrayOverloads() {
        DirectJson dj = new DirectJson();
        dj.writeRaw('X');
        dj.writeRaw(new byte[]{'Y', 'Z'});
        assertEquals("XYZ", asString(dj.flush()));
    }

    /* --------------------------------------------------------------------- *
     *  4. writeString & writeSep
     * --------------------------------------------------------------------- */

    @Test
    public void writeString_addsQuotesAndTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.writeString("hello");
        assertEquals("\"hello\",", asString(dj.flush()));
    }

    @Test
    public void writeSep_insertsCommaSeparator() {
        DirectJson dj = new DirectJson();
        dj.writeString("a");
        dj.writeSep(); // extra comma
        dj.writeString("b");
        assertEquals("\"a\",,\"b\",", asString(dj.flush()));
    }

    /* --------------------------------------------------------------------- *
     *  5. writeNumber (long) and writeNumberRaw
     * --------------------------------------------------------------------- */

    @Test
    public void writeNumber_longPositiveAddsComma() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(12345L);
        assertEquals("12345,", asString(dj.flush()));
    }

    @Test
    public void writeNumber_longZero() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(0L);
        assertEquals("0,", asString(dj.flush()));
    }

    @Test
    public void writeNumberRaw_writesNumberWithoutComma() {
        DirectJson dj = new DirectJson();
        dj.writeNumberRaw(6789L);
        assertEquals("6789", asString(dj.flush()));
    }

    /* --------------------------------------------------------------------- *
     *  6. writeNumber (double) – whole and fractional parts
     * --------------------------------------------------------------------- */

    @Test
    public void writeNumber_doubleWithFractionalPart() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(12.345);
        // The representation should be "12.345,"
        assertEquals("12.345,", asString(dj.flush()));
    }

    @Test
    public void writeNumber_doubleWholeNumber() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(7.0);
        // Fractional loop terminates immediately, leaving just a dot
        assertEquals("7.,", asString(dj.flush()));
    }

    /* --------------------------------------------------------------------- *
     *  7. writeEntrySep – replaces previous character with ':'
     * --------------------------------------------------------------------- */

    @Test
    public void writeEntrySep_replacesPreviousCommaWithColon() {
        DirectJson dj = new DirectJson();
        dj.writeString("key");
        // At this point buffer ends with ',' (from writeString)
        dj.writeEntrySep(); // should turn that ',' into ':'
        dj.writeString("value");
        assertEquals("\"key\":\"value\",", asString(dj.flush()));
    }

    /* --------------------------------------------------------------------- *
     *  8. writeStringValue / writeNumberValue (long & double)
     * --------------------------------------------------------------------- */

    @Test
    public void writeStringValue_combinesKeyValueCorrectly() {
        DirectJson dj = new DirectJson();
        dj.writeStringValue("name", "bob");
        assertEquals("\"name\":\"bob\",", asString(dj.flush()));
    }

    @Test
    public void writeNumberValue_longCombinesKeyValueCorrectly() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("age", 30L);
        assertEquals("\"age\":30,", asString(dj.flush()));
    }

    @Test
    public void writeNumberValue_doubleCombinesKeyValueCorrectly() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("ratio", 0.75);
        assertEquals("\"ratio\":0.75,", asString(dj.flush()));
    }

    /* --------------------------------------------------------------------- *
     *  9. writeBoolean & writeNull
     * --------------------------------------------------------------------- */

    @Test
    public void writeBoolean_trueAndFalse() {
        DirectJson dj = new DirectJson();
        dj.writeBoolean(true);
        dj.writeBoolean(false);
        assertEquals("true,false,", asString(dj.flush()));
    }

    @Test
    public void writeNull_outputsNullLiteral() {
        DirectJson dj = new DirectJson();
        dj.writeNull();
        assertEquals("null,", asString(dj.flush()));
    }

    /* --------------------------------------------------------------------- *
     * 10. flush – returns current content and resets the buffer
     * --------------------------------------------------------------------- */

    @Test
    public void flush_returnsBytesAndClearsBuffer() {
        DirectJson dj = new DirectJson();
        dj.writeString("first");
        byte[] first = dj.flush();
        assertEquals("\"first\",", asString(first));

        // After flush the buffer should be empty; a new write starts fresh
        dj.writeString("second");
        assertEquals("\"second\",", asString(dj.flush()));
    }

    /* --------------------------------------------------------------------- *
     * 11. Integration style test – build a small JSON object
     * --------------------------------------------------------------------- */

    @Test
    public void buildSimpleJsonObject() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.writeStringValue("id", "123");
        dj.writeNumberValue("count", 5L);
        dj.writeNumberValue("price", 9.99);
        dj.writeBoolean(true);
        dj.writeNull();
        dj.closeObject();

        String json = asString(dj.flush());

        // Expected JSON (commas after each value, final '}' replaces last comma)
        String expected = "{\"id\":\"123\",\"count\":5,\"price\":9.99,true,null}";
        assertEquals(expected, json);
    }
}
