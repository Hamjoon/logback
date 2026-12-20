package ch.qos.logback.core.util;

import org.junit.Test;

import java.util.ListIterator;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class COWArrayList_listIterator_23_STest {

    @Test
    public void testListIterator() {
        // Prepare a COWArrayList with three elements.
        // COWArrayList does not have a no‑arg constructor, so we use the
        // constructor that accepts an initial capacity.
        COWArrayList<String> cow = new COWArrayList<>(0);
        cow.add("a");
        cow.add("b");
        cow.add("c");

        // Obtain a list iterator (snapshot iterator)
        ListIterator<String> it = cow.listIterator();

        // Initial cursor state
        assertFalse(it.hasPrevious());
        assertTrue(it.hasNext());
        assertEquals(-1, it.previousIndex());
        assertEquals(0, it.nextIndex());

        // Forward iteration
        assertEquals("a", it.next());
        assertEquals(0, it.previousIndex());
        assertEquals(1, it.nextIndex());

        assertEquals("b", it.next());
        assertEquals(1, it.previousIndex());
        assertEquals(2, it.nextIndex());

        assertEquals("c", it.next());
        assertEquals(2, it.previousIndex());
        assertEquals(3, it.nextIndex());
        assertFalse(it.hasNext());

        // The iterator is read‑only – remove() must throw
        assertThrows(UnsupportedOperationException.class, it::remove);

        // Backward iteration
        assertTrue(it.hasPrevious());
        assertEquals("c", it.previous());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        // Modify the underlying list after the iterator was created
        cow.add("d"); // snapshot should NOT see this element
        assertEquals(4, cow.size());

        // The iterator still reflects the original snapshot (it should still see "c")
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());

        // No more elements – next() must throw NoSuchElementException
        assertThrows(NoSuchElementException.class, it::next);
    }
}
