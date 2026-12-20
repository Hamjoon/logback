package ch.qos.logback.core.property;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.*;
import static org.mockito.ArgumentMatchers.*;
// <-- added
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
// <-- added missing semicolon
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;

@ExtendWith(MockitoExtension.class)
class FileExistsPropertyDefiner_getPropertyValue_Test {

    private FileExistsPropertyDefiner definer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test. We use a spy so that we can verify
        // that addError(String) is invoked when the path is not set.
        definer = Mockito.spy(new FileExistsPropertyDefiner());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid any cross‑test interference.
        Mockito.reset(definer);
    }

//     private static Stream<Arguments> relativePathProvider(@TempDir Path tempDir) throws IOException {
//         // Base directory = current working directory
//         Path cwd = Paths.get("").toAbsolutePath();
//         // Create a temporary sub‑directory inside the cwd
//         Path tempDir = Files.createTempDirectory(cwd, "relPathTest");
//         // Create a file that will be referenced via a relative path.
//         Path existingFile = Files.createFile(tempDir.resolve("relFile.txt"));
//         String relativeExisting = "./" + tempDir.getFileName() + "/relFile.txt";
//         // Build a non‑existing relative path.
//         String relativeNonExisting = "./" + tempDir.getFileName() + "/doesNotExist.txt";
//         // Cleanup will be performed by the JVM on exit; explicit deletion is not required
//         // for the purpose of these unit tests.
//         return Stream.of(Arguments.of(relativeExisting, "true", "Existing relative file should return true"), Arguments.of(relativeNonExisting, "false", "Non‑existing relative file should return false"));
//     }

    @Test
    void whenPathIsNull_thenReturnsNullAndLogsError() {
        definer.setPath(null);
        String result = definer.getPropertyValue();
        assertNull(result, "Result should be null when path is not provided");
        verify(definer).addError("The \"path\" property must be set.");
    }

    @Test
    void whenPathIsEmpty_thenReturnsNullAndLogsError() {
        definer.setPath("");
        String result = definer.getPropertyValue();
        assertNull(result, "Result should be null when path is empty");
        verify(definer).addError("The \"path\" property must be set.");
    }

    @Test
    void whenFileExists_thenReturnsTrueString() throws IOException {
        Path tempFile = Files.createTempFile("logback-test-", ".tmp");
        tempFile.toFile().deleteOnExit();
        definer.setPath(tempFile.toAbsolutePath().toString());
        String result = definer.getPropertyValue();
        assertEquals("true", result, "File exists should be reported as \"true\"");
        verify(definer, never()).addError(anyString());
        Files.deleteIfExists(tempFile);
    }

    @Test
    void whenFileDoesNotExist_thenReturnsFalseString() {
        File nonExisting = new File("nonexistent-file-" + System.nanoTime() + ".tmp");
        assertFalse(nonExisting.exists(), "Test precondition: file must not exist");
        definer.setPath(nonExisting.getAbsolutePath());
        String result = definer.getPropertyValue();
        assertEquals("false", result, "Non‑existent file should be reported as \"false\"");
        verify(definer, never()).addError(anyString());
    }

    @Test
    void whenPathIsOnlyWhitespace_thenReturnsNullAndLogsError() {
        definer.setPath("   ");
        String result = definer.getPropertyValue();
        assertNull(result, "Result should be null when path contains only whitespace");
        verify(definer).addError("The \"path\" property must be set.");
    }

//     @Test
//     void whenDirectoryExists_thenReturnsTrueString(@TempDir Path tempDir) {
//         definer.setPath(tempDir.toAbsolutePath().toString());
//         String result = definer.getPropertyValue();
//         assertEquals("true", result, "Existing directory should be reported as \"true\"");
//         verify(definer, never()).addError(anyString());
//     }

    @Test
    void whenPathHasLeadingAndTrailingSpaces_thenTreatedAsLiteral_andReturnsFalse() {
        String pathWithSpaces = "  src/test/resources/existingFile.txt  ";
        definer.setPath(pathWithSpaces);
        String result = definer.getPropertyValue();
        assertEquals("false", result, "Path with surrounding spaces should be treated literally and return \"false\"");
        verify(definer, never()).addError(anyString());
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("relativePathProvider")
    void whenRelativePathProvided_thenResolvesCorrectly(String relativePath, String expected, String displayName) {
        // Pass the relative path directly; the implementation under test should resolve it.
        definer.setPath(relativePath);
        String result = definer.getPropertyValue();
        assertEquals(expected, result, "Relative path handling failed");
        verify(definer, never()).addError(anyString());
    }

    @Test
    void whenSecurityManagerDeniesAccess_thenSecurityExceptionPropagates() throws Exception {
        String protectedPath = System.getProperty("java.io.tmpdir") + File.separator + "protectedFile.txt";
        // Attempt to install a custom SecurityManager. Some JDK builds (e.g., JDK 17+ without
        // the legacy security manager enabled) throw UnsupportedOperationException.
        SecurityManager originalSecurityManager = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkRead(String file) {
                    if (file.equals(protectedPath)) {
                        throw new SecurityException("Access denied to " + file);
                    }
                }

                @Override
                public void checkPermission(java.security.Permission perm) {
                    // Allow everything else.
                }
            });
        } catch (UnsupportedOperationException e) {
            // SecurityManager is not supported in this runtime; skip the test.
            Assumptions.assumeTrue(false, "SecurityManager not supported in the current JVM – test skipped.");
            return;
        }
        try {
            definer.setPath(protectedPath);
            assertThrows(SecurityException.class, () -> definer.getPropertyValue(), "Expected SecurityException to be thrown when access is denied");
        } finally {
            // Restore the original SecurityManager to avoid side effects on other tests.
            System.setSecurityManager(originalSecurityManager);
        }
    }
}