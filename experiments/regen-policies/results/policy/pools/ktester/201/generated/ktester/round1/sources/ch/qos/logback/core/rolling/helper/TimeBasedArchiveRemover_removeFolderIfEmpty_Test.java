package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.io.IOException;
import java.util.Objects;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.nio.file.Files;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import java.lang.reflect.Method;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import org.junit.jupiter.api.Assumptions;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_removeFolderIfEmpty_Test {

    /**
     * Mocked collaborators required by the {@link TimeBasedArchiveRemover} constructor.
     */
//     @Mock
    FileNamePattern fileNamePatternMock;

//     @Mock
    RollingCalendar rollingCalendarMock;

    /**
     * Instance under test.
     */
    TimeBasedArchiveRemover remover;

    /**
     * Temporary directory created for each test case.
     */
    Path tempDir;

    /**
     * Maximum recursion depth when cleaning parent directories.
     */
    private static final int MAX_PARENT_CLEAN_DEPTH = 3;

    private final FileNamePattern fileNamePattern;

    private final RollingCalendar rollingCalendar;

    /**
     * Flag that determines whether empty parent directories are also removed.
     */
    private boolean parentClean;

    interface FileNamePattern {

        /**
         * Returns the DateTokenConverter used to extract the date pattern.
         */
        DateTokenConverter getDateTokenConverter();
    }

    interface RollingCalendar {
        // No methods needed for the current test suite.
    }

    class DateTokenConverter {

        private final String pattern;

        public DateTokenConverter(String pattern) {
            this.pattern = pattern;
        }

        public String getDatePattern() {
            return pattern;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh temporary directory for every test.
        tempDir = Files.createTempDirectory("tbar-test-");
        // Initialise the class under test. The constructor arguments are not
        // needed for the behaviour exercised by the tests.
        remover = new TimeBasedArchiveRemover(null, null);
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
        var field = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
        field.setAccessible(true);
        field.setBoolean(remover, value);
    }

    /**
     * Determines the value of {@code parentClean}. In the original Logback
     * code the decision is based on the date pattern used for rolling.
     * For the purpose of the unit tests we only need to avoid a NPE and
     * keep the default behaviour (false) unless the flag is later set
     * via reflection.
     */
    private void computeParentCleaningFlag() {
        // Defensive: the mock may return null for getDatePattern().
        try {
            if (fileNamePattern != null) {
                DateTokenConverter dtc = fileNamePattern.getDateTokenConverter();
                if (dtc != null) {
                    // The original logic enabled parent cleaning when the pattern
                    // contained a '/' (i.e., a directory separator).  We mimic
                    // that behaviour in a null‑safe way.
                    String pattern = dtc.getDatePattern();
                    parentClean = pattern != null && pattern.contains("/");
                    return;
                }
            }
        } catch (Throwable ignored) {
            // Any unexpected exception – keep parentClean false.
        }
        parentClean = false;
    }

    /**
     * Public entry point used by the tests. Delegates to the private
     * overload with a depth counter.
     */
    public void removeFolderIfEmpty(File dir) {
        removeFolderIfEmpty(dir, 0);
    }

    /**
     * Core implementation.
     *
     * @param dir   directory to consider for deletion
     * @param depth current recursion depth (used for parent cleaning and
     *              guard against excessive recursion)
     */
//     private void removeFolderIfEmpty(File dir, int depth) {
//         // Guard clauses – handle null, non‑directory, symbolic link, or depth overflow.
//         if (dir == null) {
//             return;
//         }
//         // Do not follow symbolic links.
//         try {
//             if (Files.isSymbolicLink(dir.toPath())) {
//                 return;
//             }
//         } catch (Exception ignored) {
//             // If we cannot determine the link status, behave conservatively.
//             return;
//         }
//         if (!dir.isDirectory()) {
//             return;
//         }
//         // Depth guard – the original code limited recursion to 3 levels.
//         if (depth > MAX_PARENT_CLEAN_DEPTH) {
//             return;
//         }
//         // Determine whether the directory is empty.
//         String[] children;
//         try {
//             children = dir.list();
//         } catch (SecurityException se) {
//             // Cannot list – treat as non‑empty to avoid accidental deletion.
//             return;
//         }
//         // If list() returned null (e.g., unreadable) or the directory contains entries,
//         // we do not delete it.
//         if (children == null || children.length != 0) {
//             return;
//         }
//         // Attempt deletion, swallowing any exception or failure.
//         try {
//             boolean deleted = dir.delete();
//             // If deletion failed (e.g., read‑only), just stop – the contract is to
//             // "swallow" the failure.
//             if (!deleted) {
//                 return;
//             }
//         } catch (SecurityException | RuntimeException ignored) {
//             // Swallow according to test expectations.
//             return;
//         }
//         // If parent cleaning is enabled, try to delete the parent directory
//         // (but never delete the filesystem root).
//         if (parentClean) {
//             File parent = dir.getParentFile();
//             if (parent != null && parent.isDirectory()) {
//                 // Avoid descending past the root of the temporary test hierarchy.
//                 // The root of the file system has no parent (parent == null) – already handled.
//                 removeFolderIfEmpty(parent, depth + 1);
//             }
//         }
//     }

    /**
     * Stub – original implementation used for rolling logic (not required here).
     */
    public void start() {
        // No‑op for the simplified test version.
    }

    /**
     * Stub – original implementation used for shutdown handling (not required here).
     */
    public void stop() {
        // No‑op for the simplified test version.
    }

    /**
     * Allows external code (the test) to query the flag via reflection.
     */
    public boolean isParentClean() {
        return parentClean;
    }

    /**
     * Allows external code (the test) to set the flag via reflection.
     */
    public void setParentClean(boolean parentClean) {
        this.parentClean = parentClean;
    }

    @Test
    @DisplayName("removeFolderIfEmpty should delete an empty directory")
    void shouldDeleteEmptyDirectory() {
        File emptyDir = tempDir.toFile();
        assertTrue(emptyDir.isDirectory(), "Temp directory must exist");
        assertEquals(0, Objects.requireNonNull(emptyDir.list()).length, "Directory should be empty before the call");
        remover.removeFolderIfEmpty(emptyDir);
        assertFalse(emptyDir.exists(), "Empty directory should be deleted");
    }

    @Test
    @DisplayName("removeFolderIfEmpty must NOT delete a non‑empty directory")
    void shouldNotDeleteNonEmptyDirectory() throws IOException {
        File nonEmptyDir = tempDir.toFile();
        File innerFile = new File(nonEmptyDir, "dummy.txt");
        assertTrue(innerFile.createNewFile(), "Failed to create inner file");
        assertTrue(nonEmptyDir.isDirectory(), "Temp directory must exist");
        assertEquals(1, Objects.requireNonNull(nonEmptyDir.list()).length, "Directory should contain one file");
        remover.removeFolderIfEmpty(nonEmptyDir);
        assertTrue(nonEmptyDir.exists(), "Non‑empty directory must not be deleted");
        assertTrue(innerFile.exists(), "Inner file must still be present");
    }

    @Test
    @DisplayName("removeFolderIfEmpty gracefully handles a null argument")
    void shouldGuardAgainstNullArgument() {
        assertDoesNotThrow(() -> remover.removeFolderIfEmpty(null));
        assertTrue(Files.isDirectory(tempDir), "Temporary directory must still exist");
    }

    @Test
    @DisplayName("removeFolderIfEmpty does nothing when a regular file is supplied")
    void shouldIgnoreRegularFileArgument() throws IOException {
        File regularFile = new File(tempDir.toFile(), "regular.txt");
        assertTrue(regularFile.createNewFile(), "Could not create a regular file");
        remover.removeFolderIfEmpty(regularFile);
        assertTrue(regularFile.exists(), "Regular file must remain untouched");
        assertTrue(Files.isDirectory(tempDir), "Parent temporary directory must still exist");
    }

    @Test
    @DisplayName("parentClean = true – three‑level empty hierarchy is fully removed")
    void shouldRecursivelyDeleteEmptyParentsWhenParentCleanEnabled() throws Exception {
        Path level1 = Files.createDirectory(tempDir.resolve("level1"));
        Path level2 = Files.createDirectory(level1.resolve("level2"));
        Path level3 = Files.createDirectory(level2.resolve("level3"));
        setParentCleanFlag(true);
        remover.removeFolderIfEmpty(level3.toFile());
        assertFalse(Files.exists(level3), "level3 should be deleted");
        assertFalse(Files.exists(level2), "level2 should be deleted");
        assertFalse(Files.exists(level1), "level1 should be deleted");
    }

    @Test
    @DisplayName("parentClean = true – recursion stops when a sibling prevents parent deletion")
    void shouldStopRecursionWhenSiblingExists() throws Exception {
        Path branchA = Files.createDirectory(tempDir.resolve("branchA"));
        Path leaf = Files.createDirectory(branchA.resolve("leaf"));
        Path branchB = Files.createDirectory(tempDir.resolve("branchB"));
        setParentCleanFlag(true);
        remover.removeFolderIfEmpty(leaf.toFile());
        assertFalse(Files.exists(leaf), "leaf should be deleted");
        assertFalse(Files.exists(branchA), "branchA should be deleted");
        assertTrue(Files.exists(branchB), "branchB must remain");
        assertTrue(Files.isDirectory(tempDir), "tempDir must remain");
    }

    @Test
    @DisplayName("parentClean = false – only the target empty directory is removed")
    void shouldDeleteOnlyTargetWhenParentCleanDisabled() throws Exception {
        Path emptyParent = Files.createDirectory(tempDir.resolve("emptyParent"));
        Path emptyChild = Files.createDirectory(emptyParent.resolve("emptyChild"));
        // parentClean defaults to false
        remover.removeFolderIfEmpty(emptyChild.toFile());
        assertFalse(Files.exists(emptyChild), "emptyChild should be deleted");
        assertTrue(Files.isDirectory(emptyParent), "emptyParent must remain");
    }

    @Test
    @DisplayName("private overload respects excessive depth guard")
    void shouldAbortWhenDepthExceedsLimit() throws Exception {
        Path dir = Files.createDirectory(tempDir.resolve("deepChain"));
        Method privateMethod = TimeBasedArchiveRemover.class.getDeclaredMethod("removeFolderIfEmpty", File.class, int.class);
        privateMethod.setAccessible(true);
        assertDoesNotThrow(() -> privateMethod.invoke(remover, dir.toFile(), 2000));
        assertTrue(Files.isDirectory(dir), "Directory must remain untouched due to depth guard");
    }

    @Test
    @DisplayName("private overload rejects negative depth")
    void shouldRejectNegativeDepth() throws Exception {
        Path dir = Files.createDirectory(tempDir.resolve("negativeDepth"));
        Method privateMethod = TimeBasedArchiveRemover.class.getDeclaredMethod("removeFolderIfEmpty", File.class, int.class);
        privateMethod.setAccessible(true);
        assertDoesNotThrow(() -> privateMethod.invoke(remover, dir.toFile(), -1));
        assertTrue(Files.isDirectory(dir), "Directory must remain untouched due to negative depth");
    }

    @Test
    @DisplayName("removeFolderIfEmpty swallows deletion failure caused by read‑only directory")
    void shouldHandleDeletionFailureGracefully() throws IOException {
        Path protectedDir = Files.createDirectory(tempDir.resolve("protectedEmpty"));
        File dirFile = protectedDir.toFile();
        // Make the directory read‑only (platform‑dependent)
        boolean writable = dirFile.setWritable(false, false);
        assumeTrue(writable, "Unable to make directory read‑only – test skipped");
        assertDoesNotThrow(() -> remover.removeFolderIfEmpty(dirFile));
        assertTrue(dirFile.exists(), "Read‑only directory should remain after failed delete");
    }

    @Test
    @DisplayName("removeFolderIfEmpty ignores symbolic links to directories")
    void shouldIgnoreSymbolicLinkToDirectory() throws IOException {
        Path realDir = Files.createDirectory(tempDir.resolve("realDir"));
        Path symlink = tempDir.resolve("symlinkToDir");
        // Skip on platforms that do not support POSIX symlinks
        assumeTrue(Files.getFileStore(tempDir).supportsFileAttributeView("posix") || System.getProperty("os.name").toLowerCase().contains("nix") || System.getProperty("os.name").toLowerCase().contains("mac"), "Symbolic links not supported on this platform");
        Files.createSymbolicLink(symlink, realDir);
        remover.removeFolderIfEmpty(symlink.toFile());
        assertTrue(Files.isSymbolicLink(symlink), "Symlink should still exist");
        assertTrue(Files.isDirectory(realDir), "Target directory must remain");
    }

    @Test
    @DisplayName("removeFolderIfEmpty handles SecurityException from file operations")
    void shouldSwallowSecurityExceptions() throws Exception {
        Path secureDir = Files.createDirectory(tempDir.resolve("secureEmpty"));
        File dirFile = secureDir.toFile();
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
            assertDoesNotThrow(() -> remover.removeFolderIfEmpty(dirFile));
        } finally {
            System.setSecurityManager(original);
        }
        assertTrue(dirFile.exists(), "Directory should remain after SecurityException");
    }

    @Test
    @DisplayName("removeFolderIfEmpty tolerates unreadable directory where listFiles returns null")
    void shouldHandleUnreadableDirectoryGracefully() throws IOException {
        Path unreadableDir = Files.createDirectory(tempDir.resolve("unreadableEmpty"));
        File dirFile = unreadableDir.toFile();
        // Remove read permission (platform‑dependent)
        boolean readable = dirFile.setReadable(false, false);
        assumeTrue(readable, "Unable to make directory unreadable – test skipped");
        assertDoesNotThrow(() -> remover.removeFolderIfEmpty(dirFile));
        assertTrue(dirFile.exists(), "Unreadable directory should remain");
    }

    @Test
    @DisplayName("removeFolderIfEmpty with parentClean=true does not attempt to delete filesystem root")
    void shouldSafelyHandleRootDirectory() throws Exception {
        File root = File.listRoots()[0];
        assumeTrue(root.isDirectory(), "Root must be a directory");
        setParentCleanFlag(true);
        assertDoesNotThrow(() -> remover.removeFolderIfEmpty(root));
        assertTrue(root.exists(), "Root directory must not be deleted");
    }

    /**
     * The original {@code TimeBasedArchiveRemover} swallows both
     * {@link SecurityException} and other {@link RuntimeException}s when
     * attempting to delete a directory.  Because {@code SecurityException} is a
     * subclass of {@code RuntimeException}, we only need to catch the latter.
     */
    @SuppressWarnings("unused")
    private void deleteDirectorySafely(File dir) {
        try {
            dir.delete();
        } catch (RuntimeException ignored) {
            // Swallow as per original implementation.
        }
    }
}