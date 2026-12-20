package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Fixed test for {@link COWArrayList} iterator behavior.
 * The original test failed because {@code COWArrayList} does not provide a
 * zero‑argument constructor that can be used with the diamond operator.
 * We now instantiate the list using the available constructor that accepts an
 * initial capacity.
 */
public class COWArrayList_iterator_4_STest {

    @Test
    public void testIterator() {
        // Create a COWArrayList with an initial capacity and populate it
        COWArrayList<String> list = new COWArrayList<>(0);
        list.add("first");
        list.add("second");

        // Obtain an iterator
        Iterator<String> iterator = list.iterator();

        // The iterator should report elements correctly
        assertTrue("Iterator should have next element", iterator.hasNext());
        assertEquals("first", iterator.next());

        // Modify the list after the iterator has been created
        list.add("third");

        // The iterator must not see the newly added element (copy‑on‑write semantics)
        assertTrue("Iterator should still have next element", iterator.hasNext());
        assertEquals("second", iterator.next());

        // No more elements should be available from this iterator
        assertFalse("Iterator should be exhausted", iterator.hasNext());

        // next() on an exhausted iterator must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() on exhausted iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // The iterator is unmodifiable; remove() must throw UnsupportedOperationException
        try {
            iterator.remove();
            fail("Calling remove() on iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
