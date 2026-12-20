package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DirectJson#writeQuote()}.
 */
public class DirectJson_writeQuote_10_STest {

    @Test
    public void testWriteQuote() throws Exception {
        // Arrange: create a DirectJson instance (uses its internal buffer)
        DirectJson directJson = new DirectJson();

        // Act: write a quote character
        directJson.writeQuote();

        // Assert: the internal buffer should contain exactly one double‑quote character
        assertEquals("\"", directJson.toString());

        // Act again: write a second quote to ensure repeatability
        directJson.writeQuote();

        // Assert: now the internal buffer should contain two consecutive quotes
        assertEquals("\"\"", directJson.toString());
    }
}
