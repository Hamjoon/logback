package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class COWArrayList_asTypedArray_7_STest {

    @Test
    public void testAsTypedArray() {
        // Create a COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Obtain a typed array from the list
        String[] array1 = list.asTypedArray();

        // Verify the array type and contents
        assertThat(array1, instanceOf(String[].class));
        assertThat(array1.length, is(3));
        assertThat(array1, arrayContaining("alpha", "beta", "gamma"));

        // Modifying the returned array must NOT affect the original list
        array1[0] = "delta";
        assertThat(list.get(0), is("alpha"));
        assertThat(array1[0], is("delta"));

        // After mutating the list, a new array should reflect the change
        list.add("delta");
        String[] array2 = list.asTypedArray();
        assertThat(array2.length, is(4));
        assertThat(array2, arrayContaining("alpha", "beta", "gamma", "delta"));

        // Ensure the new array is a different instance from the previous one
        assertNotSame(array1, array2);
    }
}
