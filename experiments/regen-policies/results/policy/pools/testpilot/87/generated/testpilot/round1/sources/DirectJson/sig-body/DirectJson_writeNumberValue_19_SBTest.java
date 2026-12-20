package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberValue_19_SBTest {

    @Test
    public void testWriteNumberValue() {
        // Arrange: create a DirectJson instance
        DirectJson directJson = new DirectJson();

        // Act: write a numeric JSON entry
        directJson.writeNumberValue("temperature", -12.34);

        // Assert: the internal JSON representation matches the expected format
        // DirectJson writes the key as a quoted string, a colon separator, then the number.
        assertEquals("\"temperature\":-12.34", directJson.toString());
    }
}
