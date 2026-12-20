package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class ConfigurationWatchList_changeDetectedInFile_10_SBTest {

    @Test
    public void testChangeDetectedInFile() throws Exception {
        // 1. Create a temporary file and set a known modification time.
        File tempFile = File.createTempFile("cwlTest", ".txt");
        tempFile.deleteOnExit();

        long initialModTime = System.currentTimeMillis();
        assertTrue("Unable to set initial lastModified", tempFile.setLastModified(initialModTime));

        // 2. Initialise the ConfigurationWatchList and register the file.
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        watchList.addFile(tempFile.getAbsolutePath());

        // 3. No change yet – the method must return null.
        assertNull("Should be no change on first check", watchList.changeDetectedInFile());

        // 4. Change the file's lastModified timestamp.
        long laterModTime = initialModTime + 2000; // +2 seconds
        assertTrue("Unable to update lastModified", tempFile.setLastModified(laterModTime));

        // 5. The change should now be detected and the file returned.
        File changed = watchList.changeDetectedInFile();
        assertNotNull("Change should be detected", changed);
        assertEquals("Returned file should be the one we modified",
                tempFile.getAbsolutePath(), changed.getAbsolutePath());

        // 6. Subsequent call should return null because the internal list was updated.
        assertNull("After detection, no further change should be reported", watchList.changeDetectedInFile());
    }
}
