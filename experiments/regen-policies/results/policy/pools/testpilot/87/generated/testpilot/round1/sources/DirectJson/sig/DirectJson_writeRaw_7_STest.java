package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Tests for {@link DirectJson#writeRaw(String)}.
 */
public class DirectJson_writeRaw_7_STest {

    @Test
    public void testWriteRaw() throws Exception {
        // Arrange: a StringWriter to capture the output of DirectJson
        StringWriter writer = new StringWriter();
        DirectJson directJson = new DirectJson(writer);

        // Act: write a raw string that contains characters which would normally be escaped
        String raw = "raw\"text\nwith\ttabs\\and\\backslashes";
        directJson.writeRaw(raw);
        // Ensure any buffered data is flushed to the underlying writer
        directJson.flush();

        // Assert: the writer contains exactly the raw string, unchanged
        assertEquals("The raw string should be written unchanged", raw, writer.toString());
    }
}
