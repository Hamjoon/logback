package ch.qos.logback.core.util;

import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;

public class COWArrayList_listIterator_23_SBTest {

    @Test
    public void testListIterator() {
        // Create a COWArrayList and populate it with two elements.
        // The COWArrayList implementation in Logback does not provide a no‑arg constructor,
        // so we initialise it with an empty array.
        COWArrayList<String> cow = new COWArrayList<>(new String[0]);
        cow.add("first");
        cow.add("second");

        // Obtain a list iterator – this should reflect the current snapshot.
        ListIterator<String> it = cow.listIterator();

        // Verify iterator state before any traversal.
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        // Modify the list after the iterator has been created.
        // This element must NOT be visible through the existing iterator.
        cow.add("third");

        // Traverse the iterator and ensure it only sees the original two elements.
        assertTrue(it.hasNext());
        assertEquals("first", it.next());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        assertTrue(it.hasNext());
        assertEquals("second", it.next());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        // No more elements should be visible from this iterator.
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        // Verify backward traversal works on the snapshot.
        assertEquals("second", it.previous());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        assertEquals("first", it.previous());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());

        // The iterator must not see the element added after its creation.
        assertFalse(it.hasNext());
    }
}
