package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeStringValue_17_SBTest {

    @Test
    public void testWriteStringValue() {
        // Arrange: create a DirectJson instance and define key/value with characters that need escaping
        DirectJson directJson = new DirectJson();
        String key = "a\"b";
        String value = "c\\d";

        // Act: write the key/value pair
        directJson.writeStringValue(key, value);

        // Assert: the internal JSON representation should contain properly escaped strings
        // Expected JSON fragment: "\"a\\\"b\":\"c\\\\d\""
        String expected = "\"a\\\"b\":\"c\\\\d\"";

        // DirectJson does not override Object#toString(), so we need to obtain the
        // generated JSON from its public accessor.
        String actual = directJson.getJsonString();   // <-- use the proper accessor

        assertEquals(expected, actual);
    }
}
