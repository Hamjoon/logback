package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Tests the deprecated {@code changeDetected()} method of {@link ConfigurationWatchList}.
 * The method should delegate to {@code changeDetectedInFile()} and return the file that
 * has been modified since the last check.
 */
public class ConfigurationWatchList_changeDetected_9_SBDTest {

    @Test
    public void testChangeDetected() throws IOException, InterruptedException {
        // Create a temporary file that will act as a configuration file.
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();

        // Write initial content.
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("<configuration>initial</configuration>");
        }

        // Initialise the watch list and register the temporary file.
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        // The API provides an overload that accepts a String path; use it to avoid the missing addFile(File) method.
        watchList.addFile(tempFile.getAbsolutePath());

        // No change should be detected immediately after registration.
        assertNull("No change should be reported before the file is modified",
                watchList.changeDetected());

        // Ensure the file system registers a different modification time.
        Thread.sleep(1100);

        // Modify the file content.
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("<configuration>modified</configuration>");
        }

        // Now the watch list should detect the change and return the file.
        File changed = watchList.changeDetected();
        assertNotNull("The changed file should be reported", changed);
        assertEquals("The reported file should be the temporary file we modified",
                tempFile.getAbsolutePath(), changed.getAbsolutePath());
    }
}
