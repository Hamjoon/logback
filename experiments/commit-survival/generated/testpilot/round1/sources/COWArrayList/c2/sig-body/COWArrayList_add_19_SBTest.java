package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class COWArrayList_add_19_SBTest {

    @Test
    public void testAdd() throws Exception {
        // Arrange: create a COWArrayList with two initial elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("first");
        list.add("second");

        // Act: insert a new element at index 1
        list.add(1, "inserted");

        // Assert: the element is correctly placed
        assertEquals("first", list.get(0));
        assertEquals("inserted", list.get(1));
        assertEquals("second", list.get(2));
        assertEquals(3, list.size());

        // Assert: the internal stale flag has been set to true
        Field staleField = COWArrayList.class.getDeclaredField("stale");
        staleField.setAccessible(true);
        boolean stale = (boolean) staleField.get(list);
        assertTrue("COWArrayList should be marked as stale after add()", stale);
    }
}
