package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link ConfigurationWatchList#changeDetected()}.
 *
 * The test creates a temporary file, registers it with a {@link ConfigurationWatchList},
 * verifies that no change is reported initially, modifies the file, and then checks that
 * {@code changeDetected()} reports the modification exactly once.
 *
 * The original test used {@code ConfigurationWatchList#addFile(URL)} which is not
 * present in the version of Logback used for this kata.  To keep the test portable
 * across Logback versions we add the file via reflection, trying first a method that
 * accepts a {@link URL} and, if that fails, a method that accepts a {@link String}.
 */
public class ConfigurationWatchList_changeDetected_7_STest {

    @Test
    public void testChangeDetected() throws Exception {
        // 1. Create a temporary file that will act as the configuration file.
        Path tempFile = Files.createTempFile("logback-test-", ".xml");
        Files.write(tempFile, "<configuration></configuration>".getBytes());

        // 2. Prepare a mock Context (required by ConfigurationWatchList).
        Context mockContext = Mockito.mock(Context.class);

        // 3. Initialise the ConfigurationWatchList and register the temporary file.
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        watchList.setContext(mockContext);

        // The API for adding a file changed between Logback versions.
        // We therefore add the file via reflection, supporting both the
        // old {@code addFile(URL)} signature and the newer {@code addFile(String)}.
        URL fileUrl = tempFile.toUri().toURL();
        try {
            // try the URL‑based method first
            Method addFileMethod = ConfigurationWatchList.class.getMethod("addFile", URL.class);
            addFileMethod.invoke(watchList, fileUrl);
        } catch (NoSuchMethodException nsme) {
            // fall back to a String‑based method
            Method addFileMethod = ConfigurationWatchList.class.getMethod("addFile", String.class);
            addFileMethod.invoke(watchList, fileUrl.toString());
        }

        // 4. Verify that no change is detected before the file is touched.
        assertThat("No change should be reported initially", watchList.changeDetected(), is(false));

        // 5. Modify the file – append a comment to change its last‑modified timestamp.
        // Ensure the timestamp actually changes (some file systems have 1‑second granularity).
        TimeUnit.SECONDS.sleep(2);
        Files.write(tempFile,
                "\n<!-- modified -->".getBytes(),
                java.nio.file.StandardOpenOption.APPEND);

        // 6. The first call after modification must report a change.
        assertThat("Change should be detected after file modification", watchList.changeDetected(), is(true));

        // 7. Subsequent calls without further modifications must not report a change.
        assertThat("No further change should be reported", watchList.changeDetected(), is(false));

        // Cleanup the temporary file.
        Files.deleteIfExists(tempFile);
    }
}
