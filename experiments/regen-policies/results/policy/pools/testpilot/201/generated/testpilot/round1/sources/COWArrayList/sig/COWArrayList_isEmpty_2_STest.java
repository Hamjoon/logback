package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A freshly created COWArrayList must be empty
        COWArrayList<String> list = new COWArrayList<>();
        assertTrue("New list should be empty", list.isEmpty());

        // After adding an element it must report non‑empty
        list.add("element");
        assertFalse("List with one element should not be empty", list.isEmpty());

        // Removing the element should bring the list back to the empty state
        list.remove(0);
        assertTrue("List after removing the only element should be empty", list.isEmpty());
    }
}
