package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#flush()}.
 *
 * The DirectJson API varies between Logback versions.  In the version
 * used for this kata the builder methods are {@code startObject()},
 * {@code endObject()} and {@code writeStringField(String, String)}.
 * The test therefore uses those methods to construct a minimal JSON
 * document and verifies that {@code flush()} returns the expected
 * payload on the first call and an empty array on subsequent calls.
 */
public class DirectJson_flush_23_STest {

    @Test
    public void testFlush() throws Exception {
        // Create a DirectJson instance and build a tiny JSON document.
        DirectJson json = new DirectJson();
        json.startObject();                                 // {
        json.writeStringField("key", "value");              // "key":"value"
        json.endObject();                                   // }

        // First flush should return the complete JSON payload.
        byte[] firstFlush = json.flush();
        assertNotNull("First flush returned null", firstFlush);
        String firstResult = new String(firstFlush, StandardCharsets.UTF_8);
        assertEquals("Unexpected JSON content after first flush",
                     "{\"key\":\"value\"}", firstResult);

        // Subsequent flushes should return an empty array because the internal
        // buffer is cleared after a successful flush.
        byte[] secondFlush = json.flush();
        assertNotNull("Second flush returned null", secondFlush);
        assertEquals("Buffer not cleared after flush", 0, secondFlush.length);
    }
}
