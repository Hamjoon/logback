package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_get_17_STest {

    @Test
    public void testGet() {
        // Create a COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Verify that get returns the correct elements for valid indices
        assertEquals("alpha", list.get(0));
        assertEquals("beta",  list.get(1));
        assertEquals("gamma", list.get(2));

        // Verify that get throws IndexOutOfBoundsException for a negative index
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Verify that get throws IndexOutOfBoundsException for an index equal to size
        try {
            list.get(3);
            fail("Expected IndexOutOfBoundsException for index equal to size");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Verify that get throws IndexOutOfBoundsException for an index greater than size
        try {
            list.get(100);
            fail("Expected IndexOutOfBoundsException for index greater than size");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
