package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.net.URL;
import java.util.List;

/**
 * Test for {@link ConfigurationWatchList#buildClone()}.
 * The test verifies that the clone is a distinct instance with the same
 * configuration state (main URL, refresh period and watched files) and that
 * subsequent modifications to the original do not affect the clone.
 */
public class ConfigurationWatchList_buildClone_1_STest {

    @Test
    public void testBuildClone() throws Exception {
        // Prepare original ConfigurationWatchList
        ConfigurationWatchList original = new ConfigurationWatchList();

        // Main configuration URL
        URL mainUrl = new File("src/test/resources/logback-test.xml")
                .toURI().toURL();
        original.setMainURL(mainUrl);

        // Refresh period
        long refreshPeriod = 12_345L;
        original.setRefreshPeriod(refreshPeriod);

        // Add a watched file
        URL extraUrl = new File("src/test/resources/extra.xml")
                .toURI().toURL();
        original.addFile(extraUrl);

        // Build the clone
        ConfigurationWatchList clone = original.buildClone();

        // ---- Basic clone properties ----
        // The clone must be a different instance
        assertNotSame("Clone should be a different instance", original, clone);

        // The main URL must be equal
        assertEquals("Main URL should be copied", mainUrl, clone.getMainURL());

        // The refresh period must be equal
        assertEquals("Refresh period should be copied",
                refreshPeriod, clone.getRefreshPeriod());

        // The list of watched files must contain the same entry
        List<URL> cloneWatchList = clone.getFileWatchList();
        assertTrue("Clone should contain the extra URL",
                cloneWatchList.contains(extraUrl));

        // ---- Independence after cloning ----
        // Modify the original after cloning
        URL anotherUrl = new File("src/test/resources/another.xml")
                .toURI().toURL();
        original.addFile(anotherUrl);
        original.setRefreshPeriod(999L);

        // The clone must NOT reflect these changes
        assertFalse("Clone must not contain the newly added URL",
                clone.getFileWatchList().contains(anotherUrl));
        assertEquals("Clone's refresh period must remain unchanged",
                refreshPeriod, clone.getRefreshPeriod());
    }
}
