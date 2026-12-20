package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // A freshly created COWArrayList must be empty.
        COWArrayList<String> list = new COWArrayList<String>();
        assertTrue("New list should be empty", list.isEmpty());

        // After adding an element it must report non‑empty.
        list.add("element");
        assertFalse("List with one element should not be empty", list.isEmpty());

        // Clearing the list brings it back to the empty state.
        list.clear();
        assertTrue("List after clear should be empty", list.isEmpty());
    }
}
