package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Tests for {@link COWArrayList#remove(Object)}.
 */
public class COWArrayList_remove_10_SBTest {

    /**
     * Subclass that records whether {@code markAsStale()} was invoked.
     */
    private static class TestCOWArrayList<E> extends COWArrayList<E> {
        boolean staleMarked = false;

        @Override
        protected void markAsStale() {
            staleMarked = true;
            super.markAsStale();
        }
    }

    @Test
    public void testRemove() {
        // Arrange: create a list with two distinct elements.
        TestCOWArrayList<String> list = new TestCOWArrayList<>();
        list.add("first");
        list.add("second");

        // Act: remove the first element.
        boolean removed = list.remove("first");

        // Assert: removal succeeded, size decreased, element is gone,
        // and the internal stale‑marking hook was called.
        assertTrue("remove should return true for an existing element", removed);
        assertEquals("list size should be 1 after removal", 1, list.size());
        assertFalse("list should no longer contain the removed element", list.contains("first"));
        assertTrue("list should still contain the other element", list.contains("second"));
        assertTrue("markAsStale should have been called", list.staleMarked);
    }
}
