package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_lastIndexOf_22_SBTest {

    @Test
    public void testLastIndexOf() {
        // Prepare a list with duplicate elements
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("alpha");
        list.add("beta");
        list.add("alpha"); // duplicate
        list.add("gamma");

        // The last occurrence of "alpha" should be at index 2
        assertEquals(2, list.lastIndexOf("alpha"));

        // The last (and only) occurrence of "beta" should be at index 1
        assertEquals(1, list.lastIndexOf("beta"));

        // An element that is not present should return -1
        assertEquals(-1, list.lastIndexOf("delta"));

        // Remove the first occurrence of "alpha" and verify the new last index
        list.remove("alpha"); // removes element at index 0
        // List now: ["beta", "alpha", "gamma"]
        assertEquals(1, list.lastIndexOf("alpha"));
    }
}
