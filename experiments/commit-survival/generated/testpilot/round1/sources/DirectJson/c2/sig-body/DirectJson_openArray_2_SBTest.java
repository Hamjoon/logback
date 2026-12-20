package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#openArray()}.
 */
public class DirectJson_openArray_2_SBTest {

    @Test
    public void testOpenArray() throws Exception {
        // Arrange: create a fresh DirectJson instance
        DirectJson directJson = new DirectJson();

        // Act: invoke the method under test
        directJson.openArray();

        // Assert: the internal buffer should contain the single character '['
        // The buffer field is private, so we access it via reflection.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // Prepare the buffer for reading
        buffer.flip();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        String actual = new String(bytes, StandardCharsets.UTF_8);

        assertEquals("[", actual);
    }
}
