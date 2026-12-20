package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;

/**
 * Tests for {@link DirectJson#writeNumberRaw(long)}.
 */
public class DirectJson_writeNumberRaw_13_SBTest {

    @Test
    public void testWriteNumberRaw() throws Exception {
        // Arrange: create a DirectJson with the default buffer (large enough for our test numbers)
        DirectJson dj = new DirectJson();

        // Act & Assert for a few representative numbers
        long[] numbers = {1L, 123L, 9876543210L, Long.MAX_VALUE};
        for (long num : numbers) {
            // reset buffer position to 0 before each write
            resetBufferPosition(dj);

            dj.writeNumberRaw(num);

            // Retrieve the internal ByteBuffer via reflection
            Field bufferField = DirectJson.class.getDeclaredField("buffer");
            bufferField.setAccessible(true);
            ByteBuffer buffer = (ByteBuffer) bufferField.get(dj);

            // Extract written bytes
            int length = buffer.position();
            byte[] bytes = new byte[length];
            buffer.rewind(); // position = 0
            buffer.get(bytes, 0, length);

            String written = new String(bytes, StandardCharsets.UTF_8);
            assertEquals("Number " + num + " should be written correctly", Long.toString(num), written);
            assertEquals("Buffer position should match length of written number", written.length(), length);
        }
    }

    /**
     * Helper that resets the DirectJson's internal buffer position to 0.
     */
    private void resetBufferPosition(DirectJson dj) throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(dj);
        buffer.clear(); // position = 0, limit = capacity
    }
}
