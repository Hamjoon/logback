package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#flush()}.
 */
public class DirectJson_flush_23_STest {

    @Test
    public void testFlush() {
        // Create a DirectJson instance and build a tiny JSON document.
        DirectJson directJson = new DirectJson();

        // The current DirectJson API uses the following method names:
        //   startObject(), fieldName(String), value(String), endObject()
        // These methods return the DirectJson instance itself, allowing fluent chaining.
        directJson.startObject()
                  .fieldName("msg")
                  .value("hello")
                  .endObject();

        // Flush the buffer and verify the produced JSON.
        byte[] firstFlush = directJson.flush();
        assertNotNull("First flush must not return null", firstFlush);
        assertTrue("First flush must contain data", firstFlush.length > 0);

        String json = new String(firstFlush, StandardCharsets.UTF_8);
        assertEquals("JSON output does not match expected", "{\"msg\":\"hello\"}", json);

        // After a flush the internal buffer should be cleared; a second flush must be empty.
        byte[] secondFlush = directJson.flush();
        assertNotNull("Second flush must not return null", secondFlush);
        assertEquals("Second flush must be empty after previous flush", 0, secondFlush.length);
    }
}
