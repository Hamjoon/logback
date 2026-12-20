package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;

/**
 * Tests for {@link COWArrayList#addIfAbsent(Object)}.
 */
public class COWArrayList_addIfAbsent_8_STest {

    @Test
    public void testAddIfAbsent() {
        // COWArrayList does not provide a no‑arg constructor, so we initialise it with an empty backing collection.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<String>());

        // Adding a new element should succeed.
        list.addIfAbsent("alpha");
        assertTrue("List should contain the newly added element", list.contains("alpha"));
        assertThat("List should contain the newly added element in order", list,
                Matchers.contains("alpha"));
        assertEquals("Size should be 1 after first addition", 1, list.size());

        // Adding the same element again should not modify the list.
        list.addIfAbsent("alpha");
        assertTrue("List should still contain the original element", list.contains("alpha"));
        assertThat("List should still contain only the original element", list,
                Matchers.contains("alpha"));
        assertEquals("Size should remain 1 after attempting to add duplicate", 1, list.size());

        // Adding a different element should succeed.
        list.addIfAbsent("beta");
        assertTrue("List should contain the second element", list.contains("beta"));
        assertThat("List should now contain both elements in insertion order", list,
                Matchers.contains("alpha", "beta"));
        assertEquals("Size should be 2 after adding a second distinct element", 2, list.size());
    }
}
