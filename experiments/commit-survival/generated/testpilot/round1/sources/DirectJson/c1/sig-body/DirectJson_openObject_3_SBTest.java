package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_openObject_3_SBTest {

    @Test
    public void testOpenObject() {
        // Arrange: create a DirectJson instance
        DirectJson directJson = new DirectJson();

        // Act: open an object with a given key
        directJson.openObject("myKey");

        // Assert: the internal buffer should contain the expected JSON fragment
        // DirectJson's toString() returns the current buffer content as a String.
        String json = directJson.toString();
        assertEquals("\"myKey\":{", json);
    }
}
