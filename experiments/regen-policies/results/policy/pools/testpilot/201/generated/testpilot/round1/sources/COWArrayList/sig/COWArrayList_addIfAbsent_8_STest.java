package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link COWArrayList#addIfAbsent(Object)}.
 */
public class COWArrayList_addIfAbsent_8_STest {

    @Test
    public void testAddIfAbsent() {
        // Create a fresh COWArrayList
        COWArrayList<String> list = new COWArrayList<>();

        // Adding a new element should succeed and return true
        boolean firstAddResult = list.addIfAbsent("alpha");
        assertTrue("First addIfAbsent should return true for a new element", firstAddResult);
        assertThat("List should contain the newly added element", list, Matchers.contains("alpha"));
        assertEquals("Size should be 1 after first addition", 1, list.size());

        // Adding the same element again should not modify the list and return false
        boolean secondAddResult = list.addIfAbsent("alpha");
        assertFalse("Second addIfAbsent should return false for an existing element", secondAddResult);
        assertThat("List should still contain only the original element", list, Matchers.contains("alpha"));
        assertEquals("Size should remain 1 after attempting to add duplicate", 1, list.size());

        // Adding a different element should succeed
        boolean thirdAddResult = list.addIfAbsent("beta");
        assertTrue("addIfAbsent should return true for a different new element", thirdAddResult);
        assertThat("List should now contain both elements in insertion order", list,
                Matchers.contains("alpha", "beta"));
        assertEquals("Size should be 2 after adding a second distinct element", 2, list.size());
    }
}
