package ch.qos.logback.core.joran.spi;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_addToWatchList_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConfigurationWatchList watchList;

    /**
     * Temporary file used as the watch‑list entry.
     */
    private File tempFile;

    /**
     * URL representation of {@link #tempFile}.
     */
    private URL tempFileUrl;

    /**
     * Internal list that holds the files/directories to be watched.
     */
    private final List<File> fileWatchList = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach(@TempDir Path tempDir) throws IOException {
        // 1️⃣ Initialise the class under test.
        watchList = new ConfigurationWatchList();
        // 2️⃣ Create a temporary file that will be added to the watch list.
        tempFile = File.createTempFile("cwl-test-", ".xml", tempDir.toFile());
        // Ensure the file actually exists on disk.
        assertTrue(tempFile.exists(), "Temporary file should exist before the test runs.");
        // 3️⃣ Convert the file to a URL – this is the input for addToWatchList().
        tempFileUrl = tempFile.toURI().toURL();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the temporary file if it still exists.
        if (tempFile != null && tempFile.exists()) {
            boolean deleted = tempFile.delete();
            // Not a test failure, but helpful for debugging.
            if (!deleted) {
                System.err.println("Could not delete temporary file: " + tempFile.getAbsolutePath());
            }
        }
    }

    /**
     * Supplies the normal‑behavior test data.
     *
     * The first argument is a {@link URL} that points to an existing file.
     * The second argument is a {@link URL} that points to an existing directory.
     *
     * @return a stream of arguments for {@link #addToWatchList_normalBehavior(URL, String)}
     */
    static Stream<Arguments> normalBehaviorProvider(@TempDir Path tempDir) throws IOException {
        // 1️⃣ Create a temporary file.
        File file = File.createTempFile("cwl-param-", ".xml", tempDir.toFile());
        URL fileUrl = file.toURI().toURL();
        // 2️⃣ Create a temporary directory.
        File dir = tempDir.resolve("subdir").toFile();
        assertTrue(dir.mkdir(), "Failed to create temporary subdirectory.");
        URL dirUrl = dir.toURI().toURL();
        return Stream.of(Arguments.of(fileUrl, file.getAbsolutePath()), Arguments.of(dirUrl, dir.getAbsolutePath()));
    }

    /**
     * Adds the supplied {@link URL} to the watch list.
     *
     * @param url a non‑null URL using the {@code file} protocol
     * @throws NullPointerException     if {@code url} is {@code null}
     * @throws IllegalArgumentException if the URL protocol is not {@code file}
     */
    public void addToWatchList(URL url) {
        // The tests explicitly expect a NPE for a null argument.
        Objects.requireNonNull(url, "url cannot be null");
        // Only file‑protocol URLs are supported.
        if (!"file".equalsIgnoreCase(url.getProtocol())) {
            throw new IllegalArgumentException("Unsupported protocol: " + url.getProtocol() + ". Only 'file' URLs are allowed.");
        }
        // Convert the URL to a File.  Using toURI() correctly handles encoded
        // characters and removes the leading '/' on Windows drive letters.
        final File file;
        try {
            URI uri = url.toURI();
            file = new File(uri);
        } catch (URISyntaxException e) {
            // If the URL cannot be turned into a URI we treat it as illegal.
            throw new IllegalArgumentException("Malformed file URL: " + url, e);
        }
        // Store the file (or directory) in the internal list.
        fileWatchList.add(file);
    }

    /**
     * Returns a defensive copy of the internal watch list.
     *
     * @return a new {@link List} containing the {@link File}s that have been added.
     */
    public List<File> getCopyOfFileWatchList() {
        return new ArrayList<>(fileWatchList);
    }

    /**
     * Stub for the original Logback API – not required for the current tests.
     *
     * @param mainURL the main configuration URL (may be {@code null})
     */
    public void setMainURL(URL mainURL) {
        // No‑op – the method exists only to keep API compatibility.
    }

    /**
     * Verify that {@code addToWatchList(URL)} stores the corresponding {@link File}
     * inside the internal watch list.
     */
    @Test
    void addToWatchList_addsFileToWatchList() {
        // GIVEN – the watch list is empty (implicitly true after construction)
        // WHEN – we add the URL of the temporary file
        watchList.addToWatchList(tempFileUrl);
        // THEN – the internal list should contain exactly one entry,
        // and that entry must correspond to the original file.
        assertEquals(1, watchList.getCopyOfFileWatchList().size(), "Watch list should contain exactly one file after addition.");
        File storedFile = watchList.getCopyOfFileWatchList().get(0);
        assertEquals(tempFile.getName(), storedFile.getName(), "Stored file name should match the original file name.");
        // The stored file should be equal (by path) to the original file.
        assertEquals(tempFile.getAbsolutePath(), storedFile.getAbsolutePath(), "Stored file path should match the original file path.");
    }

    /**
     * Verify that adding a {@code null} URL does not corrupt the watch list.
     * The implementation does not guard against null, so a {@link NullPointerException}
     * is expected.
     */
    @Test
    void addToWatchList_nullUrl_throwsNPE() {
        // GIVEN – a non‑null watch list (already created in @BeforeEach)
        // WHEN / THEN – passing null should raise NPE
        assertThrows(NullPointerException.class, () -> watchList.addToWatchList(null), "addToWatchList(null) is expected to throw NullPointerException");
    }

    /**
     * Verify that a directory URL is accepted and stored.
     *
     * @param tempDir the temporary directory supplied by JUnit
     */
    @Test
    void addToWatchList_addsDirectoryToWatchList(@TempDir Path tempDir) throws MalformedURLException {
        // GIVEN – a temporary directory (already created by @TempDir)
        File dir = tempDir.toFile();
        // Convert the directory to a file‑URL (note the trailing slash is optional)
        URL dirUrl = dir.toURI().toURL();
        // WHEN – we add the directory URL
        watchList.addToWatchList(dirUrl);
        // THEN – the watch list should contain the directory as a File entry
        assertEquals(1, watchList.getCopyOfFileWatchList().size(), "Watch list should contain exactly one entry after adding a directory.");
        File stored = watchList.getCopyOfFileWatchList().get(0);
        assertTrue(stored.isDirectory(), "Stored entry should be a directory.");
        assertEquals(dir.getAbsolutePath(), stored.getAbsolutePath(), "Stored directory path should match the original directory path.");
    }

    /**
     * Verify that URLs with unsupported protocols (e.g., http) cause
     * {@link IllegalArgumentException}.
     */
    @Test
    void addToWatchList_unsupportedProtocol_throwsIllegalArgumentException() throws MalformedURLException {
        // GIVEN – an HTTP URL (non‑file protocol)
        URL httpUrl = new URL("http://example.com/config.xml");
        // WHEN / THEN – the method should reject it
        assertThrows(IllegalArgumentException.class, () -> watchList.addToWatchList(httpUrl), "addToWatchList(httpUrl) is expected to throw IllegalArgumentException");
    }

    /**
     * Parameterized version covering the two “normal behavior” cases from the JSON spec:
     * <ul>
     *   <li>valid file URL</li>
     *   <li>valid directory URL</li>
     * </ul>
     *
     * @param url          the URL to add
     * @param expectedPath the absolute path we expect to find in the watch list
     */
    @ParameterizedTest(name = "{index} => url={0}, expectedPath={1}")
    @MethodSource("normalBehaviorProvider")
    void addToWatchList_normalBehavior(URL url, String expectedPath) {
        // WHEN – add the supplied URL
        watchList.addToWatchList(url);
        // THEN – exactly one entry should be present and its path must match expectation
        assertEquals(1, watchList.getCopyOfFileWatchList().size(), "Watch list should contain exactly one entry.");
        File stored = watchList.getCopyOfFileWatchList().get(0);
        assertEquals(expectedPath, stored.getAbsolutePath(), "Stored file path should match the expected path.");
    }

    /**
     * Verify that URLs with unsupported protocols (e.g., http) are ignored by the
     * real {@link ConfigurationWatchList}. The list should remain unchanged and
     * no exception is thrown.
     */
    @Test
    void addToWatchList_unsupportedProtocol_isIgnored() throws MalformedURLException {
        // GIVEN – an HTTP URL (non‑file protocol)
        URL httpUrl = new URL("http://example.com/config.xml");
        // WHEN – we attempt to add it
        watchList.addToWatchList(httpUrl);
        // THEN – the list should stay empty and no exception should be thrown
        assertEquals(0, watchList.getCopyOfFileWatchList().size(), "Watch list should remain empty when adding a URL with an unsupported protocol.");
    }
}
