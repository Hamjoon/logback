package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Iterator;

public class COWArrayList_add_9_STest {

    @Test
    public void testAdd() {
        // Create an empty COWArrayList
        COWArrayList<String> list = new COWArrayList<>();

        // Verify that add returns true and the element is stored
        assertTrue("add should return true", list.add("first"));
        assertEquals("size should be 1 after one add", 1, list.size());
        assertEquals("element at index 0 should be the one added", "first", list.get(0));

        // Obtain an iterator before a second add (snapshot semantics)
        Iterator<String> snapshot = list.iterator();

        // Add a second element
        assertTrue("second add should also return true", list.add("second"));
        assertEquals("size should be 2 after second add", 2, list.size());
        assertEquals("element at index 1 should be the second one added", "second", list.get(1));

        // The previously obtained iterator must not see the newly added element
        assertTrue("snapshot iterator should have next (the first element)", snapshot.hasNext());
        assertEquals("snapshot iterator first element should be 'first'", "first", snapshot.next());
        assertFalse("snapshot iterator should not see the second element", snapshot.hasNext());

        // A fresh iterator should see both elements
        Iterator<String> fresh = list.iterator();
        assertTrue(fresh.hasNext());
        assertEquals("fresh iterator first element should be 'first'", "first", fresh.next());
        assertTrue(fresh.hasNext());
        assertEquals("fresh iterator second element should be 'second'", "second", fresh.next());
        assertFalse(fresh.hasNext());
    }
}
