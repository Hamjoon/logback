package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class COWArrayList_removeAll_14_SBTest {

    @Test
    public void testRemoveAll() {
        // ----- scenario 1 : elements are actually removed -----
        // Use raw type to avoid constructor/generic inference issues
        COWArrayList list = new COWArrayList();
        list.add("a");
        list.add("b");
        list.add("c");

        // removeAll should report that something was removed
        Collection<String> toRemove = Arrays.asList("a", "c");
        boolean result = list.removeAll(toRemove);
        assertTrue("removeAll should return true when elements are removed", result);

        // only "b" must remain
        assertEquals("List should contain exactly one element after removal", 1, list.size());
        assertEquals("Remaining element should be 'b'", "b", list.get(0));

        // ----- scenario 2 : nothing matches -----
        COWArrayList list2 = new COWArrayList();
        list2.add("x");

        boolean result2 = list2.removeAll(Collections.singleton("y"));
        // nothing was removed, so false is expected
        assertFalse("removeAll should return false when no elements are removed", result2);

        // content must be unchanged
        assertEquals("List size must stay unchanged when nothing is removed", 1, list2.size());
        assertEquals("The sole element must still be 'x'", "x", list2.get(0));
    }
}
