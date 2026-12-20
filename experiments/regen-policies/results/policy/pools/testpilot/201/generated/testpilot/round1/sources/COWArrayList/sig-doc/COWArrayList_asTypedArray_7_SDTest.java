package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link COWArrayList#asTypedArray()}.
 */
public class COWArrayList_asTypedArray_7_SDTest {

    @Test
    public void testAsTypedArray() {
        // Create a COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<>();
        list.add("alpha");
        list.add("beta");

        // First call – should return an array containing the two elements
        String[] firstArray = list.asTypedArray();
        assertNotNull(firstArray);
        assertEquals(String[].class, firstArray.getClass());
        assertArrayEquals(new String[] { "alpha", "beta" }, firstArray);

        // Modify the list after the first call
        list.add("gamma");

        // Second call – must return a *different* array instance reflecting the new state
        String[] secondArray = list.asTypedArray();
        assertNotNull(secondArray);
        assertNotSame("asTypedArray should return a new array after modification", firstArray, secondArray);
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, secondArray);

        // Ensure that mutating the returned array does NOT affect the list (copy‑on‑write semantics)
        secondArray[0] = "delta";
        assertEquals("alpha", list.get(0));

        // Edge case: an empty list should yield an empty array (length 0)
        COWArrayList<Integer> emptyList = new COWArrayList<>();
        Integer[] emptyArray = emptyList.asTypedArray();
        assertNotNull(emptyArray);
        assertEquals(0, emptyArray.length);
    }
}
