package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import java.lang.reflect.Field;
import java.nio.CharBuffer;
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
        CharBuffer buffer = (CharBuffer) bufferField.get(json);

        // Prepare the buffer for reading
        buffer.flip();

        // Assert: the buffer should contain exactly one character: '['
        assertEquals("Buffer should contain exactly one character", 1, buffer.remaining());
        assertEquals("The character written by openArray() should be '['", '[', buffer.get());
    }
}
