package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;
import java.lang.reflect.Field;

/**
 * Test for {@link DirectJson#writeStringValue(String, String)}.
 */
public class DirectJson_writeStringValue_17_STest {

    @Test
    public void testWriteStringValue() throws Exception {
        // Arrange: a writer to capture the JSON output
        StringWriter writer = new StringWriter();
        DirectJson directJson = new DirectJson(); // uses the no‑arg constructor

        // DirectJson does not expose a public setter for the underlying writer in this version.
        // Use reflection to inject the StringWriter instance.
        Field writerField = DirectJson.class.getDeclaredField("writer");
        writerField.setAccessible(true);
        writerField.set(directJson, writer);

        // Act: write a JSON object with a single string field that needs escaping.
        // DirectJson only writes the field itself; we add the surrounding braces manually.
        writer.append('{');
        String key = "myKey";
        String value = "a\"b\\c\n"; // contains a double‑quote, backslash and newline
        directJson.writeStringValue(key, value);
        writer.append('}');

        // Assert: the output must be a correctly escaped JSON object
        String json = writer.toString();
        // The value should be escaped as: a\"b\\c\n  ->  a\\\"b\\\\c\\n
        String expectedEscapedValue = "a\\\"b\\\\c\\n";
        String expectedJson = "{\"" + key + "\":\"" + expectedEscapedValue + "\"}";
        assertEquals("JSON output does not match the expected escaped representation",
                     expectedJson, json);
    }
}
