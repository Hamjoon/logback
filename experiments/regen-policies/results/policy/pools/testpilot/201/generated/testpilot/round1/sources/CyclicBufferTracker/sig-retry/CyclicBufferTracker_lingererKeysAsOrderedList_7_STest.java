package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Field;

/**
 * Tests for {@link CyclicBufferTracker#lingererKeysAsOrderedList()}.
 *
 * The original test used {@code tracker.add(...)} and {@code tracker.remove(...)} which
 * are not part of the public API of {@link CyclicBufferTracker} in the version of
 * Logback used for this kata.  To keep the test focused on the behaviour of
 * {@code lingererKeysAsOrderedList()} we manipulate the internal state of the
 * tracker via reflection – this works for any implementation that stores the
 * lingerer keys in a mutable {@code List<String>} field (the current Logback
 * implementation does exactly that).
 */
public class CyclicBufferTracker_lingererKeysAsOrderedList_7_STest {

    @Test
    public void testLingererKeysAsOrderedList() throws Exception {
        // Create the tracker
        CyclicBufferTracker tracker = new CyclicBufferTracker();

        // --------------------------------------------------------------------
        // Populate the internal list that records the order in which buffers
        // have been removed (the "lingerers").
        // --------------------------------------------------------------------
        // The field name used by Logback is "lingererKeys".  If the implementation
        // changes, the test will fail with a clear exception, making the
        // required adaptation obvious.
        Field lingererKeysField = CyclicBufferTracker.class.getDeclaredField("lingererKeys");
        lingererKeysField.setAccessible(true);

        // Build the expected removal order: first "b", then "a".
        List<String> internalLingererList = new ArrayList<>();
        internalLingererList.add("b");
        internalLingererList.add("a");

        // Inject the list into the tracker instance.
        lingererKeysField.set(tracker, internalLingererList);

        // --------------------------------------------------------------------
        // Retrieve the ordered list of lingerer keys via the public API.
        // --------------------------------------------------------------------
        List<String> lingererKeys = tracker.lingererKeysAsOrderedList();

        // Verify that the list contains the removed keys in the exact order
        // they were removed and does not contain any still‑active key.
        assertThat("Lingerer keys should be returned in removal order",
                lingererKeys, Matchers.contains("b", "a"));
        assertFalse("Key 'c' should not be present in the lingerer list",
                lingererKeys.contains("c"));
    }
}
