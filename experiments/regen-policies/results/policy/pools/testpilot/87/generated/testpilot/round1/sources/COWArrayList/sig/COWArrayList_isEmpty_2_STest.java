package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link COWArrayList#isEmpty()}.
 */
public class COWArrayList_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty COWArrayList
        COWArrayList<String> list = new COWArrayList<>();

        // Initially it should be empty
        assertTrue("New list must be empty", list.isEmpty());

        // Add an element and verify it is no longer empty
        list.add("first");
        assertFalse("List with one element must not be empty", list.isEmpty());

        // Remove the element and verify it becomes empty again
        list.remove(0);
        assertTrue("List should be empty after removing the only element", list.isEmpty());
    }
}
