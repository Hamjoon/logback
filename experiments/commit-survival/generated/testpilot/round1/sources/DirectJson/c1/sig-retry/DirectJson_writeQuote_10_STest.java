package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeQuote_10_STest {

    @Test
    public void testWriteQuote() {
        // Arrange: create a fresh DirectJson instance
        DirectJson json = new DirectJson();

        // Act: write a quote character
        json.writeQuote();

        // Assert: the internal buffer should contain exactly one double‑quote character
        assertEquals("\"", json.getStringBuilder().toString());

        // Act again: write a second quote
        json.writeQuote();

        // Assert: the buffer should now contain two consecutive quotes
        assertEquals("\"\"", json.getStringBuilder().toString());
    }
}
