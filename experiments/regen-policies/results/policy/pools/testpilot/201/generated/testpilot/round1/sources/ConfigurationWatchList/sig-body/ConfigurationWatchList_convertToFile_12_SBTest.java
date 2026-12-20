package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link ConfigurationWatchList#convertToFile(java.net.URL)}.
 */
public class ConfigurationWatchList_convertToFile_12_SBTest {

    /**
     * Verifies that a {@code file:} URL is converted to a {@link File} with the
     * correct path and that a non‑file URL returns {@code null} while logging an
     * informational message.
     */
    @Test
    public void testConvertToFile() throws Exception {
        // --------------------------------------------------------------------
        // 1. Successful conversion of a file URL
        // --------------------------------------------------------------------
        Path tempPath = Files.createTempFile("cwl-test", ".tmp");
        tempPath.toFile().deleteOnExit();
        URL fileUrl = tempPath.toUri().toURL(); // protocol = "file"

        TestableConfigurationWatchList watchList = new TestableConfigurationWatchList();
        File resultFile = watchList.convertToFile(fileUrl);

        assertNotNull("convertToFile should return a File for a file: URL", resultFile);
        assertEquals("Returned File should point to the original temporary file",
                tempPath.toAbsolutePath().toString(),
                resultFile.getAbsolutePath());

        // --------------------------------------------------------------------
        // 2. Handling of a non‑file URL (e.g., http)
        // --------------------------------------------------------------------
        URL httpUrl = new URL("http://example.com/");
        watchList.lastInfo = null; // reset captured log
        File nullResult = watchList.convertToFile(httpUrl);

        assertNull("convertToFile should return null for non‑file URLs", nullResult);
        assertNotNull("An informational message should be logged for non‑file URLs", watchList.lastInfo);
        assertTrue("Log message must contain the URL string",
                watchList.lastInfo.contains(httpUrl.toString()));
        assertTrue("Log message must indicate the URL is not of type file",
                watchList.lastInfo.contains("is not of type file"));
    }

    /**
     * Subclass of {@link ConfigurationWatchList} that captures the last
     * informational message passed to {@code addInfo}. This allows the test to
     * verify that the correct message is emitted without needing a full Logback
     * context.
     */
    private static class TestableConfigurationWatchList extends ConfigurationWatchList {
        String lastInfo;

        @Override
        public void addInfo(String msg) {
            this.lastInfo = msg;
        }
    }
}
