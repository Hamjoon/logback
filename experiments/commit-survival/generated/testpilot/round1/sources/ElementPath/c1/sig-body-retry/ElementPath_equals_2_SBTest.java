package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Fixed test for {@link ElementPath#equals(Object)}.
 *
 * The original test used a non‑existent {@code add(String)} method.
 * To keep the test independent of the concrete mutating API of {@code ElementPath},
 * we add elements via reflection, directly manipulating the internal {@code List<String>}
 * that stores the path components.
 */
public class ElementPath_equals_2_SBTest {

    /** Helper that injects a path element into an {@link ElementPath} instance via reflection. */
    private static void addElement(ElementPath ep, String element) {
        try {
            Field pathField = ElementPath.class.getDeclaredField("path");
            pathField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> path = (List<String>) pathField.get(ep);
            path.add(element);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to add element to ElementPath via reflection", e);
        }
    }

    @Test
    public void testEquals() {
        // two identical paths
        ElementPath p1 = new ElementPath();
        addElement(p1, "a");
        addElement(p1, "b");

        ElementPath p2 = new ElementPath();
        addElement(p2, "a");
        addElement(p2, "b");

        // reflexive
        assertTrue(p1.equals(p1));

        // symmetric and content‑based equality
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // different size
        ElementPath p3 = new ElementPath();
        addElement(p3, "a");
        assertFalse(p1.equals(p3));

        // same size, different element
        ElementPath p4 = new ElementPath();
        addElement(p4, "a");
        addElement(p4, "c");
        assertFalse(p1.equals(p4));

        // null comparison
        assertFalse(p1.equals(null));

        // comparison with an unrelated type
        assertFalse(p1.equals("not an ElementPath"));
    }
}
