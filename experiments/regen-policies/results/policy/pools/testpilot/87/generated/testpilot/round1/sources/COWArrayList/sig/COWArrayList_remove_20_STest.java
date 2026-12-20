package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_remove_20_STest {

    @Test
    public void testRemove() {
        // Prepare a COWArrayList with three elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("first");
        list.add("second");
        list.add("third");

        // Remove the element at index 1 and verify the returned value
        String removed = list.remove(1);
        assertEquals("second", removed);

        // Verify the list size and remaining elements after removal
        assertEquals(2, list.size());
        assertEquals("first", list.get(0));
        assertEquals("third", list.get(1));

        // Verify that removing with an out‑of‑bounds index throws the correct exception
        try {
            list.remove(5);
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException e) {
            // expected exception
        }

        // Verify that removing the last element works as expected
        String lastRemoved = list.remove(1);
        assertEquals("third", lastRemoved);
        assertEquals(1, list.size());
        assertEquals("first", list.get(0));
    }
}
