package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.StringWriter;

/**
 * Tests for {@link DirectJson#writeNumberValue(String, double)}.
 */
public class DirectJson_writeNumberValue_19_STest {

    @Test
    public void testWriteNumberValue() throws Exception {
        // Arrange: a StringWriter to capture the JSON output
        StringWriter writer = new StringWriter();
        DirectJson directJson = new DirectJson(writer);

        // Act: write a numeric field
        double value = Math.PI; // 3.141592653589793
        directJson.writeNumberValue("pi", value);

        // Assert: the output contains the expected key/value pair
        String json = writer.toString();
        // DirectJson does not add surrounding braces or whitespace – it simply writes the key/value pair.
        // The expected fragment is: "pi":3.141592653589793
        assertThat(json, Matchers.containsString("\"pi\":3.141592653589793"));
        // No extra characters should be present
        assertEquals("\"pi\":3.141592653589793", json);
    }
}
