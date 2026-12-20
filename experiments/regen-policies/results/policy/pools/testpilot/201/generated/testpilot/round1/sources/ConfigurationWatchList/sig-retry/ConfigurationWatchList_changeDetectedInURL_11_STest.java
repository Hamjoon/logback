package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

/**
 * Tests the {@link ConfigurationWatchList#changeDetectedInURL()} method.
 * The test adds a temporary file to the watch list, verifies that no change
 * is reported initially, then modifies the file and checks that the method
 * detects the change and returns the correct URL.
 */
public class ConfigurationWatchList_changeDetectedInURL_11_STest {

    @Test
    public void testChangeDetectedInURL() throws IOException, InterruptedException {
        // ----- 1. Prepare a temporary file -------------------------------------------------
        File tempFile = File.createTempFile("cwl-test-", ".txt");
        tempFile.deleteOnExit();
        // initial content
        Files.write(tempFile.toPath(), "initial".getBytes());

        URL fileUrl = tempFile.toURI().toURL();

        // ----- 2. Build a ConfigurationWatchList instance ---------------------------------
        // Use a mock Context because the watch list only needs it for logging.
        Context mockContext = Mockito.mock(Context.class);
        ConfigurationWatchList watchList = new ConfigurationWatchList(); // no‑arg ctor
        watchList.setContext(mockContext);                         // inject the mock context
        watchList.setRefreshPeriod(0L);                            // force immediate checking

        // Register the temporary file URL
        watchList.addToWatchList(fileUrl);

        // ----- 3. First call – no change should be detected ---------------------------------
        URL firstResult = watchList.changeDetectedInURL();
        assertNull("No change should be reported on the first check", firstResult);

        // ----- 4. Modify the file -----------------------------------------------------------
        // Ensure the file's last‑modified timestamp actually changes.
        Thread.sleep(1000);
        Files.write(tempFile.toPath(),
                "modified".getBytes(),
                StandardOpenOption.TRUNCATE_EXISTING);

        // ----- 5. Second call – the change should be detected --------------------------------
        URL secondResult = watchList.changeDetectedInURL();
        assertThat("The changed URL should be returned after modification",
                secondResult, Matchers.equalTo(fileUrl));
    }
}
