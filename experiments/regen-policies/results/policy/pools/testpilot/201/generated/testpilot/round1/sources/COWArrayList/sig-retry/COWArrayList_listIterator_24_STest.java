package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

/**
 * Fixed test for {@link COWArrayList#listIterator(int)}.
 * The original test failed because {@code COWArrayList} does not provide a
 * zero‑argument constructor; it requires an initial array.  We therefore create
 * the list with an empty array and then add the test elements.
 */
public class COWArrayList_listIterator_24_STest {

    @Test
    public void testListIterator() {
        // create a COWArrayList with three elements
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("a");
        list.add("b");
        list.add("c");

        // obtain a list iterator starting at index 1 (pointing to "b")
        ListIterator<String> it = list.listIterator(1);

        // basic index checks
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        // forward traversal
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        // backward traversal – should return the same element we just visited
        assertTrue(it.hasPrevious());
        assertEquals("b", it.previous());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        // the iterator must be immutable – remove, set and add should throw
        try {
            it.remove();
            fail("Expected UnsupportedOperationException on remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        try {
            it.set("x");
            fail("Expected UnsupportedOperationException on set()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        try {
            it.add("x");
            fail("Expected UnsupportedOperationException on add()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // modify the underlying list after the iterator has been created
        list.add("d"); // list now contains a,b,c,d

        // the iterator should still reflect the snapshot taken at creation (size 3)
        // continue iteration from the current position (index 1)
        assertEquals("b", it.next()); // element at index 1
        assertEquals("c", it.next()); // element at index 2
        assertFalse(it.hasNext());    // no more elements in the snapshot

        // ensure the newly added element "d" is not visible through the iterator
        try {
            it.next();
            fail("Expected NoSuchElementException after snapshot end");
        } catch (java.util.NoSuchElementException expected) {
            // expected
        }
    }
}
