package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link COWArrayList#retainAll(Collection)}.
 */
public class COWArrayList_retainAll_15_SBTest {

    @Test
    public void testRetainAll() {
        // --------------------------------------------------------------------
        // Setup a list with three elements.
        // --------------------------------------------------------------------
        // COWArrayList does not have a no‑arg constructor; it requires an
        // initial array.  An empty array is sufficient for our test.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("a");
        list.add("b");
        list.add("c");

        // --------------------------------------------------------------------
        // First retainAll – collection contains a subset plus an extra element.
        // Expect the list to be reduced and the method to return true.
        // --------------------------------------------------------------------
        Collection<String> retain = Arrays.asList("b", "c", "d");
        boolean changed = list.retainAll(retain);

        assertTrue("retainAll should report that the list changed", changed);
        assertEquals("List should contain exactly two elements after retainAll", 2, list.size());
        assertThat("Remaining elements must be b and c (order not important)",
                list, Matchers.containsInAnyOrder("b", "c"));

        // --------------------------------------------------------------------
        // Call retainAll again with a collection that already matches the
        // current contents. The method should return false (no modification).
        // --------------------------------------------------------------------
        Collection<String> same = Arrays.asList("b", "c");
        boolean unchanged = list.retainAll(same);

        assertFalse("retainAll should report no change when the collection matches", unchanged);
        assertEquals("List size must stay unchanged", 2, list.size());
        assertThat("Elements must still be b and c",
                list, Matchers.containsInAnyOrder("b", "c"));
    }
}
