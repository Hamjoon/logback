package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.net.URL;

import static org.junit.Assert.*;

public class ConfigurationWatchList_convertToFile_8_SBTest {

    @Test
    public void testConvertToFile() throws Exception {
        // ----------- case 1: URL with "file" protocol ----------
        File tempFile = File.createTempFile("cwl_test", ".txt");
        tempFile.deleteOnExit();
        URL fileUrl = tempFile.toURI().toURL();

        ConfigurationWatchList fileWatchList = Mockito.spy(new ConfigurationWatchList());
        File resultFile = fileWatchList.convertToFile(fileUrl);

        assertNotNull("Result should not be null for a file URL", resultFile);
        assertEquals("Returned File should have the same absolute path as the original",
                tempFile.getAbsolutePath(), resultFile.getAbsolutePath());
        // No info message should be logged for a valid file URL
        Mockito.verify(fileWatchList, Mockito.never()).addInfo(Mockito.anyString());

        // ----------- case 2: URL with a non‑file protocol ----------
        URL httpUrl = new URL("http://example.com/config.xml");
        ConfigurationWatchList httpWatchList = Mockito.spy(new ConfigurationWatchList());
        File resultHttp = httpWatchList.convertToFile(httpUrl);

        assertNull("Result should be null for a non‑file URL", resultHttp);
        // An info message should be logged indicating the URL is not of type file
        Mockito.verify(httpWatchList).addInfo(Mockito.contains(
                "URL [" + httpUrl + "] is not of type file"));
    }
}
