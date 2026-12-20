package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class COWArrayList_toArray_5_STest {

    @Test
    public void testToArray() {
        // Create a COWArrayList and populate it.
        // COWArrayList does not have a zero‑argument constructor, so we initialise it
        // with an empty backing list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<String>());
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Convert to array and verify contents and order
        Object[] firstArray = list.toArray();
        assertEquals("Array length should match list size", 3, firstArray.length);
        assertEquals("First element should be 'alpha'", "alpha", firstArray[0]);
        assertEquals("Second element should be 'beta'", "beta", firstArray[1]);
        assertEquals("Third element should be 'gamma'", "gamma", firstArray[2]);

        // Ensure the returned array is a copy (modifying it does not affect the list)
        firstArray[0] = "delta";
        assertEquals("List should remain unchanged after array mutation", "alpha", list.get(0));

        // Subsequent calls should return a new array instance
        Object[] secondArray = list.toArray();
        assertNotSame("Each toArray call should return a new array instance", firstArray, secondArray);
        assertEquals("Second array should still reflect original list contents", "alpha", secondArray[0]);

        // Modify the list after the first conversion and verify the new array reflects the change
        list.add("delta");
        Object[] thirdArray = list.toArray();
        assertEquals("Array length should reflect added element", 4, thirdArray.length);
        assertEquals("New element should be present at the end of the array", "delta", thirdArray[3]);
    }
}
