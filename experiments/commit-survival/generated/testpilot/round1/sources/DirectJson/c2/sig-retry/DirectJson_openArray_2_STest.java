package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DirectJson#openArray()}.
 */
public class DirectJson_openArray_2_STest {

    @Test
    public void testOpenArray() {
        // Arrange: create a DirectJson instance that writes to an internal buffer
        DirectJson directJson = new DirectJson();

        // Act: open a JSON array
        directJson.openArray();

        // Assert: the internal buffer should contain exactly the opening bracket
        assertEquals("[", directJson.toString());

        // Additional sanity check: after opening an array, writing a numeric value
        // should produce a correctly formatted JSON fragment (value without leading comma)
        directJson.writeValue(42);
        assertEquals("[42", directJson.toString());

        // Closing the array should finish the JSON structure
        directJson.closeArray();
        assertEquals("[42]", directJson.toString());
    }
}
