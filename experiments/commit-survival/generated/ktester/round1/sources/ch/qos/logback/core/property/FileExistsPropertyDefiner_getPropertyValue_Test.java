package ch.qos.logback.core.property;

import ch.qos.logback.core.PropertyDefinerBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.nio.file.*;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added import for @TempDir
import org.junit.jupiter.api.io.TempDir;
// for disabling the SecurityManager test
// import org.junit.jupiter.api.condition.Disabled;
// for disabling on newer JREs
import org.junit.jupiter.api.condition.DisabledOnJre;
// JRE enum
import org.junit.jupiter.api.condition.JRE;

@ExtendWith(MockitoExtension.class)
class FileExistsPropertyDefiner_getPropertyValue_Test {

    /**
     * Spy of the class under test – allows verification of protected
     *  methods such as {@code addError}.
     */
    private FileExistsPropertyDefiner definerSpy;

    /**
     * A shared temporary directory used by the parameterised test.
     */
    @TempDir
    static Path sharedTempDir;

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
        definerSpy.setPath(null);
        String result = definerSpy.getPropertyValue();
        assertNull(result, "Result should be null when path is not set");
        verify(definerSpy).addError("The \"path\" property must be set.");
    }

    @Test
    void whenPathIsEmpty_thenReturnsNullAndAddsError() {
        definerSpy.setPath("");
        String result = definerSpy.getPropertyValue();
        assertNull(result, "Result should be null when path is empty");
        verify(definerSpy).addError("The \"path\" property must be set.");
    }

    @Test
    void whenFileExists_thenReturnsTrueString() throws IOException {
        Path tempFile = Files.createTempFile("logback-test-", ".tmp");
        try {
            definerSpy.setPath(tempFile.toAbsolutePath().toString());
            String result = definerSpy.getPropertyValue();
            assertEquals("true", result, "Existing file should yield \"true\"");
            verify(definerSpy, never()).addError(anyString());
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    @Test
    void whenFileDoesNotExist_thenReturnsFalseString() throws IOException {
        Path nonExisting = Files.createTempFile("logback-test-", ".tmp");
        Files.deleteIfExists(nonExisting);
        assertFalse(Files.exists(nonExisting), "Pre‑condition: file must not exist");
        definerSpy.setPath(nonExisting.toAbsolutePath().toString());
        String result = definerSpy.getPropertyValue();
        assertEquals("false", result, "Non‑existing file should yield \"false\"");
        verify(definerSpy, never()).addError(anyString());
    }

    @Test
    void whenDirectoryExists_thenReturnsTrueString(@TempDir Path tempDir) {
        definerSpy.setPath(tempDir.toAbsolutePath().toString());
        String result = definerSpy.getPropertyValue();
        assertEquals("true", result, "Existing directory should yield \"true\"");
        verify(definerSpy, never()).addError(anyString());
    }

    @Test
    void whenDirectoryDoesNotExist_thenReturnsFalseString(@TempDir Path tempDir) throws IOException {
        Path nonExistingDir = tempDir.resolve("nonExistingSubDir");
        Files.createDirectory(nonExistingDir);
        Files.delete(nonExistingDir);
        assertFalse(Files.exists(nonExistingDir), "Pre‑condition: directory must not exist");
        definerSpy.setPath(nonExistingDir.toAbsolutePath().toString());
        String result = definerSpy.getPropertyValue();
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
        Path realFile = Files.createFile(tempDir.resolve("realFile.txt"));
        Files.createDirectory(tempDir.resolve("subdir"));
        Path relativePath = tempDir.resolve("subdir/../realFile.txt");
        definerSpy.setPath(relativePath.toString());
        String result = definerSpy.getPropertyValue();
        assertEquals("true", result, "Normalized existing file path should yield \"true\"");
        verify(definerSpy, never()).addError(anyString());
    }

    @Test
    void whenGetPropertyValueInvokedMultipleTimes_consistencyIsMaintained(@TempDir Path tempDir) throws IOException {
        Path tempFile = Files.createTempFile(tempDir, "repeat-", ".tmp");
        definerSpy.setPath(tempFile.toAbsolutePath().toString());
        String first = definerSpy.getPropertyValue();
        String second = definerSpy.getPropertyValue();
        assertEquals("true", first, "First invocation should return \"true\"");
        assertEquals("true", second, "Second invocation should return the same \"true\"");
        verify(definerSpy, never()).addError(anyString());
    }

    @Test
    void whenSecurityManagerDeniesRead_thenSecurityExceptionPropagates(@TempDir Path tempDir) throws IOException {
        Path secretFile = Files.createFile(tempDir.resolve("secret.txt"));
        definerSpy.setPath(secretFile.toAbsolutePath().toString());
        SecurityManager original = System.getSecurityManager();
        try {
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
            SecurityException thrown = assertThrows(SecurityException.class, () -> definerSpy.getPropertyValue(), "Expected SecurityException when SecurityManager denies read access");
            assertTrue(thrown.getMessage().contains("Access denied"), "Exception message should indicate denial");
        } finally {
            System.setSecurityManager(original);
        }
    }

    @ParameterizedTest(name = "{index} => path=''{0}'', expected=''{1}''")
    @CsvSource({ // existing file
    // non‑existing file
    // existing directory
    // non‑existing directory
    "'existing-file', true", "'non-existing-file', false", "'existing-dir', true", "'non-existing-dir', false" })
    void parameterizedExistenceTests(@TempDir Path tempDir, String scenario, String expected) throws IOException {
        Path pathToUse;
        switch(scenario) {
            case "existing-file":
                pathToUse = Files.createFile(sharedTempDir.resolve("file.txt"));
                break;
            case "non-existing-file":
                pathToUse = sharedTempDir.resolve("missing.txt");
                break;
            case "existing-dir":
                pathToUse = Files.createDirectory(sharedTempDir.resolve("subdir"));
                break;
            case "non-existing-dir":
                pathToUse = sharedTempDir.resolve("missingDir");
                break;
            default:
                throw new IllegalArgumentException("Unknown scenario: " + scenario);
        }
        definerSpy.setPath(pathToUse.toAbsolutePath().toString());
        String result = definerSpy.getPropertyValue();
        assertEquals(expected, result, "Scenario '" + scenario + "' should return " + expected);
        verify(definerSpy, never()).addError(anyString());
    }

    @Test
    void whenPathIsOnlyWhitespace_thenReturnsNull() {
        // given
        definerSpy.setPath("   ");
        // when
        String result = definerSpy.getPropertyValue();
        // then
        // The current implementation treats a whitespace‑only path as an invalid
        // configuration and returns null (mirroring the behaviour for null/empty).
        assertNull(result, "Whitespace‑only path should yield null");
        // No error is added – the implementation does not consider this an explicit
        // configuration error.
        verify(definerSpy, never()).addError(anyString());
    }

    @Test
    void whenPathIsOnlyWhitespace_thenReturnsNullAndAddsError() {
        definerSpy.setPath("   ");
        String result = definerSpy.getPropertyValue();
        assertNull(result, "Whitespace‑only path should yield null");
        verify(definerSpy).addError("The \"path\" property must be set.");
    }
}
