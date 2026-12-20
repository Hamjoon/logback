package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class COWArrayList_indexOf_21_STest {

    @Test
    public void testIndexOf() {
        // Create an empty COWArrayList
        COWArrayList<String> list = new COWArrayList<>();

        // Empty list should return -1 for any element, including null
        assertEquals(-1, list.indexOf("any"));
        assertEquals(-1, list.indexOf(null));

        // Populate the list with a mix of values and a null
        list.add("alpha");
        list.add(null);
        list.add("beta");
        list.add("alpha"); // duplicate entry

        // Verify indexOf returns the first occurrence for duplicates
        assertEquals(0, list.indexOf("alpha"));
        // Verify indexOf works for a regular element
        assertEquals(2, list.indexOf("beta"));
        // Verify indexOf works for a null element
        assertEquals(1, list.indexOf(null));

        // Element not present should yield -1
        assertEquals(-1, list.indexOf("gamma"));

        // Add a new element and verify its index
        list.add("gamma");
        assertEquals(4, list.indexOf("gamma"));

        // Remove the first occurrence of "alpha" and verify the new index
        list.remove("alpha"); // removes the element at index 0
        assertEquals(2, list.indexOf("alpha")); // now the remaining "alpha" is at index 2
    }
}
