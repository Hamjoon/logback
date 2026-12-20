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
// public E remove(int index)
public class COWArrayList_remove_20_STest {

    @Test
    public void testRemove() {
        // Prepare a list with three elements
        COWArrayList<String> list = new COWArrayList<>();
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
