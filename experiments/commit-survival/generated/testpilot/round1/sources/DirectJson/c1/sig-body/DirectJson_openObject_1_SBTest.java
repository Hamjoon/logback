package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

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
        // The buffer is a StringBuilder in the actual implementation
        String bufferContent = bufferObj.toString();
        assertEquals("Buffer should contain only the opening object character", "{", bufferContent);
    }
}
