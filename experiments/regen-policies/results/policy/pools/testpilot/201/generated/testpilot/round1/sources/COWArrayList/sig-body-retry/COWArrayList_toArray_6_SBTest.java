package ch.qos.logback.core.util;

import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_toArray_6_SBTest {

    @Test
    public void testToArray() {
        // create a COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<String>());
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // 1) toArray with an empty array – should return an internal copy containing the elements
        String[] empty = new String[0];
        String[] result1 = list.toArray(empty);

        // the returned array must have the same size as the list
        assertEquals(3, result1.length);
        // and contain the same elements in order
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, result1);
        // it must NOT be the same instance as the array we passed in
        assertNotSame(empty, result1);

        // modifying the returned array must NOT affect the list (copy‑on‑write semantics)
        result1[0] = "changed";
        assertEquals("alpha", list.get(0));

        // 2) toArray with a larger pre‑allocated array – the implementation ignores the supplied array
        String[] larger = new String[5];
        larger[0] = "x";
        larger[1] = "y";
        larger[2] = "z";
        larger[3] = "u";
        larger[4] = "v";

        String[] result2 = list.toArray(larger);

        // The method returns the internal copy again, therefore the reference must be the same as before
        assertSame(result1, result2);
        // The returned array still has length 3 (the internal copy), not the length of the supplied array
        assertEquals(3, result2.length);
        // Its contents must still match the list
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, result2);
        // The original larger array must remain unchanged
        assertArrayEquals(new String[] { "x", "y", "z", "u", "v" }, larger);
    }
}
