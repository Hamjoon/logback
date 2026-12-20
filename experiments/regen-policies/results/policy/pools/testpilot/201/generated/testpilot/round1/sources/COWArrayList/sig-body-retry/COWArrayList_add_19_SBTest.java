package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

public class COWArrayList_add_19_SBTest {

    @Test
    public void testAdd() throws Exception {
        // Arrange: create a COWArrayList and populate it with two elements
        COWArrayList<String> cow = new COWArrayList<String>();
        cow.add("first");
        cow.add("third");

        // Act: insert a new element at index 1
        cow.add(1, "second");

        // Assert: size and order are as expected
        assertEquals(3, cow.size());
        assertEquals("first", cow.get(0));
        assertEquals("second", cow.get(1));
        assertEquals("third", cow.get(2));

        // Assert: the internal stale flag has been set by add(int,E)
        Field staleField = COWArrayList.class.getDeclaredField("stale");
        staleField.setAccessible(true);
        boolean stale = (boolean) staleField.get(cow);
        assertTrue("COWArrayList should be marked as stale after add", stale);

        // Assert: the underlying list reflects the insertion at the correct position
        Field underlyingField = COWArrayList.class.getDeclaredField("underlyingList");
        underlyingField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> underlying = (List<String>) underlyingField.get(cow);
        assertEquals(3, underlying.size());
        assertEquals("second", underlying.get(1));
    }
}
