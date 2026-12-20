package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link ConfigurationWatchList#changeDetectedInFile()}.
 */
public class ConfigurationWatchList_changeDetectedInFile_10_SDTest {

    @Test
    public void testChangeDetectedInFile() throws IOException {
        // ----- set up a temporary file -------------------------------------------------
        Path tempDir = Files.createTempDirectory("cwlTest");
        File configFile = Files.createTempFile(tempDir, "logback", ".xml").toFile();

        // write initial content
        try (PrintWriter pw = new PrintWriter(configFile)) {
            pw.println("<configuration></configuration>");
        }

        // ----- create the watch list and register the file ----------------------------
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        // ConfigurationWatchList does not have addFile(File); use the String overload instead
        watchList.addFile(configFile.getAbsolutePath());

        // No change should be reported immediately after registration
        assertNull("No change should be detected right after registration",
                watchList.changeDetectedInFile());

        // ----- modify the file ---------------------------------------------------------
        // Sleep a little to ensure the file system registers a different timestamp
        try {
            Thread.sleep(1100);
        } catch (InterruptedException ignored) {
        }
        try (PrintWriter pw = new PrintWriter(configFile)) {
            pw.println("<configuration><appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/></configuration>");
        }

        // The watch list should now detect the change and return the file
        File changed = watchList.changeDetectedInFile();
        assertNotNull("A change should be detected after the file is modified", changed);
        assertEquals("The changed file reported should be the one we modified", configFile, changed);

        // Subsequent call without further modifications should return null again
        assertNull("After reporting the change, no further change should be detected",
                watchList.changeDetectedInFile());

        // Clean up temporary files
        configFile.delete();
        tempDir.toFile().delete();
    }
}
