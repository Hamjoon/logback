package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link COWArrayList#addAll(java.util.Collection)}.
 */
public class COWArrayList_addAll_12_SBTest {

    @Test
    public void testAddAll() throws Exception {
        // create a fresh COWArrayList
        COWArrayList<String> list = new COWArrayList<>();

        // verify initial stale flag is false (via reflection)
        Field staleField = COWArrayList.class.getDeclaredField("stale");
        staleField.setAccessible(true);
        assertFalse("stale should be false before any modification", (boolean) staleField.get(list));

        // 1) add a non‑empty collection
        List<String> toAdd = Arrays.asList("alpha", "beta");
        boolean result = list.addAll(toAdd);

        // addAll should return true because the underlying list changed
        assertTrue("addAll should return true for non‑empty collection", result);
        // the elements must be present in the list
        assertThat(list, Matchers.contains("alpha", "beta"));
        // stale flag must now be true
        assertTrue("stale should be true after addAll", (boolean) staleField.get(list));

        // 2) add an empty collection – should return false but stale stays true
        boolean emptyResult = list.addAll(Collections.emptyList());
        assertFalse("addAll should return false for empty collection", emptyResult);
        // list content must be unchanged
        assertThat(list, Matchers.contains("alpha", "beta"));
        // stale flag must remain true
        assertTrue("stale should remain true after adding empty collection", (boolean) staleField.get(list));
    }
}
