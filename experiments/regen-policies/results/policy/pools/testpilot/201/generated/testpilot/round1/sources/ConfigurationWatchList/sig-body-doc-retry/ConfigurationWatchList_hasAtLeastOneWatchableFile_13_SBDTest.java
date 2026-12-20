package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#hasAtLeastOneWatchableFile()}.
 */
public class ConfigurationWatchList_hasAtLeastOneWatchableFile_13_SBDTest {

    @Test
    public void testHasAtLeastOneWatchableFile() throws IOException {
        // Create a fresh ConfigurationWatchList instance.
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Initially there are no watchable files.
        assertFalse("Watch list should be empty initially",
                watchList.hasAtLeastOneWatchableFile());

        // Create a temporary file to act as a watchable configuration file.
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();

        // Add the temporary file to the watch list.
        // The public API for adding a file may have changed across Logback versions,
        // so we use reflection to manipulate the internal list directly.
        try {
            Field fileListField = ConfigurationWatchList.class.getDeclaredField("fileList");
            fileListField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<File> fileList = (List<File>) fileListField.get(watchList);
            fileList.add(tempFile);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to add file to ConfigurationWatchList via reflection: " + e);
        }

        // Now the watch list should report that it has at least one watchable file.
        assertTrue("Watch list should contain a watchable file after adding one",
                watchList.hasAtLeastOneWatchableFile());
    }
}
