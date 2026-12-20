package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link ConfigurationWatchList#changeDetected()}.
 */
public class ConfigurationWatchList_changeDetected_7_SBTest {

    @Test
    public void testChangeDetected() throws IOException {
        // Create a temporary file that will be watched.
        Path tempPath = Files.createTempFile("cwl-test", ".tmp");
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();

        // Initialise the watch list and register the temporary file.
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        // The public API of ConfigurationWatchList accepts a filename (String), not a File.
        watchList.addFile(tempFile.getAbsolutePath());
        // Ensure the watch list is active – some Logback versions require this flag.
        watchList.setMainWatchList(true);

        // Initially no change should be detected.
        assertThat("No modification yet – changeDetected should be false",
                watchList.changeDetected(), Matchers.is(false));

        // Touch the file – advance its last‑modified timestamp.
        FileTime newTime = FileTime.from(
                System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(2),
                TimeUnit.MILLISECONDS);
        Files.setLastModifiedTime(tempPath, newTime);

        // Now a change must be reported.
        assertThat("File timestamp changed – changeDetected should be true",
                watchList.changeDetected(), Matchers.is(true));
    }
}
