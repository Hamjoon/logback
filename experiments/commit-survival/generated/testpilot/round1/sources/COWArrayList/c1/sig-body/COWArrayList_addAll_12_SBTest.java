package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;
import java.util.Arrays;
import java.util.Collections;

/**
 * Tests for {@link COWArrayList#addAll(Collection)}.
 */
public class COWArrayList_addAll_12_SBTest {

    /**
     * A thin subclass that records whether {@code markAsStale()} has been invoked.
     */
    private static class TestCOWArrayList<E> extends COWArrayList<E> {
        private boolean staleCalled = false;

        @Override
        protected void markAsStale() {
            staleCalled = true;
            super.markAsStale(); // keep original behaviour if any
        }

        boolean isStaleCalled() {
            return staleCalled;
        }

        void resetStaleFlag() {
            staleCalled = false;
        }
    }

    @Test
    public void testAddAll() {
        // --------------------------------------------------------------------
        // 1. Adding a non‑empty collection should delegate to the underlying list,
        //    return true, store the elements and invoke markAsStale().
        // --------------------------------------------------------------------
        TestCOWArrayList<String> list = new TestCOWArrayList<>();
        Collection<String> toAdd = Arrays.asList("alpha", "beta");

        boolean result = list.addAll(toAdd);
        assertTrue("addAll should return true when elements are added", result);
        assertThat("list should contain the added elements in order",
                list, Matchers.contains("alpha", "beta"));
        assertTrue("markAsStale must have been called", list.isStaleCalled());

        // --------------------------------------------------------------------
        // 2. Adding an empty collection should still call markAsStale(),
        //    but the underlying list is unchanged and the method returns false.
        // --------------------------------------------------------------------
        list.resetStaleFlag();
        Collection<String> empty = Collections.emptyList();

        boolean emptyResult = list.addAll(empty);
        assertFalse("addAll should return false when the collection is empty", emptyResult);
        assertThat("list content must stay unchanged after adding an empty collection",
                list, Matchers.contains("alpha", "beta"));
        assertTrue("markAsStale must be called even for an empty collection", list.isStaleCalled());
    }
}
