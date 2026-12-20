package ch.qos.logback.core.util;

import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_toArray_5_SBTest {

    @Test
    public void testToArray() {
        // Create a COWArrayList and populate it.
        // The COWArrayList implementation in Logback does not provide a no‑arg constructor,
        // so we initialise it with an empty backing list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<String>());
        list.add("first");
        list.add("second");

        // Convert to array and verify contents.
        Object[] firstArray = list.toArray();
        assertEquals("Array length should match list size", 2, firstArray.length);
        assertEquals("first", firstArray[0]);
        assertEquals("second", firstArray[1]);

        // Modify the original list after the array has been obtained.
        list.add("third");

        // The previously obtained array must remain unchanged (copy‑on‑write semantics).
        assertEquals("Previously obtained array must stay unchanged", 2, firstArray.length);
        assertEquals("first", firstArray[0]);
        assertEquals("second", firstArray[1]);

        // Obtain a new array and verify it reflects the updated list.
        Object[] secondArray = list.toArray();
        assertEquals("New array length should reflect updated list size", 3, secondArray.length);
        assertEquals("first", secondArray[0]);
        assertEquals("second", secondArray[1]);
        assertEquals("third", secondArray[2]);
    }
}
