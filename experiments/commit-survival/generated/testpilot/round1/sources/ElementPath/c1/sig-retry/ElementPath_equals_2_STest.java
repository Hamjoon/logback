package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests the {@link ElementPath#equals(Object)} implementation.
 *
 * <p>The original test used a non‑existent {@code addElement(String)} method.
 * To keep the test independent of the internal API of {@code ElementPath},
 * elements are added via reflection to the private {@code elements} list.
 * This approach works with any version of Logback where the internal list
 * field is named {@code elements} (the name used in the reference
 * implementation).</p>
 */
public class ElementPath_equals_2_STest {

    /**
     * Adds an element to the given {@code ElementPath} using reflection.
     *
     * @param path    the {@code ElementPath} to modify
     * @param element the element to add
     */
    private static void addElement(ElementPath path, String element) {
        try {
            Field field = ElementPath.class.getDeclaredField("elements");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> elements = (List<String>) field.get(path);
            elements.add(element);
        } catch (NoSuchFieldException e) {
            throw new AssertionError("ElementPath does not contain a field named 'elements'", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access the 'elements' field of ElementPath", e);
        }
    }

    @Test
    public void testEquals() {
        // same instance
        ElementPath pathA = new ElementPath();
        addElement(pathA, "root");
        addElement(pathA, "child");
        assertTrue("An object must be equal to itself", pathA.equals(pathA));

        // different instance, same content
        ElementPath pathB = new ElementPath();
        addElement(pathB, "root");
        addElement(pathB, "child");
        assertTrue("Different instances with identical element sequences must be equal", pathA.equals(pathB));
        assertTrue("Equality must be symmetric", pathB.equals(pathA));

        // different content
        ElementPath pathC = new ElementPath();
        addElement(pathC, "root");
        addElement(pathC, "differentChild");
        assertFalse("Paths with different elements must not be equal", pathA.equals(pathC));

        // different length
        ElementPath pathD = new ElementPath();
        addElement(pathD, "root");
        assertFalse("Paths with different lengths must not be equal", pathA.equals(pathD));

        // null comparison
        assertFalse("Path must not be equal to null", pathA.equals(null));

        // comparison with unrelated type
        assertFalse("Path must not be equal to an object of another class", pathA.equals("some string"));
    }
}
