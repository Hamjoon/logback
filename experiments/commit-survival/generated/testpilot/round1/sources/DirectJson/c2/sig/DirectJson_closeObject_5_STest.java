package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#closeObject()}.
 */
public class DirectJson_closeObject_5_STest {

    @Test
    public void testCloseObject() throws Exception {
        // Arrange: a stream to capture the JSON output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DirectJson json = new DirectJson(baos);

        // Act: write a simple JSON object {"key":"value"}
        json.openObject();                 // writes '{'
        json.writeFieldName("key");        // writes '"key":'
        json.writeString("value");         // writes '"value"'
        json.closeObject();                // writes '}'

        // Assert: the output matches the expected JSON string
        String result = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("{\"key\":\"value\"}", result);
    }
}
