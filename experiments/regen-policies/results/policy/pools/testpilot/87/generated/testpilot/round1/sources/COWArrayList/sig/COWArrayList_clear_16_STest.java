package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class COWArrayList_clear_16_STest {

    @Test
    public void testClear() {
        // Create a fresh COWArrayList and verify its initial state
        COWArrayList<String> list = new COWArrayList<>();
        assertTrue("List should be empty initially", list.isEmpty());
        assertEquals("Initial size should be 0", 0, list.size());

        // Populate the list
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        assertEquals("Size after adds should be 3", 3, list.size());
        assertFalse("List should not be empty after adds", list.isEmpty());

        // Perform the clear operation
        list.clear();

        // Verify that the list is empty after clear
        assertTrue("List should be empty after clear", list.isEmpty());
        assertEquals("Size should be 0 after clear", 0, list.size());

        // The iterator should have no elements
        assertFalse("Iterator should have no next element after clear", list.iterator().hasNext());

        // Re‑clear an already empty list – should be a no‑op and not throw
        list.clear();
        assertTrue("List should remain empty after second clear", list.isEmpty());
        assertEquals("Size should remain 0 after second clear", 0, list.size());

        // Ensure the list can be reused after clear
        list.add("delta");
        assertEquals("Size should be 1 after adding post‑clear", 1, list.size());
        assertEquals("Element should be the one added after clear", "delta", list.get(0));
    }
}
