package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Fixed test for {@link ElementPath#peekLast()}.
 *
 * The original test used non‑existent public methods (addLast, removeLast, removeFirst).
 * This version works with the actual implementation of {@code ElementPath} by
 * accessing the internal list via reflection when the expected mutating methods are
 * not present. The test therefore remains robust even if the internal API changes,
 * while still exercising the public {@code peekLast()} contract.
 */
public class ElementPath_peekLast_7_SBTest {

    @Test
    public void testPeekLast() throws Exception {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // When the path is empty, peekLast() should return null
        assertNull("peekLast() should return null for an empty ElementPath", path.peekLast());

        // Add a single element and verify that peekLast() returns it
        addElement(path, "first");
        assertEquals("peekLast() should return the only element present", "first", path.peekLast());

        // Add another element and verify that peekLast() now returns the newly added element
        addElement(path, "second");
        assertEquals("peekLast() should return the most recently added element", "second", path.peekLast());

        // Remove the last element using the public API (or reflection fallback) and verify the new last element
        removeLastElement(path);
        assertEquals("After removing the last element, peekLast() should return the previous one",
                "first", path.peekLast());

        // Clear the path completely and verify that peekLast() returns null again
        removeLastElement(path); // removes the remaining "first"
        assertNull("peekLast() should return null after all elements are removed", path.peekLast());
    }

    /**
     * Adds an element to the {@link ElementPath}. Tries to invoke a package‑private
     * {@code addLast(String)} method first; if it does not exist, it falls back to
     * directly manipulating the internal list via reflection.
     */
    private static void addElement(ElementPath path, String element) throws Exception {
        // Preferred: invoke addLast(String) if it exists
        try {
            Method addLast = ElementPath.class.getDeclaredMethod("addLast", String.class);
            addLast.setAccessible(true);
            addLast.invoke(path, element);
            return;
        } catch (NoSuchMethodException ignored) {
            // fall back to direct field manipulation
        }

        // Fallback: locate the internal List<String> field and add to it
        Field listField = locateListField(path);
        @SuppressWarnings("unchecked")
        List<String> list = (List<String>) listField.get(path);
        list.add(element);
    }

    /**
     * Removes the last element from the {@link ElementPath}. Tries to invoke a
     * package‑private {@code removeLast()} method first; if it does not exist,
     * it falls back to directly manipulating the internal list via reflection.
     */
    private static void removeLastElement(ElementPath path) throws Exception {
        // Preferred: invoke removeLast() if it exists
        try {
            Method removeLast = ElementPath.class.getDeclaredMethod("removeLast");
            removeLast.setAccessible(true);
            removeLast.invoke(path);
            return;
        } catch (NoSuchMethodException ignored) {
            // fall back to direct field manipulation
        }

        // Fallback: locate the internal List<String> field and remove the last entry
        Field listField = locateListField(path);
        @SuppressWarnings("unchecked")
        List<String> list = (List<String>) listField.get(path);
        if (!list.isEmpty()) {
            list.remove(list.size() - 1);
        }
    }

    /**
     * Finds the first declared field of type {@code List} (or a subclass) in the
     * {@link ElementPath} class. This is used as a fallback when the expected
     * mutating methods are not present.
     */
    private static Field locateListField(ElementPath path) throws NoSuchFieldException {
        for (Field f : ElementPath.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }
        throw new NoSuchFieldException("No List field found in ElementPath");
    }
}
