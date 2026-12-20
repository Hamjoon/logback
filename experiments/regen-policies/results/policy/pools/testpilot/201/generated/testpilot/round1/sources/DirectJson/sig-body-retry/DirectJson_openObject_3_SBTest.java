package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_openObject_3_SBTest {

    @Test
    public void testOpenObject() {
        // Arrange: create a DirectJson instance using the no‑arg constructor
        DirectJson directJson = new DirectJson();

        // Act: open an object with a known key
        directJson.openObject("foo");

        // Assert: the internal buffer should contain the JSON fragment "\"foo\":{"
        // DirectJson overrides toString() to return the current buffer content as a UTF‑8 string.
        String jsonFragment = directJson.toString();
        assertEquals("\"foo\":{", jsonFragment);
    }
}
