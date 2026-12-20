package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;

public class COWArrayList_listIterator_23_SBTest {

    @Test
    public void testListIterator() {
        // create a COWArrayList and populate it
        COWArrayList<String> cow = new COWArrayList<String>();
        cow.add("a");
        cow.add("b");
        cow.add("c");

        // obtain an iterator – it should iterate over the three elements added above
        ListIterator<String> it = cow.listIterator();

        // forward iteration
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertEquals("b", it.next());

        // modify the original list after the iterator has been created
        cow.add("d"); // this should create a new underlying snapshot

        // the iterator must not see the newly added element
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());

        // backward iteration – the iterator should still be able to move backwards
        assertTrue(it.hasPrevious());
        assertEquals("c", it.previous());
        assertEquals("b", it.previous());
        assertEquals("a", it.previous());
        assertFalse(it.hasPrevious());
    }
}
