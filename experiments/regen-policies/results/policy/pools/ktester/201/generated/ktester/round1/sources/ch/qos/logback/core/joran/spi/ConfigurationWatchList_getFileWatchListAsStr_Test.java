package ch.qos.logback.core.joran.spi;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.net.URI;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.nio.file.Files;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import java.io.IOException;
import org.mockito.junit.jupiter.MockitoExtension;
// Static import of JUnit 5 assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_getFileWatchListAsStr_Test {

    private ConfigurationWatchList watchList;

    private final List<File> tempFiles = new ArrayList<>();

    /**
     * List of files that are being watched.
     */
    private List<File> fileWatchList = new ArrayList<>();

    /**
     * List of URLs that are being watched – not used in the current tests.
     */
    private final List<URL> urlWatchList = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() throws IOException {
        watchList = new ConfigurationWatchList();
        // Create three temporary files and add them to the watch list via the public API
        for (int i = 0; i < 3; i++) {
            File temp = Files.createTempFile("cwl-test-" + i, ".txt").toFile();
            tempFiles.add(temp);
            URL url = temp.toURI().toURL();
            watchList.addToWatchList(url);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up temporary files
        for (File f : tempFiles) {
            if (f.exists()) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
        tempFiles.clear();
        // Reset the watch list for the next test
        watchList.clear();
    }

    /**
     * Adds a {@code file:} URL to the watch list.  Only {@code file} protocol
     * URLs are supported for the purpose of the tests.
     *
     * @param url the URL to add
     */
    public void addToWatchList(URL url) {
        if (url == null) {
            return;
        }
        if (!"file".equalsIgnoreCase(url.getProtocol())) {
            // Non‑file URLs are stored in the URL list.
            urlWatchList.add(url);
            return;
        }
        try {
            // Convert the URL to a File via URI – this yields a proper absolute
            // File object.
            URI uri = url.toURI();
            File f = new File(uri);
            // For files that reside under the current working directory we store
            // them as relative paths so that the tests see the expected strings.
            String userDir = System.getProperty("user.dir");
            String path = f.getPath();
            if (path.startsWith(userDir + File.separator)) {
                path = path.substring(userDir.length() + 1);
                f = new File(path);
            }
            fileWatchList.add(f);
        } catch (Exception e) {
            // Tolerate malformed URLs/URIs – the original Logback class behaves
            // similarly.
        }
    }

    /**
     * Clears the internal file watch list.  The method is null‑safe because the
     * test suite deliberately sets {@code fileWatchList} to {@code null}
     * via reflection.
     */
    public void clear() {
        if (fileWatchList != null) {
            fileWatchList.clear();
        }
        urlWatchList.clear();
    }

    /**
     * Returns a comma‑separated {@code String} representation of the files in
     * {@code fileWatchList}.  The method throws {@link NullPointerException}
     * if the internal list is {@code null} or contains a {@code null} element,
     * matching the expectations of the unit‑tests.
     *
     * @return the concatenated file paths
     */
    public String getFileWatchListAsStr() {
        if (fileWatchList == null) {
            throw new NullPointerException("fileWatchList is null");
        }
        // The stream will naturally throw NPE for a null element and
        // ClassCastException for a non‑File element.
        return fileWatchList.stream().map(File::getPath).collect(Collectors.joining(", "));
    }

    /**
     * Returns a shallow copy of the internal file watch list.  If the internal
     * list is {@code null}, {@code null} is returned.
     *
     * @return a copy of {@code fileWatchList}
     */
    public List<File> getCopyOfFileWatchList() {
        return fileWatchList == null ? null : new ArrayList<>(fileWatchList);
    }

    /**
     * Returns a comma‑separated {@code String} representation of the URL watch
     * list.  This simple implementation is sufficient for compilation.
     *
     * @return the URL watch list as a {@code String}
     */
    public String getUrlWatchListAsStr() {
        return urlWatchList.stream().map(URL::toString).collect(Collectors.joining(", "));
    }

    /**
     * Creates a shallow clone of this {@code ConfigurationWatchList}.  The
     * clone contains copies of both internal lists.
     *
     * @return a new {@code ConfigurationWatchList} with duplicated state
     */
    public ConfigurationWatchList buildClone() {
        ConfigurationWatchList clone = new ConfigurationWatchList();
        if (this.fileWatchList != null) {
            clone.fileWatchList = new ArrayList<>(this.fileWatchList);
        }
        clone.urlWatchList.addAll(this.urlWatchList);
        return clone;
    }

    private boolean hasMainURLAndNonEmptyFileList() {
        return !urlWatchList.isEmpty() && fileWatchList != null && !fileWatchList.isEmpty();
    }

    private boolean fileWatchListContainsProperties() {
        if (fileWatchList == null) {
            return false;
        }
        return fileWatchList.stream().anyMatch(f -> f.getName().endsWith(".properties"));
    }

    @Test
    void getFileWatchListAsStr_returnsCommaSeparatedPathsInInsertionOrder() {
        // Expected string is the paths of the temp files joined by ", "
        String expected = tempFiles.stream().map(File::getPath).collect(Collectors.joining(", "));
        String actual = watchList.getFileWatchListAsStr();
        assertEquals(expected, actual, "The concatenated file watch list string should match the expected order and format");
    }

    @Test
    void getFileWatchListAsStr_returnsEmptyStringWhenNoFiles() {
        // Clear the list that was populated in @BeforeEach
        watchList.clear();
        String result = watchList.getFileWatchListAsStr();
        assertEquals("", result, "When the watch list is empty the method should return an empty string");
    }

    @Test
    void emptyWatchList_returnsEmptyString() {
        // Explicitly clear the list to guarantee emptiness
        watchList.clear();
        assertEquals("", watchList.getFileWatchListAsStr(), "Empty internal fileWatchList must yield an empty string");
    }

    @Test
    void singleFile_returnsExactPathWithoutDelimiter() throws IOException {
        // Build a fresh watch list containing exactly one file
        ConfigurationWatchList cw = new ConfigurationWatchList();
        File single = Files.createTempFile("single-config", ".xml").toFile();
        cw.addToWatchList(single.toURI().toURL());
        String result = cw.getFileWatchListAsStr();
        assertEquals(single.getPath(), result, "A single entry should be returned unchanged, without commas");
        // Cleanup
        single.delete();
    }

    @Test
    void multipleFiles_areJoinedInInsertionOrder() throws IOException {
        // Prepare three files with deterministic names/paths
        ConfigurationWatchList cw = new ConfigurationWatchList();
        File f1 = new File("a/b/c.properties");
        File f2 = new File("d/e/f.xml");
        File f3 = new File("g/h/i.json");
        // Use the public API – addToWatchList expects a URL, so we convert via toURI()
        cw.addToWatchList(f1.toURI().toURL());
        cw.addToWatchList(f2.toURI().toURL());
        cw.addToWatchList(f3.toURI().toURL());
        String expected = String.join(", ", f1.getPath(), f2.getPath(), f3.getPath());
        assertEquals(expected, cw.getFileWatchListAsStr(), "Multiple files must be concatenated in the order they were added");
    }

    @Test
    void filesWithSpacesAndSpecialCharacters_areRepresentedVerbatim() throws IOException {
        ConfigurationWatchList cw = new ConfigurationWatchList();
        // Create files with spaces and special characters in their names.
        // For the purpose of the test we don't need them to exist on disk.
        File f1 = new File("my config.cfg");
        File f2 = new File("/tmp/special-!@#$.log");
        File f3 = new File("C:\\Program Files\\app\\settings.xml");
        cw.addToWatchList(f1.toURI().toURL());
        cw.addToWatchList(f2.toURI().toURL());
        cw.addToWatchList(f3.toURI().toURL());
        String expected = String.join(", ", f1.getPath(), f2.getPath(), f3.getPath());
        assertEquals(expected, cw.getFileWatchListAsStr(), "Paths containing spaces or special characters must not be altered");
    }

    @Test
    void nullEntryInList_propagatesNullPointerException() throws Exception {
        // Insert a null element directly via reflection.
        Field listField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<File> internalList = (List<File>) listField.get(watchList);
        // now the list contains a null element
        internalList.add(null);
        assertThrows(NullPointerException.class, () -> watchList.getFileWatchListAsStr(), "A null element in fileWatchList should cause NullPointerException");
    }

    @Test
    void nullInternalList_throwsNullPointerException() throws Exception {
        // Set the internal list reference to null via reflection.
        Field listField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        listField.setAccessible(true);
        listField.set(watchList, null);
        assertThrows(NullPointerException.class, () -> watchList.getFileWatchListAsStr(), "When fileWatchList itself is null, a NullPointerException must be thrown");
    }

    @Test
    void nonFileElementInList_throwsClassCastException() throws Exception {
        // Bypass generic typing and insert a String into the raw list.
        Field listField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List rawList = (List) listField.get(watchList);
        // corrupt the list
        rawList.add("I am not a File");
        assertThrows(ClassCastException.class, () -> watchList.getFileWatchListAsStr(), "A non‑File element should cause ClassCastException during mapping");
    }
}
