package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class COWArrayList_iterator_4_STest {

    @Test
    public void testIterator() {
        // Prepare a COWArrayList with three elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Obtain an iterator – it should reflect the current snapshot
        Iterator<String> it = list.iterator();

        // Verify iteration order
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertEquals("b", it.next());

        // Modify the underlying list after the iterator has been created
        list.add("d");

        // The iterator must continue to return the original snapshot (no "d")
        assertTrue(it.hasNext());
        assertEquals("c", it.next());

        // No more elements in the snapshot
        assertFalse(it.hasNext());
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() past the end");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // The iterator of COWArrayList is immutable – remove() must throw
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
