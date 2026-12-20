// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.util.COWArrayList
// public E[] asTypedArray()
public class COWArrayList_asTypedArray_7_STest {

    @Test
    public void testAsTypedArray() {
        // Create a COWArrayList and populate it.
        // COWArrayList requires the element type to be supplied for array creation.
        COWArrayList<String> list = new COWArrayList<>(String.class);
        list.add("one");
        list.add("two");
        list.add("three");

        // Obtain a typed array from the list
        String[] array = list.asTypedArray();

        // Verify the array is not null and contains the expected elements
        assertNotNull("Returned array should not be null", array);
        assertEquals("Array length should match list size", 3, array.length);
        assertArrayEquals("Array contents should match list elements",
                new String[] { "one", "two", "three" }, array);

        // Modify the returned array and ensure the list is unaffected (copy‑on‑write semantics)
        array[0] = "modified";
        assertEquals("List element should remain unchanged after array mutation",
                "one", list.get(0));

        // Add another element to the list and obtain a new array
        list.add("four");
        String[] newArray = list.asTypedArray();

        // Verify the new array reflects the updated list and is a different instance
        assertEquals("New array length should reflect added element", 4, newArray.length);
        assertArrayEquals("New array should contain all list elements in order",
                new String[] { "one", "two", "three", "four" }, newArray);
        assertNotSame("A fresh call to asTypedArray should return a new array instance", array, newArray);
    }
}
