package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#writeNull()}.
 * The method is expected to write the JSON literal {@code null}
 * followed by the key/value separator (a colon) into the internal buffer.
 */
public class DirectJson_writeNull_21_SBTest {

    @Test
    public void testWriteNull() throws Exception {
        // Create an instance of DirectJson using its public no‑arg constructor.
        DirectJson directJson = new DirectJson();

        // Access the private ByteBuffer named "buffer" via reflection.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // Ensure the buffer is empty before the call.
        buffer.clear();

        // Invoke the method under test.
        directJson.writeNull();

        // Prepare the buffer for reading.
        buffer.flip();

        // Read the bytes that were written.
        byte[] writtenBytes = new byte[buffer.remaining()];
        buffer.get(writtenBytes);

        // Convert to a String using UTF‑8 (the charset used by DirectJson).
        String actual = new String(writtenBytes, StandardCharsets.UTF_8);

        // The expected output is the literal "null" followed by the key/value separator ':'.
        String expected = "null:";

        assertEquals("DirectJson.writeNull() should write \"null:\" to the buffer", expected, actual);
    }
}
