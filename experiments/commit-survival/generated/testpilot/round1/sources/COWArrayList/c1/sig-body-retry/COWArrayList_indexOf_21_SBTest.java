package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import ch.qos.logback.core.util.COWArrayList;

public class COWArrayList_indexOf_21_SBTest {

    @Test
    public void testIndexOf() {
        // COWArrayList does not provide a no‑arg constructor in this version,
        // so we initialise it with an empty backing list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        // Empty list should return -1 for any element
        assertEquals(-1, list.indexOf("any"));

        // Populate the list
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Verify correct indices for existing elements
        assertEquals(0, list.indexOf("alpha"));
        assertEquals(1, list.indexOf("beta"));
        assertEquals(2, list.indexOf("gamma"));

        // Element not present should yield -1
        assertEquals(-1, list.indexOf("delta"));

        // Null handling: not present returns -1
        assertEquals(-1, list.indexOf(null));

        // Add a null element and verify its index
        list.add(null);
        assertEquals(3, list.indexOf(null));

        // Remove an element and ensure indices shift accordingly
        list.remove("beta");
        assertEquals(-1, list.indexOf("beta"));
        assertEquals(1, list.indexOf("gamma")); // gamma moved from index 2 to 1
    }
}
