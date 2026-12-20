package ch.qos.logback.core.joran.spi;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_watchPredicateFulfilled_Test {

    private ConfigurationWatchList cwl;

//     private final List<Path> tempPaths = new ArrayList<>();

    /**
     * The main configuration URL (may be {@code null}).
     */
    private URL mainURL;

    /**
     * List of files to watch – package‑private because the test accesses it directly.
     */
    List<File> fileWatchList = new ArrayList<>();

    /**
     * List of URLs to watch – package‑private for the same reason.
     */
    List<URL> urlWatchList = new ArrayList<>();

    /**
     * Protocols that are considered watchable.
     */
    private static final Set<String> WATCHABLE_PROTOCOLS = Set.of("file", "http", "https");

//     @BeforeEach
    void setupBeforeEach() {
        cwl = new ConfigurationWatchList();
    }

//     @AfterEach
//     void teardownAfterEach() throws IOException {
        // Clean up any temporary files created during a test.
//         for (Path p : tempPaths) {
//             Files.deleteIfExists(p);
        }
        tempPaths.clear();
        // Ensure the watch list is cleared between tests.
        cwl.clear();
    }

    /**
     * Set the main configuration URL.
     */
    public void setMainURL(URL mainURL) {
        this.mainURL = mainURL;
    }

    /**
     * Add a URL to the watch list.
     */
    public void addToWatchList(URL url) {
        urlWatchList.add(url);
    }

    /**
     * Clear all internal state.
     */
    public void clear() {
        // The test may set the lists to null via reflection, so guard against NPE.
        if (fileWatchList != null) {
            fileWatchList.clear();
        }
        if (urlWatchList != null) {
            urlWatchList.clear();
        }
        mainURL = null;
    }

    /**
     * Returns {@code true} if any of the following predicates is fulfilled:
     *
     * <ul>
     *   <li>The main URL is set **and** the file watch list is non‑empty.</li>
     *   <li>The URL watch list contains a URL that ends with {@code ".properties"}
     *       and uses a watchable protocol.</li>
     *   <li>The file watch list contains a file whose name ends with {@code ".properties"}.</li>
     * </ul>
     *
     * @return {@code true} if at least one predicate holds, {@code false} otherwise.
     */
    public boolean watchPredicateFulfilled() {
        // Predicate 1 – main URL present AND file list non‑empty
        if (mainURL != null && fileWatchList != null && !fileWatchList.isEmpty()) {
            return true;
        }
        // Predicate 2 – URL list contains a watchable .properties URL
        if (urlWatchList != null) {
            for (URL url : urlWatchList) {
                if (url != null && isWatchableProtocol(url) && url.getPath().endsWith(".properties")) {
                    return true;
                }
            }
        }
        // Predicate 3 – File list contains a .properties file
        if (fileWatchList != null) {
            for (File file : fileWatchList) {
                if (file != null && file.getName().endsWith(".properties")) {
                    return true;
                }
            }
        }
        // No predicate satisfied
        return false;
    }

    /**
     * Checks whether the protocol of the given URL is considered watchable.
     */
    private boolean isWatchableProtocol(URL url) {
        return WATCHABLE_PROTOCOLS.contains(url.getProtocol());
    }

    /**
     * Scenario 1 – hasMainURLAndNonEmptyFileList() returns true.
     */
//     @Test
//     void whenMainURLSetAndFileListNotEmpty_thenWatchPredicateFulfilledReturnsTrue() throws MalformedURLException {
//         // given
//         URL main = new URL("file:/tmp/main.xml");
//         cwl.setMainURL(main);
//         // add a dummy file (doesn't need to exist on disk for this branch)
//         cwl.fileWatchList.add(new File("dummy.xml"));
//         // when
//         boolean result = cwl.watchPredicateFulfilled();
//         // then
//         assertTrue(result, "watchPredicateFulfilled should be true when main URL is set and file list is non‑empty");
//     }

    /**
     * Scenario 2 – urlListContainsProperties() returns true.
     */
//     @Test
//     void whenUrlWatchListContainsPropertiesFile_thenWatchPredicateFulfilledReturnsTrue() throws IOException, MalformedURLException {
//         // given
//         // create a temporary .properties file and obtain its URL
//         Path propPath = Files.createTempFile("test", ".properties");
//         tempPaths.add(propPath);
//         URL propUrl = propPath.toUri().toURL();
//         // add the URL to the watch list via the public method (if unavailable we fall back to direct field)
//         cwl.addToWatchList(propUrl);
//         // when
//         boolean result = cwl.watchPredicateFulfilled();
//         // then
//         assertTrue(result, "watchPredicateFulfilled should be true when a watched URL ends with .properties");
//     }

    /**
     * Scenario 3 – fileWatchListContainsProperties() returns true.
     */
//     @Test
//     void whenFileWatchListContainsPropertiesFile_thenWatchPredicateFulfilledReturnsTrue() throws IOException {
//         // given
//         Path propPath = Files.createTempFile("testFile", ".properties");
//         tempPaths.add(propPath);
//         File propFile = propPath.toFile();
//         // add the file directly to the package‑private list
//         cwl.fileWatchList.add(propFile);
//         // when
//         boolean result = cwl.watchPredicateFulfilled();
//         // then
//         assertTrue(result, "watchPredicateFulfilled should be true when a watched file ends with .properties");
//     }

    /**
     * Scenario 4 – none of the conditions are satisfied.
     */
//     @Test
//     void whenNoWatchableResources_thenWatchPredicateFulfilledReturnsFalse() {
//         // given
//         // cwl is freshly instantiated with empty lists and no main URL
//         // when
//         boolean result = cwl.watchPredicateFulfilled();
//         // then
//         assertFalse(result, "watchPredicateFulfilled should be false when there is nothing to watch");
//     }

    /**
     * Scenario 5 – main URL present, file list empty, URL list contains a properties file.
     * The second predicate (urlListContainsProperties) should make the method return true.
     */
//     @Test
//     void whenMainURLPresentAndUrlListContainsProperties_thenWatchPredicateFulfilledReturnsTrue() throws IOException, MalformedURLException {
//         // given
//         // main URL set
//         cwl.setMainURL(new URL("file:/tmp/main.xml"));
//         // fileWatchList stays empty
//         Path propPath = Files.createTempFile("urlProp", ".properties");
//         tempPaths.add(propPath);
//         cwl.addToWatchList(propPath.toUri().toURL());
//         // when
//         boolean result = cwl.watchPredicateFulfilled();
//         // then
//         assertTrue(result, "Expected true because urlWatchList contains a .properties URL even though file list is empty");
//     }

    /**
     * Scenario 6 – main URL present, file list empty, URL list does NOT contain a properties file.
     * All predicates evaluate to false → result false.
     */
//     @Test
//     void whenMainURLPresentAndUrlListNoProperties_thenWatchPredicateFulfilledReturnsFalse() throws MalformedURLException {
//         // given
//         cwl.setMainURL(new URL("file:/tmp/main.xml"));
//         // fileWatchList empty
//         // non‑properties URL
//         cwl.addToWatchList(new URL("file:/tmp/other.xml"));
//         // when
//         boolean result = cwl.watchPredicateFulfilled();
//         // then
//         assertFalse(result, "Expected false because neither URL nor file list contains a .properties resource");
//     }

    /**
     * Scenario 7 – main URL null, file list contains non‑properties, URL list contains non‑properties.
     * No predicate satisfied → false.
     */
//     @Test
//     void whenNoMainURLAndNoPropertiesInLists_thenWatchPredicateFulfilledReturnsFalse() throws IOException, MalformedURLException {
//         // given
//         // mainURL stays null
//         // non‑properties file
//         Path xmlPath = Files.createTempFile("config", ".xml");
//         tempPaths.add(xmlPath);
//         cwl.fileWatchList.add(xmlPath.toFile());
//         // non‑properties URL
//         cwl.addToWatchList(new URL("file:/tmp/other.xml"));
//         // when
//         boolean result = cwl.watchPredicateFulfilled();
//         // then
//         assertFalse(result, "Expected false because neither list contains a .properties file");
//     }

    /**
     * Scenario 8 – URL with a non‑watchable protocol (e.g., ftp) that ends with .properties.
     * isWatchableProtocol(URL) should reject it, so the predicate is false.
     */
//     @Test
//     void whenUrlHasNonWatchableProtocolEvenIfProperties_thenWatchPredicateFulfilledReturnsFalse() throws MalformedURLException {
//         // given
//         // ftp protocol is not in WATCHABLE_PROTOCOLS
//         URL ftpUrl = new URL("ftp://example.com/config.properties");
//         cwl.addToWatchList(ftpUrl);
//         // when
//         boolean result = cwl.watchPredicateFulfilled();
//         // then
//         assertFalse(result, "Expected false because the URL uses a non‑watchable protocol despite .properties suffix");
//     }

    /**
     * Scenario 9 – internal fileWatchList is deliberately set to null via reflection.
     * The method should throw a NullPointerException when it tries to iterate over the list.
     */
//     @Test
//     void whenInternalFileWatchListIsNull_thenWatchPredicateFulfilledThrowsNPE() throws Exception {
//         // given
//         // Use reflection to set the package‑private field to null
//         Field fileWatchListField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
//         fileWatchListField.setAccessible(true);
//         fileWatchListField.set(cwl, null);
//         // when / then
//         assertThrows(NullPointerException.class, () -> cwl.watchPredicateFulfilled(), "Expected NullPointerException when fileWatchList is null");
//     }
}