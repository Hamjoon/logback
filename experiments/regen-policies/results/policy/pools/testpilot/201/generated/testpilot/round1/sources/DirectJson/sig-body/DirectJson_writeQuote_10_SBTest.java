package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

public class DirectJson_writeQuote_10_SBTest {

    @Test
    public void testWriteQuote() throws Exception {
        // Arrange: create a DirectJson with a small buffer
        DirectJson directJson = new DirectJson(10);

        // Use reflection to obtain the private ByteBuffer field
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // Ensure the buffer is initially empty
        assertEquals(0, buffer.position());

        // Act: write a quote character
        directJson.writeQuote();

        // Assert: the buffer position should have advanced by one
        assertEquals(1, buffer.position());

        // Prepare the buffer for reading
        buffer.flip();

        // The first (and only) byte should be the double‑quote character (ASCII 34)
        byte expectedQuote = (byte) '"';
        byte actual = buffer.get();

        // Verify using JUnit assert and Hamcrest matcher
        assertEquals(expectedQuote, actual);
        assertThat(actual, Matchers.equalTo(expectedQuote));
    }
}
