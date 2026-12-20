package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ElementPath_get_5_STest {

    @Test
    public void testGet() {
        // Arrange: create an ElementPath and populate it with known elements
        ElementPath path = new ElementPath();
        path.add("root");
        path.add("child");
        path.add("leaf");

        // Act & Assert: verify that get returns the expected element for each valid index
        assertEquals("root", path.get(0));
        assertEquals("child", path.get(1));
        assertEquals("leaf", path.get(2));

        // Act & Assert: verify that an out‑of‑bounds index throws IndexOutOfBoundsException
        try {
            path.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            path.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
