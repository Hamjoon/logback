package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ElementPath_size_8_SBTest {

    /**
     * Helper that adds an element to an {@link ElementPath} instance.
     * It tries a few common method names that have been used in different
     * Logback versions (e.g. {@code addElement}, {@code add}, {@code push}).
     * If none of them exist the test fails.
     */
    private void addElement(ElementPath path, String element) {
        Method m = null;
        String[] candidates = {"addElement", "add", "push", "append"};
        for (String name : candidates) {
            try {
                m = ElementPath.class.getDeclaredMethod(name, String.class);
                break;                     // found a suitable method
            } catch (NoSuchMethodException ignored) {
                // try the next candidate
            }
        }
        if (m == null) {
            fail("No method found on ElementPath to add an element (tried: addElement, add, push, append)");
        }
        try {
            m.setAccessible(true);
            m.invoke(path, element);
        } catch (Exception e) {
            fail("Failed to invoke method '" + m.getName() + "' on ElementPath: " + e);
        }
    }

    @Test
    public void testSize() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // Initially the path should be empty
        assertEquals("Initial size should be 0", 0, path.size());

        // Add first element and verify size increments
        addElement(path, "root");
        assertEquals("Size after adding one element should be 1", 1, path.size());

        // Add second element and verify size increments again
        addElement(path, "child");
        assertEquals("Size after adding second element should be 2", 2, path.size());
    }
}
