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
 *
 * <p>The original test accessed a private field named {@code watchList},
 * which no longer exists in recent Logback versions.  The test now obtains
 * the internal list in a version‑agnostic way: it first tries the public
 * {@code getWatchList()} accessor (present in Logback 1.2+).  If that method
 * is not available, it falls back to reflection, looking for the first
 * {@code List<URL>} field (the current implementation uses {@code urlWatchList}).
 * This makes the test robust across Logback releases.</p>
 */
public class ConfigurationWatchList_addToWatchList_5_SDTest {

    /**
     * Retrieves the internal {@code List<URL>} used by {@link ConfigurationWatchList}
     * to store watched URLs.  The method prefers the public accessor if it exists,
     * otherwise it falls back to reflection.
     *
     * @param watchList the instance under test
     * @return the mutable list that backs the watch list
     * @throws Exception if the list cannot be obtained
     */
    @SuppressWarnings("unchecked")
    private static List<URL> getInternalWatchList(ConfigurationWatchList watchList) throws Exception {
        // 1. Try the public accessor (present in newer Logback versions)
        try {
            return (List<URL>) ConfigurationWatchList.class
                    .getMethod("getWatchList")
                    .invoke(watchList);
        } catch (NoSuchMethodException ignored) {
            // continue to reflection fallback
        }

        // 2. Fallback: locate the first List<URL> field (e.g. "urlWatchList")
        for (Field f : ConfigurationWatchList.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(watchList);
                if (value instanceof List) {
                    // We cannot check generic type at runtime, but the list should be empty initially.
                    return (List<URL>) value;
                }
            }
        }
        throw new NoSuchFieldException("Unable to locate the internal watch list in ConfigurationWatchList");
    }

    @Test
    public void testAddToWatchList() throws Exception {
        // Create the object under test
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Obtain the internal List<URL> that stores the watched URLs
        List<URL> internalList = getInternalWatchList(watchList);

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
