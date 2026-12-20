package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_asTypedArray_7_SBTest {

    @Test
    public void testAsTypedArray() {
        // Create a COWArrayList and populate it
        // The COWArrayList constructor requires the element type class.
        COWArrayList<String> list = new COWArrayList<>(String.class);
        list.add("alpha");
        list.add("beta");

        // First call – should return an array containing the current elements
        String[] firstArray = list.asTypedArray();
        assertArrayEquals(new String[] { "alpha", "beta" }, firstArray);

        // Second call without any modification – should return the same cached array instance
        String[] secondArray = list.asTypedArray();
        assertSame("Cached array should be reused when list is unchanged", firstArray, secondArray);

        // Modify the list after the cached array has been created
        list.add("gamma");

        // Third call – should produce a new array reflecting the updated contents
        String[] thirdArray = list.asTypedArray();
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, thirdArray);
        assertNotSame("A new array should be created after the list changes", firstArray, thirdArray);

        // Ensure that mutating the returned array does not affect the list's internal state
        thirdArray[0] = "delta";
        assertEquals("alpha", list.get(0));
    }
}
