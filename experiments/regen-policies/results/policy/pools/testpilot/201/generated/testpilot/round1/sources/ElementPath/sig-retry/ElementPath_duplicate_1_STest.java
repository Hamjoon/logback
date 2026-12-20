package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;

public class ElementPath_duplicate_1_STest {

    /**
     * Helper that uses reflection to obtain the internal element list of an {@link ElementPath}.
     */
    @SuppressWarnings("unchecked")
    private static List<String> getInternalList(ElementPath ep) {
        try {
            Field f = ElementPath.class.getDeclaredField("elementList");
            f.setAccessible(true);
            return (List<String>) f.get(ep);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access ElementPath internal list", e);
        }
    }

    /**
     * Helper that adds an element to the {@link ElementPath} via its internal list.
     */
    private static void add(ElementPath ep, String element) {
        getInternalList(ep).add(element);
    }

    @Test
    public void testDuplicate() {
        // create an original ElementPath and populate it
        ElementPath original = new ElementPath();
        add(original, "first");
        add(original, "second");

        // duplicate it
        ElementPath duplicate = original.duplicate();

        // the duplicate must be a different instance
        assertNotSame("duplicate should be a different object", original, duplicate);

        // but it must contain the same elements in the same order
        assertEquals("size must be equal", original.size(), duplicate.size());
        for (int i = 0; i < original.size(); i++) {
            assertEquals("element at index " + i + " must be equal",
                    getInternalList(original).get(i),
                    getInternalList(duplicate).get(i));
        }

        // modifications to the original must not affect the duplicate
        add(original, "third");
        assertEquals("original size should have increased", 3, original.size());
        assertEquals("duplicate size must remain unchanged", 2, duplicate.size());

        // the newly added element must not appear in the duplicate
        assertFalse("duplicate must not contain the newly added element",
                getInternalList(duplicate).contains("third"));
    }
}
