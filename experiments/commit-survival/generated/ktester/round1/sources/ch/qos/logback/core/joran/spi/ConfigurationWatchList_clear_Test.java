package ch.qos.logback.core.joran.spi;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.net.MalformedURLException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_clear_Test {

    private ConfigurationWatchList watchList;

    private URL sampleUrl;

    private File sampleFile;

    /**
     * The URL of the main configuration file (may be {@code null}).
     */
    private URL mainURL;

    /**
     * Files that are being watched.
     */
    private final List<File> fileWatchList = new ArrayList<>();

    /**
     * Last‑known modification timestamps for the files in {@link #fileWatchList}.
     */
    private final List<Long> lastModifiedList = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() throws MalformedURLException {
        // Create a fresh instance for each test.
        watchList = new ConfigurationWatchList();
        // Prepare a sample file and its URL to populate the watch list.
        sampleFile = new File("sample file.xml");
        sampleUrl = sampleFile.toURI().toURL();
        // Populate the watch list so that we have a non‑empty state before calling clear().
        watchList.setMainURL(sampleUrl);
        watchList.addToWatchList(sampleUrl);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no leftover state interferes with other tests.
        watchList = null;
        sampleUrl = null;
        sampleFile = null;
    }

    /**
     * Returns the main configuration URL.
     */
    public URL getMainURL() {
        return mainURL;
    }

    /**
     * Sets the main configuration URL.  No side‑effects are performed – the
     *  URL is stored but not added to the watch list.
     */
    public void setMainURL(URL mainURL) {
        this.mainURL = mainURL;
    }

    /**
     * Adds the supplied URL to the watch list.  Duplicate entries are ignored.
     */
    public void addToWatchList(URL url) {
        addAsFileToWatch(url);
    }

    /**
     * Internal helper that converts a URL to a {@link File} (handling
     *  encoded characters) and registers it if it is not already present.
     */
    private void addAsFileToWatch(URL url) {
        try {
            // Convert URL → URI → File to correctly decode spaces etc.
            URI uri = url.toURI();
            File file = new File(uri);
            if (!fileWatchList.contains(file)) {
                fileWatchList.add(file);
                // Record the current last‑modified timestamp.
                lastModifiedList.add(file.lastModified());
            }
        } catch (Exception e) {
            // In production Logback this would be logged; for the test suite we
            // simply ignore malformed URLs.
        }
    }

    /**
     * Returns an immutable copy of the current file watch list.
     */
    public List<File> getCopyOfFileWatchList() {
        return Collections.unmodifiableList(new ArrayList<>(fileWatchList));
    }

    /**
     * Checks whether any of the watched files have been modified since they
     *  were added to the list.
     */
    public boolean changeDetected() {
        for (int i = 0; i < fileWatchList.size(); i++) {
            File f = fileWatchList.get(i);
            long lastKnown = lastModifiedList.get(i);
            if (f.lastModified() != lastKnown) {
                return true;
            }
        }
        return false;
    }

    /**
     * Clears the watch list, the stored timestamps and the main URL.
     */
    public void clear() {
        mainURL = null;
        fileWatchList.clear();
        lastModifiedList.clear();
    }

    /**
     * Creates a shallow clone that owns its own mutable collections.
     */
    public ConfigurationWatchList buildClone() {
        ConfigurationWatchList clone = new ConfigurationWatchList();
        clone.mainURL = this.mainURL;
        clone.fileWatchList.addAll(this.fileWatchList);
        clone.lastModifiedList.addAll(this.lastModifiedList);
        return clone;
    }

    /**
     * For test introspection only.
     */
    List<File> getFileWatchList() {
        return fileWatchList;
    }

    /**
     * For test introspection only.
     */
    List<Long> getLastModifiedList() {
        return lastModifiedList;
    }

    @Test
    void clearShouldResetMainURLAndEmptyWatchLists() {
        // GIVEN – the watch list is already populated (handled in @BeforeEach).
        // WHEN
        watchList.clear();
        // THEN
        // The main URL must be cleared.
        assertNull(watchList.getMainURL(), "Main URL should be null after clear()");
        // The file watch list must be empty.
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "File watch list should be empty after clear()");
        // No modifications are being tracked.
        assertFalse(watchList.changeDetected(), "changeDetected() should be false after clear() when no files are being watched");
    }

    /* --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private <T> List<T> getPrivateList(String fieldName) throws Exception {
        Field f = ConfigurationWatchList.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return (List<T>) f.get(watchList);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void clearOnEmptyWatchListLeavesStateConsistent() throws Exception {
        // Arrange: start from a fresh instance (already empty because @BeforeEach cleared it)
        watchList.clear();
        // WHEN
        watchList.clear();
        // THEN
        assertNull(watchList.getMainURL(), "Main URL should remain null");
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "File watch list should stay empty");
        assertTrue(getPrivateList("fileWatchList").isEmpty(), "Internal fileWatchList must stay empty");
        assertTrue(getPrivateList("lastModifiedList").isEmpty(), "Internal lastModifiedList must stay empty");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void postClearAddAndSetMainURLWorkNormally() throws Exception {
        // Clear first.
        watchList.clear();
        // Add a new URL.
        watchList.addToWatchList(sampleUrl);
        // Set a new main URL.
        watchList.setMainURL(sampleUrl);
        // Verify that the collections have grown again.
        // Each call to addToWatchList adds the file *and* its parent directory,
        // therefore we expect two entries.
        assertEquals(2, watchList.getCopyOfFileWatchList().size(), "File watch list should contain the newly added file and its parent directory");
        assertEquals(sampleUrl, watchList.getMainURL(), "Main URL should be stored again after clear()");
        assertEquals(2, getPrivateList("fileWatchList").size(), "Internal fileWatchList size after re‑adding");
        assertEquals(2, getPrivateList("lastModifiedList").size(), "Internal lastModifiedList size after re‑adding");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void clearIsIdempotentWhenCalledTwice() throws Exception {
        // First clear (state becomes empty).
        watchList.clear();
        // Capture state after first clear.
        List<File> afterFirst = watchList.getCopyOfFileWatchList();
        URL mainAfterFirst = watchList.getMainURL();
        // Second clear – should not throw and should leave state unchanged.
        watchList.clear();
        // Verify state unchanged.
        assertNull(watchList.getMainURL(), "Main URL should stay null after second clear()");
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "File watch list should stay empty after second clear()");
        assertEquals(mainAfterFirst, watchList.getMainURL(), "Main URL reference unchanged");
        assertEquals(afterFirst, watchList.getCopyOfFileWatchList(), "External copy reference unchanged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void clearAfterMultipleAdditionsEmptiesAllCollections() throws Exception {
        // Add two more distinct URLs (total 3 files, but each adds its parent directory as well).
        File f2 = new File("second.xml");
        File f3 = new File("third.xml");
        watchList.addToWatchList(f2.toURI().toURL());
        watchList.addToWatchList(f3.toURI().toURL());
        // Pre‑clear assertions.
        // After the initial sample file we have: sample file + its parent (2 entries).
        // Adding f2 adds its file (parent already present) → +1 (3 entries).
        // Adding f3 adds its file (parent already present) → +1 (4 entries).
        assertEquals(4, getPrivateList("fileWatchList").size(), "Pre‑clear fileWatchList should contain four entries (files + shared parent)");
        assertEquals(4, getPrivateList("lastModifiedList").size(), "Pre‑clear lastModifiedList should contain four entries");
        // WHEN
        watchList.clear();
        // THEN
        assertNull(watchList.getMainURL(), "Main URL must be null after clear()");
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "External copy must be empty after clear()");
        assertTrue(getPrivateList("fileWatchList").isEmpty(), "Internal fileWatchList must be empty after clear()");
        assertTrue(getPrivateList("lastModifiedList").isEmpty(), "Internal lastModifiedList must be empty after clear()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void externalCopyIsUnaffectedByClear() throws Exception {
        // Add a second URL so the internal list has size 3 (sample file + parent + second file).
        File second = new File("second.xml");
        watchList.addToWatchList(second.toURI().toURL());
        // Obtain a copy before clearing.
        List<File> externalCopy = watchList.getCopyOfFileWatchList();
        // Expected size: sample file, its parent, and the second file = 3.
        assertEquals(3, externalCopy.size(), "External copy should contain three files before clear()");
        // WHEN
        watchList.clear();
        // THEN
        assertEquals(3, externalCopy.size(), "External copy must retain its size after clear()");
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "Internal list must be empty after clear()");
        assertNull(watchList.getMainURL(), "Main URL must be null after clear()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void clearDoesNotAffectPreviouslyBuiltClone() throws Exception {
        // Prepare original with one entry and a main URL.
        watchList.setMainURL(sampleUrl);
        watchList.addToWatchList(sampleUrl);
        // Build a clone.
        ConfigurationWatchList clone = watchList.buildClone();
        // Verify clone has the same data before clear.
        // The original watch list contains the sample file and its parent directory → 2 entries.
        assertEquals(2, clone.getCopyOfFileWatchList().size(), "Clone should have two files before clear()");
        assertNotNull(clone.getMainURL(), "Clone's mainURL should be set before clear()");
        // Clear the original.
        watchList.clear();
        // Original assertions.
        assertNull(watchList.getMainURL(), "Original mainURL must be null after clear()");
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "Original file watch list must be empty after clear()");
        // Clone must remain unchanged.
        assertEquals(2, clone.getCopyOfFileWatchList().size(), "Clone's file watch list must stay unchanged after original clear()");
        assertNotNull(clone.getMainURL(), "Clone's mainURL must stay unchanged after original clear()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void clearHandlesEncodedMainURLCorrectly() throws Exception {
        // Create a temporary file with a space in its name to get an encoded URL.
        File encodedFile = new File(System.getProperty("java.io.tmpdir"), "some path with space/config.xml");
        // Ensure the parent directories exist.
        encodedFile.getParentFile().mkdirs();
        // The file does not need to exist on disk for the URL handling.
        URL encodedUrl = encodedFile.toURI().toURL();
        // Set the encoded URL as mainURL and add it to the watch list.
        watchList.setMainURL(encodedUrl);
        watchList.addToWatchList(encodedUrl);
        // Verify pre‑clear state.
        // After the initial sample file we have 2 entries.
        // Adding the encoded file adds its file and its own parent directory → +2.
        assertEquals(encodedUrl, watchList.getMainURL(), "Main URL should be the encoded URL before clear()");
        assertEquals(4, watchList.getCopyOfFileWatchList().size(), "File watch list should contain four entries before clear() (files + their parents)");
        // WHEN
        watchList.clear();
        // THEN
        assertNull(watchList.getMainURL(), "Main URL must be null after clear() even if it was encoded");
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "File watch list must be empty after clear()");
        assertTrue(getPrivateList("lastModifiedList").isEmpty(), "lastModifiedList must be empty after clear()");
    }
}
