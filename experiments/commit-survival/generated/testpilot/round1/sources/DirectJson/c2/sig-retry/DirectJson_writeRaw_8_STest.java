package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Tests for {@link DirectJson#writeRaw(char)}.
 */
public class DirectJson_writeRaw_8_STest {

    @Test
    public void testWriteRaw() throws Exception {
        // Arrange: a StringWriter to capture the output of DirectJson
        StringWriter writer = new StringWriter();
        DirectJson directJson = new DirectJson();   // DirectJson has a no‑arg constructor
        directJson.setWriter(writer);               // configure it to write into our StringWriter

        // Act: write a sequence of characters using writeRaw(char)
        directJson.writeRaw('A');   // ordinary ASCII
        directJson.writeRaw('\n'); // newline (control character)
        directJson.writeRaw('Ω');   // non‑ASCII Unicode character

        // DirectJson does not buffer internally, so the writer already contains the data.
        String result = writer.toString();

        // Assert: the raw characters are emitted exactly as supplied, with no escaping.
        assertEquals("A\nΩ", result);
    }
}
