package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberRaw_13_STest {

    @Test
    public void testWriteNumberRaw() {
        DirectJson json = new DirectJson();

        // Test a positive number
        json.writeNumberRaw(12345L);
        assertEquals("12345", json.getBuffer().toString());

        // Reset the internal buffer for the next assertion
        json = new DirectJson();

        // Test zero
        json.writeNumberRaw(0L);
        assertEquals("0", json.getBuffer().toString());

        // Reset again
        json = new DirectJson();

        // Test a negative number
        json.writeNumberRaw(-9876L);
        assertEquals("-9876", json.getBuffer().toString());

        // Reset again
        json = new DirectJson();

        // Test Long.MAX_VALUE
        json.writeNumberRaw(Long.MAX_VALUE);
        assertEquals(Long.toString(Long.MAX_VALUE), json.getBuffer().toString());
    }
}
