package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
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
        assertEquals("The JSON output should be exactly the raw string written",
                rawFragment, directJson.toString());

        // Additional check: writing another raw fragment should concatenate correctly
        String secondFragment = ", \"extra\":true";
        directJson.writeRaw(secondFragment);
        String expected = rawFragment + secondFragment;
        assertEquals("Subsequent writeRaw calls should concatenate the raw strings",
                expected, directJson.toString());
    }
}
