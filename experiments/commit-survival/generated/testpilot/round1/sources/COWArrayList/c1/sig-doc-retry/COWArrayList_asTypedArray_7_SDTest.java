package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class COWArrayList_asTypedArray_7_SDTest {

    @Test
    public void testAsTypedArray() {
        // Create a COWArrayList of Strings and populate it.
        // The COWArrayList constructor requires the element type to be supplied.
        COWArrayList<String> list = new COWArrayList<>(String.class);
        list.add("alpha");
        list.add("beta");

        // First call – should return a String[] containing the two elements
        String[] firstArray = list.asTypedArray();
        assertArrayEquals(new String[] { "alpha", "beta" }, firstArray);
        assertEquals(String.class, firstArray.getClass().getComponentType());

        // Modify the list by adding another element
        list.add("gamma");
        String[] secondArray = list.asTypedArray();

        // The new array must be a different instance and reflect the added element
        assertNotSame("asTypedArray should return a new array after modification", firstArray, secondArray);
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, secondArray);
        assertEquals(String.class, secondArray.getClass().getComponentType());

        // Remove an element and verify a fresh array is produced
        list.remove("alpha");
        String[] thirdArray = list.asTypedArray();
        assertNotSame("asTypedArray should return a new array after another modification", secondArray, thirdArray);
        assertArrayEquals(new String[] { "beta", "gamma" }, thirdArray);
        assertEquals(String.class, thirdArray.getClass().getComponentType());

        // Additional sanity check using Hamcrest matcher
        assertThat(thirdArray, arrayContaining("beta", "gamma"));
    }
}
