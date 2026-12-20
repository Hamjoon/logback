package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Tests for {@link DirectJson#writeQuote()}.
 */
public class DirectJson_writeQuote_10_STest {

    @Test
    public void testWriteQuote() throws Exception {
        // Arrange: a StringWriter to capture the output
        StringWriter sw = new StringWriter();
        DirectJson directJson = new DirectJson();   // use the no‑arg constructor
        directJson.setWriter(sw);                  // inject the writer

        // Act: write a quote twice
        directJson.writeQuote();
        directJson.writeQuote();

        // Assert: the writer should contain exactly two double‑quote characters
        assertEquals("\"\"", sw.toString());
    }
}
