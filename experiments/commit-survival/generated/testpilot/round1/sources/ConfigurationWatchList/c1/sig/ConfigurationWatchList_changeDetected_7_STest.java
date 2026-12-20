package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Test for {@link ConfigurationWatchList#changeDetected()}.
 *
 * The test creates a temporary file, registers it with a {@link ConfigurationWatchList},
 * forces the refresh period to zero (so the watch list checks the file on every call),
 * and then verifies that {@code changeDetected()} returns {@code false} before the file
 * is modified and {@code true} after the modification. A subsequent call should return
 * {@code false} again because the change has been consumed.
 */
public class ConfigurationWatchList_changeDetected_7_STest {

    @Test
    public void testChangeDetected() throws IOException, InterruptedException {
        // Create a temporary file and write initial content.
        File tempFile = File.createTempFile("cwl-test-", ".txt");
        tempFile.deleteOnExit();
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("initial");
        }

        // Initialise the watch list with a zero refresh period so it checks on every call.
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        watchList.setRefreshPeriod(0L);
        watchList.addFile(tempFile.getAbsolutePath());

        // First call establishes the baseline – we ignore its result.
        watchList.changeDetected();

        // No change should be reported yet.
        assertFalse("No change should be detected before the file is modified",
                watchList.changeDetected());

        // Modify the file (ensure the OS updates the last‑modified timestamp).
        Thread.sleep(10); // tiny pause to guarantee a different timestamp
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("modified");
        }

        // Now the watch list must detect the change.
        assertTrue("Change should be detected after the file is modified",
                watchList.changeDetected());

        // After the change has been reported, the next call should be false again.
        assertFalse("Subsequent call should not report the same change again",
                watchList.changeDetected());
    }
}
