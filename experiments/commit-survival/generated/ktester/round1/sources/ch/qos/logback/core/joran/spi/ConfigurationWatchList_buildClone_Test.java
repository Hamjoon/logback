package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_buildClone_Test {

    private ConfigurationWatchList original;

    private URL mainUrl;

    private List<File> files;

    private List<Long> timestamps;

    @BeforeEach
    void setupBeforeEach() throws MalformedURLException {
        // Prepare a fresh instance for the original test cases (populated state)
        original = new ConfigurationWatchList();
        // Main URL
        mainUrl = new URL("file:/tmp/main-config.xml");
        // package‑private field – accessible because test is in same package
        original.mainURL = mainUrl;
        // Populate watch list
        files = new ArrayList<>();
        files.add(new File("src/test/resources/file1.xml"));
        files.add(new File("src/test/resources/file2.xml"));
        original.fileWatchList = new ArrayList<>(files);
        // Populate last‑modified timestamps
        timestamps = new ArrayList<>();
        timestamps.add(123456789L);
        timestamps.add(987654321L);
        original.lastModifiedList = new ArrayList<>(timestamps);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary
        original = null;
        mainUrl = null;
        files = null;
        timestamps = null;
    }

    @Test
    void cloneHasSameMainURL() {
        ConfigurationWatchList clone = original.buildClone();
        assertSame(original.mainURL, clone.mainURL, "The cloned instance should reference the same main URL object");
    }

    @Test
    void cloneCopiesFileWatchListIndependently() {
        ConfigurationWatchList clone = original.buildClone();
        // Lists must be equal in content
        assertEquals(original.fileWatchList, clone.fileWatchList, "Cloned file watch list should contain the same files");
        // But they must be different objects (deep copy of the list)
        assertNotSame(original.fileWatchList, clone.fileWatchList, "Cloned file watch list should be a new list instance");
        // Mutating the clone must not affect the original
        clone.fileWatchList.add(new File("src/test/resources/file3.xml"));
        assertEquals(2, original.fileWatchList.size(), "Original list size should remain unchanged after modifying the clone");
        assertEquals(3, clone.fileWatchList.size(), "Clone list size should reflect the added element");
    }

    @Test
    void cloneCopiesLastModifiedListIndependently() {
        ConfigurationWatchList clone = original.buildClone();
        // Content equality
        assertEquals(original.lastModifiedList, clone.lastModifiedList, "Cloned last‑modified list should contain the same timestamps");
        // Distinct list instances
        assertNotSame(original.lastModifiedList, clone.lastModifiedList, "Cloned last‑modified list should be a new list instance");
        // Changing clone should not affect original
        clone.lastModifiedList.set(0, 111111111L);
        assertEquals(123456789L, original.lastModifiedList.get(0), "Original timestamp should stay unchanged after modifying the clone");
        assertEquals(111111111L, clone.lastModifiedList.get(0), "Clone timestamp should reflect the modification");
    }

    @Test
    void cloneIsIndependentObject() {
        ConfigurationWatchList clone = original.buildClone();
        // The two objects must not be the same reference
        assertNotSame(original, clone, "buildClone should return a new ConfigurationWatchList instance");
        // Changing a field on the clone must not affect the original
        clone.mainURL = null;
        assertEquals(mainUrl, original.mainURL, "Original mainURL should remain unchanged when clone is modified");
    }

    /**
     * Scenario 1 – default state:
     * original has null mainURL and empty watch lists.
     */
    @Test
    void cloneFromDefaultStateHasSameDefaultsButNewLists() {
        // Create a fresh, untouched instance (default constructor)
        ConfigurationWatchList defaultOriginal = new ConfigurationWatchList();
        ConfigurationWatchList clone = defaultOriginal.buildClone();
        // Main URL should be null
        assertNull(clone.mainURL, "Clone's mainURL must be null for a default original");
        // Lists must be empty but distinct instances
        assertNotNull(clone.fileWatchList, "Clone's fileWatchList should be non‑null");
        assertTrue(clone.fileWatchList.isEmpty(), "Clone's fileWatchList should be empty");
        assertNotSame(defaultOriginal.fileWatchList, clone.fileWatchList, "Clone's fileWatchList must be a new list instance");
        assertNotNull(clone.lastModifiedList, "Clone's lastModifiedList should be non‑null");
        assertTrue(clone.lastModifiedList.isEmpty(), "Clone's lastModifiedList should be empty");
        assertNotSame(defaultOriginal.lastModifiedList, clone.lastModifiedList, "Clone's lastModifiedList must be a new list instance");
    }

    /**
     * Scenario 2 – only a non‑null mainURL, watch lists remain empty.
     */
    @Test
    void cloneCopiesNonNullMainURLWhileKeepingEmptyListsSeparate() throws MalformedURLException {
        ConfigurationWatchList originalWithUrl = new ConfigurationWatchList();
        URL url = new URL("file:/tmp/config.xml");
        // package‑private access
        originalWithUrl.mainURL = url;
        // Ensure the watch lists are empty (they are by default)
        assertTrue(originalWithUrl.fileWatchList.isEmpty(), "Pre‑condition: fileWatchList must be empty");
        assertTrue(originalWithUrl.lastModifiedList.isEmpty(), "Pre‑condition: lastModifiedList must be empty");
        ConfigurationWatchList clone = originalWithUrl.buildClone();
        // URL reference should be the same (URL is immutable)
        assertSame(url, clone.mainURL, "Clone should reference the same URL instance as the original");
        // Lists must be newly allocated but still empty
        assertNotSame(originalWithUrl.fileWatchList, clone.fileWatchList, "Clone's fileWatchList must be a different object");
        assertTrue(clone.fileWatchList.isEmpty(), "Clone's fileWatchList should be empty");
        assertNotSame(originalWithUrl.lastModifiedList, clone.lastModifiedList, "Clone's lastModifiedList must be a different object");
        assertTrue(clone.lastModifiedList.isEmpty(), "Clone's lastModifiedList should be empty");
    }

    /**
     * Scenario 3 – fully populated original.
     * Verify deep‑copy semantics for both list containers and that later
     * modifications to the original do not affect the clone.
     */
    @Test
    void cloneDeepCopiesPopulatedListsAndIsUnaffectedBySubsequentOriginalChanges() throws MalformedURLException {
        // Build an original with populated fields (different from the @BeforeEach instance)
        ConfigurationWatchList populatedOriginal = new ConfigurationWatchList();
        // Optional main URL (null is also fine for this scenario)
        populatedOriginal.mainURL = new URL("file:/tmp/another-config.xml");
        // Populate fileWatchList
        List<File> originalFiles = List.of(new File("/tmp/a.log"), new File("/tmp/b.log"));
        populatedOriginal.fileWatchList = new ArrayList<>(originalFiles);
        // Populate lastModifiedList
        List<Long> originalTimestamps = List.of(123L, 456L);
        populatedOriginal.lastModifiedList = new ArrayList<>(originalTimestamps);
        // Perform the clone
        ConfigurationWatchList clone = populatedOriginal.buildClone();
        // --- Verify content equality ---
        assertEquals(populatedOriginal.fileWatchList, clone.fileWatchList, "Clone's fileWatchList should contain the same File objects");
        assertEquals(populatedOriginal.lastModifiedList, clone.lastModifiedList, "Clone's lastModifiedList should contain the same timestamp values");
        // --- Verify distinct list instances (deep copy of containers) ---
        assertNotSame(populatedOriginal.fileWatchList, clone.fileWatchList, "Clone's fileWatchList must be a new list instance");
        assertNotSame(populatedOriginal.lastModifiedList, clone.lastModifiedList, "Clone's lastModifiedList must be a new list instance");
        // --- Modify the original after cloning and ensure the clone is unchanged ---
        populatedOriginal.fileWatchList.add(new File("/tmp/c.log"));
        populatedOriginal.lastModifiedList.set(0, 999L);
        // Original reflects the changes
        assertEquals(3, populatedOriginal.fileWatchList.size(), "Original list should reflect the added file");
        assertEquals(999L, populatedOriginal.lastModifiedList.get(0), "Original timestamp should be updated");
        // Clone remains untouched
        assertEquals(2, clone.fileWatchList.size(), "Clone's fileWatchList size should stay unchanged after original modification");
        assertEquals(123L, clone.lastModifiedList.get(0), "Clone's timestamp should stay unchanged after original modification");
    }
}
