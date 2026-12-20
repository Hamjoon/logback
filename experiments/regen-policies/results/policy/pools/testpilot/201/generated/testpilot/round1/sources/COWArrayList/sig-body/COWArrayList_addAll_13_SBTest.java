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
 * Tests for {@link COWArrayList#addAll(int, Collection)}.
 * The test verifies that:
 * <ul>
 *   <li>The method returns {@code true} when the collection is non‑empty and {@code false} when empty.</li>
 *   <li>The elements are inserted at the correct index.</li>
 *   <li>The internal {@code markAsStale()} hook is invoked.</li>
 * </ul>
 */
public class COWArrayList_addAll_13_SBTest {

    /**
     * Subclass of {@link COWArrayList} that records whether {@code markAsStale()}
     * has been called.
     */
    private static class SpyCOWArrayList<E> extends COWArrayList<E> {
        private boolean staleCalled = false;

        @Override
        protected void markAsStale() {
            staleCalled = true;
            super.markAsStale();
        }

        boolean isStaleCalled() {
            return staleCalled;
        }
    }

    @Test
    public void testAddAll() {
        // Arrange: a list with two initial elements.
        SpyCOWArrayList<String> list = new SpyCOWArrayList<>();
        list.add("first");
        list.add("second");

        // Act 1: add a non‑empty collection at index 1.
        Collection<String> toAdd = Arrays.asList("alpha", "beta");
        boolean resultNonEmpty = list.addAll(1, toAdd);

        // Assert 1: method reports a change, elements are in the expected order,
        // and markAsStale() was invoked.
        assertTrue("addAll should return true for a non‑empty collection", resultNonEmpty);
        assertThat("Elements should be inserted at the correct position",
                (List<String>) list,
                Matchers.contains("first", "alpha", "beta", "second"));
        assertTrue("markAsStale should have been called", list.isStaleCalled());

        // Reset the flag to verify the second call.
        list.staleCalled = false;

        // Act 2: add an empty collection at the end of the list.
        Collection<String> empty = Arrays.asList();
        boolean resultEmpty = list.addAll(list.size(), empty);

        // Assert 2: method reports no change, list content stays the same,
        // but markAsStale() is still called (as per implementation).
        assertFalse("addAll should return false for an empty collection", resultEmpty);
        assertThat("List content must remain unchanged after adding an empty collection",
                (List<String>) list,
                Matchers.contains("first", "alpha", "beta", "second"));
        assertTrue("markAsStale should be called even when the collection is empty", list.isStaleCalled());
    }
}
