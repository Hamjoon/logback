package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_openArray_2_STest {

    @Test
    public void testOpenArray() {
        // Create a fresh DirectJson instance
        DirectJson json = new DirectJson();

        // Open an array – the internal buffer should now contain only '['
        json.openArray();
        assertEquals("[", json.toString());

        // Write a simple string value into the array
        json.writeValue("test");

        // Close the array – the final JSON should be a one‑element array with the quoted string
        json.closeArray();
        assertEquals("[\"test\"]", json.toString());
    }
}
