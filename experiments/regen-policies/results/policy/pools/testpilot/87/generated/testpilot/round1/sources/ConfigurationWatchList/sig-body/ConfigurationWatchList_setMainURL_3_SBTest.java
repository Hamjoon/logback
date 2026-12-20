package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;
import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#setMainURL(java.net.URL)}.
 * The test verifies that:
 * <ul>
 *   <li>When a {@code null} URL is supplied, the internal {@code mainURL}
 *       field is cleared and no watch is added.</li>
 *   <li>When a non‑null URL is supplied, the field is set and the
 *       {@code addAsFileToWatch} method is invoked exactly once with the same URL.</li>
 * </ul>
 */
public class ConfigurationWatchList_setMainURL_3_SBTest {

    @Test
    public void testSetMainURL() throws Exception {
        // Create a spy so we can verify internal method calls.
        ConfigurationWatchList watchList = Mockito.spy(new ConfigurationWatchList());

        // -------------------------------------------------
        // 1. Passing null – should clear the main URL and not add a watch.
        // -------------------------------------------------
        watchList.setMainURL(null);
        assertNull("mainURL should be null after setting null", watchList.getMainURL());
        // Verify that addAsFileToWatch was never invoked.
        Mockito.verify(watchList, Mockito.never())
               .addAsFileToWatch(Mockito.any(URL.class));

        // Reset interactions before the next scenario.
        Mockito.reset(watchList);

        // -------------------------------------------------
        // 2. Passing a non‑null URL – should store the URL and add a watch.
        // -------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit(); // clean up after the test
        URL testUrl = tempFile.toURI().toURL();

        watchList.setMainURL(testUrl);
        assertEquals("mainURL should be set to the supplied URL", testUrl, watchList.getMainURL());

        // Verify that addAsFileToWatch was called exactly once with the same URL.
        Mockito.verify(watchList, Mockito.times(1)).addAsFileToWatch(testUrl);
    }
}
