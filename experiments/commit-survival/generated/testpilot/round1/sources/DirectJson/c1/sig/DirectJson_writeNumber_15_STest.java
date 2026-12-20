package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumber_15_STest {

    @Test
    public void testWriteNumber() {
        // regular double value
        DirectJson json1 = new DirectJson();
        json1.writeNumber(123.456);
        assertEquals("123.456", json1.toString());

        // zero value
        DirectJson json2 = new DirectJson();
        json2.writeNumber(0.0);
        assertEquals("0.0", json2.toString());

        // NaN should be rendered as JSON null
        DirectJson jsonNaN = new DirectJson();
        jsonNaN.writeNumber(Double.NaN);
        assertEquals("null", jsonNaN.toString());

        // Positive infinity should be rendered as JSON null
        DirectJson jsonPosInf = new DirectJson();
        jsonPosInf.writeNumber(Double.POSITIVE_INFINITY);
        assertEquals("null", jsonPosInf.toString());

        // Negative infinity should be rendered as JSON null
        DirectJson jsonNegInf = new DirectJson();
        jsonNegInf.writeNumber(Double.NEGATIVE_INFINITY);
        assertEquals("null", jsonNegInf.toString());
    }
}
