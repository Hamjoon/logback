package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_get_5_SBTest {

    @Test
    public void testGet() {
        // Arrange: build a simple element path
        ElementPath path = new ElementPath();
        path.add("configuration");
        path.add("appender");
        path.add("encoder");

        // Act & Assert: verify that each index returns the expected element
        assertEquals("configuration", path.get(0));
        assertEquals("appender",      path.get(1));
        assertEquals("encoder",       path.get(2));

        // Assert: requesting an index beyond the list size should throw IndexOutOfBoundsException
        try {
            path.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Assert: requesting a negative index should also throw IndexOutOfBoundsException
        try {
            path.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
