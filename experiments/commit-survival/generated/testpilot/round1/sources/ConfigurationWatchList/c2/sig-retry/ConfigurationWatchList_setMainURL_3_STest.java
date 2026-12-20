package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigurationWatchList#setMainURL(URL)}.
 */
public class ConfigurationWatchList_setMainURL_3_STest {

    @Test
    public void testSetMainURL() throws IOException, ReflectiveOperationException {
        // Arrange: create a temporary file to act as a configuration resource
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        URL expectedUrl = tempFile.toURI().toURL();

        // Act: instantiate the watch list and set the main URL
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // ConfigurationWatchList expects a Context for internal logging.
        // Use a simple ContextBase implementation.
        Context context = new ContextBase();
        watchList.setContext(context);

        watchList.setMainURL(expectedUrl);

        // Assert: the main URL is stored correctly
        assertEquals("Main URL should be the one that was set", expectedUrl, watchList.getMainURL());

        // Assert: the URL also appears in the internal list of watched URLs.
        // The list is not exposed via a public API in some Logback versions,
        // so we obtain it via reflection.
        Field urlListField = ConfigurationWatchList.class.getDeclaredField("urlList");
        urlListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<URL> urlList = (List<URL>) urlListField.get(watchList);

        assertThat("The watch list should contain the main URL", urlList, Matchers.hasItem(expectedUrl));
    }
}
