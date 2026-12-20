package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_get_17_SBTest {

    @Test
    public void testGet() {
        // Create a fresh COWArrayList and populate it.
        // COWArrayList does not have a zero‑arg constructor, so we initialise it with an empty array.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("first");
        list.add("second");

        // Normal retrieval – should return the elements in order
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));

        // Verify that the internal copy is refreshed after a mutation
        list.add("third");               // mutate after previous gets
        assertEquals("third", list.get(2)); // should see the newly added element

        // Boundary checks – negative index
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        // Boundary checks – index equal to size
        try {
            list.get(list.size()); // out of range
            fail("Expected IndexOutOfBoundsException for index equal to size");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }
}
