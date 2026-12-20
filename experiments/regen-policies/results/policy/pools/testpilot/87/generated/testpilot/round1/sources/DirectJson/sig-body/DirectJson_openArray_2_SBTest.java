package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import static org.junit.Assert.*;

public class DirectJson_openArray_2_SBTest {

    @Test
    public void testOpenArray() throws Exception {
        // Arrange: create a DirectJson instance
        DirectJson directJson = new DirectJson();

        // Act: invoke the method under test
        directJson.openArray();

        // Use reflection to obtain the private buffer field
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        Object bufferObj = bufferField.get(directJson);
        assertNotNull("DirectJson.buffer should not be null after openArray()", bufferObj);
        assertTrue("DirectJson.buffer should be a ByteBuffer", bufferObj instanceof ByteBuffer);
        ByteBuffer buffer = (ByteBuffer) bufferObj;

        // The buffer should now contain exactly one byte (the OPEN_ARR token)
        assertEquals("Buffer should contain exactly one byte after openArray()", 1, buffer.position());

        // Retrieve the expected token value from the private static constant OPEN_ARR
        Field openArrField = DirectJson.class.getDeclaredField("OPEN_ARR");
        openArrField.setAccessible(true);
        byte expectedToken = openArrField.getByte(null);

        // Verify that the byte written to the buffer matches the expected token
        buffer.flip(); // prepare for reading
        byte actualToken = buffer.get();
        assertEquals("The byte written by openArray() should match DirectJson.OPEN_ARR", expectedToken, actualToken);
    }
}
