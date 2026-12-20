package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.MalformedURLException;

/**
 * Tests for {@link ConfigurationWatchList#isWatchableProtocol(java.net.URL)}.
 * The method should return {@code true} for protocols that Logback can monitor
 * (currently {@code file} and {@code jar}) and {@code false} for all others,
 * including a {@code null} URL.
 */
public class ConfigurationWatchList_isWatchableProtocol_14_SDTest {

    @Test
    public void testIsWatchableProtocol() throws MalformedURLException {
        // watchable: file protocol
        URL fileUrl = new URL("file:/tmp/logback-test.xml");
        assertTrue("file protocol should be watchable",
                ConfigurationWatchList.isWatchableProtocol(fileUrl));

        // watchable: jar protocol (the protocol part of a jar URL is "jar")
        URL jarUrl = new URL("jar:file:/tmp/logback-test.jar!/logback-test.xml");
        assertTrue("jar protocol should be watchable",
                ConfigurationWatchList.isWatchableProtocol(jarUrl));

        // non‑watchable: http protocol
        URL httpUrl = new URL("http://example.com/logback-test.xml");
        assertFalse("http protocol should NOT be watchable",
                ConfigurationWatchList.isWatchableProtocol(httpUrl));

        // non‑watchable: https protocol
        URL httpsUrl = new URL("https://example.com/logback-test.xml");
        assertFalse("https protocol should NOT be watchable",
                ConfigurationWatchList.isWatchableProtocol(httpsUrl));

        // non‑watchable: ftp protocol
        URL ftpUrl = new URL("ftp://example.com/logback-test.xml");
        assertFalse("ftp protocol should NOT be watchable",
                ConfigurationWatchList.isWatchableProtocol(ftpUrl));

        // null URL should be treated as non‑watchable.
        // Cast null to URL to disambiguate the overloaded method.
        assertFalse("null URL should NOT be watchable",
                ConfigurationWatchList.isWatchableProtocol((URL) null));
    }
}
