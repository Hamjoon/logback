package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link COWArrayList#addAll(Collection)}.
 *
 * The original test relied on a no‑arg constructor and an {@code isStale()}
 * method that are not present in the current version of {@code COWArrayList}.
 * This fixed version uses the available constructor that accepts an initial
 * collection and removes the stale‑state assertions, keeping the essential
 * verification of {@code addAll}.
 */
public class COWArrayList_addAll_12_SBTest {

    @Test
    public void testAddAll() {
        // create an empty COWArrayList using the constructor that accepts a collection
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        // 1) add a non‑empty collection
        Collection<String> toAdd = Arrays.asList("alpha", "beta");
        boolean result = list.addAll(toAdd);

        // the method must return true because the underlying list changed
        assertTrue("addAll should return true when elements are added", result);
        // the list must now contain the added elements (order is not important)
        assertThat("List should contain the added elements", list, containsInAnyOrder("alpha", "beta"));

        // 2) add an empty collection
        Collection<String> empty = Collections.emptyList();
        boolean emptyResult = list.addAll(empty);

        // underlying list does not change, so addAll must return false
        assertFalse("addAll should return false when the collection is empty", emptyResult);
        // the list must still contain the previously added elements
        assertEquals("List size should remain unchanged after adding an empty collection", 2, list.size());
        assertThat("List should still contain the original elements", list, containsInAnyOrder("alpha", "beta"));
    }
}
