package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_contains_3_SBTest {

    @Test
    public void testContains() {
        // Create an empty COWArrayList and verify that it does not contain any element.
        COWArrayList<String> list = new COWArrayList<>();
        assertFalse("Empty list should not contain \"a\"", list.contains("a"));

        // Add a couple of elements and verify positive matches.
        list.add("a");
        list.add("b");
        assertTrue("List should contain \"a\" after adding it", list.contains("a"));
        assertTrue("List should contain \"b\" after adding it", list.contains("b"));

        // Verify a negative match for an element that was never added.
        assertFalse("List should not contain \"c\" which was never added", list.contains("c"));

        // Add a null element and verify that contains correctly handles null.
        list.add(null);
        assertTrue("List should contain null after adding it", list.contains(null));

        // Ensure that after adding null, other elements are still correctly reported.
        assertTrue("List should still contain \"a\" after adding null", list.contains("a"));
        assertTrue("List should still contain \"b\" after adding null", list.contains("b"));
    }
}
