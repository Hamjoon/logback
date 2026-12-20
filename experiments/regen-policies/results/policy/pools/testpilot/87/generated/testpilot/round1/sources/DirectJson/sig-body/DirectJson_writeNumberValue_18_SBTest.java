package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberValue_18_SBTest {

    @Test
    public void testWriteNumberValue() {
        // First scenario – a positive long value
        StringBuilder sb1 = new StringBuilder();
        DirectJson json1 = new DirectJson(sb1);
        json1.writeNumberValue("count", 12345L);
        assertEquals("\"count\":12345", sb1.toString());

        // Second scenario – a negative long value
        StringBuilder sb2 = new StringBuilder();
        DirectJson json2 = new DirectJson(sb2);
        json2.writeNumberValue("negative", -7L);
        assertEquals("\"negative\":-7", sb2.toString());

        // Third scenario – zero
        StringBuilder sb3 = new StringBuilder();
        DirectJson json3 = new DirectJson(sb3);
        json3.writeNumberValue("zero", 0L);
        assertEquals("\"zero\":0", sb3.toString());
    }
}
