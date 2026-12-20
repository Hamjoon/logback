package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ResilientFileOutputStream_getDescription_Test {

    private ResilientFileOutputStream resilientFileOutputStream;

    /**
     * Temporary directory provided by JUnit 5
     */
    @TempDir
    static Path tempDir;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a deterministic file inside the temporary directory
        File testFile = new File(tempDir.toFile(), "test.log");
        // Ensure the file exists so the constructor does not throw FileNotFoundException
        assertTrue(testFile.createNewFile() || testFile.exists(), "Unable to create temporary test file");
        // Instantiate the class under test.
        // Use append = false and a small buffer size – the values are not relevant for getDescription().
        resilientFileOutputStream = new ResilientFileOutputStream(testFile, false, 1024L);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the stream to release the underlying file handles.
        if (resilientFileOutputStream != null) {
            resilientFileOutputStream.close();
        }
    }

    /**
     * Utility method that uses reflection to set the private {@code file} field.
     */
    private void setInternalFile(File file) throws ReflectiveOperationException {
        Field fileField = ResilientFileOutputStream.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(resilientFileOutputStream, file);
    }

    @Test
    void getDescription_returnsFilePathInBrackets() {
        // Given – the instance is already created in @BeforeEach
        // When
        String description = resilientFileOutputStream.getDescription();
        // Then
        // The description format is: "file [" + file + "]"
        // File.toString() returns the pathname, so we build the expected string.
        String expected = "file [" + resilientFileOutputStream.getFile() + "]";
        assertEquals(expected, description, "The description should contain the file path wrapped in brackets");
    }

    @Test
    void getDescription_nullFile_returnsLiteralNull() throws Exception {
        // Simulate a never‑initialized file field.
        setInternalFile(null);
        String description = resilientFileOutputStream.getDescription();
        assertEquals("file [null]", description, "When the internal file field is null, getDescription() must return \"file [null]\"");
    }

    @Test
    void getDescription_absolutePath() throws Exception {
        File absoluteFile = new File("/tmp/resilient-output.log");
        setInternalFile(absoluteFile);
        String description = resilientFileOutputStream.getDescription();
        assertEquals("file [/tmp/resilient-output.log]", description, "Absolute paths must be embedded verbatim");
    }

    @Test
    void getDescription_relativePath() throws Exception {
        File relativeFile = new File("logs/app.log");
        setInternalFile(relativeFile);
        String description = resilientFileOutputStream.getDescription();
        assertEquals("file [logs/app.log]", description, "Relative paths must be embedded verbatim");
    }

    @Test
    void getDescription_emptyPath() throws Exception {
        File emptyFile = new File("");
        setInternalFile(emptyFile);
        String description = resilientFileOutputStream.getDescription();
        assertEquals("file []", description, "An empty string path should result in empty brackets");
    }

    @Test
    void getDescription_specialCharacters() throws Exception {
        // Windows style path with Unicode characters.
        File specialFile = new File("C:\\temp\\weird_ß∂ƒ.log");
        setInternalFile(specialFile);
        String description = resilientFileOutputStream.getDescription();
        assertEquals("file [C:\\temp\\weird_ß∂ƒ.log]", description, "Special Unicode characters and back‑slashes must be preserved");
    }

    @Test
    void getDescription_directoryPath() throws Exception {
        // Create a temporary directory inside the JUnit temp folder.
        File dir = new File(tempDir.toFile(), "logdir");
        assertTrue(dir.mkdir(), "Failed to create temporary directory");
        setInternalFile(dir);
        String description = resilientFileOutputStream.getDescription();
        // The File.toString() of a directory is its path without a trailing separator.
        assertEquals("file [" + dir.getPath() + "]", description, "Directory paths should be displayed exactly as returned by File.toString()");
    }

    @Test
    void getDescription_veryLongPath() throws Exception {
        // Build an excessively long path (>200 characters).
        StringBuilder sb = new StringBuilder();
        sb.append("/a");
        for (int i = 0; i < 20; i++) {
            sb.append("/very/long/path/that/keeps/going/on/and/on/and/on/and/might/exceed/typical/limits/for/file/names/just_to_test/edge/cases");
        }
        sb.append("/file.log");
        File longFile = new File(sb.toString());
        setInternalFile(longFile);
        String description = resilientFileOutputStream.getDescription();
        assertEquals("file [" + sb.toString() + "]", description, "The full long path must be returned without truncation");
    }
}
