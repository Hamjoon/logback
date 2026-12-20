package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeRaw_7_STest {

    @Test
    public void testWriteRaw() {
        // Arrange: create a DirectJson instance
        DirectJson json = new DirectJson();

        // Act: write raw JSON fragments
        json.writeRaw("{\"first\":1}");
        json.writeRaw(",\"second\":2");
        json.writeRaw(",\"third\":\"value\"");

        // Assert: the internal buffer should contain the concatenated raw string exactly as written
        String expected = "{\"first\":1},\"second\":2,\"third\":\"value\"";

        // DirectJson does not override Object#toString(), so we need to obtain the
        // underlying JSON string via its public accessor.
        String actual = json.getJsonString();   // <-- use the proper accessor

        assertEquals("DirectJson.writeRaw should append raw strings without modification",
                     expected, actual);
    }
}
