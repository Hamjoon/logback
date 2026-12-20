package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

public class COWArrayList_iterator_4_SBTest {

    @Test
    public void testIterator() {
        // Create a COWArrayList and populate it
        // COWArrayList does not have a zero‑argument constructor, so we provide an empty backing list.
        COWArrayList<String> cow = new COWArrayList<>(new ArrayList<>());

        cow.add("first");
        cow.add("second");

        // Obtain an iterator – this should capture the current state (first, second)
        Iterator<String> iterator = cow.iterator();

        // Modify the list after the iterator has been created
        cow.add("third"); // this should create a new underlying list internally

        // Collect elements returned by the iterator
        List<String> iteratedElements = new ArrayList<>();
        while (iterator.hasNext()) {
            iteratedElements.add(iterator.next());
        }

        // The iterator must reflect the snapshot taken before the modification
        List<String> expected = new ArrayList<>();
        expected.add("first");
        expected.add("second");

        assertEquals(
                "Iterator should return the elements that were present at the time of its creation",
                expected,
                iteratedElements
        );

        // Ensure that the iterator is exhausted
        assertFalse("Iterator should have no more elements", iterator.hasNext());
    }
}
