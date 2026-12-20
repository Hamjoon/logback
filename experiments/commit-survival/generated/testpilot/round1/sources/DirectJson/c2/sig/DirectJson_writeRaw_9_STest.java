package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Test for {@link DirectJson#writeRaw(byte[])}.
 */
public class DirectJson_writeRaw_9_STest {

    @Test
    public void testWriteRaw() {
        // Arrange: create a DirectJson instance and a raw JSON fragment as bytes
        DirectJson json = new DirectJson();
        byte[] raw = "\"hello\":123".getBytes(StandardCharsets.UTF_8);

        // Act: write the raw bytes directly into the JSON buffer
        json.writeRaw(raw);

        // Assert: the internal representation should match the raw fragment exactly
        String result = json.toString();
        assertEquals("\"hello\":123", result);
    }
}
