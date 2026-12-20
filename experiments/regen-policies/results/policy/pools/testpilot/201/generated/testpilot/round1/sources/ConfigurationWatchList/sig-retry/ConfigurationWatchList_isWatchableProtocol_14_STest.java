package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#isWatchableProtocol(java.net.URL)}.
 */
public class ConfigurationWatchList_isWatchableProtocol_14_STest {

    @Test
    public void testIsWatchableProtocol() throws Exception {
        // file protocol should be watchable
        URL fileUrl = new URL("file:/tmp/config.xml");
        assertTrue("file protocol must be watchable", ConfigurationWatchList.isWatchableProtocol(fileUrl));

        // jar protocol should be watchable
        URL jarUrl = new URL("jar:file:/tmp/jarfile.jar!/config.xml");
        assertTrue("jar protocol must be watchable", ConfigurationWatchList.isWatchableProtocol(jarUrl));

        // non‑watchable protocol (http) must return false
        URL httpUrl = new URL("http://example.com/config.xml");
        assertFalse("http protocol must not be watchable", ConfigurationWatchList.isWatchableProtocol(httpUrl));

        // null URL must return false – cast null to URL to avoid overload ambiguity
        assertFalse("null URL must not be watchable", ConfigurationWatchList.isWatchableProtocol((URL) null));
    }
}
