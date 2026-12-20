package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#openObject(String)}.
 */
public class DirectJson_openObject_3_SBTest {

    @Test
    public void testOpenObject() throws Exception {
        // Arrange: create a DirectJson instance with its default buffer
        DirectJson dj = new DirectJson();

        // Act: invoke the method under test
        dj.openObject("myKey");

        // Use reflection to obtain the private ByteBuffer named "buffer"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(dj);

        // Extract the written bytes up to the current position
        int length = buffer.position();
        byte[] bytes = new byte[length];
        // Duplicate the buffer to avoid altering the original position
        ByteBuffer dup = buffer.duplicate();
        dup.flip();
        dup.get(bytes);

        // Convert to a UTF‑8 string for easy comparison
        String actual = new String(bytes, StandardCharsets.UTF_8);

        // The expected JSON fragment is: "myKey":{
        String expected = "\"myKey\":{";

        // Assert that the output matches the expected fragment
        assertEquals("openObject should write a quoted key, a colon and an opening brace",
                     expected, actual);
    }
}
