package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;

public class COWArrayList_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // COWArrayList does not have a zero‑argument constructor, so we provide an empty backing list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        // Initially the list should be empty
        assertTrue("Newly created list must be empty", list.isEmpty());

        // Add an element and verify the list is no longer empty
        list.add("element");
        assertFalse("List should not be empty after adding an element", list.isEmpty());

        // Remove the element and verify the list becomes empty again
        list.remove(0);
        assertTrue("List should be empty after removing the only element", list.isEmpty());
    }
}
