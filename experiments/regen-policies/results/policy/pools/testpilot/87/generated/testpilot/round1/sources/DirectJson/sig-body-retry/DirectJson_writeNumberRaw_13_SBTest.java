package ch.qos.logback.core.util;

import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class DirectJson_writeNumberRaw_13_SBTest {

    @Test
    public void testWriteNumberRaw() throws Exception {
        // Arrange: a writable buffer and the DirectJson instance
        ByteBuffer buffer = ByteBuffer.allocate(32);
        DirectJson directJson = new DirectJson();

        // DirectJson does not expose a public constructor that accepts a ByteBuffer.
        // The class lives in the same package as this test, so we can set the
        // internal buffer field via reflection (or directly if the field has package
        // visibility). This makes the test independent of the exact accessor name.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, buffer);

        // Act: write a known long value
        long value = 9876543210L;
        directJson.writeNumberRaw(value);

        // Assert: the buffer position must equal the number of digits written
        String expected = Long.toString(value);
        assertEquals("Buffer position should match digit count",
                expected.length(), buffer.position());

        // Extract the bytes that were written and convert them to a String
        byte[] written = new byte[expected.length()];
        System.arraycopy(buffer.array(), 0, written, 0, expected.length());
        String actual = new String(written, StandardCharsets.US_ASCII);

        // Verify the textual representation matches the original number
        assertEquals("Written digits must match the number's string representation",
                expected, actual);
    }
}
