package ch.qos.logback.core.util;

import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_indexOf_21_SBTest {

    @Test
    public void testIndexOf() {
        // Create a COWArrayList and populate it with some values, including duplicates and a null.
        // COWArrayList does not have a zero‑argument constructor, so we provide an underlying list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        list.add("alpha");
        list.add("beta");
        list.add(null);
        list.add("gamma");
        list.add("beta"); // duplicate

        // Verify that indexOf returns the index of the first occurrence.
        assertEquals("First occurrence of \"alpha\" should be at index 0", 0, list.indexOf("alpha"));
        assertEquals("First occurrence of \"beta\" should be at index 1", 1, list.indexOf("beta"));
        assertEquals("First occurrence of \"gamma\" should be at index 3", 3, list.indexOf("gamma"));

        // Verify that indexOf correctly handles null.
        assertEquals("Null element should be found at index 2", 2, list.indexOf(null));

        // Verify that a non‑present element yields -1.
        assertEquals("Non‑existent element should return -1", -1, list.indexOf("delta"));

        // Ensure that calling indexOf does not modify the list (size stays the same).
        int sizeBefore = list.size();
        list.indexOf("beta");
        assertEquals("Calling indexOf must not change the list size", sizeBefore, list.size());

        // Verify that after removing the first occurrence, indexOf reflects the new position.
        list.remove("alpha"); // removes element at index 0
        assertEquals("After removal, \"beta\" should now be at index 0", 0, list.indexOf("beta"));
        assertEquals("After removal, null should now be at index 1", 1, list.indexOf(null));
    }
}
