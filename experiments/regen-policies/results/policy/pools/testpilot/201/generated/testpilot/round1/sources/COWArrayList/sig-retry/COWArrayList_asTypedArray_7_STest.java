package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class COWArrayList_asTypedArray_7_STest {

    @Test
    public void testAsTypedArray() {
        // Create a COWArrayList and populate it.
        // The COWArrayList implementation in Logback does not provide a no‑arg constructor,
        // so we initialise it with an empty array.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("alpha");
        list.add("beta");

        // Obtain a typed array from the list.
        String[] array1 = list.asTypedArray();

        // Verify the array type and contents.
        assertThat(array1, instanceOf(String[].class));
        assertArrayEquals(new String[] { "alpha", "beta" }, array1);

        // Modifying the returned array must not affect the original list.
        array1[0] = "gamma";
        assertEquals("alpha", list.get(0));
        assertEquals("beta", list.get(1));

        // Add another element to the list and obtain a new array.
        list.add("gamma");
        String[] array2 = list.asTypedArray();

        // The new array should reflect the updated list and be a different instance.
        assertNotSame(array1, array2);
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, array2);
        assertThat(array2, instanceOf(String[].class));
    }
}
