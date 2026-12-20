package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.MalformedURLException;

/**
 * Tests for {@link ConfigurationWatchList#isWatchableProtocol(java.net.URL)}.
 * The method should return {@code true} for protocols that Logback can monitor
 * for changes (currently {@code "file"} and {@code "jar"}) and {@code false}
 * for all other protocols or a {@code null} URL.
 */
public class ConfigurationWatchList_isWatchableProtocol_14_SBTest {

    @Test
    public void testIsWatchableProtocol() throws MalformedURLException {
        // null URL → not watchable (cast to URL to avoid overload ambiguity)
        assertFalse(ConfigurationWatchList.isWatchableProtocol((URL) null));

        // file protocol → watchable
        URL fileUrl = new URL("file:/tmp/logback-test.xml");
        assertTrue(ConfigurationWatchList.isWatchableProtocol(fileUrl));

        // jar protocol → watchable
        URL jarUrl = new URL("jar:file:/tmp/logback-test.jar!/logback-test.xml");
        assertTrue(ConfigurationWatchList.isWatchableProtocol(jarUrl));

        // http protocol → not watchable
        URL httpUrl = new URL("http://example.com/logback-test.xml");
        assertFalse(ConfigurationWatchList.isWatchableProtocol(httpUrl));

        // https protocol → not watchable
        URL httpsUrl = new URL("https://example.com/logback-test.xml");
        assertFalse(ConfigurationWatchList.isWatchableProtocol(httpsUrl));

        // unknown protocol → not watchable
        URL unknownUrl = new URL("ftp://example.com/logback-test.xml");
        assertFalse(ConfigurationWatchList.isWatchableProtocol(unknownUrl));
    }
}
