package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_openObject_3_SBTest {

    @Test
    public void testOpenObject() {
        // Arrange: create a DirectJson instance with a small buffer (enough for the test)
        DirectJson directJson = new DirectJson(64);

        // Act: open an object with a known key
        directJson.openObject("foo");

        // Assert: the internal buffer should contain the JSON fragment "\"foo\":{"
        // DirectJson overrides toString() to return the current buffer content as a UTF‑8 string.
        String jsonFragment = directJson.toString();
        assertEquals("\"foo\":{", jsonFragment);
    }
}
