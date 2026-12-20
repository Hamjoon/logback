package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DirectJson#closeArray()}.
 */
public class DirectJson_closeArray_6_STest {

    @Test
    public void testCloseArray() throws Exception {
        // Arrange: a DirectJson instance using its default constructor
        DirectJson json = new DirectJson();

        // Act: open an array and then close it
        json.openArray();
        json.closeArray();

        // Assert: the output must be a correctly closed empty array
        String output = json.toString();   // DirectJson renders its content via toString()
        assertEquals("[]", output);

        // Act & Assert: a second call to closeArray() without a matching openArray()
        // should raise an IllegalStateException (the exact exception type used by DirectJson)
        try {
            json.closeArray();
            fail("Expected IllegalStateException when closing an array that was not opened");
        } catch (IllegalStateException expected) {
            // expected path – nothing to do
        }
    }
}
