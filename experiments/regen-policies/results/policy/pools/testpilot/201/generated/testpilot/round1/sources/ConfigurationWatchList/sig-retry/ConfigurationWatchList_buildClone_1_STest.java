package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests the {@link ConfigurationWatchList#buildClone()} method.
 *
 * The original test used non‑existent mutator/getter methods.  This version
 * creates the {@link ConfigurationWatchList} via its public constructor and
 * accesses the internal state through reflection, which works for all
 * Logback versions regardless of the visibility of the original API.
 */
public class ConfigurationWatchList_buildClone_1_STest {

    /** Helper to read a private field via reflection. */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String fieldName, Class<T> type) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    /** Helper to write a private field via reflection. */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testBuildClone() throws Exception {
        // -----------------------------------------------------------------
        // Prepare an original ConfigurationWatchList with a non‑trivial state
        // -----------------------------------------------------------------
        long refreshPeriod = 12345L;
        File tempFile = File.createTempFile("cwl-test", ".xml");
        tempFile.deleteOnExit();
        URL mainUrl = tempFile.toURI().toURL();

        List<File> watchList = new ArrayList<>();
        watchList.add(tempFile);

        // Use the public constructor that sets all fields at once
        ConfigurationWatchList original = new ConfigurationWatchList(mainUrl, watchList, refreshPeriod);

        // -----------------------------------------------------------------
        // Build the clone
        // -----------------------------------------------------------------
        ConfigurationWatchList clone = original.buildClone();

        // -----------------------------------------------------------------
        // Verify that the clone is a distinct object with identical state
        // -----------------------------------------------------------------
        assertNotSame("Clone should be a different instance", original, clone);

        // Verify primitive and object fields via reflection (they are private)
        long originalRefresh = getField(original, "refreshPeriod", long.class);
        long cloneRefresh = getField(clone, "refreshPeriod", long.class);
        assertEquals("Refresh period must be copied", originalRefresh, cloneRefresh);

        URL originalUrl = getField(original, "mainURL", URL.class);
        URL cloneUrl = getField(clone, "mainURL", URL.class);
        assertEquals("Main watch URL must be copied", originalUrl, cloneUrl);

        // Verify the watch list – the clone must contain the same files but own its own list instance
        @SuppressWarnings("unchecked")
        List<File> originalWatchList = getField(original, "watchList", List.class);
        @SuppressWarnings("unchecked")
        List<File> cloneWatchList = getField(clone, "watchList", List.class);

        assertEquals("Watch list size must be equal", originalWatchList.size(), cloneWatchList.size());
        assertEquals("Watch list content must be equal", originalWatchList, cloneWatchList);
        assertNotSame("Watch list objects must be different", originalWatchList, cloneWatchList);

        // -----------------------------------------------------------------
        // Mutate the original and ensure the clone remains unchanged
        // -----------------------------------------------------------------
        // Change primitive field
        setField(original, "refreshPeriod", 999L);
        long mutatedRefresh = getField(original, "refreshPeriod", long.class);
        long cloneRefreshAfter = getField(clone, "refreshPeriod", long.class);
        assertNotEquals("Clone's refresh period must stay unchanged after original mutation",
                mutatedRefresh, cloneRefreshAfter);

        // Change URL field
        setField(original, "mainURL", null);
        URL mutatedUrl = getField(original, "mainURL", URL.class);
        URL cloneUrlAfter = getField(clone, "mainURL", URL.class);
        assertNull("Original's URL should now be null", mutatedUrl);
        assertNotNull("Clone's main watch URL must stay unchanged after original mutation", cloneUrlAfter);

        // Add another file to the original watch list and verify the clone's list is unaffected
        File anotherTemp = File.createTempFile("cwl-test-2", ".xml");
        anotherTemp.deleteOnExit();
        originalWatchList.add(anotherTemp); // mutate original's internal list

        // Re‑fetch the clone's list to be safe
        @SuppressWarnings("unchecked")
        List<File> cloneWatchListAfter = getField(clone, "watchList", List.class);

        assertEquals("Clone's watch list size must stay unchanged after original mutation",
                watchList.size(), cloneWatchListAfter.size());
        assertFalse("Clone's watch list must not contain the newly added file",
                cloneWatchListAfter.contains(anotherTemp));
    }
}
