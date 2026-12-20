package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link COWArrayList#remove(int)}.
 * The test verifies that:
 * <ul>
 *   <li>The element at the supplied index is removed and returned.</li>
 *   <li>The list size is updated accordingly.</li>
 *   <li>The internal {@code stale} flag is set (i.e. {@code markAsStale()} was invoked).</li>
 *   <li>An {@link IndexOutOfBoundsException} is thrown for an illegal index.</li>
 * </ul>
 */
public class COWArrayList_remove_20_SBTest {

    @Test
    public void testRemove() throws Exception {
        // -----------------------------------------------------------------
        // 1. Normal removal
        // -----------------------------------------------------------------
        // COWArrayList does not provide a zero‑argument constructor in the
        // version used by the tests, so we initialise it with an empty array.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("first");
        list.add("second");
        list.add("third");

        // remove element at index 1 ("second")
        String removed = list.remove(1);
        assertEquals("second", removed);
        assertEquals(2, list.size());
        assertTrue(list.contains("first"));
        assertTrue(list.contains("third"));
        assertFalse(list.contains("second"));

        // verify that the internal stale flag was set by markAsStale()
        Field staleField = COWArrayList.class.getDeclaredField("stale");
        staleField.setAccessible(true);
        boolean stale = (boolean) staleField.get(list);
        assertTrue("COWArrayList should be marked as stale after remove()", stale);

        // -----------------------------------------------------------------
        // 2. Removal with illegal index – should throw IndexOutOfBoundsException
        // -----------------------------------------------------------------
        try {
            list.remove(10);
            fail("Expected IndexOutOfBoundsException for index 10");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            list.remove(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
