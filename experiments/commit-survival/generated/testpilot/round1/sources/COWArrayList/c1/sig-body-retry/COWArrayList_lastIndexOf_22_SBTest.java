package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_lastIndexOf_22_SBTest {

    @Test
    public void testLastIndexOf() {
        // Create a COWArrayList and populate it with duplicate elements and nulls
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("alpha");
        list.add("beta");
        list.add("alpha");   // duplicate
        list.add(null);
        list.add("gamma");
        list.add(null);      // duplicate null

        // Verify lastIndexOf for a value that appears twice
        assertEquals("The last index of the duplicate element should be the second occurrence",
                2, list.lastIndexOf("alpha"));

        // Verify lastIndexOf for a value that appears once
        assertEquals("The last index of a single‑occurrence element should be its position",
                1, list.lastIndexOf("beta"));

        // Verify lastIndexOf for a value that does not exist
        assertEquals("The method should return -1 when the element is absent",
                -1, list.lastIndexOf("delta"));

        // Verify lastIndexOf for null values (including duplicate nulls)
        assertEquals("The last index of the last null should be the final null position",
                5, list.lastIndexOf(null));

        // Add another element after the nulls and ensure the index updates correctly
        list.add("beta");
        assertEquals("After adding another 'beta', its last index should be the new position",
                7, list.lastIndexOf("beta"));
    }
}
