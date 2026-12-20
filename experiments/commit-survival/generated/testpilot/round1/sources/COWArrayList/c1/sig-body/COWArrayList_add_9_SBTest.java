package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link COWArrayList#add(Object)}.
 */
public class COWArrayList_add_9_SBTest {

    @Test
    public void testAdd() throws Exception {
        // Arrange: create an empty COWArrayList
        COWArrayList<String> list = new COWArrayList<>();
        assertTrue("pre‑condition: list should be empty", list.isEmpty());

        // Act: add an element
        boolean added = list.add("hello");

        // Assert: add returns true and the element is present
        assertTrue("add should return true", added);
        assertEquals("list size should be 1 after add", 1, list.size());
        assertEquals("element at index 0 should be the one added", "hello", list.get(0));

        // Assert: the internal stale flag has been set
        Field staleField = COWArrayList.class.getDeclaredField("stale");
        staleField.setAccessible(true);
        boolean stale = (Boolean) staleField.get(list);
        assertTrue("list must be marked as stale after add", stale);
    }
}
