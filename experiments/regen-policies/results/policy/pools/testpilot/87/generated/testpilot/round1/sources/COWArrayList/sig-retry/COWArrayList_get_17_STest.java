package ch.qos.logback.core.util;

import org.junit.Test;
import java.util.ArrayList;
import static org.junit.Assert.*;

public class COWArrayList_get_17_STest {

    @Test
    public void testGet() {
        // Arrange: create a COWArrayList and populate it.
        // COWArrayList does not provide a no‑arg constructor in this version,
        // so we initialise it with an empty backing collection.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        list.add("first");
        list.add("second");
        list.add("third");

        // Act & Assert: valid indices return the expected elements.
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
        assertEquals("third", list.get(2));

        // Act & Assert: out‑of‑bounds indices must throw IndexOutOfBoundsException.
        try {
            list.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
