package ch.qos.logback.core.util;

import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_addIfAbsent_8_SBTest {

    @Test
    public void testAddIfAbsent() {
        // Create a fresh COWArrayList with an empty backing list
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        // First addition of an element that is not present should succeed
        list.addIfAbsent("first");
        assertEquals("List should contain exactly one element after first addIfAbsent", 1, list.size());
        assertTrue("List should contain the element that was added", list.contains("first"));

        // Adding the same element again must not increase the size (no duplicate)
        list.addIfAbsent("first");
        assertEquals("List size must remain unchanged when adding an existing element", 1, list.size());

        // Adding a different element should increase the size
        list.addIfAbsent("second");
        assertEquals("List size should be two after adding a distinct element", 2, list.size());
        assertTrue("List should contain the second element", list.contains("second"));
    }
}
