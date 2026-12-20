package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

public class COWArrayList_listIterator_23_STest {

    @Test
    public void testListIterator() {
        // Prepare a COWArrayList with three elements
        COWArrayList<String> cowList = new COWArrayList<>();
        cowList.add("a");
        cowList.add("b");
        cowList.add("c");

        // Obtain a list iterator (snapshot at this point)
        ListIterator<String> it = cowList.listIterator();

        // Forward iteration
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());

        // Backward iteration
        assertTrue(it.hasPrevious());
        assertEquals("c", it.previous());
        assertTrue(it.hasPrevious());
        assertEquals("b", it.previous());
        assertTrue(it.hasPrevious());
        assertEquals("a", it.previous());
        assertFalse(it.hasPrevious());

        // The iterator should be a snapshot: modifications after creation are not visible
        cowList.add("d"); // modify the underlying list
        // iterator still sees only the original three elements
        assertFalse(it.hasNext()); // still at the end of the snapshot
        it = cowList.listIterator(); // new iterator should see the new element
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertEquals("d", it.next());
        assertFalse(it.hasNext());

        // The iterator returned by COWArrayList is read‑only; mutating operations must throw
        try {
            it.remove();
            fail("Expected UnsupportedOperationException from remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.set("x");
            fail("Expected UnsupportedOperationException from set()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.add("y");
            fail("Expected UnsupportedOperationException from add()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
