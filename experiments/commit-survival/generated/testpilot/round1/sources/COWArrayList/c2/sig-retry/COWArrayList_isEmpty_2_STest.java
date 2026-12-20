package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A newly created COWArrayList should be empty
        // The COWArrayList class does not provide a zero‑argument constructor,
        // so we create it with an initial capacity of 0.
        COWArrayList<String> list = new COWArrayList<>(0);
        assertTrue("List should be empty initially", list.isEmpty());

        // After adding an element it must report non‑empty
        list.add("first");
        assertFalse("List should not be empty after adding an element", list.isEmpty());

        // Clearing the list should bring it back to the empty state
        list.clear();
        assertTrue("List should be empty after clear()", list.isEmpty());
    }
}
