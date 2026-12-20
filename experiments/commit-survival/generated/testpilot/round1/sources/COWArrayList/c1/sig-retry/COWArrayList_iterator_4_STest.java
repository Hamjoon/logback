package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link COWArrayList#iterator()}.
 */
public class COWArrayList_iterator_4_STest {

    @Test
    public void testIterator() {
        // Prepare a COWArrayList with three elements.
        // COWArrayList does not provide a no‑arg constructor, so we supply an
        // empty backing list explicitly.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        list.add("a");
        list.add("b");
        list.add("c");

        // Obtain an iterator – this should capture a snapshot of the current state.
        Iterator<String> snapshotIter = list.iterator();

        // Modify the list after the iterator has been created.
        list.add("d");

        // Collect elements returned by the snapshot iterator.
        List<String> iterated = new ArrayList<>();
        while (snapshotIter.hasNext()) {
            iterated.add(snapshotIter.next());
        }

        // The iterator must reflect the state at the time of its creation,
        // i.e., it should NOT contain the element added later.
        assertEquals("Iterator should have captured three elements", 3, iterated.size());
        assertEquals("First element should be 'a'", "a", iterated.get(0));
        assertEquals("Second element should be 'b'", "b", iterated.get(1));
        assertEquals("Third element should be 'c'", "c", iterated.get(2));

        // Verify that the iterator does not support remove().
        Iterator<String> removeIter = list.iterator();
        assertTrue("Iterator should have at least one element", removeIter.hasNext());
        removeIter.next(); // advance to first element
        try {
            removeIter.remove();
            fail("Expected UnsupportedOperationException when calling remove() on COWArrayList iterator");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour.
        }
    }
}
