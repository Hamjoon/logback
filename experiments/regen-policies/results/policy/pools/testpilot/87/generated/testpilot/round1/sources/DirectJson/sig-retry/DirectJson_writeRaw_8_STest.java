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
        // Arrange: a StringWriter to capture the output
        StringWriter writer = new StringWriter();
        DirectJson directJson = new DirectJson();   // DirectJson has a no‑arg constructor
        directJson.setWriter(writer);              // configure it to write to our StringWriter

        // Act: write a sequence of raw characters
        directJson.writeRaw('A');
        directJson.writeRaw('b');
        directJson.writeRaw('1');
        directJson.writeRaw('\"'); // a double‑quote should be written as‑is
        directJson.writeRaw('\n'); // newline character should be written as‑is

        // Flush to ensure all data is pushed to the underlying writer
        writer.flush();

        // Assert: the writer contains exactly the characters written, in order
        String expected = "Ab1\"\n";
        assertEquals("DirectJson.writeRaw should write characters verbatim", expected, writer.toString());
    }
}
