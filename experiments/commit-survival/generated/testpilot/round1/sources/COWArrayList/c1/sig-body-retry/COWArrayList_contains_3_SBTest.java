package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

public class COWArrayList_contains_3_SBTest {

    @Test
    public void testContains() {
        // COWArrayList does not have a no‑arg constructor; we must supply a backing list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<String>());

        // Populate the list
        list.add("alpha");
        list.add("beta");

        // Positive cases
        assertTrue("List should contain 'alpha'", list.contains("alpha"));
        assertTrue("List should contain 'beta'", list.contains("beta"));

        // Negative case
        assertFalse("List should not contain 'gamma'", list.contains("gamma"));

        // Null handling
        list.add(null);
        assertTrue("List should contain null after it was added", list.contains(null));

        list.remove(null);
        assertFalse("List should not contain null after it was removed", list.contains(null));
    }
}
