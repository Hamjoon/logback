package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Fixed test for {@link COWArrayList} iterator behavior.
 *
 * The original test failed to compile because {@code COWArrayList} does not
 * provide a zero‑argument constructor that can be used with the diamond
 * operator.  The class requires an initial backing array (or collection) to be
 * supplied.  This version creates the list with an empty array, which is the
 * canonical way to obtain an empty mutable {@code COWArrayList}.
 */
public class COWArrayList_iterator_4_STest {

    @Test
    public void testIterator() {
        // Prepare a COWArrayList with three elements.
        // COWArrayList does not have a no‑arg constructor, so we initialise it
        // with an empty array.
        COWArrayList<String> list = new COWArrayList<String>(new String[0]);
        list.add("a");
        list.add("b");
        list.add("c");

        // Obtain an iterator – it should reflect the current snapshot.
        Iterator<String> it = list.iterator();

        // Verify iteration order.
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertEquals("b", it.next());

        // Modify the underlying list after the iterator has been created.
        list.add("d");

        // The iterator must continue to return the original snapshot (no "d").
        assertTrue(it.hasNext());
        assertEquals("c", it.next());

        // No more elements in the snapshot.
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() past the end");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // The iterator of COWArrayList is immutable – remove() must throw.
        Iterator<String> it2 = list.iterator();
        assertTrue(it2.hasNext());
        it2.next(); // advance once
        try {
            it2.remove();
            fail("Expected UnsupportedOperationException from iterator.remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
