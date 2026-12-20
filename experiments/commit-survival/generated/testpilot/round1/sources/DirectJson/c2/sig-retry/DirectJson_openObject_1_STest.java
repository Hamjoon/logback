package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_openObject_1_STest {

    @Test
    public void testOpenObject() {
        // DirectJson provides a no‑arg constructor that creates an internal
        // StringBuilder.  The JSON representation can be obtained via its
        // toString() implementation.
        DirectJson json = new DirectJson();

        // Build a minimal JSON object: {"foo":"bar"}
        json.openObject();                     // writes '{'
        json.writeStringField("foo", "bar");   // writes the field name and value
        json.closeObject();                    // writes '}'

        // Verify the produced JSON matches the expected string.
        assertEquals("{\"foo\":\"bar\"}", json.toString());
    }
}
