package ch.qos.logback.core.util;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class COWArrayList_remove_10_SBTest {

    @Test
    public void testRemove() throws Exception {
        // create a list with two elements (COWArrayList has no zero‑arg constructor,
        // so we initialise it with an empty array)
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("first");
        list.add("second");

        // obtain the private 'stale' flag via reflection
        Field staleField = COWArrayList.class.getDeclaredField("stale");
        staleField.setAccessible(true);

        // initially the list must not be stale
        assertFalse((Boolean) staleField.get(list));

        // ---- remove an element that is present ----
        boolean removed = list.remove("first");
        assertTrue("remove should return true for an existing element", removed);
        assertFalse("list should no longer contain the removed element", list.contains("first"));
        // after a successful removal the list must be marked as stale
        assertTrue("list should be marked as stale after removal", (Boolean) staleField.get(list));

        // reset the stale flag for the next scenario
        staleField.set(list, false);
        assertFalse((Boolean) staleField.get(list));

        // ---- attempt to remove an element that is absent ----
        boolean notRemoved = list.remove("non‑existent");
        assertFalse("remove should return false when the element is not present", notRemoved);
        // even when removal fails the list must still be marked as stale
        assertTrue("list should be marked as stale even when removal fails", (Boolean) staleField.get(list));
    }
}
