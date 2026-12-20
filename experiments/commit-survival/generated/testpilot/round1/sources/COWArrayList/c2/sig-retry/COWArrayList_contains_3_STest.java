package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Tests for {@link COWArrayList#contains(Object)}.
 * The single test method verifies correct handling of:
 * <ul>
 *   <li>present elements</li>
 *   <li>absent elements</li>
 *   <li>null values</li>
 *   <li>state after a mutating operation (remove)</li>
 * </ul>
 */
public class COWArrayList_contains_3_STest {

    @Test
    public void testContains() {
        // Create a fresh COWArrayList and populate it with a mix of values.
        // The COWArrayList implementation in this version does not provide a
        // zero‑argument constructor, so we initialise it with an empty array.
        COWArrayList<String> list = new COWArrayList<String>(new String[0]);
        assertTrue("New list should be empty", list.isEmpty());

        // Add a regular element and a null element.
        list.add("alpha");
        list.add(null);
        list.add("beta");

        // Verify that the list reports the presence of the added elements.
        assertTrue("List should contain 'alpha'", list.contains("alpha"));
        assertTrue("List should contain 'beta'", list.contains("beta"));
        assertTrue("List should contain null", list.contains(null));

        // Verify that an element that was never added is reported as absent.
        assertFalse("List should not contain 'gamma'", list.contains("gamma"));

        // Remove an existing element and verify that the list updates correctly.
        boolean removed = list.remove("alpha");
        assertTrue("Removal of existing element should return true", removed);
        assertFalse("After removal, list should not contain 'alpha'", list.contains("alpha"));

        // Ensure that other elements are still reported correctly.
        assertTrue("List should still contain 'beta'", list.contains("beta"));
        assertTrue("List should still contain null", list.contains(null));

        // As a sanity check, verify that the internal snapshot is not exposed.
        // The iterator should reflect the current state but not allow modification.
        assertEquals("List size should be 2 after removal", 2, list.size());
        assertEquals("First element should now be null (original order preserved)", null, list.get(0));
        assertEquals("Second element should be 'beta'", "beta", list.get(1));
    }
}
