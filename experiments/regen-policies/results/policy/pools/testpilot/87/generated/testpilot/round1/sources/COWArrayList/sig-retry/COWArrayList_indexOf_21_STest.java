package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_indexOf_21_STest {

    @Test
    public void testIndexOf() {
        // Create an empty COWArrayList using the constructor that accepts an initial array.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);

        // Empty list should return -1 for any element
        assertEquals(-1, list.indexOf("any"));

        // Populate the list with a mixture of values, including null and duplicates
        list.add("alpha");
        list.add(null);
        list.add("beta");
        list.add("alpha"); // duplicate entry

        // Verify that indexOf returns the first occurrence for normal objects
        assertEquals(0, list.indexOf("alpha"));
        assertEquals(2, list.indexOf("beta"));

        // Verify that indexOf correctly handles null values
        assertEquals(1, list.indexOf(null));

        // Verify that a non‑present element yields -1
        assertEquals(-1, list.indexOf("gamma"));

        // Remove the first occurrence of "alpha" and verify the new index
        list.remove("alpha");
        // After removal the remaining "alpha" should now be at index 2
        assertEquals(2, list.indexOf("alpha"));

        // Add a new element and verify its index
        list.add("gamma");
        assertEquals(3, list.indexOf("gamma"));
    }
}
