package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#flush()}.
 */
public class DirectJson_flush_23_STest {

    @Test
    public void testFlush() throws Exception {
        // Create a DirectJson instance and build a tiny JSON document.
        DirectJson json = new DirectJson();
        json.writeStartObject();               // {
        json.writeFieldName("key");            // "key":
        json.writeString("value");             // "value"
        json.writeEndObject();                 // }

        // First flush should return the complete JSON payload.
        byte[] firstFlush = json.flush();
        assertNotNull("First flush returned null", firstFlush);
        String firstResult = new String(firstFlush, StandardCharsets.UTF_8);
        assertEquals("Unexpected JSON content after first flush", "{\"key\":\"value\"}", firstResult);

        // Subsequent flushes should return an empty array because the internal buffer is cleared.
        byte[] secondFlush = json.flush();
        assertNotNull("Second flush returned null", secondFlush);
        assertEquals("Buffer not cleared after flush", 0, secondFlush.length);
    }
}
