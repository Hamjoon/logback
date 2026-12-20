package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.util.MD5Util;
import org.junit.Test;
import java.io.File;
import java.io.FileWriter;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchList_setMainURL_3_STest {

    @Test
    public void testSetMainURL() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary file with known content
        File tempFile = File.createTempFile("cfgwatchlist-test", ".txt");
        tempFile.deleteOnExit();
        String content = "Logback configuration test content";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        URL fileUrl = tempFile.toURI().toURL();

        // instantiate the class under test
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // ----- act -----------------------------------------------------------
        watchList.setMainURL(fileUrl);

        // ----- assert ---------------------------------------------------------
        // 1. main URL is stored correctly
        assertEquals("Main URL should be the one that was set", fileUrl, watchList.getMainURL());

        // 2. the watch list contains exactly the main URL
        List<URL> urls = watchList.getWatchList();
        assertNotNull("Watch list must not be null", urls);
        assertEquals("Watch list should contain exactly one URL", 1, urls.size());
        assertEquals("Watch list should contain the main URL", fileUrl, urls.get(0));

        // 3. checksum matches the MD5 of the file content
        String expectedChecksum = MD5Util.computeChecksum(fileUrl);
        assertEquals("Checksum should match the file content", expectedChecksum, watchList.getMainURLChecksum());

        // 4. last modified timestamp matches the file's timestamp
        long expectedLastModified = fileUrl.openConnection().getLastModified();
        assertEquals("Last modified timestamp should match the file's timestamp",
                expectedLastModified, watchList.getMainURLLastModified());
    }
}
