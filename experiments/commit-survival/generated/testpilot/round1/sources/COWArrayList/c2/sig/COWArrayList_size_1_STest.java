package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class COWArrayList_size_1_STest {

    @Test
    public void testSize() {
        // Verify that a newly created list reports size 0
        COWArrayList<String> list = new COWArrayList<>();
        assertThat("Empty list should have size 0", list.size(), is(0));

        // Add a single element and verify size increments to 1
        list.add("first");
        assertThat("List should have size 1 after adding one element", list.size(), is(1));

        // Add multiple elements and verify size reflects the total count
        list.add("second");
        list.add("third");
        assertThat("List should have size 3 after adding three elements", list.size(), is(3));

        // Remove an element and verify size decrements
        list.remove("second");
        assertThat("List should have size 2 after removing one element", list.size(), is(2));

        // Clear the list and verify size returns to 0
        list.clear();
        assertThat("List should have size 0 after clear()", list.size(), is(0));
    }
}
