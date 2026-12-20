package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#isWatchableProtocol(java.net.URL)}.
 */
public class ConfigurationWatchList_isWatchableProtocol_14_SBDTest {

    @Test
    public void testIsWatchableProtocol() throws Exception {
        // null URL should not be watchable
        assertThat(ConfigurationWatchList.isWatchableProtocol((URL) null), is(false));

        // file protocol – the only protocol that Logback watches for changes
        URL fileUrl = new URL("file:/tmp/logback-test.xml");
        assertThat(ConfigurationWatchList.isWatchableProtocol(fileUrl), is(true));

        // jar protocol – Logback treats JAR URLs as watchable (it watches the underlying file)
        URL jarUrl = new URL("jar:file:/tmp/logback-test.jar!/logback-test.xml");
        assertThat(ConfigurationWatchList.isWatchableProtocol(jarUrl), is(true));

        // http protocol – definitely not watchable
        URL httpUrl = new URL("http://example.com/logback-test.xml");
        assertThat(ConfigurationWatchList.isWatchableProtocol(httpUrl), is(false));

        // https protocol – definitely not watchable
        URL httpsUrl = new URL("https://example.com/logback-test.xml");
        assertThat(ConfigurationWatchList.isWatchableProtocol(httpsUrl), is(false));

        // ftp protocol – not watchable
        URL ftpUrl = new URL("ftp://example.com/logback-test.xml");
        assertThat(ConfigurationWatchList.isWatchableProtocol(ftpUrl), is(false));
    }
}
