package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;

public class DirectJson_flush_23_SBTest {

    @Test
    public void testFlush() throws Exception {
        // Create an instance of DirectJson (uses the default constructor)
        DirectJson directJson = new DirectJson();

        // Access the private ByteBuffer field named "buffer"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // Prepare test data and write it directly into the buffer
        byte[] expected = "test‑data".getBytes(StandardCharsets.UTF_8);
        buffer.put(expected);

        // Call the method under test
        byte[] actual = directJson.flush();

        // Verify that the returned byte array matches what was written
        assertArrayEquals("flush() should return the bytes that were in the buffer", expected, actual);

        // Verify that the buffer has been cleared (position reset to 0)
        assertEquals("After flush() the buffer position must be reset to 0", 0, buffer.position());
    }
}
