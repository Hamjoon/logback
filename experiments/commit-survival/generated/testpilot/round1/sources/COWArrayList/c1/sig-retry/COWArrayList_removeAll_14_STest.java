package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Collection;
import java.util.ArrayList;

public class COWArrayList_removeAll_14_STest {

    @Test
    public void testRemoveAll() {
        // Prepare a COWArrayList with duplicate and distinct elements
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());
        list.add("a");
        list.add("b");
        list.add("c");
        list.add("a"); // duplicate element

        // Remove a collection that contains an element present in the list
        Collection<String> toRemove = Arrays.asList("a", "x"); // "x" is not in the list
        boolean changed = list.removeAll(toRemove);

        // The method should report a change and all occurrences of "a" must be gone
        assertTrue("removeAll should return true when the list is modified", changed);
        assertEquals("List size should be 2 after removing both 'a' elements", 2, list.size());
        assertThat("Remaining elements should be 'b' and 'c' in order",
                list, Matchers.contains("b", "c"));

        // Attempt to remove a collection that does not match any remaining elements
        Collection<String> noMatch = Collections.singleton("z");
        boolean unchanged = list.removeAll(noMatch);

        // The method should report no change and the list must stay the same
        assertFalse("removeAll should return false when no elements are removed", unchanged);
        assertEquals("List size should remain unchanged", 2, list.size());
        assertThat("List content should still be 'b' and 'c'",
                list, Matchers.contains("b", "c"));
    }
}
