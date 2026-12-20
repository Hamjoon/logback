package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class COWArrayList_toArray_6_SBTest {

    @Test
    public void testToArray() {
        // Prepare a COWArrayList with a few elements
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("first");
        list.add("second");
        list.add("third");

        // 1) Call toArray with an empty Object[] (the typical usage pattern)
        Object[] emptyArray = new Object[0];
        Object[] result = list.toArray(emptyArray);

        // The returned array should contain the same elements in order
        assertArrayEquals(new Object[] { "first", "second", "third" }, result);

        // The returned array must NOT be the same instance as the argument array
        assertNotSame("toArray should return its own copy, not the supplied array", emptyArray, result);

        // 2) Call toArray with a pre‑sized array larger than the list size
        Object[] largerArray = new Object[10];
        Object[] resultFromLarger = list.toArray(largerArray);

        // The implementation returns its internal copy, so the length must equal the list size,
        // not the length of the supplied array.
        assertEquals("Returned array length should match list size", list.size(), resultFromLarger.length);
        assertArrayEquals(new Object[] { "first", "second", "third" }, resultFromLarger);
        assertNotSame("Returned array must not be the supplied larger array", largerArray, resultFromLarger);

        // 3) Verify that modifications to the returned array do NOT affect the list (copy‑on‑write semantics)
        resultFromLarger[0] = "modified";
        assertEquals("List element should remain unchanged after mutating the returned array",
                "first", list.get(0));
    }
}
