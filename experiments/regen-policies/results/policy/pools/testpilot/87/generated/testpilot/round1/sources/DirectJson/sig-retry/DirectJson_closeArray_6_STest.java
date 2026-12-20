package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;

/**
 * Tests for {@link DirectJson#closeArray()}.
 */
public class DirectJson_closeArray_6_STest {

    @Test
    public void testCloseArray() {
        // Arrange: create a DirectJson instance that writes to an internal buffer
        DirectJson json = new DirectJson();

        // Act: open an array and then close it
        json.openArray();
        json.closeArray();

        // Assert: the output should be a correctly closed empty array
        assertEquals("[]", json.toString());

        // Act & Assert: calling closeArray again should be illegal (state mismatch)
        try {
            json.closeArray();
            fail("Expected IllegalStateException when closing an array that is not open");
        } catch (IllegalStateException e) {
            // Expected exception – test passes
            assertThat(e.getMessage(), Matchers.containsString("array"));
        }
    }
}
