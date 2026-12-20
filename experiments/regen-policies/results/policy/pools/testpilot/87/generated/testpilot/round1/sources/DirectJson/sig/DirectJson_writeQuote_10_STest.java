package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link DirectJson#writeQuote()}.
 */
public class DirectJson_writeQuote_10_STest {

    @Test
    public void testWriteQuote() throws IOException {
        // Arrange: a StringWriter to capture the output of DirectJson
        StringWriter sw = new StringWriter();
        DirectJson dj = new DirectJson(sw);

        // Act: write a quote twice
        dj.writeQuote();
        dj.writeQuote();

        // Assert: the underlying writer should contain exactly two double‑quote characters
        String expected = "\"\"";
        assertEquals("DirectJson.writeQuote() should write a double quote character", expected, sw.toString());
    }
}
