package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;
import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#convertToFile(java.net.URL)}.
 */
public class ConfigurationWatchList_convertToFile_8_SBTest {

    @Test
    public void testConvertToFile() throws Exception {
        // -----------------------------------------------------------------
        // 1. A URL with the "file" protocol must be converted to the correct File
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("cwl_test", ".tmp");
        tempFile.deleteOnExit(); // clean up after the test
        URL fileUrl = tempFile.toURI().toURL();

        ConfigurationWatchList watchList = Mockito.spy(new ConfigurationWatchList());

        File converted = watchList.convertToFile(fileUrl);
        assertNotNull("convertToFile should return a File for a file: URL", converted);
        // compare canonical paths to avoid differences like "./" vs absolute
        assertEquals("The converted File should match the original temporary file",
                tempFile.getCanonicalFile(), converted.getCanonicalFile());

        // -----------------------------------------------------------------
        // 2. A URL with a non‑file protocol must return null and log an info message
        // -----------------------------------------------------------------
        URL httpUrl = new URL("http://example.com");
        File convertedNonFile = watchList.convertToFile(httpUrl);
        assertNull("convertToFile should return null for non‑file URLs", convertedNonFile);

        // Verify that addInfo was called with the expected message
        Mockito.verify(watchList).addInfo(
                Mockito.contains("URL [" + httpUrl + "] is not of type file"));
    }
}
