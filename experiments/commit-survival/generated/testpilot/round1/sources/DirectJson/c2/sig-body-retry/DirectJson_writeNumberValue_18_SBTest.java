package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberValue_18_SBTest {

    @Test
    public void testWriteNumberValue() {
        DirectJson json = new DirectJson();

        // simple positive number
        json.writeNumberValue("age", 42L);
        assertEquals("\"age\":42", json.getJsonString());

        // reset for next assertion
        json = new DirectJson();

        // zero value
        json.writeNumberValue("zero", 0L);
        assertEquals("\"zero\":0", json.getJsonString());

        // negative number
        json = new DirectJson();
        json.writeNumberValue("delta", -123456789L);
        assertEquals("\"delta\":-123456789", json.getJsonString());

        // large number (boundary of long)
        json = new DirectJson();
        json.writeNumberValue("max", Long.MAX_VALUE);
        assertEquals("\"max\":" + Long.MAX_VALUE, json.getJsonString());
    }
}
