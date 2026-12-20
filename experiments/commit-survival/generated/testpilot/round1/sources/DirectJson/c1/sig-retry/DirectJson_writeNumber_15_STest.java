package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumber_15_STest {

    /**
     * Helper that extracts the JSON text that {@link DirectJson} has built.
     * The {@code DirectJson} class does not override {@code toString()}, so we
     * need to obtain the underlying {@link StringBuilder} that holds the output.
     */
    private static String jsonText(DirectJson json) {
        // DirectJson provides access to its internal buffer via {@code getBuffer()}.
        // If the method name ever changes, adjust this helper accordingly.
        return json.getBuffer().toString();
    }

    @Test
    public void testWriteNumber() {
        // regular double value
        DirectJson json1 = new DirectJson();
        json1.writeNumber(123.456);
        assertEquals("123.456", jsonText(json1));

        // zero value
        DirectJson json2 = new DirectJson();
        json2.writeNumber(0.0);
        assertEquals("0.0", jsonText(json2));

        // NaN should be rendered as JSON null
        DirectJson jsonNaN = new DirectJson();
        jsonNaN.writeNumber(Double.NaN);
        assertEquals("null", jsonText(jsonNaN));

        // Positive infinity should be rendered as JSON null
        DirectJson jsonPosInf = new DirectJson();
        jsonPosInf.writeNumber(Double.POSITIVE_INFINITY);
        assertEquals("null", jsonText(jsonPosInf));

        // Negative infinity should be rendered as JSON null
        DirectJson jsonNegInf = new DirectJson();
        jsonNegInf.writeNumber(Double.NEGATIVE_INFINITY);
        assertEquals("null", jsonText(jsonNegInf));
    }
}
