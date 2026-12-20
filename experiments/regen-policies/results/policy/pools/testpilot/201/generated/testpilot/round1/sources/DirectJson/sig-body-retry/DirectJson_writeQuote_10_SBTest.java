package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

public class DirectJson_writeQuote_10_SBTest {

    @Test
    public void testWriteQuote() throws Exception {
        // Arrange: create a DirectJson using the no‑arg constructor
        DirectJson directJson = new DirectJson();

        // Replace the internal ByteBuffer with a small one (capacity 10)
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer testBuffer = ByteBuffer.allocate(10);
        bufferField.set(directJson, testBuffer);

        // Ensure the buffer is initially empty
        assertEquals(0, testBuffer.position());

        // Act: write a quote character
        directJson.writeQuote();

        // Assert: the buffer position should have advanced by one
        assertEquals(1, testBuffer.position());

        // Prepare the buffer for reading
        testBuffer.flip();

        // The first (and only) byte should be the double‑quote character (ASCII 34)
        byte expectedQuote = (byte) '"';
        byte actual = testBuffer.get();

        // Verify using JUnit assert and Hamcrest matcher
        assertEquals(expectedQuote, actual);
        assertThat(actual, Matchers.equalTo(expectedQuote));
    }
}
