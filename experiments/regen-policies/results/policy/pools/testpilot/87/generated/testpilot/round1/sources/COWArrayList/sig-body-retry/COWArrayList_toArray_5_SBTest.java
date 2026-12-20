package ch.qos.logback.core.util;

import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_toArray_5_SBTest {

    @Test
    public void testToArray() {
        // Create a COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // First call to toArray – should reflect the current contents
        Object[] firstArray = list.toArray();
        assertEquals("Array length should match list size", 3, firstArray.length);
        assertEquals("First element should be 'alpha'", "alpha", firstArray[0]);
        assertEquals("Second element should be 'beta'", "beta", firstArray[1]);
        assertEquals("Third element should be 'gamma'", "gamma", firstArray[2]);

        // Modify the list after the first toArray call
        list.add("delta");

        // Second call to toArray – must return a *different* array instance
        // because the internal copy is refreshed on mutation
        Object[] secondArray = list.toArray();
        assertNotSame("A new array instance must be created after mutation", firstArray, secondArray);
        assertEquals("Array length should reflect the new size", 4, secondArray.length);
        assertEquals("Elements must be in insertion order", "alpha", secondArray[0]);
        assertEquals("Elements must be in insertion order", "beta", secondArray[1]);
        assertEquals("Elements must be in insertion order", "gamma", secondArray[2]);
        assertEquals("Elements must be in insertion order", "delta", secondArray[3]);

        // Ensure that the original array still contains the old snapshot
        // (i.e., it is not magically updated after the list mutation)
        assertEquals("Original snapshot should remain unchanged", "alpha", firstArray[0]);
        assertEquals("Original snapshot should remain unchanged", "beta", firstArray[1]);
        assertEquals("Original snapshot should remain unchanged", "gamma", firstArray[2]);
        assertEquals("Original snapshot should have original length", 3, firstArray.length);
    }
}
