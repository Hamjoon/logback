package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_contains_3_SBTest {

    @Test
    public void testContains() {
        // Create a fresh COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<>();
        list.add("alpha");
        list.add("beta");

        // Positive case: element that was added must be reported as present
        assertTrue("List should contain 'alpha'", list.contains("alpha"));
        assertTrue("List should contain 'beta'", list.contains("beta"));

        // Negative case: element that was never added must be reported as absent
        assertFalse("List should not contain 'gamma'", list.contains("gamma"));

        // Null handling: after adding a null element, contains(null) must return true
        list.add(null);
        assertTrue("List should contain null after it was added", list.contains(null));

        // After removing the null element, contains(null) must return false again
        list.remove(null);
        assertFalse("List should not contain null after it was removed", list.contains(null));
    }
}
