package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_asTypedArray_7_SBTest {

    @Test
    public void testAsTypedArray() {
        // Create a COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<>();
        list.add("alpha");
        list.add("beta");

        // First call – should return an array with the current contents
        String[] firstArray = list.asTypedArray();
        assertEquals("Array length should match number of elements", 2, firstArray.length);
        assertEquals("First element should be 'alpha'", "alpha", firstArray[0]);
        assertEquals("Second element should be 'beta'", "beta", firstArray[1]);
        assertTrue("Array should be of type String[]", firstArray instanceof String[]);

        // Calling again without mutating the list should return the same cached array
        String[] cachedArray = list.asTypedArray();
        assertSame("Cached array should be the same instance when list is unchanged", firstArray, cachedArray);

        // Mutate the list – this should cause a new copy to be created
        list.add("gamma");
        String[] secondArray = list.asTypedArray();

        // Verify the new array reflects the mutation
        assertEquals("Array length should reflect added element", 3, secondArray.length);
        assertEquals("Third element should be 'gamma'", "gamma", secondArray[2]);

        // Verify the original array remains unchanged
        assertEquals("Original array should still have length 2", 2, firstArray.length);
        assertEquals("Original first element should still be 'alpha'", "alpha", firstArray[0]);
        assertEquals("Original second element should still be 'beta'", "beta", firstArray[1]);

        // The two arrays must be different instances after the mutation
        assertNotSame("Arrays before and after mutation must be different instances", firstArray, secondArray);
    }
}
