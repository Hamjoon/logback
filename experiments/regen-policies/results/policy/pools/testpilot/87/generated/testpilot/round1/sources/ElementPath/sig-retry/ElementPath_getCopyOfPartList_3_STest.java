package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Tests for {@link ElementPath#getCopyOfPartList()}.
 * The method should return a new List instance containing the same elements
 * as the internal part list, and modifications to the returned list must not
 * affect the internal state of the {@link ElementPath}.
 *
 * The {@link ElementPath} class does not expose a public {@code add(String)} method
 * in recent Logback versions.  To keep the test compatible with all supported
 * versions we add elements via reflection, trying the known method names
 * ( {@code add}, {@code push}, {@code addElement}, {@code addPart} ).
 */
public class ElementPath_getCopyOfPartList_3_STest {

    /**
     * Adds a part to the {@link ElementPath} using reflection.
     *
     * @param elementPath the instance to modify
     * @param part        the part to add
     * @throws RuntimeException if no suitable method is found
     */
    private void addPart(ElementPath elementPath, String part) {
        String[] possibleNames = {"add", "push", "addElement", "addPart"};
        for (String name : possibleNames) {
            try {
                Method m = ElementPath.class.getDeclaredMethod(name, String.class);
                m.setAccessible(true);
                m.invoke(elementPath, part);
                return; // success
            } catch (NoSuchMethodException ignored) {
                // try next name
            } catch (Exception e) {
                throw new RuntimeException("Failed to invoke method '" + name + "' on ElementPath", e);
            }
        }
        throw new RuntimeException("No suitable method found to add a part to ElementPath");
    }

    @Test
    public void testGetCopyOfPartList() {
        // Arrange: create an ElementPath and populate it with known parts
        ElementPath elementPath = new ElementPath();
        addPart(elementPath, "first");
        addPart(elementPath, "second");
        addPart(elementPath, "third");

        // Act: obtain a copy of the part list
        List<String> copy = elementPath.getCopyOfPartList();

        // Assert: the copy contains the same elements in the same order
        assertEquals("Copy should contain three elements", 3, copy.size());
        assertEquals("first", copy.get(0));
        assertEquals("second", copy.get(1));
        assertEquals("third", copy.get(2));

        // Assert: the copy is a different object from the internal list
        assertNotSame("Returned list must be a new instance", copy, elementPath.getCopyOfPartList());

        // Act: modify the returned list
        copy.add("fourth");

        // Assert: modifications to the copy must not affect the original ElementPath
        List<String> afterModification = elementPath.getCopyOfPartList();
        assertEquals("Original ElementPath should still have three elements", 3, afterModification.size());
        assertFalse("Original list should not contain the newly added element",
                afterModification.contains("fourth"));
    }
}
