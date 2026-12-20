package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.util.MD5Util;
import ch.qos.logback.core.CoreConstants;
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
        assertNull(watchList.getChecksum());
        assertEquals(CoreConstants.UNSET, watchList.getLastModified());

        // invoke the method under test
        watchList.setMainURL(fileUrl);

        // post‑condition: main URL is stored, checksum is computed, lastModified is UNSET
        assertEquals(fileUrl, watchList.getMainURL());

        String expectedChecksum = MD5Util.computeChecksum(fileUrl);
        assertEquals(expectedChecksum, watchList.getChecksum());

        assertEquals(CoreConstants.UNSET, watchList.getLastModified());

        // -----------------------------------------------------------------
        // 2. Verify behaviour when a null URL is supplied (reset)
        // -----------------------------------------------------------------
        watchList.setMainURL(null);

        assertNull(watchList.getMainURL());
        assertNull(watchList.getChecksum());
        // lastModified should remain UNSET after a reset
        assertEquals(CoreConstants.UNSET, watchList.getLastModified());
    }
}
