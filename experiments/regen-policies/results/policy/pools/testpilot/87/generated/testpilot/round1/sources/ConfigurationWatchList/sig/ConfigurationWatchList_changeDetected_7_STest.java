package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link ConfigurationWatchList#changeDetected()}.
 *
 * The test creates a temporary file, registers it with a {@link ConfigurationWatchList},
 * verifies that no change is reported initially, then modifies the file and checks that
 * {@code changeDetected()} returns {@code true}.
 */
public class ConfigurationWatchList_changeDetected_7_STest {

    @Test
    public void testChangeDetected() throws Exception {
        // 1. Create a temporary file and write initial content.
        Path tempPath = Files.createTempFile("logback-test-", ".xml");
        File tempFile = tempPath.toFile();
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("<configuration></configuration>");
        }

        // 2. Initialise the watch list and register the temporary file.
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        // Set a very small refresh period so the list does not wait for a timeout.
        watchList.setRefreshPeriod(0);
        watchList.addFile(tempFile.getAbsolutePath());

        // 3. No change should be detected right after registration.
        assertFalse("No change should be reported immediately after registration",
                watchList.changeDetected());

        // 4. Modify the file (change its last‑modified timestamp).
        Thread.sleep(10); // ensure the timestamp will be different
        try (FileWriter fw = new FileWriter(tempFile, true)) {
            fw.append("\n<!-- modification -->");
        }

        // 5. Now changeDetected() must return true.
        assertTrue("A modification of the watched file should be detected",
                watchList.changeDetected());

        // 6. Subsequent call without further modifications should be false again.
        assertFalse("After the change has been reported, further calls without modifications should be false",
                watchList.changeDetected());

        // Clean up the temporary file.
        tempFile.delete();
    }
}
