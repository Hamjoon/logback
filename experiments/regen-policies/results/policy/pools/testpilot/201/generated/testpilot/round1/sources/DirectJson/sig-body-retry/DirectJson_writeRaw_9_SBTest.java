package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.util.Arrays;

public class DirectJson_writeRaw_9_SBTest {

    @Test
    public void testWriteRaw() throws Exception {
        // Arrange: create a DirectJson instance and inject a real ByteBuffer
        DirectJson directJson = new DirectJson();

        // allocate a buffer that is large enough for the payload
        ByteBuffer realBuffer = ByteBuffer.allocate(16);
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, realBuffer);

        byte[] payload = new byte[] { 10, 20, 30, 40 };

        // Act: invoke the method under test
        directJson.writeRaw(payload);

        // Assert: the buffer should contain exactly the payload bytes
        // Prepare the buffer for reading
        realBuffer.flip();
        byte[] actual = new byte[realBuffer.remaining()];
        realBuffer.get(actual);

        assertTrue("Buffer should contain the exact payload",
                Arrays.equals(payload, actual));
    }
}
