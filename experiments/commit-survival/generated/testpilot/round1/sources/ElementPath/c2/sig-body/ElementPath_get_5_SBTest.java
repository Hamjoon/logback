package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_get_5_SBTest {

    @Test
    public void testGet() {
        // Arrange: create an ElementPath and populate it with known parts
        ElementPath path = new ElementPath();
        path.add("root");
        path.add("child");
        path.add("grandchild");

        // Act & Assert: verify that get returns the correct element for each valid index
        assertEquals("root", path.get(0));
        assertEquals("child", path.get(1));
        assertEquals("grandchild", path.get(2));

        // Act & Assert: verify that an out‑of‑bounds index throws the expected exception
        try {
            path.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException e) {
            // Expected exception – test passes
        }
    }
}
