package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class COWArrayList_addAll_13_STest {

    @Test
    public void testAddAll() {
        // Prepare a list with initial elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Collection to insert
        List<String> toInsert = Arrays.asList("x", "y");

        // Insert at index 1
        boolean changed = list.addAll(1, toInsert);
        assertTrue("addAll should report a change when elements are added", changed);
        assertEquals("List size should reflect added elements", 5, list.size());
        assertEquals("a", list.get(0));
        assertEquals("x", list.get(1));
        assertEquals("y", list.get(2));
        assertEquals("b", list.get(3));
        assertEquals("c", list.get(4));

        // Adding an empty collection must not modify the list and must return false
        Collection<String> empty = Collections.emptyList();
        boolean unchanged = list.addAll(2, empty);
        assertFalse("addAll should return false when the collection is empty", unchanged);
        assertEquals("List size must remain unchanged after adding empty collection", 5, list.size());

        // Adding at an illegal index must throw IndexOutOfBoundsException
        try {
            list.addAll(10, toInsert);
            fail("Expected IndexOutOfBoundsException for index out of range");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
