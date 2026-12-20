package ch.qos.logback.core.joran.action;

import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

// kept to satisfy the provided template; not used here
@ExtendWith(MockitoExtension.class)
class IncludeAction_filePathAsURL_Test {

    /**
     * Temporary directory provided by JUnit5 for file creation.
     */
    @TempDir
    Path temporaryFolder;

    /**
     * Instance of the class under test.
     */
    IncludeAction includeAction;

    @BeforeEach
    void setupBeforeEach() {
        includeAction = new IncludeAction();
    }

    /**
     * Supplies the path strings and a short description for the
     * {@link #filePathAsURL_variousPaths_behaveAsJDK(String, String)} test.
     */
    private static Stream<Arguments> provideFilePathCases() {
        return Stream.of(// normal relative path
        Arguments.of("test.txt", "Normal relative file name"), // path with spaces
        Arguments.of("my file with spaces.txt", "Path containing spaces"), // empty string path (current directory)
        Arguments.of("", "Empty string representing current directory"), // parent directory navigation
        Arguments.of("../test.txt", "Parent directory navigation"), // trailing slash for directory
        Arguments.of("someDir/", "Trailing slash for a directory"), // Windows back‑slash separators (will be treated as part of the name on non‑Windows OS)
        Arguments.of("dir\\subdir\\file.txt", "Windows‑style back‑slash separators"), // Unicode characters in path
        Arguments.of("файл.txt", "Unicode characters in the file name"), // Path containing URL‑reserved characters
        Arguments.of("my#file?name.txt", "Path with URL‑reserved characters"));
    }

    /**
     * Verify that an absolute file path is correctly transformed into a {@link URL}.
     */
    @Test
    void filePathAsURL_absolutePath_returnsCorrectURL() throws IOException {
        // Arrange: create a temporary file and obtain its absolute path.
        Path tempFile = Files.createFile(temporaryFolder.resolve("absolute.txt"));
        String absolutePath = tempFile.toAbsolutePath().toString();
        // Act: invoke the method under test.
        URL result = includeAction.filePathAsURL(absolutePath);
        // Assert: the URL should be identical to the one produced by the JDK directly.
        URL expected = tempFile.toUri().toURL();
        assertEquals(expected, result, "The URL produced from an absolute path is incorrect");
    }

    /**
     * Verify that a relative path (relative to the current working directory)
     * is also converted correctly.
     *
     * The test creates a file inside the temporary folder, then builds a relative
     * path from the current working directory to that file.
     */
    @Test
    void filePathAsURL_relativePath_returnsCorrectURL() throws IOException {
        // Arrange: create a temporary file.
        Path tempFile = Files.createFile(temporaryFolder.resolve("relative.txt"));
        // Build a relative path string from the current working directory.
        Path cwd = Path.of("").toAbsolutePath();
        Path relativePath = cwd.relativize(tempFile.toAbsolutePath());
        String relativePathString = relativePath.toString();
        // Act
        URL result = includeAction.filePathAsURL(relativePathString);
        // Assert
        URL expected = tempFile.toUri().toURL();
        assertEquals(expected, result, "The URL produced from a relative path does not match the expected value");
    }

    /**
     * The implementation does not guard against {@code null} arguments.
     * Passing {@code null} should therefore result in a {@link NullPointerException}
     * thrown by {@code new File(null)}.
     */
    @Test
    void filePathAsURL_nullPath_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> includeAction.filePathAsURL(null), "Calling filePathAsURL with a null argument should throw NPE");
    }

    /**
     * Parameterized test that covers a wide range of path variations:
     * <ul>
     *   <li>simple relative file name</li>
     *   <li>path containing spaces</li>
     *   <li>empty string (represents the current directory)</li>
     *   <li>parent‑directory navigation</li>
     *   <li>trailing slash for a directory</li>
     *   <li>Windows‑style back‑slash separators</li>
     *   <li>Unicode characters</li>
     *   <li>URL‑reserved characters</li>
     * </ul>
     *
     * For each case the expected URL is computed with the same JDK logic
     * {@code new File(path).toURI().toURL()}, guaranteeing that the method
     * under test behaves identically.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideFilePathCases")
    void filePathAsURL_variousPaths_behaveAsJDK(String path, String description) throws Exception {
        // Act
        URL result = includeAction.filePathAsURL(path);
        // Expected URL using the JDK conversion directly.
        URL expected = new File(path).toURI().toURL();
        // Basic sanity checks
        assertNotNull(result, "Resulting URL must not be null");
        assertEquals("file", result.getProtocol(), "URL protocol should be 'file'");
        // Full equality with the JDK‑generated URL
        assertEquals(expected, result, () -> "URL mismatch for path [" + path + "]: expected " + expected + " but got " + result);
        // Additional checks for specific characteristics
        String externalForm = result.toExternalForm();
        // Spaces should be encoded as %20
        if (path.contains(" ")) {
            assertTrue(externalForm.contains("%20"), "Spaces in the path must be percent‑encoded as %20");
        }
        // Unicode characters should be UTF‑8 percent‑encoded
        if (path.matches(".*[\\u0080-\\uFFFF].*")) {
            assertTrue(externalForm.matches(".*%[0-9A-F]{2}.*"), "Unicode characters should appear percent‑encoded in the URL");
        }
        // URL‑reserved characters should be encoded
        if (path.matches(".*[?#].*")) {
            assertTrue(externalForm.contains("%23") && externalForm.contains("%3F"), "Reserved characters '#', '?' must be percent‑encoded");
        }
    }
}
