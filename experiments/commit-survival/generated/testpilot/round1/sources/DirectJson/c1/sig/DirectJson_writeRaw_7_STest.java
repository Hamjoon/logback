package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link DirectJson#writeRaw(String)}.
 */
public class DirectJson_writeRaw_7_STest {

    @Test
    public void testWriteRaw() throws IOException {
        // Arrange: a StringWriter to capture the output of DirectJson
        StringWriter writer = new StringWriter();
        DirectJson directJson = new DirectJson(writer);

        // The raw string contains characters that would normally be escaped in JSON
        String raw = "raw\"text\\with\\slashes";

        // Act: write the raw string directly
        directJson.writeRaw(raw);

        // Assert: the writer contains exactly the raw string, unchanged
        assertEquals("The raw string should be written unchanged", raw, writer.toString());
    }
}
