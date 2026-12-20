package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DirectJsonTest {

    /** Helper to obtain the JSON string produced by DirectJson */
    private String json(DirectJson dj) {
        return new String(dj.flush(), java.nio.charset.StandardCharsets.UTF_8);
    }

    /** 1. Test object/array opening without key */
    @Test
    public void testOpenCloseObjectAndArray() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.writeString("a");
        dj.writeNumber(1L);
        dj.closeObject();
        assertEquals("{\"a\":1,}", json(dj)); // note: writeString adds ':' and ',' after value

        dj.openArray();
        dj.writeNumber(2L);
        dj.closeArray();
        assertEquals("[2,]", json(dj));
    }

    /** 2. Test opening object/array with a key (writeString + entry separator) */
    @Test
    public void testOpenObjectArrayWithKey() {
        DirectJson dj = new DirectJson();
        dj.openObject("obj");
        dj.writeString("inner");
        dj.writeNumber(10L);
        dj.closeObject();
        assertEquals("{\"obj\":{\"inner\":10,}}", json(dj));

        dj.openArray("arr");
        dj.writeNumber(20L);
        dj.closeArray();
        assertEquals("[\"arr\":[20,]]", json(dj));
    }

    /** 3. Test that closeObject/closeArray replace a trailing comma */
    @Test
    public void testCloseReplacesTrailingComma() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.writeString("x");
        dj.writeNumber(5L);
        // At this point buffer ends with ',' due to writeNumber
        dj.closeObject(); // should replace ',' with '}'
        assertEquals("{\"x\":5}", json(dj));

        dj.openArray();
        dj.writeNumber(6L);
        dj.closeArray(); // replace ',' with ']'
        assertEquals("[6]", json(dj));
    }

    /** 4. Test writeRaw handling of escape characters */
    @Test
    public void testWriteRawEscapes() {
        DirectJson dj = new DirectJson();
        dj.writeRaw("line1\\line2\nline3\rline4\tend");
        assertEquals("line1\\\\line2\\nline3\\rline4\\tend", json(dj));
    }

    /** 5. Test writeRaw for Unicode characters > 0x7F */
    @Test
    public void testWriteRawUnicode() {
        DirectJson dj = new DirectJson();
        String unicode = "éø𝄞"; // contains bytes > 0x7F
        dj.writeRaw(unicode);
        // Expect UTF‑8 encoding of the characters
        assertArrayEquals(unicode.getBytes(java.nio.charset.StandardCharsets.UTF_8), dj.flush());
    }

    /** 6. Test writeString adds quotes, colon and trailing comma */
    @Test
    public void testWriteString() {
        DirectJson dj = new DirectJson();
        dj.writeString("key");
        assertEquals("\"key\":", json(dj));
    }

    /** 7. Test writeNumber (long) for typical values and zero */
    @Test
    public void testWriteNumberLong() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(0L);
        dj.writeNumber(12345L);
        assertEquals("0,12345,", json(dj));
    }

    /** 8. Test writeNumber (double) for fractional part handling */
    @Test
    public void testWriteNumberDouble() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(12.34);
        // The implementation writes the whole part, a dot and then the fractional digits without trailing zeros
        assertEquals("12.34,", json(dj));
    }

    /** 9. Test writeNumberRaw (internal helper) – it should not add a comma */
    @Test
    public void testWriteNumberRaw() {
        DirectJson dj = new DirectJson();
        dj.writeNumberRaw(789L);
        assertEquals("789", json(dj));
    }

    /** 10. Test writeEntrySep replaces the last character with ':' */
    @Test
    public void testWriteEntrySep() {
        DirectJson dj = new DirectJson();
        dj.writeString("k"); // writes "k":
        // buffer now ends with ':', we add a value and then replace the ':' with ':'
        dj.writeNumber(1L);
        dj.writeEntrySep(); // should replace the last ',' with ':'
        // Result should be "\"k\":1:"
        assertEquals("\"k\":1:", json(dj));
    }

    /** 11. Test writeStringValue (key/value pair) */
    @Test
    public void testWriteStringValue() {
        DirectJson dj = new DirectJson();
        dj.writeStringValue("name", "value");
        assertEquals("\"name\":\"value\",", json(dj));
    }

    /** 12. Test writeNumberValue for long and double */
    @Test
    public void testWriteNumberValue() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("int", 42L);
        dj.writeNumberValue("dbl", 3.14);
        assertEquals("\"int\":42,\"dbl\":3.14,", json(dj));
    }

    /** 13. Test writeBoolean and writeNull */
    @Test
    public void testWriteBooleanAndNull() {
        DirectJson dj = new DirectJson();
        dj.writeBoolean(true);
        dj.writeBoolean(false);
        dj.writeNull();
        assertEquals("true,false,null,", json(dj));
    }

    /** 14. Test buffer expansion via checkSpace */
    @Test
    public void testBufferExpansion() {
        DirectJson dj = new DirectJson();
        // Force a large string that exceeds the initial 1024 bytes
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 2000; i++) {
            sb.append('a');
        }
        String large = sb.toString();
        dj.writeString(large); // should trigger buffer growth
        // Verify that the output starts and ends correctly
        String result = json(dj);
        assertThat(result, startsWith("\"" + large.substring(0, 5)));
        assertThat(result, endsWith("\":"));
    }

    /** 15. Edge case: writeNumber with negative long (expected to produce unexpected output but not crash) */
    @Test
    public void testWriteNumberNegativeLong() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(-123L);
        // The implementation does not handle the sign, Math.log10(-123) is NaN -> sz becomes 1
        // It will write only the least significant digit '3' and a comma.
        assertEquals("3,", json(dj));
    }

    /** 16. Edge case: writeNumber(double) where whole part is zero */
    @Test
    public void testWriteNumberDoubleWholeZero() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(0.56);
        assertEquals("0.56,", json(dj));
    }

    /** 17. Verify that flush clears the buffer for reuse */
    @Test
    public void testFlushClearsBuffer() {
        DirectJson dj = new DirectJson();
        dj.writeString("first");
        String first = json(dj);
        assertEquals("\"first\":", first);

        // After flush the buffer should be empty; writing again should produce only new content
        dj.writeString("second");
        assertEquals("\"second\":", json(dj));
    }
}
