package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;

public class DirectJson_flush_23_SBTest {

    @Test
    public void testFlush() throws Exception {
        // Create the DirectJson instance
        DirectJson directJson = new DirectJson();

        // Access the private ByteBuffer field named "buffer"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // Prepare known data in the buffer
        byte[] expected = new byte[] {10, 20, 30, 40, 50};
        buffer.clear();                 // ensure position = 0, limit = capacity
        buffer.put(expected);           // write the bytes, position now = expected.length
        // No need to flip here – DirectJson.flush() expects the buffer to be in write mode

        // Invoke flush()
        byte[] actual = directJson.flush();

        // Verify the returned byte array matches what we wrote
        assertArrayEquals("flush() should return the bytes that were in the buffer", expected, actual);

        // After flush, the buffer should be cleared (position = 0)
        assertEquals("Buffer position should be reset to 0 after flush", 0, buffer.position());

        // The limit should be equal to the capacity (i.e., the buffer is ready for new writes)
        assertEquals("Buffer limit should be reset to capacity after flush", buffer.capacity(), buffer.limit());
    }
}
