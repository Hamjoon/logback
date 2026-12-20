package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class COWArrayList_add_9_SBTest {

    @Test
    public void testAdd() throws Exception {
        // Arrange: create a fresh COWArrayList
        COWArrayList<String> list = new COWArrayList<String>();

        // Act: add an element
        boolean result = list.add("hello");

        // Assert: add should return true
        assertTrue("add(E) should return true", result);

        // Assert: the element is now present
        assertEquals("list size should be 1 after add", 1, list.size());
        assertEquals("the stored element should be the one added", "hello", list.get(0));

        // Assert: the internal stale flag must be set to true after add
        Field staleField = COWArrayList.class.getDeclaredField("stale");
        staleField.setAccessible(true);
        boolean stale = (boolean) staleField.get(list);
        assertTrue("COWArrayList should be marked as stale after add", stale);
    }
}
