package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Tests for {@link DirectJson#writeNumberValue(String, long)}.
 */
public class DirectJson_writeNumberValue_18_STest {

    @Test
    public void testWriteNumberValue() throws Exception {
        // Arrange: a writer that will capture the JSON output
        StringWriter sw = new StringWriter();
        DirectJson directJson = new DirectJson();   // DirectJson has a no‑arg constructor
        directJson.setWriter(sw);                  // associate the writer with the instance

        // Act: write a JSON object containing two numeric fields
        directJson.writeStartObject();               // writes '{'
        directJson.writeNumberValue("count", 123L);  // first field, no leading comma
        directJson.writeNumberValue("neg", -5L);     // second field, should be preceded by a comma
        directJson.writeEndObject();                 // writes '}'

        // Flush to make sure everything is written out
        directJson.flush();

        // Assert: the produced JSON must match the expected format
        String expected = "{\"count\":123,\"neg\":-5}";
        assertEquals("DirectJson should correctly format numeric fields with proper commas",
                     expected, sw.toString());
    }
}
