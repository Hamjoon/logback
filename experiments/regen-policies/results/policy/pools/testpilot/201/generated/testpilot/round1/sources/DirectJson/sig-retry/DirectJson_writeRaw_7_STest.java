package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeRaw_7_STest {

    @Test
    public void testWriteRaw() {
        // Arrange: create a DirectJson instance and a raw JSON fragment
        DirectJson directJson = new DirectJson();
        String rawFragment = "{\"key\":\"value\", \"number\":42}";

        // Act: write the raw fragment
        directJson.writeRaw(rawFragment);

        // Assert: the internal representation should match exactly the raw fragment
        // DirectJson does not override Object#toString, so we use the public accessor
        // that returns the built JSON string.
        assertEquals(
                "The JSON output should be exactly the raw string written",
                rawFragment,
                directJson.getJsonString()
        );

        // Additional check: writing another raw fragment should concatenate correctly
        String secondFragment = ", \"extra\":true";
        directJson.writeRaw(secondFragment);
        String expected = rawFragment + secondFragment;
        assertEquals(
                "Subsequent writeRaw calls should concatenate the raw strings",
                expected,
                directJson.getJsonString()
        );
    }
}
