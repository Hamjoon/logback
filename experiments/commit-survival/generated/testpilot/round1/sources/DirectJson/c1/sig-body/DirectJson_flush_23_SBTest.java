package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class DirectJson_flush_23_SBTest {

    @Test
    public void testFlush() throws Exception {
        // Arrange: create DirectJson and inject data into its internal ByteBuffer
        DirectJson directJson = new DirectJson();

        // Access the private ByteBuffer field named "buffer"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // Prepare test data
        byte[] expected = "logback".getBytes(StandardCharsets.UTF_8);

        // Write the test data into the buffer (simulating normal usage)
        buffer.put(expected);

        // Act: flush the buffer
        byte[] actual = directJson.flush();

        // Assert: the returned byte array matches what was written
        assertArrayEquals("The flushed byte array should contain the data written to the buffer",
                expected, actual);

        // After flushing, the buffer should be cleared (position reset to 0)
        assertEquals("Buffer position should be reset to 0 after flush", 0, buffer.position());

        // The buffer should still be ready for further writes (limit equals capacity)
        assertEquals("Buffer limit should equal its capacity after flush",
                buffer.capacity(), buffer.limit());
    }
}
