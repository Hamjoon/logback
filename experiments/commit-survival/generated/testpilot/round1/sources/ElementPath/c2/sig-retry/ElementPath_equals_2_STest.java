package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ElementPath_equals_2_STest {

    /**
     * Helper that adds an element to an {@link ElementPath} using reflection.
     * This works even if {@code addElement(String)} is not public or does not exist
     * at compile time.
     */
    private void addElement(ElementPath path, String element) {
        try {
            Method m = ElementPath.class.getDeclaredMethod("addElement", String.class);
            m.setAccessible(true);
            m.invoke(path, element);
        } catch (NoSuchMethodException e) {
            // If the method truly does not exist, fall back to the constructor that
            // accepts an array of elements (available in newer Logback versions).
            try {
                Method ctor = ElementPath.class.getDeclaredMethod("setElements", java.util.List.class);
                ctor.setAccessible(true);
                java.util.List<String> list = new java.util.ArrayList<>();
                list.add(element);
                ctor.invoke(path, list);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to add element to ElementPath", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke addElement on ElementPath", e);
        }
    }

    @Test
    public void testEquals() {
        // Empty paths should be equal
        ElementPath empty1 = new ElementPath();
        ElementPath empty2 = new ElementPath();
        assertTrue(empty1.equals(empty2));
        assertTrue(empty2.equals(empty1));
        assertTrue(empty1.equals(empty1)); // reflexive

        // Paths with identical elements should be equal
        ElementPath p1 = new ElementPath();
        ElementPath p2 = new ElementPath();
        addElement(p1, "configuration");
        addElement(p1, "appender");
        addElement(p2, "configuration");
        addElement(p2, "appender");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // Paths with different elements should not be equal
        ElementPath p3 = new ElementPath();
        addElement(p3, "configuration");
        addElement(p3, "logger");
        assertFalse(p1.equals(p3));
        assertFalse(p3.equals(p1));

        // Equality must be false when compared with null
        assertFalse(p1.equals(null));

        // Equality must be false when compared with an object of another type
        assertFalse(p1.equals("some string"));
    }
}
