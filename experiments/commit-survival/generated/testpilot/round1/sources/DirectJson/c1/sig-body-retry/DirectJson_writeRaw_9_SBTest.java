package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;

/**
 * Tests for {@link DirectJson#writeRaw(byte[])}.
 */
public class DirectJson_writeRaw_9_SBTest {

    @Test
    public void testWriteRaw() throws Exception {
        // DirectJson provides a default buffer; it is large enough for this test.
        DirectJson json = new DirectJson();   // <-- fixed: use no‑arg constructor

        // The byte array we will write.
        byte[] payload = "logback-test".getBytes(StandardCharsets.UTF_8);

        // Invoke the method under test.
        json.writeRaw(payload);

        // Use reflection to obtain the private ByteBuffer named "buffer".
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(json);

        // Prepare the buffer for reading from the beginning.
        buffer.flip();

        // Extract the bytes that were written.
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);

        // Verify that the buffer now contains exactly the bytes we wrote.
        assertArrayEquals("The buffer should contain the exact payload written by writeRaw()", payload, actual);
    }
}
