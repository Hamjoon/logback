package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class COWArrayList_addAll_13_SBTest {

    @Test
    public void testAddAll() {
        // Prepare a COWArrayList with initial elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("a");
        list.add("b");

        // Collection to insert
        List<String> toAdd = Arrays.asList("x", "y");

        // Insert at index 1
        boolean result = list.addAll(1, toAdd);
        assertTrue("addAll should return true when elements are added", result);
        assertEquals("List content after insertion is incorrect",
                Arrays.asList("a", "x", "y", "b"), list);

        // Attempt to add an empty collection at a valid index
        boolean emptyResult = list.addAll(2, Collections.emptyList());
        assertFalse("addAll should return false when the collection is empty", emptyResult);
        // List should remain unchanged
        assertEquals("List content should remain unchanged after adding empty collection",
                Arrays.asList("a", "x", "y", "b"), list);
    }
}
