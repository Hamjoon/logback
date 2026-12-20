package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

/**
 * Tests for {@link COWArrayList#listIterator(int)}.
 */
public class COWArrayList_listIterator_24_SBTest {

    @Test
    public void testListIterator() {
        // Prepare a COWArrayList with known contents
        COWArrayList<String> cowList = new COWArrayList<String>();
        cowList.add("zero");
        cowList.add("one");
        cowList.add("two");
        cowList.add("three");

        // 1. Verify that a ListIterator starting at index 2 points to the element "two"
        ListIterator<String> it = cowList.listIterator(2);
        assertTrue("Iterator should have a next element", it.hasNext());
        assertEquals("next() should return element at index 2", "two", it.next());
        assertEquals("previous() should return the same element after next()", "two", it.previous());

        // 2. Verify forward traversal from the start
        ListIterator<String> startIt = cowList.listIterator(0);
        assertEquals("first element", "zero", startIt.next());
        assertEquals("second element", "one", startIt.next());
        assertEquals("third element", "two", startIt.next());
        assertEquals("fourth element", "three", startIt.next());
        assertFalse("No more elements after the last", startIt.hasNext());

        // 3. Verify backward traversal from the end
        ListIterator<String> endIt = cowList.listIterator(cowList.size());
        assertTrue("Iterator at end should have previous element", endIt.hasPrevious());
        assertEquals("last element via previous()", "three", endIt.previous());
        assertEquals("second‑last element via previous()", "two", endIt.previous());

        // 4. Verify that modifications through the iterator are not supported
        ListIterator<String> modIt = cowList.listIterator(1); // points before "one"
        modIt.next(); // now at "one"
        try {
            modIt.set("ONE"); // COWArrayList's iterator does not support set()
            fail("Expected UnsupportedOperationException when calling set() on iterator");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
        // ensure the original element is unchanged
        assertEquals("Element should remain unchanged after failed set()", "one", cowList.get(1));

        // 5. Verify that an illegal index throws IndexOutOfBoundsException
        try {
            cowList.listIterator(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            cowList.listIterator(cowList.size() + 1);
            fail("Expected IndexOutOfBoundsException for index greater than size");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }
}
