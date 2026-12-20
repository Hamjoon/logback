package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Fixed test for {@link COWArrayList#subList(int, int)}.
 * The original test failed because {@code COWArrayList} does not provide a
 * zero‑argument constructor.  The class only offers constructors that accept an
 * existing collection (or array).  We therefore create the list with an empty
 * {@link ArrayList} and then populate it.
 */
public class COWArrayList_subList_25_SBTest {

    @Test
    public void testSubList() {
        // Initialise a COWArrayList with an empty backing collection
        COWArrayList<Integer> list = new COWArrayList<>(new ArrayList<>());

        // Populate the list – expected content: [0, 1, 2, 3, 4]
        for (int i = 0; i < 5; i++) {
            list.add(i);
        }

        // Obtain a sub‑list and verify its size and elements
        List<Integer> sub = list.subList(1, 4); // expected [1, 2, 3]
        assertEquals("Sub‑list size should be 3", 3, sub.size());
        assertEquals(Integer.valueOf(1), sub.get(0));
        assertEquals(Integer.valueOf(2), sub.get(1));
        assertEquals(Integer.valueOf(3), sub.get(2));

        // Mutate the sub‑list and ensure the change is reflected in the original list
        sub.set(0, 10); // replace element 1 with 10
        assertEquals(Integer.valueOf(10), sub.get(0));
        assertEquals(Integer.valueOf(10), list.get(1));

        // Verify that modifications via the sub‑list affect the underlying list view
        sub.add(99); // now sub = [10, 2, 3, 99]
        assertEquals(4, sub.size());
        assertEquals(Integer.valueOf(99), sub.get(3));
        assertEquals(Integer.valueOf(99), list.get(4)); // original list now ends with 99

        // Test illegal arguments – expect IndexOutOfBoundsException
        try {
            list.subList(-1, 2);
            fail("Expected IndexOutOfBoundsException for negative fromIndex");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            list.subList(2, 6);
            fail("Expected IndexOutOfBoundsException for toIndex beyond size");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            list.subList(3, 2);
            fail("Expected IllegalArgumentException for fromIndex > toIndex");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
