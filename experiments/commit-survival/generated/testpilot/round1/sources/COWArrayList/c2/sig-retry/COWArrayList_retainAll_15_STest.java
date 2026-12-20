package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

// ch.qos.logback.core.util.COWArrayList
// public boolean retainAll(Collection<?> col)
public class COWArrayList_retainAll_15_STest {

    @Test
    public void testRetainAll() {
        // Prepare a list with three distinct elements.
        // COWArrayList does not provide a zero‑argument constructor, so we
        // initialise it with an empty mutable collection.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<String>());
        list.add("a");
        list.add("b");
        list.add("c");

        // Retain only elements that are also present in the supplied collection.
        List<String> retainCollection = Arrays.asList("b", "c", "d");
        boolean changed = list.retainAll(retainCollection);

        // The operation should report a change and the list should now contain only "b" and "c".
        assertTrue("retainAll should return true when the list is modified", changed);
        assertEquals("List size after retainAll should be 2", 2, list.size());
        assertThat("List contents after retainAll should be [b, c]", list, Matchers.contains("b", "c"));

        // Calling retainAll with a collection that already matches the list should not modify it.
        boolean changedAgain = list.retainAll(Arrays.asList("b", "c"));
        assertFalse("retainAll should return false when no modification occurs", changedAgain);
        assertEquals("List size should remain 2", 2, list.size());
        assertThat("List contents should remain [b, c]", list, Matchers.contains("b", "c"));
    }
}
