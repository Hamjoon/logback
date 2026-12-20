package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests the size handling of {@link ElementPath}. The test does not rely on a
 * specific method name for adding or removing elements – it uses reflection to
 * support both the historic {@code addElement / removeLastElement} API and the
 * newer {@code push / pop} API.
 */
public class ElementPath_size_8_SBTest {

    /**
     * Helper that obtains the method used to add an element to the path.
     */
    private static Method getAddMethod(ElementPath path) {
        try {
            // Old API
            return path.getClass().getMethod("addElement", String.class);
        } catch (NoSuchMethodException e) {
            try {
                // New API
                return path.getClass().getMethod("push", String.class);
            } catch (NoSuchMethodException ex) {
                throw new IllegalStateException(
                    "Neither addElement(String) nor push(String) is available on ElementPath", ex);
            }
        }
    }

    /**
     * Helper that obtains the method used to remove the last element from the path.
     */
    private static Method getRemoveMethod(ElementPath path) {
        try {
            // Old API
            return path.getClass().getMethod("removeLastElement");
        } catch (NoSuchMethodException e) {
            try {
                // New API
                return path.getClass().getMethod("pop");
            } catch (NoSuchMethodException ex) {
                throw new IllegalStateException(
                    "Neither removeLastElement() nor pop() is available on ElementPath", ex);
            }
        }
    }

    @Test
    public void testSize() throws Exception {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // Resolve the appropriate add / remove methods via reflection
        Method addMethod = getAddMethod(path);
        Method removeMethod = getRemoveMethod(path);

        // Initially the size must be zero
        assertEquals("Initial size should be 0", 0, path.size());

        // Add a first element and verify size increments
        addMethod.invoke(path, "configuration");
        assertEquals("Size after adding one element should be 1", 1, path.size());

        // Add a second element and verify size increments again
        addMethod.invoke(path, "appender");
        assertEquals("Size after adding second element should be 2", 2, path.size());

        // Remove the last element and verify size decrements
        removeMethod.invoke(path);
        assertEquals("Size after removing one element should be 1", 1, path.size());

        // Remove the remaining element and verify size returns to zero
        removeMethod.invoke(path);
        assertEquals("Size after removing all elements should be 0", 0, path.size());

        // Removing from an empty path should not change the size (should stay 0)
        removeMethod.invoke(path);
        assertEquals("Size should remain 0 after removing from empty path", 0, path.size());
    }
}
