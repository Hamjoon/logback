package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * Test for {@link COWArrayList#clear()}.
 */
public class COWArrayList_clear_16_STest {

    @Test
    public void testClear() {
        // Arrange: create a COWArrayList and populate it
        COWArrayList list = new COWArrayList(); // COWArrayList is not generic in this version
        list.add("first");
        list.add("second");
        assertEquals("Pre‑condition: list should contain 2 elements", 2, list.size());
        assertFalse("Pre‑condition: list should not be empty", list.isEmpty());

        // Capture a snapshot of the list before clearing (copy‑on‑write semantics)
        ArrayList<String> snapshot = new ArrayList<>(list);
        assertEquals("Snapshot should contain the original elements", 2, snapshot.size());
        assertThat(snapshot, Matchers.contains("first", "second"));

        // Act: clear the list
        list.clear();

        // Assert: the list is now empty
        assertEquals("After clear the size must be 0", 0, list.size());
        assertTrue("After clear the list must be empty", list.isEmpty());

        // The iterator should have no elements
        Iterator<?> it = list.iterator();
        assertFalse("Iterator should report no next element after clear", it.hasNext());

        // The previously captured snapshot must remain unchanged (copy‑on‑write guarantee)
        assertEquals("Snapshot must still contain 2 elements", 2, snapshot.size());
        assertThat(snapshot, Matchers.contains("first", "second"));
    }
}
