package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#emptyWatchLists()}.
 *
 * The original test used the package‑private methods {@code addFile(String)} and
 * {@code addURL(URL)} directly, which are not part of the public API and therefore
 * are omitted from the generated signature files used during compilation.  To keep
 * the test portable across different Logback versions we invoke those methods
 * via reflection.
 */
public class ConfigurationWatchList_emptyWatchLists_8_SBTest {

    @Test
    public void testEmptyWatchLists() throws Exception {
        // 1. Fresh instance – both internal lists are null → should be empty.
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        assertTrue("Both watch lists are null, should be reported as empty",
                watchList.emptyWatchLists());

        // 2. Add a file watch entry – fileWatchList becomes non‑empty → should be reported as not empty.
        invokeAddFile(watchList, "dummy.xml");
        assertFalse("After adding a file, watch list should not be empty",
                watchList.emptyWatchLists());

        // 3. New instance, add a URL watch entry – urlWatchList becomes non‑empty → should be reported as not empty.
        watchList = new ConfigurationWatchList();
        URL url = new URL("file:/dummy.xml");
        invokeAddURL(watchList, url);
        assertFalse("After adding a URL, watch list should not be empty",
                watchList.emptyWatchLists());

        // 4. Clear the URL watch list by creating a fresh instance again – should be empty again.
        watchList = new ConfigurationWatchList();
        assertTrue("A fresh instance after previous modifications should be empty again",
                watchList.emptyWatchLists());
    }

    /**
     * Calls the package‑private {@code addFile(String)} method via reflection.
     */
    private static void invokeAddFile(ConfigurationWatchList watchList, String fileName) throws Exception {
        Method m = ConfigurationWatchList.class.getDeclaredMethod("addFile", String.class);
        m.setAccessible(true);
        m.invoke(watchList, fileName);
    }

    /**
     * Calls the package‑private {@code addURL(URL)} method via reflection.
     */
    private static void invokeAddURL(ConfigurationWatchList watchList, URL url) throws Exception {
        Method m = ConfigurationWatchList.class.getDeclaredMethod("addURL", URL.class);
        m.setAccessible(true);
        m.invoke(watchList, url);
    }
}
