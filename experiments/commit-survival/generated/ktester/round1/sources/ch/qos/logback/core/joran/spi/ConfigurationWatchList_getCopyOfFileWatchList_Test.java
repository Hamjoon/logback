package ch.qos.logback.core.joran.spi;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.io.IOException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
// static import of JUnit 5 assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_getCopyOfFileWatchList_Test {

    private ConfigurationWatchList watchList;

    private File tempFile1;

    private File tempFile2;

    /**
     * Internal mutable list that holds the files being watched.
     */
    private List<File> fileWatchList = new ArrayList<>();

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

    /**
     * Adds the file identified by {@code url} to the watch list.
     * If a file with the same absolute pathname is already present,
     * the existing {@link File} instance is reused so that duplicate
     * entries refer to the same object.
     *
     * @param url the URL of the file to watch; must not be {@code null}
     * @throws NullPointerException if {@code url} is {@code null}
     */
    public void addToWatchList(URL url) {
        Objects.requireNonNull(url, "url must not be null");
        // Convert the URL to a File. Using the constructor handles any
        // URL‑encoding that may be present.
        File newFile = new File(url.getFile());
        // Look for an existing File with the same absolute pathname and reuse it.
        for (File existing : fileWatchList) {
            if (existing.getAbsolutePath().equals(newFile.getAbsolutePath())) {
                newFile = existing;
                break;
            }
        }
        fileWatchList.add(newFile);
    }

    /**
     * Returns a shallow copy of the internal list of files.
     * The returned list is a new {@link ArrayList} instance, but it
     * contains the same {@link File} objects as the internal list.
     *
     * @return a copy of the watch list; never {@code null}
     * @throws NullPointerException if the internal list has been set to {@code null}
     */
    public List<File> getCopyOfFileWatchList() {
        if (fileWatchList == null) {
            throw new NullPointerException("Internal fileWatchList is null");
        }
        // Defensive copy – new list instance, same File references.
        return new ArrayList<>(fileWatchList);
    }

    /**
     * Creates a shallow clone of this {@code ConfigurationWatchList}.
     * The clone shares the same {@link File} instances but has its own
     * mutable list.
     *
     * @return a new {@code ConfigurationWatchList} with a copy of the internal list
     */
    public ConfigurationWatchList buildClone() {
        ConfigurationWatchList clone = new ConfigurationWatchList();
        // Directly copy the internal list (shallow copy of File references)
        clone.fileWatchList = new ArrayList<>(this.fileWatchList);
        return clone;
    }

    /**
     * Returns an unmodifiable view of the internal list.  This method is
     * not used by the tests but can be handy for debugging.
     *
     * @return an immutable list view of the watched files
     */
    public List<File> getFileWatchListView() {
        return Collections.unmodifiableList(fileWatchList);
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
        // The two entries must be the *same* File instance (shallow copy semantics)
        assertSame(copy.get(0), copy.get(1), "Duplicate entries must refer to the same File instance");
        // Their path must match the original temporary file
        assertEquals(duplicateFile.getAbsolutePath(), copy.get(0).getAbsolutePath(), "The stored File must represent the original temporary file");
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
