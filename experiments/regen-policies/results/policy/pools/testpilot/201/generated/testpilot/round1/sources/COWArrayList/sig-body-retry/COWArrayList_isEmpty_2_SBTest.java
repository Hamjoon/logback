package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Tests for {@link COWArrayList#isEmpty()}.
 */
public class COWArrayList_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // A freshly created COWArrayList must be empty.
        // Use the constructor that accepts an initial collection because COWArrayList
        // does not provide a zero‑argument constructor.
        COWArrayList<String> list = new COWArrayList<>(Collections.emptyList());
        assertTrue("New list should be empty", list.isEmpty());

        // After adding an element it must report non‑empty.
        list.add("element");
        assertFalse("List with one element should not be empty", list.isEmpty());

        // Removing the element (or clearing) should bring it back to empty.
        list.clear();
        assertTrue("List after clear should be empty again", list.isEmpty());

        // Adding a collection that is itself empty must not change the emptiness.
        list.addAll(Collections.emptyList());
        assertTrue("Adding an empty collection should keep list empty", list.isEmpty());

        // Adding a non‑empty collection should make it non‑empty.
        list.addAll(Collections.singletonList("another"));
        assertFalse("List after adding a non‑empty collection should not be empty", list.isEmpty());
    }
}
