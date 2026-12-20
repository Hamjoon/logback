package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_pop_6_STest {

    /**
     * Helper that builds the string representation of an {@link ElementPath}
     * by joining its internal list of element names with '/'.
     */
    private static String asPathString(ElementPath elementPath) {
        // ElementPath#getPath() returns a java.util.List<String> of the pushed elements.
        // Joining an empty list yields an empty string, which matches the expected
        // representation for an empty path.
        return String.join("/", elementPath.getPath());
    }

    @Test
    public void testPop() {
        // Arrange: create a fresh ElementPath and push a few elements
        ElementPath elementPath = new ElementPath();
        elementPath.push("a");
        elementPath.push("b");
        elementPath.push("c");

        // Verify the initial state
        assertEquals("a/b/c", asPathString(elementPath));

        // Act & Assert: pop once and verify the path is reduced
        elementPath.pop();
        assertEquals("a/b", asPathString(elementPath));

        // Pop again
        elementPath.pop();
        assertEquals("a", asPathString(elementPath));

        // Pop the final element
        elementPath.pop();
        assertEquals("", asPathString(elementPath));

        // Verify that popping an empty path throws IllegalStateException
        try {
            elementPath.pop();
            fail("Expected IllegalStateException when popping from an empty ElementPath");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
