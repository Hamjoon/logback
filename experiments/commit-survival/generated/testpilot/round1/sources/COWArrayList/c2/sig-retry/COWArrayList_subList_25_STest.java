package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class COWArrayList_subList_25_STest {

    @Test
    public void testSubList() {
        // create and populate the list
        COWArrayList<Integer> list = new COWArrayList<Integer>();
        for (int i = 1; i <= 5; i++) {
            list.add(i);               // list = [1,2,3,4,5]
        }

        // normal subList
        List<Integer> sub = list.subList(1, 4); // expected [2,3,4]
        assertEquals("subList size", 3, sub.size());
        assertEquals(Integer.valueOf(2), sub.get(0));
        assertEquals(Integer.valueOf(3), sub.get(1));
        assertEquals(Integer.valueOf(4), sub.get(2));

        // modify the original list after subList creation – subList must stay unchanged
        list.set(2, 99); // list becomes [1,2,99,4,5]
        assertEquals("original list changed", Integer.valueOf(99), list.get(2));
        // subList should still contain the old value 3 at index 1
        assertEquals("subList should be a snapshot", Integer.valueOf(3), sub.get(1));

        // modify the subList – original list must stay unchanged
        sub.set(0, 55); // sub becomes [55,3,4]
        assertEquals("subList element changed", Integer.valueOf(55), sub.get(0));
        // original list at index 1 must still be 2
        assertEquals("original list must not reflect subList change", Integer.valueOf(2), list.get(1));

        // empty subList
        List<Integer> empty = list.subList(2, 2);
        assertTrue("empty subList should be empty", empty.isEmpty());

        // out‑of‑bounds: fromIndex < 0
        try {
            list.subList(-1, 3);
            fail("Expected IndexOutOfBoundsException for negative fromIndex");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // out‑of‑bounds: toIndex > size
        try {
            list.subList(1, 10);
            fail("Expected IndexOutOfBoundsException for toIndex > size");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // illegal argument: fromIndex > toIndex
        try {
            list.subList(4, 2);
            fail("Expected IllegalArgumentException for fromIndex > toIndex");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
