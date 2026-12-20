package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;

public class COWArrayList_listIterator_24_SBTest {

    @Test
    public void testListIterator() {
        // Prepare a COWArrayList with known contents.
        // The COWArrayList constructor requires an array argument, so we start with an empty array.
        COWArrayList<String> cow = new COWArrayList<>(new String[0]);
        cow.add("a");
        cow.add("b");
        cow.add("c");
        cow.add("d");

        // Obtain a list iterator starting at index 2 (element "c")
        ListIterator<String> it = cow.listIterator(2);

        // Verify iterator state before any traversal
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());
        assertTrue(it.hasNext());
        assertTrue(it.hasPrevious());

        // The first call to next() should return "c"
        String next = it.next();
        assertEquals("c", next);
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());

        // Remove the element returned by next() via the iterator.
        // This removal affects the iterator's snapshot but must NOT affect the COWArrayList view.
        it.remove();

        // The COWArrayList should still contain the original four elements.
        assertEquals(4, cow.size());
        assertEquals("c", cow.get(2)); // element at index 2 is still "c"

        // After removal, the iterator should now point between "c" and "d"
        assertTrue(it.hasNext());
        assertEquals("d", it.next());

        // Add a new element via the iterator.
        it.add("x");

        // The COWArrayList must remain unchanged after the iterator's add operation.
        assertEquals(4, cow.size());
        assertFalse(cow.contains("x"));
        // The element order in the COWArrayList should still be a, b, c, d
        assertEquals("a", cow.get(0));
        assertEquals("b", cow.get(1));
        assertEquals("c", cow.get(2));
        assertEquals("d", cow.get(3));

        // Verify that the iterator sees the element that was added.
        // After add, the iterator's previous element should be "x".
        assertTrue(it.hasPrevious());
        assertEquals("x", it.previous());
    }
}
