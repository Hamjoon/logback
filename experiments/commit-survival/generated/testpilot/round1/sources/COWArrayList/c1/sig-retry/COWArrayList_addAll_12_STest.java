package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Test for {@link COWArrayList#addAll(java.util.Collection)}.
 */
public class COWArrayList_addAll_12_STest {

    @Test
    public void testAddAll() {
        // Prepare a COWArrayList with an initial element
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("first");

        // Add a non‑empty collection
        List<String> toAdd = Arrays.asList("second", "third");
        boolean changed = list.addAll(toAdd);
        assertTrue("addAll should return true when the collection is non‑empty", changed);
        assertEquals("Size should reflect the added elements", 3, list.size());
        assertThat("List contents must be in insertion order", list,
                Matchers.contains("first", "second", "third"));

        // Add an empty collection – should not modify the list and return false
        boolean unchanged = list.addAll(Collections.emptyList());
        assertFalse("addAll should return false when the collection is empty", unchanged);
        assertEquals("Size must remain unchanged after adding an empty collection", 3, list.size());

        // Adding a null collection must throw NullPointerException
        try {
            list.addAll(null);
            fail("addAll should throw NullPointerException when the argument is null");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
