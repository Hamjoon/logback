package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

public class COWArrayList_listIterator_24_STest {

    @Test
    public void testListIterator() {
        // Prepare a COWArrayList with known elements
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Obtain a ListIterator starting at index 1 (element "b")
        ListIterator<String> it = list.listIterator(1);

        // Verify iterator state at the start position
        assertTrue("Iterator should have a previous element", it.hasPrevious());
        assertTrue("Iterator should have a next element", it.hasNext());
        assertEquals("Next element should be 'b'", "b", it.next());
        assertEquals("nextIndex should be 2 after moving forward", 2, it.nextIndex());
        assertEquals("previousIndex should be 1 after moving forward", 1, it.previousIndex());

        // Move back and verify state again
        assertEquals("Previous element should be 'b' after moving back", "b", it.previous());
        assertEquals("nextIndex should be 1 after moving back", 1, it.nextIndex());
        assertEquals("previousIndex should be 0 after moving back", 0, it.previousIndex());

        // The iterator returned by COWArrayList is read‑only; all mutating operations must throw
        try {
            it.remove();
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.set("x");
            fail("set() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.add("y");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that illegal index arguments are rejected
        try {
            list.listIterator(-1);
            fail("listIterator(-1) should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            list.listIterator(4); // size is 3, valid indices are 0..3 inclusive for iterator position
            fail("listIterator(4) should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }
}
