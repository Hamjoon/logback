// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

// ch.qos.logback.core.util.COWArrayList
// public Iterator<E> iterator()
public class COWArrayList_iterator_4_STest {

    @Test
    public void testIterator() {
        // Create a COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Obtain an iterator snapshot
        Iterator<String> iterator = list.iterator();

        // Modify the list after the iterator has been created
        list.add("d");

        // The iterator must reflect the state of the list at the time of its creation (snapshot semantics)
        assertTrue(iterator.hasNext());
        assertEquals("a", iterator.next());
        assertEquals("b", iterator.next());
        assertEquals("c", iterator.next());
        assertFalse(iterator.hasNext());

        // Calling next() when no elements remain should throw NoSuchElementException
        try {
            iterator.next();
            fail("Expected NoSuchElementException when iterating past the end");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // The iterator returned by COWArrayList does not support remove()
        Iterator<String> iterator2 = list.iterator();
        assertTrue(iterator2.hasNext());
        iterator2.next(); // advance to first element
        try {
            iterator2.remove();
            fail("Expected UnsupportedOperationException from iterator.remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
