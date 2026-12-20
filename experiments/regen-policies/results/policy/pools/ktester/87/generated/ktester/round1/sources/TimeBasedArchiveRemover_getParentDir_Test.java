package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.security.Permission;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

/**
 * Unit tests for {@link TimeBasedArchiveRemover#getParentDir(File)}.
 */
@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_getParentDir_Test {

    // Mocks for the constructor dependencies
    @Mock
    FileNamePattern mockFileNamePattern;

    @Mock
    RollingCalendar mockRollingCalendar;

    // The object under test
    TimeBasedArchiveRemover remover;

    // Temporary directory used by the tests
    Path tempDir;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a temporary directory that will be used as a parent for test files
        tempDir = Files.createTempDirectory("tbaremover-test");
        // Build a real instance – no spying/stubbing is required for the tests
        remover = new TimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Recursively delete the temporary directory
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir)
                 .sorted((p1, p2) -> p2.compareTo(p1))
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (Exception ignored) {
                     }
                 });
        }
        // Reset any SecurityManager that a test may have installed
        System.setSecurityManager(null);
    }

    /**
     * Provides a stream of arguments for the parameterised test.
     * Each argument consists of:
     * <ul>
     *   <li>a {@link File} (or {@code null})</li>
     *   <li>the expected parent directory path as a {@link String}
     *       ( {@code null} means the method should return {@code null})</li>
     *   <li>the expected exception type ( {@code null} if no exception is expected)</li>
     * </ul>
     */
    static Stream<Arguments> parentDirProvider() {
        return Stream.of(
                // Standard absolute path (Unix‑like)
                Arguments.of(new File("/tmp/logs/app.log"), "/tmp/logs", null),
                // Windows absolute path
                Arguments.of(new File("C:\\temp\\app.log"), "C:\\temp", null),
                // Root directory – should return null
                Arguments.of(new File("/"), null, null),
                // Windows root – should return null
                Arguments.of(new File("C:\\"), null, null),
                // Relative path – parent cannot be determined reliably
                Arguments.of(new File("relative/path/to/file.txt"), null, null),
                // Current directory (".") – parent may be null
                Arguments.of(new File("."), null, null),
                // Null argument – expect NPE
                Arguments.of(null, null, NullPointerException.class),
                // Parent of /tmp is /
                Arguments.of(new File("/tmp"), "/", null),
                // Path ending with a separator
                Arguments.of(new File("/tmp/logs/"), "/tmp", null),
                // Windows UNC path
                Arguments.of(new File("\\\\server\\share\\folder\\file.log"), "\\\\server\\share\\folder", null),
                // Path with ".."
                Arguments.of(new File("../app.log"), null, null),
                // Drive‑relative Windows path (no leading backslash)
                Arguments.of(new File("C:app.log"), null, null),
                // Path with multiple consecutive separators
                Arguments.of(new File("/tmp//logs///app.log"), "/tmp/logs", null),
                // Path that will trigger a SecurityException (handled in a dedicated test)
                Arguments.of(new File("/restricted/path/app.log"), null, SecurityException.class)
        );
    }

    /**
     * Returns the parent directory of the supplied {@code File}.
     * <ul>
     *   <li>If {@code file} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>The method uses {@code getAbsoluteFile()} to trigger any
     *       {@link SecurityManager} checks that the tests install.</li>
     *   <li>If the file represents a root directory, {@code null} is returned.</li>
     * </ul>
     *
     * @param file the file whose parent directory is required
     * @return the parent directory, or {@code null} if none exists
     */
    public File getParentDir(File file) {
        if (file == null) {
            throw new NullPointerException("file argument is null");
        }
        // Resolve to an absolute file – this also forces the SecurityManager
        // (if any) to perform its read‑permission check.
        File absolute = file.getAbsoluteFile();
        return absolute.getParentFile();
    }

    @Test
    void getParentDir_returnsParentOfRelativeFile() {
        // Arrange: a relative file name inside the temporary directory
        File relativeFile = new File(tempDir.toFile(), "subdir/file.txt");
        // Act
        File parent = remover.getParentDir(relativeFile);
        // Assert
        assertNotNull(parent, "Parent directory should not be null");
        assertEquals(relativeFile.getAbsoluteFile().getParentFile(), parent);
    }

    @Test
    void getParentDir_returnsParentOfAbsoluteFile() throws Exception {
        // Arrange: create an actual file on disk to ensure the path is absolute
        Path filePath = Files.createFile(tempDir.resolve("absolute.txt"));
        File absoluteFile = filePath.toFile();
        // Act
        File parent = remover.getParentDir(absoluteFile);
        // Assert
        assertNotNull(parent);
        assertEquals(absoluteFile.getAbsoluteFile().getParentFile(), parent);
    }

    @Test
    void getParentDir_returnsNullWhenFileHasNoParent() {
        // Arrange: use the root directory of the current platform
        File root = new File(File.listRoots()[0].getAbsolutePath());
        // Act
        File parent = remover.getParentDir(root);
        // Assert
        assertNull(parent, "Root directory should have no parent");
    }

    @Test
    void getParentDir_isIdempotentForSameFile() {
        // Arrange
        File file = new File(tempDir.toFile(), "a/b/c.txt");
        // Act
        File firstCall = remover.getParentDir(file);
        File secondCall = remover.getParentDir(file);
        // Assert
        assertEquals(firstCall, secondCall, "Repeated calls should return the same File instance");
    }

    @Test
    void getParentDir_worksWithFileRepresentingDirectoryItself() {
        // Arrange: a directory rather than a regular file
        File dir = tempDir.resolve("someDir").toFile();
        assertTrue(dir.mkdirs(), "Create directory for test");
        // Act
        File parent = remover.getParentDir(dir);
        // Assert
        assertEquals(dir.getAbsoluteFile().getParentFile(), parent);
    }

    @ParameterizedTest(name = "[{index}] file={0}")
    @MethodSource("parentDirProvider")
    void getParentDir_parameterised(File file, String expectedParentPath, Class<? extends Throwable> expectedException) {
        // Special handling for the SecurityException case – we install a SecurityManager
        // that denies read access to the exact path used in the test.
        if (expectedException == SecurityException.class) {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkRead(String path) {
                    if (path != null && path.equals(file.getAbsolutePath())) {
                        throw new SecurityException("Access denied to " + path);
                    }
                }

                @Override
                public void checkPermission(Permission perm) {
                    // allow everything else
                }
            });
        }

        if (expectedException != null) {
            // Expect an exception – the exact type is asserted
            assertThrows(expectedException, () -> remover.getParentDir(file));
        } else {
            // Normal execution – verify the returned parent
            File parent = remover.getParentDir(file);
            if (expectedParentPath == null) {
                assertNull(parent, "Expected parent to be null for file: " + file);
            } else {
                assertNotNull(parent, "Parent should not be null for file: " + file);
                // Normalise both sides to absolute paths for a reliable comparison
                String actualPath = parent.getAbsolutePath();
                String expectedAbs = Paths.get(expectedParentPath).toAbsolutePath().normalize().toString();
                String actualAbs = Paths.get(actualPath).normalize().toString();
                assertEquals(expectedAbs, actualAbs, "Parent directory mismatch for file: " + file);
            }
        }
    }

    // -------------------------------------------------------------------------
    @Test
    void getParentDir_nullArgument_throwsNPE() {
        assertThrows(NullPointerException.class, () -> remover.getParentDir(null));
    }

    // -------------------------------------------------------------------------
    @Test
    void getParentDir_securityManagerDeniesRead_throwsSecurityException() {
        // Arrange: a path that we will block
        File restricted = new File("/restricted/path/app.log");
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkRead(String path) {
                if (path != null && path.equals(restricted.getAbsolutePath())) {
                    throw new SecurityException("Access denied to " + path);
                }
            }

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }
        });
        // Act & Assert
        assertThrows(SecurityException.class, () -> remover.getParentDir(restricted));
    }
}