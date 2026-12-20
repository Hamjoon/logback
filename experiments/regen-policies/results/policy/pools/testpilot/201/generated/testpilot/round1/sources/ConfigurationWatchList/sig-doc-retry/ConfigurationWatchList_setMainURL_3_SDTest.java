package ch.qos.logback.core.joran.spi;

import org.junit.Test;

import java.io.File;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class ConfigurationWatchList_setMainURL_3_SDTest {

    @Test
    public void testSetMainURL() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify behaviour when a non‑null URL is supplied
        // -----------------------------------------------------------------
        // create a temporary file with known content
        File tempFile = File.createTempFile("cwl-test", ".txt");
        tempFile.deleteOnExit();
        String content = "Hello Logback";
        Files.write(tempFile.toPath(), content.getBytes(StandardCharsets.UTF_8));

        URL fileUrl = tempFile.toURI().toURL();

        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // pre‑condition: everything is null / unset
        assertNull(watchList.getMainURL());
        assertNull(watchList.getMainURLChecksum());
        assertEquals(-1L, watchList.getLastModified());

        // invoke the method under test
        watchList.setMainURL(fileUrl);

        // post‑condition: main URL is stored, checksum is computed, lastModified is UNSET (-1)
        assertEquals(fileUrl, watchList.getMainURL());

        // checksum should be non‑null and non‑empty after a successful set
        String checksum = watchList.getMainURLChecksum();
        assertNotNull(checksum);
        assertFalse(checksum.isEmpty());

        // lastModified should remain the sentinel value (UNSET)
        assertEquals(-1L, watchList.getLastModified());

        // -----------------------------------------------------------------
        // 2. Verify behaviour when a null URL is supplied (reset)
        // -----------------------------------------------------------------
        watchList.setMainURL(null);

        assertNull(watchList.getMainURL());
        assertNull(watchList.getMainURLChecksum());
        // lastModified should still be the sentinel value after a reset
        assertEquals(-1L, watchList.getLastModified());
    }
}
