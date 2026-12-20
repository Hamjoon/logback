package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class COWArrayList_listIterator_24_STest {

    @Test
    public void testListIterator() {
        // Prepare a COWArrayList with three elements
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Obtain a ListIterator starting at index 1 (pointing to element "b")
        ListIterator<String> it = list.listIterator(1);

        // Verify iterator state before any traversal
        assertThat(it.nextIndex(), is(1));
        assertThat(it.previousIndex(), is(0));
        assertTrue(it.hasNext());
        assertTrue(it.hasPrevious());

        // next() should return the element at index 1 ("b")
        assertThat(it.next(), is("b"));
        // After moving forward, nextIndex should be 2 and previousIndex 1
        assertThat(it.nextIndex(), is(2));
        assertThat(it.previousIndex(), is(1));
        // The iterator should still have a next element ("c")
        assertTrue(it.hasNext());
        assertThat(it.next(), is("c"));
        // Now we are at the end of the list
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
        assertThat(it.previous(), is("c"));
        // Move back to "b"
        assertThat(it.previous(), is("b"));
        // The iterator is now positioned before index 1 again
        assertThat(it.nextIndex(), is(1));
        assertThat(it.previousIndex(), is(0));

        // Verify that the iterator sees the snapshot (size 3) even after the list is modified
        list.add("d"); // modify the underlying list

        // The original iterator still works on its snapshot (size 3)
        assertTrue(it.hasNext());               // should still see "b"
        assertThat(it.next(), is("b"));
        assertTrue(it.hasNext());               // should still see "c"
        assertThat(it.next(), is("c"));
        assertFalse(it.hasNext());              // end of snapshot

        // Obtain a fresh iterator to see the current state of the list (including "d")
        ListIterator<String> snapshotIt = list.listIterator(0);
        assertThat(snapshotIt.next(), is("a"));
        assertThat(snapshotIt.next(), is("b"));
        assertThat(snapshotIt.next(), is("c"));
        assertThat(snapshotIt.next(), is("d"));
        assertFalse(snapshotIt.hasNext());

        // Verify that illegal index arguments throw IndexOutOfBoundsException
        try {
            list.listIterator(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            list.listIterator(list.size() + 1);
            fail("Expected IndexOutOfBoundsException for index greater than size");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // Verify that mutating operations on the iterator are unsupported
        ListIterator<String> modIt = list.listIterator(0);
        try {
            modIt.remove();
            fail("Expected UnsupportedOperationException on remove()");
        } catch (UnsupportedOperationException ignored) {
        }
        try {
            modIt.set("x");
            fail("Expected UnsupportedOperationException on set()");
        } catch (UnsupportedOperationException ignored) {
        }
        try {
            modIt.add("y");
            fail("Expected UnsupportedOperationException on add()");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
