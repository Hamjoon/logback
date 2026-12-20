package ch.qos.logback.core.property;

import ch.qos.logback.core.PropertyDefinerBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.File;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.nio.file.*;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added import for @TempDir
import org.junit.jupiter.api.io.TempDir;

@ExtendWith(MockitoExtension.class)
class FileExistsPropertyDefiner_getPropertyValue_Test {

    /**
     * Spy of the class under test – allows verification of protected
     *  methods such as {@code addError}.
     */
    private FileExistsPropertyDefiner definerSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and then spy it so we can verify calls to addError().
        FileExistsPropertyDefiner realDefiner = new FileExistsPropertyDefiner();
        definerSpy = spy(realDefiner);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid cross‑test interference.
        clearInvocations(definerSpy);
        // Ensure a possible custom SecurityManager does not leak to other tests.
        System.setSecurityManager(null);
    }

    @Test
    void whenPathIsNull_thenReturnsNullAndAddsError() {
        // given
        definerSpy.setPath(null);
        // when
        String result = definerSpy.getPropertyValue();
        // then
        assertNull(result, "Result should be null when path is not set");
        verify(definerSpy).addError("The \"path\" property must be set.");
    }

    @Test
    void whenPathIsEmpty_thenReturnsNullAndAddsError() {
        // given
        definerSpy.setPath("");
        // when
        String result = definerSpy.getPropertyValue();
        // then
        assertNull(result, "Result should be null when path is empty");
        verify(definerSpy).addError("The \"path\" property must be set.");
    }

    @Test
    void whenFileExists_thenReturnsTrueString() throws IOException {
        // given: create a temporary file that definitely exists
        Path tempFile = Files.createTempFile("logback-test-", ".tmp");
        try {
            definerSpy.setPath(tempFile.toAbsolutePath().toString());
            // when
            String result = definerSpy.getPropertyValue();
            // then
            assertEquals("true", result, "Existing file should yield \"true\"");
            // No error should be logged
            verify(definerSpy, never()).addError(anyString());
        } finally {
            // cleanup the temporary file
            Files.deleteIfExists(tempFile);
        }
    }

    @Test
    void whenFileDoesNotExist_thenReturnsFalseString() throws IOException {
        // given: a path that does not point to an existing file
        Path nonExisting = Files.createTempFile("logback-test-", ".tmp");
        // ensure it is gone
        Files.deleteIfExists(nonExisting);
        assertFalse(Files.exists(nonExisting), "Pre‑condition: file must not exist");
        definerSpy.setPath(nonExisting.toAbsolutePath().toString());
        // when
        String result = definerSpy.getPropertyValue();
        // then
        assertEquals("false", result, "Non‑existing file should yield \"false\"");
        verify(definerSpy, never()).addError(anyString());
    }

    @Test
    void whenDirectoryExists_thenReturnsTrueString(@TempDir Path tempDir) {
        // given: a temporary directory created by JUnit
        definerSpy.setPath(tempDir.toAbsolutePath().toString());
        // when
        String result = definerSpy.getPropertyValue();
        // then
        assertEquals("true", result, "Existing directory should yield \"true\"");
        verify(definerSpy, never()).addError(anyString());
    }

    @Test
    void whenDirectoryDoesNotExist_thenReturnsFalseString(@TempDir Path tempDir) throws IOException {
        // given: a sub‑directory that we delete before the call
        Path nonExistingDir = tempDir.resolve("nonExistingSubDir");
        Files.createDirectory(nonExistingDir);
        // now it does not exist
        Files.delete(nonExistingDir);
        assertFalse(Files.exists(nonExistingDir), "Pre‑condition: directory must not exist");
        definerSpy.setPath(nonExistingDir.toAbsolutePath().toString());
        // when
        String result = definerSpy.getPropertyValue();
        // then
        assertEquals("false", result, "Non‑existing directory should yield \"false\"");
        verify(definerSpy, never()).addError(anyString());
    }

    @Test
    void whenPathIsOnlyWhitespace_thenReturnsFalseString() {
        // given
        definerSpy.setPath("   ");
        // when
        String result = definerSpy.getPropertyValue();
        // then
        assertEquals("false", result, "Whitespace‑only path should yield \"false\"");
        verify(definerSpy, never()).addError(anyString());
    }

    @Test
    void whenPathContainsParentReferencesAndResolvesToExistingFile_thenReturnsTrueString(@TempDir Path tempDir) throws IOException {
        // given: create a real file inside the temporary directory
        Path realFile = Files.createFile(tempDir.resolve("realFile.txt"));
        // construct a relative path that goes up then back down
        Path relativePath = tempDir.resolve("subdir/../realFile.txt");
        // ensure the parent directory "subdir" exists so the path string is realistic
        Files.createDirectory(tempDir.resolve("subdir"));
        definerSpy.setPath(relativePath.toString());
        // when
        String result = definerSpy.getPropertyValue();
        // then
        assertEquals("true", result, "Normalized existing file path should yield \"true\"");
        verify(definerSpy, never()).addError(anyString());
    }

    @Test
    void whenGetPropertyValueInvokedMultipleTimes_consistencyIsMaintained(@TempDir Path tempDir) throws IOException {
        // given
        Path tempFile = Files.createTempFile(tempDir, "repeat-", ".tmp");
        definerSpy.setPath(tempFile.toAbsolutePath().toString());
        // when – first call
        String first = definerSpy.getPropertyValue();
        // when – second call
        String second = definerSpy.getPropertyValue();
        // then
        assertEquals("true", first, "First invocation should return \"true\"");
        assertEquals("true", second, "Second invocation should return the same \"true\"");
        verify(definerSpy, never()).addError(anyString());
    }

    @Test
    void whenSecurityManagerDeniesRead_thenSecurityExceptionPropagates(@TempDir Path tempDir) throws IOException {
        // given: create a file that exists, but a SecurityManager will deny read access
        Path secretFile = Files.createFile(tempDir.resolve("secret.txt"));
        definerSpy.setPath(secretFile.toAbsolutePath().toString());
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkRead(String file) {
                if (file.equals(secretFile.toAbsolutePath().toString())) {
                    throw new SecurityException("Access denied to " + file);
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        // when / then
        SecurityException thrown = assertThrows(SecurityException.class, () -> definerSpy.getPropertyValue(), "Expected SecurityException when SecurityManager denies read access");
        assertTrue(thrown.getMessage().contains("Access denied"), "Exception message should indicate denial");
        // cleanup: restore original SecurityManager
        System.setSecurityManager(original);
    }

    @ParameterizedTest(name = "{index} => path=''{0}'', expected=''{1}''")
    @CsvSource({ // existing file
    // non‑existing file
    "'existing-file', true", // existing directory
    "'non-existing-file', false", // non‑existing directory
    "'existing-dir', true", "'non-existing-dir', false" })
    void parameterizedExistenceTests(@TempDir Path tempDir, String scenario, String expected) throws IOException {
        Path pathToUse;
        switch(scenario) {
            case "existing-file":
                pathToUse = Files.createFile(tempDir.resolve("file.txt"));
                break;
            case "non-existing-file":
                pathToUse = tempDir.resolve("missing.txt");
                break;
            case "existing-dir":
                pathToUse = Files.createDirectory(tempDir.resolve("subdir"));
                break;
            case "non-existing-dir":
                pathToUse = tempDir.resolve("missingDir");
                break;
            default:
                throw new IllegalArgumentException("Unknown scenario: " + scenario);
        }
        definerSpy.setPath(pathToUse.toAbsolutePath().toString());
        String result = definerSpy.getPropertyValue();
        assertEquals(expected, result, "Scenario '" + scenario + "' should return " + expected);
        verify(definerSpy, never()).addError(anyString());
    }
}
