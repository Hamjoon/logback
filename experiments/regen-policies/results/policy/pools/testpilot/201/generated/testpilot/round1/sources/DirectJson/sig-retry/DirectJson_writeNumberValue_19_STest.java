package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DirectJson#writeNumberValue(String, double)}.
 */
public class DirectJson_writeNumberValue_19_STest {

    @Test
    public void testWriteNumberValue() throws Exception {
        // Arrange: create a DirectJson instance (uses the default no‑arg constructor)
        DirectJson directJson = new DirectJson();

        // Act: write a numeric field
        double value = Math.PI; // 3.141592653589793
        directJson.writeNumberValue("pi", value);

        // Assert: the output contains the expected key/value pair
        String json = directJson.toString();
        // DirectJson does not add surrounding braces or whitespace – it simply writes the key/value pair.
        // The expected fragment is: "pi":3.141592653589793
        assertThat(json, Matchers.containsString("\"pi\":3.141592653589793"));
        // No extra characters should be present
        assertEquals("\"pi\":3.141592653589793", json);
    }
}
