package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_getFileWatchListAsStr_Test {

    private ConfigurationWatchList watchList;

    private final List<File> tempFiles = new ArrayList<>();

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
