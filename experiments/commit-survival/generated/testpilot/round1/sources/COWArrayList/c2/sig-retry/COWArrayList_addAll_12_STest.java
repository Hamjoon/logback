package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class COWArrayList_addAll_12_STest {

    @Test
    public void testAddAll() {
        // Create a COWArrayList and add an initial element.
        // The COWArrayList implementation in this version does not provide a no‑arg constructor,
        // so we initialise it with an empty backing collection.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<String>());
        list.add("a");

        // Prepare a collection to add.
        List<String> toAdd = new ArrayList<>(Arrays.asList("b", "c"));

        // Call addAll and verify the return value.
        boolean changed = list.addAll(toAdd);
        assertTrue("addAll should return true when elements are added", changed);

        // Verify that all elements are present and in the expected order.
        assertEquals("List size should be 3 after addAll", 3, list.size());
        assertEquals("First element should be the original one", "a", list.get(0));
        assertEquals("Second element should be the first from the added collection", "b", list.get(1));
        assertEquals("Third element should be the second from the added collection", "c", list.get(2));

        // Modify the original collection after addAll and ensure the list is unaffected
        // (COWArrayList should have copied the elements, not kept a reference).
        toAdd.add("d");
        assertEquals("List size should remain unchanged after external collection modification", 3, list.size());
        assertFalse("List should not contain the newly added element from the source collection", list.contains("d"));

        // Adding an empty collection should return false and leave the list unchanged.
        boolean emptyChanged = list.addAll(Collections.emptyList());
        assertFalse("addAll should return false when the supplied collection is empty", emptyChanged);
        assertEquals("List size should remain unchanged after adding an empty collection", 3, list.size());
    }
}
