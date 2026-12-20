package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class COWArrayList_asTypedArray_7_SBDTest {

    @Test
    public void testAsTypedArray() {
        // Create an empty COWArrayList and verify the returned array is empty
        // COWArrayList requires the element type to be supplied to its constructor
        COWArrayList<String> list = new COWArrayList<>(String.class);
        String[] emptyArray = list.asTypedArray();
        assertEquals("Empty list should yield an empty array", 0, emptyArray.length);

        // Populate the list
        list.add("alpha");
        list.add("beta");

        // Retrieve the typed array and verify its contents and type
        String[] array1 = list.asTypedArray();
        assertEquals("Array length should match list size", 2, array1.length);
        assertThat("Array should contain the list elements in order",
                array1, Matchers.arrayContaining("alpha", "beta"));
        assertEquals("Returned array should be of type String[]",
                String[].class, array1.getClass());

        // Verify that the returned array is a copy (modifying it does not affect the list)
        array1[0] = "changed";
        assertEquals("Modifying the returned array must not affect the list",
                "alpha", list.get(0));

        // Retrieve another array without modifying the list; identity is not required
        String[] array2 = list.asTypedArray();
        assertThat("Second retrieval without list changes should still reflect list contents",
                array2, Matchers.arrayContaining("alpha", "beta"));

        // Modify the list and ensure a new array instance is returned reflecting the change
        list.add("gamma");
        String[] array3 = list.asTypedArray();
        assertEquals("Array length should reflect the added element", 3, array3.length);
        assertThat("Array should contain the newly added element",
                array3, Matchers.arrayContaining("alpha", "beta", "gamma"));
        assertNotSame("A modified list must yield a different array instance",
                array1, array3);
    }
}
