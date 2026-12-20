package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_get_17_SBTest {

    @Test
    public void testGet() {
        // Create a COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("first");
        list.add("second");
        list.add("third");

        // Verify that get returns the correct elements in order
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
        assertEquals("third", list.get(2));

        // Remove the element at index 1 and verify the list updates correctly
        list.remove(1);
        assertEquals(2, list.size());
        assertEquals("first", list.get(0));
        assertEquals("third", list.get(1));

        // Add another element and verify it is accessible via get
        list.add("fourth");
        assertEquals(3, list.size());
        assertEquals("fourth", list.get(2));

        // Verify that accessing an index beyond the current size throws IndexOutOfBoundsException
        try {
            list.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Verify that accessing a negative index also throws IndexOutOfBoundsException
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
