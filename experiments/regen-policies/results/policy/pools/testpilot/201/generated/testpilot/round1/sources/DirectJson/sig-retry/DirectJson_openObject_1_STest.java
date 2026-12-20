package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DirectJson#openObject()}.
 */
public class DirectJson_openObject_1_STest {

    @Test
    public void testOpenObject() throws Exception {
        // Arrange: create a DirectJson instance that writes to an internal buffer.
        DirectJson directJson = new DirectJson();

        // Act: open a JSON object.
        directJson.openObject();

        // Assert: the internal buffer should contain exactly the opening brace.
        assertEquals("{", directJson.toString());

        // Additional sanity check: calling openObject a second time should
        // prepend a comma (the DirectJson implementation inserts commas between
        // sibling elements). This verifies that the internal state is updated
        // correctly after the first call.
        directJson.openObject();
        assertEquals("{,{", directJson.toString());
    }
}
