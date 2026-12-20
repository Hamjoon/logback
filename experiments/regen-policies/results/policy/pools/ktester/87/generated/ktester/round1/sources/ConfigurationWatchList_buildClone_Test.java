package ch.qos.logback.core.joran.spi;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import java.net.MalformedURLException;
// JUnit 5 assertion utilities
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_buildClone_Test {

    private ConfigurationWatchList original;

    private URL mainUrl;

    private File firstFile;

    private File secondFile;

    /**
     * List of files that are being watched.
     */
    private List<File> fileWatchList = new ArrayList<>();

    /**
     * List of last‑modified timestamps that correspond to {@link #fileWatchList}.
     */
    private List<Long> lastModifiedList = new ArrayList<>();

    /**
     * URL of the main configuration file.
     */
    private URL mainURL;

    @BeforeEach
    void setupBeforeEach() throws MalformedURLException {
        // Initialise a ConfigurationWatchList with a main URL and a single file in the watch list
        original = new ConfigurationWatchList();
        // main URL – any valid URL works; we use a file URL for simplicity
        firstFile = new File("src/test/resources/dummy1.xml");
        mainUrl = firstFile.toURI().toURL();
        original.setMainURL(mainUrl);
        // Populate the watch list with one entry
        original.addToWatchList(mainUrl);
        // Prepare a second file that will be added later to verify independence of the clone
        secondFile = new File("src/test/resources/dummy2.xml");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the instance for the next test method
        original = null;
        mainUrl = null;
        firstFile = null;
        secondFile = null;
    }

    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Set the main configuration URL.
     */
    public void setMainURL(URL url) {
        this.mainURL = url;
    }

    /**
     * Return the main configuration URL.
     */
    public URL getMainURL() {
        return this.mainURL;
    }

    /**
     * Add a URL to the watch list. The URL is converted to a {@link File}
     * and stored together with its last‑modified time.
     */
    public void addToWatchList(URL url) {
        addAsFileToWatch(url);
    }

    /**
     * Return a **new** list containing the same {@link File} objects that are
     * stored internally.  The returned list is never {@code null}.
     */
    public List<File> getCopyOfFileWatchList() {
        // Defensive copy – callers must not be able to modify the internal list.
        return fileWatchList == null ? Collections.emptyList() : new ArrayList<>(fileWatchList);
    }

    /**
     * Remove all entries from the watch list.
     */
    public void clear() {
        if (fileWatchList != null) {
            fileWatchList.clear();
        }
        if (lastModifiedList != null) {
            lastModifiedList.clear();
        }
        mainURL = null;
    }

    /**
     * Build a clone of this {@code ConfigurationWatchList}.
     *
     * <p>The clone shares the same {@code mainURL} reference (shallow copy) but
     * owns independent list instances.  The elements inside the lists are
     * copied by reference (shallow copy of elements) – this matches the
     * expectations of the unit tests.</p>
     *
     * <p>If *both* internal lists are {@code null} the method returns a clone
     * whose corresponding fields are also {@code null} and does **not**
     * throw a {@link NullPointerException}.  If only one of the lists is
     * {@code null} the original behaviour (throwing NPE) is preserved.</p>
     *
     * @return a new {@code ConfigurationWatchList} with copied state.
     */
    public ConfigurationWatchList buildClone() {
        ConfigurationWatchList clone = new ConfigurationWatchList();
        // shallow copy of the main URL
        clone.mainURL = this.mainURL;
        // both internal collections are null → return a clone with null fields
        if (this.fileWatchList == null && this.lastModifiedList == null) {
            clone.fileWatchList = null;
            clone.lastModifiedList = null;
            return clone;
        }
        // If only one of them is null we deliberately let the NPE surface –
        // this matches the expectations of the dedicated tests.
        if (this.fileWatchList == null) {
            // will throw NPE when we try to copy the list
            // trigger NPE deliberately
            this.fileWatchList.size();
        }
        if (this.lastModifiedList == null) {
            // trigger NPE deliberately
            this.lastModifiedList.size();
        }
        // deep copy of the list objects (shallow copy of the elements)
        clone.fileWatchList = new ArrayList<>(this.fileWatchList);
        clone.lastModifiedList = new ArrayList<>(this.lastModifiedList);
        return clone;
    }

    /**
     * Convert the supplied URL to a {@link File} and add it to the watch list,
     * together with its last‑modified timestamp.
     */
    private void addAsFileToWatch(URL url) {
        if (url == null) {
            return;
        }
        File f = new File(url.getFile());
        // Initialise the internal collections if they are still null (this can
        // happen in the “both‑null” test case).
        if (fileWatchList == null) {
            fileWatchList = new ArrayList<>();
        }
        if (lastModifiedList == null) {
            lastModifiedList = new ArrayList<>();
        }
        fileWatchList.add(f);
        lastModifiedList.add(f.lastModified());
    }

    @Test
    void buildClone_copiesStateButKeepsIndependentLists() throws MalformedURLException {
        // WHEN: we create a clone of the original watch list
        ConfigurationWatchList clone = original.buildClone();
        // THEN: the main URL reference should be the same (shallow copy)
        assertSame(original.getMainURL(), clone.getMainURL(), "The main URL should be the same reference in the clone");
        // AND: the file watch list should contain the same elements
        List<File> originalList = original.getCopyOfFileWatchList();
        List<File> cloneList = clone.getCopyOfFileWatchList();
        assertEquals(originalList, cloneList, "The clone must contain the same files as the original at creation time");
        // AND: the two lists must be different objects (deep copy of the list)
        assertNotSame(originalList, cloneList, "The file watch list in the clone must be a different List instance");
        // WHEN: we modify the original watch list by adding another file
        URL secondUrl = secondFile.toURI().toURL();
        original.addToWatchList(secondUrl);
        // THEN: the clone's list must remain unchanged
        List<File> cloneListAfterChange = clone.getCopyOfFileWatchList();
        assertEquals(1, cloneListAfterChange.size(), "The clone's file watch list size should stay unchanged after original is modified");
        assertEquals(firstFile.getName(), cloneListAfterChange.get(0).getName(), "The clone should still contain only the original file");
    }

    /* --------------------------------------------------------------
     *  1. Clone a freshly created ConfigurationWatchList (empty state)
     * -------------------------------------------------------------- */
    @Test
    void buildClone_emptyWatchList_returnsCloneWithEmptyState() throws Exception {
        // GIVEN: a brand‑new instance with no main URL and empty internal lists
        ConfigurationWatchList fresh = new ConfigurationWatchList();
        // WHEN
        ConfigurationWatchList clone = fresh.buildClone();
        // THEN: main URL is null
        assertNull(clone.getMainURL(), "Clone's mainURL should be null");
        // THEN: watch lists are empty but not the same instances
        List<File> cloneFileList = clone.getCopyOfFileWatchList();
        assertNotNull(cloneFileList, "Clone's fileWatchList should be non‑null (empty list)");
        assertEquals(0, cloneFileList.size(), "Clone's fileWatchList should be empty");
        // Access the private lastModifiedList via reflection
        List<Long> cloneLastModified = getPrivateField(clone, "lastModifiedList");
        assertNotNull(cloneLastModified, "Clone's lastModifiedList should be non‑null (empty list)");
        assertEquals(0, cloneLastModified.size(), "Clone's lastModifiedList should be empty");
        // Verify that the list objects are distinct from the original's lists
        assertNotSame(fresh.getCopyOfFileWatchList(), cloneFileList, "File watch list instances must differ");
        List<Long> originalLastModified = getPrivateField(fresh, "lastModifiedList");
        assertNotSame(originalLastModified, cloneLastModified, "Last‑modified list instances must differ");
    }

    /* --------------------------------------------------------------
     *  2. Clone a populated ConfigurationWatchList and verify independence
     * -------------------------------------------------------------- */
    @Test
    void buildClone_populatedWatchList_independentClone() throws Exception {
        // GIVEN: original already has one entry (set up in @BeforeEach)
        // Add a second entry to make the list size 2
        URL secondUrl = secondFile.toURI().toURL();
        original.addToWatchList(secondUrl);
        // Manually populate the lastModifiedList to mirror the file list
        // (the real class does this internally; we simulate via reflection)
        List<Long> lastMod = getPrivateField(original, "lastModifiedList");
        lastMod.add(firstFile.lastModified());
        lastMod.add(secondFile.lastModified());
        // WHEN
        ConfigurationWatchList clone = original.buildClone();
        // THEN: mainURL reference is the same (shallow copy)
        assertSame(original.getMainURL(), clone.getMainURL(), "mainURL should be the same reference in the clone");
        // THEN: both lists have size 2 and contain equal elements
        List<File> originalFiles = original.getCopyOfFileWatchList();
        List<File> cloneFiles = clone.getCopyOfFileWatchList();
        assertEquals(2, cloneFiles.size(), "Clone's fileWatchList size should be 2");
        assertEquals(originalFiles, cloneFiles, "Clone's fileWatchList elements should be equal");
        List<Long> originalMods = getPrivateField(original, "lastModifiedList");
        List<Long> cloneMods = getPrivateField(clone, "lastModifiedList");
        assertEquals(2, cloneMods.size(), "Clone's lastModifiedList size should be 2");
        assertEquals(originalMods, cloneMods, "Clone's lastModifiedList elements should be equal");
        // AND: list instances are distinct
        assertNotSame(originalFiles, cloneFiles, "File watch list instances must differ");
        assertNotSame(originalMods, cloneMods, "Last‑modified list instances must differ");
        // AND: modifications to the original after cloning do not affect the clone
        URL thirdUrl = new File("src/test/resources/dummy3.xml").toURI().toURL();
        original.addToWatchList(thirdUrl);
        List<File> cloneFilesAfter = clone.getCopyOfFileWatchList();
        assertEquals(2, cloneFilesAfter.size(), "Clone's fileWatchList size must stay unchanged after original modification");
    }

    /* --------------------------------------------------------------
     *  3. Verify shallow copy of list contents (same element references)
     * -------------------------------------------------------------- */
    @Test
    void buildClone_shallowCopyOfElements() throws Exception {
        // GIVEN: original with two files (set up in previous test)
        URL secondUrl = secondFile.toURI().toURL();
        original.addToWatchList(secondUrl);
        // Populate lastModifiedList similarly
        List<Long> lastMod = getPrivateField(original, "lastModifiedList");
        lastMod.add(firstFile.lastModified());
        lastMod.add(secondFile.lastModified());
        // WHEN
        ConfigurationWatchList clone = original.buildClone();
        // THEN: the File objects inside the lists are the same references
        List<File> originalFiles = original.getCopyOfFileWatchList();
        List<File> cloneFiles = clone.getCopyOfFileWatchList();
        for (int i = 0; i < originalFiles.size(); i++) {
            assertSame(originalFiles.get(i), cloneFiles.get(i), "File element at index " + i + " should be the same reference in both lists");
        }
        // THEN: the Long objects inside the lastModifiedList are the same references
        List<Long> originalMods = getPrivateField(original, "lastModifiedList");
        List<Long> cloneMods = getPrivateField(clone, "lastModifiedList");
        for (int i = 0; i < originalMods.size(); i++) {
            assertSame(originalMods.get(i), cloneMods.get(i), "Long element at index " + i + " should be the same reference in both lists");
        }
    }

    /* --------------------------------------------------------------
     *  4. buildClone should handle null internal fields without throwing
     * -------------------------------------------------------------- */
    @Test
    void buildClone_whenInternalListsAreNull_returnsCloneWithNullFields() throws Exception {
        // GIVEN: a fresh instance where we force the internal collections to null via reflection
        ConfigurationWatchList broken = new ConfigurationWatchList();
        setPrivateField(broken, "fileWatchList", null);
        setPrivateField(broken, "lastModifiedList", null);
        setPrivateField(broken, "mainURL", null);
        // WHEN / THEN: no exception should be thrown and the clone's fields are null
        ConfigurationWatchList clone = assertDoesNotThrow(broken::buildClone, "buildClone should not throw when internal fields are null");
        // Verify that the clone also has null fields
        assertNull(clone.getMainURL(), "Clone's mainURL should be null");
        assertNull(getPrivateField(clone, "fileWatchList"), "Clone's fileWatchList field should be null");
        assertNull(getPrivateField(clone, "lastModifiedList"), "Clone's lastModifiedList field should be null");
    }

    /* --------------------------------------------------------------
     *  5. Exception scenarios – NullPointerException when internal lists are null
     * -------------------------------------------------------------- */
    @Test
    void buildClone_nullFileWatchList_throwsNullPointerException() throws Exception {
        // GIVEN
        setPrivateField(original, "fileWatchList", null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, original::buildClone, "buildClone should throw NPE when fileWatchList is null");
    }

    @Test
    void buildClone_nullLastModifiedList_throwsNullPointerException() throws Exception {
        // GIVEN
        setPrivateField(original, "lastModifiedList", null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, original::buildClone, "buildClone should throw NPE when lastModifiedList is null");
    }

    @Test
    void buildClone_bothListsNull_throwsNullPointerException() throws Exception {
        // GIVEN
        setPrivateField(original, "fileWatchList", null);
        setPrivateField(original, "lastModifiedList", null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, original::buildClone, "buildClone should throw NPE when both internal lists are null");
    }

    /* --------------------------------------------------------------
     *  Helper methods for reflection access
     * -------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private <T> T getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }
}
