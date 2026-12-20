package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#setMainURL(URL)}.
 */
public class ConfigurationWatchList_setMainURL_3_STest {

    @Test
    public void testSetMainURL() throws IOException {
        // Arrange: create a temporary file to act as a configuration resource
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        URL expectedUrl = tempFile.toURI().toURL();

        // Act: instantiate the watch list and set the main URL
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        watchList.setContext(new ContextAwareBase() {}); // required for internal logging
        watchList.setMainURL(expectedUrl);

        // Assert: the main URL is stored correctly
        assertEquals("Main URL should be the one that was set", expectedUrl, watchList.getMainURL());

        // Assert: the URL also appears in the internal list of watched URLs
        List<URL> urlList = watchList.getCopyOfURLList();
        assertThat("The watch list should contain the main URL", urlList, Matchers.hasItem(expectedUrl));
    }
}
