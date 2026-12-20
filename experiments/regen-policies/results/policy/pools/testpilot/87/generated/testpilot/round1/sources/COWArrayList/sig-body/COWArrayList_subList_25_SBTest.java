package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class COWArrayList_subList_25_SBTest {

    @Test
    public void testSubList() {
        // Prepare a COWArrayList with known elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");
        list.add("d");

        // Obtain a sub‑list covering elements 1 (inclusive) to 3 (exclusive)
        List<String> sub = list.subList(1, 3);

        // Verify the sub‑list size and contents
        assertEquals("Sub‑list should contain 2 elements", 2, sub.size());
        assertEquals("First element of sub‑list should be 'b'", "b", sub.get(0));
        assertEquals("Second element of sub‑list should be 'c'", "c", sub.get(1));

        // Mutate the sub‑list and ensure the changes are reflected in the original list
        sub.set(0, "x");               // replace "b" with "x"
        assertEquals("Original list should reflect change at index 1", "x", list.get(1));

        sub.add("y");                  // insert after "c"
        assertEquals("Original list size should increase", 5, list.size());
        assertEquals("New element should be at index 3", "y", list.get(3));
        assertEquals("Sub‑list size should also increase", 3, sub.size());
        assertEquals("Sub‑list last element should be 'y'", "y", sub.get(2));

        // Verify that an illegal range throws the expected exception
        try {
            list.subList(-1, 2);
            fail("Expected IndexOutOfBoundsException for negative fromIndex");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        try {
            list.subList(2, 10);
            fail("Expected IndexOutOfBoundsException for toIndex beyond size");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
