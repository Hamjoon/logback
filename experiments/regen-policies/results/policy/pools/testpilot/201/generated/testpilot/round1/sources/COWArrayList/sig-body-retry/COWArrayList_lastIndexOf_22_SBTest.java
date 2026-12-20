package ch.qos.logback.core.util;

import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_lastIndexOf_22_SBTest {

    @Test
    public void testLastIndexOf() {
        // Create a COWArrayList and populate it with duplicate elements and nulls
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());
        list.add("alpha");
        list.add("beta");
        list.add("alpha");   // duplicate
        list.add(null);
        list.add("gamma");
        list.add(null);      // duplicate null

        // Verify that lastIndexOf returns the index of the *last* occurrence
        assertEquals("Last index of \"alpha\" should be 2", 2, list.lastIndexOf("alpha"));
        assertEquals("Last index of \"beta\" should be 1", 1, list.lastIndexOf("beta"));
        assertEquals("Last index of \"gamma\" should be 4", 4, list.lastIndexOf("gamma"));
        assertEquals("Last index of null should be 5", 5, list.lastIndexOf(null));

        // Element not present should yield -1
        assertEquals("Last index of a non‑existent element should be -1", -1, list.lastIndexOf("delta"));
    }
}
