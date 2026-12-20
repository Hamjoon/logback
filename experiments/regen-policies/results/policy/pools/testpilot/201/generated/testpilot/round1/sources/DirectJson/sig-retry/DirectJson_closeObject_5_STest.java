package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Fixed test for {@link DirectJson#closeObject()}.
 *
 * The original test tried to use a non‑existent constructor
 * {@code new DirectJson(writer)}.  In the current Logback version
 * {@code DirectJson} provides a no‑arg constructor and a setter for the
 * underlying {@link java.io.Writer}.  The test is updated to use that
 * API while keeping the original intent unchanged.
 */
public class DirectJson_closeObject_5_STest {

    @Test
    public void testCloseObject() throws Exception {
        // Arrange: a writer to capture the JSON output
        StringWriter writer = new StringWriter();
        DirectJson json = new DirectJson();   // use the no‑arg constructor
        json.setWriter(writer);               // inject the writer

        // Act: open an object and then close it
        json.openObject();
        json.closeObject();

        // Assert: the output should be a minimal JSON object "{}"
        assertEquals("{}", writer.toString());
    }
}
