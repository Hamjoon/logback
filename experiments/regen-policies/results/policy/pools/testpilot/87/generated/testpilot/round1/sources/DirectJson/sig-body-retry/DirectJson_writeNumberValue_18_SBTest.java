package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberValue_18_SBTest {

    @Test
    public void testWriteNumberValue() {
        // First scenario – a positive long value
        DirectJson json1 = new DirectJson();
        json1.writeNumberValue("count", 12345L);
        assertEquals("\"count\":12345", json1.toString());

        // Second scenario – a negative long value
        DirectJson json2 = new DirectJson();
        json2.writeNumberValue("negative", -7L);
        assertEquals("\"negative\":-7", json2.toString());

        // Third scenario – zero
        DirectJson json3 = new DirectJson();
        json3.writeNumberValue("zero", 0L);
        assertEquals("\"zero\":0", json3.toString());
    }
}
