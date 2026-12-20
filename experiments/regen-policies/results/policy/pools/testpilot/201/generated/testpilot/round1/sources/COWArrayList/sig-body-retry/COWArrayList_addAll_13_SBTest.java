package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link COWArrayList#addAll(int, Collection)}.
 * The test verifies that:
 * <ul>
 *   <li>The method returns {@code true} when the collection is non‑empty and {@code false} when empty.</li>
 *   <li>The elements are inserted at the correct index.</li>
 *   <li>The internal {@code markAsStale()} hook is invoked (detected via the private {@code stale} flag).</li>
 * </ul>
 */
public class COWArrayList_addAll_13_SBTest {

    /** Returns the value of the private {@code stale} field of a {@link COWArrayList}. */
    private static boolean isStale(COWArrayList<?> list) throws Exception {
        Field staleField = COWArrayList.class.getDeclaredField("stale");
        staleField.setAccessible(true);
        return (boolean) staleField.get(list);
    }

    /** Sets the private {@code stale} field of a {@link COWArrayList} to the supplied value. */
    private static void setStale(COWArrayList<?> list, boolean value) throws Exception {
        Field staleField = COWArrayList.class.getDeclaredField("stale");
        staleField.setAccessible(true);
        staleField.set(list, value);
    }

    @Test
    public void testAddAll() throws Exception {
        // Arrange: a list with two initial elements.
        // COWArrayList does not have a no‑arg constructor; it expects an array of the element type.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("first");
        list.add("second");

        // Act 1: add a non‑empty collection at index 1.
        Collection<String> toAdd = Arrays.asList("alpha", "beta");
        boolean resultNonEmpty = list.addAll(1, toAdd);

        // Assert 1: method reports a change, elements are in the expected order,
        // and the internal stale flag was set.
        assertTrue("addAll should return true for a non‑empty collection", resultNonEmpty);
        assertThat("Elements should be inserted at the correct position",
                (List<String>) list,
                Matchers.contains("first", "alpha", "beta", "second"));
        assertTrue("markAsStale should have been called (stale flag true)", isStale(list));

        // Reset the stale flag to verify the second call.
        setStale(list, false);
        assertFalse("Stale flag should be cleared before the second act", isStale(list));

        // Act 2: add an empty collection at the end of the list.
        Collection<String> empty = Arrays.asList();
        boolean resultEmpty = list.addAll(list.size(), empty);

        // Assert 2: method reports no change, list content stays the same,
        // but the stale flag is still set (implementation marks as stale even for empty adds).
        assertFalse("addAll should return false for an empty collection", resultEmpty);
        assertThat("List content must remain unchanged after adding an empty collection",
                (List<String>) list,
                Matchers.contains("first", "alpha", "beta", "second"));
        assertTrue("markAsStale should be called even when the collection is empty (stale flag true)",
                isStale(list));
    }
}
