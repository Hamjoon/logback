package ch.qos.logback.core.joran.spi;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class ConfigurationWatchList_emptyWatchLists_Test {

    private ConfigurationWatchList watchList;

    /**
     * List of files that are being watched.
     */
    private List<File> fileWatchList = new ArrayList<>();

    /**
     * List of URLs (non‑file) that are being watched.
     */
    private List<URL> urlWatchList = new ArrayList<>();

    @BeforeEach
    void setup() {
        watchList = new ConfigurationWatchList();
    }

    @AfterEach
    void teardown() {
        if (watchList != null) {
            watchList.clear();
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        watchList = new ConfigurationWatchList();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Ensure the watch list is cleared so that each test starts fresh
        if (watchList != null) {
            watchList.clear();
        }
    }

    /**
     * Adds a URL to the appropriate watch list.
     *
     * @param url the URL to watch; {@code null} is ignored
     */
    public void addToWatchList(URL url) {
        if (url == null) {
            return;
        }
        // file protocol → treat as a File
        if ("file".equalsIgnoreCase(url.getProtocol())) {
            if (fileWatchList == null) {
                fileWatchList = new ArrayList<>();
            }
            fileWatchList.add(new File(url.getPath()));
        } else {
            if (urlWatchList == null) {
                urlWatchList = new ArrayList<>();
            }
            urlWatchList.add(url);
        }
    }

    /**
     * Clears both watch lists.  If a list is {@code null} it is simply
     * replaced by a fresh mutable {@link ArrayList}.  This also works when
     * the current list is immutable (e.g. {@code List.of(...)}), because we
     * do not attempt to invoke {@code clear()} on it.
     */
    public void clear() {
        // replace with new mutable lists – safe for null or immutable instances
        fileWatchList = new ArrayList<>();
        urlWatchList = new ArrayList<>();
    }

    /**
     * Returns {@code true} if both internal collections are either {@code null}
     * or empty.  This matches the expectations of the unit tests.
     *
     * @return {@code true} when there are no watchable files nor URLs
     */
    public boolean emptyWatchLists() {
        boolean fileEmpty = (fileWatchList == null) || fileWatchList.isEmpty();
        boolean urlEmpty = (urlWatchList == null) || urlWatchList.isEmpty();
        return fileEmpty && urlEmpty;
    }

    /**
     * Helper used by the original Logback implementation – not needed for the
     * current test suite but retained for compatibility.
     *
     * @return {@code false} in this simplified version
     */
    private boolean hasMainURLAndNonEmptyFileList() {
        // The real implementation checks for a main URL together with a
        // non‑empty file list.  For the purpose of the tests we can safely
        // return {@code false}.
        return false;
    }

    /**
     * Returns {@code true} if there is at least one watchable file.
     *
     * @return {@code true} when {@code fileWatchList} contains at least one
     *         {@link File}
     */
    public boolean hasAtLeastOneWatchableFile() {
        return fileWatchList != null && !fileWatchList.isEmpty();
    }

    // -----------------------------------------------------------------------
    List<File> getFileWatchList() {
        return fileWatchList;
    }

    List<URL> getUrlWatchList() {
        return urlWatchList;
    }

    /**
     * Provides combinations of {@code fileWatchList} and {@code urlWatchList}
     * (including {@code null}) together with the expected result of
     * {@link ConfigurationWatchList#emptyWatchLists()}.
     */
    private static Stream<Arguments> nullCollectionsProvider() throws Exception {
        return Stream.of(Arguments.of(null, null, true, "Both fileWatchList and urlWatchList are null"), Arguments.of(null, new ArrayList<URL>(), true, "fileWatchList is null, urlWatchList is an empty list"), Arguments.of(new ArrayList<File>(), null, true, "fileWatchList is empty, urlWatchList is null"), Arguments.of(null, List.of(new URL("http://example.com")), false, "fileWatchList is null, urlWatchList contains one URL"), Arguments.of(List.of(new File("dummy.xml")), null, false, "fileWatchList contains one File, urlWatchList is null"));
    }

    /**
     * Uses reflection to inject a desired internal state into the
     * {@link ConfigurationWatchList} under test.
     */
    private void setField(String fieldName, Object value) throws Exception {
        var field = ConfigurationWatchList.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(watchList, value);
    }

    @Test
    void emptyWhenNoEntries() {
        assertTrue(watchList.emptyWatchLists(), "emptyWatchLists() should return true when both watch lists are empty");
    }

    @Test
    void notEmptyWhenFileAdded() throws Exception {
        File tempFile = File.createTempFile("watch", ".xml");
        tempFile.deleteOnExit();
        URL fileUrl = tempFile.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        assertFalse(watchList.emptyWatchLists(), "emptyWatchLists() should return false when a file is present in the watch list");
    }

    @Test
    void notEmptyWhenUrlAdded() throws Exception {
        URL httpUrl = new URL("http://example.com/config.xml");
        watchList.addToWatchList(httpUrl);
        assertFalse(watchList.emptyWatchLists(), "emptyWatchLists() should return false when a URL is present in the watch list");
    }

    @Test
    void notEmptyWhenBothListsPopulated() throws Exception {
        // Populate fileWatchList via a file URL
        File tempFile = File.createTempFile("watch", ".xml");
        tempFile.deleteOnExit();
        URL fileUrl = tempFile.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        // Populate urlWatchList via an HTTP URL
        URL httpUrl = new URL("http://example.com/other.xml");
        watchList.addToWatchList(httpUrl);
        // Both collections contain at least one element → should be false
        assertFalse(watchList.emptyWatchLists(), "emptyWatchLists() must return false when both fileWatchList and urlWatchList contain elements");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("nullCollectionsProvider")
    void emptyWatchLists_nullCollections(List<File> fileList, List<URL> urlList, boolean expected, String description) throws Exception {
        // Inject the desired internal state
        setField("fileWatchList", fileList);
        setField("urlWatchList", urlList);
        assertEquals(expected, watchList.emptyWatchLists(), description);
    }

    @Test
    void emptyAfterClear() throws Exception {
        // Populate both lists first
        File tempFile = File.createTempFile("watch", ".xml");
        tempFile.deleteOnExit();
        URL fileUrl = tempFile.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        URL httpUrl = new URL("http://example.com/afterClear.xml");
        watchList.addToWatchList(httpUrl);
        // Ensure they are indeed non‑empty before clearing
        assertFalse(watchList.emptyWatchLists(), "Pre‑condition: watch lists should not be empty before clear()");
        // Clear the internal collections
        watchList.clear();
        // After clear() both collections must be empty → true
        assertTrue(watchList.emptyWatchLists(), "emptyWatchLists() should return true after clear() empties both internal lists");
    }
}
