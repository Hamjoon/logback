package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import java.io.File;

/**
 * Tests for {@link ConfigurationWatchList#changeDetected()}.
 */
public class ConfigurationWatchList_changeDetected_7_SBTest {

    @Test
    public void testChangeDetected() throws Exception {
        // Create a temporary file that will be watched.
        File tempFile = File.createTempFile("cwl-test", ".tmp");
        tempFile.deleteOnExit();

        // Initialise the watch list and add the temporary file.
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        // The API accepts a file name (String) rather than a File instance.
        watchList.addFile(tempFile.getAbsolutePath()); // records current lastModified

        // No change should be detected immediately after registration.
        assertThat("No modification yet – changeDetected should be false",
                watchList.changeDetected(), is(false));

        // Touch the file to change its last‑modified timestamp.
        long newTimestamp = System.currentTimeMillis() + 10_000L;
        boolean touched = tempFile.setLastModified(newTimestamp);
        assertTrue("Failed to modify the temporary file's timestamp", touched);

        // Now the watch list must report a change.
        assertThat("File timestamp changed – changeDetected should be true",
                watchList.changeDetected(), is(true));
    }
}
