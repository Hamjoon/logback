package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_add_19_SBTest {

    @Test
    public void testAdd() {
        // Create a COWArrayList instance
        COWArrayList<String> list = new COWArrayList<String>();

        // Initially the list is empty
        assertEquals(0, list.size());

        // Add an element at index 0
        list.add(0, "first");
        // Verify the element is correctly inserted
        assertEquals("first", list.get(0));
        assertEquals(1, list.size());

        // Add another element at the beginning (index 0)
        list.add(0, "zero");
        // Verify order after insertion
        assertEquals("zero", list.get(0));
        assertEquals("first", list.get(1));
        assertEquals(2, list.size());

        // Adding at an out‑of‑range index must throw IndexOutOfBoundsException
        try {
            list.add(5, "oops");
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // expected exception
        }
    }
}
