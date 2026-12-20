package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;

/**
 * Test for {@link DirectJson#writeStringValue(String, String)}.
 */
public class DirectJson_writeStringValue_17_STest {

    @Test
    public void testWriteStringValue() throws Exception {
        // Arrange: a writer to capture the JSON output
        StringWriter writer = new StringWriter();
        DirectJson directJson = new DirectJson(writer);

        // Act: write a JSON object with a single string field that needs escaping
        directJson.writeStartObject();
        String key = "myKey";
        String value = "a\"b\\c\n";               // contains a double‑quote, backslash and newline
        directJson.writeStringValue(key, value);
        directJson.writeEndObject();

        // Assert: the output must be a correctly escaped JSON object
        String json = writer.toString();
        // The value should be escaped as: a\"b\\c\n  ->  a\\\"b\\\\c\\n
        String expectedEscapedValue = "a\\\"b\\\\c\\n";
        String expectedJson = "{\"" + key + "\":\"" + expectedEscapedValue + "\"}";
        assertEquals("JSON output does not match the expected escaped representation", expectedJson, json);
    }
}
