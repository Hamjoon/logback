package ch.qos.logback.core.joran.spi;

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
 *
 * This version uses the public API that is available in the current Logback version:
 * a constructor that accepts a {@code Context} (which can be {@code null}) and a refresh
 * period, and the {@code addFile(File)} method to register files.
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

        // 2. Initialise the watch list with a zero refresh period and register the file.
        // The first argument is a Context; passing null is acceptable for this test.
        ConfigurationWatchList watchList = new ConfigurationWatchList(null, 0L);
        watchList.addFile(tempFile);   // use the File‑based overload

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
        assertTrue("Temporary file should be deleted", tempFile.delete());
    }
}
