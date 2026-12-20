package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumber_15_STest {

    @Test
    public void testWriteNumber() {
        // regular double value
        DirectJson json = new DirectJson();
        json.writeNumber(123.456);
        assertEquals("123.456", json.getBuffer().toString());

        // NaN should be rendered as JSON null
        json = new DirectJson();
        json.writeNumber(Double.NaN);
        assertEquals("null", json.getBuffer().toString());

        // Positive infinity should be rendered as JSON null
        json = new DirectJson();
        json.writeNumber(Double.POSITIVE_INFINITY);
        assertEquals("null", json.getBuffer().toString());

        // Negative infinity should be rendered as JSON null
        json = new DirectJson();
        json.writeNumber(Double.NEGATIVE_INFINITY);
        assertEquals("null", json.getBuffer().toString());
    }
}
