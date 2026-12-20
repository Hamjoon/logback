package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#writeRaw(byte[])}.
 */
public class DirectJson_writeRaw_9_SBTest {

    @Test
    public void testWriteRaw() throws Exception {
        // Arrange: create a DirectJson with the default constructor (capacity is sufficient for the test)
        DirectJson directJson = new DirectJson();
        byte[] input = "logback".getBytes(StandardCharsets.UTF_8);

        // Act: write the raw bytes
        directJson.writeRaw(input);

        // Use reflection to obtain the private ByteBuffer that DirectJson writes into
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // Prepare the buffer for reading
        buffer.flip();
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);

        // Assert: the buffer now contains exactly the bytes we wrote
        assertArrayEquals("The bytes written by writeRaw should match the input array", input, actual);
    }
}
