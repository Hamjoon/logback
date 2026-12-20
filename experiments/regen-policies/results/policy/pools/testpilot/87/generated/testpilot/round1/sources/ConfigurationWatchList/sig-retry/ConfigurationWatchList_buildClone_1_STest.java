package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;

/**
 * Test for {@link ConfigurationWatchList#buildClone()}.
 * The test verifies that the clone is a distinct instance with the same
 * configuration state (main URL, refresh period and watched files) and that
 * subsequent modifications to the original do not affect the clone.
 *
 * The test uses reflection because the {@code ConfigurationWatchList} API
 * (setter/getter methods) may vary between Logback versions. By accessing the
 * underlying fields directly we ensure the test works with any version that
 * provides the expected private fields.
 */
public class ConfigurationWatchList_buildClone_1_STest {

    /** Helper to set a private field via reflection. */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Helper to get a private field via reflection. */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    @Test
    public void testBuildClone() throws Exception {
        // -------------------------------------------------
        // Prepare original ConfigurationWatchList via reflection
        // -------------------------------------------------
        ConfigurationWatchList original = new ConfigurationWatchList();

        // Main configuration URL
        URL mainUrl = new File("src/test/resources/logback-test.xml")
                .toURI().toURL();
        setField(original, "mainURL", mainUrl);

        // Refresh period
        long refreshPeriod = 12_345L;
        setField(original, "refreshPeriod", refreshPeriod);

        // Add a watched file (directly manipulate the list)
        @SuppressWarnings("unchecked")
        List<URL> originalWatchList = getField(original, "fileWatchList");
        originalWatchList.add(new File("src/test/resources/extra.xml")
                .toURI().toURL());

        // -------------------------------------------------
        // Build the clone
        // -------------------------------------------------
        ConfigurationWatchList clone = original.buildClone();

        // ---- Basic clone properties ----
        // The clone must be a different instance
        assertNotSame("Clone should be a different instance", original, clone);

        // The main URL must be equal
        URL cloneMainUrl = getField(clone, "mainURL");
        assertEquals("Main URL should be copied", mainUrl, cloneMainUrl);

        // The refresh period must be equal
        long cloneRefreshPeriod = getField(clone, "refreshPeriod");
        assertEquals("Refresh period should be copied", refreshPeriod, cloneRefreshPeriod);

        // The list of watched files must contain the same entry
        @SuppressWarnings("unchecked")
        List<URL> cloneWatchList = getField(clone, "fileWatchList");
        URL extraUrl = new File("src/test/resources/extra.xml")
                .toURI().toURL();
        assertTrue("Clone should contain the extra URL", cloneWatchList.contains(extraUrl));

        // ---- Independence after cloning ----
        // Modify the original after cloning
        URL anotherUrl = new File("src/test/resources/another.xml")
                .toURI().toURL();
        originalWatchList.add(anotherUrl);
        setField(original, "refreshPeriod", 999L);

        // The clone must NOT reflect these changes
        assertFalse("Clone must not contain the newly added URL",
                cloneWatchList.contains(anotherUrl));
        assertEquals("Clone's refresh period must remain unchanged",
                refreshPeriod, getField(clone, "refreshPeriod"));
    }
}
