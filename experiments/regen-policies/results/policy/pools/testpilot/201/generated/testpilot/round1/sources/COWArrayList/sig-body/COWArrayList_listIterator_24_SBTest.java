package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;

public class COWArrayList_listIterator_24_SBTest {

    @Test
    public void testListIterator() {
        // Prepare a COWArrayList with known elements
        COWArrayList<String> cow = new COWArrayList<>();
        cow.add("a");
        cow.add("b");
        cow.add("c");

        // Obtain a ListIterator starting at index 1 (element "b")
        ListIterator<String> it = cow.listIterator(1);

        // The iterator should have a previous element ("a")
        assertTrue(it.hasPrevious());
        assertEquals(0, it.previousIndex());

        // The next element should be "b"
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertEquals(2, it.nextIndex());   // after returning "b", next index is 2
        assertEquals(0, it.previousIndex()); // previous index points to "b"

        // Move back and verify we get "b" again via previous()
        assertTrue(it.hasPrevious());
        assertEquals("b", it.previous());

        // Verify that an out‑of‑range index throws IndexOutOfBoundsException
        try {
            cow.listIterator(4); // size is 3, valid indices are 0..3
            fail("Expected IndexOutOfBoundsException for index 4");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Also verify negative index handling
        try {
            cow.listIterator(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
