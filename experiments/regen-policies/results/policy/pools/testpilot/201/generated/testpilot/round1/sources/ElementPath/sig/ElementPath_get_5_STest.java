package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_get_5_STest {

    @Test
    public void testGet() {
        // Arrange: create an ElementPath and populate it with a known sequence
        ElementPath path = new ElementPath();
        path.add("configuration");
        path.add("appender");
        path.add("encoder");

        // Act & Assert: verify that get(int) returns the expected element at each index
        assertEquals("configuration", path.get(0));
        assertEquals("appender", path.get(1));
        assertEquals("encoder", path.get(2));

        // Verify that the size matches the number of added elements
        assertEquals(3, path.size());

        // Edge case: requesting an index outside the bounds should throw IndexOutOfBoundsException
        try {
            path.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            path.get(3);
            fail("Expected IndexOutOfBoundsException for index equal to size");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
