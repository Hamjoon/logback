package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.util.MD5Util;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link ConfigurationWatchList#addToWatchList(java.net.URL)}.
 */
public class ConfigurationWatchList_addToWatchList_5_STest {

    @Test
    public void testAddToWatchList() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary file with known content
        File tempFile = File.createTempFile("cwl-test", ".txt");
        tempFile.deleteOnExit();
        String content = "Logback configuration watch list test content";
        java.nio.file.Files.write(tempFile.toPath(), content.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        URL url = tempFile.toURI().toURL();

        // instantiate the class under test
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // ----- act -----------------------------------------------------------
        watchList.addToWatchList(url);

        // ----- assert --------------------------------------------------------
        // use reflection to obtain the private fields
        Field watchListField = ConfigurationWatchList.class.getDeclaredField("watchList");
        watchListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<URL> internalWatchList = (List<URL>) watchListField.get(watchList);

        Field lastModifiedMapField = ConfigurationWatchList.class.getDeclaredField("lastModifiedMap");
        lastModifiedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<URL, Long> lastModifiedMap = (Map<URL, Long>) lastModifiedMapField.get(watchList);

        Field checksumMapField = ConfigurationWatchList.class.getDeclaredField("checksumMap");
        checksumMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<URL, String> checksumMap = (Map<URL, String>) checksumMapField.get(watchList);

        // the URL must be present in the watch list
        assertTrue("URL should be added to watch list", internalWatchList.contains(url));

        // the last‑modified timestamp should be non‑negative (files have a timestamp)
        assertNotNull("lastModifiedMap should contain the URL", lastModifiedMap.get(url));
        assertTrue("lastModified should be >= 0", lastModifiedMap.get(url) >= 0L);

        // the checksum stored by the watch list must match the MD5 of the file content
        String expectedChecksum;
        try (FileInputStream fis = new FileInputStream(tempFile)) {
            expectedChecksum = MD5Util.computeChecksum(fis);
        }
        String actualChecksum = checksumMap.get(url);
        assertNotNull("checksumMap should contain a checksum for the URL", actualChecksum);
        assertEquals("Checksum stored in watch list must match file content", expectedChecksum, actualChecksum);

        // adding the same URL again must not duplicate it
        watchList.addToWatchList(url);
        assertEquals("Watch list must not contain duplicate entries", 1, internalWatchList.size());
    }
}
