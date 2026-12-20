package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_get_5_STest {

    @Test
    public void testGet() {
        // Arrange: create an ElementPath and populate it with known elements.
        ElementPath path = new ElementPath();
        path.add("root");
        path.add("parent");
        path.add("child");

        // Act & Assert: verify that get(int) returns the expected element for each valid index.
        assertEquals("root",   path.get(0));
        assertEquals("parent", path.get(1));
        assertEquals("child",  path.get(2));

        // Act & Assert: verify that an IndexOutOfBoundsException is thrown for an index that is too large.
        try {
            path.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Act & Assert: verify that an IndexOutOfBoundsException is thrown for a negative index.
        try {
            path.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
