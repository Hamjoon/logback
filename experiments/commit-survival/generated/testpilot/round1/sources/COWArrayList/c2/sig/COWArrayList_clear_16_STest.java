// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.util.COWArrayList
// public void clear()
public class COWArrayList_clear_16_STest {

    @Test
    public void testClear() {
        // Create an empty list and verify its initial state
        COWArrayList<String> list = new COWArrayList<>();
        assertTrue("List should be empty initially", list.isEmpty());
        assertEquals("Initial size should be 0", 0, list.size());

        // Populate the list
        list.add("first");
        list.add("second");
        list.add("third");
        assertEquals("Size after adding three elements", 3, list.size());
        assertFalse("List should not be empty after adds", list.isEmpty());

        // Verify contents before clear
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
        assertEquals("third", list.get(2));

        // Invoke clear()
        list.clear();

        // Verify that the list is now empty
        assertTrue("List should be empty after clear", list.isEmpty());
        assertEquals("Size should be 0 after clear", 0, list.size());

        // Accessing any element should now throw IndexOutOfBoundsException
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException when accessing element after clear");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception
        }

        // Calling clear() again on an already empty list should leave it unchanged
        list.clear();
        assertTrue("List should remain empty after second clear", list.isEmpty());
        assertEquals("Size should remain 0 after second clear", 0, list.size());

        // The list should accept new elements after being cleared
        list.add("newElement");
        assertEquals("Size should be 1 after adding new element", 1, list.size());
        assertEquals("newElement", list.get(0));
    }
}
