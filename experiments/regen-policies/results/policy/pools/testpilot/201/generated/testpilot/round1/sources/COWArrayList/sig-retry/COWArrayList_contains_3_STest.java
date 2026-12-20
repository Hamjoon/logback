package ch.qos.logback.core.util;

import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_contains_3_STest {

    @Test
    public void testContains() {
        // Create a fresh COWArrayList and populate it.
        // COWArrayList does not provide a zero‑argument constructor, so we
        // initialise it with an empty backing collection.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        list.add("alpha");
        list.add("beta");

        // Positive case: element that was added should be reported as contained
        assertTrue("List should contain 'alpha'", list.contains("alpha"));
        assertTrue("List should contain 'beta'", list.contains("beta"));

        // Negative case: element that was never added should not be reported as contained
        assertFalse("List should not contain 'gamma'", list.contains("gamma"));

        // Null handling: add a null element and verify that contains correctly identifies it
        list.add(null);
        assertTrue("List should contain null after it was added", list.contains(null));

        // Remove the null element and verify that contains no longer reports it
        list.remove(null);
        assertFalse("List should not contain null after it was removed", list.contains(null));

        // Ensure that contains still works after modifications
        assertTrue("List should still contain 'alpha' after modifications", list.contains("alpha"));
        assertTrue("List should still contain 'beta' after modifications", list.contains("beta"));
    }
}
