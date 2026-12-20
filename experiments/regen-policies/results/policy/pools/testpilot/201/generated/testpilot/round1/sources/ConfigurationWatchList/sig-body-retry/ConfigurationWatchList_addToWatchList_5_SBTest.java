package ch.qos.logback.core.joran.spi;

import org.junit.Test;

import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchList_addToWatchList_5_SBTest {

    @Test
    public void testAddToWatchList_fileProtocol() throws Exception {
        // given
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        URL fileUrl = new URL("file:/tmp/test.xml");

        // when
        watchList.addToWatchList(fileUrl);

        // then – the URL must be stored in the file‑watch list and **not** in the URL‑watch list
        List<URL> fileWatchList = watchList.getFileWatchList();
        List<URL> urlWatchList  = watchList.getURLWatchList();

        assertTrue("File URL should be added to the file watch list", fileWatchList.contains(fileUrl));
        assertFalse("File URL must not be added to the URL watch list", urlWatchList.contains(fileUrl));
    }

    @Test
    public void testAddToWatchList_httpProtocol() throws Exception {
        // given
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        URL httpUrl = new URL("http://example.com/config.xml");

        // when
        watchList.addToWatchList(httpUrl);

        // then – the URL must be stored in the URL‑watch list and **not** in the file‑watch list
        List<URL> fileWatchList = watchList.getFileWatchList();
        List<URL> urlWatchList  = watchList.getURLWatchList();

        assertTrue("HTTP URL should be added to the URL watch list", urlWatchList.contains(httpUrl));
        assertFalse("HTTP URL must not be added to the file watch list", fileWatchList.contains(httpUrl));
    }
}
