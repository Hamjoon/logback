package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Field;

public class COWArrayList_retainAll_15_SBTest {

    @Test
    public void testRetainAll() throws Exception {
        // Arrange: create a COWArrayList with three elements
        COWArrayList<String> cowList = new COWArrayList<>(new ArrayList<>());
        cowList.add("a");
        cowList.add("b");
        cowList.add("c");

        // Act: retain only elements that are also in the supplied collection
        Collection<String> retainCollection = Arrays.asList("b", "c", "d");
        boolean changed = cowList.retainAll(retainCollection);

        // Assert: the method should report a change (element "a" removed)
        assertTrue("retainAll should return true when the list is modified", changed);

        // The list must now contain exactly "b" and "c" in the original order
        List<String> expected = Arrays.asList("b", "c");
        assertEquals("List contents after retainAll are incorrect", expected, cowList);

        // The internal 'stale' flag must have been set by retainAll
        Field staleField = COWArrayList.class.getDeclaredField("stale");
        staleField.setAccessible(true);
        boolean stale = (boolean) staleField.get(cowList);
        assertTrue("COWArrayList should be marked as stale after retainAll", stale);

        // Calling retainAll again with the same collection should not modify the list
        boolean changedSecondCall = cowList.retainAll(retainCollection);
        assertFalse("retainAll should return false when the list is not modified", changedSecondCall);
        assertEquals("List contents should remain unchanged after second retainAll", expected, cowList);
    }
}
