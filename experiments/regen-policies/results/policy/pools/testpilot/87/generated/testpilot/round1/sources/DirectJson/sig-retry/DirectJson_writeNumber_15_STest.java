package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumber_15_STest {

    @Test
    public void testWriteNumber() {
        // regular double value
        DirectJson json1 = new DirectJson();
        json1.writeNumber(123.45);
        assertEquals("123.45", json1.getBuffer().toString());

        // NaN should be rendered as JSON null
        DirectJson jsonNaN = new DirectJson();
        jsonNaN.writeNumber(Double.NaN);
        assertEquals("null", jsonNaN.getBuffer().toString());

        // Positive infinity should also be rendered as JSON null
        DirectJson jsonPosInf = new DirectJson();
        jsonPosInf.writeNumber(Double.POSITIVE_INFINITY);
        assertEquals("null", jsonPosInf.getBuffer().toString());

        // Negative infinity should also be rendered as JSON null
        DirectJson jsonNegInf = new DirectJson();
        jsonNegInf.writeNumber(Double.NEGATIVE_INFINITY);
        assertEquals("null", jsonNegInf.getBuffer().toString());
    }
}
