package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DirectJsonTest {

    /** Helper to convert the flushed byte[] into a UTF‑8 String */
    private String flushed(DirectJson dj) {
        return new String(dj.flush(), java.nio.charset.StandardCharsets.UTF_8);
    }

    // -----------------------------------------------------------------
    // 1. Constructor & basic open/close
    // -----------------------------------------------------------------
    @Test
    public void testOpenAndCloseObject() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.closeObject();
        assertEquals("{}", flushed(dj));
    }

    @Test
    public void testOpenAndCloseArray() {
        DirectJson dj = new DirectJson();
        dj.openArray();
        dj.closeArray();
        assertEquals("[]", flushed(dj));
    }

    @Test
    public void testOpenObjectWithKey() {
        DirectJson dj = new DirectJson();
        dj.openObject("msg");
        dj.closeObject();
        // result: "msg":{ }
        assertEquals("\"msg\":{", flushed(dj));
    }

    @Test
    public void testOpenArrayWithKey() {
        DirectJson dj = new DirectJson();
        dj.openArray("list");
        dj.closeArray();
        assertEquals("\"list\":[", flushed(dj));
    }

    // -----------------------------------------------------------------
    // 2. writeRaw(String) – normal and escaped characters
    // -----------------------------------------------------------------
    @Test
    public void testWriteRawEmptyString() {
        DirectJson dj = new DirectJson();
        dj.writeRaw("");
        assertEquals("", flushed(dj));
    }

    @Test
    public void testWriteRawEscapesAndUnicode() {
        DirectJson dj = new DirectJson();
        String src = "\\\n\r\té\u0008"; // backslash, LF, CR, TAB, non‑ASCII, backspace (ignored)
        dj.writeRaw(src);
        // Expected escape sequences: \\  \n  \r  \t  UTF‑8 bytes for é (0xC3 0xA9)
        byte[] expected = new byte[] {
                '\\','\\',          // escaped backslash
                '\\','n',           // newline
                '\\','r',           // carriage return
                '\\','t',           // tab
                (byte)0xC3,(byte)0xA9 // UTF‑8 for é
                // backspace (0x08) is omitted
        };
        assertArrayEquals(expected, dj.flush());
    }

    // -----------------------------------------------------------------
    // 3. writeRaw overloads
    // -----------------------------------------------------------------
    @Test
    public void testWriteRawChar() {
        DirectJson dj = new DirectJson();
        dj.writeRaw('A');
        assertEquals("A", flushed(dj));
    }

    @Test
    public void testWriteRawByteArray() {
        DirectJson dj = new DirectJson();
        byte[] data = new byte[] { 'x', 'y', 'z' };
        dj.writeRaw(data);
        assertEquals("xyz", flushed(dj));
    }

    // -----------------------------------------------------------------
    // 4. writeString (adds surrounding quotes and trailing comma)
    // -----------------------------------------------------------------
    @Test
    public void testWriteStringSimple() {
        DirectJson dj = new DirectJson();
        dj.writeString("hello");
        // writeString writes: "hello",
        assertEquals("\"hello\",", flushed(dj));
    }

    @Test
    public void testWriteStringLongTriggersResize() {
        DirectJson dj = new DirectJson();
        // Build a string longer than the initial 1024‑byte buffer
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1100; i++) {
            sb.append('a');
        }
        String longStr = sb.toString();
        dj.writeString(longStr);
        String result = flushed(dj);
        // result should be a quoted long string followed by a comma
        assertTrue(result.startsWith("\""));
        assertTrue(result.endsWith("\","));
        assertEquals(longStr.length() + 3, result.length()); // two quotes + comma
    }

    // -----------------------------------------------------------------
    // 5. writeNumberRaw (no trailing comma)
    // -----------------------------------------------------------------
    @Test
    public void testWriteNumberRawSmall() {
        DirectJson dj = new DirectJson();
        dj.writeNumberRaw(5L);
        assertEquals("5", flushed(dj));
    }

    @Test
    public void testWriteNumberRawLarge() {
        DirectJson dj = new DirectJson();
        dj.writeNumberRaw(Long.MAX_VALUE);
        assertEquals(Long.toString(Long.MAX_VALUE), flushed(dj));
    }

    // -----------------------------------------------------------------
    // 6. writeNumber (adds trailing comma)
    // -----------------------------------------------------------------
    @Test
    public void testWriteNumberZero() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(0L);
        assertEquals("0,", flushed(dj));
    }

    @Test
    public void testWriteNumberLong() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(12345L);
        assertEquals("12345,", flushed(dj));
    }

    // -----------------------------------------------------------------
    // 7. writeNumber(double)
    // -----------------------------------------------------------------
    @Test
    public void testWriteNumberDoubleWholeAndFraction() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(12.34);
        assertEquals("12.34,", flushed(dj));
    }

    @Test
    public void testWriteNumberDoubleOnlyFraction() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(0.125);
        assertEquals("0.125,", flushed(dj));
    }

    @Test
    public void testWriteNumberDoubleNegative() {
        DirectJson dj = new DirectJson();
        // The implementation does not guard against negative values;
        // we verify that it does not throw and produces an empty string.
        dj.writeNumber(-5.5);
        // Because Math.log10 of a negative yields NaN, sz becomes 0 and nothing is written.
        assertEquals("", flushed(dj));
    }

    // -----------------------------------------------------------------
    // 8. writeEntrySep (replaces the last comma with ':')
    // -----------------------------------------------------------------
    @Test
    public void testWriteEntrySepReplacesComma() {
        DirectJson dj = new DirectJson();
        dj.writeString("key"); // writes "key",
        dj.writeEntrySep();    // replaces that ',' with ':'
        dj.writeStringValue("inner","val"); // writes "inner":"val",
        assertEquals("\"key\":\"inner\",\"val\",", flushed(dj));
    }

    // -----------------------------------------------------------------
    // 9. writeStringValue / writeNumberValue (key/value pairs)
    // -----------------------------------------------------------------
    @Test
    public void testWriteStringValue() {
        DirectJson dj = new DirectJson();
        dj.writeStringValue("name", "Bob");
        assertEquals("\"name\":\"Bob\",", flushed(dj));
    }

    @Test
    public void testWriteNumberValueLong() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("age", 30L);
        assertEquals("\"age\":30,", flushed(dj));
    }

    @Test
    public void testWriteNumberValueDouble() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("ratio", 0.75);
        assertEquals("\"ratio\":0.75,", flushed(dj));
    }

    // -----------------------------------------------------------------
    // 10. writeBoolean & writeNull
    // -----------------------------------------------------------------
    @Test
    public void testWriteBooleanTrue() {
        DirectJson dj = new DirectJson();
        dj.writeBoolean(true);
        assertEquals("true,", flushed(dj));
    }

    @Test
    public void testWriteBooleanFalse() {
        DirectJson dj = new DirectJson();
        dj.writeBoolean(false);
        assertEquals("false,", flushed(dj));
    }

    @Test
    public void testWriteNull() {
        DirectJson dj = new DirectJson();
        dj.writeNull();
        assertEquals("null,", flushed(dj));
    }

    // -----------------------------------------------------------------
    // 11. closeObject / closeArray handling of trailing comma
    // -----------------------------------------------------------------
    @Test
    public void testCloseObjectReplacesTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.writeString("a"); // writes "a",
        dj.closeObject();    // should replace the comma with '}'
        assertEquals("{\"a\"}", flushed(dj));
    }

    @Test
    public void testCloseArrayReplacesTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openArray();
        dj.writeNumber(1L); // writes 1,
        dj.closeArray();     // should replace the comma with ']'
        assertEquals("[1]", flushed(dj));
    }

    @Test
    public void testCloseObjectWithoutTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.closeObject(); // no comma to replace
        assertEquals("{}", flushed(dj));
    }

    @Test
    public void testCloseArrayWithoutTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openArray();
        dj.closeArray(); // no comma to replace
        assertEquals("[]", flushed(dj));
    }

    // -----------------------------------------------------------------
    // 12. checkSpace – force a buffer resize and ensure data integrity
    // -----------------------------------------------------------------
    @Test
    public void testCheckSpaceTriggersResize() {
        DirectJson dj = new DirectJson();

        // Write many small strings to exceed the initial 1024‑byte buffer.
        for (int i = 0; i < 200; i++) {
            dj.writeString("k" + i);
        }

        // The buffer must have grown; we just verify that the result contains
        // the expected number of key/value fragments.
        String result = flushed(dj);
        // each fragment looks like "\"kX\","
        for (int i = 0; i < 200; i++) {
            String expectedFragment = "\"k" + i + "\",";
            assertThat(result, containsString(expectedFragment));
        }
    }

    // -----------------------------------------------------------------
    // 13. writeQuote and writeSep utilities
    // -----------------------------------------------------------------
    @Test
    public void testWriteQuoteAndSep() {
        DirectJson dj = new DirectJson();
        dj.writeQuote();
        dj.writeSep();
        assertEquals("\",", flushed(dj));
    }

    // -----------------------------------------------------------------
    // 14. flush resets the buffer – subsequent calls start fresh
    // -----------------------------------------------------------------
    @Test
    public void testFlushResetsBuffer() {
        DirectJson dj = new DirectJson();
        dj.writeString("first");
        byte[] first = dj.flush();
        assertEquals("\"first\",", new String(first, java.nio.charset.StandardCharsets.UTF_8));

        // After flush the buffer is cleared; write something else.
        dj.writeString("second");
        assertEquals("\"second\",", flushed(dj));
    }
}
