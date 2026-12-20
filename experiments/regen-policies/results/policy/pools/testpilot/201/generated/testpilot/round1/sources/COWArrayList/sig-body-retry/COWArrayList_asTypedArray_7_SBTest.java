package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

public class COWArrayList_asTypedArray_7_SBTest {

    @Test
    public void testAsTypedArray() {
        // Create a COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());
        list.add("alpha");
        list.add("beta");

        // First call – should return an array containing the two elements
        String[] firstArray = list.asTypedArray();
        assertArrayEquals(new String[] { "alpha", "beta" }, firstArray);

        // Second call without any modification – should return the same array instance
        String[] secondArray = list.asTypedArray();
        assertSame("Array instance should be reused when list is unchanged", firstArray, secondArray);

        // Modify the list
        list.add("gamma");

        // After modification – a new array should be created reflecting the new state
        String[] thirdArray = list.asTypedArray();
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, thirdArray);
        assertNotSame("A new array instance should be created after list modification", firstArray, thirdArray);

        // Ensure the original array remains unchanged
        assertArrayEquals(new String[] { "alpha", "beta" }, firstArray);
    }
}
