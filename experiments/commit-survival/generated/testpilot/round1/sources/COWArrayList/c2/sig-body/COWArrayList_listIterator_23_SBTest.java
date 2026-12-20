package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;

public class COWArrayList_listIterator_23_SBTest {

    @Test
    public void testListIterator() {
        // Create a COWArrayList and populate it with two elements
        COWArrayList<String> cow = new COWArrayList<>();
        cow.add("first");
        cow.add("second");

        // Obtain a list iterator – this should reflect the current snapshot
        ListIterator<String> it = cow.listIterator();

        // Verify iterator state before any traversal
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        // Modify the list after the iterator has been created
        cow.add("third"); // this element must NOT be visible through the existing iterator

        // Traverse the iterator and ensure it only sees the original two elements
        assertTrue(it.hasNext());
        assertEquals("first", it.next());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        assertTrue(it.hasNext());
        assertEquals("second", it.next());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        // No more elements should be visible from this iterator
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        // Verify backward traversal works on the snapshot
        assertEquals("second", it.previous());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        assertEquals("first", it.previous());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());

        // The iterator must not see the element added after its creation
        assertFalse(it.hasNext());
    }
}
