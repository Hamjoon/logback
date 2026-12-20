package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigurationWatchList#addToWatchList(java.net.URL)}.
 * The method should add the URL only when its protocol is {@code file},
 * {@code http} or {@code https}. This test verifies the {@code file}
 * case and ensures that an unsupported protocol (e.g. {@code ftp})
 * is ignored.
 */
public class ConfigurationWatchList_addToWatchList_5_SDTest {

    @Test
    public void testAddToWatchList() throws Exception {
        // Create the object under test
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Access the private List<URL> watchList field via reflection
        Field listField = ConfigurationWatchList.class.getDeclaredField("watchList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<URL> internalList = (List<URL>) listField.get(watchList);

        // Initially the list must be empty
        assertThat(internalList, is(empty()));

        // -------------------------------------------------
        // 1. Add a file URL – it should be accepted
        // -------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("<configuration></configuration>");
        }
        URL fileUrl = tempFile.toURI().toURL();

        watchList.addToWatchList(fileUrl);

        // The list should now contain exactly the file URL
        assertThat(internalList, hasSize(1));
        assertThat(internalList, contains(fileUrl));

        // -------------------------------------------------
        // 2. Add an unsupported protocol URL – it must be ignored
        // -------------------------------------------------
        URL ftpUrl = new URL("ftp://example.com/config.xml");
        watchList.addToWatchList(ftpUrl);

        // The list size must remain unchanged
        assertThat(internalList, hasSize(1));
        assertThat(internalList, contains(fileUrl));
    }
}
