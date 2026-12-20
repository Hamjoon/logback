package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNull_21_STest {

    @Test
    public void testWriteNull() {
        // Simple case: a single call should produce the literal "null"
        DirectJson json1 = new DirectJson();
        json1.writeNull();
        assertEquals("null", json1.getString());

        // Multiple consecutive calls should concatenate the literals
        DirectJson json2 = new DirectJson();
        json2.writeNull();
        json2.writeNull();
        json2.writeNull();
        assertEquals("nullnullnull", json2.getString());

        // Ensure that writeNull does not interfere with previously written content
        DirectJson json3 = new DirectJson();
        json3.writeString("value");
        json3.writeNull();
        assertEquals("\"value\"null", json3.getString());
    }
}
