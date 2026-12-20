package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;

public class ElementPath_toString_10_STest {

    /**
     * Helper that obtains the internal mutable list used by {@link ElementPath}
     * to store element names. The field name differs between Logback versions
     * (it has been called {@code elementPath} or {@code path}), so we try both.
     */
    @SuppressWarnings("unchecked")
    private static List<String> getInternalList(ElementPath path) throws Exception {
        Field f;
        try {
            f = ElementPath.class.getDeclaredField("elementPath");
        } catch (NoSuchFieldException e) {
            // older Logback versions used the name "path"
            f = ElementPath.class.getDeclaredField("path");
        }
        f.setAccessible(true);
        return (List<String>) f.get(path);
    }

    @Test
    public void testToString() throws Exception {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // The internal list should be empty initially
        List<String> internal = getInternalList(path);
        assertTrue("Internal list should start empty", internal.isEmpty());

        // Empty path should produce an empty string
        assertEquals("Empty path should be empty string", "", path.toString());

        // Add a single element and verify the string representation
        internal.add("configuration");
        assertEquals("Single element", "configuration", path.toString());

        // Add more elements and verify the hierarchical representation
        internal.add("appender");
        internal.add("file");
        assertEquals("Three elements", "configuration/appender/file", path.toString());

        // Remove the last element and verify the updated representation
        internal.remove(internal.size() - 1); // pop "file"
        assertEquals("After pop", "configuration/appender", path.toString());

        // Remove all elements one by one and ensure we end up with an empty string again
        internal.remove(internal.size() - 1); // pop "appender"
        internal.remove(internal.size() - 1); // pop "configuration"
        assertEquals("All elements removed", "", path.toString());
    }
}
