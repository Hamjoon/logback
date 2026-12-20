package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class COWArrayList_set_18_SBTest {

    @Test
    public void testSet() throws Exception {
        // Arrange: create a COWArrayList with three elements.
        // The COWArrayList implementation in Logback does not provide a no‑arg constructor,
        // so we instantiate it with an empty array of the appropriate type.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("a");
        list.add("b");
        list.add("c");

        // Use reflection to access the private 'stale' flag.
        Field staleField = COWArrayList.class.getDeclaredField("stale");
        staleField.setAccessible(true);
        boolean staleBefore = (boolean) staleField.get(list);
        assertFalse("List should not be stale before modification", staleBefore);

        // Act: replace the element at index 1.
        String oldElement = list.set(1, "newB");

        // Assert: the returned element is the previous value.
        assertEquals("The set method should return the previous element", "b", oldElement);
        // The element at index 1 is now the new value.
        assertEquals("The element at index 1 should be replaced", "newB", list.get(1));
        // Size must remain unchanged.
        assertEquals("Size should stay the same after set", 3, list.size());

        // Verify that the list is now marked as stale.
        boolean staleAfter = (boolean) staleField.get(list);
        assertTrue("List should be marked as stale after set", staleAfter);
    }
}
