package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_toArray_6_SBTest {

    @Test
    public void testToArray() {
        // Prepare a COWArrayList with a couple of elements.
        // COWArrayList does not have a no‑arg constructor in the version used by the test suite,
        // therefore we instantiate it with an empty backing array.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("first");
        list.add("second");

        // 1. Basic contract – the returned array contains the same elements in order.
        String[] emptyArray = new String[0];
        String[] result = list.toArray(emptyArray);
        assertArrayEquals(new String[] { "first", "second" }, result);

        // 2. The implementation returns its internal copy, not the supplied array.
        //    Therefore a second call should return the *same* array instance.
        String[] secondCall = list.toArray(new String[0]);
        assertSame("toArray should return the same internal array instance", result, secondCall);

        // 3. Mutating the returned array mutates the internal copy.
        result[0] = "changed";
        String[] afterMutation = list.toArray(new String[0]);
        assertEquals("changed", afterMutation[0]);

        // 4. Supplying a larger array does NOT get filled; the method still returns its internal copy.
        String[] largerArray = new String[5];
        String[] fromLarger = list.toArray(largerArray);
        assertNotSame("Method should not return the supplied larger array", largerArray, fromLarger);
        assertEquals("Returned array should have the logical size of the list", 2, fromLarger.length);
        assertArrayEquals(new String[] { "changed", "second" }, fromLarger);
    }
}
