package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class COWArrayList_toArray_6_STest {

    @Test
    public void testToArray() {
        // Prepare a COWArrayList with three elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // 1) Array of exact size – should be filled and returned unchanged
        String[] exact = new String[3];
        String[] exactResult = list.toArray(exact);
        assertSame("Returned array should be the same instance when size matches", exact, exactResult);
        assertArrayEquals("Array should contain all list elements in order", new String[]{"a", "b", "c"}, exactResult);

        // 2) Larger array – should be filled, a null placed after the last element, and the same array returned
        String[] larger = new String[5];
        Arrays.fill(larger, "placeholder"); // ensure we can detect the null insertion
        String[] largerResult = list.toArray(larger);
        assertSame("Returned array should be the same instance when it is larger than needed", larger, largerResult);
        assertEquals("a", larger[0]);
        assertEquals("b", larger[1]);
        assertEquals("c", larger[2]);
        assertNull("Element after the last copied element must be set to null", larger[3]);
        // The remaining slot (index 4) should stay untouched (still "placeholder")
        assertEquals("placeholder", larger[4]);

        // 3) Smaller array – a new array of the correct size should be allocated and returned
        String[] smaller = new String[2];
        String[] smallerResult = list.toArray(smaller);
        assertNotSame("When the supplied array is too small, a new array must be created", smaller, smallerResult);
        assertArrayEquals("New array must contain all list elements", new String[]{"a", "b", "c"}, smallerResult);
        // Ensure the original smaller array is unchanged
        assertNull("Original smaller array should remain unchanged (its elements were null)", smaller[0]);
        assertNull("Original smaller array should remain unchanged (its elements were null)", smaller[1]);
    }
}
