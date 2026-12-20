package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link COWArrayList#remove(Object)}.
 */
public class COWArrayList_remove_10_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create a list with two distinct elements.
        // COWArrayList does not provide a no‑arg constructor; it expects an
        // initial array.  Passing an empty array creates an empty list.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("first");
        list.add("second");

        // Act: remove the first element.
        boolean removed = list.remove("first");

        // Assert: removal succeeded, size decreased, element is gone,
        // and the remaining element is still present.
        assertTrue("remove should return true for an existing element", removed);
        assertEquals("list size should be 1 after removal", 1, list.size());
        assertFalse("list should no longer contain the removed element", list.contains("first"));
        assertTrue("list should still contain the other element", list.contains("second"));
    }
}
