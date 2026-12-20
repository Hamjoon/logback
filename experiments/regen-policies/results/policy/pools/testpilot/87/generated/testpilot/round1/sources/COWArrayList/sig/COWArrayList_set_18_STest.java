package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_set_18_STest {

    @Test
    public void testSet() {
        // Prepare a list with known elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Normal set operation: replace element at index 1
        String oldElement = list.set(1, "new");
        assertEquals("b", oldElement);          // set should return the previous element
        assertEquals("new", list.get(1));       // the new element must be stored
        assertEquals(3, list.size());           // size must stay unchanged
        assertEquals("a", list.get(0));         // other elements stay unchanged
        assertEquals("c", list.get(2));

        // Edge case: negative index should throw IndexOutOfBoundsException
        try {
            list.set(-1, "x");
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Edge case: index equal to size (out of range) should throw IndexOutOfBoundsException
        try {
            list.set(3, "x");
            fail("Expected IndexOutOfBoundsException for index equal to size");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
