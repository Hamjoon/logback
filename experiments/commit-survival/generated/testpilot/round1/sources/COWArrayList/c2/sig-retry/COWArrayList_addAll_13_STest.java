package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class COWArrayList_addAll_13_STest {

    @Test
    public void testAddAll() {
        // 1. Normal insertion at a middle index
        // COWArrayList does not have a zero‑argument constructor in this version,
        // so we initialise it with an empty backing list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        list.add("a");
        list.add("b");
        list.add("c"); // list = [a, b, c]

        Collection<String> toAdd = Arrays.asList("x", "y");
        boolean changed = list.addAll(1, toAdd); // expected list = [a, x, y, b, c]

        assertTrue("addAll should report a change when collection is non‑empty", changed);
        assertEquals("Size after insertion should be original size + collection size", 5, list.size());
        assertEquals("Element at index 0 should remain unchanged", "a", list.get(0));
        assertEquals("Element at index 1 should be first of added collection", "x", list.get(1));
        assertEquals("Element at index 2 should be second of added collection", "y", list.get(2));
        assertEquals("Element at index 3 should be the original element that followed the insertion point", "b", list.get(3));
        assertEquals("Element at index 4 should be the last original element", "c", list.get(4));

        // 2. Adding an empty collection should not modify the list and return false
        boolean emptyChanged = list.addAll(2, Collections.emptyList());
        assertFalse("addAll should return false when the supplied collection is empty", emptyChanged);
        assertEquals("Size must stay unchanged after adding an empty collection", 5, list.size());

        // 3. Index out of bounds should throw IndexOutOfBoundsException
        try {
            list.addAll(10, Arrays.asList("z"));
            fail("addAll should throw IndexOutOfBoundsException for an index greater than size");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            list.addAll(-1, Arrays.asList("z"));
            fail("addAll should throw IndexOutOfBoundsException for a negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
