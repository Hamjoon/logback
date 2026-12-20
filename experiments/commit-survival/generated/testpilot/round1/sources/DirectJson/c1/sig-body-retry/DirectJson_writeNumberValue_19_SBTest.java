package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberValue_19_SBTest {

    @Test
    public void testWriteNumberValue() {
        // Arrange: create a fresh DirectJson instance
        DirectJson json = new DirectJson();

        // Act: write a numeric entry
        json.writeNumberValue("sampleKey", 123.456);

        // DirectJson keeps the generated JSON in an internal StringBuilder.
        // The public accessor getJsonString() returns the current content.
        String actualJson = json.getJsonString();

        // Assert: the internal JSON representation should match the expected format
        // DirectJson writes the key as a quoted string, followed by a colon, then the number.
        assertEquals("\"sampleKey\":123.456", actualJson);
    }
}
