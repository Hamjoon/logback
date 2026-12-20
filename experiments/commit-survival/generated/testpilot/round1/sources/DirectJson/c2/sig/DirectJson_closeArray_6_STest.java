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
    public void testCloseArray() throws Exception {
        // Arrange: a DirectJson that writes into a StringWriter
        StringWriter writer = new StringWriter();
        DirectJson directJson = new DirectJson(writer);

        // Act: open an array, write a single string element and close the array
        directJson.openArray();
        directJson.writeString("test");
        directJson.closeArray();

        // Assert: the generated JSON must be exactly ["test"]
        assertEquals("[\"test\"]", writer.toString());

        // Additional assertion: calling closeArray again should be illegal
        try {
            directJson.closeArray();
            fail("Expected IllegalStateException when closing an array that is not open");
        } catch (IllegalStateException expected) {
            // expected behaviour
        }
    }
}
