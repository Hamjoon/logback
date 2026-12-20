package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;

/**
 * Tests the {@code writeQuote()} method of {@link DirectJson}.
 * The method is expected to write a single quote character (the value of the
 * private static {@code QUOTE} field) into the internal {@code ByteBuffer}
 * and advance the buffer's position by one.
 */
public class DirectJson_writeQuote_10_SBTest {

    @Test
    public void testWriteQuote() throws Exception {
        // Create an instance of DirectJson (uses the default constructor)
        DirectJson directJson = new DirectJson();

        // Access the private ByteBuffer field named "buffer"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // Verify the buffer starts empty (position 0)
        assertEquals("Buffer should start with position 0", 0, buffer.position());

        // Access the private static QUOTE field (type byte)
        Field quoteField = DirectJson.class.getDeclaredField("QUOTE");
        quoteField.setAccessible(true);
        byte expectedQuote = quoteField.getByte(null); // static field, instance argument ignored

        // Invoke the method under test
        directJson.writeQuote();

        // After writing, the buffer position must have advanced by one
        assertEquals("Buffer position should be 1 after writeQuote()", 1, buffer.position());

        // Read back the byte that was written
        buffer.flip(); // prepare for reading: limit = current position, position = 0
        byte actual = buffer.get();

        // Verify that the written byte matches the QUOTE constant
        assertEquals("The byte written by writeQuote() must equal QUOTE constant", expectedQuote, actual);
    }
}
