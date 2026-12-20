package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#closeObject()}.
 *
 * The original test used a constructor and methods that are not present in the
 * current {@code DirectJson} API.  The class now provides a no‑arg constructor
 * and a {@code setOutputStream(OutputStream)} method to specify the destination.
 * In addition the API offers {@code writeStringField(String, String)} for writing
 * a name/value pair inside an object.  This test has been updated to use the
 * correct API while still verifying that {@code closeObject()} correctly terminates
 * a JSON object.
 */
public class DirectJson_closeObject_5_STest {

    @Test
    public void testCloseObject() throws Exception {
        // Arrange: a stream to capture the JSON output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DirectJson json = new DirectJson();          // no‑arg constructor
        json.setOutputStream(baos);                  // tell DirectJson where to write

        // Act: write a simple JSON object {"key":"value"}
        json.openObject();                           // writes '{'
        json.writeStringField("key", "value");       // writes '"key":"value"'
        json.closeObject();                          // writes '}'

        // Assert: the output matches the expected JSON string
        String result = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("{\"key\":\"value\"}", result);
    }
}
