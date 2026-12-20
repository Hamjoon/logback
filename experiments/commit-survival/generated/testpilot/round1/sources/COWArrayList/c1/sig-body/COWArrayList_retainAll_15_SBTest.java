package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Collection;
import java.util.Arrays;

public class COWArrayList_retainAll_15_SBTest {

    @Test
    public void testRetainAll() {
        // Create a spy so we can verify internal calls
        COWArrayList<String> list = Mockito.spy(new COWArrayList<String>());
        list.add("a");
        list.add("b");
        list.add("c");

        // First retainAll – collection removes one element
        Collection<String> retain = Arrays.asList("b", "c", "d");
        boolean changed = list.retainAll(retain);

        // markAsStale must have been invoked once
        Mockito.verify(list, Mockito.times(1)).markAsStale();

        // The method should report a change and the list should now contain only "b" and "c"
        assertTrue(changed);
        assertEquals(2, list.size());
        assertThat(list, Matchers.contains("b", "c"));

        // Second retainAll – collection is a superset, no change expected
        Collection<String> retainSuperset = Arrays.asList("b", "c");
        boolean changedAgain = list.retainAll(retainSuperset);

        // markAsStale should be invoked a second time
        Mockito.verify(list, Mockito.times(2)).markAsStale();

        // No modification, so false is returned and the list stays the same
        assertFalse(changedAgain);
        assertEquals(2, list.size());
        assertThat(list, Matchers.contains("b", "c"));
    }
}
