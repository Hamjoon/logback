package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberRaw_13_STest {

    @Test
    public void testWriteNumberRaw() {
        // simple positive number
        DirectJson jsonPos = new DirectJson();
        jsonPos.writeNumberRaw(123L);
        assertEquals("123", jsonPos.toString());

        // zero
        DirectJson jsonZero = new DirectJson();
        jsonZero.writeNumberRaw(0L);
        assertEquals("0", jsonZero.toString());

        // negative number
        DirectJson jsonNeg = new DirectJson();
        jsonNeg.writeNumberRaw(-456L);
        assertEquals("-456", jsonNeg.toString());

        // Long.MAX_VALUE
        DirectJson jsonMax = new DirectJson();
        jsonMax.writeNumberRaw(Long.MAX_VALUE);
        assertEquals(String.valueOf(Long.MAX_VALUE), jsonMax.toString());

        // Long.MIN_VALUE
        DirectJson jsonMin = new DirectJson();
        jsonMin.writeNumberRaw(Long.MIN_VALUE);
        assertEquals(String.valueOf(Long.MIN_VALUE), jsonMin.toString());
    }
}
