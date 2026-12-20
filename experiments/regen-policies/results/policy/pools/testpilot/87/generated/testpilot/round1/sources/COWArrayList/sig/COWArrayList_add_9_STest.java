package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link COWArrayList#add(Object)}.
 */
public class COWArrayList_add_9_STest {

    @Test
    public void testAdd() {
        // Arrange: create an empty COWArrayList
        COWArrayList<String> list = new COWArrayList<>();

        // Pre‑condition checks
        assertTrue("List should be empty initially", list.isEmpty());
        assertEquals("Initial size should be 0", 0, list.size());

        // Act: add first element
        boolean addedFirst = list.add("first");

        // Assert: add returns true and list reflects the addition
        assertTrue("add should return true for a successful insertion", addedFirst);
        assertEquals("Size should be 1 after adding one element", 1, list.size());
        assertEquals("Element at index 0 should be the one just added", "first", list.get(0));

        // Act: add second element
        boolean addedSecond = list.add("second");

        // Assert: second addition works as expected
        assertTrue("add should return true for the second insertion", addedSecond);
        assertEquals("Size should be 2 after adding second element", 2, list.size());
        assertEquals("Element at index 0 should remain unchanged", "first", list.get(0));
        assertEquals("Element at index 1 should be the second added element", "second", list.get(1));
    }
}
