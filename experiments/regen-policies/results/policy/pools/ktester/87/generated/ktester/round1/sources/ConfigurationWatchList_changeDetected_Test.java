package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.security.Permission;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_changeDetected_Test {

    private ConfigurationWatchList watchList;

    @BeforeEach
    void setupBeforeEach() {
        watchList = new ConfigurationWatchList();
    }

    /**
     * When the watch list is empty, {@code changeDetected()} must return {@code false}.
     */
    @Test
    void changeDetectedEmptyWatchList() {
        assertFalse(watchList.changeDetected(), "changeDetected() should return false when no files are being watched");
    }

    /**
     * When none of the watched files have been modified since the list was built,
     * {@code changeDetected()} must return {@code false}.
     */
    @Test
    void changeDetectedNoModification(@TempDir Path tempDir) throws IOException {
        // create two temporary files
        Path file1 = Files.createFile(tempDir.resolve("file1.txt"));
        Path file2 = Files.createFile(tempDir.resolve("file2.txt"));
        // write initial content so the files exist on disk
        Files.writeString(file1, "initial");
        Files.writeString(file2, "initial");
        // add them to the watch list
        watchList.addToWatchList(file1.toUri().toURL());
        watchList.addToWatchList(file2.toUri().toURL());
        // immediately after adding, no modification should be detected
        assertFalse(watchList.changeDetected(), "changeDetected() should be false when files have not changed");
    }

    /**
     * If any watched file's {@code lastModified()} timestamp changes,
     * {@code changeDetected()} must return {@code true}.
     */
    @Test
    void changeDetectedAfterModification(@TempDir Path tempDir) throws IOException, InterruptedException {
        // create two temporary files
        Path file1 = Files.createFile(tempDir.resolve("file1.txt"));
        Path file2 = Files.createFile(tempDir.resolve("file2.txt"));
        Files.writeString(file1, "initial");
        Files.writeString(file2, "initial");
        // add them to the watch list
        watchList.addToWatchList(file1.toUri().toURL());
        watchList.addToWatchList(file2.toUri().toURL());
        // sanity check – no change yet
        assertFalse(watchList.changeDetected(), "Pre‑condition failure: changeDetected() should be false before we touch a file");
        // modify the first file – this will change its lastModified timestamp
        // Ensure the file system registers a different timestamp (some FS have 1‑second granularity)
        Thread.sleep(1100);
        Files.writeString(file1, "modified content");
        // Now changeDetected should report true
        assertTrue(watchList.changeDetected(), "changeDetected() should be true after a watched file is modified");
    }

    /**
     * Multiple files, none modified – should return {@code false}.
     */
    @Test
    void changeDetectedMultipleFilesNoChange(@TempDir Path tempDir) throws IOException {
        Path f1 = Files.createFile(tempDir.resolve("a.txt"));
        Path f2 = Files.createFile(tempDir.resolve("b.txt"));
        Path f3 = Files.createFile(tempDir.resolve("c.txt"));
        Files.writeString(f1, "a");
        Files.writeString(f2, "b");
        Files.writeString(f3, "c");
        watchList.addToWatchList(f1.toUri().toURL());
        watchList.addToWatchList(f2.toUri().toURL());
        watchList.addToWatchList(f3.toUri().toURL());
        assertFalse(watchList.changeDetected(), "No file has been changed – changeDetected() must return false");
    }

    /**
     * Change detected on the first element of the list.
     */
    @Test
    void changeDetectedFirstElement(@TempDir Path tempDir) throws IOException, InterruptedException {
        Path f1 = Files.createFile(tempDir.resolve("first.txt"));
        Path f2 = Files.createFile(tempDir.resolve("second.txt"));
        Files.writeString(f1, "x");
        Files.writeString(f2, "y");
        watchList.addToWatchList(f1.toUri().toURL());
        watchList.addToWatchList(f2.toUri().toURL());
        // modify the first file only
        Thread.sleep(1100);
        Files.writeString(f1, "changed");
        assertTrue(watchList.changeDetected(), "Modification of the first watched file must cause true");
    }

    /**
     * Change detected on a middle element (second of three).
     */
    @Test
    void changeDetectedMiddleElement(@TempDir Path tempDir) throws IOException, InterruptedException {
        Path f1 = Files.createFile(tempDir.resolve("1.txt"));
        Path f2 = Files.createFile(tempDir.resolve("2.txt"));
        Path f3 = Files.createFile(tempDir.resolve("3.txt"));
        Files.writeString(f1, "a");
        Files.writeString(f2, "b");
        Files.writeString(f3, "c");
        watchList.addToWatchList(f1.toUri().toURL());
        watchList.addToWatchList(f2.toUri().toURL());
        watchList.addToWatchList(f3.toUri().toURL());
        // modify the middle file
        Thread.sleep(1100);
        Files.writeString(f2, "changed");
        assertTrue(watchList.changeDetected(), "Modification of the middle watched file must cause true");
    }

    /**
     * Change detected on the last element of the list.
     */
    @Test
    void changeDetectedLastElement(@TempDir Path tempDir) throws IOException, InterruptedException {
        Path f1 = Files.createFile(tempDir.resolve("one.txt"));
        Path f2 = Files.createFile(tempDir.resolve("two.txt"));
        Path f3 = Files.createFile(tempDir.resolve("three.txt"));
        Files.writeString(f1, "1");
        Files.writeString(f2, "2");
        Files.writeString(f3, "3");
        watchList.addToWatchList(f1.toUri().toURL());
        watchList.addToWatchList(f2.toUri().toURL());
        watchList.addToWatchList(f3.toUri().toURL());
        // modify the last file
        Thread.sleep(1100);
        Files.writeString(f3, "changed");
        assertTrue(watchList.changeDetected(), "Modification of the last watched file must cause true");
    }

    /**
     * Defensive scenario – {@code fileWatchList} larger than {@code lastModifiedList}
     * should throw {@link IndexOutOfBoundsException}.
     */
    @Test
    void mismatchedInternalListsThrows(@TempDir Path tempDir) throws Exception {
        // add two files normally
        Path f1 = Files.createFile(tempDir.resolve("a.txt"));
        Path f2 = Files.createFile(tempDir.resolve("b.txt"));
        Files.writeString(f1, "a");
        Files.writeString(f2, "b");
        watchList.addToWatchList(f1.toUri().toURL());
        watchList.addToWatchList(f2.toUri().toURL());
        // Use reflection to remove the second entry from lastModifiedList
        Field lmField = ConfigurationWatchList.class.getDeclaredField("lastModifiedList");
        lmField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.List<Long> lmList = (java.util.List<Long>) lmField.get(watchList);
        // now size is 1, while fileWatchList size is 2
        lmList.remove(lmList.size() - 1);
        assertThrows(IndexOutOfBoundsException.class, () -> watchList.changeDetected(), "When internal lists are out of sync, changeDetected() must propagate IndexOutOfBoundsException");
    }

    /**
     * Deleting a watched file makes {@code file.lastModified()} return 0,
     * which differs from the stored timestamp → {@code true}.
     */
    @Test
    void fileDeletedAfterBeingAdded(@TempDir Path tempDir) throws IOException {
        Path f = Files.createFile(tempDir.resolve("temp.txt"));
        Files.writeString(f, "data");
        watchList.addToWatchList(f.toUri().toURL());
        // Delete the file
        Files.delete(f);
        assertTrue(watchList.changeDetected(), "Deletion of a watched file should be detected as a change");
    }

    /**
     * Adding a non‑existent path (timestamp 0) and later creating the file
     * should be detected as a change.
     */
    @Test
    void fileCreatedAfterBeingAdded(@TempDir Path tempDir) throws IOException {
        Path futureFile = tempDir.resolve("future.txt");
        // Ensure the file does NOT exist yet
        assertFalse(Files.exists(futureFile));
        watchList.addToWatchList(futureFile.toUri().toURL());
        // No change yet – timestamp stays 0
        assertFalse(watchList.changeDetected(), "Before creation, timestamps are both 0 → no change");
        // Create the file
        Files.createFile(futureFile);
        Files.writeString(futureFile, "now exists");
        assertTrue(watchList.changeDetected(), "Creation of a previously non‑existent watched file must be detected");
    }

    /**
     * Adding the same file twice; a single modification must be detected.
     */
    @Test
    void duplicateFileEntriesOneChanged(@TempDir Path tempDir) throws IOException, InterruptedException {
        Path f = Files.createFile(tempDir.resolve("dup.txt"));
        Files.writeString(f, "original");
        // add the same file twice
        watchList.addToWatchList(f.toUri().toURL());
        watchList.addToWatchList(f.toUri().toURL());
        // modify once
        Thread.sleep(1100);
        Files.writeString(f, "modified");
        assertTrue(watchList.changeDetected(), "Modification of a duplicated watched file must cause true on first mismatching iteration");
    }

    /**
     * Early exit test – the first file is modified, so the method returns {@code true}
     * before it can hit a deliberately corrupted second index.
     */
    @Test
    void earlyExitPreventsLaterException(@TempDir Path tempDir) throws Exception {
        // create two files
        Path f1 = Files.createFile(tempDir.resolve("first.txt"));
        Path f2 = Files.createFile(tempDir.resolve("second.txt"));
        Files.writeString(f1, "1");
        Files.writeString(f2, "2");
        watchList.addToWatchList(f1.toUri().toURL());
        watchList.addToWatchList(f2.toUri().toURL());
        // Shorten lastModifiedList so that accessing index 1 would throw
        Field lmField = ConfigurationWatchList.class.getDeclaredField("lastModifiedList");
        lmField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.List<Long> lmList = (java.util.List<Long>) lmField.get(watchList);
        while (lmList.size() > 1) {
            lmList.remove(lmList.size() - 1);
        }
        // modify the first file – method should return true before touching second entry
        Thread.sleep(1100);
        Files.writeString(f1, "changed");
        assertTrue(watchList.changeDetected(), "Method should return true on first mismatch and never reach the corrupted second index");
    }

    /**
     * Two non‑existent paths are added; both have timestamp 0 and remain unchanged.
     * Expected result: {@code false}.
     */
    @Test
    void allNonExistentFilesUnchanged(@TempDir Path tempDir) throws IOException {
        Path p1 = tempDir.resolve("missing1.txt");
        Path p2 = tempDir.resolve("missing2.txt");
        // ensure they do not exist
        assertFalse(Files.exists(p1));
        assertFalse(Files.exists(p2));
        watchList.addToWatchList(p1.toUri().toURL());
        watchList.addToWatchList(p2.toUri().toURL());
        assertFalse(watchList.changeDetected(), "When both watched paths never exist, timestamps stay equal (0) → no change");
    }

    /**
     * Manually insert a {@code null} into {@code fileWatchList} and expect a
     * {@link NullPointerException} when {@code changeDetected()} accesses it.
     */
    @Test
    void nullFileEntryThrowsNPE(@TempDir Path tempDir) throws Exception {
        // add a legitimate file first so the internal lists are populated
        Path f = Files.createFile(tempDir.resolve("real.txt"));
        Files.writeString(f, "data");
        watchList.addToWatchList(f.toUri().toURL());
        // Replace the first element with null via reflection
        Field fwField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        fwField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.List<File> fwList = (java.util.List<File>) fwField.get(watchList);
        fwList.set(0, null);
        assertThrows(NullPointerException.class, () -> watchList.changeDetected(), "A null entry in fileWatchList must cause NullPointerException");
    }

    /**
     * Manually insert a {@code null} into {@code lastModifiedList} and expect a
     * {@link NullPointerException} when the autounboxing occurs.
     */
    @Test
    void nullTimestampEntryThrowsNPE(@TempDir Path tempDir) throws Exception {
        // add a legitimate file first
        Path f = Files.createFile(tempDir.resolve("real.txt"));
        Files.writeString(f, "data");
        watchList.addToWatchList(f.toUri().toURL());
        // Replace the stored timestamp with null via reflection
        Field lmField = ConfigurationWatchList.class.getDeclaredField("lastModifiedList");
        lmField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.List<Long> lmList = (java.util.List<Long>) lmField.get(watchList);
        lmList.set(0, null);
        assertThrows(NullPointerException.class, () -> watchList.changeDetected(), "A null entry in lastModifiedList must cause NullPointerException during unboxing");
    }

    /**
     * Install a custom {@link SecurityManager} that throws {@link SecurityException}
     * for any {@code File.lastModified()} call. The exception must propagate.
     */
    @Test
    void securityManagerDeniesLastModified(@TempDir Path tempDir) throws IOException {
        Path f = Files.createFile(tempDir.resolve("secure.txt"));
        Files.writeString(f, "secret");
        watchList.addToWatchList(f.toUri().toURL());
        // Install restrictive SecurityManager
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkRead(String file) {
                // Block read (and thus lastModified) for the specific test file
                if (file != null && file.endsWith("secure.txt")) {
                    throw new SecurityException("Access to lastModified denied for test");
                }
            }
        });
        try {
            assertThrows(SecurityException.class, () -> watchList.changeDetected(), "SecurityManager should cause SecurityException when lastModified() is called");
        } finally {
            // Restore original SecurityManager to avoid side effects on other tests
            System.setSecurityManager(original);
        }
    }
}
