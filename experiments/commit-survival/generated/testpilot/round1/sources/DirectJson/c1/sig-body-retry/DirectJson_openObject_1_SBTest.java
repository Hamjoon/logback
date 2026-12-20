package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Test for {@link DirectJson#openObject()}.
 * Verifies that the internal buffer receives the opening‑object character
 * after the method is invoked.
 */
public class DirectJson_openObject_1_SBTest {

    @Test
    public void testOpenObject() throws Exception {
        // Arrange: create a DirectJson instance
        DirectJson directJson = new DirectJson();

        // Act: invoke the method under test
        directJson.openObject();

        // Assert: the internal buffer should contain exactly the opening brace
        // The buffer field is package‑private in Logback, but we access it via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        Object bufferObj = bufferField.get(directJson);
        assertNotNull("Buffer should not be null", bufferObj);
        assertTrue("Buffer should be a ByteBuffer", bufferObj instanceof ByteBuffer);

        ByteBuffer buffer = (ByteBuffer) bufferObj;

        // Duplicate the buffer so we don't disturb the original state,
        // then flip it to read from the beginning up to the current position.
        ByteBuffer dup = buffer.duplicate();
        dup.flip(); // limit = current position, position = 0

        byte[] bytes = new byte[dup.remaining()];
        dup.get(bytes);
        String bufferContent = new String(bytes, StandardCharsets.UTF_8);

        assertEquals("Buffer should contain only the opening object character", "{", bufferContent);
    }
}
