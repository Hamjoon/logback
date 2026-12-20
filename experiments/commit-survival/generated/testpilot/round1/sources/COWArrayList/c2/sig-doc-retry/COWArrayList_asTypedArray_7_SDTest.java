package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class COWArrayList_asTypedArray_7_SDTest {

    @Test
    public void testAsTypedArray() {
        // Create an empty COWArrayList of Strings.
        // COWArrayList does not have a zero‑argument constructor, so we initialise it with an empty array.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);

        // 1. Empty list should return a non‑null empty array of the correct type
        String[] emptyArray = list.asTypedArray();
        assertNotNull("Empty array must not be null", emptyArray);
        assertEquals("Empty array length must be 0", 0, emptyArray.length);
        assertTrue("Array must be of type String[]", emptyArray instanceof String[]);

        // 2. Add a couple of elements and verify the returned array reflects them
        list.add("alpha");
        list.add("beta");
        String[] firstArray = list.asTypedArray();
        assertArrayEquals("Array should contain the added elements in order",
                new String[] { "alpha", "beta" }, firstArray);
        assertTrue("Array must still be of type String[]", firstArray instanceof String[]);

        // 3. Obtain a second array without modifying the list – the contents must be equal
        String[] secondArray = list.asTypedArray();
        assertArrayEquals("Second call without modification must return same contents",
                new String[] { "alpha", "beta" }, secondArray);

        // 4. Modify the list and ensure a *new* array instance is returned that reflects the change
        list.add("gamma");
        String[] thirdArray = list.asTypedArray();
        assertArrayEquals("Array after modification must contain the new element",
                new String[] { "alpha", "beta", "gamma" }, thirdArray);
        assertNotSame("Array instance must be different after modification", firstArray, thirdArray);
        assertEquals("Original array must remain unchanged after list modification",
                2, firstArray.length);
        assertThat("New array must contain the newly added element",
                java.util.Arrays.asList(thirdArray), Matchers.hasItem("gamma"));
    }
}
