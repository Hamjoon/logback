package ch.qos.logback.core.util;

import org.junit.Test;
import java.util.ArrayList;
import static org.junit.Assert.*;

public class COWArrayList_set_18_STest {

    @Test
    public void testSet() {
        // Prepare a COWArrayList with known contents.
        // COWArrayList does not provide a no‑arg constructor, so we supply an
        // underlying mutable list (ArrayList) to its constructor.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Verify initial state
        assertEquals(3, list.size());
        assertEquals("beta", list.get(1));

        // Perform the set operation and capture the returned element
        String previous = list.set(1, "delta");

        // The set method should return the element that was replaced
        assertEquals("beta", previous);

        // The list should now contain the new element at the same index
        assertEquals("delta", list.get(1));

        // Size must remain unchanged after a set operation
        assertEquals(3, list.size());

        // Verify that other elements are untouched
        assertEquals("alpha", list.get(0));
        assertEquals("gamma", list.get(2));

        // Attempt to set an element at an invalid index and expect an exception
        try {
            list.set(5, "outOfBounds");
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            list.set(-1, "negativeIndex");
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
