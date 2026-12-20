package ch.qos.logback.core.util;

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

        // Assert: retrieve the internal buffer content as a String and compare
        // DirectJson does not override toString(), so we obtain the written bytes via getBytes()
        byte[] written = json.getBytes();                     // <-- use the public accessor
        String result = new String(written, StandardCharsets.UTF_8);
        assertEquals("\"hello\":123", result);
    }
}
