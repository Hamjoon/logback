package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class COWArrayList_removeAll_14_STest {

    @Test
    public void testRemoveAll() {
        // Prepare a COWArrayList with duplicate and distinct elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");
        list.add("a"); // duplicate

        // 1. Remove a collection that contains some present elements and some absent ones
        Collection<String> toRemove = Arrays.asList("a", "x");
        boolean changed = list.removeAll(toRemove);
        assertTrue("removeAll should report a change when elements are removed", changed);
        assertEquals("List size should reflect removed elements", 2, list.size());
        assertFalse("All occurrences of 'a' should be removed", list.contains("a"));
        assertTrue("Element 'b' should remain", list.contains("b"));
        assertTrue("Element 'c' should remain", list.contains("c"));

        // 2. Attempt to remove a collection that matches no elements
        Collection<String> noMatch = Collections.singleton("z");
        boolean changedNoMatch = list.removeAll(noMatch);
        assertFalse("removeAll should report no change when nothing matches", changedNoMatch);
        assertEquals("List size should stay unchanged when nothing is removed", 2, list.size());

        // 3. Remove with an empty collection
        boolean changedEmpty = list.removeAll(Collections.emptyList());
        assertFalse("removeAll should report no change when given an empty collection", changedEmpty);
        assertEquals("List size should stay unchanged after removing empty collection", 2, list.size());
    }
}
