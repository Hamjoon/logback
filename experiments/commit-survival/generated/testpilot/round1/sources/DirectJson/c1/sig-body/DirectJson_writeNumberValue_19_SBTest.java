package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberValue_19_SBTest {

    @Test
    public void testWriteNumberValue() {
        // Arrange: create a fresh DirectJson instance
        DirectJson json = new DirectJson();

        // Act: write a numeric entry
        json.writeNumberValue("sampleKey", 123.456);

        // Assert: the internal JSON representation should match the expected format
        // DirectJson writes the key as a quoted string, followed by a colon, then the number.
        assertEquals("\"sampleKey\":123.456", json.toString());
    }
}
