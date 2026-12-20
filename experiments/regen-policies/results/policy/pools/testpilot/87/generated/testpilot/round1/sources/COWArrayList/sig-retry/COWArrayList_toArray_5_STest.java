package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class COWArrayList_toArray_5_STest {

    @Test
    public void testToArray() {
        // Prepare a non‑empty list (use a constructor that accepts an initial capacity)
        COWArrayList<String> list = new COWArrayList<String>(3);
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Convert to array
        Object[] array = list.toArray();

        // Verify size and order
        assertEquals("Array length should match list size", 3, array.length);
        assertArrayEquals("Array contents must reflect list order",
                new Object[] { "alpha", "beta", "gamma" }, array);

        // Verify that the returned array is a copy (modifying it does not affect the list)
        array[0] = "delta";
        assertEquals("Original list must remain unchanged after array mutation",
                "alpha", list.get(0));

        // Verify behaviour on an empty list
        COWArrayList<Integer> emptyList = new COWArrayList<Integer>(0);
        Object[] emptyArray = emptyList.toArray();
        assertEquals("Empty list should produce an empty array", 0, emptyArray.length);
        assertArrayEquals("Empty array must be exactly empty", new Object[0], emptyArray);
    }
}
