package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#flush()}.
 */
public class DirectJson_flush_23_STest {

    @Test
    public void testFlush() throws Exception {
        // Create a DirectJson instance and write a simple JSON object.
        DirectJson json = new DirectJson();

        // {"key":"value"}
        json.writeStartObject();
        json.writeFieldName("key");
        json.writeString("value");
        json.writeEndObject();

        // Flush the buffer and verify the produced JSON.
        byte[] firstFlush = json.flush();
        assertNotNull("First flush should not return null", firstFlush);
        String firstJson = new String(firstFlush, StandardCharsets.UTF_8);
        assertEquals("First JSON output is incorrect", "{\"key\":\"value\"}", firstJson);

        // After flushing, the internal buffer should be cleared.
        // Write a second JSON object and flush again.
        // {"a":"b"}
        json.writeStartObject();
        json.writeFieldName("a");
        json.writeString("b");
        json.writeEndObject();

        byte[] secondFlush = json.flush();
        assertNotNull("Second flush should not return null", secondFlush);
        String secondJson = new String(secondFlush, StandardCharsets.UTF_8);
        assertEquals("Second JSON output is incorrect", "{\"a\":\"b\"}", secondJson);
    }
}
