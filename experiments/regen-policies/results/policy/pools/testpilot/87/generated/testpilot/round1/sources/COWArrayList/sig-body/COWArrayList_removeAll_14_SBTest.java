package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;
import java.lang.reflect.Field;

public class COWArrayList_removeAll_14_SBTest {

    @Test
    public void testRemoveAll() throws Exception {
        // Arrange: create a COWArrayList with three elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Act: attempt to remove "b" (present) and "x" (absent)
        Collection<String> toRemove = Arrays.asList("b", "x");
        boolean result = list.removeAll(toRemove);

        // Assert: removeAll should report that something was removed
        assertTrue("removeAll should return true when at least one element is removed", result);

        // The list should now contain only "a" and "c"
        assertEquals("List size should be 2 after removal", 2, list.size());
        assertTrue("List should still contain 'a'", list.contains("a"));
        assertTrue("List should still contain 'c'", list.contains("c"));
        assertFalse("List should no longer contain 'b'", list.contains("b"));

        // Verify that the internal stale flag was set by the call
        Field staleField = COWArrayList.class.getDeclaredField("stale");
        staleField.setAccessible(true);
        boolean stale = (boolean) staleField.get(list);
        assertTrue("COWArrayList should be marked as stale after removeAll", stale);
    }
}
