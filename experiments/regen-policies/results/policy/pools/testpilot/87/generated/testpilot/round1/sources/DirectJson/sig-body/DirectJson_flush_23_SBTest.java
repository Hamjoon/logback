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
        // Create a DirectJson instance
        DirectJson directJson = new DirectJson();

        // Access the private ByteBuffer field named "buffer"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // Prepare test data
        byte[] expected = "hello world".getBytes(StandardCharsets.UTF_8);

        // Write the test data directly into the buffer
        buffer.put(expected);

        // First flush – should return the data we just wrote
        byte[] actualFirstFlush = directJson.flush();
        assertArrayEquals("First flush should return the written bytes", expected, actualFirstFlush);

        // After flush the buffer should be cleared; a second flush should return an empty array
        byte[] actualSecondFlush = directJson.flush();
        assertEquals("Second flush should return an empty array", 0, actualSecondFlush.length);

        // Verify that the internal buffer's position is reset to 0
        assertEquals("Buffer position should be reset after flush", 0, buffer.position());
    }
}
