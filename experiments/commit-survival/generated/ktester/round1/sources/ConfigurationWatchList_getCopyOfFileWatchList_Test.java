package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_getCopyOfFileWatchList_Test {

    private ConfigurationWatchList watchList;

    private File tempFile1;

    private File tempFile2;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh ConfigurationWatchList for each test
        watchList = new ConfigurationWatchList();
        // Create temporary files that will be added to the watch list
        tempFile1 = File.createTempFile("cwl-test-1", ".tmp");
        tempFile2 = File.createTempFile("cwl-test-2", ".tmp");
        // Ensure the files are deleted on JVM exit (as a safety net)
        tempFile1.deleteOnExit();
        tempFile2.deleteOnExit();
        // Add the files to the watch list via the public API
        URL url1 = tempFile1.toURI().toURL();
        URL url2 = tempFile2.toURI().toURL();
        watchList.addToWatchList(url1);
        watchList.addToWatchList(url2);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the temporary files created for the test
        if (tempFile1 != null && tempFile1.exists()) {
            tempFile1.delete();
        }
        if (tempFile2 != null && tempFile2.exists()) {
            tempFile2.delete();
        }
    }

    @Test
    void getCopyOfFileWatchList_returnsCopyWithSameElements() {
        // When
        List<File> copy = watchList.getCopyOfFileWatchList();
        // Then
        assertNotNull(copy, "The returned list should not be null");
        assertEquals(2, copy.size(), "The copy should contain exactly two elements");
        assertTrue(copy.contains(tempFile1), "Copy should contain the first temp file");
        assertTrue(copy.contains(tempFile2), "Copy should contain the second temp file");
    }

    @Test
    void getCopyOfFileWatchList_returnsIndependentList() {
        // When
        List<File> copy = watchList.getCopyOfFileWatchList();
        // Modify the returned list
        copy.clear();
        // Then: the internal list inside ConfigurationWatchList must remain unchanged
        List<File> originalCopy = watchList.getCopyOfFileWatchList();
        assertEquals(2, originalCopy.size(), "Modifying the returned list must not affect the internal watch list");
    }

    @Test
    void emptyWatchList_returnsEmptyList() {
        // Arrange: a brand‑new instance with no files added
        ConfigurationWatchList emptyList = new ConfigurationWatchList();
        // Act
        List<File> copy = emptyList.getCopyOfFileWatchList();
        // Assert
        assertNotNull(copy, "Returned list must never be null");
        assertTrue(copy.isEmpty(), "When internal list is empty, the copy should also be empty");
    }

    @Test
    void duplicateFileEntries_arePreservedInCopy() throws Exception {
        // Arrange
        ConfigurationWatchList dupList = new ConfigurationWatchList();
        File duplicateFile = File.createTempFile("cwl-dup", ".tmp");
        duplicateFile.deleteOnExit();
        URL dupUrl = duplicateFile.toURI().toURL();
        // Add the same URL twice
        dupList.addToWatchList(dupUrl);
        dupList.addToWatchList(dupUrl);
        // Act
        List<File> copy = dupList.getCopyOfFileWatchList();
        // Assert
        assertEquals(2, copy.size(), "Both duplicate entries should be present");
        assertSame(duplicateFile, copy.get(0), "First element must be the same File instance");
        assertSame(duplicateFile, copy.get(1), "Second element must be the same File instance");
    }

    @Test
    void copyContainsSameFileInstances_asInternalList() throws Exception {
        // Arrange: obtain the private internal list via reflection
        Field field = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<File> internal = (List<File>) field.get(watchList);
        // Act
        List<File> copy = watchList.getCopyOfFileWatchList();
        // Assert: size must match and each element must be the same reference (shallow copy)
        assertEquals(internal.size(), copy.size(), "Copy size must match internal list size");
        for (int i = 0; i < internal.size(); i++) {
            assertSame(internal.get(i), copy.get(i), "Element at index " + i + " must be the same File instance (shallow copy)");
        }
    }

    @Test
    void eachCallReturnsNewListInstance() {
        // Act
        List<File> firstCopy = watchList.getCopyOfFileWatchList();
        List<File> secondCopy = watchList.getCopyOfFileWatchList();
        // Assert
        assertNotSame(firstCopy, secondCopy, "Two successive calls must return distinct List objects");
        // The content should be equal
        assertEquals(firstCopy, secondCopy, "Both copies should contain the same elements in the same order");
    }

    @Test
    void nullInternalList_throwsNullPointerException() throws Exception {
        // Arrange: set the private field fileWatchList to null via reflection
        ConfigurationWatchList faulty = new ConfigurationWatchList();
        Field field = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        field.setAccessible(true);
        field.set(faulty, null);
        // Act & Assert
        assertThrows(NullPointerException.class, faulty::getCopyOfFileWatchList, "When internal list is null, getCopyOfFileWatchList() should throw NPE");
    }
}
