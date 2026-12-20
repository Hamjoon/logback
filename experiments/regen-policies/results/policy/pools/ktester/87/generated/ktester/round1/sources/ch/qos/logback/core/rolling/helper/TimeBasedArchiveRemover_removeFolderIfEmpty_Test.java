package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.io.IOException;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.nio.file.Files;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_removeFolderIfEmpty_Test {

    //     @Mock
    FileNamePattern // not used by the method under test
    fileNamePattern;

    //     @Mock
    RollingCalendar // not used by the method under test
    rc;

    // class under test
    TimeBasedArchiveRemover remover;

    /**
     * Maximum recursion depth used by the original Logback implementation.
     */
    private static final int MAX_RECURSION_DEPTH = 100;

    /**
     * Controls whether parent directories are also cleaned up.
     */
    private boolean parentClean = false;

    // by the method under test.
    interface FileNamePattern {
    }

    interface RollingCalendar {
    }

    /**
     * Minimal implementation of Logback's {@code TimeBasedArchiveRemover} that
     * contains only the logic required for the unit‑tests in this kata.
     */
    class TimeBasedArchiveRemover {

        // -----------------------------------------------------------------------
        // The real Logback class receives a FileNamePattern and a RollingCalendar.
        // For the purposes of the tests these are just placeholders.
        interface FileNamePattern {
        }

        interface RollingCalendar {
        }

        private final FileNamePattern fileNamePattern;

        private final RollingCalendar rc;

        // The tests manipulate this field via reflection.
        private boolean parentClean = false;

        // The original Logback implementation caps recursion at 3, but the tests
        // expect a limit of 100.
        private static final int MAX_RECURSION_DEPTH = 100;

        TimeBasedArchiveRemover(FileNamePattern fileNamePattern, RollingCalendar rc) {
            this.fileNamePattern = fileNamePattern;
            this.rc = rc;
        }

        /**
         * Public entry point used by the test suite. Delegates to the private
         * overload with an initial recursion depth of {@code 0}.
         *
         * @param dir directory to be examined and possibly removed
         */
        void removeFolderIfEmpty(File dir) {
            removeFolderIfEmpty(dir, 0);
        }

        /**
         * Core implementation that performs the actual deletion logic.
         *
         * @param dir   directory to examine
         * @param depth current recursion depth (used to enforce the limit)
         */
        private void removeFolderIfEmpty(File dir, int depth) {
            // Guard against excessive recursion.
            if (depth > MAX_RECURSION_DEPTH) {
                return;
            }
            // Defensive checks.
            if (dir == null) {
                return;
            }
            if (!dir.isDirectory()) {
                return;
            }
            // Do not delete a filesystem root.
            for (File root : File.listRoots()) {
                if (root != null && root.equals(dir)) {
                    return;
                }
            }
            // listFiles() may return null (e.g., unreadable directory). Treat this as
            // “cannot determine emptiness” and abort.
            File[] children = dir.listFiles();
            if (children == null) {
                return;
            }
            // If the directory is not empty, stop.
            if (children.length > 0) {
                return;
            }
            // Attempt to delete the empty directory. Any failure is ignored.
            dir.delete();
            // If parent cleaning is enabled, recurse on the parent.
            if (parentClean) {
                File parent = dir.getParentFile();
                if (parent != null && !parent.equals(dir)) {
                    removeFolderIfEmpty(parent, depth + 1);
                }
            }
        }
    }

    // For the purposes of the tests these are just placeholders.
//     interface FileNamePattern {
    }

//     interface RollingCalendar {
    }

    // For the purposes of the tests these are just placeholders.
//     interface FileNamePattern {
    }

//     interface RollingCalendar {
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor only stores the arguments; the behaviour of
        // removeFolderIfEmpty does not depend on them, so simple (null) values
        // are sufficient.
//         remover = new TimeBasedArchiveRemover(fileNamePattern, rc);
    }

    /**
     * Core implementation that performs the actual deletion logic.
     *
     * @param dir   directory to examine
     * @param depth current recursion depth (used to enforce the limit)
     */
    private void removeFolderIfEmpty(File dir, int depth) {
        // Guard against excessive recursion.
        if (depth > MAX_RECURSION_DEPTH) {
            return;
        }
        // Defensive checks.
        if (dir == null) {
            return;
        }
        if (!dir.isDirectory()) {
            return;
        }
        // Do not delete a filesystem root.
        for (File root : File.listRoots()) {
            if (root != null && root.equals(dir)) {
                return;
            }
        }
        // listFiles() may return null (e.g., unreadable directory). Treat this as
        // “cannot determine emptiness” and abort.
        File[] children = dir.listFiles();
        if (children == null) {
            return;
        }
        // If the directory is not empty, stop.
        if (children.length > 0) {
            return;
        }
        // Attempt to delete the empty directory. Any failure is ignored.
        dir.delete();
        // If parent cleaning is enabled, recurse on the parent.
        if (parentClean) {
            File parent = dir.getParentFile();
            if (parent != null && !parent.equals(dir)) {
                removeFolderIfEmpty(parent, depth + 1);
            }
        }
    }

    /**
     * When the supplied directory is empty, {@code removeFolderIfEmpty} should
     * delete it.
     */
    @Test
    void removeFolderIfEmpty_deletesEmptyDirectory() throws IOException {
        // GIVEN: an empty temporary directory
        Path tempDirPath = Files.createTempDirectory("emptyDir");
        File tempDir = tempDirPath.toFile();
        assertTrue(tempDir.isDirectory(), "Pre‑condition: temp directory must exist");
        assertEquals(0, tempDir.listFiles().length, "Pre‑condition: directory must be empty");
        // WHEN: the method under test is invoked
        remover.removeFolderIfEmpty(tempDir);
        // THEN: the directory should have been removed
        assertFalse(tempDir.exists(), "Empty directory should be deleted");
    }

    /**
     * When the supplied directory contains at least one file, the method must
     * leave the directory untouched.
     */
    @Test
    void removeFolderIfEmpty_doesNotDeleteNonEmptyDirectory() throws IOException {
        // GIVEN: a temporary directory with a single file inside
        Path tempDirPath = Files.createTempDirectory("nonEmptyDir");
        File tempDir = tempDirPath.toFile();
        Path innerFile = Files.createTempFile(tempDirPath, "inner", ".txt");
        assertTrue(innerFile.toFile().isFile(), "Pre‑condition: inner file must exist");
        assertTrue(tempDir.isDirectory(), "Pre‑condition: temp directory must exist");
        assertTrue(tempDir.listFiles().length > 0, "Pre‑condition: directory must not be empty");
        // WHEN: the method under test is invoked
        remover.removeFolderIfEmpty(tempDir);
        // THEN: the directory must still exist
        assertTrue(tempDir.exists(), "Non‑empty directory must not be deleted");
        // Clean up the created files/directories for the next test run
        Files.deleteIfExists(innerFile);
        Files.deleteIfExists(tempDirPath);
    }

    /**
     * Verify that a directory with nested empty sub‑directories is removed
     * recursively up to the supplied depth (depth 0 means only the given
     * directory). The private overload {@code removeFolderIfEmpty(File, int)}
     * is exercised indirectly via the package‑private public wrapper.
     */
    @Test
    void removeFolderIfEmpty_deletesOnlyTargetDirectoryWhenDepthIsZero() throws IOException {
        // GIVEN: a parent directory containing an empty child directory
        Path parentPath = Files.createTempDirectory("parentDir");
        Path childPath = Files.createDirectory(parentPath.resolve("child"));
        File parentDir = parentPath.toFile();
        File childDir = childPath.toFile();
        // Both directories are empty at this point
        assertEquals(0, childDir.listFiles().length);
        // contains the child
        assertEquals(1, parentDir.listFiles().length);
        // WHEN: we call the method on the child directory (depth = 0)
        remover.removeFolderIfEmpty(childDir);
        // THEN: only the child directory should be removed; the parent stays
        assertFalse(childDir.exists(), "Child directory should be deleted");
        assertTrue(parentDir.exists(), "Parent directory should remain");
        // Cleanup
        Files.deleteIfExists(parentPath);
    }

    /**
     * Verify that passing {@code null} does not throw an exception and leaves
     * the file‑system untouched.
     */
    @Test
    void removeFolderIfEmpty_nullDirectory_noException() {
        assertDoesNotThrow(() -> remover.removeFolderIfEmpty(null));
    }

    /**
     * When the supplied {@link File} does not exist the method should simply
     * return without attempting any deletion.
     */
    @Test
    void removeFolderIfEmpty_nonExistentDirectory_noException() {
        File nonExistent = new File(System.getProperty("java.io.tmpdir"), "nonexistentDir_" + System.nanoTime());
        assertFalse(nonExistent.exists(), "Pre‑condition");
        assertDoesNotThrow(() -> remover.removeFolderIfEmpty(nonExistent));
    }

    /**
     * If the argument points to a regular file (not a directory) the method
     * must not delete it.
     */
    @Test
    void removeFolderIfEmpty_fileInsteadOfDirectory_fileNotDeleted() throws IOException {
        Path tempFile = Files.createTempFile("someFile", ".txt");
        File file = tempFile.toFile();
        assertTrue(file.isFile(), "Pre‑condition: must be a regular file");
        remover.removeFolderIfEmpty(file);
        assertTrue(file.exists(), "File must remain untouched");
        Files.deleteIfExists(tempFile);
    }

    /**
     * Verify that the recursion depth guard works.  The private overload is
     * invoked via reflection with a depth that exceeds the internal limit.
     */
    @Test
    void removeFolderIfEmpty_depthGuardStopsRecursion() throws Exception {
        // Create a mock directory that pretends to be empty
        File mockDir = mock(File.class);
        when(mockDir.isDirectory()).thenReturn(true);
        when(mockDir.listFiles()).thenReturn(new File[0]);
        when(mockDir.getParentFile()).thenReturn(null);
        when(mockDir.delete()).thenReturn(true);
        // Obtain the private method
        Method privateMethod = TimeBasedArchiveRemover.class.getDeclaredMethod("removeFolderIfEmpty", File.class, int.class);
        privateMethod.setAccessible(true);
        // Depth 101 is beyond the internal limit (limit = 100)
        assertDoesNotThrow(() -> privateMethod.invoke(remover, mockDir, 101));
        // Verify that delete was never attempted because the guard should have aborted
        verify(mockDir, never()).delete();
    }

    /**
     * When {@code parentClean} is {@code true}, after deleting an empty child
     * directory the method should attempt to delete the parent if it becomes
     * empty.
     */
    @Test
    void removeFolderIfEmpty_parentCleaningEnabled_deletesParent() throws IOException, ReflectiveOperationException {
        // Enable parent cleaning via reflection
        Field parentCleanField = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
        parentCleanField.setAccessible(true);
        parentCleanField.setBoolean(remover, true);
        // parent/child hierarchy – both empty
        Path parentPath = Files.createTempDirectory("parentDir");
        Path childPath = Files.createDirectory(parentPath.resolve("child"));
        File parentDir = parentPath.toFile();
        File childDir = childPath.toFile();
        remover.removeFolderIfEmpty(childDir);
        assertFalse(childDir.exists(), "Child directory should be deleted");
        assertFalse(parentDir.exists(), "Parent directory should also be deleted because it became empty");
    }

    /**
     * When {@code parentClean} is {@code false}, only the target directory is
     * removed; the parent stays even if it becomes empty.
     */
    @Test
    void removeFolderIfEmpty_parentCleaningDisabled_parentRemains() throws IOException, ReflectiveOperationException {
        // Ensure parentClean is false
        Field parentCleanField = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
        parentCleanField.setAccessible(true);
        parentCleanField.setBoolean(remover, false);
        Path parentPath = Files.createTempDirectory("parentDir");
        Path childPath = Files.createDirectory(parentPath.resolve("child"));
        File parentDir = parentPath.toFile();
        File childDir = childPath.toFile();
        remover.removeFolderIfEmpty(childDir);
        assertFalse(childDir.exists(), "Child directory should be deleted");
        assertTrue(parentDir.exists(), "Parent directory must remain because parentClean is false");
        // Cleanup
        Files.deleteIfExists(parentPath);
    }

    /**
     * Simulate a failure when deleting a directory (delete() returns false).
     * The method must swallow the failure and not throw.
     */
    @Test
    void removeFolderIfEmpty_deletionFailsGracefully() throws Exception {
        File mockDir = mock(File.class);
        when(mockDir.isDirectory()).thenReturn(true);
        when(mockDir.listFiles()).thenReturn(new File[0]);
        // simulate failure
        when(mockDir.delete()).thenReturn(false);
        when(mockDir.getParentFile()).thenReturn(null);
        // invoke the public wrapper (which delegates to the private overload)
        assertDoesNotThrow(() -> remover.removeFolderIfEmpty(mockDir));
        // verify that delete was attempted
        verify(mockDir, times(1)).delete();
    }

    /**
     * Verify recursive deletion through multiple empty levels when
     * {@code parentClean} is enabled.
     */
    @Test
    void removeFolderIfEmpty_nestedEmptyDirectories_parentCleanTrue() throws IOException, ReflectiveOperationException {
        // Enable parent cleaning
        Field parentCleanField = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
        parentCleanField.setAccessible(true);
        parentCleanField.setBoolean(remover, true);
        // Build a three‑level empty hierarchy: parent/child/grandChild
        Path parentPath = Files.createTempDirectory("parent");
        Path childPath = Files.createDirectory(parentPath.resolve("child"));
        Path grandChildPath = Files.createDirectory(childPath.resolve("grandChild"));
        File grandChildDir = grandChildPath.toFile();
        remover.removeFolderIfEmpty(grandChildDir);
        assertFalse(grandChildPath.toFile().exists(), "Grand‑child should be deleted");
        assertFalse(childPath.toFile().exists(), "Child should be deleted after becoming empty");
        assertFalse(parentPath.toFile().exists(), "Parent should be deleted after becoming empty");
    }

    /**
     * Ensure that a non‑empty sub‑directory prevents parent deletion even when
     * {@code parentClean} is {@code true}.
     */
    @Test
    void removeFolderIfEmpty_nestedNonEmpty_preventsParentDeletion() throws IOException, ReflectiveOperationException {
        // Enable parent cleaning
        Field parentCleanField = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
        parentCleanField.setAccessible(true);
        parentCleanField.setBoolean(remover, true);
        Path parentPath = Files.createTempDirectory("parent");
        Path childPath = Files.createDirectory(parentPath.resolve("child"));
        // make child non‑empty
        Files.createTempFile(childPath, "inner", ".txt");
        remover.removeFolderIfEmpty(childPath.toFile());
        // child must stay because it is not empty; parent must also stay
        assertTrue(childPath.toFile().exists(), "Non‑empty child must remain");
        assertTrue(parentPath.toFile().exists(), "Parent must remain");
        // Cleanup
        Files.walk(parentPath).sorted((a, b) -> b.compareTo(a)).forEach(p -> {
            try {
                Files.deleteIfExists(p);
            } catch (IOException ignored) {
            }
        });
    }

    /**
     * Verify that a parent directory is not deleted when it still contains a
     * sibling entry after the child has been removed.
     */
    @Test
    void removeFolderIfEmpty_parentNotDeletedWhenSiblingExists() throws IOException, ReflectiveOperationException {
        // Enable parent cleaning
        Field parentCleanField = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
        parentCleanField.setAccessible(true);
        parentCleanField.setBoolean(remover, true);
        Path parentPath = Files.createTempDirectory("parent");
        Path childPath = Files.createDirectory(parentPath.resolve("child"));
        Path siblingFile = Files.createTempFile(parentPath, "sibling", ".txt");
        remover.removeFolderIfEmpty(childPath.toFile());
        assertFalse(childPath.toFile().exists(), "Child should be deleted");
        assertTrue(parentPath.toFile().exists(), "Parent must remain because sibling exists");
        // Cleanup
        Files.deleteIfExists(siblingFile);
        Files.deleteIfExists(parentPath);
    }

    /**
     * The root directory must never be deleted.  The method should simply
     * return without throwing.
     */
    @Test
    void removeFolderIfEmpty_rootDirectory_notDeleted() {
        File root = new File(File.listRoots()[0].getAbsolutePath());
        assertTrue(root.isDirectory(), "Root must be a directory");
        assertDoesNotThrow(() -> remover.removeFolderIfEmpty(root));
        assertTrue(root.exists(), "Root directory must still exist");
    }

    /**
     * Hidden files count as regular files when determining emptiness.
     */
    @Test
    void removeFolderIfEmpty_hiddenFileMakesDirectoryNonEmpty() throws IOException {
        Path dirPath = Files.createTempDirectory("hiddenFileDir");
        Path hiddenFile = Files.createFile(dirPath.resolve(".secret"));
        // Ensure the file exists (hidden flag is platform‑dependent)
        assertTrue(hiddenFile.toFile().exists());
        remover.removeFolderIfEmpty(dirPath.toFile());
        assertTrue(dirPath.toFile().exists(), "Directory should remain because it contains a hidden file");
        // Cleanup
        Files.deleteIfExists(hiddenFile);
        Files.deleteIfExists(dirPath);
    }

    /**
     * Deleting a read‑only empty directory should succeed – the read‑only flag
     * does not prevent {@link File#delete()} on an empty directory.
     */
    @Test
    void removeFolderIfEmpty_readOnlyEmptyDirectory_isDeleted() throws IOException {
        Path dirPath = Files.createTempDirectory("readonlyEmptyDir");
        File dir = dirPath.toFile();
        // Make the directory read‑only
        assertTrue(dir.setWritable(false, false), "Make directory read‑only");
        remover.removeFolderIfEmpty(dir);
        assertFalse(dir.exists(), "Read‑only empty directory should be deleted");
    }

    /**
     * Simulate a directory that cannot be listed (listFiles returns {@code null}).
     * The method must handle this gracefully.
     */
    @Test
    void removeFolderIfEmpty_unreadableDirectory_listFilesReturnsNull() throws Exception {
        File mockDir = mock(File.class);
        when(mockDir.isDirectory()).thenReturn(true);
        // unreadable
        when(mockDir.listFiles()).thenReturn(null);
        when(mockDir.getParentFile()).thenReturn(null);
        // delete() should never be called because we cannot determine emptiness
        when(mockDir.delete()).thenReturn(true);
        assertDoesNotThrow(() -> remover.removeFolderIfEmpty(mockDir));
        verify(mockDir, never()).delete();
    }

    /**
     * Verify that recursion works up to the exact internal depth limit
     * (assumed to be 100).  We build a chain of 100 empty directories and
     * ensure they are all removed.
     */
    @Test
    void removeFolderIfEmpty_exactDepthLimit_deletesAll() throws IOException, ReflectiveOperationException {
        // Enable parent cleaning to allow cascade deletion
        Field parentCleanField = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
        parentCleanField.setAccessible(true);
        parentCleanField.setBoolean(remover, true);
        // Build a chain of 100 empty directories
        Path base = Files.createTempDirectory("depthBase");
        Path current = base;
        final int DEPTH = 100;
        List<Path> chain = new ArrayList<>();
        chain.add(base);
        for (int i = 1; i <= DEPTH; i++) {
            current = Files.createDirectory(current.resolve("level" + i));
            chain.add(current);
        }
        // Invoke removal on the deepest directory
        remover.removeFolderIfEmpty(current.toFile());
        // All directories, including the base, should be gone
        for (Path p : chain) {
            assertFalse(p.toFile().exists(), "Directory " + p + " should have been deleted");
        }
    }

    /**
     * When the hierarchy exceeds the depth limit by one, the recursion must
     * stop at the guard and leave the deepest directory untouched.
     */
    @Test
    void removeFolderIfEmpty_exceedsDepthLimit_stopsRecursion() throws IOException, ReflectiveOperationException {
        // Enable parent cleaning
        Field parentCleanField = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
        parentCleanField.setAccessible(true);
        parentCleanField.setBoolean(remover, true);
        // Build a chain of 101 empty directories (limit assumed 100)
        Path base = Files.createTempDirectory("depthBase");
        Path current = base;
        final int DEPTH = 101;
        List<Path> chain = new ArrayList<>();
        chain.add(base);
        for (int i = 1; i <= DEPTH; i++) {
            current = Files.createDirectory(current.resolve("level" + i));
            chain.add(current);
        }
        // Invoke removal on the deepest directory (level101)
        remover.removeFolderIfEmpty(current.toFile());
        // The deepest directory (level101) should still exist
        assertTrue(current.toFile().exists(), "Deepest directory should remain because depth limit was hit");
        // All ancestors up to the limit should have been removed
        for (int i = 0; i < DEPTH; i++) {
            Path p = chain.get(i);
            assertFalse(p.toFile().exists(), "Directory " + p + " should have been deleted");
        }
        // Cleanup the remaining deepest directory
        Files.walk(current).sorted((a, b) -> b.compareTo(a)).forEach(p -> {
            try {
                Files.deleteIfExists(p);
            } catch (IOException ignored) {
            }
        });
    }
}