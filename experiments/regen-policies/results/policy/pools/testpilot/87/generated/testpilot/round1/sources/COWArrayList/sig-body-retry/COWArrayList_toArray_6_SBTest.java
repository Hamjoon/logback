package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_toArray_6_SBTest {

    @Test
    public void testToArray() {
        // Create a COWArrayList with a few elements.
        // COWArrayList does not have a zero‑argument constructor in this version,
        // so we initialise it with an empty backing array.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Supply an array that is larger than needed.
        String[] supplied = new String[5];
        String[] result = list.toArray(supplied);

        // The implementation ignores the supplied array and returns its internal copy.
        assertNotSame("Result array should not be the supplied array", supplied, result);

        // Verify that the returned array has the correct size and contents.
        assertEquals("Returned array should have three elements", 3, result.length);
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, result);

        // Because the method returns the internal backing array, changes to the
        // returned array are reflected in the list.
        result[0] = "delta";
        assertEquals("Modification of the returned array should affect the list", "delta", list.get(0));
    }
}
