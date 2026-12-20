package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public class DirectJson_writeRaw_9_SBTest {

    @Test
    public void testWriteRaw() throws Exception {
        // Prepare test data
        byte[] first = "hello".getBytes(StandardCharsets.UTF_8);
        byte[] second = " world".getBytes(StandardCharsets.UTF_8);
        byte[] expected = "hello world".getBytes(StandardCharsets.UTF_8);

        // DirectJson does not expose a public constructor with capacity in the source we have,
        // but the default constructor creates an internal ByteBuffer with a reasonable size.
        // If a capacity‑taking constructor exists, the test will still work.
        DirectJson dj = new DirectJson();

        // Write the raw byte arrays
        dj.writeRaw(first);
        dj.writeRaw(second);

        // Use reflection to obtain the private ByteBuffer field named "buffer"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(dj);

        // Prepare the buffer for reading
        buffer.flip(); // limit = current position, position = 0

        // Extract the bytes that have been written
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);

        // Verify that the content matches the concatenation of the two inputs
        assertArrayEquals("The bytes written by writeRaw should match the input sequence",
                expected, actual);
    }
}
