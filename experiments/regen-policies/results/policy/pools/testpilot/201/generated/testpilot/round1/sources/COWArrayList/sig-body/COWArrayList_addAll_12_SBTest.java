package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link COWArrayList#addAll(Collection)}.
 */
public class COWArrayList_addAll_12_SBTest {

    @Test
    public void testAddAll() {
        // create an empty COWArrayList and verify it is not stale initially
        COWArrayList<String> list = new COWArrayList<>();
        assertFalse("List should not be stale before any modification", list.isStale());

        // 1) add a non‑empty collection
        Collection<String> toAdd = Arrays.asList("alpha", "beta");
        boolean result = list.addAll(toAdd);

        // the method must return true because the underlying list changed
        assertTrue("addAll should return true when elements are added", result);
        // the list must now contain the added elements
        assertThat("List should contain the added elements", list, containsInAnyOrder("alpha", "beta"));
        // after a successful addAll the list must be marked as stale
        assertTrue("List should be marked stale after addAll", list.isStale());

        // reset the stale flag for the next part of the test
        // (COWArrayList does not expose a reset, so we create a fresh instance)
        list = new COWArrayList<>();
        assertFalse(list.isStale());

        // 2) add an empty collection
        Collection<String> empty = Arrays.asList();
        boolean emptyResult = list.addAll(empty);

        // underlying list does not change, so addAll must return false
        assertFalse("addAll should return false when the collection is empty", emptyResult);
        // even when nothing is added the list must still be marked as stale
        assertTrue("List should be marked stale even when addAll receives an empty collection", list.isStale());
        // the list must remain empty
        assertEquals("List should still be empty after adding an empty collection", 0, list.size());
    }
}
