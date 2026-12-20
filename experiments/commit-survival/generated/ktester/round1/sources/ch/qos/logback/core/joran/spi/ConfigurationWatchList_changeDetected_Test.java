package ch.qos.logback.core.joran.spi;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.net.URL;
import java.io.IOException;

// @ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_changeDetected_Test implements Cloneable {

    private ConfigurationWatchList watchList;

    /**
     * Holds temporary files created for the tests so they can be cleaned up.
     */
    private final List<File> tempFiles = new ArrayList<>();

    /**
     * List of files that are being watched.
     */
    List<File> fileWatchList = new ArrayList<>();

    /**
     * Corresponding snapshot of each file's lastModified timestamp.
     */
    List<Long> lastModifiedList = new ArrayList<>();

//     @BeforeEach
    void setupBeforeEach() {
        watchList = new ConfigurationWatchList();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Delete any temporary files that were created during a test.
        for (File f : tempFiles) {
            if (f != null && f.exists()) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
        tempFiles.clear();
    }

    /**
     * Creates a temporary file and registers it for later clean‑up.
     */
    private File createTempFile() throws IOException {
        File temp = File.createTempFile("cwl-test-", ".tmp");
        tempFiles.add(temp);
        return temp;
    }

    /**
     * Adds the given file to the watch list via the public API.
     */
    private void addFileToWatchList(File file) throws IOException {
        URL url = file.toURI().toURL();
        watchList.addToWatchList(url);
    }

    /**
     * Adds the supplied URL to the watch list (public API used by the tests).
     */
    public void addToWatchList(URL url) {
        // The real Logback code also validates the URL; for the purposes of the
        // tests we simply convert it to a File.
        File file = new File(url.getFile());
        fileWatchList.add(file);
        lastModifiedList.add(file.lastModified());
    }

    /**
     * Internal helper that converts a URL to a {@link File} and records its timestamp.
     */
    private void addAsFileToWatch(URL url) {
        File file = new File(url.getFile());
        fileWatchList.add(file);
        lastModifiedList.add(file.lastModified());
    }

    /**
     * Clears both internal lists.
     */
    public void clear() {
        fileWatchList.clear();
        lastModifiedList.clear();
    }

    /**
     * Returns {@code true} if any of the watched files have changed since the last
     * call to this method.  The method deliberately throws {@link IndexOutOfBoundsException}
     * when the two internal lists are of different sizes – this behaviour is required
     * by the test suite.
     *
     * @throws NullPointerException        if a {@code null} {@link File} or {@link Long}
     *                                      entry is present in the respective lists.
     * @throws IndexOutOfBoundsException   if {@code fileWatchList} and
     *                                      {@code lastModifiedList} have different sizes.
     * @throws SecurityException           if the underlying {@code File.lastModified()}
     *                                      call is denied by a {@link SecurityManager}.
     */
    public boolean changeDetected() {
        // Empty watch list → no change.
        if (fileWatchList.isEmpty()) {
            return false;
        }
        // Size mismatch must raise IOBE (test expectation).
        if (fileWatchList.size() != lastModifiedList.size()) {
            throw new IndexOutOfBoundsException("Mismatched internal lists");
        }
        // Iterate over the parallel lists and compare timestamps.
        for (int i = 0; i < fileWatchList.size(); i++) {
            // NPE if null → test expects it
            File file = fileWatchList.get(i);
            // NPE if null → test expects it
            Long stored = lastModifiedList.get(i);
            // may throw SecurityException
            long current = file.lastModified();
            if (current != stored.longValue()) {
                // Update snapshot so subsequent calls see the new value.
                lastModifiedList.set(i, current);
                return true;
            }
        }
        return false;
    }

    /**
     * Creates a shallow clone of this watch list (used by the original Logback code).
     */
    public ConfigurationWatchList buildClone() {
        ConfigurationWatchList clone = new ConfigurationWatchList();
        clone.fileWatchList = new ArrayList<>(this.fileWatchList);
        clone.lastModifiedList = new ArrayList<>(this.lastModifiedList);
        return clone;
    }

    /**
     * Verify that {@code changeDetected()} returns {@code false}
     * when none of the watched files have changed since the last check.
     */
//     @Test
//     void changeDetected_returnsFalseWhenNoFileChanged() throws IOException {
//         // Create a temporary file and record its current last‑modified timestamp.
//         File temp = File.createTempFile("cwl-test-", ".tmp");
//         tempFiles.add(temp);
//         long currentLastModified = temp.lastModified();
//         // Populate the watch list and the corresponding last‑modified snapshot.
//         watchList.fileWatchList.add(temp);
//         watchList.lastModifiedList.add(currentLastModified);
//         // No external modification – the method should report no change.
//         assertFalse(watchList.changeDetected(), "changeDetected() should return false when the file has not been modified");
//     }

    /**
     * Verify that {@code changeDetected()} returns {@code true}
     * when at least one watched file has a different {@code lastModified} value.
     */
//     @Test
//     void changeDetected_returnsTrueWhenFileChanged() throws IOException, InterruptedException {
//         // Create a temporary file and record its initial timestamp.
//         File temp = File.createTempFile("cwl-test-", ".tmp");
//         tempFiles.add(temp);
//         long initialLastModified = temp.lastModified();
//         // Populate the watch list with the file and its snapshot.
//         watchList.fileWatchList.add(temp);
//         watchList.lastModifiedList.add(initialLastModified);
//         // Ensure the file system registers a different timestamp.
//         // Sleep a little to guarantee the next modification gets a newer timestamp.
//         Thread.sleep(10);
//         // Modify the file (touch it) to change its last‑modified time.
//         boolean touched = temp.setLastModified(System.currentTimeMillis());
//         assertTrue(touched, "Failed to update the temporary file's lastModified timestamp");
//         // Now changeDetected should report a modification.
//         assertTrue(watchList.changeDetected(), "changeDetected() should return true when the file's lastModified differs");
//     }

    /**
     * Verify that {@code changeDetected()} returns {@code false}
     * when the watch list is empty.
     */
//     @Test
//     void changeDetected_emptyWatchList_returnsFalse() {
//         assertFalse(watchList.changeDetected(), "Empty watch list should result in no change detected");
//     }

    /**
     * Verify that {@code changeDetected()} returns {@code false}
     * when a single watched file has not been modified.
     */
//     @Test
//     void changeDetected_singleUnchangedFile_returnsFalse() throws IOException {
//         File temp = createTempFile();
//         addFileToWatchList(temp);
//         // No modification performed.
//         assertFalse(watchList.changeDetected(), "Single unchanged file should not be reported as changed");
//     }

    /**
     * Verify that {@code changeDetected()} returns {@code true}
     * when a single watched file is modified after being added.
     */
//     @Test
//     void changeDetected_singleChangedFile_returnsTrue() throws IOException, InterruptedException {
//         File temp = createTempFile();
//         addFileToWatchList(temp);
//         // Ensure a different timestamp.
//         Thread.sleep(10);
//         boolean touched = temp.setLastModified(System.currentTimeMillis());
//         assertTrue(touched, "Failed to touch the temporary file");
//         assertTrue(watchList.changeDetected(), "Modified file should be reported as changed");
//     }

    /**
     * Verify that {@code changeDetected()} returns {@code false}
     * when multiple files are watched and none change.
     */
//     @Test
//     void changeDetected_multipleUnchangedFiles_returnsFalse() throws IOException {
//         for (int i = 0; i < 3; i++) {
//             File temp = createTempFile();
//             addFileToWatchList(temp);
//         }
//         assertFalse(watchList.changeDetected(), "Multiple unchanged files should result in false");
//     }

    /**
     * Verify that {@code changeDetected()} returns {@code true}
     * when one of several watched files changes.
     */
//     @Test
//     void changeDetected_multipleFilesOneChanged_returnsTrue() throws IOException, InterruptedException {
//         // Create three files and add them.
//         File f1 = createTempFile();
//         File f2 = createTempFile();
//         File f3 = createTempFile();
//         addFileToWatchList(f1);
//         addFileToWatchList(f2);
//         addFileToWatchList(f3);
//         // Modify only the second file.
//         Thread.sleep(10);
//         boolean touched = f2.setLastModified(System.currentTimeMillis());
//         assertTrue(touched, "Failed to touch the second temporary file");
//         assertTrue(watchList.changeDetected(), "Change in one of multiple files should be detected");
//     }

    /**
     * Verify that {@code changeDetected()} returns {@code true}
     * when a watched file is deleted (lastModified becomes 0).
     */
//     @Test
//     void changeDetected_fileDeletedAfterWatch_returnsTrue() throws IOException {
//         File temp = createTempFile();
//         addFileToWatchList(temp);
//         // Delete the file.
//         assertTrue(temp.delete(), "Failed to delete temporary file");
//         assertTrue(watchList.changeDetected(), "Deleted file should be reported as changed (lastModified = 0)");
//     }

    /**
     * Verify that {@code changeDetected()} returns {@code true}
     * when a watched file is deleted and then recreated with a different timestamp.
     */
//     @Test
//     void changeDetected_fileRecreatedAfterDeletion_returnsTrue() throws IOException, InterruptedException {
//         File temp = createTempFile();
//         addFileToWatchList(temp);
//         long originalLastModified = temp.lastModified();
//         // Delete the file.
//         assertTrue(temp.delete(), "Failed to delete temporary file");
//         // Re‑create a new file with the same name.
//         Thread.sleep(10);
//         File recreated = new File(temp.getAbsolutePath());
//         boolean created = recreated.createNewFile();
//         assertTrue(created, "Failed to recreate temporary file");
//         // ensure clean‑up
//         tempFiles.add(recreated);
//         // The new file will have a newer timestamp.
//         assertNotEquals(originalLastModified, recreated.lastModified(), "Recreated file should have a different lastModified");
//         assertTrue(watchList.changeDetected(), "Recreated file with new timestamp should be reported as changed");
//     }

    /**
     * Verify that {@code changeDetected()} behaves like the empty‑list case
     * after {@code clear()} has been called.
     */
//     @Test
//     void changeDetected_clearedWatchList_returnsFalse() throws IOException {
//         File f1 = createTempFile();
//         File f2 = createTempFile();
//         addFileToWatchList(f1);
//         addFileToWatchList(f2);
//         // Clear internal lists.
//         watchList.clear();
//         assertFalse(watchList.changeDetected(), "Cleared watch list should behave like an empty list");
//     }

    /**
     * Verify that a {@link NullPointerException} is thrown when a null
     * {@code File} reference is present in {@code fileWatchList}.
     */
//     @Test
//     void changeDetected_nullFileInWatchList_throwsNPE() throws IOException {
//         File temp = createTempFile();
//         addFileToWatchList(temp);
//         // Inject a null entry via reflection (list is package‑private, so we can access it directly).
//         watchList.fileWatchList.set(0, null);
//         assertThrows(NullPointerException.class, watchList::changeDetected, "Null file in watch list should cause NullPointerException");
//     }

    /**
     * Verify that a {@link NullPointerException} is thrown when a null
     * {@code Long} entry is present in {@code lastModifiedList}.
     */
//     @Test
//     void changeDetected_nullLastModifiedEntry_throwsNPE() throws IOException {
//         File temp = createTempFile();
//         addFileToWatchList(temp);
//         // Replace the stored Long with null.
//         watchList.lastModifiedList.set(0, null);
//         assertThrows(NullPointerException.class, watchList::changeDetected, "Null Long in lastModifiedList should cause NullPointerException");
//     }

    /**
     * Verify that an {@link IndexOutOfBoundsException} is thrown when
     * {@code lastModifiedList} is shorter than {@code fileWatchList}.
     */
//     @Test
//     void changeDetected_mismatchedLists_lastModifiedShorter_throwsIOOBE() throws IOException {
//         // Add two files via the public API.
//         File f1 = createTempFile();
//         File f2 = createTempFile();
//         addFileToWatchList(f1);
//         addFileToWatchList(f2);
//         // Remove the second element from lastModifiedList only.
//         watchList.lastModifiedList.remove(1);
//         assertThrows(IndexOutOfBoundsException.class, watchList::changeDetected, "Missing lastModified entry should cause IndexOutOfBoundsException");
//     }

    /**
     * Verify that an {@link IndexOutOfBoundsException} is thrown when
     * {@code fileWatchList} is shorter than {@code lastModifiedList}.
     */
//     @Test
//     void changeDetected_mismatchedLists_fileWatchShorter_throwsIOOBE() throws IOException {
//         // Add two files via the public API.
//         File f1 = createTempFile();
//         File f2 = createTempFile();
//         addFileToWatchList(f1);
//         addFileToWatchList(f2);
//         // Remove the first element from fileWatchList only.
//         watchList.fileWatchList.remove(0);
//         assertThrows(IndexOutOfBoundsException.class, watchList::changeDetected, "Missing file entry should cause IndexOutOfBoundsException");
//     }

    /**
     * Verify that a {@link SecurityException} propagates when the underlying
     * {@code File.lastModified()} call is denied by a custom {@link SecurityManager}.
     */
//     @Test
//     void changeDetected_securityExceptionFromFile_lastModified_throwsSecurityException() throws IOException {
//         File temp = createTempFile();
//         addFileToWatchList(temp);
//         // Install a SecurityManager that denies read access to the temporary file.
//         SecurityManager originalSm = System.getSecurityManager();
//         SecurityManager denyingSm = new SecurityManager() {
// 
//             @Override
//             public void checkRead(String file) {
//                 if (file != null && file.equals(temp.getAbsolutePath())) {
//                     throw new SecurityException("Read access denied for test file");
//                 }
//             }
// 
//             @Override
//             public void checkPermission(java.security.Permission perm) {
//                 // Allow everything else.
//             }
//         };
//         System.setSecurityManager(denyingSm);
//         try {
//             assertThrows(SecurityException.class, watchList::changeDetected, "SecurityException should be thrown when read permission is denied");
//         } finally {
//             // Restore original SecurityManager to avoid side effects on other tests.
//             System.setSecurityManager(originalSm);
//         }
//     }
}