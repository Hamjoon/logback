package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link COWArrayList#addIfAbsent(Object)}.
 */
public class COWArrayList_addIfAbsent_8_STest {

    @Test
    public void testAddIfAbsent() {
        // COWArrayList in this version is not generic, so we use the raw type.
        COWArrayList list = new COWArrayList();

        // Adding a new element should increase the size and make the element present.
        list.addIfAbsent("alpha");
        assertEquals("List size should be 1 after first addition", 1, list.size());
        assertTrue("List should contain the newly added element", list.contains("alpha"));

        // Adding the same element again should not modify the list.
        list.addIfAbsent("alpha");
        assertEquals("List size should remain 1 after duplicate addition", 1, list.size());

        // Adding a different element should succeed.
        list.addIfAbsent("beta");
        assertEquals("List size should be 2 after adding a second distinct element", 2, list.size());
        assertTrue("List should contain the second element", list.contains("beta"));

        // Verify that null can be added once and is treated like any other element.
        list.addIfAbsent(null);
        assertEquals("List size should be 3 after adding null", 3, list.size());
        assertTrue("List should contain null", list.contains(null));

        // Adding null again should not change the size.
        list.addIfAbsent(null);
        assertEquals("List size should remain 3 after duplicate null addition", 3, list.size());
    }
}
