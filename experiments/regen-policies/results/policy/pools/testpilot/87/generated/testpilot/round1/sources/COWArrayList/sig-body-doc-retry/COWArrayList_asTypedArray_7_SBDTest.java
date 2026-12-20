package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class COWArrayList_asTypedArray_7_SBDTest {

    @Test
    public void testAsTypedArray() {
        // Create a COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("alpha");
        list.add("beta");

        // First call – should return an array containing the two elements
        String[] firstArray = list.asTypedArray();
        assertNotNull(firstArray);
        assertEquals(2, firstArray.length);
        assertThat(firstArray, Matchers.arrayContaining("alpha", "beta"));

        // The returned array must be a copy – mutating it must not affect the list
        firstArray[0] = "changed";
        assertEquals("alpha", list.get(0));

        // Modify the list after the first call
        list.add("gamma");

        // Second call – should return a *new* array reflecting the updated contents
        String[] secondArray = list.asTypedArray();
        assertNotNull(secondArray);
        assertEquals(3, secondArray.length);
        assertThat(secondArray, Matchers.arrayContaining("alpha", "beta", "gamma"));

        // The two arrays must be different instances
        assertNotSame("asTypedArray should return a fresh copy after modification", firstArray, secondArray);

        // Ensure the first array still reflects the old state (unchanged)
        assertEquals(2, firstArray.length);
        assertThat(firstArray, Matchers.arrayContaining("alpha", "beta"));
    }
}
