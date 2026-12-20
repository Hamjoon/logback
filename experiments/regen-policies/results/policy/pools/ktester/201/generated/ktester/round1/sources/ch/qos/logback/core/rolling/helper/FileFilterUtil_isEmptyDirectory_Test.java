package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.EnumSet;
import java.util.Set;
import java.nio.file.attribute.PosixFilePermission;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_isEmptyDirectory_Test {

    /**
     * Temporary directory created for each test.
     */
    private File tempDir;

    /**
     * Simple SecurityManager that throws {@link SecurityException} when a read
     * check is performed on the given {@code deniedPath}.
     */
    private static class TestSecurityManager extends SecurityManager {

        private final String deniedPath;

        TestSecurityManager(String deniedPath) {
            this.deniedPath = deniedPath;
        }

        @Override
        public void checkRead(String file) {
            if (file != null && file.startsWith(deniedPath)) {
                throw new SecurityException("access denied to " + file);
            }
            // delegate to the default implementation for everything else
        }

        @Override
        public void checkPermission(java.security.Permission perm) {
            // allow everything else
        }
    }

    /**
     * Creates a fresh temporary directory before each test.
     */
    @BeforeEach
    void setupBeforeEach() throws IOException {
        Path tempPath = Files.createTempDirectory("ffu_test_");
        tempDir = tempPath.toFile();
    }

    /**
     * Deletes the temporary directory (and everything under it) after each test.
     */
    @AfterEach
    void teardownAfterEach() throws IOException {
        if (tempDir != null && tempDir.exists()) {
            deleteRecursively(tempDir.toPath());
        }
        // Reset any custom SecurityManager that a test may have installed
        if (System.getSecurityManager() instanceof TestSecurityManager) {
            System.setSecurityManager(null);
        }
    }

    /**
     * Helper that deletes a directory tree.
     */
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
    }

    static Stream<Arguments> emptyDirectoryProvider() throws IOException {
        // create a sub‑directory named "empty" under the temp root
        Path root = Files.createTempDirectory("ffu_empty_");
        Path empty = Files.createDirectory(root.resolve("empty"));
        return Stream.of(Arguments.of(empty.toFile()));
    }

    static Stream<Arguments> directoryWithFileProvider() throws IOException {
        Path root = Files.createTempDirectory("ffu_file_");
        Path withFile = Files.createDirectory(root.resolve("withFile"));
        Files.createFile(withFile.resolve("a.txt"));
        return Stream.of(Arguments.of(withFile.toFile()));
    }

    static Stream<Arguments> directoryWithSubdirProvider() throws IOException {
        Path root = Files.createTempDirectory("ffu_subdir_");
        Path withSub = Files.createDirectory(root.resolve("withSubdir"));
        Files.createDirectory(withSub.resolve("inner"));
        return Stream.of(Arguments.of(withSub.toFile()));
    }

    static Stream<Arguments> unreadableDirectoryProvider() throws IOException {
        Path root = Files.createTempDirectory("ffu_unreadable_");
        Path unreadable = Files.createDirectory(root.resolve("unreadable"));
        // Try POSIX permission removal first (works on Unix‑like systems)
        try {
            Set<PosixFilePermission> noPerms = EnumSet.noneOf(PosixFilePermission.class);
            Files.setPosixFilePermissions(unreadable, noPerms);
        } catch (UnsupportedOperationException | IOException ignored) {
            // Fallback for non‑POSIX (e.g., Windows) – make the directory unreadable
            File dirFile = unreadable.toFile();
            // Remove read and execute permissions for the owner and for everyone
            dirFile.setReadable(false, false);
            dirFile.setExecutable(false, false);
            // Also remove write permission to be thorough
            dirFile.setWritable(false, false);
        }
        return Stream.of(Arguments.of(unreadable.toFile()));
    }

    static Stream<Arguments> nonDirectoryFileProvider() throws IOException {
        Path root = Files.createTempDirectory("ffu_notdir_");
        Path regular = Files.createFile(root.resolve("regularFile.txt"));
        return Stream.of(Arguments.of(regular.toFile()));
    }

    @Test
    void shouldReturnTrueWhenDirectoryIsEmpty() {
        // given: an empty temporary directory (created in @BeforeEach)
        assertTrue(tempDir.isDirectory());
        // when
        boolean result = FileFilterUtil.isEmptyDirectory(tempDir);
        // then
        assertTrue(result, "An empty directory must be reported as empty");
    }

    @Test
    void shouldReturnFalseWhenDirectoryContainsAFile() throws IOException {
        // given: a file inside the temporary directory
        Path filePath = Files.createFile(tempDir.toPath().resolve("someFile.txt"));
        assertTrue(filePath.toFile().isFile());
        // when
        boolean result = FileFilterUtil.isEmptyDirectory(tempDir);
        // then
        assertFalse(result, "A directory containing a file must not be reported as empty");
    }

    @Test
    void shouldReturnFalseWhenDirectoryContainsASubdirectory() throws IOException {
        // given: a sub‑directory inside the temporary directory
        Path subDir = Files.createDirectory(tempDir.toPath().resolve("sub"));
        assertTrue(subDir.toFile().isDirectory());
        // when
        boolean result = FileFilterUtil.isEmptyDirectory(tempDir);
        // then
        assertFalse(result, "A directory containing a sub‑directory must not be reported as empty");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenFileIsNotADirectory() throws IOException {
        // given: a regular file (not a directory)
        Path regularFile = Files.createFile(tempDir.toPath().resolve("regular.txt"));
        File file = regularFile.toFile();
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> FileFilterUtil.isEmptyDirectory(file));
        assertTrue(ex.getMessage().contains(file.toString()), "Exception message should contain the offending path");
    }

    /**
     * Group: emptyDirectoryReturnsTrue
     */
    @ParameterizedTest(name = "{index} => dir={0}")
    @MethodSource("emptyDirectoryProvider")
    void emptyDirectoryReturnsTrue(File dir) {
        // dir is guaranteed to be an existing empty directory
        assertTrue(dir.isDirectory(), "Pre‑condition: dir must be a directory");
        assertEquals(0, dir.list().length, "Pre‑condition: directory must be empty");
        boolean result = FileFilterUtil.isEmptyDirectory(dir);
        assertTrue(result, "Empty directory should be reported as empty");
    }

    /**
     * Group: directoryWithFileReturnsFalse
     */
    @ParameterizedTest(name = "{index} => dir={0}")
    @MethodSource("directoryWithFileProvider")
    void directoryWithFileReturnsFalse(File dir) {
        // dir contains at least one regular file
        assertTrue(dir.isDirectory());
        assertTrue(dir.list().length > 0, "Pre‑condition: directory must contain a file");
        boolean result = FileFilterUtil.isEmptyDirectory(dir);
        assertFalse(result, "Directory with a file must be reported as non‑empty");
    }

    /**
     * Group: directoryWithSubdirectoryReturnsFalse
     */
    @ParameterizedTest(name = "{index} => dir={0}")
    @MethodSource("directoryWithSubdirProvider")
    void directoryWithSubdirectoryReturnsFalse(File dir) {
        // dir contains a sub‑directory (no regular files)
        assertTrue(dir.isDirectory());
        assertTrue(dir.list().length > 0, "Pre‑condition: directory must contain a sub‑directory");
        boolean result = FileFilterUtil.isEmptyDirectory(dir);
        assertFalse(result, "Directory with a sub‑directory must be reported as non‑empty");
    }

    /**
     * Group: unreadableDirectoryTreatsNullListAsEmpty
     */
    @ParameterizedTest(name = "{index} => dir={0}")
    @MethodSource("unreadableDirectoryProvider")
    void unreadableDirectoryTreatsNullListAsEmpty(File dir) {
        // The directory is not readable; list() should return null.
        assertTrue(dir.isDirectory());
        assertNull(dir.list(), "Unreadable directory should return null from list()");
        boolean result = FileFilterUtil.isEmptyDirectory(dir);
        assertTrue(result, "Method should treat null list as empty and return true");
    }

    /**
     * Group: nonDirectoryFileThrowsIllegalArgumentException
     */
    @ParameterizedTest(name = "{index} => file={0}")
    @MethodSource("nonDirectoryFileProvider")
    void nonDirectoryFileThrowsIllegalArgumentException(File file) {
        assertTrue(file.isFile(), "Pre‑condition: argument must be a regular file");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> FileFilterUtil.isEmptyDirectory(file));
        assertTrue(ex.getMessage().contains(file.toString()), "Exception message must contain the offending path");
    }

    /**
     * Group: nonExistingPathThrowsIllegalArgumentException
     */
    @Test
    void nonExistingPathThrowsIllegalArgumentException() {
        // Build a File object that points to a non‑existent location under tempDir
        File nonExisting = new File(tempDir, "doesNotExist");
        assertFalse(nonExisting.exists(), "Pre‑condition: path must not exist");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> FileFilterUtil.isEmptyDirectory(nonExisting));
        assertTrue(ex.getMessage().contains(nonExisting.toString()), "Exception message should contain the non‑existent path");
    }

    /**
     * Group: nullArgumentThrowsNullPointerException
     */
    @Test
    void nullArgumentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> FileFilterUtil.isEmptyDirectory(null), "Calling with null must throw NullPointerException");
    }

    /**
     * Group: unreadableDirectoryThrowsSecurityException
     */
    @Test
    void unreadableDirectoryThrowsSecurityException() throws IOException {
        // Create a directory that will be protected by a custom SecurityManager
        Path root = Files.createTempDirectory("ffu_sec_");
        Path secured = Files.createDirectory(root.resolve("unreadableSec"));
        File securedDir = secured.toFile();
        // Install a SecurityManager that denies read access to this specific path.
        // Some JDK versions (e.g., JDK 17+) may have the SecurityManager disabled
        // and throw UnsupportedOperationException. In that case we simply skip the test.
        try {
            System.setSecurityManager(new TestSecurityManager(securedDir.getAbsolutePath()));
        } catch (UnsupportedOperationException uoe) {
            Assumptions.assumeTrue(false, "SecurityManager not supported in this JDK; skipping test.");
            return;
        }
        // The call should propagate the SecurityException thrown by either isDirectory()
        // or list()
        SecurityException se = assertThrows(SecurityException.class, () -> FileFilterUtil.isEmptyDirectory(securedDir), "SecurityException must be propagated");
        assertTrue(se.getMessage().contains("access denied"), "SecurityException message should indicate denied access");
    }
}
