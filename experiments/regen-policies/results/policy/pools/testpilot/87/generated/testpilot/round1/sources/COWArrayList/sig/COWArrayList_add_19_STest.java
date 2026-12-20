package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class COWArrayList_add_19_STest {

    @Test
    public void testAdd() {
        // Prepare a list with two elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("first");
        list.add("third");

        // Insert an element at index 1
        list.add(1, "second");

        // Verify size and order after insertion
        assertEquals("List size should be 3 after insertion", 3, list.size());
        assertEquals("Element at index 0 should be 'first'", "first", list.get(0));
        assertEquals("Element at index 1 should be the newly inserted 'second'", "second", list.get(1));
        assertEquals("Element at index 2 should be 'third'", "third", list.get(2));

        // Verify that adding at an illegal index throws IndexOutOfBoundsException
        try {
            list.add(5, "out-of-bounds");
            fail("Expected IndexOutOfBoundsException when adding at index greater than size");
        } catch (IndexOutOfBoundsException e) {
            // Expected exception – verify that the list remains unchanged
            assertEquals("List size should remain 3 after failed insertion", 3, list.size());
            assertEquals("Element at index 0 should still be 'first'", "first", list.get(0));
            assertEquals("Element at index 1 should still be 'second'", "second", list.get(1));
            assertEquals("Element at index 2 should still be 'third'", "third", list.get(2));
        }
    }
}
