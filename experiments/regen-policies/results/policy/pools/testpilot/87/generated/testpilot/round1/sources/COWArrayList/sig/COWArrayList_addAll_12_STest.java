package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link COWArrayList#addAll(java.util.Collection)}.
 */
public class COWArrayList_addAll_12_STest {

    @Test
    public void testAddAll() {
        // 1. Normal addition of a non‑empty collection
        COWArrayList<String> list = new COWArrayList<>();
        list.add("first");
        List<String> toAdd = Arrays.asList("second", "third");
        boolean changed = list.addAll(toAdd);
        assertTrue("addAll should report a change when elements are added", changed);
        assertEquals("List size should reflect added elements", 3, list.size());
        assertThat("Elements must be in insertion order", list,
                Matchers.contains("first", "second", "third"));

        // 2. Adding an empty collection must not modify the list and must return false
        boolean unchanged = list.addAll(Collections.emptyList());
        assertFalse("addAll should return false when the supplied collection is empty", unchanged);
        assertEquals("List size must stay unchanged after adding empty collection", 3, list.size());

        // 3. Null argument must throw NullPointerException
        try {
            list.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
