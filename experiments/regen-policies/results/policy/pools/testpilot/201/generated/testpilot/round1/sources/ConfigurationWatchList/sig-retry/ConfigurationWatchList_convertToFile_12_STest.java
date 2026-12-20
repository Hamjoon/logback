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
    public void testConvertToFile_nullUrlThrowsNPE() {
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        assertThrows("convertToFile(null) must throw NullPointerException",
                NullPointerException.class,
                () -> watchList.convertToFile(null));
    }

    @Test
    public void testConvertToFile_fileProtocol() throws Exception {
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // create a temporary file and obtain its file‑protocol URL
        File tempFile = File.createTempFile("cwl-test", ".tmp");
        tempFile.deleteOnExit();
        URL fileUrl = tempFile.toURI().toURL();

        File convertedFile = watchList.convertToFile(fileUrl);
        assertNotNull("File URL should be converted to a non‑null File", convertedFile);
        assertEquals("Converted File should have the same absolute path as the original",
                tempFile.getAbsolutePath(), convertedFile.getAbsolutePath());
    }

    @Test
    public void testConvertToFile_nonFileProtocolReturnsNull() throws Exception {
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // a URL with a protocol other than "file"
        URL httpUrl = new URL("http://example.com/config.xml");
        File result = watchList.convertToFile(httpUrl);
        assertNull("Non‑file URL should result in null", result);
    }
}
