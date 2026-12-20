package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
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
        // Spy on a real instance so we can verify the protected addInfo call.
        ConfigurationWatchList watchList = Mockito.spy(new ConfigurationWatchList());

        // -------------------------------------------------
        // 1. URL with the "file" protocol – should be converted to a File.
        // -------------------------------------------------
        // Use a file name that contains a space to ensure URL decoding works.
        File originalFile = new File("test file.txt");
        URL fileUrl = originalFile.toURI().toURL(); // e.g. file:/.../test%20file.txt

        File converted = watchList.convertToFile(fileUrl);
        assertNotNull("File URL should be converted to a non‑null File", converted);
        assertEquals("Converted File should have the same absolute path as the original",
                originalFile.getAbsolutePath(), converted.getAbsolutePath());

        // -------------------------------------------------
        // 2. URL with a non‑file protocol – should return null and log an info message.
        // -------------------------------------------------
        URL httpUrl = new URL("http://example.com/config.xml");
        File nullResult = watchList.convertToFile(httpUrl);
        assertNull("Non‑file URL should result in null", nullResult);

        // Verify that addInfo was called with the expected message.
        Mockito.verify(watchList).addInfo(
                Mockito.contains("URL [" + httpUrl + "] is not of type file"));
    }
}
