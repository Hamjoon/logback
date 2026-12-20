package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;
import java.util.Arrays;
import org.mockito.Mockito;

/**
 * Fixed test for {@link COWArrayList#retainAll(java.util.Collection)}.
 *
 * <p>The original test tried to instantiate {@code COWArrayList} with a no‑arg
 * constructor (which does not exist) and verified a private method
 * {@code markAsStale()}. Both issues are corrected:</p>
 *
 * <ul>
 *   <li>Instantiate the list using the required {@code String[]} argument
 *       (an empty array is sufficient because we add elements later).</li>
 *   <li>Remove verification of the private {@code markAsStale()} method – it
 *       cannot be accessed from the test code. The behaviour of {@code retainAll}
 *       is still fully verified via its return value and the resulting list
 *       contents.</li>
 * </ul>
 */
public class COWArrayList_retainAll_15_SBTest {

    @Test
    public void testRetainAll() {
        // Create a spy (optional – kept in case future verifications are added)
        COWArrayList<String> list = Mockito.spy(new COWArrayList<>(new String[0]));
        list.add("a");
        list.add("b");
        list.add("c");

        // First retainAll – collection removes one element ("a")
        Collection<String> retain = Arrays.asList("b", "c", "d");
        boolean changed = list.retainAll(retain);

        // The method should report a change and the list should now contain only "b" and "c"
        assertTrue(changed);
        assertEquals(2, list.size());
        assertThat(list, Matchers.contains("b", "c"));

        // Second retainAll – collection is a superset, no change expected
        Collection<String> retainSuperset = Arrays.asList("b", "c");
        boolean changedAgain = list.retainAll(retainSuperset);

        // No modification, so false is returned and the list stays the same
        assertFalse(changedAgain);
        assertEquals(2, list.size());
        assertThat(list, Matchers.contains("b", "c"));
    }
}
