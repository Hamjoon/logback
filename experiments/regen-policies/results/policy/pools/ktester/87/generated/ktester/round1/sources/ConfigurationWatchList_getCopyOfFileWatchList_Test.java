package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.ConcurrentModificationException;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_getCopyOfFileWatchList_Test {

    private ConfigurationWatchList watchList;

    private final List<File> tempFiles = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() {
        watchList = new ConfigurationWatchList();
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up any temporary files created during a test
        for (File f : tempFiles) {
            if (f.exists()) {
                assertTrue(f.delete(), "Failed to delete temporary file: " + f.getAbsolutePath());
            }
        }
        tempFiles.clear();
    }

    /**
     * Verify that a newly created ConfigurationWatchList returns an empty copy.
     */
    @Test
    void getCopyOfFileWatchList_InitiallyEmpty() {
        List<File> copy = watchList.getCopyOfFileWatchList();
        assertNotNull(copy, "The returned list should never be null");
        assertTrue(copy.isEmpty(), "The copy should be empty for a fresh ConfigurationWatchList");
    }

    /**
     * Verify that files added via {@code addToWatchList(URL)} are reflected in the copy.
     */
    @Test
    void getCopyOfFileWatchList_ReflectsAddedFiles() throws IOException {
        // Create a temporary file and keep a reference for cleanup
        File temp = File.createTempFile("cwl-test-", ".tmp");
        tempFiles.add(temp);
        // Convert the file to a URL and add it to the watch list
        URL url = temp.toURI().toURL();
        watchList.addToWatchList(url);
        // Retrieve a copy and verify its contents
        List<File> copy = watchList.getCopyOfFileWatchList();
        assertEquals(1, copy.size(), "Copy should contain exactly one file after addition");
        assertEquals(temp.getAbsoluteFile(), copy.get(0).getAbsoluteFile(), "The file in the copy should match the file that was added");
    }

    /**
     * Verify that the list returned by {@code getCopyOfFileWatchList()} is a shallow copy:
     * modifications to the returned list must not affect the internal list maintained by
     * {@code ConfigurationWatchList}.
     */
    @Test
    void getCopyOfFileWatchList_ReturnedListIsASeparateCopy() throws IOException {
        // Add two temporary files
        File temp1 = File.createTempFile("cwl-test-1-", ".tmp");
        File temp2 = File.createTempFile("cwl-test-2-", ".tmp");
        tempFiles.add(temp1);
        tempFiles.add(temp2);
        watchList.addToWatchList(temp1.toURI().toURL());
        watchList.addToWatchList(temp2.toURI().toURL());
        // Obtain the first copy and mutate it
        List<File> firstCopy = watchList.getCopyOfFileWatchList();
        assertEquals(2, firstCopy.size(), "First copy should contain two files");
        // Remove one element from the copy
        firstCopy.remove(0);
        assertEquals(1, firstCopy.size(), "Modified copy should now contain one file");
        // Obtain a second copy and ensure the internal list is unchanged
        List<File> secondCopy = watchList.getCopyOfFileWatchList();
        assertEquals(2, secondCopy.size(), "A new copy should still contain the original two files, proving the first copy was independent");
        assertTrue(secondCopy.contains(temp1.getAbsoluteFile()));
        assertTrue(secondCopy.contains(temp2.getAbsoluteFile()));
    }

    /**
     * Verify that the copy returned is a new instance each time (i.e., not the same object).
     */
    @Test
    void getCopyOfFileWatchList_ReturnsNewInstanceEachCall() {
        List<File> copy1 = watchList.getCopyOfFileWatchList();
        List<File> copy2 = watchList.getCopyOfFileWatchList();
        assertNotSame(copy1, copy2, "Each call should return a distinct List instance");
    }

    /**
     * After obtaining a copy, adding another file to the watch list must not
     * affect the previously obtained snapshot.
     */
    @Test
    void copyIsolation_AfterInternalModification() throws IOException {
        // add first file
        File first = File.createTempFile("cwl-first-", ".tmp");
        tempFiles.add(first);
        watchList.addToWatchList(first.toURI().toURL());
        // take snapshot
        List<File> snapshot = watchList.getCopyOfFileWatchList();
        assertEquals(1, snapshot.size(), "Snapshot should contain the first file only");
        // add second file to the internal watch list
        File second = File.createTempFile("cwl-second-", ".tmp");
        tempFiles.add(second);
        watchList.addToWatchList(second.toURI().toURL());
        // snapshot must stay unchanged
        assertEquals(1, snapshot.size(), "Snapshot taken before the second addition must still have size 1");
        assertEquals(first.getAbsoluteFile(), snapshot.get(0).getAbsoluteFile(), "Snapshot must still refer to the first file");
    }

    /**
     * Adding the same file twice must result in duplicate entries in the copy.
     */
    @Test
    void duplicateFilesArePreservedInCopy() throws IOException {
        File dup = File.createTempFile("cwl-dup-", ".tmp");
        tempFiles.add(dup);
        URL url = dup.toURI().toURL();
        // add the same URL twice
        watchList.addToWatchList(url);
        watchList.addToWatchList(url);
        List<File> copy = watchList.getCopyOfFileWatchList();
        assertEquals(2, copy.size(), "Both additions should be present (size 2)");
        assertEquals(dup.getAbsoluteFile(), copy.get(0).getAbsoluteFile());
        assertEquals(dup.getAbsoluteFile(), copy.get(1).getAbsoluteFile(), "Both entries should refer to the same underlying File instance");
    }

    /**
     * A snapshot taken before {@code clear()} must remain unchanged after the internal list is cleared.
     */
    @Test
    void snapshotRemainsAfterClear() throws IOException {
        File a = File.createTempFile("cwl-a-", ".tmp");
        File b = File.createTempFile("cwl-b-", ".tmp");
        tempFiles.add(a);
        tempFiles.add(b);
        watchList.addToWatchList(a.toURI().toURL());
        watchList.addToWatchList(b.toURI().toURL());
        List<File> snapshot = watchList.getCopyOfFileWatchList();
        assertEquals(2, snapshot.size(), "Snapshot should contain two files before clear");
        // clear internal watch list
        watchList.clear();
        // snapshot must stay the same
        assertEquals(2, snapshot.size(), "Snapshot must still contain two files after clear");
        assertTrue(snapshot.contains(a.getAbsoluteFile()));
        assertTrue(snapshot.contains(b.getAbsoluteFile()));
    }

    /**
     * Using reflection to set the private {@code fileWatchList} field to {@code null}
     * should cause {@code getCopyOfFileWatchList()} to throw a {@link NullPointerException}.
     */
    @Test
    void nullInternalWatchList_throwsNPE() throws Exception {
        // Force the private field to null via reflection
        Field field = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        field.setAccessible(true);
        field.set(watchList, null);
        assertThrows(NullPointerException.class, () -> watchList.getCopyOfFileWatchList(), "When internal list is null, constructing a new ArrayList should throw NPE");
    }

    /**
     * Replace the internal {@code fileWatchList} with a custom list that throws
     * {@link ConcurrentModificationException} when its iterator is accessed.
     * The method should propagate that exception.
     */
    @Test
    void concurrentModificationDuringCopy_throwsCME() throws Exception {
        // Custom list that throws CME on iterator()
        List<File> throwingList = new ArrayList<File>() {

            @Override
            public Iterator<File> iterator() {
                return new Iterator<File>() {

                    @Override
                    public boolean hasNext() {
                        throw new ConcurrentModificationException();
                    }

                    @Override
                    public File next() {
                        throw new ConcurrentModificationException();
                    }

                    @Override
                    public void remove() {
                        throw new ConcurrentModificationException();
                    }
                };
            }
        };
        // Populate with a dummy file so the list is not empty (the iterator will be used during copy)
        throwingList.add(File.createTempFile("cwl-cme-", ".tmp"));
        tempFiles.add(throwingList.get(0));
        // Inject via reflection
        Field field = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        field.setAccessible(true);
        field.set(watchList, throwingList);
        assertThrows(ConcurrentModificationException.class, () -> watchList.getCopyOfFileWatchList(), "Copy construction should trigger iterator and thus throw CME");
    }

    /**
     * Verify that modifications to the returned copy do not affect the internal list
     * even when the internal list is initially empty.
     */
    @Test
    void returnedListModificationDoesNotAffectInternalEmptyList() {
        List<File> copy = watchList.getCopyOfFileWatchList();
        assertTrue(copy.isEmpty(), "Initial copy should be empty");
        // Mutate the copy
        copy.add(new File("dummy"));
        assertEquals(1, copy.size(), "Copy should now contain one dummy element");
        // Internal list must still be empty
        List<File> secondCopy = watchList.getCopyOfFileWatchList();
        assertTrue(secondCopy.isEmpty(), "Internal list must remain empty after mutating the copy");
    }
}
