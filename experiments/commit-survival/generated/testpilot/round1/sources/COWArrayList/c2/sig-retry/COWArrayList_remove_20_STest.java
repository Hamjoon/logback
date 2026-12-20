package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_remove_20_STest {

    @Test
    public void testRemove() {
        // Prepare a list with three elements
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<String>());
        list.add("a");
        list.add("b");
        list.add("c");

        // Remove the element at index 1 and verify the result
        String removed = list.remove(1);
        assertEquals("b", removed);
        assertEquals(2, list.size());
        assertEquals("a", list.get(0));
        assertEquals("c", list.get(1));

        // Remove the first element and verify the list state again
        String removedFirst = list.remove(0);
        assertEquals("a", removedFirst);
        assertEquals(1, list.size());
        assertEquals("c", list.get(0));

        // Verify that removing with an invalid index throws the expected exception
        try {
            list.remove(5);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // Expected exception
        }
    }
}
