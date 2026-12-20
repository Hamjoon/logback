package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class COWArrayList_get_17_SBTest {

    @Test
    public void testGet() {
        // Create a COWArrayList with an initial capacity and populate it
        COWArrayList<String> list = new COWArrayList<>(10);
        list.add("first");
        list.add("second");
        list.add("third");

        // Verify that get returns the correct elements
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
        assertEquals("third", list.get(2));

        // Also verify using Hamcrest matchers
        assertThat(list.get(0), Matchers.is("first"));
        assertThat(list.get(1), Matchers.is("second"));
        assertThat(list.get(2), Matchers.is("third"));

        // Verify that an out‑of‑bounds index throws the expected exception
        try {
            list.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
