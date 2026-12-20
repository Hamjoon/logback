package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;

/**
 * Tests for {@link COWArrayList#isEmpty()}.
 */
public class COWArrayList_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty COWArrayList and verify that isEmpty() returns true.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());
        assertTrue("Newly created list should be empty", list.isEmpty());
        assertThat(list.isEmpty(), Matchers.is(true));

        // Add an element and verify that isEmpty() now returns false.
        list.add("element");
        assertFalse("List with one element should not be empty", list.isEmpty());
        assertThat(list.isEmpty(), Matchers.is(false));

        // Remove the element (or clear the list) and verify that it becomes empty again.
        list.clear();
        assertTrue("List after clear should be empty again", list.isEmpty());
        assertThat(list.isEmpty(), Matchers.is(true));
    }
}
