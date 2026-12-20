package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Fixed test for {@link COWArrayList#subList(int, int)}.
 *
 * The original test failed because {@code COWArrayList} does not provide a
 * zero‑argument constructor.  The class expects an initial backing list to be
 * supplied, so we create an empty {@link ArrayList} and pass it to the
 * constructor.  All other logic remains unchanged.
 */
public class COWArrayList_subList_25_SBTest {

    @Test
    public void testSubList() {
        // Arrange: create a COWArrayList with an empty backing list and populate it
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<String>());
        list.add("a");
        list.add("b");
        list.add("c");
        list.add("d");

        // Act: obtain a sub‑list covering elements at index 1 (inclusive) to 3 (exclusive)
        List<String> sub = list.subList(1, 3);

        // Assert: the sub‑list has the expected size and contents
        assertEquals("Sub‑list size should be 2", 2, sub.size());
        assertEquals("First element of sub‑list should be 'b'", "b", sub.get(0));
        assertEquals("Second element of sub‑list should be 'c'", "c", sub.get(1));

        // Modify the sub‑list and verify that the change is reflected in the original list
        sub.set(0, "x");
        assertEquals("After modification, original list element at index 1 should be 'x'",
                     "x", list.get(1));
        assertEquals("Sub‑list should reflect the modification", "x", sub.get(0));

        // Verify that modifications to the original list after sub‑list creation do not affect the sub‑list's view
        list.add("e"); // this triggers a copy‑on‑write, creating a new underlying list
        assertEquals("Original list now has size 5", 5, list.size());

        // The sub‑list should still reflect the snapshot taken before the copy‑on‑write
        assertEquals("Sub‑list size should remain 2 after original list mutation", 2, sub.size());
        assertEquals("Sub‑list first element should still be 'x'", "x", sub.get(0));
        assertEquals("Sub‑list second element should still be 'c'", "c", sub.get(1));
    }
}
