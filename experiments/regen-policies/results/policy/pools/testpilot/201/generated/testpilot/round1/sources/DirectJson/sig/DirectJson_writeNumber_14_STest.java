package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumber_14_STest {

    @Test
    public void testWriteNumber() {
        // zero
        DirectJson jsonZero = new DirectJson();
        jsonZero.writeNumber(0L);
        assertEquals("0", jsonZero.toString());

        // positive number
        DirectJson jsonPos = new DirectJson();
        jsonPos.writeNumber(123456789L);
        assertEquals("123456789", jsonPos.toString());

        // negative number
        DirectJson jsonNeg = new DirectJson();
        jsonNeg.writeNumber(-987654321L);
        assertEquals("-987654321", jsonNeg.toString());

        // Long.MAX_VALUE
        DirectJson jsonMax = new DirectJson();
        jsonMax.writeNumber(Long.MAX_VALUE);
        assertEquals(String.valueOf(Long.MAX_VALUE), jsonMax.toString());

        // Long.MIN_VALUE
        DirectJson jsonMin = new DirectJson();
        jsonMin.writeNumber(Long.MIN_VALUE);
        assertEquals(String.valueOf(Long.MIN_VALUE), jsonMin.toString());
    }
}
