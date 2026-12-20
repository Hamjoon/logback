package ch.qos.logback.core.util;

import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;

public class COWArrayList_listIterator_24_SBTest {

    @Test
    public void testListIterator() {
        // Prepare a COWArrayList with three elements
        // COWArrayList does not provide a zero‑argument constructor in this version,
        // so we create it with an empty array.
        COWArrayList<String> list = new COWArrayList<String>(new String[0]);
        list.add("a");
        list.add("b");
        list.add("c");

        // Obtain a ListIterator starting at index 1
        ListIterator<String> it = list.listIterator(1);
        // The iterator should point to element "b"
        assertTrue(it.hasNext());
        assertEquals("b", it.next());

        // Moving backwards should give the previous element "a"
        assertTrue(it.hasPrevious());
        assertEquals("a", it.previous());

        // Verify that illegal indexes throw IndexOutOfBoundsException
        try {
            list.listIterator(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            list.listIterator(4); // size is 3, so index 4 is out of bounds
            fail("Expected IndexOutOfBoundsException for index greater than size");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // Test mutating operations through the iterator
        it = list.listIterator(2); // iterator positioned before element "c"
        it.add("x");               // insert "x" at position 2
        assertEquals(4, list.size());
        assertEquals("x", list.get(2));

        // Move back to the newly added element and replace it
        it.previous();            // now points to "x"
        it.set("y");               // replace "x" with "y"
        assertEquals("y", list.get(2));

        // Ensure the rest of the list remains unchanged
        assertEquals("a", list.get(0));
        assertEquals("b", list.get(1));
        assertEquals("c", list.get(3));
    }
}
