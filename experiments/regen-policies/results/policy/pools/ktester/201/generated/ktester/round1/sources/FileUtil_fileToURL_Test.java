package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Permission;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileUtil_fileToURL_Test {

    /**
     * List of temporary files that have to be deleted after each test.
     */
    private final List<File> cleanupList = new ArrayList<>();

    /**
     * A temporary file used by the normal‑case test.
     */
    private File tempFile;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file that will be used in the happy‑path test.
        tempFile = File.createTempFile("fileUtilTest", ".txt");
        // Register it for cleanup.
        cleanupList.add(tempFile);
    }

    @AfterEach
    void teardownAfterEach() {
        // Delete all files that were registered for cleanup.
        for (File f : cleanupList) {
            if (f != null && f.exists()) {
                // ignore the boolean result – we just want to make a best‑effort cleanup.
                f.delete();
            }
        }
        cleanupList.clear();
    }

    /**
     * Supplies a stream of {@link File} instances that provoke a MalformedURLException.
     */
    private static Stream<File> malformedUrlFileProvider() {
        // These strings are deliberately malformed for the URI→URL conversion.
        return Stream.of(new File("invalid:\\\\path"), new File("\\\\?\\C:\\invalid|name.txt"));
    }

    /**
     * Verify that {@code FileUtil.fileToURL(File)} returns a URL that is
     * exactly the one produced by {@code File.toURI().toURL()} for a normal file.
     */
    @Test
    void fileToURL_returnsCorrectURL() throws Exception {
        // When
        URL result = FileUtil.fileToURL(tempFile);
        // Then
        URL expected = tempFile.toURI().toURL();
        assertEquals(expected, result, "The URL returned by fileToURL should match File.toURI().toURL()");
        assertTrue(result.toString().startsWith("file:"), "The URL should use the file scheme");
    }

    /**
     * Verify that a {@code null} argument leads to a {@link NullPointerException}.
     * The method does not guard against null, so the NPE is expected.
     */
    @Test
    void fileToURL_nullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> FileUtil.fileToURL(null));
    }

    /**
     * Group: Exception handling when toURL() throws MalformedURLException.
     * We feed the method with files whose URI cannot be turned into a URL.
     * The method must wrap the {@link MalformedURLException} into a
     * {@link RuntimeException} with a message that contains the file name.
     */
    @ParameterizedTest
    @MethodSource("malformedUrlFileProvider")
    void fileToURL_malformedUrl_throwsRuntimeException(File illegalFile) {
        RuntimeException re = assertThrows(RuntimeException.class, () -> FileUtil.fileToURL(illegalFile), "Expected a RuntimeException for an illegal file path");
        // The cause must be a MalformedURLException.
        assertTrue(re.getCause() instanceof MalformedURLException, "Cause of the RuntimeException should be a MalformedURLException");
        // Message must contain the expected marker text.
        assertTrue(re.getMessage().contains("Unexpected exception on file"), "Exception message should contain the marker text");
        assertTrue(re.getMessage().contains(illegalFile.toString()), "Exception message should contain the offending file path");
    }

    /**
     * Group: Conversion of a non‑existent file.
     * The method should still produce a valid file URL even if the file does not exist.
     */
    @Test
    void fileToURL_nonExistentFile_returnsValidURL() throws Exception {
        // Create a path that is highly unlikely to exist.
        File nonExistent = new File(System.getProperty("java.io.tmpdir"), "nonexistent_" + System.nanoTime() + ".txt");
        // Ensure the file truly does not exist.
        assertFalse(nonExistent.exists(), "Test pre‑condition: file must not exist");
        // When
        URL result = FileUtil.fileToURL(nonExistent);
        // Then – compare with the URL that the JDK would produce.
        URL expected = nonExistent.toURI().toURL();
        assertEquals(expected, result, "URL for a non‑existent file must match File.toURI().toURL()");
        assertEquals("file", result.getProtocol(), "Protocol must be 'file'");
    }

    /**
     * Group: Conversion of a directory path.
     * The returned URL should point to the directory (ending with a slash on most platforms).
     */
    @Test
    void fileToURL_directoryPath_returnsDirectoryURL() throws Exception {
        File dir = new File(System.getProperty("java.io.tmpdir"));
        assertTrue(dir.isDirectory(), "Temp directory must exist and be a directory");
        URL result = FileUtil.fileToURL(dir);
        URL expected = dir.toURI().toURL();
        assertEquals(expected, result, "URL for a directory must match File.toURI().toURL()");
        assertEquals("file", result.getProtocol(), "Protocol must be 'file'");
        // Some JVMs encode a trailing slash; we accept both representations.
        String path = result.getPath();
        assertTrue(path.endsWith("/") || path.endsWith("\\"), "Directory URL should end with a slash or backslash");
    }

    /**
     * Group: Conversion of a path containing spaces and Unicode characters.
     * Verify that the URL correctly percent‑encodes spaces and non‑ASCII characters.
     */
    @Test
    void fileToURL_pathWithSpacesAndUnicode_isProperlyEncoded() throws Exception {
        // Build a file name containing spaces and Unicode characters.
        String fileName = "space and üñïçødé.txt";
        File file = new File(System.getProperty("java.io.tmpdir"), fileName);
        // Create the file so that the OS accepts the name.
        assertTrue(file.createNewFile(), "Failed to create test file with spaces and Unicode");
        // ensure deletion after test
        cleanupList.add(file);
        URL result = FileUtil.fileToURL(file);
        URL expected = file.toURI().toURL();
        assertEquals(expected, result, "Encoded URL must match the JDK's conversion");
        assertEquals("file", result.getProtocol(), "Protocol must be 'file'");
        // Verify that spaces are encoded as %20 and Unicode chars are percent‑encoded.
        String urlString = result.toString();
        assertTrue(urlString.contains("%20"), "Spaces should be encoded as %20");
        assertTrue(urlString.matches(".*%[0-9A-F]{2}.*"), "Unicode characters should be percent‑encoded");
    }

    /**
     * Group: SecurityException propagation when SecurityManager denies access.
     * Install a custom {@link SecurityManager} that throws {@link SecurityException}
     * for any read permission check on the target path. The method must let the
     * exception propagate unchanged.
     */
    @Test
    void fileToURL_securityManagerDeniesAccess_throwsSecurityException() throws Exception {
        // Prepare a file that would normally be convertible.
        File restricted = new File(System.getProperty("java.io.tmpdir"), "restricted_" + System.nanoTime() + ".txt");
        // No need to create the file; the SecurityManager will block the read attempt.
        // Save the original SecurityManager (may be null).
        SecurityManager original = System.getSecurityManager();
        // Install a restrictive SecurityManager.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkRead(String file) {
                if (file != null && file.equals(restricted.getAbsolutePath())) {
                    throw new SecurityException("Access denied to " + file);
                }
                // delegate to the default implementation for everything else
                super.checkRead(file);
            }

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }
        });
        try {
            // The call should throw the SecurityException directly.
            SecurityException se = assertThrows(SecurityException.class, () -> FileUtil.fileToURL(restricted), "SecurityException should propagate unchanged");
            assertTrue(se.getMessage().contains("Access denied"), "Exception message should indicate denial");
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests.
            System.setSecurityManager(original);
        }
    }
}
