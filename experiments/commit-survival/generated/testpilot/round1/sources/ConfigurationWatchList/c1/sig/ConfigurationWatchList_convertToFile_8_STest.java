package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#convertToFile(java.net.URL)}.
 */
public class ConfigurationWatchList_convertToFile_8_STest {

    /**
     * Subclass exposing the protected {@code convertToFile} method for testing.
     */
    private static class TestConfigurationWatchList extends ConfigurationWatchList {
        File exposeConvertToFile(URL url) {
            return super.convertToFile(url);
        }
    }

    @Test
    public void testConvertToFile() throws Exception {
        // ----- case 1: a file URL should be converted to the corresponding File -----
        File tempFile = File.createTempFile("configWatchListTest", ".tmp");
        tempFile.deleteOnExit();
        URL fileUrl = tempFile.toURI().toURL();

        TestConfigurationWatchList watchList = new TestConfigurationWatchList();
        File convertedFile = watchList.exposeConvertToFile(fileUrl);

        assertNotNull("Conversion of a file URL must not return null", convertedFile);
        assertEquals("Converted file path must match the original file path",
                tempFile.getAbsolutePath(),
                convertedFile.getAbsolutePath());

        // ----- case 2: a non‑file URL should result in null -----
        URL httpUrl = new URL("http://example.com/config.xml");
        File nullResult = watchList.exposeConvertToFile(httpUrl);
        assertNull("Conversion of a non‑file URL must return null", nullResult);
    }
}
