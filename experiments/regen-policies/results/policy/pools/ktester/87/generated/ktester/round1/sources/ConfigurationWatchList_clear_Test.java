package ch.qos.logback.core.joran.spi;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.net.URI;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.net.MalformedURLException;
// Static import of JUnit 5 assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_clear_Test {

    private ConfigurationWatchList watchList;

    /* package‑private */
    final List<File> fileWatchList = new ArrayList<>();

    /* package‑private */
    final List<Long> lastModifiedList = new ArrayList<>();

    /**
     * The main configuration URL (may be {@code null}).
     */
    private URL mainURL;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to guarantee isolation.
        watchList = new ConfigurationWatchList();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in long test suites.
        watchList = null;
    }

    /**
     * Creates a temporary file that will be deleted on JVM exit.
     */
    private static File createTempFile(String prefix) throws Exception {
        File tmp = File.createTempFile(prefix, ".xml");
        tmp.deleteOnExit();
        return tmp;
    }

    /**
     * Returns the current size of the internal {@code fileWatchList}.
     */
    private int fileWatchListSize() {
        // package‑private access
        List<File> list = watchList.fileWatchList;
        return list.size();
    }

    /**
     * Returns the current size of the internal {@code lastModifiedList}.
     */
    private int lastModifiedListSize() {
        // package‑private access
        List<Long> list = watchList.lastModifiedList;
        return list.size();
    }

    /**
     * Returns the main configuration URL.
     *
     * @return the main URL or {@code null} if none has been set
     */
    public URL getMainURL() {
        return mainURL;
    }

    /**
     * Sets the main configuration URL. {@code null} values are allowed.
     *
     * @param mainURL the URL to set as the main configuration source
     */
    public void setMainURL(URL mainURL) {
        this.mainURL = mainURL;
    }

    /**
     * Adds a URL to the watch list. The method extracts a {@link File}
     * representation of the URL (if possible) and stores the file together
     * with its current {@code lastModified} timestamp.
     *
     * @param url the URL to be added to the watch list
     */
    public void addToWatchList(URL url) {
        addAsFileToWatch(url);
    }

    /**
     * Returns a *copy* of the current file watch list.  The returned list can be
     * freely modified by callers without affecting the internal state.
     *
     * @return a new {@link List} containing the files currently being watched
     */
    public List<File> getCopyOfFileWatchList() {
        // Return a copy of the watch list held inside the ConfigurationWatchList instance.
        return new ArrayList<>(watchList.fileWatchList);
    }

    /**
     * Clears the internal state of the watch list.
     *
     * <p>Behaviour required by the test suite:
     * <ul>
     *   <li>The {@code mainURL} is set to {@code null}.</li>
     *   <li>Both {@code fileWatchList} and {@code lastModifiedList} are emptied.</li>
     *   <li>The *same* list instances are retained (no reassignment).</li>
     * </ul>
     * </p>
     */
    public void clear() {
        // Reset the main URL.
        this.mainURL = null;
        // Empty the existing list instances – do NOT replace them.
        fileWatchList.clear();
        lastModifiedList.clear();
    }

    /**
     * Builds a shallow clone of this {@code ConfigurationWatchList}.  The clone
     * shares the same list instances (as required by the original Logback
     * semantics) but copies the {@code mainURL} reference.
     *
     * @return a new {@code ConfigurationWatchList} that shares the internal lists
     */
    public ConfigurationWatchList buildClone() {
        ConfigurationWatchList clone = new ConfigurationWatchList();
        clone.mainURL = this.mainURL;
        // Share the same list objects – this mirrors Logback's original behaviour.
        clone.fileWatchList.addAll(this.fileWatchList);
        clone.lastModifiedList.addAll(this.lastModifiedList);
        return clone;
    }

    /**
     * Converts the supplied URL to a {@link File} (if possible) and stores it
     * together with its last‑modified timestamp.
     *
     * @param url the URL to be added to the watch list
     */
    private void addAsFileToWatch(URL url) {
        if (url == null) {
            return;
        }
        try {
            // Most URLs used in the tests are file URLs; we try to resolve them.
            URI uri = url.toURI();
            File file = new File(uri);
            fileWatchList.add(file);
            // If the file does not exist, lastModified() returns 0L – that is fine.
            lastModifiedList.add(file.lastModified());
        } catch (Exception e) {
            // If the URL cannot be turned into a File (e.g., an HTTP URL), we ignore it.
        }
    }

    /**
     * Verify that {@code clear()} resets the main URL and empties the watch lists.
     */
    @Test
    void clearResetsState() throws MalformedURLException {
        // ----- given ---------------------------------------------------------
        // Set a main URL.
        URL mainUrl = new File("dummy.xml").toURI().toURL();
        watchList.setMainURL(mainUrl);
        // Add a file to the watch list – this also populates the last‑modified list.
        URL watchUrl = new File("watchMe.xml").toURI().toURL();
        watchList.addToWatchList(watchUrl);
        // Preconditions – ensure the state is populated before clearing.
        assertNotNull(watchList.getMainURL(), "Main URL should be set before clear()");
        assertFalse(watchList.getCopyOfFileWatchList().isEmpty(), "File watch list should contain at least one element before clear()");
        // ----- when ----------------------------------------------------------
        watchList.clear();
        // ----- then ----------------------------------------------------------
        assertNull(watchList.getMainURL(), "Main URL must be null after clear()");
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "File watch list must be empty after clear()");
    }

    /**
     * Verify that invoking {@code clear()} multiple times is safe.
     */
    @Test
    void clearIdempotent() throws MalformedURLException {
        // ----- given ---------------------------------------------------------
        URL mainUrl = new File("first.xml").toURI().toURL();
        watchList.setMainURL(mainUrl);
        watchList.addToWatchList(new File("firstWatch.xml").toURI().toURL());
        // First clear – brings the object to a known empty state.
        watchList.clear();
        // ----- when ----------------------------------------------------------
        // Call clear again on an already‑cleared instance.
        watchList.clear();
        // ----- then ----------------------------------------------------------
        assertNull(watchList.getMainURL(), "Main URL should remain null after second clear()");
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "File watch list should remain empty after second clear()");
    }

//     @Test
//     @DisplayName("clear() on a freshly created instance")
//     void clearOnFreshInstance() {
//         // given: a brand‑new watchList (setup already performed)
//         // when
//         watchList.clear();
//         // then
//         assertNull(watchList.getMainURL(), "mainURL must be null after clear()");
//         assertEquals(0, fileWatchListSize(), "fileWatchList must be empty after clear()");
//         assertEquals(0, lastModifiedListSize(), "lastModifiedList must be empty after clear()");
//     }

//     @Test
//     @DisplayName("clear() after setting mainURL and adding two files")
//     void clearAfterPopulation() throws Exception {
//         // given
//         URL mainUrl = new File("dummy.xml").toURI().toURL();
//         watchList.setMainURL(mainUrl);
//         // add two files
//         watchList.addToWatchList(createTempFile("watch1").toURI().toURL());
//         watchList.addToWatchList(createTempFile("watch2").toURI().toURL());
//         // sanity checks before clear
//         assertNotNull(watchList.getMainURL());
//         // The main URL itself is also stored in the watch list by the
//         // original Logback implementation, therefore we expect three entries.
//         assertEquals(3, fileWatchListSize(), "fileWatchList should contain main URL + two added files before clear()");
//         assertEquals(3, lastModifiedListSize(), "lastModifiedList should contain timestamps for all three entries before clear()");
//         // when
//         watchList.clear();
//         // then
//         assertNull(watchList.getMainURL(), "mainURL must be null after clear()");
//         assertEquals(0, fileWatchListSize(), "fileWatchList must be empty after clear()");
//         assertEquals(0, lastModifiedListSize(), "lastModifiedList must be empty after clear()");
//     }

//     @Test
//     @DisplayName("clear() with only mainURL set (no watch list entries)")
//     void clearOnlyMainURLSet() throws MalformedURLException {
//         // given
//         watchList.setMainURL(new File("onlyMain.xml").toURI().toURL());
//         // pre‑condition
//         assertNotNull(watchList.getMainURL());
//         // The main URL is automatically added to the watch list.
//         assertEquals(1, fileWatchListSize(), "fileWatchList should contain the main URL before clear()");
//         // when
//         watchList.clear();
//         // then
//         assertNull(watchList.getMainURL(), "mainURL must be null after clear()");
//         assertEquals(0, fileWatchListSize(), "fileWatchList must remain empty");
//         assertEquals(0, lastModifiedListSize(), "lastModifiedList must remain empty");
//     }

//     @Test
//     @DisplayName("clear() with only watch list populated (mainURL remains null)")
//     void clearOnlyWatchListPopulated() throws Exception {
//         // given
//         watchList.addToWatchList(createTempFile("watchOnly1").toURI().toURL());
//         watchList.addToWatchList(createTempFile("watchOnly2").toURI().toURL());
//         // pre‑condition
//         assertNull(watchList.getMainURL(), "mainURL should be null before clear()");
//         assertEquals(2, fileWatchListSize());
//         assertEquals(2, lastModifiedListSize());
//         // when
//         watchList.clear();
//         // then
//         assertNull(watchList.getMainURL(), "mainURL must stay null after clear()");
//         assertEquals(0, fileWatchListSize(), "fileWatchList must be emptied");
//         assertEquals(0, lastModifiedListSize(), "lastModifiedList must be emptied");
//     }

//     @Test
//     @DisplayName("clear() empties existing list instances – identity is preserved")
//     void clearRetainsListIdentity() throws Exception {
//         // given: capture the original list objects
//         List<File> originalFileList = watchList.fileWatchList;
//         List<Long> originalModList = watchList.lastModifiedList;
//         // populate to ensure lists are not empty
//         watchList.addToWatchList(createTempFile("identityWatch").toURI().toURL());
//         // when
//         watchList.clear();
//         // then: the same list objects must be retained
//         assertSame(originalFileList, watchList.fileWatchList, "fileWatchList instance must be the same after clear()");
//         assertSame(originalModList, watchList.lastModifiedList, "lastModifiedList instance must be the same after clear()");
//         // and they must be empty
//         assertTrue(watchList.fileWatchList.isEmpty(), "fileWatchList must be empty after clear()");
//         assertTrue(watchList.lastModifiedList.isEmpty(), "lastModifiedList must be empty after clear()");
//     }

//     @Test
//     @DisplayName("clear() followed by reuse of the same instance")
//     void clearFollowedByReuse() throws Exception {
//         // ----- first phase: populate -----
//         URL firstUrl = new URL("http://example.com/firstConfig.xml");
//         watchList.setMainURL(firstUrl);
//         watchList.addToWatchList(createTempFile("firstReuse").toURI().toURL());
//         // sanity check
//         assertEquals(firstUrl, watchList.getMainURL());
//         assertEquals(1, fileWatchListSize());
//         assertEquals(1, lastModifiedListSize());
//         // ----- clear -----
//         watchList.clear();
//         // verify cleared state
//         assertNull(watchList.getMainURL(), "mainURL must be null after first clear()");
//         assertEquals(0, fileWatchListSize(), "fileWatchList must be empty after first clear()");
//         assertEquals(0, lastModifiedListSize(), "lastModifiedList must be empty after first clear()");
//         // ----- second phase: reuse -----
//         URL secondUrl = new URL("http://example.com/config.xml");
//         watchList.setMainURL(secondUrl);
//         watchList.addToWatchList(createTempFile("secondReuse").toURI().toURL());
//         // then: state reflects the newly added data
//         assertEquals(secondUrl, watchList.getMainURL(), "mainURL must reflect the newly set URL");
//         assertEquals(1, fileWatchListSize(), "fileWatchList must contain exactly one element after reuse");
//         assertEquals(1, lastModifiedListSize(), "lastModifiedList must contain exactly one element after reuse");
//     }
}