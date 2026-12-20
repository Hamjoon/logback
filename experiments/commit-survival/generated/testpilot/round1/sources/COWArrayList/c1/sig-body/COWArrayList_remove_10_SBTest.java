package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class COWArrayList_remove_10_SBTest {

    @Test
    public void testRemove() {
        // ----- scenario 1: element is present -----
        COWArrayList<String> list = new COWArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // initially the list should not be marked as stale
        assertFalse("List should not be stale before any mutation", list.isStale());

        // remove an existing element
        boolean removed = list.remove("b");
        assertTrue("remove(Object) must return true when the element is present", removed);
        assertThat("Removed element must no longer be present", list, Matchers.not(Matchers.hasItem("b")));
        assertEquals("Size must shrink after successful removal", 2, list.size());

        // markAsStale() is called unconditionally, so the list must now be stale
        assertTrue("List must be marked as stale after remove()", list.isStale());

        // ----- scenario 2: element is absent -----
        COWArrayList<String> list2 = new COWArrayList<>();
        list2.add("x");
        list2.add("y");

        assertFalse("Second list should start non‑stale", list2.isStale());

        // attempt to remove a non‑existing element
        boolean notRemoved = list2.remove("z");
        assertFalse("remove(Object) must return false when the element is absent", notRemoved);
        assertEquals("Size must stay unchanged when removal fails", 2, list2.size());

        // even when removal fails, markAsStale() is still invoked
        assertTrue("List must be marked as stale even when removal fails", list2.isStale());
    }
}
