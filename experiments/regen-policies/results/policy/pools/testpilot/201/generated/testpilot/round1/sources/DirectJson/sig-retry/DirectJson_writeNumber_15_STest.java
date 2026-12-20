package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumber_15_STest {

    @Test
    public void testWriteNumber() {
        // Normal double value should be written as its string representation
        DirectJson jsonNormal = new DirectJson();
        jsonNormal.writeNumber(12.34);
        assertEquals("12.34", jsonNormal.getBuffer().toString());

        // A double that is NaN should be written as JSON null
        DirectJson jsonNaN = new DirectJson();
        jsonNaN.writeNumber(Double.NaN);
        assertEquals("null", jsonNaN.getBuffer().toString());

        // Positive infinity should also be written as JSON null
        DirectJson jsonPosInf = new DirectJson();
        jsonPosInf.writeNumber(Double.POSITIVE_INFINITY);
        assertEquals("null", jsonPosInf.getBuffer().toString());

        // Negative infinity should also be written as JSON null
        DirectJson jsonNegInf = new DirectJson();
        jsonNegInf.writeNumber(Double.NEGATIVE_INFINITY);
        assertEquals("null", jsonNegInf.getBuffer().toString());
    }
}
