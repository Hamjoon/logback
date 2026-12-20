package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_contains_3_SBTest {

    @Test
    public void testContains() {
        // Create a fresh COWArrayList and populate it with a few elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("alpha");
        list.add("beta");

        // Positive cases: the list should contain the elements we added
        assertTrue("List should contain 'alpha'", list.contains("alpha"));
        assertTrue("List should contain 'beta'", list.contains("beta"));

        // Negative case: an element that was never added must not be reported as present
        assertFalse("List should not contain 'gamma'", list.contains("gamma"));

        // Null handling: add a null element and verify that contains correctly identifies it
        list.add(null);
        assertTrue("List should contain null after it has been added", list.contains(null));

        // Ensure that a non‑null element that looks like the string \"null\" is not confused with the actual null reference
        assertFalse("List should not contain the string \"null\" when only a null reference was added", list.contains("null"));
    }
}
