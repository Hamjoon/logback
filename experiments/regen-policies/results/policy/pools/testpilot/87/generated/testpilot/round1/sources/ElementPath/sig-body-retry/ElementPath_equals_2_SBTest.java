package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests the {@link ElementPath#equals(Object)} implementation.
 *
 * <p>The original test used {@code ElementPath.add(String)} which is not present
 * in the version of Logback bundled with the kata.  To keep the test robust
 * across different Logback releases we add elements via reflection, trying both
 * the historic {@code add(String)} method and the newer {@code addElement(String)}
 * method.  This approach avoids compile‑time dependencies on a particular API
 * while still exercising the intended behaviour.</p>
 */
public class ElementPath_equals_2_SBTest {

    /**
     * Adds an element to the given {@link ElementPath} using reflection.
     *
     * @param path the {@code ElementPath} instance
     * @param element the element name to add
     */
    private static void addElement(ElementPath path, String element) {
        try {
            // Try the older API first
            Method m = ElementPath.class.getMethod("add", String.class);
            m.invoke(path, element);
        } catch (NoSuchMethodException e) {
            try {
                // Fallback to the newer API
                Method m = ElementPath.class.getMethod("addElement", String.class);
                m.invoke(path, element);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to add element to ElementPath", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to add element to ElementPath", e);
        }
    }

    @Test
    public void testEquals() {
        // equal paths – same elements, same order
        ElementPath p1 = new ElementPath();
        addElement(p1, "first");
        addElement(p1, "second");

        ElementPath p2 = new ElementPath();
        addElement(p2, "first");
        addElement(p2, "second");

        assertTrue("Identical paths should be equal", p1.equals(p2));
        assertTrue("Equality must be symmetric", p2.equals(p1));
        assertTrue("Object must be equal to itself", p1.equals(p1));

        // comparison with null
        assertFalse("Path must not be equal to null", p1.equals(null));

        // comparison with an object of a different type
        assertFalse("Path must not be equal to a non‑ElementPath object", p1.equals("first"));

        // different size
        ElementPath p3 = new ElementPath();
        addElement(p3, "first"); // only one element
        assertFalse("Paths of different sizes must not be equal", p1.equals(p3));

        // same size but different element values
        ElementPath p4 = new ElementPath();
        addElement(p4, "first");
        addElement(p4, "different");
        assertFalse("Paths with different element values must not be equal", p1.equals(p4));
    }
}
