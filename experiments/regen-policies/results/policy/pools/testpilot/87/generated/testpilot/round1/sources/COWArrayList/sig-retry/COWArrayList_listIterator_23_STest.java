package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;
import java.util.NoSuchElementException;

/**
 * Fixed test for {@link COWArrayList#listIterator()}.
 * The original test failed because {@code COWArrayList} does not provide a
 * no‑argument constructor, so the diamond operator could not infer the type
 * parameter.  We now explicitly create the list with an empty backing array.
 */
public class COWArrayList_listIterator_23_STest {

    @Test
    public void testListIterator() {
        // Create a COWArrayList and populate it.
        // COWArrayList does not have a zero‑arg constructor, so we pass an empty array.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("a");
        list.add("b");
        list.add("c");

        // Obtain a list iterator at the start of the list.
        ListIterator<String> it = list.listIterator();

        // Initial state checks.
        assertTrue("Iterator should have next element", it.hasNext());
        assertFalse("Iterator should not have previous element at start", it.hasPrevious());
        assertEquals("nextIndex should be 0 at start", 0, it.nextIndex());
        assertEquals("previousIndex should be -1 at start", -1, it.previousIndex());

        // Iterate forward.
        assertEquals("First element should be 'a'", "a", it.next());
        assertEquals("nextIndex after first next()", 1, it.nextIndex());
        assertEquals("previousIndex after first next()", 0, it.previousIndex());

        assertEquals("Second element should be 'b'", "b", it.next());
        assertEquals("nextIndex after second next()", 2, it.nextIndex());

        // Modify the underlying list after iterator creation.
        // This should not affect the existing iterator (copy‑on‑write).
        list.add("d");

        // Continue iteration; iterator should still see only the original three elements.
        assertEquals("Third element should be 'c'", "c", it.next());
        assertFalse("Iterator should have no further elements", it.hasNext());

        // Verify that iterator does not see the newly added element.
        try {
            it.next();
            fail("Calling next() when no elements remain should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // Test backward iteration.
        assertTrue("Iterator should have previous element after reaching the end", it.hasPrevious());
        assertEquals("previous() should return 'c'", "c", it.previous());
        assertEquals("previous() should now return 'b'", "b", it.previous());
        assertEquals("previous() should now return 'a'", "a", it.previous());
        assertFalse("Iterator should have no previous element at the very start", it.hasPrevious());

        // Verify that remove() is not supported (COWArrayList iterator is immutable).
        try {
            it.remove();
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that set() is not supported.
        try {
            it.set("x");
            fail("set() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that add() is not supported.
        try {
            it.add("y");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
