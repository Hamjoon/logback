package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;
import java.util.ArrayList;

public class COWArrayList_listIterator_23_SBTest {

    @Test
    public void testListIterator() {
        // Prepare a COWArrayList with three elements
        // COWArrayList does not provide a zero‑argument constructor in this version,
        // so we explicitly pass an underlying mutable list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<String>());
        list.add("a");
        list.add("b");
        list.add("c");

        // Obtain the list iterator
        ListIterator<String> it = list.listIterator();

        // Verify initial iterator state
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        // Forward iteration checks
        assertEquals("a", it.next());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        assertEquals("b", it.next());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        assertEquals("c", it.next());
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        // Backward iteration checks
        assertEquals("c", it.previous());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        assertEquals("b", it.previous());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        // Modify the underlying list after the iterator was created
        list.add("d");

        // The iterator should reflect the change because it delegates to the underlying list
        assertTrue(it.hasNext());
        assertEquals("d", it.next());
        assertEquals(4, it.nextIndex());
        assertFalse(it.hasNext());
    }
}
