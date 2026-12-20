package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_set_18_STest {

    @Test
    public void testSet() {
        // Prepare a list with three elements.
        // COWArrayList does not provide a no‑arg constructor, so we use the
        // constructor that accepts an initial capacity.
        COWArrayList<String> list = new COWArrayList<>(3);
        list.add("a");
        list.add("b");
        list.add("c");

        // Replace the element at index 1 and verify the returned old value.
        String old = list.set(1, "newB");
        assertEquals("b", old);
        // Verify the new value is stored and size is unchanged.
        assertEquals("newB", list.get(1));
        assertEquals(3, list.size());

        // Replace the first element with null and verify.
        String oldFirst = list.set(0, null);
        assertEquals("a", oldFirst);
        assertNull(list.get(0));
        assertEquals(3, list.size());

        // Verify that an out‑of‑bounds index throws the correct exception.
        try {
            list.set(5, "outOfBounds");
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Verify that a negative index also throws the correct exception.
        try {
            list.set(-1, "negative");
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
