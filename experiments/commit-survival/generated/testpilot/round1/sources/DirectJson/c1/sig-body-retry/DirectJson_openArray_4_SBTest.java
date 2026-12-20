package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class DirectJson_openArray_4_SBTest {

    @Test
    public void testOpenArray() throws Exception {
        // Arrange: create a DirectJson with the default buffer (large enough for this test)
        DirectJson directJson = new DirectJson();

        // Act: invoke the method under test
        directJson.openArray("myField");

        // Use reflection to access the private ByteBuffer field named "buffer"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // Prepare the buffer for reading
        buffer.flip();

        // Extract the written bytes as a UTF‑8 string
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        String actualJson = new String(bytes, StandardCharsets.UTF_8);

        // Assert: the output should be the JSON field name followed by a colon and an opening array bracket
        assertEquals("\"myField\":[", actualJson);
    }
}
