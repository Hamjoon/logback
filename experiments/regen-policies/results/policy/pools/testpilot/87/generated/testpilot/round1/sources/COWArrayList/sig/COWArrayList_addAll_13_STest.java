package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class COWArrayList_addAll_13_STest {

    @Test
    public void testAddAll() {
        // Prepare a COWArrayList with initial elements
        COWArrayList<Integer> list = new COWArrayList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Collection to be added
        List<Integer> toAdd = Arrays.asList(10, 20);

        // 1. Normal insertion at index 1
        boolean changed = list.addAll(1, toAdd);
        assertTrue("addAll should return true when the list is modified", changed);
        assertEquals("List size should reflect added elements", 5, list.size());
        assertEquals("List order after insertion is incorrect",
                Arrays.asList(1, 10, 20, 2, 3), list);

        // 2. Adding an empty collection should not modify the list
        boolean unchanged = list.addAll(2, Collections.emptyList());
        assertFalse("addAll should return false when the collection is empty", unchanged);
        assertEquals("List size should remain unchanged after adding empty collection", 5, list.size());

        // 3. Insertion with an out‑of‑bounds index must throw IndexOutOfBoundsException
        try {
            list.addAll(10, toAdd);
            fail("Expected IndexOutOfBoundsException for index out of range");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
