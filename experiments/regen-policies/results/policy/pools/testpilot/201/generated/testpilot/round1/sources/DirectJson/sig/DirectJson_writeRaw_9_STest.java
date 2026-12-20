package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class DirectJson_writeRaw_9_STest {

    @Test
    public void testWriteRaw() {
        // Create a DirectJson instance
        DirectJson json = new DirectJson();

        // Write a raw byte array containing characters that would normally be escaped
        byte[] raw = "raw\"text".getBytes(StandardCharsets.UTF_8);
        json.writeRaw(raw);

        // The raw bytes should appear verbatim in the output
        assertEquals("raw\"text", json.toString());

        // Write a second raw fragment and verify concatenation
        byte[] more = ",more".getBytes(StandardCharsets.UTF_8);
        json.writeRaw(more);
        assertEquals("raw\"text,more", json.toString());
    }
}
