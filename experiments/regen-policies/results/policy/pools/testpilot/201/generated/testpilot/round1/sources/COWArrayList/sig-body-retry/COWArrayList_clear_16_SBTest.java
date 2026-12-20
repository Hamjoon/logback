package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link COWArrayList#clear()}.
 */
public class COWArrayList_clear_16_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange – create a list with a couple of elements.
        // COWArrayList does not provide a no‑arg constructor; it expects an
        // underlying mutable list to be supplied.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        list.add("first");
        list.add("second");
        assertEquals("pre‑condition: list should contain two elements", 2, list.size());

        // Act – clear the list.
        list.clear();

        // Assert – the public contract of clear().
        assertEquals("list should be empty after clear()", 0, list.size());
        assertTrue("list.isEmpty() must return true after clear()", list.isEmpty());
        assertFalse("iterator must have no elements after clear()", list.iterator().hasNext());

        // Assert – the internal underlying list is really empty (using reflection).
        Field underlyingField = COWArrayList.class.getDeclaredField("underlyingList");
        underlyingField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> underlying = (List<String>) underlyingField.get(list);
        assertEquals("underlying list must be empty after clear()", 0, underlying.size());

        // Assert – the list can be reused after a clear.
        list.add("new");
        assertEquals("list should contain one element after adding post‑clear", 1, list.size());
        assertEquals("the element added after clear should be retrievable", "new", list.get(0));
    }
}
