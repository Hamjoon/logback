package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_clear_16_SBTest {

    @Test
    public void testClear() {
        // Create a COWArrayList and populate it.
        // The COWArrayList implementation in Logback does not provide a no‑arg constructor,
        // so we use the constructor that accepts an initial capacity.
        COWArrayList<String> list = new COWArrayList<String>(0);
        assertTrue("List should start empty", list.isEmpty());

        list.add("first");
        list.add("second");
        assertEquals("List should contain 2 elements after adds", 2, list.size());
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));

        // Invoke clear() – this is the method under test
        list.clear();

        // Verify that the list is now empty
        assertTrue("List should be empty after clear()", list.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, list.size());

        // Verify that subsequent modifications work as expected (i.e., the list is still functional)
        list.add("third");
        assertEquals("List should contain 1 element after adding post‑clear", 1, list.size());
        assertEquals("third", list.get(0));

        // Clear again on an already‑empty list to ensure no exception is thrown and state remains consistent
        list.clear();
        assertTrue("List should remain empty after second clear()", list.isEmpty());
        assertEquals("Size should stay 0 after second clear()", 0, list.size());
    }
}
