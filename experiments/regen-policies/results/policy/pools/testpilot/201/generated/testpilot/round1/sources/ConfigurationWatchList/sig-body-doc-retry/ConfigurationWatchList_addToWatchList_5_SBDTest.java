package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.util.MD5Util;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigurationWatchList_addToWatchList_5_SBDTest {

    @Test
    public void testAddToWatchList() throws Exception {
        // ----- prepare a temporary file (file://) -----
        File tempFile = File.createTempFile("cwl-test", ".xml");
        tempFile.deleteOnExit();
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("<configuration>test</configuration>");
        }
        URL fileUrl = tempFile.toURI().toURL();

        // ----- an HTTP URL (http://) -----
        URL httpUrl = new URL("http://example.com/config.xml");

        // ----- an unsupported protocol URL (ftp://) -----
        URL ftpUrl = new URL("ftp://example.com/config.xml");

        // ----- instantiate the class under test -----
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // ----- invoke the method under test with the three URLs -----
        watchList.addToWatchList(fileUrl);
        watchList.addToWatchList(httpUrl);
        watchList.addToWatchList(ftpUrl); // should be ignored

        // ----- retrieve the internal URL list via reflection -----
        Field urlListField = ConfigurationWatchList.class.getDeclaredField("urlList");
        urlListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<URL> storedUrls = (List<URL>) urlListField.get(watchList);

        // ----- verify that only file and http URLs are stored -----
        assertTrue("file URL should be stored", storedUrls.contains(fileUrl));
        assertTrue("http URL should be stored", storedUrls.contains(httpUrl));
        assertFalse("ftp URL should NOT be stored", storedUrls.contains(ftpUrl));

        // ----- verify that a checksum was computed for the file URL -----
        // Access the private checksumMap via reflection
        Field checksumMapField = ConfigurationWatchList.class.getDeclaredField("checksumMap");
        checksumMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<URL, String> checksumMap = (Map<URL, String>) checksumMapField.get(watchList);

        // MD5Util works with a file name, not a File object
        String expectedChecksum = MD5Util.computeMD5Checksum(tempFile.getAbsolutePath());
        assertEquals("Checksum for the file URL must match", expectedChecksum, checksumMap.get(fileUrl));

        // HTTP URLs are not checksum‑ed
        assertFalse("HTTP URL must not have a checksum entry", checksumMap.containsKey(httpUrl));
    }
}
