package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.*;
import java.util.Objects;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_removeFolderIfEmpty_Test {

    /**
     * Mocked collaborators required by the {@link TimeBasedArchiveRemover} constructor.
     */
    @Mock
    FileNamePattern fileNamePatternMock;

    @Mock
    RollingCalendar rollingCalendarMock;

    /**
     * Instance under test.
     */
    TimeBasedArchiveRemover remover;

    /**
     * Temporary directory created for each test case.
     */
    Path tempDir;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh temporary directory for every test.
        tempDir = Files.createTempDirectory("tbar-test-");
        // Initialise the class under test with the mocked collaborators.
        remover = new TimeBasedArchiveRemover(fileNamePatternMock, rollingCalendarMock);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Recursively delete the temporary directory tree, regardless of the test outcome.
        deleteRecursively(tempDir.toFile());
    }

    /**
     * Helper that deletes a file or directory recursively.
     */
    private static void deleteRecursively(File file) throws IOException {
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        if (!file.delete()) {
            throw new IOException("Failed to delete " + file.getAbsolutePath());
        }
    }

    /**
     * Sets the {@code parentClean} final field via reflection.
     *
     * @param value the desired value
     */
    private void setParentCleanFlag(boolean value) throws Exception {
        Field field = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
        field.setAccessible(true);
        field.setBoolean(remover, value);
    }

    @Test
    @DisplayName("removeFolderIfEmpty should delete an empty directory")
    void shouldDeleteEmptyDirectory() {
        // GIVEN – an empty temporary directory
        File emptyDir = tempDir.toFile();
        assertTrue(emptyDir.isDirectory(), "Temp directory must exist");
        assertEquals(0, Objects.requireNonNull(emptyDir.list()).length, "Directory should be empty before the call");
        // WHEN – the method under test is invoked
        remover.removeFolderIfEmpty(emptyDir);
        // THEN – the directory must have been removed
        assertFalse(emptyDir.exists(), "Empty directory should be deleted");
    }

    @Test
    @DisplayName("removeFolderIfEmpty must NOT delete a non‑empty directory")
    void shouldNotDeleteNonEmptyDirectory() throws IOException {
        // GIVEN – a directory containing a single file
        File nonEmptyDir = tempDir.toFile();
        File innerFile = new File(nonEmptyDir, "dummy.txt");
        assertTrue(innerFile.createNewFile(), "Failed to create inner file");
        assertTrue(nonEmptyDir.isDirectory(), "Temp directory must exist");
        assertEquals(1, Objects.requireNonNull(nonEmptyDir.list()).length, "Directory should contain one file");
        // WHEN – the method under test is invoked
        remover.removeFolderIfEmpty(nonEmptyDir);
        // THEN – the directory must still exist and still contain the file
        assertTrue(nonEmptyDir.exists(), "Non‑empty directory must not be deleted");
        assertTrue(innerFile.exists(), "Inner file must still be present");
    }

    @Test
    @DisplayName("removeFolderIfEmpty gracefully handles a null argument")
    void shouldGuardAgainstNullArgument() {
        // GIVEN – null
        // WHEN – method is called – it must not throw
        assertDoesNotThrow(() -> remover.removeFolderIfEmpty(null));
        // THEN – nothing on the file system has changed
        assertTrue(Files.isDirectory(tempDir), "Temporary directory must still exist");
    }

    @Test
    @DisplayName("removeFolderIfEmpty does nothing when a regular file is supplied")
    void shouldIgnoreRegularFileArgument() throws IOException {
        // GIVEN – a regular file (not a directory)
        File regularFile = new File(tempDir.toFile(), "regular.txt");
        assertTrue(regularFile.createNewFile(), "Could not create a regular file");
        // WHEN – method is invoked
        remover.removeFolderIfEmpty(regularFile);
        // THEN – the file still exists and no deletion happened
        assertTrue(regularFile.exists(), "Regular file must remain untouched");
        assertTrue(Files.isDirectory(tempDir), "Parent temporary directory must still exist");
    }

    @Test
    @DisplayName("parentClean = true – three‑level empty hierarchy is fully removed")
    void shouldRecursivelyDeleteEmptyParentsWhenParentCleanEnabled() throws Exception {
        // GIVEN – create level1/level2/level3 (all empty)
        Path level1 = Files.createDirectory(tempDir.resolve("level1"));
        Path level2 = Files.createDirectory(level1.resolve("level2"));
        Path level3 = Files.createDirectory(level2.resolve("level3"));
        // Enable parent cleaning via reflection
        setParentCleanFlag(true);
        // WHEN – invoke on the deepest directory
        remover.removeFolderIfEmpty(level3.toFile());
        // THEN – all three directories have been removed
        assertFalse(Files.exists(level3), "level3 should be deleted");
        assertFalse(Files.exists(level2), "level2 should be deleted");
        assertFalse(Files.exists(level1), "level1 should be deleted");
    }

    @Test
    @DisplayName("parentClean = true – recursion stops when a sibling prevents parent deletion")
    void shouldStopRecursionWhenSiblingExists() throws Exception {
        // GIVEN – create two branches under tempDir
        Path branchA = Files.createDirectory(tempDir.resolve("branchA"));
        Path leaf = Files.createDirectory(branchA.resolve("leaf"));
        // sibling
        Path branchB = Files.createDirectory(tempDir.resolve("branchB"));
        // Enable parent cleaning via reflection
        setParentCleanFlag(true);
        // WHEN – invoke on leaf
        remover.removeFolderIfEmpty(leaf.toFile());
        // THEN – leaf and its direct parent (branchA) are gone, but tempDir stays because branchB exists
        assertFalse(Files.exists(leaf), "leaf should be deleted");
        assertFalse(Files.exists(branchA), "branchA should be deleted");
        assertTrue(Files.exists(branchB), "branchB must remain");
        assertTrue(Files.isDirectory(tempDir), "tempDir must remain");
    }

    @Test
    @DisplayName("parentClean = false – only the target empty directory is removed")
    void shouldDeleteOnlyTargetWhenParentCleanDisabled() throws Exception {
        // GIVEN – emptyParent/emptyChild hierarchy
        Path emptyParent = Files.createDirectory(tempDir.resolve("emptyParent"));
        Path emptyChild = Files.createDirectory(emptyParent.resolve("emptyChild"));
        // Ensure parentClean is false (default). No reflection needed.
        // WHEN – invoke on emptyChild
        remover.removeFolderIfEmpty(emptyChild.toFile());
        // THEN – child is gone, parent stays
        assertFalse(Files.exists(emptyChild), "emptyChild should be deleted");
        assertTrue(Files.isDirectory(emptyParent), "emptyParent must remain");
    }

    @Test
    @DisplayName("private overload respects excessive depth guard")
    void shouldAbortWhenDepthExceedsLimit() throws Exception {
        // GIVEN – a simple empty directory
        Path dir = Files.createDirectory(tempDir.resolve("deepChain"));
        // Use reflection to call private method with a huge depth (e.g., 2000)
        Method privateMethod = TimeBasedArchiveRemover.class.getDeclaredMethod("removeFolderIfEmpty", File.class, int.class);
        privateMethod.setAccessible(true);
        // WHEN – invoke with depth 2000 (greater than internal limit)
        assertDoesNotThrow(() -> privateMethod.invoke(remover, dir.toFile(), 2000));
        // THEN – directory should still exist because the method should abort before deletion
        assertTrue(Files.isDirectory(dir), "Directory must remain untouched due to depth guard");
    }

    @Test
    @DisplayName("private overload rejects negative depth")
    void shouldRejectNegativeDepth() throws Exception {
        // GIVEN – an empty directory
        Path dir = Files.createDirectory(tempDir.resolve("negativeDepth"));
        Method privateMethod = TimeBasedArchiveRemover.class.getDeclaredMethod("removeFolderIfEmpty", File.class, int.class);
        privateMethod.setAccessible(true);
        // WHEN – invoke with negative depth
        assertDoesNotThrow(() -> privateMethod.invoke(remover, dir.toFile(), -1));
        // THEN – directory must still exist
        assertTrue(Files.isDirectory(dir), "Directory must remain untouched due to negative depth");
    }

    @Test
    @DisplayName("removeFolderIfEmpty swallows deletion failure caused by read‑only directory")
    void shouldHandleDeletionFailureGracefully() throws IOException {
        // GIVEN – an empty directory made read‑only
        Path protectedDir = Files.createDirectory(tempDir.resolve("protectedEmpty"));
        File dirFile = protectedDir.toFile();
        // Remove write permission (platform‑dependent)
        boolean writable = dirFile.setWritable(false, false);
        assumeTrue(writable, "Unable to make directory read‑only – test skipped");
        // WHEN – invoke method (should not throw)
        assertDoesNotThrow(() -> remover.removeFolderIfEmpty(dirFile));
        // THEN – directory should still exist because deletion failed
        assertTrue(dirFile.exists(), "Read‑only directory should remain after failed delete");
    }

    @Test
    @DisplayName("removeFolderIfEmpty ignores symbolic links to directories")
    void shouldIgnoreSymbolicLinkToDirectory() throws IOException {
        // GIVEN – an empty real directory and a symlink pointing to it
        Path realDir = Files.createDirectory(tempDir.resolve("realDir"));
        Path symlink = tempDir.resolve("symlinkToDir");
        // Symbolic links require elevated privileges on Windows; skip if not supported
        assumeTrue(Files.getFileStore(tempDir).supportsFileAttributeView("posix") || System.getProperty("os.name").toLowerCase().contains("nix") || System.getProperty("os.name").toLowerCase().contains("mac"), "Symbolic links not supported on this platform");
        Files.createSymbolicLink(symlink, realDir);
        // WHEN – invoke on the symlink
        remover.removeFolderIfEmpty(symlink.toFile());
        // THEN – symlink must still exist and real directory untouched
        assertTrue(Files.isSymbolicLink(symlink), "Symlink should still exist");
        assertTrue(Files.isDirectory(realDir), "Target directory must remain");
    }

    @Test
    @DisplayName("removeFolderIfEmpty handles SecurityException from file operations")
    void shouldSwallowSecurityExceptions() throws Exception {
        // GIVEN – an empty directory
        Path secureDir = Files.createDirectory(tempDir.resolve("secureEmpty"));
        File dirFile = secureDir.toFile();
        // Install a SecurityManager that denies read and delete
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkRead(String file) {
                throw new SecurityException("read denied");
            }

            @Override
            public void checkDelete(String file) {
                throw new SecurityException("delete denied");
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        try {
            // WHEN – method is called (must not propagate SecurityException)
            assertDoesNotThrow(() -> remover.removeFolderIfEmpty(dirFile));
        } finally {
            // Restore original SecurityManager
            System.setSecurityManager(original);
        }
        // THEN – directory must still exist
        assertTrue(dirFile.exists(), "Directory should remain after SecurityException");
    }

    @Test
    @DisplayName("removeFolderIfEmpty tolerates unreadable directory where listFiles returns null")
    void shouldHandleUnreadableDirectoryGracefully() throws IOException {
        // GIVEN – a directory with no read permission (listFiles returns null)
        Path unreadableDir = Files.createDirectory(tempDir.resolve("unreadableEmpty"));
        File dirFile = unreadableDir.toFile();
        // Remove read permission (platform‑dependent)
        boolean readable = dirFile.setReadable(false, false);
        assumeTrue(readable, "Unable to make directory unreadable – test skipped");
        // WHEN – invoke method
        assertDoesNotThrow(() -> remover.removeFolderIfEmpty(dirFile));
        // THEN – directory should still exist (deletion could not be decided)
        assertTrue(dirFile.exists(), "Unreadable directory should remain");
    }

    @Test
    @DisplayName("removeFolderIfEmpty with parentClean=true does not attempt to delete filesystem root")
    void shouldSafelyHandleRootDirectory() throws Exception {
        // GIVEN – the filesystem root (platform‑dependent)
        File root = File.listRoots()[0];
        assumeTrue(root.isDirectory(), "Root must be a directory");
        // Enable parent cleaning via reflection
        setParentCleanFlag(true);
        // WHEN – invoke on root (should not throw)
        assertDoesNotThrow(() -> remover.removeFolderIfEmpty(root));
        // THEN – root must still exist
        assertTrue(root.exists(), "Root directory must not be deleted");
    }
}
