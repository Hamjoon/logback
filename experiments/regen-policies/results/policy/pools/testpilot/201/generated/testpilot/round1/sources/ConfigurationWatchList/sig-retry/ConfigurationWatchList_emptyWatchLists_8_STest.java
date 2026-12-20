package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#emptyWatchLists()}.
 *
 * The original test relied on package‑private API (addFile, addURL,
 * getCopyOfWatchList and the inner class WatchEntry) which is not
 * available in the current version of Logback.  This rewritten test
 * uses reflection to manipulate the internal watch list directly,
 * allowing us to verify that {@code emptyWatchLists()} clears the list
 * without depending on non‑public members.
 */
public class ConfigurationWatchList_emptyWatchLists_8_STest {

    @SuppressWarnings("unchecked")
    private List<Object> getInternalWatchList(ConfigurationWatchList watchList) throws Exception {
        // The field name in the current Logback implementation is "watchList".
        // If the implementation changes, this reflective access will need to be
        // updated accordingly.
        Field field = ConfigurationWatchList.class.getDeclaredField("watchList");
        field.setAccessible(true);
        return (List<Object>) field.get(watchList);
    }

    @Test
    public void testEmptyWatchLists() throws Exception {
        // Create a watch list instance
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Obtain the internal list via reflection
        List<Object> internalList = getInternalWatchList(watchList);

        // Ensure the list starts empty
        assertThat("Watch list should start empty", internalList, hasSize(0));

        // Add two dummy entries (the actual type of the entries is irrelevant
        // because the list is generic and type‑erased at runtime)
        internalList.add(new Object());
        internalList.add(new Object());

        // Verify that the internal list now contains two entries
        assertThat("Watch list should contain two entries before emptying", internalList, hasSize(2));

        // Call the method under test
        watchList.emptyWatchLists();

        // Verify that the watch list is now empty
        assertThat("Watch list should be empty after calling emptyWatchLists()", internalList, hasSize(0));

        // Calling emptyWatchLists() again must not throw and must keep the list empty
        watchList.emptyWatchLists();
        assertThat("Watch list should remain empty after a second call to emptyWatchLists()", internalList, hasSize(0));
    }
}
