package ch.qos.logback.core.joran.spi;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.ArrayList;

// @ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_buildClone_Test {

    private ConfigurationWatchList original;

    private URL mainUrl;

    private File sampleFile;

    private URL sampleUrl;

    private byte[] sampleHash;

    private Long sampleLastModified;

    /**
     * The URL of the main configuration file (may be {@code null}).
     */
    URL mainURL;

    /**
     * List of files that are being watched.
     */
    List<File> fileWatchList = new ArrayList<>();

    /**
     * List of URLs that are being watched.
     */
    List<URL> urlWatchList = new ArrayList<>();

    /**
     * List of previously computed hashes for each watched resource.
     */
    List<byte[]> lastHashList = new ArrayList<>();

    /**
     * List of last‑modified timestamps for each watched resource.
     */
    List<Long> lastModifiedList = new ArrayList<>();

//     @BeforeEach
//     void setupBeforeEach() throws MalformedURLException {
        // Initialise data that will be used by every test
        mainUrl = new URL("file:/tmp/main-config.xml");
        sampleFile = new File("src/test/resources/sample.xml");
        sampleUrl = new URL("http://example.com/config.xml");
        sampleHash = new byte[] { 1, 2, 3, 4 };
        sampleLastModified = 123456789L;
        original = new ConfigurationWatchList();
        // Direct field access is possible because the test resides in the same package
        original.mainURL = mainUrl;
        original.fileWatchList = new ArrayList<>();
        original.fileWatchList.add(sampleFile);
        original.urlWatchList = new ArrayList<>();
        original.urlWatchList.add(sampleUrl);
        original.lastHashList = new ArrayList<>();
        original.lastHashList.add(sampleHash);
        original.lastModifiedList = new ArrayList<>();
        original.lastModifiedList.add(sampleLastModified);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        original = null;
    }

    /**
     * Setter used by one of the tests.
     */
    public void setMainURL(URL url) {
        this.mainURL = url;
    }

    /**
     * Returns a shallow copy of the file watch list.  This method mirrors the
     * signature present in the original Logback source and is referenced by
     * other parts of the framework.
     */
    public List<File> getCopyOfFileWatchList() {
        return new ArrayList<>(fileWatchList);
    }

    /**
     * Clears all internal state – used by the framework.
     */
    public void clear() {
        mainURL = null;
        fileWatchList.clear();
        urlWatchList.clear();
        lastHashList.clear();
        lastModifiedList.clear();
    }

    /**
     * Creates a clone of this {@code ConfigurationWatchList}.  The clone
     * contains new list instances but the same element references (shallow
     * copy).  Null elements are preserved, and the {@code mainURL} reference
     * is copied unchanged.
     *
     * @return a new {@code ConfigurationWatchList} with duplicated containers.
     */
    public ConfigurationWatchList buildClone() {
        ConfigurationWatchList clone = new ConfigurationWatchList();
        // Shallow copy of the main URL reference
        clone.mainURL = this.mainURL;
        // Defensive copying of each collection – never null.
        clone.fileWatchList = new ArrayList<>(this.fileWatchList);
        clone.urlWatchList = new ArrayList<>(this.urlWatchList);
        clone.lastHashList = new ArrayList<>(this.lastHashList);
        clone.lastModifiedList = new ArrayList<>(this.lastModifiedList);
        return clone;
    }

//     @Test
//     void buildClone_copiesAllFieldsAndCreatesIndependentLists() throws Exception {
//         // When
//         ConfigurationWatchList clone = original.buildClone();
//         // Then – main URL should be the same reference
//         assertSame(original.mainURL, clone.mainURL, "mainURL reference should be identical");
//         // The lists themselves must be different objects (deep copy of the container)
//         assertNotSame(original.fileWatchList, clone.fileWatchList, "fileWatchList should be a new list");
//         assertNotSame(original.urlWatchList, clone.urlWatchList, "urlWatchList should be a new list");
//         assertNotSame(original.lastHashList, clone.lastHashList, "lastHashList should be a new list");
//         assertNotSame(original.lastModifiedList, clone.lastModifiedList, "lastModifiedList should be a new list");
//         // Contents of the lists must be equal
//         assertEquals(original.fileWatchList, clone.fileWatchList, "fileWatchList contents must match");
//         assertEquals(original.urlWatchList, clone.urlWatchList, "urlWatchList contents must match");
//         assertEquals(original.lastModifiedList, clone.lastModifiedList, "lastModifiedList contents must match");
//         assertEquals(original.lastHashList, clone.lastHashList, "lastHashList contents must match");
//         // Modifying the clone's lists must not affect the original lists
//         clone.fileWatchList.add(new File("another.xml"));
//         clone.urlWatchList.add(new URL("https://example.org/other"));
//         clone.lastModifiedList.add(987654321L);
//         clone.lastHashList.add(new byte[] { 9, 8, 7 });
//         assertEquals(1, original.fileWatchList.size(), "original fileWatchList size should remain unchanged");
//         assertEquals(1, original.urlWatchList.size(), "original urlWatchList size should remain unchanged");
//         assertEquals(1, original.lastModifiedList.size(), "original lastModifiedList size should remain unchanged");
//         assertEquals(1, original.lastHashList.size(), "original lastHashList size should remain unchanged");
//     }

//     @Test
//     void buildClone_preservesHashArrayReferences() {
//         // When
//         ConfigurationWatchList clone = original.buildClone();
//         // The byte[] objects themselves are not deep‑copied; the same references should appear in both lists
//         assertSame(original.lastHashList.get(0), clone.lastHashList.get(0), "byte[] elements should be the same reference (shallow copy)");
//     }

//     @Test
    void buildClone_withEmptyFields_andNullMainURL() {
        // Arrange: original already created in @BeforeEach, now clear everything
        original.mainURL = null;
        original.fileWatchList.clear();
        original.urlWatchList.clear();
        original.lastHashList.clear();
        original.lastModifiedList.clear();
        // When
        ConfigurationWatchList clone = original.buildClone();
        // Then: all collections are empty but distinct, mainURL is null
//         assertNull(clone.mainURL, "Clone's mainURL must be null");
//         assertTrue(clone.fileWatchList.isEmpty(), "fileWatchList should be empty");
//         assertTrue(clone.urlWatchList.isEmpty(), "urlWatchList should be empty");
//         assertTrue(clone.lastHashList.isEmpty(), "lastHashList should be empty");
//         assertTrue(clone.lastModifiedList.isEmpty(), "lastModifiedList should be empty");
        // Ensure distinct list instances
//         assertNotSame(original.fileWatchList, clone.fileWatchList);
//         assertNotSame(original.urlWatchList, clone.urlWatchList);
//         assertNotSame(original.lastHashList, clone.lastHashList);
//         assertNotSame(original.lastModifiedList, clone.lastModifiedList);
    }

//     @Test
//     void buildClone_independenceAfterOriginalModification() throws MalformedURLException {
//         // When
//         ConfigurationWatchList clone = original.buildClone();
//         // Modify original after cloning
//         original.fileWatchList.add(new File("added-to-original.xml"));
//         original.urlWatchList.remove(sampleUrl);
//         original.lastModifiedList.set(0, 999L);
//         original.lastHashList.set(0, new byte[] { 5, 6 });
//         // Then: clone must stay unchanged
//         assertEquals(1, clone.fileWatchList.size(), "Clone's fileWatchList size must stay 1");
//         assertEquals(sampleFile, clone.fileWatchList.get(0));
//         assertEquals(1, clone.urlWatchList.size(), "Clone's urlWatchList size must stay 1");
//         assertEquals(sampleUrl, clone.urlWatchList.get(0));
//         assertEquals(sampleLastModified, clone.lastModifiedList.get(0), "Clone's lastModified should stay original value");
//         assertSame(sampleHash, clone.lastHashList.get(0), "Clone's byte[] reference should stay unchanged");
//     }

//     @Test
//     void buildClone_preservesListOrder() throws Exception {
//         // Arrange: add multiple elements in a specific order
//         File file2 = new File("second.xml");
//         URL url2 = new URL("http://example.com/second.xml");
//         byte[] hash2 = new byte[] { 9, 9, 9 };
//         Long mod2 = 222222222L;
//         original.fileWatchList.add(file2);
//         original.urlWatchList.add(url2);
//         original.lastHashList.add(hash2);
//         original.lastModifiedList.add(mod2);
//         // When
//         ConfigurationWatchList clone = original.buildClone();
//         // Then: order must be identical
//         List<File> expectedFiles = Arrays.asList(sampleFile, file2);
//         List<URL> expectedUrls = Arrays.asList(sampleUrl, url2);
//         List<byte[]> expectedHashes = Arrays.asList(sampleHash, hash2);
//         List<Long> expectedMods = Arrays.asList(sampleLastModified, mod2);
//         assertEquals(expectedFiles, clone.fileWatchList, "File list order must be preserved");
//         assertEquals(expectedUrls, clone.urlWatchList, "URL list order must be preserved");
//         assertEquals(expectedMods, clone.lastModifiedList, "Modified list order must be preserved");
//         assertEquals(expectedHashes, clone.lastHashList, "Hash list order must be preserved");
//     }

//     @Test
//     void buildClone_preservesDuplicateEntries() {
//         // Arrange: duplicate elements in each collection
//         original.fileWatchList.add(sampleFile);
//         original.urlWatchList.add(sampleUrl);
//         original.lastHashList.add(sampleHash);
//         original.lastModifiedList.add(sampleLastModified);
//         // When
//         ConfigurationWatchList clone = original.buildClone();
//         // Then: duplicates must appear in same positions
//         assertEquals(2, clone.fileWatchList.size());
//         assertEquals(sampleFile, clone.fileWatchList.get(0));
//         assertEquals(sampleFile, clone.fileWatchList.get(1));
//         assertEquals(2, clone.urlWatchList.size());
//         assertEquals(sampleUrl, clone.urlWatchList.get(0));
//         assertEquals(sampleUrl, clone.urlWatchList.get(1));
//         assertEquals(2, clone.lastHashList.size());
//         assertSame(sampleHash, clone.lastHashList.get(0));
//         assertSame(sampleHash, clone.lastHashList.get(1));
//         assertEquals(2, clone.lastModifiedList.size());
//         assertEquals(sampleLastModified, clone.lastModifiedList.get(0));
//         assertEquals(sampleLastModified, clone.lastModifiedList.get(1));
//     }

//     @Test
//     void buildClone_shallowCopiesByteArrayElements_modifyingOriginalReflectsInClone() {
//         // When
//         ConfigurationWatchList clone = original.buildClone();
//         // Modify the byte array inside the original's list
//         original.lastHashList.get(0)[0] = 99;
//         // Then: the change must be visible in the clone because the array reference is shared
//         assertEquals(99, clone.lastHashList.get(0)[0], "Modifying the original byte[] should affect the clone's byte[] (shallow copy)");
//     }

//     @Test
//     void buildClone_mainURLIndependenceAfterOriginalChange() throws MalformedURLException {
//         // When
//         ConfigurationWatchList clone = original.buildClone();
//         // Change original's mainURL after cloning
//         URL newMain = new URL("file:/tmp/other-main.xml");
//         // direct field access
//         original.mainURL = newMain;
//         // Then: clone must still hold the old reference
//         assertEquals(mainUrl, clone.mainURL, "Clone's mainURL should remain the original value at clone time");
//         assertNotEquals(original.mainURL, clone.mainURL, "Original's mainURL change must not affect clone");
//     }

//     @Test
//     void buildClone_handlesNullElementsInCollections() {
//         // Arrange: insert nulls into each collection
//         original.fileWatchList.add(null);
//         original.urlWatchList.add(null);
//         original.lastHashList.add(null);
//         original.lastModifiedList.add(null);
//         // When
//         ConfigurationWatchList clone = original.buildClone();
//         // Then: clone's collections contain null at same indices and are distinct objects
//         assertEquals(2, clone.fileWatchList.size());
//         assertNull(clone.fileWatchList.get(1), "Null file entry must be preserved");
//         assertEquals(2, clone.urlWatchList.size());
//         assertNull(clone.urlWatchList.get(1), "Null URL entry must be preserved");
//         assertEquals(2, clone.lastHashList.size());
//         assertNull(clone.lastHashList.get(1), "Null byte[] entry must be preserved");
//         assertEquals(2, clone.lastModifiedList.size());
//         assertNull(clone.lastModifiedList.get(1), "Null Long entry must be preserved");
//         // Ensure list objects are distinct
//         assertNotSame(original.fileWatchList, clone.fileWatchList);
//         assertNotSame(original.urlWatchList, clone.urlWatchList);
//         assertNotSame(original.lastHashList, clone.lastHashList);
//         assertNotSame(original.lastModifiedList, clone.lastModifiedList);
//     }

    @Override
    public String toString() {
        return "ConfigurationWatchList{" + "mainURL=" + mainURL + ", fileWatchList=" + fileWatchList + ", urlWatchList=" + urlWatchList + ", lastHashList=" + lastHashList + ", lastModifiedList=" + lastModifiedList + '}';
    }
}