package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.io.File;
import java.net.URL;
import static org.junit.Assert.*;

public class ConfigurationWatchList_setMainURL_3_SBDTest {

    /**
     * A thin subclass that records whether {@code addAsFileToWatch} is invoked.
     */
    private static class RecordingWatchList extends ConfigurationWatchList {
        private URL addedUrl;

        @Override
        protected void addAsFileToWatch(URL url) {
            // Record the call – do **not** delegate to super to avoid side‑effects
            this.addedUrl = url;
        }

        URL getAddedUrl() {
            return addedUrl;
        }
    }

    @Test
    public void testSetMainURL() throws Exception {
        RecordingWatchList watchList = new RecordingWatchList();

        // 1️⃣  Passing a null URL – should store null and must NOT call addAsFileToWatch
        watchList.setMainURL(null);
        assertNull("mainURL should be null after setting null", watchList.getMainURL());
        assertNull("addAsFileToWatch must not be invoked for null URL", watchList.getAddedUrl());

        // 2️⃣  Passing a non‑null URL – should store the URL and invoke addAsFileToWatch exactly once
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        URL tempUrl = tempFile.toURI().toURL();

        watchList.setMainURL(tempUrl);
        assertEquals("mainURL must be the URL that was set", tempUrl, watchList.getMainURL());
        assertEquals("addAsFileToWatch must be called with the same URL", tempUrl, watchList.getAddedUrl());
    }
}
