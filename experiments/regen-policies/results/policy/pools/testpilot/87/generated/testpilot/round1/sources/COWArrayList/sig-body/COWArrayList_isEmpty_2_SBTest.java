package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class COWArrayList_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty COWArrayList
        COWArrayList<String> list = new COWArrayList<>();

        // Initially the list should be empty
        assertTrue("Newly created list must be empty", list.isEmpty());

        // Add an element and verify the list is no longer empty
        list.add("element");
        assertFalse("List should not be empty after adding an element", list.isEmpty());

        // Remove the element and verify the list becomes empty again
        list.remove(0);
        assertTrue("List should be empty after removing the only element", list.isEmpty());
    }
}
