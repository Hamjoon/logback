package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class COWArrayList_removeAll_14_SBTest {

    @Test
    public void testRemoveAll() {
        // ----- scenario 1 : elements are actually removed -----
        COWArrayList<String> list = new COWArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // initially the list must not be stale
        assertFalse("List should not be stale before any mutation", list.isStale());

        Collection<String> toRemove = Arrays.asList("a", "c");
        boolean result = list.removeAll(toRemove);

        // removeAll should report that something was removed
        assertTrue("removeAll should return true when elements are removed", result);
        // only "b" must remain
        assertEquals("List should contain exactly one element after removal", 1, list.size());
        assertEquals("Remaining element should be 'b'", "b", list.get(0));
        // the stale flag must have been set by markAsStale()
        assertTrue("List must be marked as stale after removeAll", list.isStale());

        // ----- scenario 2 : nothing matches, but stale flag is still set -----
        COWArrayList<String> list2 = new COWArrayList<>();
        list2.add("x");
        assertFalse("Second list should start non‑stale", list2.isStale());

        boolean result2 = list2.removeAll(Collections.singleton("y"));

        // nothing was removed, so false is expected
        assertFalse("removeAll should return false when no elements are removed", result2);
        // markAsStale() is called unconditionally, so stale must be true now
        assertTrue("List must be marked as stale even when nothing is removed", list2.isStale());
        // content must be unchanged
        assertEquals("List size must stay unchanged when nothing is removed", 1, list2.size());
        assertEquals("The sole element must still be 'x'", "x", list2.get(0));
    }
}
