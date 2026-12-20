package ch.qos.logback.core.property;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.File;
import java.nio.file.*;
import java.security.Permission;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileExistsPropertyDefiner_getPropertyValue_Test {

    /**
     * Instance under test – we spy on it to verify that {@code addError} is invoked.
     */
    private FileExistsPropertyDefiner definer;

    /**
     * Temporary file used for the “file exists” scenario.
     */
    private Path existingFile;

    /**
     * Temporary file or directory used by the tests.
     */
    private Path tempPath;

    /* --------------------------------------------------------------
     *  Helper class for parameterized arguments
     * -------------------------------------------------------------- */
    private static final class ArgumentsHolder {

        final String path;

        final String expected;

        final String description;

        ArgumentsHolder(String path, String expected, String description) {
            this.path = path;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for each test so that interactions are isolated.
        definer = Mockito.spy(new FileExistsPropertyDefiner());
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up any temporary file/directory created.
        if (tempPath != null && Files.exists(tempPath)) {
            if (Files.isDirectory(tempPath)) {
                Files.delete(tempPath);
            } else {
                Files.delete(tempPath);
            }
        }
        tempPath = null;
        // Reset any custom SecurityManager that a test may have installed.
        System.setSecurityManager(null);
    }

    /**
     * Data provider for directory existence and space‑handling scenarios.
     */
    private static Stream<ArgumentsHolder> pathHandlingProvider() throws IOException {
        // Temporary directory (exists)
        Path dir = Files.createTempDirectory("logback-dir-");
        // Temporary file (exists)
        Path file = Files.createTempFile("logback-file-", ".tmp");
        return Stream.of(// Existing directory should yield "true"
        new ArgumentsHolder(dir.toAbsolutePath().toString(), "true", "Existing directory should be reported as true"), // Leading spaces – file exists but path is invalid → false
        new ArgumentsHolder("   " + file.toAbsolutePath(), "false", "Leading spaces cause lookup failure, expecting false"), // Trailing spaces
        new ArgumentsHolder(file.toAbsolutePath() + "   ", "false", "Trailing spaces cause lookup failure, expecting false"), // Spaces on both sides
        new ArgumentsHolder("   " + file.toAbsolutePath() + "   ", "false", "Spaces on both sides cause lookup failure, expecting false"));
    }

    /**
     * Data provider for the security‑manager test.
     */
    private static Stream<String> securePathProvider() throws IOException {
        Path secureFile = Files.createTempFile("logback-secure-", ".tmp");
        return Stream.of(secureFile.toAbsolutePath().toString());
    }

    @Test
    void returnsNullAndAddsErrorWhenPathIsNull() {
        definer.setPath(null);
        String value = definer.getPropertyValue();
        assertNull(value, "Expected null when path is null");
        verify(definer).addError("The \"path\" property must be set.");
    }

    @Test
    void returnsNullAndAddsErrorWhenPathIsEmpty() {
        definer.setPath("");
        String value = definer.getPropertyValue();
        assertNull(value, "Expected null when path is empty");
        verify(definer).addError("The \"path\" property must be set.");
    }

    @Test
    void returnsNullAndAddsErrorWhenPathIsOnlySpaces() {
        definer.setPath("   ");
        String value = definer.getPropertyValue();
        assertNull(value, "Expected null when path contains only spaces");
        verify(definer).addError("The \"path\" property must be set.");
    }

    @Test
    void returnsTrueWhenFileExists() throws IOException {
        // Create a temporary file that definitely exists.
        existingFile = Files.createTempFile("logback-test-", ".tmp");
        definer.setPath(existingFile.toAbsolutePath().toString());
        String value = definer.getPropertyValue();
        assertEquals("true", value, "Expected \"true\" for an existing file");
        // No error should be added in the successful case.
        verify(definer, never()).addError(anyString());
    }

    @Test
    void returnsFalseWhenFileDoesNotExist() throws IOException {
        // Create a temporary file and delete it so the path points to a non‑existent file.
        existingFile = Files.createTempFile("logback-test-", ".tmp");
        Files.delete(existingFile);
        definer.setPath(existingFile.toAbsolutePath().toString());
        String value = definer.getPropertyValue();
        assertEquals("false", value, "Expected \"false\" for a non‑existent file");
        verify(definer, never()).addError(anyString());
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("pathHandlingProvider")
    void pathHandlingScenarios(ArgumentsHolder holder) {
        // The temporary resources are created by the provider; we keep a reference
        // for cleanup in @AfterEach.
        // may be a directory or file
        tempPath = Paths.get(holder.path.trim());
        definer.setPath(holder.path);
        String result = definer.getPropertyValue();
        assertEquals(holder.expected, result, () -> "Unexpected result for path: [" + holder.path + "]");
        verify(definer, never()).addError(anyString());
    }

    @ParameterizedTest
    @MethodSource("securePathProvider")
    void propagatesSecurityExceptionWhenAccessDenied(String securePath) {
        // Install a SecurityManager that throws a SecurityException for the given path.
        SecurityManager restrictiveSM = new SecurityManager() {

            @Override
            public void checkRead(String file) {
                if (new File(file).getAbsolutePath().equals(new File(securePath).getAbsolutePath())) {
                    throw new SecurityException("Access denied to " + file);
                }
            }

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything else.
            }
        };
        System.setSecurityManager(restrictiveSM);
        definer.setPath(securePath);
        // The SecurityException should propagate – we assert that.
        assertThrows(SecurityException.class, () -> definer.getPropertyValue(), "Expected SecurityException when SecurityManager denies read access");
    }
}
