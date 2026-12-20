package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_get_5_STest {

    @Test
    public void testGet() {
        // Arrange: create an ElementPath and populate it with known elements
        ElementPath path = new ElementPath();
        path.add("configuration");
        path.add("appender");
        path.add("encoder");

        // Act & Assert: verify that get returns the correct element for each valid index
        assertEquals("configuration", path.get(0));
        assertEquals("appender", path.get(1));
        assertEquals("encoder", path.get(2));

        // Assert: requesting an index beyond the current size should throw IndexOutOfBoundsException
        try {
            path.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Assert: requesting a negative index should also throw IndexOutOfBoundsException
        try {
            path.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
