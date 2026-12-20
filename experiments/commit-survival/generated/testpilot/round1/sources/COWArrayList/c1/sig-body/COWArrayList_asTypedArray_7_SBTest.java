package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_asTypedArray_7_SBTest {

    @Test
    public void testAsTypedArray() {
        // Create a COWArrayList of Strings and populate it
        COWArrayList<String> list = new COWArrayList<>();
        list.add("alpha");
        list.add("beta");

        // First call – should return an array containing the two elements
        String[] firstArray = list.asTypedArray();
        assertArrayEquals(new String[] { "alpha", "beta" }, firstArray);
        assertEquals(String.class, firstArray.getClass().getComponentType());

        // Calling again without mutating the list should return the same array instance
        String[] firstArrayAgain = list.asTypedArray();
        assertSame("Array instance should be reused when list is unchanged", firstArray, firstArrayAgain);

        // Mutate the list
        list.add("gamma");

        // Second call – should reflect the new element and produce a new array instance
        String[] secondArray = list.asTypedArray();
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, secondArray);
        assertNotSame("A new array should be created after mutation", firstArray, secondArray);

        // Ensure the previously obtained array is unchanged
        assertArrayEquals(new String[] { "alpha", "beta" }, firstArray);
    }
}
