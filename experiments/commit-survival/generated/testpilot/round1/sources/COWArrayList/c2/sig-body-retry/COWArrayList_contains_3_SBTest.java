package ch.qos.logback.core.util;

import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_contains_3_SBTest {

    @Test
    public void testContains() {
        // Create a fresh COWArrayList and populate it.
        // COWArrayList does not provide a no‑arg constructor, so we pass an empty backing list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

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

        // Ensure that contains still works correctly after a modification (copy‑on‑write semantics)
        list.add("delta");
        assertTrue("List should contain newly added element 'delta'", list.contains("delta"));
        assertFalse("List should still not contain 'epsilon'", list.contains("epsilon"));
    }
}
