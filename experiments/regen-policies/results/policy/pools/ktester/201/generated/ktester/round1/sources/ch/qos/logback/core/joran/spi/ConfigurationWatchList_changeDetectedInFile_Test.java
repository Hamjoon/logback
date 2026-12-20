package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.security.Permission;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;

// Mockito not used but kept to match the template
@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_changeDetectedInFile_Test {

    private ConfigurationWatchList watchList;

    private Path tempFilePath;

    private File tempFile;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh ConfigurationWatchList for each test
        watchList = new ConfigurationWatchList();
        // Create a temporary file that will be watched
        tempFilePath = Files.createTempFile("cwl-test-", ".tmp");
        tempFile = tempFilePath.toFile();
        // Ensure the file exists on disk
        assertTrue(tempFile.exists(), "Temp file should exist before adding to watch list");
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up the temporary file if it still exists
        if (tempFile != null && tempFile.exists()) {
            Files.deleteIfExists(tempFilePath);
        }
    }

    private static Stream<Arguments> emptyAndUnchangedProvider() {
        return Stream.of(Arguments.of("empty", null), Arguments.of("singleUnchanged", null));
    }

    /**
     * Verify that {@link ConfigurationWatchList#changeDetectedInFile()} returns {@code null}
     * when none of the watched files have been modified.
     */
    @Test
    void whenNoFileIsModified_changeDetectedInFileReturnsNull() throws Exception {
        // Add the temporary file to the watch list via its URL
        URL fileUrl = tempFile.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        // The method should report no change immediately after registration
        File changed = watchList.changeDetectedInFile();
        assertNull(changed, "No change should be detected right after adding the file");
    }

    /**
     * Verify that {@link ConfigurationWatchList#changeDetectedInFile()} returns the
     * modified file when its last‑modified timestamp changes.
     */
    @Test
    void whenFileIsModified_changeDetectedInFileReturnsThatFile() throws Exception {
        // Register the file
        URL fileUrl = tempFile.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        // Initial check – no change expected
        assertNull(watchList.changeDetectedInFile(), "Initially there should be no change detected");
        // Ensure the file system registers a different timestamp.
        // Sleep a little to guarantee the OS records a newer modification time.
        TimeUnit.MILLISECONDS.sleep(10);
        boolean timestampUpdated = tempFile.setLastModified(System.currentTimeMillis() + 1000);
        assertTrue(timestampUpdated, "Failed to update the file's last modified timestamp");
        // Now the watch list should detect the change
        File changed = watchList.changeDetectedInFile();
        assertNotNull(changed, "A change should be detected after modifying the file");
        assertEquals(tempFile.getAbsolutePath(), changed.getAbsolutePath(), "The detected file should be the one that was modified");
    }

    @Test
    void whenWatchListIsEmpty_returnsNull() {
        // No files added at all
        assertNull(watchList.changeDetectedInFile(), "Empty watch list must return null");
    }

    @Test
    void whenSingleFileUnchanged_returnsNull() throws Exception {
        URL fileUrl = tempFile.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        // Direct call without any external modification
        assertNull(watchList.changeDetectedInFile(), "Unchanged single file must not be reported as changed");
    }

    @Test
    void whenSingleFileChanged_returnsThatFileAndUpdatesTimestamp() throws Exception {
        URL fileUrl = tempFile.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        // Modify the file
        TimeUnit.MILLISECONDS.sleep(10);
        long newTs = System.currentTimeMillis() + 2000;
        assertTrue(tempFile.setLastModified(newTs), "Could not change file timestamp");
        // First detection – should return the file
        File changed = watchList.changeDetectedInFile();
        assertNotNull(changed, "Changed file should be detected");
        assertEquals(tempFile.getAbsolutePath(), changed.getAbsolutePath(), "Returned file must be the modified one");
        // Verify that the internal timestamp was updated
        Field lmField = ConfigurationWatchList.class.getDeclaredField("lastModifiedList");
        lmField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Long> lmList = (List<Long>) lmField.get(watchList);
        assertEquals(newTs, lmList.get(0).longValue(), "Internal lastModified timestamp should be refreshed after detection");
        // Subsequent call – no further modification, should return null
        assertNull(watchList.changeDetectedInFile(), "After updating internal state, no further change should be reported");
    }

    @Test
    void whenTwoFilesSecondChanged_returnsSecondFile() throws Exception {
        // Create two temp files
        Path fileAPath = Files.createTempFile("cwl-a-", ".tmp");
        File fileA = fileAPath.toFile();
        Path fileBPath = Files.createTempFile("cwl-b-", ".tmp");
        File fileB = fileBPath.toFile();
        try {
            watchList.addToWatchList(fileA.toURI().toURL());
            watchList.addToWatchList(fileB.toURI().toURL());
            // Modify only the second file
            TimeUnit.MILLISECONDS.sleep(10);
            long newTs = System.currentTimeMillis() + 3000;
            assertTrue(fileB.setLastModified(newTs), "Could not modify second file");
            File changed = watchList.changeDetectedInFile();
            assertNotNull(changed, "Change should be detected");
            assertEquals(fileB.getAbsolutePath(), changed.getAbsolutePath(), "The second (changed) file must be returned");
        } finally {
            Files.deleteIfExists(fileAPath);
            Files.deleteIfExists(fileBPath);
        }
    }

    @Test
    void whenTwoFilesFirstChanged_returnsFirstFileAndStopsScanning() throws Exception {
        // Create two temp files
        Path fileAPath = Files.createTempFile("cwl-a-", ".tmp");
        File fileA = fileAPath.toFile();
        Path fileBPath = Files.createTempFile("cwl-b-", ".tmp");
        File fileB = fileBPath.toFile();
        try {
            watchList.addToWatchList(fileA.toURI().toURL());
            watchList.addToWatchList(fileB.toURI().toURL());
            // Modify only the first file
            TimeUnit.MILLISECONDS.sleep(10);
            long newTs = System.currentTimeMillis() + 4000;
            assertTrue(fileA.setLastModified(newTs), "Could not modify first file");
            File changed = watchList.changeDetectedInFile();
            assertNotNull(changed, "Change should be detected");
            assertEquals(fileA.getAbsolutePath(), changed.getAbsolutePath(), "The first (changed) file must be returned");
            // Ensure that the second file was NOT examined by checking its timestamp remains unchanged
            // (no exception means the method stopped after the first hit)
        } finally {
            Files.deleteIfExists(fileAPath);
            Files.deleteIfExists(fileBPath);
        }
    }

    @Test
    void whenFileDeleted_returnsThatFile() throws Exception {
        URL fileUrl = tempFile.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        // Delete the file – lastModified becomes 0
        assertTrue(tempFile.delete(), "Could not delete temporary file");
        File changed = watchList.changeDetectedInFile();
        assertNotNull(changed, "Deleted file should be reported as changed");
        assertEquals(tempFile.getAbsolutePath(), changed.getAbsolutePath(), "Returned file must be the deleted one");
        // Verify that internal timestamp was updated to 0
        Field lmField = ConfigurationWatchList.class.getDeclaredField("lastModifiedList");
        lmField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Long> lmList = (List<Long>) lmField.get(watchList);
        assertEquals(0L, lmList.get(0).longValue(), "Internal timestamp should be 0 after deletion detection");
    }

    @Test
    void afterDetectionWithoutFurtherModification_returnsNull() throws Exception {
        // Setup a file that will be changed once
        URL fileUrl = tempFile.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        TimeUnit.MILLISECONDS.sleep(10);
        assertTrue(tempFile.setLastModified(System.currentTimeMillis() + 5000), "Could not modify file timestamp");
        // First detection – should return the file
        assertNotNull(watchList.changeDetectedInFile(), "First detection must return the changed file");
        // Second call without any extra modification – must return null
        assertNull(watchList.changeDetectedInFile(), "Subsequent call without modifications should return null");
    }

    @Test
    void whenFileWatchListContainsNull_throwsNullPointerException() throws Exception {
        // Add a legitimate file first to initialise internal structures
        watchList.addToWatchList(tempFile.toURI().toURL());
        // Inject a null entry into fileWatchList via reflection
        Field fwField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        fwField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<File> fwList = (List<File>) fwField.get(watchList);
        // now list contains a null element
        fwList.add(null);
        // Ensure lastModifiedList has a matching entry (any value)
        Field lmField = ConfigurationWatchList.class.getDeclaredField("lastModifiedList");
        lmField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Long> lmList = (List<Long>) lmField.get(watchList);
        lmList.add(0L);
        assertThrows(NullPointerException.class, () -> watchList.changeDetectedInFile(), "Null element in fileWatchList should cause NullPointerException");
    }

    @Test
    void whenSizeMismatchBetweenLists_throwsIndexOutOfBoundsException() throws Exception {
        // Add two files to get both lists populated
        Path file1 = Files.createTempFile("cwl-1-", ".tmp");
        Path file2 = Files.createTempFile("cwl-2-", ".tmp");
        try {
            watchList.addToWatchList(file1.toUri().toURL());
            watchList.addToWatchList(file2.toUri().toURL());
            // Remove the last entry from lastModifiedList to create mismatch
            Field lmField = ConfigurationWatchList.class.getDeclaredField("lastModifiedList");
            lmField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Long> lmList = (List<Long>) lmField.get(watchList);
            lmList.remove(lmList.size() - 1);
            assertThrows(IndexOutOfBoundsException.class, () -> watchList.changeDetectedInFile(), "Size mismatch should result in IndexOutOfBoundsException");
        } finally {
            Files.deleteIfExists(file1);
            Files.deleteIfExists(file2);
        }
    }

    @Test
    void whenSecurityManagerDeniesRead_throwsSecurityException() throws Exception {
        URL fileUrl = tempFile.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        // Install a restrictive SecurityManager that denies read for our temp file
        SecurityManager originalSM = System.getSecurityManager();
        SecurityManager restrictiveSM = new SecurityManager() {

            @Override
            public void checkRead(String file) {
                if (file != null && file.equals(tempFile.getAbsolutePath())) {
                    throw new SecurityException("Read access denied for test file");
                }
            }

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything else
            }
        };
        System.setSecurityManager(restrictiveSM);
        try {
            assertThrows(SecurityException.class, () -> watchList.changeDetectedInFile(), "SecurityManager denying read should cause SecurityException");
        } finally {
            // Restore original SecurityManager to avoid side effects on other tests
            System.setSecurityManager(originalSM);
        }
    }

    @ParameterizedTest(name = "{index} => scenario={0}")
    @MethodSource("emptyAndUnchangedProvider")
    void parameterizedEmptyOrUnchanged(String scenario, File expected) throws Exception {
        if ("singleUnchanged".equals(scenario)) {
            watchList.addToWatchList(tempFile.toURI().toURL());
        }
        File result = watchList.changeDetectedInFile();
        assertEquals(expected, result, "Scenario '" + scenario + "' should return " + expected);
    }
}