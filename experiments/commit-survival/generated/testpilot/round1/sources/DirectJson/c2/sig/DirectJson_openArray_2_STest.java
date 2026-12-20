package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Tests for {@link DirectJson#openArray()}.
 */
public class DirectJson_openArray_2_STest {

    @Test
    public void testOpenArray() {
        // Arrange: a StringWriter to capture the JSON output
        StringWriter writer = new StringWriter();
        DirectJson directJson = new DirectJson(writer);

        // Act: open a JSON array
        directJson.openArray();

        // Assert: the writer should contain exactly the opening bracket
        assertEquals("[", writer.toString());

        // Additional sanity check: after opening an array, writing a value should
        // produce a correctly formatted JSON fragment (value without leading comma)
        directJson.writeValue("42");
        assertEquals("[42", writer.toString());

        // Closing the array should finish the JSON structure
        directJson.closeArray();
        assertEquals("[42]", writer.toString());
    }
}
