package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collection;
import java.util.ArrayList;

/**
 * Tests for {@link COWArrayList#retainAll(Collection)}.
 */
public class COWArrayList_retainAll_15_STest {

    @Test
    public void testRetainAll() {
        // Prepare a COWArrayList with three distinct elements.
        // COWArrayList does not provide a no‑arg constructor, so we initialise it with an empty backing list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());
        list.add("a");
        list.add("b");
        list.add("c");

        // Retain a collection that contains a subset of the list plus an extra element.
        Collection<String> retainSubset = Arrays.asList("b", "c", "d");
        boolean changed = list.retainAll(retainSubset);

        // The operation should report a change and the list should now contain only the retained elements.
        assertTrue("retainAll should return true when the list is modified", changed);
        assertEquals("List size after retainAll should be 2", 2, list.size());
        assertThat("List contents after retainAll should be [b, c]",
                list, Matchers.contains("b", "c"));

        // Calling retainAll with a collection that exactly matches the current contents must not modify the list.
        Collection<String> sameAsCurrent = Arrays.asList("b", "c");
        boolean unchanged = list.retainAll(sameAsCurrent);
        assertFalse("retainAll should return false when the list is not modified", unchanged);
        assertEquals("List size should remain 2 after a no‑op retainAll", 2, list.size());
        assertThat("List contents should remain unchanged after a no‑op retainAll",
                list, Matchers.contains("b", "c"));
    }
}
