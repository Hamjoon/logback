package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code openArray(String)} method of {@link DirectJson}.
 *
 * The method is expected to write a JSON object field name (quoted),
 * followed by a colon and an opening array bracket '['.
 *
 * Expected output for {@code openArray("myKey")} is:
 * <pre>
 * "myKey":[
 * </pre>
 */
public class DirectJson_openArray_4_SBTest {

    @Test
    public void testOpenArray() throws Exception {
        // Arrange: create a DirectJson that writes into an in‑memory buffer
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DirectJson directJson = new DirectJson(baos);

        // Act: invoke the method under test
        directJson.openArray("myKey");

        // Retrieve the internal ByteBuffer that DirectJson writes into
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // Prepare the buffer for reading
        buffer.flip();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        String actual = new String(bytes, StandardCharsets.UTF_8);

        // Assert: the JSON fragment matches the expected format
        assertEquals("\"myKey\":[", actual);
    }
}
