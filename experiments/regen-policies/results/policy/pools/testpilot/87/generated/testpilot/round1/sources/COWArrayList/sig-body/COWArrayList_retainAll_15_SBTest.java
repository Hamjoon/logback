package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link COWArrayList#retainAll(Collection)}.
 */
public class COWArrayList_retainAll_15_SBTest {

    /**
     * A COWArrayList that records whether {@code markAsStale()} was invoked.
     */
    private static class TestCOWArrayList<E> extends COWArrayList<E> {
        boolean markAsStaleCalled = false;

        @Override
        protected void markAsStale() {
            super.markAsStale();
            markAsStaleCalled = true;
        }
    }

    @Test
    public void testRetainAll() {
        // --------------------------------------------------------------------
        // Setup a list with three elements.
        // --------------------------------------------------------------------
        TestCOWArrayList<String> list = new TestCOWArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // --------------------------------------------------------------------
        // First retainAll – collection contains a subset plus an extra element.
        // Expect the list to be reduced, the method to return true and
        // markAsStale() to have been called.
        // --------------------------------------------------------------------
        Collection<String> retain = Arrays.asList("b", "c", "d");
        boolean changed = list.retainAll(retain);

        assertTrue("retainAll should report that the list changed", changed);
        assertTrue("markAsStale should have been called", list.markAsStaleCalled);
        assertEquals("List should contain exactly two elements after retainAll", 2, list.size());
        assertThat("Remaining elements must be b and c (order not important)",
                list, Matchers.containsInAnyOrder("b", "c"));

        // --------------------------------------------------------------------
        // Reset the flag and call retainAll again with a collection that
        // already matches the current contents. The method should return
        // false (no modification) but still invoke markAsStale().
        // --------------------------------------------------------------------
        list.markAsStaleCalled = false;
        Collection<String> same = Arrays.asList("b", "c");
        boolean unchanged = list.retainAll(same);

        assertFalse("retainAll should report no change when the collection matches", unchanged);
        assertTrue("markAsStale should still be called even when no change occurs", list.markAsStaleCalled);
        assertEquals("List size must stay unchanged", 2, list.size());
        assertThat("Elements must still be b and c",
                list, Matchers.containsInAnyOrder("b", "c"));
    }
}
