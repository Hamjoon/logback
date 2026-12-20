package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_lastIndexOf_22_STest {

    @Test
    public void testLastIndexOf() {
        // Empty list should return -1 for any element
        COWArrayList<String> empty = new COWArrayList<>();
        assertEquals(-1, empty.lastIndexOf("any"));

        // Populate list with duplicates and nulls
        COWArrayList<String> list = new COWArrayList<>();
        list.add("alpha");
        list.add("beta");
        list.add("alpha");   // duplicate
        list.add(null);
        list.add("gamma");
        list.add(null);      // duplicate null

        // Verify last index of existing elements
        assertEquals(2, list.lastIndexOf("alpha")); // last "alpha" at index 2
        assertEquals(1, list.lastIndexOf("beta"));  // only one "beta" at index 1
        assertEquals(4, list.lastIndexOf("gamma")); // only one "gamma" at index 4

        // Verify last index of null
        assertEquals(5, list.lastIndexOf(null));    // last null at index 5

        // Verify element not present returns -1
        assertEquals(-1, list.lastIndexOf("delta"));
    }
}
