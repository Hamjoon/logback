package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link COWArrayList#iterator()}.
 * The iterator should reflect the state of the list at the moment
 * {@code iterator()} is called and must not be affected by subsequent
 * modifications to the {@code COWArrayList}.
 */
public class COWArrayList_iterator_4_SBTest {

    @Test
    public void testIterator() {
        // Arrange: create a COWArrayList and populate it
        // COWArrayList does not provide a zero‑argument constructor, so we
        // initialise it with an empty backing list.
        COWArrayList<String> cowList = new COWArrayList<String>(new ArrayList<String>());
        cowList.add("first");
        cowList.add("second");
        cowList.add("third");

        // Act: obtain an iterator and then modify the list
        Iterator<String> it = cowList.iterator();

        // Add a new element after the iterator has been created
        cowList.add("fourth");
        // Remove an element after the iterator has been created
        cowList.remove("second");
        // Clear the list after the iterator has been created
        cowList.clear();

        // Collect elements returned by the iterator
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // Assert: the iterator should contain only the elements that were present
        // at the time of its creation, in the original order, and must not reflect
        // any later modifications.
        List<String> expected = new ArrayList<>();
        expected.add("first");
        expected.add("second");
        expected.add("third");

        assertEquals("Iterator should return the snapshot of the list at creation time",
                     expected, iterated);

        // Additionally, the iterator should now be exhausted
        assertFalse("Iterator should have no more elements", it.hasNext());
    }
}
