package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public class ConfigurationWatchList_changeDetected_7_SBTest {

    @Test
    public void testChangeDetected() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a temporary file that will be watched
        // -----------------------------------------------------------------
        File tempFile = Files.createTempFile("cwl-test", ".txt").toFile();
        tempFile.deleteOnExit();

        // -----------------------------------------------------------------
        // Create a ConfigurationWatchList instance (no‑arg constructor)
        // -----------------------------------------------------------------
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // -----------------------------------------------------------------
        // Inject the internal lists (fileWatchList & lastModifiedList) via reflection
        // -----------------------------------------------------------------
        Field fileWatchListField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        fileWatchListField.setAccessible(true);
        List<File> fileWatchList = new ArrayList<>();
        fileWatchList.add(tempFile);
        fileWatchListField.set(watchList, fileWatchList);

        Field lastModifiedListField = ConfigurationWatchList.class.getDeclaredField("lastModifiedList");
        lastModifiedListField.setAccessible(true);
        List<Long> lastModifiedList = new ArrayList<>();
        lastModifiedList.add(tempFile.lastModified());
        lastModifiedListField.set(watchList, lastModifiedList);

        // -----------------------------------------------------------------
        // 1) No change yet – changeDetected() must return false
        // -----------------------------------------------------------------
        assertFalse("changeDetected should be false when file has not changed",
                watchList.changeDetected());

        // -----------------------------------------------------------------
        // 2) Modify the file's timestamp and verify changeDetected() returns true
        // -----------------------------------------------------------------
        // Ensure the timestamp really changes (add 2 seconds)
        long newTimestamp = System.currentTimeMillis() + 2000;
        assertTrue("Unable to set new last-modified time on temp file",
                tempFile.setLastModified(newTimestamp));

        // The stored last-modified value is still the old one, so changeDetected() should be true
        assertTrue("changeDetected should be true after the file's lastModified changes",
                watchList.changeDetected());

        // -----------------------------------------------------------------
        // 3) Verify that an empty watch list also returns false
        // -----------------------------------------------------------------
        // Clear the internal lists
        fileWatchList.clear();
        lastModifiedList.clear();

        assertFalse("changeDetected should be false when no files are being watched",
                watchList.changeDetected());
    }
}
