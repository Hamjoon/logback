package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;
import java.util.ArrayList;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link COWArrayList#listIterator(int)}.
 */
public class COWArrayList_listIterator_24_STest {

    @Test
    public void testListIterator() {
        // Prepare a COWArrayList with known contents.
        // COWArrayList does not provide a no‑arg constructor, so we initialise it
        // with an empty backing list.
        COWArrayList<String> cowList = new COWArrayList<>(new ArrayList<String>());

        cowList.add("zero");
        cowList.add("one");
        cowList.add("two");
        cowList.add("three");

        // Obtain a ListIterator starting at index 2 (element "two")
        ListIterator<String> it = cowList.listIterator(2);

        // Verify the iterator's initial state
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        // next() should return the element at index 2
        assertEquals("two", it.next());
        // After calling next(), indices shift
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());

        // previous() should now return the element we just visited ("two")
        assertEquals("two", it.previous());
        // Back to the original position
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());

        // previous() again should return the element at index 1 ("one")
        assertEquals("one", it.previous());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());

        // The iterator from COWArrayList is read‑only; any mutating operation must throw
        try {
            it.remove();
            fail("Expected UnsupportedOperationException from remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.set("new");
            fail("Expected UnsupportedOperationException from set()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.add("new");
            fail("Expected UnsupportedOperationException from add()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Finally, ensure that the underlying list has not been altered
        assertThat(cowList, Matchers.contains("zero", "one", "two", "three"));
    }
}
