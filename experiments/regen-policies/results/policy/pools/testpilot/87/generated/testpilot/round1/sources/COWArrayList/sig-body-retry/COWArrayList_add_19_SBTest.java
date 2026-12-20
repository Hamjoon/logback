package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.ArrayList;

public class COWArrayList_add_19_SBTest {

    @Test
    public void testAdd() throws Exception {
        // Prepare a list with two elements
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());
        list.add("a");
        list.add("b");

        // Reset the internal stale flag so we can verify that add(int,E) sets it
        Field staleField = COWArrayList.class.getDeclaredField("stale");
        staleField.setAccessible(true);
        staleField.setBoolean(list, false);

        // Insert an element at index 1
        list.add(1, "c");

        // Verify that the element was inserted at the correct position
        assertEquals(3, list.size());
        assertEquals("a", list.get(0));
        assertEquals("c", list.get(1));
        assertEquals("b", list.get(2));

        // Verify that markAsStale() was invoked (stale flag becomes true)
        assertTrue((Boolean) staleField.get(list));

        // Verify that an illegal index triggers the expected exception
        try {
            list.add(5, "d");
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // expected path
        }
    }
}
