package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumber_14_STest {

    @Test
    public void testWriteNumber() {
        // test zero
        DirectJson djZero = new DirectJson();
        djZero.writeNumber(0L);
        assertEquals("0", djZero.toString());

        // test a positive number
        DirectJson djPos = new DirectJson();
        long pos = 123456789L;
        djPos.writeNumber(pos);
        assertEquals(Long.toString(pos), djPos.toString());

        // test a negative number
        DirectJson djNeg = new DirectJson();
        long neg = -987654321L;
        djNeg.writeNumber(neg);
        assertEquals(Long.toString(neg), djNeg.toString());

        // test Long.MAX_VALUE
        DirectJson djMax = new DirectJson();
        long max = Long.MAX_VALUE;
        djMax.writeNumber(max);
        assertEquals(Long.toString(max), djMax.toString());

        // test Long.MIN_VALUE
        DirectJson djMin = new DirectJson();
        long min = Long.MIN_VALUE;
        djMin.writeNumber(min);
        assertEquals(Long.toString(min), djMin.toString());
    }
}
