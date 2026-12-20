package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

/**
 * Tests the deprecated {@code changeDetected()} method of {@link ConfigurationWatchList}.
 * The test verifies that:
 * <ul>
 *   <li>No change is reported immediately after start.</li>
 *   <li>A modification of a watched file is detected and the file is returned.</li>
 *   <li>Subsequent calls without further modifications return {@code null}.</li>
 * </ul>
 */
public class ConfigurationWatchList_changeDetected_9_SDTest {

    @Test
    public void testChangeDetected() throws IOException, InterruptedException {
        // ----- 1. Prepare a temporary file to be watched -----
        File tempFile = File.createTempFile("cwl-test-", ".log");
        tempFile.deleteOnExit();

        // Write initial content
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("initial");
        }

        // ----- 2. Configure the watch list -----
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        watchList.setContext(new ContextBase());          // required for start()
        watchList.addWatchFile(tempFile);                 // watch the temp file
        watchList.setRefreshPeriod(0L);                    // force immediate checks
        watchList.start();

        // ----- 3. No change should be reported right after start -----
        assertNull("No change should be detected immediately after start", watchList.changeDetected());

        // ----- 4. Modify the file (ensure timestamp granularity) -----
        // Sleep a bit to guarantee the file system registers a new modification time
        Thread.sleep(1100);
        Files.write(tempFile.toPath(),
                "appended".getBytes(),
                StandardOpenOption.APPEND);

        // ----- 5. The change should now be detected -----
        File changed = watchList.changeDetected();
        assertNotNull("A change should be detected after the file is modified", changed);
        assertEquals("The reported changed file should be the watched file", tempFile.getAbsolutePath(),
                changed.getAbsolutePath());

        // ----- 6. Subsequent call without further modifications should return null -----
        assertNull("After reporting the change, further calls should return null until next modification",
                watchList.changeDetected());

        // Clean up
        watchList.stop();
    }
}
