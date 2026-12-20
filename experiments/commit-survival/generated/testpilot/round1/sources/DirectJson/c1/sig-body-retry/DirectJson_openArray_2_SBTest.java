package ch.qos.logback.core.util;

import org.junit.Test;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import static org.junit.Assert.*;

public class DirectJson_openArray_2_SBTest {

    @Test
    public void testOpenArray() throws Exception {
        // Arrange: create a DirectJson instance
        DirectJson json = new DirectJson();

        // Act: invoke the method under test
        json.openArray();

        // Access the private 'buffer' field via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(json);

        // Prepare the buffer for reading
        buffer.flip();

        // Assert: the buffer should contain exactly one byte: '['
        assertEquals("Buffer should contain exactly one byte", 1, buffer.remaining());
        byte writtenByte = buffer.get();
        assertEquals("The character written by openArray() should be '['",
                     (byte) '[', writtenByte);
    }
}
