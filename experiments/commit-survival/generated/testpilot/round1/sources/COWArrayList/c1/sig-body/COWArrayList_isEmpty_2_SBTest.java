package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty COWArrayList
        COWArrayList<String> list = new COWArrayList<>();

        // Initially it should be empty
        assertTrue("List should be empty initially", list.isEmpty());

        // Add an element and verify it is no longer empty
        list.add("element");
        assertFalse("List should not be empty after adding an element", list.isEmpty());

        // Clear the list and verify it becomes empty again
        list.clear();
        assertTrue("List should be empty after clear()", list.isEmpty());
    }
}
