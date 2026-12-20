package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class COWArrayList_remove_20_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create a COWArrayList with three elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("first");
        list.add("second");
        list.add("third");

        // Pre‑condition checks
        assertThat("list should contain three elements before removal", list.size(), is(3));
        assertFalse("list should not be stale before removal", list.isStale());

        // Act: remove the element at index 1
        String removed = list.remove(1);

        // Assert: the returned element is the one that was at index 1
        assertEquals("second", removed);

        // Assert: the list now has the expected size and contents
        assertThat(list, contains("first", "third"));
        assertThat(list.size(), is(2));

        // Assert: the list has been marked as stale after the mutation
        assertTrue("list should be marked as stale after remove()", list.isStale());
    }
}
