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

        // Assert: retrieve the generated JSON fragment via the public accessor.
        // DirectJson does not override Object#toString; the JSON content is exposed
        // through the getJsonString() method.
        assertEquals("\"temperature\":-12.34", directJson.getJsonString());
    }
}
