package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberValue_18_SBTest {

    @Test
    public void testWriteNumberValue() {
        // simple positive number
        DirectJson json = new DirectJson();
        json.writeNumberValue("age", 42L);
        assertEquals("\"age\":42", json.toString());

        // zero value
        json = new DirectJson();
        json.writeNumberValue("zero", 0L);
        assertEquals("\"zero\":0", json.toString());

        // negative number
        json = new DirectJson();
        json.writeNumberValue("negative", -7L);
        assertEquals("\"negative\":-7", json.toString());

        // maximum long value
        json = new DirectJson();
        json.writeNumberValue("big", Long.MAX_VALUE);
        assertEquals("\"big\":" + Long.MAX_VALUE, json.toString());
    }
}
