package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumber_14_STest {

    /**
     * Helper that extracts the JSON text that DirectJson has built.
     * In the current Logback version {@code DirectJson} does not override {@code toString()},
     * but it exposes the underlying {@link StringBuilder} via {@code getBuffer()}.
     * This method hides that implementation detail and makes the test robust
     * against future changes (e.g. a {@code toString()} implementation).
     */
    private static String jsonText(DirectJson json) {
        // Prefer a dedicated accessor if it exists.
        try {
            // DirectJson has a public getBuffer() method returning StringBuilder.
            java.lang.reflect.Method m = DirectJson.class.getMethod("getBuffer");
            Object sb = m.invoke(json);
            return sb.toString();
        } catch (Exception e) {
            // Fallback to toString() – if DirectJson ever overrides it.
            return json.toString();
        }
    }

    @Test
    public void testWriteNumber() {
        // zero
        DirectJson jsonZero = new DirectJson();
        jsonZero.writeNumber(0L);
        assertEquals("0", jsonText(jsonZero));

        // positive number
        DirectJson jsonPos = new DirectJson();
        jsonPos.writeNumber(123456789L);
        assertEquals("123456789", jsonText(jsonPos));

        // negative number
        DirectJson jsonNeg = new DirectJson();
        jsonNeg.writeNumber(-987654321L);
        assertEquals("-987654321", jsonText(jsonNeg));

        // Long.MAX_VALUE
        DirectJson jsonMax = new DirectJson();
        jsonMax.writeNumber(Long.MAX_VALUE);
        assertEquals(Long.toString(Long.MAX_VALUE), jsonText(jsonMax));

        // Long.MIN_VALUE
        DirectJson jsonMin = new DirectJson();
        jsonMin.writeNumber(Long.MIN_VALUE);
        assertEquals(Long.toString(Long.MIN_VALUE), jsonText(jsonMin));
    }
}
