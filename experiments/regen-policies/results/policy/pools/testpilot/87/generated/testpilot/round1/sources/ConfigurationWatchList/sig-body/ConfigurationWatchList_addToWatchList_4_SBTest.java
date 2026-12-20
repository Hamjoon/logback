package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.MalformedURLException;

/**
 * Tests for {@link ConfigurationWatchList#addToWatchList(java.net.URL)}.
 * The method simply delegates to {@code addAsFileToWatch(URL)}.
 * We verify that delegation occurs with the exact URL instance supplied.
 */
public class ConfigurationWatchList_addToWatchList_4_SBTest {

    /**
     * A concrete subclass that records the URL passed to {@code addAsFileToWatch}.
     */
    private static class RecordingConfigurationWatchList extends ConfigurationWatchList {
        private URL recordedUrl;

        @Override
        protected void addAsFileToWatch(URL url) {
            this.recordedUrl = url;
        }

        URL getRecordedUrl() {
            return recordedUrl;
        }
    }

    @Test
    public void testAddToWatchList() throws MalformedURLException {
        // Arrange: create a URL and a watch‑list instance that records the call.
        URL testUrl = new URL("file:/tmp/test-config.xml");
        RecordingConfigurationWatchList watchList = new RecordingConfigurationWatchList();

        // Act: invoke the method under test.
        watchList.addToWatchList(testUrl);

        // Assert: the protected delegate method was called with the same URL.
        assertNotNull("The delegate method should have been called", watchList.getRecordedUrl());
        assertSame("The URL passed to addToWatchList must be forwarded unchanged",
                testUrl, watchList.getRecordedUrl());
    }
}
