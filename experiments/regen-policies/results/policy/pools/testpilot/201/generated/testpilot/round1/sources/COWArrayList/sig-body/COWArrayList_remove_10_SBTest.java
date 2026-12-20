package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_remove_10_SBTest {

    @Test
    public void testRemove() {
        // Create a COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Verify initial size
        assertEquals(3, list.size());

        // Remove an existing element
        boolean removedBeta = list.remove("beta");
        assertTrue("remove should return true for an element that exists", removedBeta);
        // The element should no longer be present
        assertFalse("list should not contain the removed element", list.contains("beta"));
        // Size should decrease by one
        assertEquals(2, list.size());

        // Attempt to remove an element that is not present
        boolean removedDelta = list.remove("delta");
        assertFalse("remove should return false for a non‑existent element", removedDelta);
        // List should remain unchanged
        assertEquals(2, list.size());
        assertTrue("list should still contain 'alpha'", list.contains("alpha"));
        assertTrue("list should still contain 'gamma'", list.contains("gamma"));
    }
}
