package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;

public class ElementPath_size_8_STest {

    /**
     * Helper that adds an element to the {@link ElementPath} instance using reflection.
     * This works regardless of the actual public API (e.g. {@code addElement},
     * {@code push}, etc.) that may be present in different Logback versions.
     */
    private void addElementReflectively(ElementPath path, String element) throws Exception {
        Field f = ElementPath.class.getDeclaredField("elementPath");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> list = (List<String>) f.get(path);
        list.add(element);
    }

    /**
     * Helper that removes the last element from the {@link ElementPath} instance
     * using reflection. It mirrors the behaviour of the historic
     * {@code removeLastElement()} method.
     */
    private void removeLastElementReflectively(ElementPath path) throws Exception {
        Field f = ElementPath.class.getDeclaredField("elementPath");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> list = (List<String>) f.get(path);
        if (!list.isEmpty()) {
            list.remove(list.size() - 1);
        }
    }

    @Test
    public void testSize() throws Exception {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // Initially the size must be zero
        assertEquals("Initial size should be 0", 0, path.size());

        // Add first element and verify size increments
        addElementReflectively(path, "configuration");
        assertEquals("Size after adding one element should be 1", 1, path.size());

        // Add second element and verify size increments again
        addElementReflectively(path, "appender");
        assertEquals("Size after adding second element should be 2", 2, path.size());

        // Remove the last element and verify size decrements
        removeLastElementReflectively(path);
        assertEquals("Size after removing one element should be 1", 1, path.size());

        // Remove the remaining element and verify size returns to zero
        removeLastElementReflectively(path);
        assertEquals("Size after removing all elements should be 0", 0, path.size());
    }
}
