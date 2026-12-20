package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Tests for {@link DirectJson#writeQuote()}.
 */
public class DirectJson_writeQuote_10_STest {

    @Test
    public void testWriteQuote() throws Exception {
        // Arrange: a StringWriter to capture output
        StringWriter writer = new StringWriter();
        DirectJson directJson = new DirectJson(writer);

        // Act: write a quote character
        directJson.writeQuote();

        // Assert: the writer should contain exactly one double‑quote character
        assertEquals("\"", writer.toString());

        // Act again: write a second quote to ensure repeatability
        directJson.writeQuote();

        // Assert: now the writer should contain two consecutive quotes
        assertEquals("\"\"", writer.toString());
    }
}
