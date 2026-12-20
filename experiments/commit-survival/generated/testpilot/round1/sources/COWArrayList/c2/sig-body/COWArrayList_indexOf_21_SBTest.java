package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_indexOf_21_SBTest {

    @Test
    public void testIndexOf() {
        // Create a fresh COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<>();
        list.add("alpha");
        list.add("beta");
        list.add(null);
        list.add("gamma");

        // Verify index of existing elements
        assertEquals("Index of first element should be 0", 0, list.indexOf("alpha"));
        assertEquals("Index of second element should be 1", 1, list.indexOf("beta"));
        assertEquals("Index of null element should be 2", 2, list.indexOf(null));
        assertEquals("Index of last element should be 3", 3, list.indexOf("gamma"));

        // Verify index of a non‑present element
        assertEquals("Index of absent element should be -1", -1, list.indexOf("delta"));

        // Modify the list after the initial checks and verify that indexOf reflects the new state
        list.add(1, "epsilon"); // list now: alpha, epsilon, beta, null, gamma
        assertEquals("After insertion, 'epsilon' should be at index 1", 1, list.indexOf("epsilon"));
        assertEquals("After insertion, original 'beta' should shift to index 2", 2, list.indexOf("beta"));
        assertEquals("Null should now be at index 3", 3, list.indexOf(null));

        // Remove an element and verify index updates correctly
        list.remove("alpha"); // list now: epsilon, beta, null, gamma
        assertEquals("After removal, 'epsilon' should be at index 0", 0, list.indexOf("epsilon"));
        assertEquals("After removal, 'beta' should be at index 1", 1, list.indexOf("beta"));
        assertEquals("After removal, null should be at index 2", 2, list.indexOf(null));
        assertEquals("After removal, 'alpha' should no longer be found", -1, list.indexOf("alpha"));
    }
}
