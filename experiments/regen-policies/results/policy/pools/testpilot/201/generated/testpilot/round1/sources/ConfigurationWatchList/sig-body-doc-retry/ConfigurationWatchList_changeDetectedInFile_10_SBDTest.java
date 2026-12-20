package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

/**
 * Tests for {@link ConfigurationWatchList#changeDetectedInFile()}.
 */
public class ConfigurationWatchList_changeDetectedInFile_10_SBDTest {

    @Test
    public void testChangeDetectedInFile() throws IOException {
        // Create a temporary file and write some initial content.
        File tempFile = File.createTempFile("watchlist", ".txt");
        tempFile.deleteOnExit();
        Files.write(tempFile.toPath(), "initial".getBytes(), StandardOpenOption.TRUNCATE_EXISTING);

        // Initialise the watch list with a Context and add the temporary file.
        Context context = new ContextBase();
        ConfigurationWatchList watchList = new ConfigurationWatchList(context);
        // The API in the version used by the tests provides an overload that accepts a
        // String path, so we use that to avoid compile‑time issues with a missing
        // addFile(File) method.
        watchList.addFile(tempFile.getAbsolutePath());

        // No change has happened yet – the method should return null.
        assertNull("No change should be detected initially", watchList.changeDetectedInFile());

        // Modify the file so that its last‑modified timestamp changes.
        // (Appending a byte guarantees a modification on most platforms.)
        Files.write(tempFile.toPath(), "more".getBytes(), StandardOpenOption.APPEND);
        // Ensure the timestamp is definitely newer than the one stored in the watch list.
        long newerTimestamp = System.currentTimeMillis() + 2000;
        assertTrue("Unable to set newer timestamp on temp file", tempFile.setLastModified(newerTimestamp));

        // Now the watch list should detect the change and return the file.
        File changed = watchList.changeDetectedInFile();
        assertNotNull("A changed file should be reported", changed);
        assertEquals("The reported file should be the one we modified",
                tempFile.getAbsolutePath(), changed.getAbsolutePath());

        // Subsequent call should return null because the internal timestamp was updated.
        assertNull("After detection, no further change should be reported", watchList.changeDetectedInFile());
    }
}
