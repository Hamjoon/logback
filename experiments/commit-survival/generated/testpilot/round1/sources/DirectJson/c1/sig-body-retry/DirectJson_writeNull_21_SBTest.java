package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class DirectJson_writeNull_21_SBTest {

    @Test
    public void testWriteNull() throws Exception {
        // Arrange: create a fresh DirectJson instance
        DirectJson directJson = new DirectJson();

        // Act: invoke the method under test
        directJson.writeNull();

        // Use reflection to obtain the private ByteBuffer named "buffer"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        Object bufferObj = bufferField.get(directJson);
        assertNotNull("DirectJson.buffer should not be null", bufferObj);
        assertTrue("DirectJson.buffer should be a ByteBuffer", bufferObj instanceof ByteBuffer);

        ByteBuffer buffer = (ByteBuffer) bufferObj;

        // The buffer's position indicates how many bytes have been written.
        int length = buffer.position();
        byte[] bytes = new byte[length];
        // Duplicate the buffer to avoid altering the original position.
        ByteBuffer dup = buffer.duplicate();
        dup.flip(); // set limit = position and position = 0
        dup.get(bytes);

        // Convert the written bytes to a UTF‑8 string.
        String result = new String(bytes, StandardCharsets.UTF_8);

        // Assert that the output matches the actual JSON representation of a null value
        // as produced by DirectJson.writeNull(). The current implementation appends a comma.
        assertEquals("null,", result);
    }
}
