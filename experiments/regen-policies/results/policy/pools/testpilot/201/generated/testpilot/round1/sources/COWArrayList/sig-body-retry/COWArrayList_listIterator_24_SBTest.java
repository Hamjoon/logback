package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;

public class COWArrayList_listIterator_24_SBTest {

    @Test
    public void testListIterator() {
        // Prepare a COWArrayList with known elements
        COWArrayList<String> cow = new COWArrayList<String>();
        cow.add("a");
        cow.add("b");
        cow.add("c");

        // Obtain a ListIterator starting at index 1 (element "b")
        ListIterator<String> it = cow.listIterator(1);

        // The iterator should have a previous element ("a")
        assertTrue(it.hasPrevious());
        assertEquals(0, it.previousIndex());   // index of "a"

        // The next element should be "b"
        assertTrue(it.hasNext());
        assertEquals("b", it.next());

        // After returning "b", the cursor is positioned after index 1
        assertEquals(2, it.nextIndex());       // next element would be at index 2 ("c")
        assertEquals(1, it.previousIndex());   // previous element is at index 1 ("b")

        // Move back and verify we get "b" again via previous()
        assertTrue(it.hasPrevious());
        assertEquals("b", it.previous());

        // After moving back, cursor is positioned before index 1 again
        assertEquals(1, it.nextIndex());       // next element would be "b"
        assertEquals(0, it.previousIndex());   // previous element is "a"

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
