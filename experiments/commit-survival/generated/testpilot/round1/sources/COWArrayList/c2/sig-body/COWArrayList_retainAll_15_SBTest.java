package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link COWArrayList#retainAll(java.util.Collection)}.
 */
public class COWArrayList_retainAll_15_SBTest {

    @Test
    public void testRetainAll() {
        // Prepare a COWArrayList with three elements.
        COWArrayList<Integer> original = new COWArrayList<>();
        original.add(1);
        original.add(2);
        original.add(3);

        // Spy on the instance so we can verify that markAsStale() is invoked.
        COWArrayList<Integer> list = Mockito.spy(original);

        // Collection that retains only 2 and 3 (1 should be removed).
        Collection<Integer> retain = Arrays.asList(2, 3, 4);

        // First call – the list changes, so retainAll should return true.
        boolean changedFirst = list.retainAll(retain);
        assertTrue("retainAll should report a change on first call", changedFirst);
        assertThat("List should contain only the retained elements after first call",
                list, Matchers.contains(2, 3));

        // Second call – the list is already reduced to the retained elements,
        // so retainAll should return false (no modification).
        boolean changedSecond = list.retainAll(retain);
        assertFalse("retainAll should report no change when called with the same collection", changedSecond);
        assertThat("List should remain unchanged after second call",
                list, Matchers.contains(2, 3));

        // Verify that markAsStale() was called exactly once per retainAll invocation.
        Mockito.verify(list, Mockito.times(2)).markAsStale();
    }
}
