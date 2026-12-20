package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ListIterator;
import java.util.Arrays;
import java.util.List;

public class COWArrayList_listIterator_23_SBTest {

    @Test
    public void testListIterator() {
        // create a COWArrayList and populate it
        COWArrayList<String> cow = new COWArrayList<String>();
        cow.add("a");
        cow.add("b");
        cow.add("c");

        // obtain a list iterator – this should be a snapshot of the current state
        ListIterator<String> it = cow.listIterator();

        // basic forward iteration
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertEquals("b", it.next());

        // remove the element "b" via the iterator – this should affect only the snapshot,
        // not the original COWArrayList
        it.remove();

        // after removal, the iterator should still be able to iterate forward
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());

        // verify that the original COWArrayList is unchanged
        assertThat(cow, Matchers.contains("a", "b", "c"));
        assertEquals(3, cow.size());

        // add a new element to the COWArrayList after the iterator was created
        cow.add("d");

        // the previously obtained iterator must not see the newly added element
        // (it is a snapshot iterator)
        it = cow.listIterator(); // get a fresh iterator to compare behaviour
        // verify that the new iterator sees the new element (size 4)
        assertThat(cow, Matchers.iterableWithSize(4));

        // verify that a new iterator sees the new element
        List<String> expectedWithD = Arrays.asList("a", "b", "c", "d");
        List<String> actual = Arrays.asList(
                it.next(), it.next(), it.next(), it.next()
        );
        assertEquals(expectedWithD, actual);
    }
}
