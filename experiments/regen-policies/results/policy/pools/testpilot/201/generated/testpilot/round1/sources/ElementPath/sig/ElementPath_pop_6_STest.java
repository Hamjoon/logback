package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_pop_6_STest {

    @Test
    public void testPop() {
        // Arrange: create a fresh ElementPath and push a few elements
        ElementPath elementPath = new ElementPath();
        elementPath.push("a");
        elementPath.push("b");
        elementPath.push("c");

        // Verify the initial state
        assertEquals("a/b/c", elementPath.getElementPath());

        // Act & Assert: pop once and verify the path is reduced
        elementPath.pop();
        assertEquals("a/b", elementPath.getElementPath());

        // Pop again
        elementPath.pop();
        assertEquals("a", elementPath.getElementPath());

        // Pop the final element
        elementPath.pop();
        assertEquals("", elementPath.getElementPath());

        // Verify that popping an empty path throws IllegalStateException
        try {
            elementPath.pop();
            fail("Expected IllegalStateException when popping from an empty ElementPath");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
