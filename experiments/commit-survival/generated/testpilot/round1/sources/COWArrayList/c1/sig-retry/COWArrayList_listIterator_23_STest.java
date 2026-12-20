package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.ListIterator;

public class COWArrayList_listIterator_23_STest {

    @Test
    public void testListIterator() {
        // Prepare a COWArrayList with three elements.
        // COWArrayList does not provide a zero‑argument constructor, so we
        // initialise it with an empty backing list.
        COWArrayList<String> cowList = new COWArrayList<>(new ArrayList<>());

        cowList.add("a");
        cowList.add("b");
        cowList.add("c");

        // Obtain a list iterator (snapshot iterator)
        ListIterator<String> it = cowList.listIterator();

        // The iterator should see the three original elements
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());

        // After reaching the end, previous() should walk backwards
        assertTrue(it.hasPrevious());
        assertEquals("c", it.previous());
        assertTrue(it.hasPrevious());
        assertEquals("b", it.previous());
        assertTrue(it.hasPrevious());
        assertEquals("a", it.previous());
        assertFalse(it.hasPrevious());

        // The iterator must be immutable – remove, set and add should throw
        try {
            it.remove();
            fail("Expected UnsupportedOperationException on remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.set("x");
            fail("Expected UnsupportedOperationException on set()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.add("x");
            fail("Expected UnsupportedOperationException on add()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify snapshot behaviour: changes to the underlying list after iterator creation
        // are not reflected in the iterator.
        ListIterator<String> it2 = cowList.listIterator(); // new iterator after modification
        cowList.add("d"); // modify underlying list

        // Existing iterator (it) should still think the list has only three elements
        assertFalse(it.hasNext()); // still at end
        try {
            it.next();
            fail("Expected NoSuchElementException after snapshot end");
        } catch (java.util.NoSuchElementException expected) {
            // expected
        }

        // New iterator (it2) should see the new element
        assertTrue(it2.hasNext());
        assertEquals("a", it2.next());
        assertEquals("b", it2.next());
        assertEquals("c", it2.next());
        assertTrue(it2.hasNext());
        assertEquals("d", it2.next());
        assertFalse(it2.hasNext());
    }
}
