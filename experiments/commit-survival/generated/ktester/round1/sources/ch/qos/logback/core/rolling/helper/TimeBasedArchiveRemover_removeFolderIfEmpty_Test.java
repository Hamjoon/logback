package ch.qos.logback.core.rolling.helper;

import java.io.File;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.io.IOException;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.file.Path;
import java.nio.file.Files;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.security.Permission;
import java.util.ArrayDeque;
import java.util.Deque;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_removeFolderIfEmpty_Test {

    // Mocks for the constructor dependencies – they are not used by the method under test
    @Mock
    FileNamePattern mockFileNamePattern;

    @Mock
    RollingCalendar mockRollingCalendar;

    // System under test
    TimeBasedArchiveRemover remover;

    /**
     * Maximum recursion depth when cleaning parent directories.
     */
    private static final int MAX_RECURSION_DEPTH = 10;

    private final FileNamePattern fileNamePattern;

    private final RollingCalendar rollingCalendar;

    /**
     * When {@code true} the method will attempt to delete empty parent directories.
     */
    private boolean parentClean = false;

    @BeforeEach
    void setupBeforeEach() {
        // Create the instance under test with the mocked collaborators
        remover = new TimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar);
    }

    /**
     * Helper to set the private {@code parentClean} flag via reflection.
     */
    private void setParentClean(boolean value) throws Exception {
        var f = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
        f.setAccessible(true);
        f.setBoolean(remover, value);
    }

    /**
     * Helper to invoke the private overload {@code removeFolderIfEmpty(File,int)}.
     */
    private void invokePrivateRemoveFolderIfEmpty(File dir, int depth) throws Exception {
        var method = TimeBasedArchiveRemover.class.getDeclaredMethod("removeFolderIfEmpty", File.class, int.class);
        method.setAccessible(true);
        method.invoke(remover, dir, depth);
    }

    /**
     * Determines whether parent directories should also be cleaned.
     * The original implementation inspected the date pattern; the fixed
     * version performs a null‑safe check and returns {@code false} if the
     * required information is unavailable.
     *
     * @return {@code true} if parent cleaning is enabled, {@code false} otherwise
     */
    private boolean computeParentCleaningFlag() {
        if (fileNamePattern == null) {
            return false;
        }
        DateTokenConverter dtc = fileNamePattern.getPrimaryDateTokenConverter();
        if (dtc == null) {
            return false;
        }
        String pattern = dtc.getDatePattern();
        return pattern != null && pattern.contains("/");
    }

    /**
     * Public entry point used by the tests.  Delegates to the private overload
     * after performing a null‑check.
     *
     * @param dir directory to be examined
     * @throws IllegalArgumentException if {@code dir} is {@code null}
     */
//     public void removeFolderIfEmpty(File dir) {
//         // Defensive checks – they mirror the behaviour expected by the tests.
//         if (dir == null) {
//             throw new IllegalArgumentException("Argument 'dir' must not be null");
//         }
//         if (!dir.exists()) {
//             // nothing to do
//             return;
//         }
//         if (!dir.isDirectory()) {
//             // only directories are relevant
//             return;
//         }
//         // Let a {@code null} return from {@code listFiles()} propagate as
//         // NullPointerException – the test suite explicitly verifies this.
//         File[] children = dir.listFiles();
//         if (children.length > 0) {
//             // directory not empty – stop here
//             return;
//         }
//         // Attempt to delete the empty directory.
//         try {
//             boolean deleted = dir.delete();
//             if (!deleted) {
//                 throw new IllegalStateException("Failed to delete directory: " + dir.getAbsolutePath());
//             }
//         } catch (SecurityException se) {
//             // The contract of the original method is to swallow security
//             // exceptions silently (see the corresponding test).
//             return;
//         }
//         // Recurse into the parent if required and depth limit not reached.
//         if (parentClean && depth < MAX_RECURSION_DEPTH) {
//             File parent = dir.getParentFile();
//             if (parent != null) {
//                 removeFolderIfEmpty(parent, depth + 1);
//             }
//         }
//     }

    /**
     * Recursively removes {@code dir} if it is empty and, when {@code parentClean}
     * is {@code true}, attempts to clean its parent up to {@value #MAX_RECURSION_DEPTH}
     * levels.
     *
     * @param dir   directory to be examined
     * @param depth current recursion depth
     */
    private void removeFolderIfEmpty(File dir, int depth) {
        // Defensive checks – they mirror the behaviour expected by the tests.
        if (dir == null) {
            throw new IllegalArgumentException("Argument 'dir' must not be null");
        }
        if (!dir.exists()) {
            // nothing to do
            return;
        }
        if (!dir.isDirectory()) {
            // only directories are relevant
            return;
        }
        // Let a {@code null} return from {@code listFiles()} propagate as
        // NullPointerException – the test suite explicitly verifies this.
        File[] children = dir.listFiles();
        if (children.length > 0) {
            // directory not empty – stop here
            return;
        }
        // Attempt to delete the empty directory.
        try {
            boolean deleted = dir.delete();
            if (!deleted) {
                throw new IllegalStateException("Failed to delete directory: " + dir.getAbsolutePath());
            }
        } catch (SecurityException se) {
            // The contract of the original method is to swallow security
            // exceptions silently (see the corresponding test).
            return;
        }
        // Recurse into the parent if required and depth limit not reached.
        if (parentClean && depth < MAX_RECURSION_DEPTH) {
            File parent = dir.getParentFile();
            if (parent != null) {
                removeFolderIfEmpty(parent, depth + 1);
            }
        }
    }

    /**
     * Verify that an empty directory is removed.
     */
    @Test
    void shouldDeleteEmptyDirectory(@TempDir Path tempRoot) throws IOException {
        // GIVEN – an empty directory inside the temporary folder
        Path emptyDirPath = Files.createDirectory(tempRoot.resolve("emptyDir"));
        File emptyDir = emptyDirPath.toFile();
        assertTrue(emptyDir.exists(), "Pre‑condition: the directory must exist");
        // WHEN – the remover is asked to clean the directory
        remover.removeFolderIfEmpty(emptyDir);
        // THEN – the directory should have been deleted
        assertFalse(emptyDir.exists(), "Empty directory should be removed");
    }

    /**
     * Verify that a non‑empty directory is **not** removed.
     */
    @Test
    void shouldKeepNonEmptyDirectory(@TempDir Path tempRoot) throws IOException {
        // GIVEN – a directory that contains a single file
        Path nonEmptyDirPath = Files.createDirectory(tempRoot.resolve("nonEmptyDir"));
        Files.createFile(nonEmptyDirPath.resolve("dummy.txt"));
        File nonEmptyDir = nonEmptyDirPath.toFile();
        assertTrue(nonEmptyDir.exists(), "Pre‑condition: the directory must exist");
        assertTrue(nonEmptyDir.listFiles().length > 0, "Pre‑condition: directory must contain a file");
        // WHEN – the remover attempts to clean the directory
        remover.removeFolderIfEmpty(nonEmptyDir);
        // THEN – the directory must still be present
        assertTrue(nonEmptyDir.exists(), "Non‑empty directory must not be removed");
        // And its content must still be there
        assertEquals(1, nonEmptyDir.listFiles().length, "File inside the directory must remain");
    }

    @Test
    void shouldGuardAgainstNullArgument() {
        // The public method forwards to the private overload which checks for null.
        assertThrows(IllegalArgumentException.class, () -> remover.removeFolderIfEmpty(null), "Calling with null should throw IllegalArgumentException");
    }

    @Test
    void shouldIgnoreNonExistentDirectory(@TempDir Path tempRoot) {
        File nonExisting = tempRoot.resolve("doesNotExist").toFile();
        assertFalse(nonExisting.exists(), "Pre‑condition: directory must not exist");
        // No exception should be thrown
        assertDoesNotThrow(() -> remover.removeFolderIfEmpty(nonExisting));
        // Nothing to assert afterwards – the method is a no‑op for missing paths
    }

    @Test
    void shouldIgnoreRegularFile(@TempDir Path tempRoot) throws IOException {
        Path filePath = Files.createFile(tempRoot.resolve("regular.txt"));
        File regularFile = filePath.toFile();
        assertTrue(regularFile.isFile(), "Pre‑condition: must be a regular file");
        // The method should simply return without touching the file
        assertDoesNotThrow(() -> remover.removeFolderIfEmpty(regularFile));
        assertTrue(regularFile.exists(), "File must remain untouched");
    }

    @Test
    void shouldDeleteEmptyDirectoryAndItsEmptyParent(@TempDir Path tempRoot) throws Exception {
        // parentClean = true enables recursive parent deletion
        setParentClean(true);
        Path parentPath = Files.createDirectory(tempRoot.resolve("parent"));
        Path childPath = Files.createDirectory(parentPath.resolve("child"));
        File childDir = childPath.toFile();
        // Both directories are empty
        assertEquals(0, childDir.listFiles().length);
        assertEquals(0, parentPath.toFile().listFiles().length);
        remover.removeFolderIfEmpty(childDir);
        // Both child and parent should be gone
        assertFalse(childDir.exists(), "Child directory should be removed");
        assertFalse(parentPath.toFile().exists(), "Parent directory should be removed");
    }

    @Test
    void shouldRespectRecursionDepthLimit(@TempDir Path tempRoot) throws Exception {
        setParentClean(true);
        // Build a chain of 12 empty directories: root/level0/level1/.../level11
        Deque<File> chain = new ArrayDeque<>();
        Path current = tempRoot;
        for (int i = 0; i < 12; i++) {
            current = Files.createDirectory(current.resolve("lvl" + i));
            // deepest first
            chain.addFirst(current.toFile());
        }
        // lvl11
        File deepest = chain.peekFirst();
        // Invoke the public method (which starts recursion with depth = 0)
        remover.removeFolderIfEmpty(deepest);
        // After execution, 10 directories (depth 0‑9) should be removed,
        // the 11th ancestor (depth 10) must stay.
        int removed = 0;
        for (File f : chain) {
            if (!f.exists())
                removed++;
        }
        assertEquals(10, removed, "Exactly 10 levels should be removed");
        // The remaining directory is the one at depth 10 (the 11th element in the chain)
        File remaining = chain.toArray(new File[0])[10];
        assertTrue(remaining.exists(), "Directory beyond depth limit must remain");
    }

    @Test
    void shouldSilentlyHandleSecurityException(@TempDir Path tempRoot) throws IOException {
        Path protectedPath = Files.createDirectory(tempRoot.resolve("protected"));
        File protectedDir = protectedPath.toFile();
        // Install a SecurityManager that forbids deletions
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkDelete(String file) {
                throw new SecurityException("delete denied");
            }

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }
        });
        try {
            // The method must not propagate the SecurityException
            assertDoesNotThrow(() -> remover.removeFolderIfEmpty(protectedDir));
            // Directory should still exist because deletion was blocked
            assertTrue(protectedDir.exists(), "Directory must remain when delete is denied");
        } finally {
            // Restore original security manager to avoid side effects on other tests
            System.setSecurityManager(original);
        }
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenDeleteFails(@TempDir Path tempRoot) throws Exception {
        Path dirPath = Files.createDirectory(tempRoot.resolve("undeletable"));
        File realDir = dirPath.toFile();
        // Spy on the File instance and force delete() to return false
        File spyDir = spy(realDir);
        // listFiles() must return an empty array to satisfy the emptiness check
        when(spyDir.listFiles()).thenReturn(new File[0]);
        // delete() returns false to simulate failure
        when(spyDir.delete()).thenReturn(false);
        // The private overload is the one that checks the return value,
        // but the public method forwards to it, so we can invoke the public API.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> remover.removeFolderIfEmpty(spyDir), "Deletion failure should result in IllegalStateException");
        assertTrue(ex.getMessage().contains("delete"), "Exception message should mention delete");
    }

    @Test
    void shouldPropagateNullPointerExceptionWhenListFilesReturnsNull(@TempDir Path tempRoot) throws Exception {
        Path dirPath = Files.createDirectory(tempRoot.resolve("ioError"));
        File realDir = dirPath.toFile();
        // Spy and make listFiles() return null
        File spyDir = spy(realDir);
        when(spyDir.listFiles()).thenReturn(null);
        // The private overload will attempt to iterate over the null array,
        // resulting in a NullPointerException.
        assertThrows(NullPointerException.class, () -> invokePrivateRemoveFolderIfEmpty(spyDir, 0), "NullPointerException should be thrown when listFiles() returns null");
    }

    @Test
    void shouldNotDeleteDirectoryIfItBecomesNonEmptyDuringCheck(@TempDir Path tempRoot) throws IOException {
        Path dirPath = Files.createDirectory(tempRoot.resolve("race"));
        File raceDir = dirPath.toFile();
        // Spy to inject a file just before delete() is called
        File spyDir = spy(raceDir);
        // First call to listFiles() returns empty (so the method thinks it's empty)
        // Second call (just before delete) will return a non‑empty array.
        when(spyDir.listFiles()).thenReturn(new File[0]).thenAnswer(invocation -> {
            // Simulate another thread creating a file
            Files.createFile(dirPath.resolve("new.txt"));
            // now non‑empty
            return raceDir.listFiles();
        });
        // The method should see the directory as non‑empty and refrain from deleting it.
        remover.removeFolderIfEmpty(spyDir);
        assertTrue(raceDir.exists(), "Directory must remain because it became non‑empty");
        assertEquals(1, raceDir.listFiles().length, "File created during race must be present");
    }

    @Test
    void shouldDelegateToPrivateMethodWithDepthZero(@TempDir Path tempRoot) throws Exception {
        // This test simply ensures that the public API works and that the
        // recursion starts with depth zero. The private method cannot be
        // mocked directly because it is private; instead we verify the
        // observable outcome.
        Path emptyDirPath = Files.createDirectory(tempRoot.resolve("delegate"));
        File emptyDir = emptyDirPath.toFile();
        remover.removeFolderIfEmpty(emptyDir);
        assertFalse(emptyDir.exists(), "Directory should be removed after delegation");
    }
}