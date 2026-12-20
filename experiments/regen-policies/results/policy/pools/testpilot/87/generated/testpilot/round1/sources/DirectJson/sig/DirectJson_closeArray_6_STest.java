package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Tests for {@link DirectJson#closeArray()}.
 */
public class DirectJson_closeArray_6_STest {

    @Test
    public void testCloseArray() {
        // Arrange: a StringWriter to capture the JSON output
        StringWriter writer = new StringWriter();
        DirectJson json = new DirectJson(writer);

        // Act: open an array and then close it
        json.openArray();
        json.closeArray();

        // Assert: the output should be a correctly closed empty array
        assertEquals("[]", writer.toString());

        // Act & Assert: calling closeArray again should be illegal (state mismatch)
        try {
            json.closeArray();
            fail("Expected IllegalStateException when closing an array that is not open");
        } catch (IllegalStateException e) {
            // Expected exception – test passes
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("array"));
        }
    }
}
