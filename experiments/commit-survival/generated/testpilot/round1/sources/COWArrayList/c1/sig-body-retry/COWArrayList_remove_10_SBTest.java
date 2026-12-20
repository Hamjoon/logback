package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link COWArrayList#remove(Object)}.
 *
 * <p>The original test failed to compile because:
 * <ul>
 *   <li>The diamond operator could not infer the generic type for {@code COWArrayList}.</li>
 *   <li>The {@code isStale()} method does not exist (or is not public) in the current
 *       Logback version, so we inspect the internal {@code stale} field via reflection.</li>
 * </ul>
 * This version uses explicit generic constructors and a reflective helper to check the
 * stale flag, allowing the test to compile and verify the expected behaviour.
 */
public class COWArrayList_remove_10_SBTest {

    /** Helper that reads the private {@code stale} flag of a {@code COWArrayList}. */
    private static boolean isStale(COWArrayList<?> list) {
        try {
            Field staleField = COWArrayList.class.getDeclaredField("stale");
            staleField.setAccessible(true);
            return staleField.getBoolean(list);
        } catch (NoSuchFieldException e) {
            // If the field name changes in a future version, fail fast.
            throw new AssertionError("COWArrayList does not have a 'stale' field", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access 'stale' field", e);
        }
    }

    @Test
    public void testRemove() {
        // ----- scenario 1: element is present -----
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("a");
        list.add("b");
        list.add("c");

        // initially the list should not be marked as stale
        assertFalse("List should not be stale before any mutation", isStale(list));

        // remove an existing element
        boolean removed = list.remove("b");
        assertTrue("remove(Object) must return true when the element is present", removed);
        assertThat("Removed element must no longer be present", list, Matchers.not(Matchers.hasItem("b")));
        assertEquals("Size must shrink after successful removal", 2, list.size());

        // markAsStale() is called unconditionally, so the list must now be stale
        assertTrue("List must be marked as stale after remove()", isStale(list));

        // ----- scenario 2: element is absent -----
        COWArrayList<String> list2 = new COWArrayList<String>();
        list2.add("x");
        list2.add("y");

        assertFalse("Second list should start non‑stale", isStale(list2));

        // attempt to remove a non‑existing element
        boolean notRemoved = list2.remove("z");
        assertFalse("remove(Object) must return false when the element is absent", notRemoved);
        assertEquals("Size must stay unchanged when removal fails", 2, list2.size());

        // even when removal fails, markAsStale() is still invoked
        assertTrue("List must be marked as stale even when removal fails", isStale(list2));
    }
}
