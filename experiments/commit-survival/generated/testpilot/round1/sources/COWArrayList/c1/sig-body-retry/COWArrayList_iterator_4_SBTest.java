package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class COWArrayList_iterator_4_SBTest {

    @Test
    public void testIterator() {
        // Arrange: create a COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("first");
        list.add("second");
        list.add("third");

        // Act: obtain an iterator
        Iterator<String> it = list.iterator();

        // Assert: iterator should traverse elements in insertion order
        assertTrue("Iterator should have a first element", it.hasNext());
        assertEquals("first", it.next());

        assertTrue("Iterator should have a second element", it.hasNext());
        assertEquals("second", it.next());

        assertTrue("Iterator should have a third element", it.hasNext());
        assertEquals("third", it.next());

        // After the last element, hasNext must be false
        assertFalse("Iterator should be exhausted", it.hasNext());

        // Calling next() when exhausted must throw NoSuchElementException
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() on exhausted iterator");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
