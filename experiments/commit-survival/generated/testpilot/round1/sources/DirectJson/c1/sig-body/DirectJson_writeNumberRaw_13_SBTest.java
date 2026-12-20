package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#writeNumberRaw(long)}.
 */
public class DirectJson_writeNumberRaw_13_SBTest {

    @Test
    public void testWriteNumberRaw() throws Exception {
        // Arrange: create a DirectJson instance and inject a known ByteBuffer.
        DirectJson directJson = new DirectJson();

        // Obtain the private 'buffer' field via reflection.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = ByteBuffer.allocate(20); // ample space for the test
        bufferField.set(directJson, buffer);

        // Ensure the buffer starts at position 0.
        buffer.clear();

        // Act: write a known number.
        long number = 12345L;
        directJson.writeNumberRaw(number);

        // Assert: the buffer position should have advanced by the number of digits.
        assertEquals("Buffer position should equal number of digits written",
                5, buffer.position());

        // Verify the exact bytes written correspond to the ASCII representation of the number.
        byte[] expected = "12345".getBytes(StandardCharsets.US_ASCII);
        byte[] actual = new byte[expected.length];
        // Read from the beginning of the buffer.
        buffer.flip(); // set limit = current position, position = 0
        buffer.get(actual);
        assertArrayEquals("Buffer contents should match the ASCII digits of the number",
                expected, actual);
    }
}
