package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;
import static org.junit.Assert.assertThrows;

public class COWArrayList_listIterator_23_STest {

    @Test
    public void testListIterator() {
        // Prepare a COWArrayList with three elements
        COWArrayList<String> cow = new COWArrayList<>();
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

        // The iterator still reflects the original snapshot
        assertFalse(it.hasNext());
        assertThrows(java.util.NoSuchElementException.class, it::next);

        // Move forward again to verify the snapshot still contains "c"
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
    }
}
