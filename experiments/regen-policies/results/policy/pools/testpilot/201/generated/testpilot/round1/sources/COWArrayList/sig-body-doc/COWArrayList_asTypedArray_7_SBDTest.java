package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class COWArrayList_asTypedArray_7_SBDTest {

    @Test
    public void testAsTypedArray() {
        // 1. Verify behavior on a non‑empty list
        COWArrayList<String> list = new COWArrayList<>();
        list.add("alpha");
        list.add("beta");

        String[] firstArray = list.asTypedArray();
        // The returned array should contain the current elements
        assertArrayEquals(new String[] { "alpha", "beta" }, firstArray);
        // The array instance should be distinct from any future array
        assertNotNull(firstArray);
        assertEquals(2, firstArray.length);

        // 2. Modify the list and ensure a new array instance is returned
        list.add("gamma");
        String[] secondArray = list.asTypedArray();

        // The new array must be a different object
        assertNotSame("asTypedArray should return a fresh copy after modification", firstArray, secondArray);
        // It must reflect the updated contents
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, secondArray);
        assertEquals(3, secondArray.length);

        // 3. Ensure the returned array is a copy, not a live view
        secondArray[0] = "changed";
        // The list must remain unchanged
        assertEquals("alpha", list.get(0));

        // 4. Verify behavior on an empty list
        COWArrayList<Integer> emptyList = new COWArrayList<>();
        Integer[] emptyArray = emptyList.asTypedArray();
        assertNotNull(emptyArray);
        assertEquals("Empty list should yield an empty array", 0, emptyArray.length);
    }
}
