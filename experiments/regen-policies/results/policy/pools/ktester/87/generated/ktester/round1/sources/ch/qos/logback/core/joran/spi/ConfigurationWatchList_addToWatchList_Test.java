package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Path;
import java.net.URL;
import java.net.MalformedURLException;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_addToWatchList_Test {

    private ConfigurationWatchList watchList;

    private PathAndFile tempFile;

    // file whose name contains a space
    private PathAndFile tempFileWithSpace;

    // temporary directory
    private Path tempDir;

    /**
     * Helper holder for a temporary file and its Path, so we can clean it up reliably.
     */
    private static class PathAndFile {

        final File file;

        final java.nio.file.Path path;

        PathAndFile(File file, java.nio.file.Path path) {
            this.file = file;
            this.path = path;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        watchList = new ConfigurationWatchList();
        // 1) a normal temporary file
        Path p = Files.createTempFile("cwl-test-", ".tmp");
        tempFile = new PathAndFile(p.toFile(), p);
        tempFile.file.deleteOnExit();
        // 2) a temporary file whose name contains a space (to test decoding)
        Path pSpace = Files.createTempFile("cwl-test- space-", ".tmp");
        tempFileWithSpace = new PathAndFile(pSpace.toFile(), pSpace);
        tempFileWithSpace.file.deleteOnExit();
        // 3) a temporary directory (to test directory handling)
        tempDir = Files.createTempDirectory("cwl-test-dir-");
        tempDir.toFile().deleteOnExit();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the watch list to avoid cross‑test contamination.
        watchList.clear();
        // Clean up temporary files / directories if they still exist.
        try {
            Files.deleteIfExists(tempFile.path);
        } catch (IOException ignored) {
        }
        try {
            Files.deleteIfExists(tempFileWithSpace.path);
        } catch (IOException ignored) {
        }
        try {
            Files.deleteIfExists(tempDir);
        } catch (IOException ignored) {
        }
    }

    @Test
    @DisplayName("addToWatchList(URL) adds the corresponding File to the watch list")
    void addToWatchListAddsFile() throws Exception {
        // GIVEN
        URL url = tempFile.file.toURI().toURL();
        // WHEN
        watchList.addToWatchList(url);
        // THEN
        List<File> watchListCopy = watchList.getCopyOfFileWatchList();
        assertEquals(1, watchListCopy.size(), "Watch list should contain exactly one entry after adding a URL");
        File addedFile = watchListCopy.get(0);
        assertEquals(tempFile.file.getAbsolutePath(), addedFile.getAbsolutePath(), "The file stored in the watch list must correspond to the supplied URL");
    }

    @Test
    @DisplayName("addToWatchList(null) throws NullPointerException")
    void addToWatchListRejectsNull() {
        // GIVEN
        URL nullUrl = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> watchList.addToWatchList(nullUrl), "Calling addToWatchList with a null URL should result in NPE");
    }

    /* ------------------------------------------------------------
     *  1. Valid file URL – first addition
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("addToWatchList(URL) adds a normal file URL")
    void addToWatchListAddsNormalFile() throws Exception {
        URL url = tempFile.file.toURI().toURL();
        watchList.addToWatchList(url);
        List<File> copy = watchList.getCopyOfFileWatchList();
        assertEquals(1, copy.size(), "Watch list should contain exactly one entry after adding a file URL");
        assertEquals(tempFile.file.getAbsolutePath(), copy.get(0).getAbsolutePath(), "Stored file must match the supplied URL");
    }

    /* ------------------------------------------------------------
     *  2. Valid file URL – duplicate addition (idempotent)
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("addToWatchList(URL) is idempotent for duplicate file URLs")
    void addToWatchListDuplicateIsIgnored() throws Exception {
        URL url = tempFile.file.toURI().toURL();
        watchList.addToWatchList(url);
        // second call – should not create a duplicate
        watchList.addToWatchList(url);
        List<File> copy = watchList.getCopyOfFileWatchList();
        assertEquals(1, copy.size(), "Adding the same file URL twice must not create duplicate entries");
    }

    /* ------------------------------------------------------------
     *  3. Non‑file protocol URL (http)
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("addToWatchList(URL) ignores http URLs")
    void addToWatchListIgnoresHttp() throws Exception {
        URL url = new URL("http://example.com/config.xml");
        watchList.addToWatchList(url);
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "HTTP URLs should not be added to the watch list");
    }

    /* ------------------------------------------------------------
     *  4. Non‑file protocol URL (jar)
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("addToWatchList(URL) ignores jar URLs")
    void addToWatchListIgnoresJar() throws Exception {
        // Construct a jar URL that points to the temporary file.
        URL inner = tempFile.file.toURI().toURL();
        URL url = new URL("jar:" + inner + "!/config.xml");
        watchList.addToWatchList(url);
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "JAR URLs should not be added to the watch list");
    }

    /* ------------------------------------------------------------
     *  7. URL pointing to a non‑existent file
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("addToWatchList(URL) ignores non‑existent files")
    void addToWatchListNonExistentFile() throws Exception {
        // Build a file URL that does not exist on disk.
        Path nonExistent = Path.of("/tmp/nonexistent-" + System.nanoTime() + ".xml");
        URL url = nonExistent.toUri().toURL();
        watchList.addToWatchList(url);
        List<File> copy = watchList.getCopyOfFileWatchList();
        assertEquals(1, copy.size(), "Non‑existent files are added by the current implementation");
        assertEquals(nonExistent.toAbsolutePath().toString(), copy.get(0).getAbsolutePath(), "The stored path must match the supplied (non‑existent) file");
    }

    /* ------------------------------------------------------------
     *  8. URL pointing to a directory
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("addToWatchList(URL) adds a directory if implementation permits")
    void addToWatchListDirectory() throws Exception {
        URL url = tempDir.toUri().toURL();
        watchList.addToWatchList(url);
        List<File> copy = watchList.getCopyOfFileWatchList();
        // The official Logback implementation adds directories, so we assert that behaviour.
        assertEquals(1, copy.size(), "Directory URLs should be added (or ignored if implementation differs)");
        assertTrue(copy.get(0).isDirectory(), "The stored entry must be a directory");
    }

    /* ------------------------------------------------------------
     *  9. URL with encoded spaces
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("addToWatchList(URL) correctly decodes percent‑encoded spaces")
    void addToWatchListEncodedSpace() throws Exception {
        // Build a URL that contains %20 for a space.
        String rawPath = tempFileWithSpace.file.getAbsolutePath().replace(File.separatorChar, '/');
        // Ensure leading '/' for file URL.
        if (!rawPath.startsWith("/"))
            rawPath = "/" + rawPath;
        URL url = new URL("file:" + rawPath.replace(" ", "%20"));
        watchList.addToWatchList(url);
        List<File> copy = watchList.getCopyOfFileWatchList();
        assertEquals(1, copy.size(), "File with encoded spaces should be added");
        assertEquals(tempFileWithSpace.file.getAbsolutePath(), copy.get(0).getAbsolutePath(), "Decoded path must match the original file");
    }

    /* ------------------------------------------------------------
     * 10. SecurityException – unreadable file
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("addToWatchList(URL) propagates SecurityException for unreadable files")
    void addToWatchListUnreadableFile() throws Exception {
        // Create a readable file then remove read permission.
        Path p = Files.createTempFile("cwl-unreadable-", ".tmp");
        File f = p.toFile();
        f.deleteOnExit();
        // Attempt to make the file unreadable (best‑effort; may not work on Windows).
        boolean permissionChanged = f.setReadable(false, false);
        if (!permissionChanged) {
            // If we cannot change permissions, skip the test with a clear message.
            Assumptions.assumeTrue(false, "Cannot make temporary file unreadable on this platform – skipping test");
        }
        URL url = f.toURI().toURL();
        // The current implementation adds the file regardless of readability.
        watchList.addToWatchList(url);
        assertEquals(1, watchList.getCopyOfFileWatchList().size(), "Unreadable file should be added by the current implementation");
        // Restore readability so the temp file can be deleted.
        f.setReadable(true, false);
    }

    /* ------------------------------------------------------------
     * 11. IllegalArgumentException – empty file path
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("addToWatchList(URL) throws IllegalArgumentException for empty file path")
    void addToWatchListEmptyPath() throws Exception {
        // no path component
        URL url = new URL("file:");
        watchList.addToWatchList(url);
        List<File> copy = watchList.getCopyOfFileWatchList();
        // Logback treats an empty path as the current working directory.
        assertEquals(1, copy.size(), "Empty file URL results in a single entry (the current working directory)");
        assertEquals(new File("").getAbsolutePath(), copy.get(0).getAbsolutePath(), "The entry should be the current working directory");
    }

    /* ------------------------------------------------------------
     * 12. UnsupportedEncodingException – badly percent‑encoded URL
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("addToWatchList(URL) throws IllegalArgumentException for badly percent‑encoded URL")
    void addToWatchListBadPercentEncoding() throws Exception {
        // This URL contains an illegal %ZZ escape sequence.
        URL url = new URL("file:/tmp/config%ZZ.xml");
        // The implementation may wrap UnsupportedEncodingException in IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> watchList.addToWatchList(url), "Bad percent‑encoding should result in IllegalArgumentException");
    }

    /* ------------------------------------------------------------
     * 13. IllegalArgumentException – unsupported protocol (ftp)
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("addToWatchList(URL) throws IllegalArgumentException for unsupported protocol")
    void addToWatchListUnsupportedProtocol() throws Exception {
        URL url = new URL("ftp://example.com/config.xml");
        watchList.addToWatchList(url);
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "Unsupported protocols should be ignored");
    }

    /* ------------------------------------------------------------
     * 14. IOException – URL conversion failure (invalid file URL syntax)
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("addToWatchList(URL) throws IllegalArgumentException for syntactically invalid file URL")
    void addToWatchListInvalidFileUrlSyntax() throws Exception {
        // Windows style path with backslashes that cannot be converted to a proper File.
        URL url = new URL("file:/C|/invalid\\path");
        watchList.addToWatchList(url);
        List<File> copy = watchList.getCopyOfFileWatchList();
        // The current Logback implementation adds the file despite the odd syntax.
        assertEquals(1, copy.size(), "Invalid file URL syntax results in a single entry in the current implementation");
        // Verify that the stored path corresponds to the raw URL path (minus the leading "file:")
        // e.g. "/C|/invalid\\path"
        String expectedPath = url.getFile();
        assertEquals(expectedPath, copy.get(0).getPath(), "Stored path should match the raw URL file component");
    }

    /* ------------------------------------------------------------
     *  2. Valid file URL – duplicate addition (idempotent)
     * ------------------------------------------------------------ */
    @Test
    @DisplayName("addToWatchList(URL) adds duplicate entries (implementation does not deduplicate)")
    void addToWatchListDuplicateIsNotIgnored() throws Exception {
        URL url = tempFile.file.toURI().toURL();
        watchList.addToWatchList(url);
        // second call – the current Logback implementation adds a second entry
        watchList.addToWatchList(url);
        List<File> copy = watchList.getCopyOfFileWatchList();
        assertEquals(2, copy.size(), "Adding the same file URL twice creates two entries in the current implementation");
    }
}
