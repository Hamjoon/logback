package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Collection;
import java.util.Arrays;
import java.util.Collections;

/**
 * Tests for {@link COWArrayList#removeAll(Collection)}.
 */
public class COWArrayList_removeAll_14_STest {

    @Test
    public void testRemoveAll() {
        // Prepare a list with duplicate and distinct elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");
        list.add("a"); // duplicate "a"

        // 1. Remove a collection that matches some elements (including duplicates)
        Collection<String> toRemove = Arrays.asList("a", "c");
        boolean changed = list.removeAll(toRemove);
        assertTrue("removeAll should return true when elements are removed", changed);
        // After removal only "b" should remain
        assertEquals("List should contain exactly one element after removal", 1, list.size());
        assertEquals("Remaining element should be 'b'", "b", list.get(0));

        // 2. Attempt to remove a collection that matches no elements
        Collection<String> noMatch = Collections.singleton("x");
        boolean unchanged = list.removeAll(noMatch);
        assertFalse("removeAll should return false when no elements are removed", unchanged);
        // List must stay unchanged
        assertEquals("List size should stay the same when nothing is removed", 1, list.size());
        assertEquals("Element should still be 'b'", "b", list.get(0));

        // 3. Remove the last remaining element
        boolean removedLast = list.removeAll(Collections.singleton("b"));
        assertTrue("removeAll should return true when the last element is removed", removedLast);
        assertTrue("List should be empty after removing its last element", list.isEmpty());
    }
}
