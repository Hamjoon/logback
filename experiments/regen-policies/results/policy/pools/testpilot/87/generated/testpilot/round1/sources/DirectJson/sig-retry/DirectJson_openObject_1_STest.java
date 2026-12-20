package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DirectJson#openObject()}.
 */
public class DirectJson_openObject_1_STest {

    @Test
    public void testOpenObject() throws Exception {
        // Arrange: create a DirectJson instance using the no‑arg constructor
        DirectJson directJson = new DirectJson();

        // Act: open a JSON object
        directJson.openObject();

        // Assert: the JSON representation contains exactly the opening brace
        // DirectJson overrides {@code toString()} to return the current JSON buffer.
        String json = directJson.toString();
        assertEquals("{", json);
    }
}
