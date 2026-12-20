package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#convertToFile(java.net.URL)}.
 */
public class ConfigurationWatchList_convertToFile_12_STest {

    @Test
    public void testConvertToFile() throws Exception {
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // 1. null URL should yield null
        assertNull("convertToFile(null) must return null", watchList.convertToFile(null));

        // 2. file protocol URL should be converted to the correct File instance
        File tempFile = File.createTempFile("cwl-test", ".tmp");
        tempFile.deleteOnExit();
        URL fileUrl = tempFile.toURI().toURL();

        File convertedFile = watchList.convertToFile(fileUrl);
        assertNotNull("File URL should be converted to a non‑null File", convertedFile);
        assertEquals("Converted File should have the same absolute path as the original",
                tempFile.getAbsolutePath(), convertedFile.getAbsolutePath());

        // 3. non‑file protocol (e.g., http) should result in null (conversion fails)
        URL httpUrl = new URL("http://example.com/config.xml");
        File httpResult = watchList.convertToFile(httpUrl);
        assertNull("Non‑file URL should result in null", httpResult);
    }
}
