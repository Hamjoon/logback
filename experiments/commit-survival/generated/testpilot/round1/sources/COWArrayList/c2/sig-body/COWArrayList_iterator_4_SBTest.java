package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

public class COWArrayList_iterator_4_SBTest {

    @Test
    public void testIterator() {
        // Arrange: create a COWArrayList and populate it with known elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("first");
        list.add("second");
        list.add("third");

        // Act: obtain an iterator from the list
        Iterator<String> iterator = list.iterator();

        // Assert: the iterator should traverse the elements in insertion order
        assertNotNull("Iterator should not be null", iterator);
        assertTrue("Iterator should have a next element (first)", iterator.hasNext());
        assertEquals("first", iterator.next());

        assertTrue("Iterator should have a next element (second)", iterator.hasNext());
        assertEquals("second", iterator.next());

        assertTrue("Iterator should have a next element (third)", iterator.hasNext());
        assertEquals("third", iterator.next());

        // After the last element, hasNext must return false
        assertFalse("Iterator should be exhausted", iterator.hasNext());

        // Verify that calling next() when exhausted throws NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() on an exhausted iterator should throw NoSuchElementException");
        } catch (java.util.NoSuchElementException expected) {
            // expected exception
        }
    }
}
