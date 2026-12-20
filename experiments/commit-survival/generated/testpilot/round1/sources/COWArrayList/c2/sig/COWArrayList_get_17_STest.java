package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_get_17_STest {

    @Test
    public void testGet() {
        // Prepare a COWArrayList with a few elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("first");
        list.add("second");
        list.add("third");

        // Verify that get returns the correct element for valid indices
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
        assertEquals("third", list.get(2));

        // Verify that a negative index throws IndexOutOfBoundsException
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Verify that an index equal to the size throws IndexOutOfBoundsException
        try {
            list.get(3);
            fail("Expected IndexOutOfBoundsException for index equal to size");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Modify the list after the initial reads and ensure get reflects the new state
        list.add("fourth");
        assertEquals("fourth", list.get(3));

        // Ensure previously retrieved elements remain unchanged
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
        assertEquals("third", list.get(2));
    }
}
