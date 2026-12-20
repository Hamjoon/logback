package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_get_17_SBTest {

    @Test
    public void testGet() {
        // Create a COWArrayList and populate it.
        // COWArrayList does not provide a no‑arg constructor, so we initialise it
        // with an empty backing array.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);

        list.add("first");
        list.add("second");

        // Verify that get returns the correct elements
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));

        // Verify that an out‑of‑bounds access throws the expected exception
        try {
            list.get(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
