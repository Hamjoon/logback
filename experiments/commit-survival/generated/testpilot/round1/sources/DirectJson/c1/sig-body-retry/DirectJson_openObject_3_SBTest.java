package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_openObject_3_SBTest {

    @Test
    public void testOpenObject() {
        // Arrange: create a DirectJson instance
        DirectJson directJson = new DirectJson();

        // Act: open an object with a given key
        directJson.openObject("myKey");

        // Assert: the internal buffer should contain the expected JSON fragment.
        // DirectJson does not override Object#toString(), so we retrieve the
        // generated JSON via its public accessor.
        String json = directJson.getJsonString();   // <-- use the proper accessor
        assertEquals("\"myKey\":{", json);
    }
}
