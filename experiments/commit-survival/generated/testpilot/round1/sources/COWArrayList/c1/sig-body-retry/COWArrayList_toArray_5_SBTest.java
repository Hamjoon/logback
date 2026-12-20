package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_toArray_5_SBTest {

    @Test
    public void testToArray() {
        // Create an empty COWArrayList and verify that toArray returns an empty array
        // The COWArrayList implementation in this version does not provide a no‑arg constructor,
        // so we initialise it with an empty backing array.
        COWArrayList<String> list = new COWArrayList<String>(new String[0]);
        Object[] emptyArray = list.toArray();
        assertEquals("Empty list should produce an empty array", 0, emptyArray.length);

        // Populate the list
        list.add("a");
        list.add("b");
        list.add("c");

        // Verify that toArray returns the correct snapshot of the list
        Object[] snapshot = list.toArray();
        assertArrayEquals("Snapshot should contain the added elements in order",
                new Object[] { "a", "b", "c" }, snapshot);

        // Mutate the returned array and ensure it does NOT affect the original list
        snapshot[0] = "z";
        assertEquals("List should remain unchanged after external array mutation", "a", list.get(0));

        // Call toArray again and verify it still reflects the original list contents
        Object[] snapshot2 = list.toArray();
        assertArrayEquals("Subsequent toArray call should return the original list contents",
                new Object[] { "a", "b", "c" }, snapshot2);

        // Add another element to the list and verify that toArray reflects the new state
        list.add("d");
        Object[] snapshot3 = list.toArray();
        assertArrayEquals("toArray should reflect the list after additional modifications",
                new Object[] { "a", "b", "c", "d" }, snapshot3);
    }
}
