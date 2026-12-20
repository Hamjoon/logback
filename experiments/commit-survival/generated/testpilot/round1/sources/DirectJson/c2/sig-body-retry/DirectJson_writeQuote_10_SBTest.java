package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;

/**
 * Tests for {@link DirectJson#writeQuote()}.
 */
public class DirectJson_writeQuote_10_SBTest {

    @Test
    public void testWriteQuote() throws Exception {
        // DirectJson has a no‑arg constructor; it creates an internal ByteBuffer
        // with a default capacity that is sufficient for a single quote.
        DirectJson directJson = new DirectJson();

        // Invoke the method under test.
        directJson.writeQuote();

        // Access the private ByteBuffer field named "buffer".
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // After writing a single quote, the buffer's position should be 1.
        assertEquals("Buffer position should be 1 after writing a quote", 1, buffer.position());

        // The first byte in the buffer must be the ASCII double‑quote character (34).
        byte expectedQuote = (byte) '"';
        assertEquals("First byte should be a double‑quote", expectedQuote, buffer.get(0));
    }
}
