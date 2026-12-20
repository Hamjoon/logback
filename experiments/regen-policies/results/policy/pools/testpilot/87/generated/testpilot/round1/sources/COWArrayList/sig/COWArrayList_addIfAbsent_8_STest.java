package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link COWArrayList#addIfAbsent(Object)}.
 */
public class COWArrayList_addIfAbsent_8_STest {

    @Test
    public void testAddIfAbsent() {
        // Create an empty COWArrayList
        COWArrayList<String> list = new COWArrayList<>();

        // Adding a new element should succeed and return true
        assertTrue("First addition of 'alpha' should return true", list.addIfAbsent("alpha"));
        assertEquals("List size should be 1 after first addition", 1, list.size());
        assertTrue("List should contain the newly added element", list.contains("alpha"));

        // Adding the same element again should not modify the list and return false
        assertFalse("Second addition of the same element should return false", list.addIfAbsent("alpha"));
        assertEquals("List size should remain 1 after duplicate addition", 1, list.size());

        // Adding a different element should succeed
        assertTrue("Adding a different element should return true", list.addIfAbsent("beta"));
        assertEquals("List size should be 2 after adding a second distinct element", 2, list.size());
        assertTrue("List should contain the second element", list.contains("beta"));

        // Verify that null can be added once and is treated like any other element
        assertTrue("First addition of null should return true", list.addIfAbsent(null));
        assertEquals("List size should be 3 after adding null", 3, list.size());
        assertTrue("List should contain null", list.contains(null));

        // Adding null again should return false and not change size
        assertFalse("Second addition of null should return false", list.addIfAbsent(null));
        assertEquals("List size should remain 3 after duplicate null addition", 3, list.size());
    }
}
