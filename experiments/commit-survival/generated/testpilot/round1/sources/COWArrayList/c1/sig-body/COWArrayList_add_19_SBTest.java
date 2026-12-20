package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class COWArrayList_add_19_SBTest {

    @Test
    public void testAdd() {
        // Create a spy so we can verify internal calls
        COWArrayList<String> list = Mockito.spy(new COWArrayList<>());

        // Initially the list is empty
        assertEquals(0, list.size());

        // Add an element at index 0
        list.add(0, "first");
        // markAsStale should have been invoked once
        Mockito.verify(list, Mockito.times(1)).markAsStale();
        // Verify the element is correctly inserted
        assertEquals("first", list.get(0));
        assertEquals(1, list.size());

        // Add another element at the beginning (index 0)
        list.add(0, "zero");
        // markAsStale should have been invoked a second time (total 2)
        Mockito.verify(list, Mockito.times(2)).markAsStale();
        // Verify order after insertion
        assertEquals("zero", list.get(0));
        assertEquals("first", list.get(1));
        assertEquals(2, list.size());

        // Adding at an out‑of‑range index must throw IndexOutOfBoundsException
        try {
            list.add(5, "oops");
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // expected exception
        }
    }
}
