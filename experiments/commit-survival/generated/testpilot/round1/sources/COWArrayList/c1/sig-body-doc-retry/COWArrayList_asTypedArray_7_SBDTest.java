package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_asTypedArray_7_SBDTest {

    @Test
    public void testAsTypedArray() {
        // 1. Verify that an empty COWArrayList returns an empty array.
        // The COWArrayList class does not provide a no‑arg constructor, so we
        // instantiate it with an initial capacity of 0.
        COWArrayList<Integer> emptyList = new COWArrayList<>(0);
        Integer[] emptyArray = emptyList.asTypedArray();
        assertNotNull("Array should not be null", emptyArray);
        assertEquals("Empty list should produce empty array", 0, emptyArray.length);

        // 2. Populate a list and obtain its typed array.
        // Again we use the capacity‑0 constructor; the list can grow dynamically.
        COWArrayList<String> list = new COWArrayList<>(0);
        list.add("alpha");
        list.add("beta");
        String[] firstArray = list.asTypedArray();

        // The returned array must contain the same elements in order.
        assertArrayEquals("First array should reflect list contents",
                new String[]{"alpha", "beta"}, firstArray);

        // Keep a reference to the first array for later comparison.
        String[] cachedFirstArray = firstArray;

        // 3. Modify the list after the first call.
        list.add("gamma");

        // 4. Obtain a new typed array and verify it reflects the modification.
        String[] secondArray = list.asTypedArray();
        assertArrayEquals("Second array should include the newly added element",
                new String[]{"alpha", "beta", "gamma"}, secondArray);

        // 5. Ensure that a new array instance is returned after modification.
        assertNotSame("A new array instance must be created after list modification",
                cachedFirstArray, secondArray);

        // 6. Verify that the previously obtained array remains unchanged (copy‑on‑write semantics).
        assertArrayEquals("Previously obtained array must remain unchanged",
                new String[]{"alpha", "beta"}, cachedFirstArray);
    }
}
