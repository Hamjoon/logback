package ch.qos.logback.core.util;

import org.junit.Test;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import static org.junit.Assert.*;

public class DirectJson_writeString_11_SBTest {

    @Test
    public void testWriteString() throws Exception {
        // Arrange: create a DirectJson with the default buffer (large enough for the test)
        DirectJson dj = new DirectJson();

        // Act: write a simple string (as a JSON key)
        dj.writeString("test");

        // Use reflection to obtain the private ByteBuffer that DirectJson writes into
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(dj);

        // Prepare the buffer for reading
        buffer.flip();

        // Collect the bytes that were written
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);

        // Expected JSON fragment: "test":
        byte[] expected = new byte[] {
                (byte) '"',   // opening quote
                (byte) 't',
                (byte) 'e',
                (byte) 's',
                (byte) 't',
                (byte) '"',   // closing quote
                (byte) ':'    // key‑value separator
        };

        // Assert: the bytes match the expected sequence
        assertArrayEquals("DirectJson.writeString should produce \"test\":", expected, actual);
        // Also assert that the buffer length is exactly the expected length
        assertEquals("Buffer length should match expected output size", expected.length, actual.length);
    }
}
